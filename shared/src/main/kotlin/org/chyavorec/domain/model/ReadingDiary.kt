package org.chyavorec.domain.model

import org.chyavorec.data.catalog.ReadingRecommender
import org.chyavorec.data.catalog.ReadingYear
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Запис в „Читателския дневник“: лична оценка (1–5 розетки) и по желание бележка на ред за
 * прочетена книга. Само на телефона. [rating] 0 — читателят е пропуснал въпроса („Не сега“): повече
 * не се пита за тази книга, но оценка няма. Самата книга е по [bookKey] (заглавие + автор, без
 * препинателни знаци — екземплярите на едно заглавие споделят оценка); [inv] е последният видян
 * инвентарен номер (за връзка със страницата на книгата).
 */
data class DiaryEntry(
    val bookKey: String,
    val title: String,
    val author: String,
    val inv: Long?,
    val rating: Int,
    val note: String,
    /** Годината на заемане на книгата (от историята) — за „любимата книга на годината“. */
    val readYear: Int?,
    val ratedAtMillis: Long,
) {
    val rated: Boolean get() = rating in 1..ReadingDiary.MAX_RATING
}

/**
 * Кой запис е за дадена прочетена книга: по ключа или по инвентарния номер (библиотеката е поправила заглавието, а
 * записът още е със старото). Намерят ли се два — последно пипнатият, както на страницата на книгата.
 */
class DiaryIndex(entries: Collection<DiaryEntry>) {
    private val byKey = entries.associateBy { it.bookKey }
    private val byInv = entries.filter { it.inv != null }.sortedBy { it.ratedAtMillis }.associateBy { it.inv }

    fun of(h: HistoryItem): DiaryEntry? =
        listOfNotNull(byKey[ReadingDiary.bookKey(h.title, h.author)], h.inv?.let(byInv::get)).maxByOrNull { it.ratedAtMillis }
}

/** Чистите правила на дневника: ограничения, тежести за препоръките, любима книга и текст за споделяне. */
object ReadingDiary {
    const val MAX_RATING = 5

    /** Бележката е най-много толкова знака (един ред). */
    const val MAX_NOTE = 140

    /** Оценка от [LIKED] нагоре е „хареса ми“, до [DISLIKED] — „не ми хареса“. */
    const val LIKED = 4
    const val DISLIKED = 2

    fun bookKey(title: String, author: String): String = ReadingRecommender.titleKey(title, author)

    fun clampRating(rating: Int): Int = rating.coerceIn(0, MAX_RATING)

    /** Един ред, без излишни интервали, до [MAX_NOTE] знака. */
    fun cleanNote(raw: String): String = raw.replace(Regex("\\s+"), " ").trim().take(MAX_NOTE)

    /**
     * Оценките на книгите (ключ → 1–5); пропуснатите (0) не са оценка. С [history] — и под заглавията, които библиотеката
     * е поправила след оценката ([DiaryIndex]).
     */
    fun ratings(entries: Collection<DiaryEntry>, history: List<HistoryItem> = emptyList()): Map<String, Int> {
        val own = entries.filter { it.rated }.associate { it.bookKey to it.rating }
        if (own.isEmpty() || history.isEmpty()) return own
        val index = DiaryIndex(entries)
        return own + history.mapNotNull { h -> index.of(h)?.takeIf { it.rated }?.let { bookKey(h.title, h.author) to it.rating } }
    }

    /**
     * Тежестта на една прочетена книга в препоръките ([ReadingRecommender]): неоценена — 1 (както
     * досега); 5 → 3, 4 → 2, 3 → 1, 2 → 0 (без принос), 1 → −1 (разделът и авторът се отдалечават).
     * Малко и детерминирано — оценките само изместват, не обръщат подбора.
     */
    fun weight(rating: Int?): Int = when (rating) {
        null -> 1
        5 -> 3
        4 -> 2
        3 -> 1
        2 -> 0
        1 -> -1
        else -> 1
    }

    /** Колко дни след връщането „Хареса ли ти?“ се предлага в историята (по-старите — само от страницата на книгата). */
    const val PROMPT_DAYS = 30L

    /**
     * Въпросът „Хареса ли ти?“ в историята е само за последните [MAX_PROMPTS] върнати книги (до
     * [PROMPT_DAYS] дни); по-старите неоценени остават без въпрос — оценяват се от страницата на книгата.
     */
    const val MAX_PROMPTS = 3

