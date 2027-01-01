package com.powerfast.core.unique

/**
 * R24: addresses where a larger version of an image usually is, best first. Written from the public URL forms of each
 * service. They are guesses: the caller checks that the address answers with an image that is really larger.
 */
object LargestImage {
    private class Rule(val host: Regex, val from: Regex, val to: String)

    private fun host(s: String) = Regex("(^|\\.)(?:$s)$")

    private val RULES = listOf(
        Rule(host("twimg\\.com"), Regex("([?&]name=)[a-z0-9]+"), "$1orig"),
        Rule(host("twimg\\.com"), Regex("(\\.(?:jpe?g|png|webp)):(?:small|medium|large|thumb)$"), "$1:orig"),
        Rule(host("twimg\\.com"), Regex("(/profile_images/.+)_(?:normal|bigger|mini|\\d+x\\d+)(\\.\\w+)$"), "$1$2"),
        Rule(host("(?:googleusercontent|ggpht)\\.com"), Regex("=(?:[swh]\\d+|w\\d+-h\\d+)[-a-zA-Z0-9]*$"), "=s0"),
        Rule(host("(?:googleusercontent|ggpht)\\.com"), Regex("/(?:[swh]\\d+|w\\d+-h\\d+)(?:-[a-z0-9]+)*/([^/]+)$"), "/s0/$1"),
        Rule(host("blogspot\\.com"), Regex("/(?:[swh]\\d+|w\\d+-h\\d+)(?:-[a-z0-9]+)*/([^/]+)$"), "/s0/$1"),
        Rule(host("(?:ytimg\\.com|img\\.youtube\\.com)"), Regex("/(?:hq|mq|sd)?default(\\.\\w+).*$"), "/maxresdefault$1"),
        Rule(host("pinimg\\.com"), Regex("^(https?://[^/]+)/(?:\\d+x\\d*(?:_RS)?|\\d+x)/"), "$1/originals/"),
        Rule(host("preview\\.redd\\.it"), Regex("^https?://preview\\.redd\\.it/(?:[^/?]*-v0-)?([^/?]+)\\?.*$"), "https://i.redd.it/$1"),
        Rule(host("wikimedia\\.org"), Regex("/thumb/(.+)/[^/]+$"), "/$1"),
        Rule(host("imgur\\.com"), Regex("^(https?://[^/]+/[A-Za-z0-9]{7})[sbtmlhg](\\.\\w+)$"), "$1$2"),
        Rule(host("cdn\\.shopify\\.com"), Regex("_(?:\\d+x\\d*|x\\d+|pico|icon|thumb|small|compact|medium|large|grande)(?:_crop_\\w+)?(?:@\\dx)?(\\.\\w+(?:\\?.*)?)$"), "$1"),
        Rule(host("cloudinary\\.com"), Regex("/upload/(?:[a-z]{1,3}_[^/]+/)+"), "/upload/"),
        Rule(host("media-amazon\\.com|images-amazon\\.com"), Regex("\\._[^/]+_(\\.\\w+)$"), "$1"),
        Rule(host("staticflickr\\.com"), Regex("_[sqtmnwzcb](\\.\\w+)$"), "_b$1"),
        Rule(host("dribbble\\.com"), Regex("_(?:\\d+x|teaser|still)(\\.\\w+)(?:\\?.*)?$"), "$1"),
        Rule(host("alicdn\\.com"), Regex("(\\.(?:jpe?g|png|webp))_.*$"), "$1"),
        // WordPress and many shops: name-300x200.jpg next to name.jpg, and the "scaled" copy of a large upload.
        Rule(Regex(""), Regex("-\\d{2,4}x\\d{2,4}(\\.(?:jpe?g|png|webp|gif|avif)(?:\\?.*)?)$", RegexOption.IGNORE_CASE), "$1"),
        Rule(Regex(""), Regex("-scaled(\\.(?:jpe?g|png|webp)(?:\\?.*)?)$", RegexOption.IGNORE_CASE), "$1"),
    )

    private val SIZE_PARAMS = setOf("w", "h", "width", "height", "resize", "fit", "crop", "quality", "q", "size", "maxwidth", "maxheight", "dpr", "imwidth", "zoom")

    fun candidates(url: String): List<String> {
        val m = Regex("^https?://([^/?#]+)[^#]*").find(url) ?: return emptyList()
        val clean = m.value
        val h = m.groupValues[1].substringAfterLast('@').substringBefore(':').lowercase()
        val out = LinkedHashSet<String>()
        for (r in RULES) if (r.host.containsMatchIn(h)) {
            val n = r.from.replace(clean, r.to)
            if (n != clean) out += n
        }
        // Resizing by query: drop only the size parameters, and only when nothing looks like a signature.
        val q = clean.substringAfter('?', "")
        if (q.isNotEmpty() && com.powerfast.core.util.Redactor.redact(clean) == clean) {
            val kept = q.split('&').filter { it.substringBefore('=').lowercase() !in SIZE_PARAMS }
            if (kept.size < q.split('&').size) out += clean.substringBefore('?') + if (kept.isEmpty()) "" else "?" + kept.joinToString("&")
        }
        return out.toList()
    }
}
