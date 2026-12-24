package org.chyavorec.domain.occasion

import org.chyavorec.core.BgLatin
import org.chyavorec.core.OrthodoxEaster
import java.time.LocalDate
import java.time.MonthDay
import java.time.temporal.ChronoUnit

/**
 * Имен ден: кратко заглавие на празника (на български и на английски), главните имена (3–6,
 * най-очакваните първи — за поздрава и картата) и всички имена за деня ([all] — главните, после
 * останалите). [id] е постоянен; слетият ден (подвижен и неподвижен в една дата) е „a+b“.
 */
data class NameDay(val id: String, val feastBg: String, val feastEn: String, val names: List<String>, val all: List<String>) {
    /** Празникът на езика на интерфейса. */
    fun feast(english: Boolean): String = if (english) feastEn else feastBg

    /** Главните имена на кирилица или — за английския интерфейс — на латиница ([BgLatin]). */
    fun names(english: Boolean): List<String> = if (english) names.map(BgLatin::of) else names

    /** Всички имена на езика на интерфейса. */
    fun all(english: Boolean): List<String> = if (english) all.map(BgLatin::of) else all

    /** Празнуват ли и други освен главните имена. */
    val hasMore: Boolean get() = all.size > names.size
}

/**
 * Именните дни по календара на imenata.com (данните — в [NAME_DAY_ROWS], от
 * tools/generate_namedays.py). Неподвижните са по дата; подвижните — спрямо православния
 * Великден ([OrthodoxEaster]). Ако в една година подвижен и неподвижен се паднат на една дата,
 * се сливат в един ден.
 */
object NameDays {
    /** Неподвижните именни дни. */
    val FIXED: Map<MonthDay, NameDay>

    /** Подвижните именни дни: дни спрямо Великден (отрицателно — преди него). */
    val MOVABLE: Map<Int, NameDay>

    init {
        val fixed = LinkedHashMap<MonthDay, NameDay>()
        val movable = LinkedHashMap<Int, NameDay>()
        for (row in NAME_DAY_ROWS) {
            val f = row.split('|')
            val date = f[0]
            val names = f[4].split(' ')
            val day = NameDay(f[1], f[2], f[3], names, names + f[5].split(' ').filter { it.isNotEmpty() })
            if (date.startsWith("E")) {
                movable[date.substring(1).toInt()] = day
            } else {
                fixed[MonthDay.of(date.substring(0, 2).toInt(), date.substring(3, 5).toInt())] = day
            }
        }
        FIXED = fixed
        MOVABLE = movable
    }

    /** Всички именни дни (без слетите) — за тестовете. */
    val all: List<NameDay> get() = FIXED.values + MOVABLE.values

    /** Именният ден на [date] или `null`. Подвижен и неподвижен в една дата — слети (първо неподвижният). */
    fun on(date: LocalDate): NameDay? {
        val fixed = FIXED[MonthDay.from(date)]
        val movable = MOVABLE[ChronoUnit.DAYS.between(OrthodoxEaster.of(date.year), date).toInt()]
        return when {
            fixed == null -> movable
            movable == null -> fixed
            else -> NameDay(
                id = "${fixed.id}+${movable.id}",
                feastBg = "${fixed.feastBg} · ${movable.feastBg}",
                feastEn = "${fixed.feastEn} · ${movable.feastEn}",
                names = (fixed.names + movable.names).distinct(),
                all = (fixed.names + movable.names + fixed.all + movable.all).distinct(),
            )
        }
    }

    private val byId: Map<String, NameDay> by lazy { all.associateBy { it.id } }

    /** Именният ден на [name] в [day]: при слят ден („a+b“) — онзи от двата, в който е името; иначе [day]. */
    fun partOf(day: NameDay, name: String): NameDay {
        val parts = day.id.split('+').mapNotNull { byId[it] }
        return parts.firstOrNull { name in it.names } ?: parts.firstOrNull { name in it.all } ?: day
    }

    /** „Анна, Ана и Ани“ — запетаи и [and] („и“/„and“) пред последното. */
    fun join(names: List<String>, and: String): String = when (names.size) {
        0 -> ""
        1 -> names[0]
        else -> names.dropLast(1).joinToString(", ") + " $and " + names.last()
    }
}
