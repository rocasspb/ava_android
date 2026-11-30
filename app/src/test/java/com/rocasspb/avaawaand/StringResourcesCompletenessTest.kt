package com.rocasspb.avaawaand

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** A string added to values/ without a German translation (or a stale German one) fails the build. */
class StringResourcesCompletenessTest {

    private data class Entry(val name: String, val translatable: Boolean, val text: String)

    private fun load(dir: String): List<Entry> {
        val file = File("src/main/res/$dir/strings.xml")
        assertTrue("Missing ${file.absolutePath}", file.exists())
        val nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(file).getElementsByTagName("string")
        return (0 until nodes.length).map {
            val n = nodes.item(it)
            Entry(
                name = n.attributes.getNamedItem("name").nodeValue,
                translatable = n.attributes.getNamedItem("translatable")?.nodeValue != "false",
                text = n.textContent
            )
        }
    }

    @Test
    fun germanTranslatesExactlyTheTranslatableEnglishStrings() {
        val translatable = load("values").filter { it.translatable }.map { it.name }.toSet()
        val german = load("values-de").map { it.name }.toSet()
        assertEquals("Missing in values-de", emptySet<String>(), translatable - german)
        assertEquals("Stale in values-de (not in values)", emptySet<String>(), german - translatable)
    }

    @Test
    fun germanStringsAreNotEmptyAndKeepFormatArguments() {
        val english = load("values").associateBy { it.name }
        val formatArg = Regex("%\\d\\$[sd]")
        load("values-de").forEach { de ->
            assertTrue("Empty German string '${de.name}'", de.text.isNotBlank())
            val en = english.getValue(de.name)
            assertEquals(
                "Format arguments differ in '${de.name}'",
                formatArg.findAll(en.text).map { it.value }.toSet(),
                formatArg.findAll(de.text).map { it.value }.toSet()
            )
        }
    }
}
