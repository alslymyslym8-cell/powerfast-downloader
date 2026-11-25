package com.powerfast.plugins.net

import org.w3c.dom.Element
import org.w3c.dom.Node
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Small safe XML reader for feeds and API answers (RSS, Atom, OPDS, OAI-PMH, arXiv, S3 lists).
 * Documents with a DOCTYPE or entity declaration are refused before parsing, so external entities
 * and entity expansion cannot happen on any platform parser (JVM or Android).
 */
object Xml {
    const val MAX_BYTES = 8 shl 20

    fun parse(bytes: ByteArray): Element {
        if (bytes.size > MAX_BYTES) throw SourceException("xml-too-large", "XML document is too large")
        val head = String(bytes, 0, minOf(bytes.size, 4096), Charsets.ISO_8859_1)
        if (head.contains("<!DOCTYPE", ignoreCase = true) || head.contains("<!ENTITY", ignoreCase = true)) {
            throw SourceException("xml-doctype", "XML with a DOCTYPE is not accepted")
        }
        val f = DocumentBuilderFactory.newInstance()
        f.isNamespaceAware = true
        try { f.isExpandEntityReferences = false } catch (e: Exception) { }
        try { f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) } catch (e: Exception) { }
        try { f.setFeature("http://xml.org/sax/features/external-general-entities", false) } catch (e: Exception) { }
        try { f.setFeature("http://xml.org/sax/features/external-parameter-entities", false) } catch (e: Exception) { }
        return try {
            val b = f.newDocumentBuilder()
            b.setErrorHandler(null)
            b.parse(ByteArrayInputStream(bytes)).documentElement
        } catch (e: SourceException) { throw e } catch (e: Exception) {
            throw SourceException("xml-invalid", "XML could not be parsed")
        }
    }

    fun parse(text: String): Element = parse(text.toByteArray(Charsets.UTF_8))
}

/** Local name without prefix, lower-case free. */
val Element.local: String get() = localName ?: tagName.substringAfter(':')

fun Element.children(): List<Element> {
    val out = ArrayList<Element>()
    var n: Node? = firstChild
    while (n != null) { if (n is Element) out += n; n = n.nextSibling }
    return out
}

fun Element.children(localName: String): List<Element> = children().filter { it.local == localName }
fun Element.child(localName: String): Element? = children().firstOrNull { it.local == localName }
fun Element.childText(localName: String): String? = child(localName)?.textContent?.trim()?.takeIf { it.isNotEmpty() }
fun Element.attrOrNull(name: String): String? = if (hasAttribute(name)) getAttribute(name).trim().takeIf { it.isNotEmpty() } else null

/** First descendant path, e.g. path("metadata", "dc", "title"). */
fun Element.path(vararg names: String): Element? {
    var e: Element? = this
    for (n in names) e = e?.child(n) ?: return null
    return e
}

fun Element.descendants(localName: String): List<Element> {
    val out = ArrayList<Element>()
    fun walk(e: Element) { for (c in e.children()) { if (c.local == localName) out += c; walk(c) } }
    walk(this)
    return out
}
