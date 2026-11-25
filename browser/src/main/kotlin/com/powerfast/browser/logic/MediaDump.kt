package com.powerfast.browser.logic

import com.powerfast.browser.engine.HitInfo

/**
 * Plain JSON view of the selected tab's detected media, for the debug-only test receiver that the emulator
 * test (branch e2e-media) reads with `adb shell am broadcast` (BUG-BROWSER-0.3.0, docs/bugs/BROWSER_MEDIA_0.3.0.md).
 * URLs are redacted (D-105 rule 17); no cookies or headers are ever part of it.
 */
object MediaDump {
    fun json(
        pageUrl: String?,
        capture: Boolean,
        downloadsConnected: Boolean,
        badge: Int,
        items: List<CapturedItem>,
        pageUsesEme: Boolean,
        mseSeen: Boolean,
        longPress: HitInfo?,
    ): String {
        val sb = StringBuilder("{")
        sb.append("\"page\":").append(str(pageUrl?.let { Redact.url(it) }))
        sb.append(",\"capture\":").append(capture)
        sb.append(",\"downloadsConnected\":").append(downloadsConnected)
        sb.append(",\"badge\":").append(badge)
        sb.append(",\"eme\":").append(pageUsesEme)
        sb.append(",\"mse\":").append(mseSeen)
        sb.append(",\"items\":[")
        items.forEachIndexed { i, it ->
            if (i > 0) sb.append(',')
            sb.append("{\"url\":").append(str(Redact.url(it.url)))
            sb.append(",\"kind\":").append(str(it.kind.name))
            sb.append(",\"role\":").append(str(it.role.name))
            sb.append(",\"top\":").append(it.parentUrl == null)
            sb.append(",\"downloadable\":").append(it.downloadable)
            sb.append(",\"drm\":").append(str(it.drmClass.name))
            sb.append(",\"methods\":[").append(it.methods.joinToString(",") { m -> str(m.name) }).append(']')
            sb.append('}')
        }
        sb.append("],\"longPress\":")
        if (longPress == null) sb.append("null") else {
            sb.append("{\"link\":").append(str(longPress.linkUrl?.let { Redact.url(it) }))
            sb.append(",\"image\":").append(str(longPress.imageUrl?.let { if (it.startsWith("data:", true)) "data:" else Redact.url(it) }))
            sb.append(",\"media\":").append(str(longPress.mediaUrl?.let { if (it.startsWith("blob:", true)) "blob:" else Redact.url(it) }))
            sb.append('}')
        }
        return sb.append('}').toString()
    }

    fun str(v: String?): String {
        if (v == null) return "null"
        val sb = StringBuilder("\"")
        for (c in v) when {
            c == '"' -> sb.append("\\\"")
            c == '\\' -> sb.append("\\\\")
            c == '\n' -> sb.append("\\n")
            c == '\r' -> sb.append("\\r")
            c == '\t' -> sb.append("\\t")
            c < ' ' -> sb.append(String.format(java.util.Locale.ROOT, "\\u%04x", c.code))
            else -> sb.append(c)
        }
        return sb.append('"').toString()
    }
}
