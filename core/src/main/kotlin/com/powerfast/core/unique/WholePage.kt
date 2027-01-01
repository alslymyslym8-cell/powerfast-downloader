package com.powerfast.core.unique

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.security.MessageDigest
import java.util.Base64
import java.util.zip.CRC32
import java.util.zip.Deflater

/** One part of a saved page (MHTML, the format Android's WebView writes). */
class PagePart(val url: String, val id: String?, val mime: String, val data: ByteArray)

object Mhtml {
    /** The parts of a page; the first one is the page itself. */
    fun parse(b: ByteArray): List<PagePart> {
        val (head, bodyAt) = headers(b, 0)
        val mark = Regex("boundary=\"?([^\";]+)\"?", RegexOption.IGNORE_CASE).find(head["content-type"].orEmpty())?.groupValues?.get(1) ?: throw IOException("not a saved page")
        val line = "--$mark".toByteArray(Charsets.ISO_8859_1)
        val out = ArrayList<PagePart>()
        var at = find(b, line, bodyAt)
        while (at >= 0) {
            val from = at + line.size
            if (from + 1 < b.size && b[from] == '-'.code.toByte() && b[from + 1] == '-'.code.toByte()) break
            val end = find(b, line, from).let { if (it < 0) b.size else it }
            val (h, dataAt) = headers(b, skipLine(b, from))
            // The line break before the boundary belongs to the boundary.
            var to = end
            if (to > dataAt && b[to - 1] == 10.toByte()) to--
            if (to > dataAt && b[to - 1] == 13.toByte()) to--
            if (to >= dataAt) {
                val raw = b.copyOfRange(dataAt, to)
                val data = when (h["content-transfer-encoding"]?.lowercase()) {
                    "base64" -> Base64.getMimeDecoder().decode(raw)
                    "quoted-printable" -> quoted(raw)
                    else -> raw
                }
                out += PagePart(h["content-location"].orEmpty(), h["content-id"]?.trim('<', '>'), h["content-type"].orEmpty().substringBefore(';').trim().lowercase(), data)
            }
            at = if (end >= b.size) -1 else end
        }
        if (out.isEmpty()) throw IOException("the saved page is empty")
        return out
    }

    private fun skipLine(b: ByteArray, at: Int): Int { var p = at; while (p < b.size && b[p] != 10.toByte()) p++; return p + 1 }

    private fun find(b: ByteArray, what: ByteArray, from: Int): Int {
        outer@ for (i in from..b.size - what.size) {
            if (i > 0 && b[i - 1] != 10.toByte()) continue
            for (k in what.indices) if (b[i + k] != what[k]) continue@outer
            return i
        }
        return -1
    }

    private fun headers(b: ByteArray, from: Int): Pair<Map<String, String>, Int> {
        val h = HashMap<String, String>()
        var p = from
        var key: String? = null
        while (p < b.size) {
            val e = skipLine(b, p)
            val l = String(b, p, minOf(e, b.size) - p, Charsets.ISO_8859_1).trimEnd('\r', '\n')
            p = minOf(e, b.size)
            if (l.isEmpty()) break
            if (l[0] == ' ' || l[0] == '\t') key?.let { h[it] = h[it] + l } else if (':' in l) { key = l.substringBefore(':').trim().lowercase(); h[key] = l.substringAfter(':').trim() }
        }
        return h to p
    }

    private fun quoted(b: ByteArray): ByteArray {
        val o = ByteArrayOutputStream(b.size)
        var i = 0
        while (i < b.size) {
            if (b[i] != '='.code.toByte()) { o.write(b[i++].toInt()); continue }
            if (i + 1 < b.size && (b[i + 1] == 13.toByte() || b[i + 1] == 10.toByte())) { i += if (b[i + 1] == 13.toByte() && i + 2 < b.size && b[i + 2] == 10.toByte()) 3 else 2; continue }
            val v = if (i + 2 < b.size) String(b, i + 1, 2, Charsets.ISO_8859_1).toIntOrNull(16) else null
            if (v != null) { o.write(v); i += 3 } else o.write(b[i++].toInt())
        }
        return o.toByteArray()
    }
}

/**
 * X22: a saved web page that is one file, opens in any browser without the app or the network, and is also a ZIP: give
 * it the ending .zip and every picture is there as a normal file. The idea comes from SingleFile; the format here is our own.
 *
 * The page is an HTML start with a small loader, then `<plaintext>`, then the ZIP. A browser reads the ZIP bytes as
 * text; only line ends and zero bytes change in that, and the loader undoes both. The saved page cannot run scripts or
 * load anything from the network.
 */
