package org.chyavorec.data.catalog

import org.chyavorec.domain.model.Celebrations
import org.chyavorec.domain.model.HistoryItem
import java.time.LocalDate
import java.time.ZoneId

/**
 * Значките с шевици в „Моето“ — изцяло от историята на телефона:
 * - първа прочетена (върната) книга;
 * - 10 прочетени книги (както кръглите числа в „Какво съм чел“, [Celebrations.readBooks]);
 * - 4 поредни седмици с върната книга — най-дългата серия изобщо, по седмиците на [ReadingStreak];
 * - пет различни раздела по УДК сред взетите книги ([ReadingStats.Summary.sections]).
 * Спечелената остава спечелена (най-дългата серия, не текущата).
 */
object ReaderBadges {
    enum class Kind(val target: Int) {
        FIRST_BOOK(1),
        TEN_BOOKS(10),
        FOUR_WEEKS(4),
        FIVE_SECTIONS(5),
    }

    /** [progress] — докъде е стигнал читателят (не повече от [Kind.target]). */
    data class Badge(val kind: Kind, val progress: Int) {
        val target: Int get() = kind.target
        val earned: Boolean get() = progress >= kind.target

        /** Колко остават до значката (0 — спечелена). */
        val remaining: Int get() = (kind.target - progress).coerceAtLeast(0)
    }

    /** Числата, от които са значките. */
    data class Counts(val readBooks: Int, val longestWeeks: Int, val sections: Int)

    fun badges(c: Counts): List<Badge> = Kind.entries.map { k ->
        val value = when (k) {
            Kind.FIRST_BOOK, Kind.TEN_BOOKS -> c.readBooks
            Kind.FOUR_WEEKS -> c.longestWeeks
            Kind.FIVE_SECTIONS -> c.sections
        }
        Badge(k, value.coerceIn(0, k.target))
    }

    /** Числата от историята; [sections] — познатите раздели ([knownSections]). */
    fun counts(history: List<HistoryItem>, sections: Int, today: LocalDate, zone: ZoneId = ReadingStats.SOFIA): Counts =
        Counts(Celebrations.readBooks(history), longestWeeks(history, today, zone), sections)

    /** Колко различни познати раздела (без „без раздел“) има в обобщението на „Моето четене“. */
    fun knownSections(sections: List<ReadingStats.SectionCount>): Int = sections.count { it.section != null && it.count > 0 }

    /**
     * Най-дългата поредица от седмици (понеделник–неделя, [ReadingStreak.weekOf]) с поне една
     * върната книга до [today] — за значката, която не се губи с прекъсната серия.
     */
    fun longestWeeks(history: List<HistoryItem>, today: LocalDate, zone: ZoneId = ReadingStats.SOFIA): Int {
        val weeks = history.asSequence()
            .mapNotNull { ReadingStreak.dayOf(it.dateIn, zone) }
            .filter { it <= today }
            .map(ReadingStreak::weekOf)
            .toSortedSet()
        var best = 0
        var run = 0
        var prev: LocalDate? = null
        for (w in weeks) {
            run = if (prev != null && prev.plusWeeks(1) == w) run + 1 else 1
            if (run > best) best = run
            prev = w
        }
        return best
    }
}
