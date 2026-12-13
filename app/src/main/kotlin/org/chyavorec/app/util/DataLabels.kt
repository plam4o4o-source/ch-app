package org.chyavorec.app.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalResources
import org.chyavorec.app.R
import org.chyavorec.domain.model.EnglishLabels
import org.chyavorec.domain.model.ShelfNames

/**
 * Стойностите от данните (каталога и сайта), които се показват като надписи — на езика на
 * интерфейса: на английски се превеждат познатите речници ([EnglishLabels]), на български и при
 * непозната стойност остават както са (имената на витрините — с правописа, [ShelfNames]).
 */
@Immutable
class DataLabels private constructor(
    /** Интерфейсът е на английски (стойностите се превеждат). */
    val isEnglish: Boolean,
) {
    fun docType(v: String): String = if (isEnglish) EnglishLabels.docType(v) else v
    fun department(v: String): String = if (isEnglish) EnglishLabels.department(v) else v
    fun language(v: String): String = if (isEnglish) EnglishLabels.language(v) else v
    /** Витрина: на български — с правописното тире („най търсени“ → „Най-търсени“, [ShelfNames]). */
    fun shelf(v: String): String = if (isEnglish) EnglishLabels.shelf(v) else ShelfNames.bulgarian(v)
    fun category(v: String): String = if (isEnglish) EnglishLabels.category(v) else v
    fun role(v: String): String = if (isEnglish) EnglishLabels.role(v) else v

    companion object {
        private val BG = DataLabels(isEnglish = false)
        private val EN = DataLabels(isEnglish = true)

        /** По езика на заредените ресурси (`ui_language`, като [Formatters.isBulgarian]). */
        fun of(english: Boolean): DataLabels = if (english) EN else BG
    }
}

/** [DataLabels] за текущия език на интерфейса; при смяна на езика (нови ресурси) — наново. */
@Composable
fun rememberDataLabels(): DataLabels {
    val res = LocalResources.current
    return remember(res) { DataLabels.of(res.getString(R.string.ui_language) != "bg") }
}
