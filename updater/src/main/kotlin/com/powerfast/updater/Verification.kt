package com.powerfast.updater

import java.io.File
import java.security.MessageDigest

/** SHA-256 certificate / file fingerprints as lower-case hex without separators. */
object Fingerprints {
    /** Accepts "AB:CD:…", "abcd…", with spaces; returns 64 lower-case hex characters or null. */
    fun normalize(raw: String?): String? {
        if (raw == null) return null
        val s = raw.filterNot { it == ':' || it.isWhitespace() }.lowercase()
        return if (s.length == 64 && s.all { it in '0'..'9' || it in 'a'..'f' }) s else null
    }

    fun hex(bytes: ByteArray): String {
        val digits = "0123456789abcdef"
        val sb = StringBuilder(bytes.size * 2)
        for (b in bytes) {
            sb.append(digits[(b.toInt() shr 4) and 0xF]).append(digits[b.toInt() and 0xF])
        }
        return sb.toString()
    }

    fun sha256(bytes: ByteArray): String = hex(MessageDigest.getInstance("SHA-256").digest(bytes))

    fun sha256(file: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buf)
                if (n < 0) break
                md.update(buf, 0, n)
            }
        }
        return hex(md.digest())
    }

    /** Constant-time comparison of two hex strings. */
    fun same(a: String, b: String): Boolean = MessageDigest.isEqual(a.toByteArray(), b.toByteArray())
}

enum class CertVerdict { OK, APK_UNSIGNED, INSTALLED_UNKNOWN, MISMATCH_INSTALLED, MISMATCH_MANIFEST_PIN }

/**
 * The updater's own same-key check (ADR-015 item 3, Board ruling D-093, FR-294): the signing certificate
 * of the downloaded APK must equal that of the installed copy. This product's own updates only.
 * Fails closed: an unknown side is a refusal. Key rotation (a different current signer with a proof of
 * rotation) is refused here on purpose; the release key is frozen (BC V32).
 */
object CertCheck {
    fun check(apkCerts: Collection<String>, installedCerts: Collection<String>, manifestPins: Collection<String>): CertVerdict {
        val apk = apkCerts.mapNotNull { Fingerprints.normalize(it) }.toSet()
        val installed = installedCerts.mapNotNull { Fingerprints.normalize(it) }.toSet()
        if (apk.isEmpty() || apk.size != apkCerts.size) return CertVerdict.APK_UNSIGNED
        if (installed.isEmpty()) return CertVerdict.INSTALLED_UNKNOWN
        if (apk != installed) return CertVerdict.MISMATCH_INSTALLED
        if (manifestPins.isNotEmpty()) {
            val pins = manifestPins.mapNotNull { Fingerprints.normalize(it) }.toSet()
            if (pins.isEmpty() || !pins.containsAll(apk)) return CertVerdict.MISMATCH_MANIFEST_PIN
        }
        return CertVerdict.OK
    }
}

/** What the platform reports about an APK file (PackageManager.getPackageArchiveInfo). */
data class ApkInfo(val packageName: String, val versionCode: Long, val signerSha256: Set<String>)

data class InstalledApp(val packageName: String, val versionCode: Long, val sdkInt: Int, val signerSha256: Set<String>)

/**
 * Checks done on the downloaded file before the installer is opened, in this order: size, SHA-256
 * (NFR-SAF-05), readable APK, package name, version equals the manifest entry, no downgrade, same signer.
 */
object ApkVerifier {
    fun verify(file: File, release: UpdateRelease, installed: InstalledApp, inspect: (File) -> ApkInfo?): UpdateError? {
        if (!file.isFile) return UpdateError.APK_UNREADABLE
        if (file.length() != release.apk.sizeBytes) return UpdateError.SIZE_MISMATCH
        val actual = try { Fingerprints.sha256(file) } catch (e: java.io.IOException) { return UpdateError.APK_UNREADABLE }
        if (!Fingerprints.same(actual, release.apk.sha256)) return UpdateError.HASH_MISMATCH
        val info = inspect(file) ?: return UpdateError.APK_UNREADABLE
        return verifyInfo(info, release, installed)
    }

    fun verifyInfo(info: ApkInfo, release: UpdateRelease, installed: InstalledApp): UpdateError? {
        if (info.packageName != installed.packageName) return UpdateError.WRONG_PACKAGE
        if (info.versionCode != release.versionCode) return UpdateError.VERSION_MISMATCH
        if (!Versions.isUpgrade(installed.versionCode, info.versionCode)) return UpdateError.DOWNGRADE
        return when (CertCheck.check(info.signerSha256, installed.signerSha256, release.signingCertSha256)) {
            CertVerdict.OK -> null
            else -> UpdateError.CERT_MISMATCH
        }
    }
}