object WholePage {
    private class File(val name: String, val data: ByteArray)

    fun build(parts: List<PagePart>, title: String, savedAt: String): ByteArray {
        val main = parts.firstOrNull { it.mime == "text/html" || it.mime == "application/xhtml+xml" } ?: throw IOException("the saved page is empty")
        val names = HashMap<String, String>()
        val files = ArrayList<Pair<PagePart, String>>()
        files += main to "index.html"
        var n = 0
        for (p in parts) {
            if (p === main) continue
            val ext = EXT[p.mime] ?: p.url.substringBefore('?').substringAfterLast('/').substringAfterLast('.', "").takeIf { Regex("[A-Za-z0-9]{1,5}").matches(it) }?.lowercase() ?: "bin"
            val name = "files/${++n}.$ext"
            files += p to name
            if (p.url.isNotEmpty()) names.putIfAbsent(p.url.substringBefore('#'), name)
            p.id?.let { names["cid:$it"] = name }
        }
        return pack(files.map { (p, name) ->
            val up = if (name.startsWith("files/")) "" else "files/"
            fun local(u: String): String? = names[resolve(p.url, u)]?.let { up + it.removePrefix("files/") }
            val data = when (p.mime) {
                "text/css" -> css(String(p.data, Charsets.UTF_8), ::local).toByteArray()
                "text/html", "application/xhtml+xml" -> html(String(p.data, Charsets.UTF_8), ::local).toByteArray()
                else -> p.data
            }
            File(name, data)
        }, title, main.url, savedAt)
    }

    private fun resolve(base: String, u: String): String {
        val t = u.trim().substringBefore('#')
        if (Regex("^[A-Za-z][A-Za-z0-9+.-]*:").containsMatchIn(t)) return t
        return runCatching { java.net.URI(base).resolve(t).toString() }.getOrDefault(t)
    }

    private val CSS_URL = Regex("url\\(\\s*(?:\"([^\"]*)\"|'([^']*)'|([^)\"']*))\\s*\\)")
    private val CSS_IMPORT = Regex("@import\\s+(?:\"([^\"]*)\"|'([^']*)')")

    private fun css(s: String, local: (String) -> String?): String =
        CSS_IMPORT.replace(CSS_URL.replace(s) { m -> local(m.groupValues.drop(1).first { it.isNotEmpty() || m.groupValues.drop(1).all(String::isEmpty) })?.let { "url(\"$it\")" } ?: m.value }) { m ->
            local(m.groupValues[1] + m.groupValues[2])?.let { "@import \"$it\"" } ?: m.value
        }

    private fun un(s: String) = s.replace("&quot;", "\"").replace("&#39;", "'").replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&")
    private fun esc(s: String) = s.replace("&", "&amp;").replace("\"", "&quot;")

