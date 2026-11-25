package com.powerfast.discovery

/**
 * Support statuses with the exact names of Directive §22. Every status in a registry or adapter
 * descriptor must be evidence-based (Decision D-107 (2)):
 * - [FULLY_SUPPORTED] only after the capability's functional tests pass on an emulator or a device.
 *   No such run exists yet, so nothing in this module claims it.
 * - JVM unit tests in CI cap a capability at [PARTIALLY_SUPPORTED].
 * - Anything without a passing test that exercises it is at most [DETECTION_ONLY] or [UNSUPPORTED].
 */
enum class SupportStatus(val label: String) {
    FULLY_SUPPORTED("Fully Supported"),
    PARTIALLY_SUPPORTED("Partially Supported"),
    DETECTION_ONLY("Detection Only"),
    ANALYSIS_ONLY("Analysis Only"),
    REQUIRES_EXTERNAL_DEPENDENCY("Requires External Dependency"),
    REQUIRES_AUTHORIZED_AUTHENTICATION("Requires Authorized Authentication"),
    REQUIRES_SPECIALIZED_HARDWARE("Requires Specialized Hardware"),
    PROTECTED_NOT_DOWNLOADABLE("Protected / Not Downloadable"),
    UNSUPPORTED("Unsupported"),
    UNKNOWN("Unknown"),
    ;

    /** True for the two statuses that claim a working, tested implementation. */
    val isWorking: Boolean get() = this == FULLY_SUPPORTED || this == PARTIALLY_SUPPORTED

    companion object {
        fun fromLabel(label: String): SupportStatus =
            entries.firstOrNull { it.label == label.trim() }
                ?: throw IllegalArgumentException("Not a Directive §22 support status: '$label'")
    }
}

/**
 * Capabilities kept separate (Directive §12.2, §13): a resource may be detectable without being
 * downloadable, downloadable without being playable, playable without being exportable.
 */
enum class Capability { DETECT, ANALYSE, DOWNLOAD, RESUME, PROCESS, VALIDATE, PLAY, EXPORT }

/** Detection methods of Directive §2.1 that this module implements, used to label evidence. */
enum class DetectionMethod {
    MAGIC_BYTES,
    STRUCTURAL,
    ZIP_ENTRIES,
    TEXT_SNIFF,
    MANIFEST,
    CONTENT_TYPE,
    CONTENT_DISPOSITION,
    URL_EXTENSION,
    REDIRECT,
    PARENT_REFINEMENT,
    HTTP_STATUS,
    HTTP_HEADER,
    PROTOCOL,
    ADAPTER,
}

/** The seven protection classes of Directive §7.5 (exact names). */
enum class ProtectionClass(val label: String) {
    UNENCRYPTED("Unencrypted"),
    ENCRYPTED_AUTHORIZED_KEY_ACCESS("Encrypted with authorized key access"),
    DRM_PROTECTED("DRM protected"),
    REQUIRES_LICENSE("Requires license"),
    AUTHENTICATION_REQUIRED("Authentication required"),
    UNSUPPORTED_ENCRYPTION("Unsupported encryption"),
    UNKNOWN_PROTECTION_MECHANISM("Unknown protection mechanism"),
    ;

    companion object {
        fun fromLabel(label: String): ProtectionClass =
            entries.firstOrNull { it.label == label.trim() }
                ?: throw IllegalArgumentException("Not a Directive §7.5 protection class: '$label'")
    }
}
