package org.chyavorec.app

import org.chyavorec.data.catalog.ReadingStats
import org.junit.Test
import java.io.File
import java.util.zip.ZipFile
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Ръчните правила на профила за бърз старт (app/src/main/baselineProfiles/hand-written-rules.txt):
 * екраните след вход, до които генераторът не стига (в prod няма демо вход). Преименуван клас
 * оставя правилото си без съвпадение, а AGP и R8 не казват нищо — затова всяко се сверява с класовете.
 */
class HandWrittenProfileRulesTest {
    private val lines = File("src/main/baselineProfiles/hand-written-rules.txt").readLines().filter { it.isNotBlank() }
    private val methodRule = Regex("""(H?S?P?)(L[^;]+;)->\*\*\(\*\*\)\*\*""")

    /** Класовете на приложението, `shared` и Material 3 (откъдето са заредени) — като в профила: `org/chyavorec/…/X$1`. */
    private val classes: Set<String> by lazy {
        listOf(AppConfig::class.java, ReadingStats::class.java, Class.forName("androidx.compose.material3.TabRowKt", false, javaClass.classLoader))
            .map { File(it.protectionDomain.codeSource.location.toURI()) }
            .flatMap { entry ->
                if (entry.isDirectory) entry.walk().filter { it.isFile }.map { it.relativeTo(entry).invariantSeparatorsPath }.toList()
                else ZipFile(entry).use { zip -> zip.entries().asSequence().map { it.name }.toList() }
            }.filter { it.endsWith(".class") }.map { it.removeSuffix(".class") }.toSet()
    }

    /** `*` в правило е всичко без `/` (както в profgen). */
    private fun matcher(descriptor: String): Regex {
        val name = descriptor.removePrefix("L").removeSuffix(";")
        return Regex(name.split("*").joinToString("[^/]*") { Regex.escape(it) })
    }

    @Test fun everyRuleIsWellFormedAndMatchesARealClass() {
        assertEquals(lines.size, lines.toSet().size, "повторени правила")
        val methods = lines.mapNotNull { methodRule.matchEntire(it)?.groupValues?.get(2) }
        val classRules = lines.filter { it.startsWith("L") }
        assertEquals(lines.size, methods.size + classRules.size, "непознат вид правило")
        // Класът (образът при старт) и методите му вървят по двойки.
        assertEquals(classRules, methods)
        for (rule in classRules) {
            val m = matcher(rule)
            assertTrue(classes.any { m.matches(it) }, "$rule не съвпада с нито един клас")
        }
    }

    /** Методът се компилира предварително само с „H“ (hot) — „P“ или „S“ без него не стигат. */
    @Test fun signedInScreensAreCompiledAheadOfTime() {
        val hot = lines.mapNotNull { methodRule.matchEntire(it) }.filter { "H" in it.groupValues[1] }.map { matcher(it.groupValues[2]) }
        val needed = listOf(
            "org/chyavorec/app/ui/screens/my/MyHubScreenKt", "org/chyavorec/app/ui/screens/my/MyHubTabsKt", "org/chyavorec/app/ui/screens/my/LibraryScreensKt",
            "org/chyavorec/app/ui/screens/my/HistoryScreenKt", "org/chyavorec/app/ui/screens/my/CoverCarouselKt", "org/chyavorec/app/ui/screens/my/YearStoryKt",
            "org/chyavorec/app/ui/screens/member/MemberCardScreenKt", "org/chyavorec/app/ui/screens/member/MemberDuesScreenKt",
            "org/chyavorec/domain/model/ReaderToday", "org/chyavorec/domain/model/NowReading", "org/chyavorec/data/catalog/ReadingStats",
            "org/chyavorec/data/catalog/ReadingGoal", "org/chyavorec/data/catalog/ReaderBadges",
            "androidx/compose/material3/TabRowKt", "androidx/compose/material3/WavyProgressIndicatorKt",
        )
        for (name in needed) {
            assertTrue(name in classes, "$name — преименуван?")
            assertTrue(hot.any { it.matches(name) }, "$name е извън ръчните правила")
        }
    }
}
