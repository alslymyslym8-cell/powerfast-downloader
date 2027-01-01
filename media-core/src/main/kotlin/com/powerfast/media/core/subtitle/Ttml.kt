package com.powerfast.media.core.subtitle

import kotlin.math.roundToLong

/**
 * TTML / DFXP reader. A small tolerant tokenizer is used instead of an XML parser, so no DTD or
 * external entity is ever resolved. Reads `<p>` (with `begin`/`end`/`dur`), nested `<span>`,
 * `<br/>`, timing offsets inherited from `<body>` and `<div>`, and italic/bold from tts attributes.
 */
internal object Ttml {
    private val ATTR = Regex("([A-Za-z_][\\w:.-]*)\\s*=\\s*(\"([^\"]*)\"|'([^']*)')")

    private fun local(name: String) = name.substringAfter(':')

    private class Timing(var frameRate: Double = 30.0, var subFrameRate: Double = 1.0, var tickRate: Double = 0.0)

    private fun time(expr: String?, t: Timing): Long? {
        val s = expr?.trim() ?: return null
        Regex("^(\\d+):(\\d{2}):(\\d{2})(?:\\.(\\d+)|:(\\d+)(?:\\.(\\d+))?)?$").matchEntire(s)?.let { m ->
            val g = m.groupValues
            var ms = g[1].toLong() * 3_600_000 + g[2].toLong() * 60_000 + g[3].toLong() * 1000
            if (g[4].isNotEmpty()) ms += ("0." + g[4]).toDouble().times(1000).roundToLong()
            if (g[5].isNotEmpty()) ms += ((g[5].toDouble() + (if (g[6].isNotEmpty()) g[6].toDouble() / t.subFrameRate else 0.0)) * 1000 / t.frameRate).roundToLong()
            return ms
        }
        Regex("^(\\d+(?:\\.\\d+)?)(h|m|s|ms|f|t)$").matchEntire(s)?.let { m ->
            val v = m.groupValues[1].toDouble()
            return when (m.groupValues[2]) {
                "h" -> v * 3_600_000
                "m" -> v * 60_000
                "s" -> v * 1000
                "ms" -> v
                "f" -> v * 1000 / t.frameRate
                else -> v * 1000 / (if (t.tickRate > 0) t.tickRate else t.frameRate * t.subFrameRate)
            }.roundToLong()
        }
        return null
    }