    /**
     * Колко въпроса се виждат наведнъж: един — иначе последните върнати книги, които стоят една под
     * друга, получават еднакви карти една след друга. След отговор (оценка или „Не сега“) въпросът
     * минава към следващата от последните [MAX_PROMPTS].
     */
    const val PROMPTS_AT_ONCE = 1

    /**
     * Записите от [history] (по `loanId`), при които в историята се показва въпросът „Хареса ли ти?“:
     * сред последните [MAX_PROMPTS] върнати книги (до [PROMPT_DAYS] дни назад, най-скоро върнатите
     * първи) — тези, за които още НЕ е питано ([DiaryIndex] няма запис — нито оценка, нито „Не сега“),
     * най-много [PROMPTS_AT_ONCE]. Една книга (ключ) — едно място и един въпрос, колкото и пъти да е заемана.
     */
    fun promptLoanIds(history: List<HistoryItem>, entries: Collection<DiaryEntry>, today: LocalDate): Set<String> {
        val asked = DiaryIndex(entries)
        val seen = HashSet<String>()
        return history.asSequence()
            .mapNotNull { h -> returnedOn(h)?.let { h to it } }
            .filter { (_, d) -> !d.isAfter(today) && !d.isBefore(today.minusDays(PROMPT_DAYS)) }
            .sortedWith(compareByDescending<Pair<HistoryItem, LocalDate>> { it.second }.thenBy { it.first.loanId })
            .filter { (h, _) -> seen.add(bookKey(h.title, h.author)) }
            .take(MAX_PROMPTS)
            .filter { (h, _) -> asked.of(h) == null }
            .take(PROMPTS_AT_ONCE)
            .mapTo(LinkedHashSet()) { it.first.loanId }
    }

    private fun returnedOn(h: HistoryItem): LocalDate? =
        h.dateIn?.takeIf { it.length >= 10 }?.let { runCatching { LocalDate.parse(it.take(10)) }.getOrNull() }

    /**
     * Любимата книга на [year] (за „Моята читателска година“): с най-висока оценка, не под [LIKED];
     * при равенство — по-скоро оценената, после по ключа (детерминирано). `null` — няма такава.
     */
    fun favorite(entries: Collection<DiaryEntry>, year: Int, zone: ZoneId = ReadingZone): DiaryEntry? =
        entries.filter { it.rating >= LIKED && yearOf(it, zone) == year }
            .maxWithOrNull(compareBy<DiaryEntry> { it.rating }.thenBy { it.ratedAtMillis }.thenBy { it.bookKey })

    /**
     * [summary] с любимата книга на годината ([favorite]) — за историята „Моята читателска година“.
     * Бележката НЕ минава: [ReadingYear.Favourite] няма поле за нея (картата се споделя).
     */
    fun withFavourite(summary: ReadingYear.Summary, entries: Collection<DiaryEntry>, zone: ZoneId = ReadingZone): ReadingYear.Summary =
        summary.copy(favourite = favorite(entries, summary.year, zone)?.let { ReadingYear.Favourite(it.title, it.author, it.rating) })

    private fun yearOf(e: DiaryEntry, zone: ZoneId): Int = e.readYear ?: Instant.ofEpochMilli(e.ratedAtMillis).atZone(zone).year

    private val ReadingZone: ZoneId = ZoneId.of("Europe/Sofia")

    /**
     * Текстът към картата „Препоръчай“: „<заглавие> — препоръчва читател на НЧ „Васил Левски – 1922““,
     * с оценката. Бележката се добавя САМО при [includeNote] (читателят я е включил) и ако има такава.
     */
    fun recommendation(title: String, rating: Int, note: String, includeNote: Boolean, bg: Boolean): String {
        val head = if (bg) "$title — препоръчва читател на НЧ „Васил Левски – 1922“"
        else "$title — recommended by a reader of the “Vasil Levski – 1922” Community Centre"
        val score = if (rating in 1..MAX_RATING) (if (bg) "Оценка: $rating от $MAX_RATING" else "Rating: $rating of $MAX_RATING") else null
        val quote = note.trim().takeIf { includeNote && it.isNotEmpty() }?.let { if (bg) "„$it“" else "“$it”" }
        return listOfNotNull(head, score, quote).joinToString("\n")
    }
}
