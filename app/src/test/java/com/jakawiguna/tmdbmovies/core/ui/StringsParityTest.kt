package com.jakawiguna.tmdbmovies.core.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class StringsParityTest {
    @Test
    fun englishAndIndonesianHaveTheSameKeys() {
        assertEquals(keys("values"), keys("values-in"))
    }

    @Test
    fun noStringIsBlank() {
        listOf("values", "values-in").forEach { folder ->
            val blanks = strings(folder).filterValues { it.isBlank() }.keys
            assertTrue("blank strings in $folder: $blanks", blanks.isEmpty())
        }
    }

    private fun keys(folder: String): Set<String> = strings(folder).keys

    private fun strings(folder: String): Map<String, String> {
        val file = File("src/main/res/$folder/strings.xml")
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val nodes = document.getElementsByTagName("string")
        return (0 until nodes.length).associate { index ->
            val node = nodes.item(index)
            node.attributes.getNamedItem("name").nodeValue to node.textContent
        }
    }
}
