package com.powerfast.browser.logic

/** A bookmark or folder for import and export (B-0186). Folders have url == null. */
data class BookmarkNode(
    val title: String,
    val url: String? = null,
    val children: List<BookmarkNode> = emptyList(),
    val addDateSeconds: Long? = null,
) {
    val isFolder: Boolean get() = url == null
    fun count(): Int = if (isFolder) children.sumOf { it.count() } else 1
}

/**
 * Netscape bookmark file format (the HTML format every browser imports and exports). Pure Kotlin.
 * Import accepts only http(s) bookmarks (bookmarklets are R2, B-0189); folders keep their order.
 */
object BookmarkHtml {
    fun export(roots: List<BookmarkNode>): String {
        val sb = StringBuilder()
        sb.append("<!DOCTYPE NETSCAPE-Bookmark-file-1>\n")
        sb.append("<!-- This is an automatically generated file. It will be read and overwritten. DO NOT EDIT! -->\n")
        sb.append("<META HTTP-EQUIV=\"Content-Type\" CONTENT=\"text/html; charset=UTF-8\">\n")
        sb.append("<TITLE>Bookmarks</TITLE>\n<H1>Bookmarks</H1>\n<DL><p>\n")
        for (n in roots) write(sb, n, 1)
        sb.append("</DL><p>\n")
        return sb.toString()
    }

    private fun write(sb: StringBuilder, n: BookmarkNode, depth: Int) {
        val pad = "    ".repeat(depth)
        val date = n.addDateSeconds?.let { " ADD_DATE=\"$it\"" }.orEmpty()
        if (n.isFolder) {
            sb.append(pad).append("<DT><H3").append(date).append('>').append(escape(n.title)).append("</H3>\n")
            sb.append(pad).append("<DL><p>\n")
            for (c in n.children) write(sb, c, depth + 1)
            sb.append(pad).append("</DL><p>\n")
        } else {
            sb.append(pad).append("<DT><A HREF=\"").append(escape(n.url!!)).append('"').append(date).append('>').append(escape(n.title)).append("</A>\n")
        }
    }

    private val TOKEN = Regex("<(/?)(DL|H3|A)\\b([^>]*)>", RegexOption.IGNORE_CASE)
    private val HREF = Regex("HREF\\s*=\\s*\"([^\"]*)\"", RegexOption.IGNORE_CASE)
    private val ADD_DATE = Regex("ADD_DATE\\s*=\\s*\"(\\d+)\"", RegexOption.IGNORE_CASE)

    private class Folder(val title: String, val addDate: Long?) { val children = ArrayList<BookmarkNode>() }

    fun import(html: String): List<BookmarkNode> {
        val root = Folder("", null)
        val stack = ArrayDeque<Folder>()
        var pendingFolder: Folder? = null
        var pos = 0
        while (true) {
            val m = TOKEN.find(html, pos) ?: break
            val closing = m.groupValues[1] == "/"
            val tag = m.groupValues[2].uppercase()
            val attrs = m.groupValues[3]
            pos = m.range.last + 1
            when {
                tag == "DL" && !closing -> {
                    val f = pendingFolder
                    if (f != null) { stack.addLast(f); pendingFolder = null } else if (stack.isEmpty()) stack.addLast(root) else stack.addLast(Folder("", null))
                }
                tag == "DL" && closing -> {
                    val done = stack.removeLastOrNull() ?: continue
                    if (done !== root) {
                        val parent = stack.lastOrNull() ?: root
                        parent.children.add(BookmarkNode(done.title, null, done.children.toList(), done.addDate))
                    }
                }
                tag == "H3" && !closing -> {
                    val end = html.indexOf("</H3", pos, ignoreCase = true).takeIf { it >= 0 } ?: html.length
                    pendingFolder = Folder(unescape(stripTags(html.substring(pos, end))).trim(), ADD_DATE.find(attrs)?.groupValues?.get(1)?.toLongOrNull())
                    pos = end
                }
                tag == "A" && !closing -> {
                    val end = html.indexOf("</A", pos, ignoreCase = true).takeIf { it >= 0 } ?: html.length
                    val href = HREF.find(attrs)?.groupValues?.get(1)?.let { unescape(it).trim() }
                    val title = unescape(stripTags(html.substring(pos, end))).trim()
                    pos = end
                    if (href != null && Urls.isHttp(href)) {
                        (stack.lastOrNull() ?: root).children.add(BookmarkNode(title.ifEmpty { href }, href, emptyList(), ADD_DATE.find(attrs)?.groupValues?.get(1)?.toLongOrNull()))
                    }
                }
            }
        }
        // Unclosed folders (truncated files) are kept.
        while (stack.isNotEmpty()) {
            val done = stack.removeLast()
            if (done !== root) (stack.lastOrNull() ?: root).children.add(BookmarkNode(done.title, null, done.children.toList(), done.addDate))
        }
        return root.children.toList()
    }

    private fun stripTags(s: String) = s.replace(Regex("<[^>]*>"), "")

    fun escape(s: String): String = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

    fun unescape(s: String): String = s
        .replace(Regex("&#(\\d{1,7});")) { m -> m.groupValues[1].toIntOrNull()?.let { String(Character.toChars(it.coerceIn(0, 0x10FFFF))) } ?: "" }
        .replace(Regex("&#[xX]([0-9a-fA-F]{1,6});")) { m -> m.groupValues[1].toIntOrNull(16)?.let { String(Character.toChars(it.coerceIn(0, 0x10FFFF))) } ?: "" }
        .replace("&quot;", "\"").replace("&#39;", "'").replace("&apos;", "'").replace("&lt;", "<").replace("&gt;", ">").replace("&nbsp;", " ").replace("&amp;", "&")
}
