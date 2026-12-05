package org.chyavorec.core

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Регулярните изрази на Android минават през ICU, не през JVM: вграденият флаг (?U)
 * (UNICODE_CHARACTER_CLASS) там хвърля PatternSyntaxException още при зареждането на класа,
 * а тестовете на JVM го приемат. Затова — проверка направо в изходния код на shared и app.
 */
class AndroidRegexTest {
    private val unsupported = Regex("""\(\?[a-zA-Z]*U[a-zA-Z]*[):]""")

    @Test
    fun noUnicodeCharacterClassFlag() {
        val roots = listOf(File("src/main"), File("../app/src/main")).filter { it.isDirectory }
        assertTrue(roots.isNotEmpty(), "няма изходен код в ${File(".").absolutePath}")
        val bad = roots.flatMap { root ->
            root.walkTopDown().filter { it.isFile && it.extension == "kt" }.flatMap { f ->
                f.readLines().mapIndexedNotNull { i, line ->
                    val code = line.substringBefore("//")
                    if (unsupported.containsMatchIn(code) || "UNICODE_CHARACTER_CLASS" in code) "${f.path}:${i + 1}" else null
                }
            }.toList()
        }
        assertTrue(bad.isEmpty(), "флагът (?U) не работи на Android: $bad")
    }
}
