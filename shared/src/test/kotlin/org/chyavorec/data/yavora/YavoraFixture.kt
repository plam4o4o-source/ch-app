package org.chyavorec.data.yavora

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.chyavorec.TestUtil
import org.chyavorec.data.site.QuickAnswer
import org.chyavorec.data.site.QuickAnswersParser
import org.chyavorec.data.site.SiteJsonParser
import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.SiteSearchDoc
import java.util.zip.GZIPInputStream

/**
 * Данните на сайта от 23 декември 2026 г. и отговорите на оригиналния JavaScript върху тях —
 * правят се с `node tools/yavora_fixture.js <папката javora на сайта>`.
 */
internal object YavoraFixture {
    const val BASE = "https://chyavorec.org"

    @Serializable data class Expected(val today: String, val find: List<Find>, val chat: List<Chat>, val stems: List<String>, val period: List<Period>)
    @Serializable data class Find(val q: String, val hits: List<Hit>)
    @Serializable data class Hit(
        val title: String, val url: String, val kind: String, val date: String, val score: Double, val length: Int, val snippet: String,
    )
    /** [rows] — заглавията на редовете в отговора; [full] — предлага ли се BgGPT с голямата карта. */
    @Serializable data class Chat(val q: String, val kind: String, val rows: List<String>, val title: String, val full: Boolean)
    @Serializable data class Period(val q: String, val today: String, val range: List<String>)

    private fun gz(name: String): String =
        GZIPInputStream(requireNotNull(javaClass.classLoader.getResourceAsStream(name))).use { it.readBytes().toString(Charsets.UTF_8) }

    private val index = gz("yavora-index.json.gz")
    private val parser = SiteJsonParser(BASE)
    val docs: List<SiteSearchDoc> = parser.parseIndex(index)
    val events: List<Event> = parser.parseIndexCalendar(index, 2020).events
    val quick: List<QuickAnswer> = requireNotNull(QuickAnswersParser.parse(gz("yavora-quick-answers.json.gz"), BASE))
    val expected: Expected = Json.decodeFromString(TestUtil.resource("yavora-expected.json"))
}
