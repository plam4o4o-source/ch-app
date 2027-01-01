package org.chyavorec.app

import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.assertEquals

/** Защитите в манифеста, които не бива да изчезнат при някоя следваща промяна. */
class ManifestHardeningTest {
    private val android = "http://schemas.android.com/apk/res/android"
    private fun parse(path: String) =
        DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }.newDocumentBuilder().parse(File(path))

    private val manifest = parse("src/main/AndroidManifest.xml")
    private fun all(tag: String) = manifest.getElementsByTagName(tag).let { l -> List(l.length) { l.item(it) as Element } }
    private fun Element.a(name: String): String = getAttributeNS(android, name)

    @Test fun backupsAndPlainHttpStayOff() {
        val application = all("application").single()
        assertEquals("false", application.a("allowBackup"))
        assertEquals("@xml/network_security_config", application.a("networkSecurityConfig"))
        val config = parse("src/main/res/xml/network_security_config.xml")
        for (tag in listOf("base-config", "domain-config")) {
            val nodes = config.getElementsByTagName(tag)
            for (i in 0 until nodes.length) assertEquals("false", (nodes.item(i) as Element).getAttribute("cleartextTrafficPermitted"), tag)
        }
        // Само системните удостоверения: без добавени от потребителя (прокси) и без собствени.
        val certificates = config.getElementsByTagName("certificates")
        assertEquals(setOf("system"), List(certificates.length) { (certificates.item(it) as Element).getAttribute("src") }.toSet())
    }

    /** Празен `taskAffinity`: на Android 8–10 чуждо приложение не може да настани свой екран в нашата задача. */
    @Test fun noOtherAppMayJoinOurTask() {
        val main = all("activity").single { it.a("name") == ".MainActivity" }
        assertEquals(true, main.hasAttributeNS(android, "taskAffinity"))
        assertEquals("", main.a("taskAffinity"))
        assertEquals("singleTask", main.a("launchMode"))
    }

    /** Отворени за другите приложения са само тези — новите се добавят тук съзнателно. */
    @Test fun onlyTheKnownComponentsAreExported() {
        val exported = listOf("activity", "activity-alias", "service", "receiver", "provider").flatMap(::all)
            .filter { it.a("exported") == "true" }.map { it.a("name") to it.a("permission") }
        assertEquals(EXPORTED, exported.toMap())
    }

    private companion object {
        /** Име → разрешението, което другото приложение трябва да има. */
        val EXPORTED = mapOf(
            ".MainActivity" to "",
            ".widget.ChitalishteWidgetReceiver" to "",
            ".widget.BookOfTheDayWidgetReceiver" to "",
            ".widget.MyCardWidgetReceiver" to "",
            ".tile.CardTileService" to "android.permission.BIND_QUICK_SETTINGS_TILE",
            ".tile.MemberCardTileService" to "android.permission.BIND_QUICK_SETTINGS_TILE",
        )
    }
}
