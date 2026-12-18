package com.jakawiguna.tmdbmovies

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class ManifestHardeningTest {
    private val androidNs = "http://schemas.android.com/apk/res/android"

    @Test
    fun application_disablesBackup() {
        assertEquals("false", application().getAttributeNS(androidNs, "allowBackup"))
    }

    @Test
    fun application_referencesNetworkSecurityConfig() {
        assertEquals(
            "@xml/network_security_config",
            application().getAttributeNS(androidNs, "networkSecurityConfig"),
        )
    }

    @Test
    fun application_disallowsCleartextTraffic() {
        assertEquals("false", application().getAttributeNS(androidNs, "usesCleartextTraffic"))
    }

    @Test
    fun application_isNotDebuggable() {
        assertTrue(application().getAttributeNS(androidNs, "debuggable") != "true")
    }

    @Test
    fun networkSecurityConfig_deniesCleartextInBaseConfig() {
        val baseConfig =
            parse("src/main/res/xml/network_security_config.xml")
                .getElementsByTagName("base-config")
        assertEquals(1, baseConfig.length)
        assertEquals("false", (baseConfig.item(0) as Element).getAttribute("cleartextTrafficPermitted"))
    }

    @Test
    fun permissions_areLimitedToNetworkNeeds() {
        val allowed = setOf("android.permission.INTERNET", "android.permission.ACCESS_NETWORK_STATE")
        val requested =
            parse("src/main/AndroidManifest.xml")
                .getElementsByTagName("uses-permission")
        val names =
            (0 until requested.length).map {
                (requested.item(it) as Element).getAttributeNS(androidNs, "name")
            }
        assertTrue("unexpected permissions: ${names - allowed}", allowed.containsAll(names))
    }

    @Test
    fun backupRules_excludeAllDataByDefault() {
        listOf(
            "src/main/res/xml/backup_rules.xml",
            "src/main/res/xml/data_extraction_rules.xml",
        ).forEach { path ->
            val excludes = parse(path).getElementsByTagName("exclude")
            val excludesRoot =
                (0 until excludes.length).any {
                    val element = excludes.item(it) as Element
                    element.getAttribute("domain") == "root" && element.getAttribute("path") == "."
                }
            assertTrue("$path does not exclude the root domain", excludesRoot)
        }
    }

    private fun application(): Element =
        parse("src/main/AndroidManifest.xml").getElementsByTagName("application").item(0) as Element

    private fun parse(path: String): Document =
        DocumentBuilderFactory
            .newInstance()
            .apply { isNamespaceAware = true }
            .newDocumentBuilder()
            .parse(File(path))
}
