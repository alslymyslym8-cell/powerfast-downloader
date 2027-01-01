package com.powerfast.browser.logic

/**
 * Script hit test for long presses that WebView's own hit test cannot type (BUG-BROWSER-0.3.0 #5).
 * `WebView.getHitTestResult()` answers UNKNOWN_TYPE when the image lies under a transparent overlay, is a CSS
 * background, or the press is on a `<video>`; the long press then did nothing. The script reads only the
 * element stack under the finger (image, link and media URLs) and changes nothing on the page.
 */
object LongPressScript {
    /** [xPx]/[yPx]: the touch point in WebView view pixels. */
    fun script(xPx: Float, yPx: Float): String {
        val x = if (xPx.isFinite()) xPx.coerceAtLeast(0f) else 0f
        val y = if (yPx.isFinite()) yPx.coerceAtLeast(0f) else 0f
        return """(function(x,y){try{
var vv=window.visualViewport,dpr=window.devicePixelRatio||1,cx=x/dpr,cy=y/dpr;
if(vv){cx=cx/vv.scale+vv.offsetLeft;cy=cy/vv.scale+vv.offsetTop;}
var list=document.elementsFromPoint?document.elementsFromPoint(cx,cy):[document.elementFromPoint(cx,cy)];
function abs(u){try{return new URL(String(u),location.href).href;}catch(e){return null;}}
var img=null,link=null,media=null;
for(var i=0;i<list.length&&i<12;i++){var el=list[i];if(!el||!el.tagName)continue;var tn=el.tagName;
if(!media&&(tn==='VIDEO'||tn==='AUDIO')){var s=el.currentSrc||el.src;if(!s){var so=el.querySelector('source[src]');if(so)s=so.src;}if(s)media=abs(s);}
if(!img&&tn==='IMG'){var s2=el.currentSrc||el.src;if(s2)img=abs(s2);}
if(!img&&tn!=='HTML'&&tn!=='BODY'&&tn!=='VIDEO'){var bg=getComputedStyle(el).backgroundImage;var m=bg&&/url\(["']?([^"')]+)["']?\)/.exec(bg);if(m)img=abs(m[1]);}
if(!link&&el.closest){var a=el.closest('a[href]');if(a)link=a.href;}}
return JSON.stringify({i:img,l:link,m:media});}catch(e){return null;}})($x,$y)"""
    }

    /**
     * Parses the value `evaluateJavascript` hands back (the script's string, JSON-encoded once more).
     * Returns null when nothing useful was hit. Only http(s) links, http(s)/data: images and http(s)/blob: media.
     */
    fun parse(raw: String?, pageUrl: String?): com.powerfast.browser.engine.HitInfo? {
        if (raw == null || raw.length > 20_000) return null
        val inner = unquote(raw.trim()) ?: return null
        val map = HashMap<String, String?>()
        Regex("\"([ilm])\"\\s*:\\s*(null|\"((?:[^\"\\\\]|\\\\.)*)\")").findAll(inner).forEach { m ->
            map[m.groupValues[1]] = if (m.groupValues[2] == "null") null else unescape(m.groupValues[3])
        }
        fun ok(v: String?, vararg schemes: String) = v?.takeIf { u -> u.length <= 8192 && schemes.any { u.startsWith(it, ignoreCase = true) } }
        val image = ok(map["i"], "http://", "https://", "data:")
        val link = ok(map["l"], "http://", "https://")
        val media = ok(map["m"], "http://", "https://", "blob:")
        if (image == null && link == null && media == null) return null
        return com.powerfast.browser.engine.HitInfo(link, image, pageUrl, media)
    }

    /** `"\"{...}\""` → `{...}`; a bare object is accepted as is; "null" → null. */
    private fun unquote(s: String): String? {
        if (s == "null" || s.isEmpty()) return null
        if (s.startsWith("{")) return s
        if (s.length < 2 || !s.startsWith("\"") || !s.endsWith("\"")) return null
        return unescape(s.substring(1, s.length - 1))
    }

    private fun unescape(s: String): String {
        if (!s.contains('\\')) return s
        val sb = StringBuilder()
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c == '\\' && i + 1 < s.length) {
                when (val n = s[i + 1]) {
                    'n' -> sb.append('\n'); 't' -> sb.append('\t'); 'r' -> sb.append('\r'); 'b' -> sb.append('\b'); 'f' -> sb.append('\u000c')
                    'u' -> if (i + 5 < s.length) { s.substring(i + 2, i + 6).toIntOrNull(16)?.let { sb.append(it.toChar()) }; i += 4 }
                    else -> sb.append(n)
                }
                i += 2
            } else { sb.append(c); i++ }
        }
        return sb.toString()
    }
}
