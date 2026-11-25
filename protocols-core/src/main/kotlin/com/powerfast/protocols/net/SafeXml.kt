package com.powerfast.protocols.net

import com.powerfast.protocols.ProtocolViolationException
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory

/**
 * XML from a server or a downloaded file is untrusted. A document with a DOCTYPE is refused outright
 * (no entity expansion, no external entities, no "billion laughs"), on every platform, before the parser
 * sees it; the parser features are set as well where the platform has them (Android's parser lacks some).
 */
object SafeXml {
    const val MAX_BYTES = 16 * 1024 * 1024

    fun parse(bytes: ByteArray): Document {
        if (bytes.size > MAX_BYTES) throw ProtocolViolationException("XML document larger than ${MAX_BYTES / (1024 * 1024)} MiB")
        if (containsDoctype(bytes)) throw ProtocolViolationException("XML with a DOCTYPE is refused")
        val f = DocumentBuilderFactory.newInstance()
        f.isNamespaceAware = true
        f.isExpandEntityReferences = false
        for ((feature, value) in listOf(
            "http://apache.org/xml/features/disallow-doctype-decl" to true,
            "http://xml.org/sax/features/external-general-entities" to false,
            "http://xml.org/sax/features/external-parameter-entities" to false,
            "http://apache.org/xml/features/nonvalidating/load-external-dtd" to false,
        )) {
            try { f.setFeature(feature, value) } catch (_: Exception) { /* not offered by this parser; the DOCTYPE check above already refused */ }
        }
        try { f.isXIncludeAware = false } catch (_: UnsupportedOperationException) { }
        val builder = f.newDocumentBuilder()
        builder.setEntityResolver { _, _ -> org.xml.sax.InputSource(java.io.StringReader("")) }
        builder.setErrorHandler(null)
        return try {
            builder.parse(ByteArrayInputStream(bytes))
        } catch (e: org.xml.sax.SAXException) {
            throw ProtocolViolationException("malformed XML")
        }
    }

    /** Looks for `<!DOCTYPE` in the common encodings (UTF-8/ASCII-compatible and UTF-16). */
    private fun containsDoctype(bytes: ByteArray): Boolean {
        val ascii = String(bytes, Charsets.ISO_8859_1)
        if (ascii.contains("<!DOCTYPE", ignoreCase = true)) return true
        val squeezed = ascii.replace("\u0000", "")
        return squeezed.contains("<!DOCTYPE", ignoreCase = true)
    }

    fun children(parent: Node, ns: String?, local: String): List<Element> {
        val out = ArrayList<Element>()
        var n = parent.firstChild
        while (n != null) {
            if (n is Element && n.localName == local && (ns == null || n.namespaceURI == ns)) out += n
            n = n.nextSibling
        }
        return out
    }

    fun child(parent: Node, ns: String?, local: String): Element? = children(parent, ns, local).firstOrNull()

    fun text(parent: Node, ns: String?, local: String): String? = child(parent, ns, local)?.textContent?.trim()?.takeIf { it.isNotEmpty() }
}
