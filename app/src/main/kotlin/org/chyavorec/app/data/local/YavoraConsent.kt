package org.chyavorec.app.data.local

import kotlinx.coroutines.flow.Flow
import org.chyavorec.data.yavora.YavoraRules

/**
 * Съгласието за BgGPT в ЯВОРА: [terms] — версията на условията, която човекът е приел (`null` — не е
 * приел или го е оттеглил); [auto] — BgGPT се включва сам, когато ЯВОРА няма точен отговор.
 */
data class YavoraConsent(val terms: String? = null, val auto: Boolean = true) {
    /** Прието ли е за сегашната версия на условията ([YavoraRules.TERMS]); при нова — пита се пак. */
    val agreed: Boolean get() = terms == YavoraRules.TERMS
}

/** Къде се помни съгласието ([SettingsStore]; в тестовете — в паметта). */
interface YavoraConsentStore {
    val yavoraConsent: Flow<YavoraConsent>

    suspend fun acceptYavoraTerms(terms: String)

    /** Оттегляне на съгласието (или нови условия на сървъра); изборът за [YavoraConsent.auto] остава. */
    suspend fun withdrawYavoraTerms()

    suspend fun setYavoraAuto(on: Boolean)
}