    fun parse(text: String): SubtitleDocument {
        val timing = Timing()
        val cues = ArrayList<Cue>()
        val meta = LinkedHashMap<String, String>()
        val italicStyles = HashSet<String>()
        val boldStyles = HashSet<String>()
        val offsets = ArrayList<Long>()      // begin offsets of open body/div elements
        val openTimed = ArrayList<Boolean>() // whether each open body/div pushed an offset
        var inP = false
        var pStart = 0L
        var pEnd = 0L
        val pText = StringBuilder()
        val spanClosers = ArrayList<String>()
        var untimed = 0
        var styled = false
        var inTitle = false

        var i = 0
        val n = text.length
        while (i < n) {
            val lt = text.indexOf('<', i)
            val chunk = if (lt < 0) text.substring(i) else text.substring(i, lt)
            if (chunk.isNotEmpty()) {
                if (inP) pText.append(Subtitles.decodeEntities(chunk).replace(Regex("\\s+"), " ").replace("<", "\u0001"))
                else if (inTitle) meta["title"] = Subtitles.decodeEntities(chunk).trim()
            }
            if (lt < 0) break
            if (text.startsWith("<!--", lt)) { i = text.indexOf("-->", lt + 4).let { if (it < 0) n else it + 3 }; continue }
            if (text.startsWith("<![CDATA[", lt)) {
                val e = text.indexOf("]]>", lt + 9).let { if (it < 0) n else it }
                if (inP) pText.append(text.substring(lt + 9, e).replace("<", "\u0001"))
                i = minOf(n, e + 3); continue
            }
            val gt = text.indexOf('>', lt + 1)
            if (gt < 0) break
            val inner = text.substring(lt + 1, gt)
            i = gt + 1
            if (inner.startsWith("?") || inner.startsWith("!")) continue
            val close = inner.startsWith("/")
            val selfClose = inner.endsWith("/")
            val body = inner.trim('/', ' ', '\n', '\t')
            val name = local(body.takeWhile { !it.isWhitespace() })
            val attrs = if (close) emptyMap() else ATTR.findAll(body).associate { local(it.groupValues[1]) to (it.groupValues[3].ifEmpty { it.groupValues[4] }) }
            when (name) {
                "tt" -> if (!close) {
                    attrs["frameRate"]?.toDoubleOrNull()?.let { if (it > 0) timing.frameRate = it }
                    attrs["frameRateMultiplier"]?.trim()?.split(Regex("\\s+"))?.let { p -> if (p.size == 2) { val a = p[0].toDoubleOrNull(); val b = p[1].toDoubleOrNull(); if (a != null && b != null && b > 0) timing.frameRate *= a / b } }
                    attrs["subFrameRate"]?.toDoubleOrNull()?.let { if (it > 0) timing.subFrameRate = it }
                    attrs["tickRate"]?.toDoubleOrNull()?.let { if (it > 0) timing.tickRate = it }
                    attrs["lang"]?.takeIf { it.isNotBlank() }?.let { meta["language"] = it }
                }
                "title" -> inTitle = !close && !selfClose
                "style" -> if (!close) {
                    val id = attrs["id"]
                    if (id != null) { if (attrs["fontStyle"] in setOf("italic", "oblique")) italicStyles += id; if (attrs["fontWeight"] == "bold") boldStyles += id }
                }
                "body", "div" -> if (close) {
                    if (openTimed.isNotEmpty() && openTimed.removeAt(openTimed.size - 1)) offsets.removeAt(offsets.size - 1)
                } else if (!selfClose) {
                    val b = time(attrs["begin"], timing)
                    openTimed += (b != null)
                    if (b != null) offsets += (offsets.lastOrNull() ?: 0L) + b
                }
                "p" -> if (!close) {
                    val base = offsets.lastOrNull() ?: 0L
                    val b = time(attrs["begin"], timing)
                    val e = time(attrs["end"], timing)
                    val d = time(attrs["dur"], timing)
                    if (b == null || (e == null && d == null)) { untimed++; inP = false } else {
                        inP = !selfClose; pStart = base + b; pEnd = if (e != null) base + e else pStart + d!!
                        pText.setLength(0); spanClosers.clear()
                        val (open, closer) = styleTags(attrs, italicStyles, boldStyles)
                        pText.append(open); if (closer.isNotEmpty()) spanClosers += closer
                    }
                } else if (inP) {
                    while (spanClosers.isNotEmpty()) pText.append(spanClosers.removeAt(spanClosers.size - 1))
                    val t = pText.toString().split('\n').joinToString("\n") { it.trim() }.replace("\u0001", "<")
                    cues += Cue(pStart, pEnd, Subtitles.tidy(t))
                    inP = false
                }
                "br" -> if (inP) pText.append('\n')
                "span" -> if (inP) {
                    if (close) { if (spanClosers.isNotEmpty()) pText.append(spanClosers.removeAt(spanClosers.size - 1)) } else if (!selfClose) {
                        val (open, closer) = styleTags(attrs, italicStyles, boldStyles)
                        if (attrs.keys.any { it in setOf("color", "backgroundColor", "fontSize", "fontFamily", "origin", "extent", "textAlign") }) styled = true
                        pText.append(open); spanClosers += closer
                    }
                }
                "region", "layout" -> if (!close) styled = true
            }
        }
        val notes = listOfNotNull(
            "regions, colours and fonts were dropped".takeIf { styled },
            "$untimed paragraph(s) without begin and end/dur were skipped".takeIf { untimed > 0 },
            "no cue found".takeIf { cues.isEmpty() },
        )
        return SubtitleDocument(SubtitleFormat.TTML, Subtitles.sorted(cues), meta, notes)
    }

    private fun styleTags(attrs: Map<String, String>, italicStyles: Set<String>, boldStyles: Set<String>): Pair<String, String> {
        val styleIds = attrs["style"]?.trim()?.split(Regex("\\s+")) ?: emptyList()
        val italic = attrs["fontStyle"] in setOf("italic", "oblique") || styleIds.any { it in italicStyles }
        val bold = attrs["fontWeight"] == "bold" || styleIds.any { it in boldStyles }
        return (if (italic) "<i>" else "") + (if (bold) "<b>" else "") to (if (bold) "</b>" else "") + (if (italic) "</i>" else "")
    }
}
