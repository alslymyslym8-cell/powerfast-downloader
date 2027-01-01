package com.powerfast.core.unique

import com.powerfast.core.util.Json
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.OutputStream
import java.util.zip.CRC32
import java.util.zip.Deflater

/** R23: a picture that a viewer shows in small tiles, described so that it can be joined at full size. */
class DeepZoom(val width: Int, val height: Int, private val tileW: Int, private val tileH: Int, private val overlap: Int, private val urlOf: (Int, Int) -> String) {
    class Tile(val url: String, /** Where the picture of the tile goes. */ val x: Int, val y: Int, val width: Int, val height: Int)

    val cols get() = (width + tileW - 1) / tileW
    val rows get() = (height + tileH - 1) / tileH
    val rowHeight get() = tileH

    /** The tiles of one row; with an overlap they lie a few pixels over each other. */
    fun row(r: Int): List<Tile> = (0 until cols).map { c ->
        val x = c * tileW - if (c > 0) overlap else 0
        val y = r * tileH - if (r > 0) overlap else 0
        Tile(urlOf(c, r), x, y, minOf((c + 1) * tileW + overlap, width) - x, minOf((r + 1) * tileH + overlap, height) - y)
    }

    companion object {
        /** True for the address of a picture description this class can read. */
        fun isDescription(url: String): Boolean {
            val p = url.substringBefore('#').substringBefore('?').lowercase()
            return p.endsWith("/info.json") || p.endsWith(".dzi") || p.endsWith("/imageproperties.xml")
        }

        fun parse(url: String, text: String): DeepZoom {
            val clean = url.substringBefore('#')
            val path = clean.substringBefore('?')
            val query = clean.substring(path.length)
            val d = when {
                text.trimStart().startsWith("{") -> iiif(path, text)
                Regex("<IMAGE_PROPERTIES", RegexOption.IGNORE_CASE).containsMatchIn(text) -> zoomify(path, query, text)
                Regex("<Image[\\s>]").containsMatchIn(text) -> dzi(path, query, text)
                else -> throw IOException("not a zoomable picture")
            }
            if (d.width <= 0 || d.height <= 0 || d.width.toLong() * d.height > 4_000_000_000L || d.cols.toLong() * d.rows > 100_000) throw IOException("the picture is too large")
            return d
        }

        private fun attr(text: String, name: String): String? = Regex("\\b$name\\s*=\\s*[\"']([^\"']*)[\"']", RegexOption.IGNORE_CASE).find(text)?.groupValues?.get(1)
        private fun num(text: String, name: String): Int = attr(text, name)?.trim()?.toIntOrNull()?.takeIf { it > 0 } ?: throw IOException("the picture description has no $name")

        private fun dzi(path: String, query: String, text: String): DeepZoom {
            val w = num(text, "Width"); val h = num(text, "Height"); val ts = num(text, "TileSize")
            val overlap = attr(text, "Overlap")?.toIntOrNull()?.takeIf { it in 0..64 } ?: 0
            val format = attr(text, "Format")?.takeIf { Regex("[A-Za-z0-9]{2,5}").matches(it) } ?: "jpg"
            val level = 32 - Integer.numberOfLeadingZeros(maxOf(w, h) - 1)
            val base = path.replace(Regex("\\.(?:dzi|xml)$", RegexOption.IGNORE_CASE), "") + "_files"
            return DeepZoom(w, h, ts, ts, overlap) { c, r -> "$base/$level/${c}_$r.$format$query" }
        }

        private fun zoomify(path: String, query: String, text: String): DeepZoom {
            val w = num(text, "WIDTH"); val h = num(text, "HEIGHT"); val ts = num(text, "TILESIZE")
            if (ts < 16) throw IOException("the picture is too large")
            // Tiles are numbered from the smallest level up, 256 in a folder.
            val levels = ArrayList<Pair<Int, Int>>()
            var t = ts.toLong()
            while (true) {
                levels += ((w + t - 1) / t).toInt() to ((h + t - 1) / t).toInt()
                if (w <= t && h <= t) break
                t *= 2
            }
            val before = levels.drop(1).sumOf { it.first.toLong() * it.second }
            val z = levels.size - 1
            val across = levels[0].first
            val base = path.substringBeforeLast('/')
            return DeepZoom(w, h, ts, ts, 0) { c, r -> "$base/TileGroup${(before + r.toLong() * across + c) / 256}/$z-$c-$r.jpg$query" }
        }

        private fun iiif(path: String, text: String): DeepZoom {
            @Suppress("UNCHECKED_CAST")
            val j = Json.parse(text) as? Map<String, Any?> ?: throw IOException("not a zoomable picture")
            fun int(m: Map<String, Any?>, k: String) = (m[k] as? Number)?.toInt()?.takeIf { it > 0 }
            val w = int(j, "width") ?: throw IOException("the picture description has no width")
            val h = int(j, "height") ?: throw IOException("the picture description has no height")
            val context = j["@context"].toString()
            val v3 = "image/3" in context
            val v1 = "image-api/1" in context || "stanford" in context
            @Suppress("UNCHECKED_CAST")
            val tile = (j["tiles"] as? List<Any?>)?.firstOrNull() as? Map<String, Any?>
            val limit = int(j, "maxWidth") ?: Int.MAX_VALUE
            val tw = minOf(tile?.let { int(it, "width") } ?: int(j, "tile_width") ?: 1024, limit)
            val th = minOf(tile?.let { int(it, "height") ?: int(it, "width") } ?: int(j, "tile_height") ?: 1024, int(j, "maxHeight") ?: limit)
            if (tw < 16 || th < 16) throw IOException("the picture is too large")
            // The address the description came from is used, not the one it names: that one is often wrong behind a proxy.
            val base = path.substringBeforeLast('/')
            val quality = if (v1) "native" else "default"
            return DeepZoom(w, h, tw, th, 0) { c, r ->
                val x = c * tw; val y = r * th
                val rw = minOf(tw, w - x); val rh = minOf(th, h - y)
                "$base/$x,$y,$rw,$rh/${if (v3) "$rw,$rh" else "$rw,"}/0/$quality.jpg"
            }
        }
    }
}