    private val SCRIPT = Regex("<script\\b.*?</script\\s*>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
    private val STYLE = Regex("(<style\\b[^>]*>)(.*?)(</style\\s*>)", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
    private val TAG = Regex("<[A-Za-z][^<>]*(?:\"[^\"]*\"[^<>]*|'[^']*'[^<>]*)*>")
    private val ATTR = Regex("(\\s)(src|href|poster|background|data|srcset|imagesrcset|style)(\\s*=\\s*)(?:\"([^\"]*)\"|'([^']*)')", RegexOption.IGNORE_CASE)

    private fun html(s: String, local: (String) -> String?): String {
        val noScript = SCRIPT.replace(s, "")
        val styled = STYLE.replace(noScript) { m -> m.groupValues[1] + css(m.groupValues[2], local) + m.groupValues[3] }
        return TAG.replace(styled) { t ->
            val isLink = Regex("^<(?:a|area)\\b", RegexOption.IGNORE_CASE).containsMatchIn(t.value)
            ATTR.replace(t.value) { m ->
                val name = m.groupValues[2].lowercase()
                val v = un(m.groupValues[4] + m.groupValues[5])
                val new = when {
                    name == "style" -> css(v, local)
                    name.endsWith("srcset") -> v.split(Regex(",\\s+")).joinToString(", ") { c -> val u = c.trim().substringBefore(' '); (local(u) ?: u) + c.trim().removePrefix(u) }
                    isLink -> v
                    else -> local(v) ?: v
                }
                if (new == v) m.value else "${m.groupValues[1]}${m.groupValues[2]}${m.groupValues[3]}\"${esc(new)}\""
            }
        }
    }

    private val EXT = mapOf(
        "text/css" to "css", "text/html" to "html", "image/png" to "png", "image/jpeg" to "jpg", "image/gif" to "gif", "image/webp" to "webp", "image/avif" to "avif",
        "image/svg+xml" to "svg", "image/x-icon" to "ico", "font/woff2" to "woff2", "font/woff" to "woff", "font/ttf" to "ttf", "video/mp4" to "mp4", "audio/mpeg" to "mp3",
    )

    private fun pack(files: List<File>, title: String, url: String, savedAt: String): ByteArray {
        val safeTitle = ascii(title.ifBlank { url })
        val hash = Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256").digest(LOADER.toByteArray(Charsets.US_ASCII)))
        val start = "<!doctype html><html><head><meta charset=windows-1252>" +
            "<meta http-equiv=\"Content-Security-Policy\" content=\"default-src 'none'; script-src 'sha256-$hash'; img-src data: blob:; style-src data: blob: 'unsafe-inline'; font-src data: blob:; media-src data: blob:; frame-src blob:\">" +
            "<meta name=viewport content=\"width=device-width\"><meta name=referrer content=no-referrer><title>$safeTitle</title>" +
            "<meta name=saved-from content=\"${ascii(url)}\"><meta name=saved-at content=\"${ascii(savedAt)}\">" +
            "</head><body><p id=pf-wait>Opening the saved page&#8230;</p><script>$LOADER</script><script type=pf-lines>"
        val mid = "</script><div hidden><plaintext>"
        // File data first: its line ends can be counted before the length of the start is known.
        val body = ByteArrayOutputStream()
        class Entry(val name: ByteArray, val at: Int, val crc: Long, val packed: Int, val size: Int, val method: Int)
        val entries = files.map { f ->
            val name = f.name.toByteArray()
            val small = deflate(f.data).takeIf { it.size < f.data.size }
            val crc = CRC32().apply { update(f.data) }.value
            Entry(name, body.size(), crc, (small ?: f.data).size, f.data.size, if (small != null) 8 else 0).also { e ->
                u32(body, 0x04034b50); common(body, e.method, e.crc, e.packed, e.size, name.size); u16(body, 0); body.write(name)
                body.write(small ?: f.data)
            }
        }
        val data = body.toByteArray()
        // The list at the end names absolute places, so the line table gets a fixed room that is filled up with spaces.
        val room = lineEnds(data).length + entries.size * 64 + 256
        val zipAt = start.length + room + mid.length
        val tail = ByteArrayOutputStream()
        for (e in entries) {
            u32(tail, 0x02014b50); u16(tail, 20); common(tail, e.method, e.crc, e.packed, e.size, e.name.size)
            u16(tail, 0); u16(tail, 0); u16(tail, 0); u16(tail, 0); u32(tail, 0); u32(tail, (zipAt + e.at).toLong()); tail.write(e.name)
        }
        val listSize = tail.size()
        u32(tail, 0x06054b50); u16(tail, 0); u16(tail, 0); u16(tail, entries.size); u16(tail, entries.size); u32(tail, listSize.toLong()); u32(tail, (zipAt + data.size).toLong()); u16(tail, 0)
        val zip = data + tail.toByteArray()
        val lines = lineEnds(zip)
        check(lines.length <= room)
        return (start + lines.padEnd(room) + mid).toByteArray(Charsets.ISO_8859_1) + zip
    }

    /** What every line end in the text form was in the bytes: n = LF, r = CR, c = CR LF. */
    private fun lineEnds(b: ByteArray): String = buildString {
        var i = 0
        while (i < b.size) {
            if (b[i] == 10.toByte()) append('n')
            else if (b[i] == 13.toByte()) { if (i + 1 < b.size && b[i + 1] == 10.toByte()) { append('c'); i++ } else append('r') }
            i++
        }
    }

    private fun ascii(s: String): String = buildString {
        s.take(500).codePoints().forEach { c -> if (c in 32..126 && c != '<'.code && c != '&'.code && c != '"'.code) append(c.toChar()) else append("&#$c;") }
    }

    private fun deflate(b: ByteArray): ByteArray {
        val d = Deflater(9, true)
        d.setInput(b); d.finish()
        val o = ByteArrayOutputStream(); val buf = ByteArray(64 * 1024)
        while (!d.finished()) o.write(buf, 0, d.deflate(buf))
        d.end()
        return o.toByteArray()
    }

    private fun common(o: ByteArrayOutputStream, method: Int, crc: Long, packed: Int, size: Int, name: Int) {
        u16(o, 20); u16(o, 0x800); u16(o, method); u16(o, 0); u16(o, 0x21); u32(o, crc); u32(o, packed.toLong()); u32(o, size.toLong()); u16(o, name)
    }

    private fun u16(o: ByteArrayOutputStream, v: Int) { o.write(v); o.write(v ushr 8) }
    private fun u32(o: ByteArrayOutputStream, v: Long) { u16(o, v.toInt() and 0xFFFF); u16(o, (v ushr 16).toInt() and 0xFFFF) }

    /** Plain ASCII; its hash is in the page's own security rule, so no other script can run. */
    private val LOADER = """
document.addEventListener('DOMContentLoaded',async()=>{try{
const t=document.querySelector('plaintext').textContent,L=document.querySelector('script[type=pf-lines]').textContent;
const all=new Uint8Array(256);for(let i=0;i<256;i++)all[i]=i;
const m=new Map([...new TextDecoder('windows-1252').decode(all)].map((c,i)=>[c.charCodeAt(0),i]));m.set(0xFFFD,0);
const b=new Uint8Array(t.length+L.length);let n=0,k=0;
for(let i=0;i<t.length;i++){const c=t.charCodeAt(i);if(c===10){const e=L[k++];if(e!=='n')b[n++]=13;if(e!=='r')b[n++]=10}else b[n++]=c<128?c:m.get(c)}
const v=new DataView(b.buffer,0,n),end=n-22,count=v.getUint16(end+10,true),base=v.getUint32(end+16,true)-(end-v.getUint32(end+12,true));
let p=end-v.getUint32(end+12,true);const files=new Map();
for(let i=0;i<count;i++){const len=v.getUint16(p+28,true),name=new TextDecoder().decode(b.subarray(p+46,p+46+len)),at=v.getUint32(p+42,true)-base;
const from=at+30+v.getUint16(at+26,true)+v.getUint16(at+28,true);let d=b.subarray(from,from+v.getUint32(p+20,true));
if(v.getUint16(p+10,true)===8)d=new Uint8Array(await new Response(new Blob([d]).stream().pipeThrough(new DecompressionStream('deflate-raw'))).arrayBuffer());
files.set(name,d);p+=46+len}
const types={css:'text/css',html:'text/html',png:'image/png',jpg:'image/jpeg',gif:'image/gif',webp:'image/webp',avif:'image/avif',svg:'image/svg+xml',ico:'image/x-icon',woff2:'font/woff2',woff:'font/woff',ttf:'font/ttf',mp4:'video/mp4',mp3:'audio/mpeg'};
const done=new Map(),busy=new Set();
const url=async name=>{if(done.has(name))return done.get(name);if(busy.has(name)||!files.has(name))return 'data:,';busy.add(name);
const ext=name.split('.').pop();let d=files.get(name);
if(ext==='css'||ext==='html')d=new TextEncoder().encode(await fix(new TextDecoder().decode(d),''));
const u=await new Promise(r=>{const f=new FileReader();f.onload=()=>r(f.result);f.readAsDataURL(new Blob([d],{type:types[ext]||''}))});
const out=ext==='html'?URL.createObjectURL(new Blob([d],{type:'text/html;charset=utf-8'})):u;done.set(name,out);busy.delete(name);return out};
const fix=async(s,pre)=>{const re=new RegExp('(["\'(, ]|&quot;)('+pre+')(\\d+\\.[a-z0-9]{1,5})(?=["\'), ]|&quot;)','g');let o='',q=0,x;
while((x=re.exec(s))){if(!files.has('files/'+x[3]))continue;o+=s.slice(q,x.index)+x[1]+await url('files/'+x[3]);q=re.lastIndex}return o+s.slice(q)};
const page=await fix(new TextDecoder().decode(files.get('index.html')),'files/');
const d=new DOMParser().parseFromString(page,'text/html');
document.documentElement.replaceWith(document.adoptNode(d.documentElement));
}catch(e){document.getElementById('pf-wait').textContent='This page could not be opened here. Change the ending of the file to .zip to read it. ('+e.message+')'}});
""".trim()
}
