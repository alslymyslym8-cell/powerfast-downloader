package com.powerfast.discovery.detect

import com.powerfast.discovery.DetectionMethod

/** One piece of content evidence for one format, produced by a detector. */
data class Finding(
    val formatId: String,
    val confidence: Double,
    val method: DetectionMethod,
    val detail: String,
    /** False when the finding comes from an unverified (evidence class F) signature rule. */
    val verified: Boolean = true,
)

/** Inputs every content detector sees. [head] may be shorter than requested (truncated input). */
class ContentInput(
    val head: ByteArray,
    val tail: ByteArray?,
    val totalSize: Long?,
    val zipEntries: List<String>?,
) {
    /** True when [head] holds the whole resource, so it can also serve as the tail. */
    val headIsWhole: Boolean get() = totalSize != null && totalSize == head.size.toLong()
    val effectiveTail: ByteArray? get() = tail ?: if (headIsWhole) head else null
}

/** A content detector built into this module. [producedFormatIds] is checked against the registry by tests. */
interface ContentDetector {
    val id: String
    val producedFormatIds: Set<String>
    fun detect(input: ContentInput): List<Finding>
}
