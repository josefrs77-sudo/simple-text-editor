package com.joseflores.simpletexteditor.model

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream
import javax.xml.parsers.SAXParserFactory
import org.xml.sax.Attributes
import org.xml.sax.InputSource
import org.xml.sax.helpers.DefaultHandler

/**
 * Reads the text of a Word document (.docx), with what Android already has.
 *
 * A .docx is a ZIP with XML inside. The text lives in word/document.xml: each
 * paragraph is one line, each run of text is pasted together, and tabs and
 * line breaks inside a paragraph are respected. Accents and entities come
 * resolved by the XML parser.
 *
 * Only the body of the document is read: headers, footers and comments are
 * left out. The old .doc format is binary and is not read here.
 */
object DocxReader {

    /** El pedazo de XML que se acepta descomprimir, para no caer en un zip bomba. */
    const val MAX_XML = 8 * 1024 * 1024

    private const val DOCUMENT_XML = "word/document.xml"

    /** Returns the text, or null when the file is not a .docx that can be read. */
    fun read(bytes: ByteArray): String? = runCatching {
        val xml = documentXml(bytes) ?: return null
        parse(xml)
    }.getOrNull()

    private fun documentXml(bytes: ByteArray): ByteArray? {
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                val name = entry.name.replace('\\', '/')
                if (!entry.isDirectory && name.equals(DOCUMENT_XML, ignoreCase = true)) {
                    val out = ByteArrayOutputStream()
                    val buffer = ByteArray(8192)
                    while (true) {
                        val read = zip.read(buffer)
                        if (read <= 0) break
                        out.write(buffer, 0, read)
                        if (out.size() > MAX_XML) return null
                    }
                    return out.toByteArray()
                }
                entry = zip.nextEntry
            }
        }
        return null
    }

    private fun parse(xml: ByteArray): String {
        val factory = SAXParserFactory.newInstance()
        factory.isNamespaceAware = true
        runCatching {
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
        }
        val handler = TextHandler()
        factory.newSAXParser().parse(InputSource(ByteArrayInputStream(xml)), handler)
        return handler.text().trimEnd('\n')
    }

    private class TextHandler : DefaultHandler() {
        private val out = StringBuilder()
        private var inParagraph = false
        private var inText = false

        fun text(): String = out.toString()

        override fun startElement(
            uri: String?,
            localName: String?,
            qName: String?,
            attributes: Attributes?,
        ) {
            when (localName ?: qName) {
                "p" -> inParagraph = true
                "t" -> inText = true
                "tab" -> if (inParagraph) out.append('\t')
                "br", "cr" -> if (inParagraph) out.append('\n')
            }
        }

        override fun endElement(uri: String?, localName: String?, qName: String?) {
            when (localName ?: qName) {
                "t" -> inText = false
                "p" -> {
                    inParagraph = false
                    out.append('\n')
                }
            }
        }

        override fun characters(ch: CharArray, start: Int, length: Int) {
            if (inText) out.append(ch, start, length)
        }
    }
}
