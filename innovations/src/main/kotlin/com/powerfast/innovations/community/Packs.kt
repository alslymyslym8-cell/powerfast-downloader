package com.powerfast.innovations.community

import com.powerfast.innovations.common.Hashes

/**
 * N-106 / FR-323 — offline app and engine updates phone to phone; N-108 — community rule packs; N-112 —
 * neighbourhood mirror. The acceptance rule is the D-083 (1)/D-085 form: SHA-256 match + same signing key +
 * not an older version + the user confirms. A signing chain / signed manifest is DEFERRED (§25) and not built.
 * The Android side supplies the facts (PackageManager archive info); nothing is installed or executed here.
 */
object UpdateGate {
    data class Installed(val packageName: String, val versionCode: Long, /** SHA-256 of every current signing certificate (hex). */ val signerSha256: Set<String>)
    data class Candidate(val packageName: String?, val versionCode: Long?, val signerSha256: Set<String>, val fileSha256: String, /** Value published with the file (shelf, manifest, QR), when there is one. */ val publishedSha256: String?)
    enum class Refusal { NOT_AN_APP_PACKAGE, DIFFERENT_APP, FOREIGN_SIGNATURE, DOWNGRADE, SAME_VERSION, HASH_MISMATCH, UNSIGNED }
    sealed class Verdict {
        /** Passes every check; the install still needs the user's confirmation and the system installer dialog. */
        data class Acceptable(val fromVersion: Long, val toVersion: Long, val hashChecked: Boolean, val needsUserConfirmation: Boolean = true) : Verdict()
        data class Refused(val reasons: List<Refusal>) : Verdict()
    }

    fun check(installed: Installed, c: Candidate): Verdict {
        val r = ArrayList<Refusal>()
        if (c.packageName == null || c.versionCode == null) return Verdict.Refused(listOf(Refusal.NOT_AN_APP_PACKAGE))
        if (c.packageName != installed.packageName) r += Refusal.DIFFERENT_APP
        if (c.signerSha256.isEmpty()) r += Refusal.UNSIGNED
        // Same-key rule: the candidate must carry exactly the installed signer set (no extra, no missing signer).
        else if (c.signerSha256.map { it.lowercase() }.toSet() != installed.signerSha256.map { it.lowercase() }.toSet()) r += Refusal.FOREIGN_SIGNATURE
        if (c.versionCode < installed.versionCode) r += Refusal.DOWNGRADE else if (c.versionCode == installed.versionCode) r += Refusal.SAME_VERSION
        if (c.publishedSha256 != null && !Hashes.sameDigest(c.publishedSha256, c.fileSha256)) r += Refusal.HASH_MISMATCH
        return if (r.isEmpty()) Verdict.Acceptable(installed.versionCode, c.versionCode, c.publishedSha256 != null) else Verdict.Refused(r)
    }

    /** Once developer verification applies to the receiving phone, sideloading needs the advanced flow or ADB (D-077): say so BEFORE the transfer. */
    fun preTransferNotice(receiverSdk: Int, receiverEnforcesDeveloperVerification: Boolean): String? =
        if (receiverEnforcesDeveloperVerification) "advanced_flow_or_adb_needed" else if (receiverSdk >= 26) "allow_install_from_this_app_needed" else null
}

/** Data packs (rule packs, resolver packs, tariff packs, help text): plain data files, never executable code. */
object DataPacks {
    data class Installed(val id: String, val version: Int, val sha256: String)
    data class Candidate(val id: String, val version: Int, val kind: String, val bytes: ByteArray, val publishedSha256: String?)
    enum class Refusal { HASH_MISMATCH, NO_PUBLISHED_HASH, OLDER_OR_SAME_VERSION, TOO_LARGE, NOT_DATA, UNKNOWN_KIND }
    sealed class Verdict { data class Acceptable(val sha256: String, val replaces: Int?) : Verdict(); data class Refused(val reasons: List<Refusal>) : Verdict() }
    val KINDS = setOf("rules", "resolver", "tariffs", "help", "mirrors", "portal-signatures", "translations", "audio-guide")

    /** A pack is accepted only when its SHA-256 equals the value published with it; the user confirms each install. */
    fun check(installed: Installed?, c: Candidate, maxBytes: Int = 2 * 1024 * 1024): Verdict {
        val r = ArrayList<Refusal>(); val sha = Hashes.sha256Hex(c.bytes)
        if (c.kind !in KINDS) r += Refusal.UNKNOWN_KIND
        if (c.bytes.size > maxBytes && c.kind != "audio-guide") r += Refusal.TOO_LARGE
        if (looksExecutable(c.bytes)) r += Refusal.NOT_DATA
        if (c.publishedSha256 == null) r += Refusal.NO_PUBLISHED_HASH else if (!Hashes.sameDigest(c.publishedSha256, sha)) r += Refusal.HASH_MISMATCH
        if (installed != null && c.version <= installed.version) r += Refusal.OLDER_OR_SAME_VERSION
        return if (r.isEmpty()) Verdict.Acceptable(sha, installed?.version) else Verdict.Refused(r)
    }
    /** ELF, DEX, PE, Mach-O, shell scripts and APK/ZIP containers are not data packs. */
    fun looksExecutable(b: ByteArray): Boolean { if (b.size < 4) return false
        fun at(vararg v: Int) = v.indices.all { (b[it].toInt() and 255) == v[it] }
        return at(0x7F, 'E'.code, 'L'.code, 'F'.code) || at('d'.code, 'e'.code, 'x'.code, '\n'.code) || at('M'.code, 'Z'.code) || at(0xCF, 0xFA, 0xED, 0xFE) || at(0xCA, 0xFE, 0xBA, 0xBE) || at('#'.code, '!'.code) || at('P'.code, 'K'.code, 3, 4) }

    /** Per-pack data cap (N-045): a resolver pack may spend at most [capBytes]; enforced before each request. */
    class DataCap(private val capBytes: Long) { var spent = 0L; private set
        fun allow(nextRequestBytes: Long): Boolean = spent + nextRequestBytes <= capBytes
        fun onSpent(bytes: Long) { spent += bytes } }
}
