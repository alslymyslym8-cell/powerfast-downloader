package com.powerfast.links

import com.powerfast.r3.common.Urls
import java.util.Base64

/** A link written in another manager's private scheme, decoded to what it really points at (B-0164). */
sealed class DecodedLink {
    data class Direct(val url: String, val fileName: String? = null, val referer: String? = null, val scheme: String) : DecodedLink()
    /** eDonkey link: recognised and shown; this app has no eD2k engine (Detection Only). */
    data class Ed2k(val fileName: String, val size: Long, val md4Hex: String) : DecodedLink()
    data class Magnet(val uri: String) : DecodedLink()
    data class Invalid(val reason: String) : DecodedLink()
}

object SchemeLinks {
    private val SAFE_TARGETS = setOf("http", "https", "ftp", "ftps", "sftp", "magnet", "ed2k")

    private fun b64(s: String): String? = try {
        val clean = s.trim().trimEnd('/').replace('-', '+').replace('_', '/')
        val bytes = Base64.getDecoder().decode(clean + "=".repeat((4 - clean.length % 4) % 4))
        val utf8 = String(bytes, Charsets.UTF_8)
        if (utf8.contains('\uFFFD')) String(bytes, charset("GBK")) else utf8
    } catch (_: Exception) { null }

    private fun wrap(inner: String, scheme: String, depth: Int): DecodedLink {
        val target = inner.trim()
        val s = Urls.scheme(target) ?: target.substringBefore(':', "").lowercase()
        return when {
            depth > 3 -> DecodedLink.Invalid("nested too deep")
            s in setOf("thunder", "flashget", "qqdl", "motrix") -> decode(target, depth + 1)
            s == "magnet" -> DecodedLink.Magnet(target)
            s == "ed2k" -> ed2k(target)
            s in SAFE_TARGETS -> DecodedLink.Direct(target, scheme = scheme)
            else -> DecodedLink.Invalid("the $scheme link points at an unsupported address")
        }
    }

    fun handles(link: String): Boolean = link.substringBefore(':', "").lowercase() in setOf("thunder", "flashget", "qqdl", "ed2k", "motrix")

    fun decode(link: String, depth: Int = 0): DecodedLink {
        val t = link.trim()
        val lower = t.lowercase()
        return when {
            lower.startsWith("thunder://") -> {
                val d = b64(t.substring(10)) ?: return DecodedLink.Invalid("not valid Base64")
                if (d.length < 4 || !d.startsWith("AA") || !d.endsWith("ZZ")) DecodedLink.Invalid("not a thunder link") else wrap(d.substring(2, d.length - 2), "thunder", depth)
            }
            lower.startsWith("flashget://") -> {
                val d = b64(t.substring(11).substringBefore('&')) ?: return DecodedLink.Invalid("not valid Base64")
                val tag = "[FLASHGET]"
                if (!d.startsWith(tag) || !d.endsWith(tag) || d.length < 2 * tag.length) DecodedLink.Invalid("not a flashget link") else wrap(d.substring(tag.length, d.length - tag.length), "flashget", depth)
            }
            lower.startsWith("qqdl://") -> wrap(b64(t.substring(7)) ?: return DecodedLink.Invalid("not valid Base64"), "qqdl", depth)
            lower.startsWith("ed2k://") -> ed2k(t)
            lower.startsWith("motrix://") -> {
                val q = t.substringAfter('?', "").split('&').filter { it.contains('=') }.associate { Urls.percentDecode(it.substringBefore('=')) to Urls.percentDecode(it.substringAfter('=')) }
                val uri = q["uri"] ?: q["url"] ?: return DecodedLink.Invalid("motrix link without uri")
                when (val w = wrap(uri, "motrix", depth)) {
                    is DecodedLink.Direct -> w.copy(fileName = q["out"], referer = q["referer"])
                    else -> w
                }
            }
            else -> DecodedLink.Invalid("unknown scheme")
        }
    }

    private fun ed2k(link: String): DecodedLink {
        val f = link.split('|')
        if (f.size < 5 || !f[1].equals("file", true)) return DecodedLink.Invalid("not an ed2k file link")
        val size = f[3].toLongOrNull() ?: return DecodedLink.Invalid("bad ed2k size")
        val hash = f[4].lowercase()
        if (hash.length != 32 || !hash.all { it in "0123456789abcdef" }) return DecodedLink.Invalid("bad ed2k hash")
        return DecodedLink.Ed2k(Urls.percentDecode(f[2]), size, hash)
    }
}
