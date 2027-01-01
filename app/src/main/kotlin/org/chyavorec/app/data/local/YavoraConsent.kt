package org.chyavorec.app.data.local

import kotlinx.coroutines.flow.Flow
import org.chyavorec.data.yavora.YavoraEngine

/**
 * Съгласието за изкуствения интелект в ЯВОРА: [terms] — версията на условията, която човекът е приел
 * (`null` — не е приел или го е оттеглил); [auto] — той се включва сам, когато ЯВОРА няма точен отговор;
 * [onlyBgGpt] — избрал е да пита само BgGPT (задължително за 14–17 години), и когато Claude е включен.
 */
data class YavoraConsent(val terms: String? = null, val auto: Boolean = true, val onlyBgGpt: Boolean = false) {
    /** Кого пита този човек; [claude] — включен ли е Claude на сървъра. */
    fun engine(claude: Boolean): YavoraEngine = if (claude && !onlyBgGpt) YavoraEngine.CLAUDE else YavoraEngine.BGGPT

    /** Прието ли е за [engine] — приетото за Claude важи и за резервата BgGPT; при нова версия се пита пак. */
    fun agreed(claude: Boolean): Boolean = terms == YavoraEngine.CLAUDE.terms || (terms == YavoraEngine.BGGPT.terms && engine(claude) == YavoraEngine.BGGPT)
}

/** Къде се помни съгласието ([SettingsStore]; в тестовете — в паметта). */
interface YavoraConsentStore {
    val yavoraConsent: Flow<YavoraConsent>

    /** @return записано ли е — без записано съгласие въпросът не тръгва. */
    suspend fun acceptYavoraTerms(terms: String, onlyBgGpt: Boolean = false): Boolean

    /** Оттегляне на съгласието (или нови условия на сървъра) и на избора „само BgGPT“; изборът за [YavoraConsent.auto] остава. @return записано ли е. */
    suspend fun withdrawYavoraTerms(): Boolean

    suspend fun setYavoraAuto(on: Boolean)
}
