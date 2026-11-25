package com.powerfast.discovery

import com.powerfast.discovery.detect.BinaryStructureDetector
import com.powerfast.discovery.detect.ContentDetector
import com.powerfast.discovery.detect.ContentInput
import com.powerfast.discovery.detect.Finding
import com.powerfast.discovery.detect.MatchOutcome
import com.powerfast.discovery.detect.SignatureMatcher
import com.powerfast.discovery.detect.TextSniffer
import com.powerfast.discovery.detect.ZipInspector
import com.powerfast.discovery.detect.ZipPackageDetector
import com.powerfast.discovery.http.ContentDisposition
import com.powerfast.discovery.http.FileNames
import com.powerfast.discovery.http.HttpHeaders
import com.powerfast.discovery.http.MediaType
import com.powerfast.discovery.manifest.ManifestInfo
import com.powerfast.discovery.manifest.ManifestInspector
import com.powerfast.discovery.manifest.ManifestKind
import com.powerfast.discovery.protection.BinaryProtectionScanner
import com.powerfast.discovery.protection.EncryptionSignal
import com.powerfast.discovery.protection.ProtectionAssessor
import com.powerfast.discovery.registry.Registries
import com.powerfast.discovery.url.UrlResolver
import com.powerfast.discovery.util.Bytes

/**
 * The detection pipeline (Directive §2.1, §13 steps 2–7): format, protocol, manifest, metadata,
 * authentication and encryption/DRM assessment from observable evidence. It ranks candidates by
 * confidence, keeps the evidence behind each, reports conflicts between declared metadata and
 * content, and answers [Verdict.UNKNOWN] rather than guessing (§2.2 "do not fabricate").
 *
 * Thread-safe and stateless after construction; construct once and reuse.
 */
