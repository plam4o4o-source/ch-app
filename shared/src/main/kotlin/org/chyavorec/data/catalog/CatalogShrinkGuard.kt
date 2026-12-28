package org.chyavorec.data.catalog

import kotlinx.serialization.Serializable

/** Свален, но неприет каталог: от кога сайтът дава рязко по-малък ([sinceMillis]) и кога е видян последно. */
@Serializable
internal data class ShrunkCatalog(val sinceMillis: Long, val lastMillis: Long)

/**
 * Пази офлайн каталога от повредено публикуване: ако новият katalog.json изведнъж е с по-малко от
 * половината книги, остава старият. Обикновеното отчисляване маха десетки книги, не половината
 * фонд; а при каталог под [MIN_CACHED] книги (нова библиотека, проби) такава разлика е нормална.
 *
 * Изход, ако фондът наистина е намалял: щом и след [CONFIRM_MS] сайтът още дава по-малкия каталог,
 * той се приема (срокът е по-дълъг от почивни дни с празник, за да има кой да поправи грешката).
 * Съдържанието може междувременно да се мени — важно е, че остава малко; затова не може да
 * блокира завинаги. „Изчисти кеша“ го приема веднага (няма с какво да се сравни).
 */
internal object CatalogShrinkGuard {
    const val MIN_CACHED = 200
    const val CONFIRM_MS = 5 * 24 * 60 * 60 * 1000L

    fun isDrastic(cached: Int?, fresh: Int): Boolean = cached != null && cached >= MIN_CACHED && fresh * 2 < cached

    /** Какво да се запомни за неприетия каталог; `null` — намалението е потвърдено и каталогът се приема. */
    fun hold(seen: ShrunkCatalog?, now: Long): ShrunkCatalog? = when {
        // Часовникът е върнат назад — отброяването започва отново.
        seen == null || now < seen.sinceMillis -> ShrunkCatalog(now, now)
        now - seen.sinceMillis >= CONFIRM_MS -> null
        else -> seen.copy(lastMillis = now)
    }
}
