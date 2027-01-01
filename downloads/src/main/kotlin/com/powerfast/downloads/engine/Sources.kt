package com.powerfast.downloads.engine

import com.powerfast.core.engine.Probe
import com.powerfast.core.engine.VerifiedResume
import com.powerfast.core.journal.SegmentRecord
import com.powerfast.core.transport.Transport
import com.powerfast.downloads.DownloadsRuntime
import com.powerfast.downloads.db.TaskEntity
import java.io.IOException

/**
 * Mirrors and link refresh (Database_Design §4.2 `source`; A-0142/A-0143; Directive §9.2/§9.3). A task runs from
 * one source at a time (task.url). Another URL may take over only if it serves the SAME file: same length, and
 * either the journal's strong validator or — when the validator differs or is missing — the committed bytes
 * verified against the new URL (N-003, [VerifiedResume]). Never a blind resume.
 */
internal class SourceSwitcher(private val rt: DownloadsRuntime) {
    sealed class Check {
        data class Same(val validator: String?, val total: Long?, val finalUrl: String?, val verifiedSegments: Int) : Check()
        data class Different(val why: String) : Check()
        data class Unreachable(val why: String) : Check()
    }

    fun check(t: TaskEntity, url: String, transport: Transport): Check {
        val p = try {
            Probe(transport).probe(url)
        } catch (e: IOException) {
            return Check.Unreachable(e.message ?: e.javaClass.simpleName)
        }
        if (p.code !in 200..299) return Check.Unreachable("HTTP ${p.code}")
        if (TaskRunner.isHtml(p.contentType) && TaskRunner.expectsBinary(t.displayName, t.mimeType)) {
            return Check.Different("a web page came back instead of the file")
        }
        val size = p.totalSize.takeIf { it > 0 }
        val known = t.totalBytes
        val progress = t.journalSeq > 0 && t.doneBytes > 0 && !t.dataComplete
        if (!progress) {
            if (known != null && size != null && size != known) return Check.Different("length $size differs from $known")
            return Check.Same(p.validator, size, p.finalUrl, 0)
        }
        if (known == null || size != known) return Check.Different("length ${size ?: "unknown"} differs from $known")
        if (!p.rangeSupported) return Check.Different("the new link does not support resuming")
        if (t.validator != null && p.validator == t.validator) return Check.Same(p.validator, size, p.finalUrl, 0)
        val segs = rt.dao.segments(t.id).map { SegmentRecord(it.startOffset, it.endOffset, it.committedOffset, it.tailCrc) }
        return when (val v = VerifiedResume.verify(transport, url, known, segs)) {
            is VerifiedResume.Outcome.Verified -> Check.Same(p.validator, size, p.finalUrl, v.checkedSegments)
            is VerifiedResume.Outcome.Mismatch -> Check.Different("different content: ${v.why}")
            is VerifiedResume.Outcome.Unverifiable -> Check.Different("cannot verify the downloaded part: ${v.why}")
        }
    }

    /** Applies a [Check.Same] result: the task continues from [url]. */
    fun adopt(t: TaskEntity, url: String, same: Check.Same): TaskEntity? = rt.mutate(t.id) {
        val progress = it.journalSeq > 0 && it.doneBytes > 0
        it.copy(
            url = url,
            finalUrl = same.finalUrl,
            validator = if (progress) same.validator else it.validator,
            probed = progress,
            sizeRechecks = 0,
        )
    }

    /**
     * Failover after the current source failed with [cause]: the current source is demoted, the next mirror that
     * passes [check] takes over. Returns the updated task, or null if no mirror can take over.
     */
    fun failover(t: TaskEntity, cause: String, lastStatus: Int?): TaskEntity? {
        val sources = rt.dao.sources(t.id)
        if (sources.size < 2) return null
        sources.firstOrNull { it.url == t.url }?.let {
            rt.dao.updateSource(it.copy(failureCount = it.failureCount + 1, lastStatus = lastStatus))
        }
        val candidates = sources.filter { it.url != t.url && it.failureCount < MAX_FAILURES }
            // R07: the mirror on the fastest known site first, then the user's order.
            .sortedWith(compareBy({ -rt.unique.knownSpeed(it.url) }, { it.mirrorRank }, { it.id }))
        for (c in candidates) {
            val transport = try {
                rt.transportFor(t, c.url)
            } catch (e: Exception) {
                return null // proxy configuration problem: fail closed, the caller reports it
            }
            when (val r = check(t, c.url, transport)) {
                is Check.Same -> {
                    rt.events.info(t.id, "MIRROR_SWITCH", "after: $cause; now ${c.url}; verified segments ${r.verifiedSegments}")
                    rt.dao.updateSource(c.copy(validatorValue = r.validator, contentLength = r.total, lastStatus = 200))
                    return adopt(t, c.url, r)
                }
                is Check.Different -> {
                    rt.events.warn(t.id, "MIRROR_REJECTED", "${c.url}: ${r.why}")
                    rt.dao.updateSource(c.copy(failureCount = MAX_FAILURES))
                }
                is Check.Unreachable -> {
                    rt.events.warn(t.id, "MIRROR_UNREACHABLE", "${c.url}: ${r.why}")
                    rt.dao.updateSource(c.copy(failureCount = c.failureCount + 1))
                }
            }
        }
        return null
    }

    companion object {
        const val MAX_FAILURES = 3
    }
}