class ResourceIdentifier(
    val registries: Registries = Registries.default(),
    private val urlResolver: UrlResolver = UrlResolver(registries),
    extraDetectors: List<ContentDetector> = emptyList(),
) {
    private val matcher = SignatureMatcher(registries.signatures)
    private val zipDetector = ZipPackageDetector()
    private val textSniffer = TextSniffer()
    val detectors: List<ContentDetector> = listOf(matcher.asDetector(), zipDetector, BinaryStructureDetector(), textSniffer) + extraDetectors
    private val protection = ProtectionAssessor(registries)

    fun identify(e: ResourceEvidence, extraFindings: List<Finding> = emptyList()): ResourceIdentification {
        val notes = ArrayList<String>()
        val headers = HttpHeaders(e.headers)
        val url = e.finalUrl?.let { urlResolver.classify(e.url ?: it, e.redirectChain) }
        val protocol = url?.protocol

        // ---- declared metadata
        val ct = MediaType.parse(headers["content-type"])
        val cd = ContentDisposition.parse(headers["content-disposition"])
        val cdExt = FileNames.extension(cd?.fileName)
        val urlExt = url?.extension
        val declared = DeclaredMetadata(urlExt, ct, cd, cdExt, headers["content-encoding"]?.trim()?.lowercase(), headers["content-length"]?.trim()?.toLongOrNull())
        cd?.issues?.forEach { notes += "Content-Disposition: $it" }

        // ---- content
        val head = e.headBytes ?: ByteArray(0)
        val totalSize = e.totalSize ?: if (e.httpStatus == 200) declared.contentLength else null
        val input = ContentInput(head, e.tailBytes, totalSize, e.zipEntries)
        val haveContent = head.isNotEmpty() || e.zipEntries != null
        val findings = ArrayList<Finding>(extraFindings)
        if (haveContent) {
            for (d in detectors) {
                try {
                    findings += d.detect(input)
                } catch (ex: RuntimeException) {
                    notes += "detector ${d.id} failed (${ex.javaClass.simpleName}); continued without it"
                }
            }
        }
        val ruleResults = if (head.isNotEmpty()) matcher.evaluate(input) else emptyList()
        val partial = ruleResults.filter { it.outcome == MatchOutcome.PARTIAL_PREFIX }
        val notEvaluable = ruleResults.filter { it.outcome == MatchOutcome.NEEDS_MORE_BYTES }
        for (p in partial) findings += Finding(p.rule.formatId, 0.4, DetectionMethod.MAGIC_BYTES, "truncated input: ${p.detail}", p.rule.verified)

        // ---- candidates
        val ev = LinkedHashMap<String, MutableList<Evidence>>()
        fun add(id: String, x: Evidence) { if (registries.format(id) != null) ev.getOrPut(id) { ArrayList() } += x }
        for (f in findings) add(f.formatId, Evidence(f.method, f.detail, f.confidence, f.verified))
        val strongContent = findings.filter { it.confidence >= 0.5 && !it.detail.startsWith("truncated input") }
        // Formats whose strong content evidence comes only from unverified (class F) signature rules.
        val unverifiedContent = strongContent.groupBy { it.formatId }.filterValues { g -> g.none { it.verified } }.keys

        data class Declared(val method: DetectionMethod, val label: String, val ids: List<String>, val weight: Double)
        val declaredSources = ArrayList<Declared>()
        if (ct != null) {
            val entry = registries.mime(ct.essence)
            when {
                ct.essence in GENERIC_MIME -> notes += "Content-Type '${ct.essence}' makes no format claim"
                entry == null -> notes += "Content-Type '${ct.essence}' is not in the MIME registry"
                entry.generic -> {
                    // Generic types (application/zip, text/plain, ...) only claim the most general format they name.
                    val roots = entry.formatIds.filter { id -> registries.ancestors(id).none { it in entry.formatIds } }
                    declaredSources += Declared(DetectionMethod.CONTENT_TYPE, "Content-Type ${ct.essence}", roots, 0.25)
                }
                else -> declaredSources += Declared(DetectionMethod.CONTENT_TYPE, "Content-Type ${ct.essence}", entry.formatIds, 0.4)
            }
        }
        if (cdExt != null) {
            val ids = registries.formatsForExtension(cdExt)
            if (ids.isNotEmpty()) declaredSources += Declared(DetectionMethod.CONTENT_DISPOSITION, "Content-Disposition file name extension .$cdExt", ids, 0.35)
            else notes += "Content-Disposition extension '.$cdExt' is not in the extension registry"
        }
        if (urlExt != null) {
            val ids = registries.formatsForExtension(urlExt)
            if (ids.isNotEmpty()) declaredSources += Declared(DetectionMethod.URL_EXTENSION, "URL path extension .$urlExt", ids, if (cdExt != null) 0.2 else 0.3)
            else notes += "URL extension '.$urlExt' is not in the extension registry"
        }
        url?.manifestHint?.let { hint ->
            if (urlExt == null || hint !in registries.formatsForExtension(urlExt)) declaredSources += Declared(DetectionMethod.URL_EXTENSION, "URL manifest pattern ($hint)", listOf(hint), 0.3)
        }
        for (d in declaredSources) {
            val w = if (d.ids.size > 1) d.weight * 0.8 else d.weight
            for (id in d.ids) add(id, Evidence(d.method, d.label, w))
        }

        // Parent refinement: content says P, a declared source names a more specific child C of P.
        val zipComplete = e.zipEntries != null || (e.tailBytes != null && ZipInspector.inspect(head, e.tailBytes)?.complete == true)
        val contentBest = strongContent.groupBy { it.formatId }.mapValues { g -> g.value.maxOf { it.confidence } }
        for (d in declaredSources) for (child in d.ids) {
            if (child in contentBest) continue
            if (d.ids.any { it in contentBest }) continue // an ambiguous extension whose other reading the content already confirms
            val childRules = ruleResults.filter { it.rule.formatId == child }
            if (childRules.isNotEmpty() && childRules.all { it.outcome == MatchOutcome.NO_MATCH }) continue // the child's own signature was checked and is absent
            val anc = registries.ancestors(child)
            val parent = anc.firstOrNull { it in contentBest } ?: continue
            if (zipComplete && child in zipDetector.producedFormatIds) continue // the full entry list would have shown it
            if (contentBest.keys.any { it != parent && parent in registries.ancestors(it) }) continue // content already found a more specific child
            // A refinement of a parent known only through unverified rules is itself unverified evidence;
            // the declared source that names the child is the independent signal.
            add(child, Evidence(DetectionMethod.PARENT_REFINEMENT, "content is '$parent'; ${d.label} refines it to '$child'", contentBest.getValue(parent) * 0.95,
                verified = parent !in unverifiedContent))
        }

        val contentMethods = setOf(DetectionMethod.MAGIC_BYTES, DetectionMethod.STRUCTURAL, DetectionMethod.ZIP_ENTRIES, DetectionMethod.TEXT_SNIFF,
            DetectionMethod.MANIFEST, DetectionMethod.PARENT_REFINEMENT, DetectionMethod.ADAPTER)
        var candidates = ev.map { (id, list) ->
            val fe = registries.requireFormat(id)
            val verified = list.any { it.method in contentMethods }
            var c = 1.0 - list.fold(1.0) { acc, x -> acc * (1.0 - x.weight.coerceIn(0.0, 0.99)) }
            c = c.coerceAtMost(0.99)
            if (!verified) c = c.coerceAtMost(0.6)
            // Unverified (class F) signature rules are weak evidence: without an independent signal
            // (a verified rule, a structural or text detector, or declared metadata naming this format)
            // the candidate stays below the Identified threshold (review D105 H-1).
            val weakOnly = verified && list.none { it.verified }
            if (weakOnly) c = c.coerceAtMost(UNVERIFIED_ONLY_MAX_CONFIDENCE)
            Candidate(id, fe.name, fe.category, c, verified, list.sortedByDescending { it.weight }, weakOnly)
        }
        // A declared, content-detectable format whose signature did not show although the bytes were there.
        val conflicts = ArrayList<Conflict>()
        val enoughBytes = head.size >= 64 || input.headIsWhole
        candidates = candidates.map { c ->
            val fe = registries.requireFormat(c.formatId)
            val starved = notEvaluable.any { it.rule.formatId == c.formatId } || partial.any { it.rule.formatId == c.formatId }
            if (!c.contentVerified && haveContent && enoughBytes && fe.contentDetectable && !starved) c.copy(confidence = c.confidence * 0.5) else c
        }
        candidates = candidates.sortedWith(compareByDescending<Candidate> { it.contentVerified && it.confidence >= 0.5 }
            .thenByDescending { it.confidence }
            // Equal confidence: a full match of a more specific child wins; for partial (truncated) evidence the general format wins.
            .thenByDescending { c -> if (c.evidence.any { it.detail.startsWith("truncated input") }) -registries.depth(c.formatId) else registries.depth(c.formatId) }
            .thenBy { it.formatId })

        candidates = promoteRefinements(candidates)

        // ---- verdict
        val top = candidates.firstOrNull()
        val topFormat = top?.let { registries.requireFormat(it.formatId) }
        val verdict = when {
            top == null -> Verdict.UNKNOWN
            top.contentVerified && top.confidence >= 0.8 && !top.weakEvidenceOnly -> Verdict.IDENTIFIED
            top.contentVerified && top.confidence >= 0.5 -> Verdict.PROBABLE
            !top.contentVerified && top.confidence >= 0.2 && (!haveContent || !enoughBytes || topFormat?.contentDetectable == false ||
                notEvaluable.any { it.rule.formatId == top.formatId }) -> Verdict.PROBABLE
            else -> Verdict.UNKNOWN
        }
        if (!haveContent) notes += "no content bytes inspected: the result rests on declared metadata only"
        if (verdict == Verdict.UNKNOWN) notes += "identification inconclusive: classified Unknown (Directive §2.2)"
        if (verdict != Verdict.UNKNOWN && top?.weakEvidenceOnly == true) {
            notes += "'${top.formatId}' rests only on an unverified signature rule (evidence class F): Probable at most until another signal confirms it"
        }

        // ---- conflicts
        // A candidate known only through unverified rules is too weak to contradict declared metadata.
        val observed = candidates.firstOrNull { c -> c.contentVerified && !c.weakEvidenceOnly && c.confidence >= 0.6 && c.evidence.any { it.method in contentMethods && it.method != DetectionMethod.PARENT_REFINEMENT && it.weight >= 0.5 } }
        if (observed != null) {
            val o = observed.formatId
            for (d in declaredSources) {
                // With the complete ZIP entry list, a declared ZIP-based package that the entries do not show is a mismatch.
                val disprovedPackage = zipComplete && d.ids.all { it in zipDetector.producedFormatIds && o in registries.ancestors(it) }
                if (!disprovedPackage && d.ids.any { registries.compatible(it, o) || registries.compatible(o, it) }) continue
                if (d.method == DetectionMethod.CONTENT_TYPE && d.weight < 0.3 && d.ids.any { registries.format(it)?.family in Registries.BROAD_FAMILIES }) continue // generic MIME: weak claim
                val type = when (d.method) {
                    DetectionMethod.CONTENT_TYPE -> ConflictType.MIME_MISMATCH
                    DetectionMethod.CONTENT_DISPOSITION -> ConflictType.CONTENT_DISPOSITION_MISMATCH
                    else -> ConflictType.EXTENSION_MISMATCH
                }
                conflicts += Conflict(type, "${d.label} claims ${d.ids.joinToString("/")} but the content is '$o'", d.ids.joinToString("|"), o)
            }
            val pageLike = o == "html" || (o in setOf("xml", "json", "text") && (e.httpStatus ?: 200) >= 400)
            val declaredNonPage = declaredSources.filter { d -> d.ids.none { it == "html" || registries.related(it, o) } && true }
            if (pageLike && declaredNonPage.isNotEmpty()) {
                val cause = pageCause(e.httpStatus, headers, head)
                conflicts += Conflict(ConflictType.HTML_INSTEAD_OF_FILE,
                    "expected ${declaredNonPage.flatMap { it.ids }.distinct().joinToString("/")} but received a '$o' page: $cause", declaredNonPage.flatMap { it.ids }.distinct().joinToString("|"), o)
            }
        } else if (haveContent && enoughBytes) {
            for (d in declaredSources) {
                val detectable = d.ids.filter { registries.format(it)?.contentDetectable == true && notEvaluable.none { r -> r.rule.formatId == it } }
                if (detectable.isNotEmpty() && detectable.size == d.ids.size && candidates.none { it.contentVerified && it.formatId in d.ids }) {
                    conflicts += Conflict(ConflictType.CONTENT_DOES_NOT_CONFIRM_DECLARED, "${d.label} claims ${d.ids.joinToString("/")}, but the inspected bytes show none of their signatures", d.ids.joinToString("|"), null)
                }
            }
        }
        if (!haveContent && declaredSources.size >= 2) {
            val specific = declaredSources.filterNot { it.method == DetectionMethod.CONTENT_TYPE && it.weight < 0.2 }
            for (i in specific.indices) for (j in i + 1 until specific.size) {
                val a = specific[i]; val b = specific[j]
                if (a.ids.none { x -> b.ids.any { y -> registries.compatible(x, y) || registries.compatible(y, x) } }) {
                    conflicts += Conflict(ConflictType.DECLARED_METADATA_DISAGREE, "${a.label} and ${b.label} disagree (${a.ids.joinToString("/")} vs ${b.ids.joinToString("/")})", a.ids.joinToString("|"), b.ids.joinToString("|"))
                }
            }
        }
        val status = e.httpStatus
        if (status != null && status >= 400) {
            conflicts += Conflict(ConflictType.ERROR_STATUS, "HTTP $status: the body is an error response, not the requested resource", null, status.toString())
        }

        // ---- manifest
        val decoded = if (head.isNotEmpty()) TextSniffer.decode(head) else null
        var manifest: ManifestInfo? = null
        val manifestId = candidates.firstOrNull { it.contentVerified && it.formatId in MANIFESTS }?.formatId
        if (manifestId != null && decoded != null) {
            manifest = try { ManifestInspector.inspect(manifestId, decoded.text, input.headIsWhole) } catch (ex: RuntimeException) {
                notes += "manifest inspection failed (${ex.javaClass.simpleName})"; null
            }
            manifest?.issues?.forEach { notes += "manifest: $it" }
            if (manifest?.kind == ManifestKind.HLS_AMBIGUOUS && manifest.issues.any { it.contains("mixes") }) {
                conflicts += Conflict(ConflictType.MANIFEST_INCONSISTENT, "HLS playlist mixes master and media playlist tags", null, "hls")
            }
        } else if (verdict != Verdict.UNKNOWN && top?.formatId in MANIFESTS && decoded == null) {
            notes += "manifest recognised from declared metadata only; fetch its text to inspect variants, live status and encryption"
        }

        // ---- protection
        val signals = ArrayList<EncryptionSignal>()
        manifest?.let { signals += it.encryption }
        val contentIds = candidates.filter { it.contentVerified }.map { it.formatId }.toSet()
        if (head.isNotEmpty() && contentIds.any { registries.format(it)?.family == "isobmff" }) signals += BinaryProtectionScanner.scanIsobmff(head)
        if (head.isNotEmpty() && ("pdf" in contentIds || "ai" in contentIds)) signals += BinaryProtectionScanner.scanPdf(head, e.tailBytes)
        val zip = if (head.isNotEmpty() && (ZipInspector.looksLikeZip(head) || e.tailBytes != null)) ZipInspector.inspect(head, e.tailBytes) else null
        val prot = protection.assess(if (verdict == Verdict.UNKNOWN) null else top?.formatId, signals, status, headers, zip,
            if (head.isNotEmpty()) Bytes.entropy(head) else null, head.size, input.headIsWhole)

        if (declared.contentEncoding != null && declared.contentEncoding != "identity") {
            notes += "Content-Encoding '${declared.contentEncoding}': identify the decoded entity, not the transfer-encoded bytes"
        }
        url?.notes?.forEach { notes += "url: $it" }

        val best = if (verdict == Verdict.UNKNOWN) null else top
        val needsMore = (partial + notEvaluable).map { "${it.rule.id} (${it.rule.formatId}): ${it.detail}" }.distinct().take(25)
        return ResourceIdentification(
            verdict, best, candidates, conflicts, declared, url, protocol, manifest, prot,
            suggestFileName(best, verdict, cd, url?.fileName), head.size, e.tailBytes?.size ?: 0, needsMore, notes,
        )
    }

    /**
     * A content-verified child (docx, cbz, apk, cr2, ...) is a refinement of its content-verified
     * ancestor (zip, tiff): it is ranked directly before the ancestor even when its own confidence is
     * lower. Confidences are left as they are, so a weak refinement still yields a weak verdict.
     */
    private fun promoteRefinements(list: List<Candidate>): List<Candidate> {
        val out = list.toMutableList()
        val refining = setOf(DetectionMethod.ZIP_ENTRIES, DetectionMethod.STRUCTURAL, DetectionMethod.PARENT_REFINEMENT, DetectionMethod.MAGIC_BYTES,
            DetectionMethod.TEXT_SNIFF, DetectionMethod.ADAPTER)
        repeat(out.size) {
            var moved = false
            for (i in out.indices) {
                val p = out[i]
                if (!p.contentVerified) continue
                val j = (i + 1 until out.size).firstOrNull { k ->
                    val c = out[k]
                    c.contentVerified && !c.weakEvidenceOnly && c.confidence >= 0.5 && p.formatId in registries.ancestors(c.formatId) &&
                        c.evidence.any { it.method in refining && it.weight >= 0.5 && !it.detail.startsWith("truncated input") }
                } ?: continue
                out.add(i, out.removeAt(j))
                moved = true
                break
            }
            if (!moved) return out
        }
        return out
    }

    private fun suggestFileName(best: Candidate?, verdict: Verdict, cd: ContentDisposition?, urlName: String?): String? {
        val base = cd?.safeFileName ?: urlName?.let { FileNames.sanitize(it) }
        if (best == null || verdict != Verdict.IDENTIFIED) return base
        val ext = registries.requireFormat(best.formatId).extensions.firstOrNull() ?: return base
        if (base == null) return "download.$ext"
        val have = FileNames.extension(base)
        if (have != null && registries.formatsForExtension(have).any { registries.compatible(it, best.formatId) || registries.compatible(best.formatId, it) }) return base
        return "$base.$ext"
    }

    private fun pageCause(status: Int?, headers: HttpHeaders, head: ByteArray): String {
        val text = String(head, 0, minOf(head.size, 16 * 1024), Charsets.ISO_8859_1).lowercase()
        return when {
            status == 401 || status == 407 || headers.has("www-authenticate") -> "authentication required (HTTP ${status ?: "?"})"
            status == 403 -> "access denied (HTTP 403): authorization, expired signed URL or policy"
            status != null && status >= 400 -> "error page (HTTP $status)"
            CAPTIVE_WORDS.any { text.contains(it) } -> "login page or captive portal (the page asks for sign-in or network terms)"
            else -> "a web page instead of the file (the link may point to a landing or download page)"
        }
    }

    companion object {
        /** Highest confidence of a candidate supported only by unverified (class F) signature rules. */
        const val UNVERIFIED_ONLY_MAX_CONFIDENCE = 0.79
        val MANIFESTS = setOf("hls", "dash-mpd", "smooth-client-manifest", "hds-f4m")
        val GENERIC_MIME = setOf("application/octet-stream", "binary/octet-stream", "application/unknown", "application/download", "application/force-download", "application/x-download")
        private val CAPTIVE_WORDS = listOf("password", "log in", "login", "sign in", "signin", "captive", "hotspot", "wi-fi", "wifi", "accept the terms", "authenticate")
    }
}