/** Writes a PNG line by line, so the size of a picture is not limited by memory. */
class PngWriter(private val out: OutputStream, private val width: Int, height: Int) {
    private val deflater = Deflater(6)
    private val line = ByteArray(width * 3 + 1)
    private var left = height
    private val pending = ByteArrayOutputStream()
    private val buf = ByteArray(64 * 1024)

    init {
        out.write(byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A))
        val h = ByteArrayOutputStream()
        with(Be) { h.p32(width.toLong()); h.p32(height.toLong()) }
        h.write(byteArrayOf(8, 2, 0, 0, 0))
        chunk("IHDR", h.toByteArray())
    }

    /** One line of red, green, blue bytes starting at [at]. */
    fun line(rgb: ByteArray, at: Int) {
        check(left-- > 0)
        line[0] = 1
        for (i in 0 until width * 3) line[i + 1] = (rgb[at + i] - if (i >= 3) rgb[at + i - 3] else 0).toByte()
        deflater.setInput(line)
        drain()
        if (left == 0) {
            deflater.finish()
            drain()
            deflater.end()
            if (pending.size() > 0) chunk("IDAT", pending.toByteArray())
            chunk("IEND", ByteArray(0))
            out.flush()
        }
    }

    private fun drain() {
        while (true) {
            val n = deflater.deflate(buf)
            if (n <= 0) break
            pending.write(buf, 0, n)
            if (pending.size() > 256 * 1024) { chunk("IDAT", pending.toByteArray()); pending.reset() }
        }
    }

    private fun chunk(type: String, data: ByteArray) {
        val b = ByteArrayOutputStream()
        val t = type.toByteArray(Charsets.US_ASCII)
        val crc = CRC32().apply { update(t); update(data) }
        with(Be) { b.p32(data.size.toLong()); b.write(t); b.write(data); b.p32(crc.value) }
        out.write(b.toByteArray())
    }
}
