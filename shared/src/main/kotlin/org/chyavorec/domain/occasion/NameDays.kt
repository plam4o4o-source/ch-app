package org.chyavorec.domain.occasion

import org.chyavorec.core.BgLatin
import org.chyavorec.core.OrthodoxEaster
import java.time.LocalDate
import java.time.MonthDay
import java.time.temporal.ChronoUnit

/**
 * Имен ден: празникът (на български и на английски) и имената, които се честват в него —
 * най-честите първи. [id] е постоянен (за тестовете и за слети дни — „a+b“).
 */
data class NameDay(val id: String, val feastBg: String, val feastEn: String, val names: List<String>) {
    /** Празникът на езика на интерфейса. */
    fun feast(english: Boolean): String = if (english) feastEn else feastBg

    /** Имената на кирилица или — за английския интерфейс — на латиница ([BgLatin]). */
    fun names(english: Boolean): List<String> = if (english) names.map(BgLatin::of) else names
}

/**
 * Именните дни по българския православен (новостилен) календар — само широко празнуваните.
 * Неподвижните са по дата; подвижните — спрямо православния Великден ([OrthodoxEaster]).
 * Ако в една година подвижен и неподвижен се паднат на една дата, се сливат в един ден.
 */
object NameDays {
    private fun d(id: String, bg: String, en: String, vararg names: String) = NameDay(id, bg, en, names.toList())

    /** Неподвижните именни дни. */
    val FIXED: Map<MonthDay, NameDay> = linkedMapOf(
        MonthDay.of(1, 1) to d("vasilovden", "Василовден", "St Basil’s Day", "Васил", "Василка", "Веселин", "Весела", "Веселина"),
        MonthDay.of(1, 6) to d("yordanovden", "Йордановден", "Epiphany", "Йордан", "Йорданка", "Дана", "Боян", "Богдан", "Божидар"),
        MonthDay.of(1, 7) to d("ivanovden", "Ивановден", "St John’s Day", "Иван", "Иванка", "Йоан", "Ивайло", "Ваня", "Яна", "Жана", "Иво"),
        MonthDay.of(1, 17) to d("antonovden", "Антоновден", "St Anthony’s Day", "Антон", "Антония", "Андон", "Тони"),
        MonthDay.of(1, 18) to d("atanasovden", "Атанасовден", "St Athanasius’ Day", "Атанас", "Атанаска", "Наско"),
        MonthDay.of(2, 10) to d("haralampievden", "Харалампиевден", "St Charalambos’ Day", "Харалампи", "Ламби", "Хари"),
        MonthDay.of(3, 9) to d("mladentsi", "Младенци", "Forty Martyrs’ Day", "Младен", "Младена", "Младенка"),
        MonthDay.of(3, 25) to d("blagoveshtenie", "Благовещение", "Annunciation", "Благой", "Благовест", "Благовеста", "Блага", "Евангелия", "Вангел"),
        MonthDay.of(5, 2) to d("borisovden", "Борисовден", "St Boris’ Day", "Борис", "Борислав", "Боряна", "Бояна"),
        MonthDay.of(5, 5) to d("irina", "Св. Ирина", "St Irene’s Day", "Ирина", "Ирена"),
        MonthDay.of(5, 6) to d("gergyovden", "Гергьовден", "St George’s Day", "Георги", "Гергана", "Галя", "Ганка", "Гинка"),
        MonthDay.of(5, 11) to d("kiril_metodiy", "Св. св. Кирил и Методий", "Sts Cyril and Methodius’ Day", "Кирил", "Методий"),
        MonthDay.of(5, 21) to d("konstantin_elena", "Св. св. Константин и Елена", "Sts Constantine and Helen’s Day", "Константин", "Костадин", "Елена", "Елин", "Еленка"),
        MonthDay.of(6, 24) to d("enyovden", "Еньовден", "Enyovden", "Еньо", "Енчо", "Яна"),
        MonthDay.of(6, 29) to d("petrovden", "Петровден", "Sts Peter and Paul’s Day", "Петър", "Петя", "Петра", "Павел", "Павлина", "Пенка"),
        MonthDay.of(7, 17) to d("marina", "Св. Марина", "St Marina’s Day", "Марина", "Марин", "Марияна"),
        MonthDay.of(7, 20) to d("ilinden", "Илинден", "St Elijah’s Day", "Илия", "Илиян", "Илияна", "Илко"),
        MonthDay.of(7, 27) to d("panteleymon", "Св. Пантелеймон", "St Panteleimon’s Day", "Пантелей", "Панчо"),
        MonthDay.of(8, 15) to d("golyama_bogoroditsa", "Голяма Богородица", "Dormition of the Mother of God", "Мария", "Марияна", "Мариана", "Мара", "Мариела", "Маша"),
        MonthDay.of(8, 26) to d("natalia_adrian", "Св. св. Наталия и Адриан", "Sts Natalia and Adrian’s Day", "Наталия", "Адриан", "Адриана"),
        MonthDay.of(9, 14) to d("krastovden", "Кръстовден", "Holy Cross Day", "Кръстьо", "Кръстина", "Кристина", "Кристиан"),
        MonthDay.of(9, 17) to d(
            "vyara_nadezhda_lyubov", "Св. Вяра, Надежда, Любов и София", "Sts Faith, Hope, Love and Sophia",
            "Вяра", "Надежда", "Надя", "Любов", "Люба", "Любомир", "София",
        ),
        MonthDay.of(10, 14) to d("petkovden", "Петковден", "St Petka’s Day", "Петко", "Петка", "Параскева"),
        MonthDay.of(10, 18) to d("zlata", "Св. Злата Мегленска", "St Zlata of Meglen", "Злата", "Златка", "Златко", "Златан"),
        MonthDay.of(10, 26) to d("dimitrovden", "Димитровден", "St Demetrius’ Day", "Димитър", "Димитрина", "Димо", "Митко", "Мита"),
        MonthDay.of(11, 8) to d("arhangelovden", "Архангеловден", "Archangels’ Day", "Михаил", "Михаела", "Ангел", "Ангелина", "Гаврил", "Рафаил"),
        MonthDay.of(11, 11) to d("minovden", "Миновден", "St Menas’ Day", "Мина", "Минко", "Минчо"),
        MonthDay.of(11, 24) to d("ekaterina", "Св. Екатерина", "St Catherine’s Day", "Екатерина", "Катерина", "Катя"),
        MonthDay.of(11, 30) to d("andreevden", "Андреевден", "St Andrew’s Day", "Андрей", "Андреа", "Андриана"),
        MonthDay.of(12, 4) to d("varvara", "Св. Варвара", "St Barbara’s Day", "Варвара", "Варя"),
        MonthDay.of(12, 5) to d("savinden", "Савинден", "St Sabbas’ Day", "Сава", "Савка"),
        MonthDay.of(12, 6) to d("nikulden", "Никулден", "St Nicholas’ Day", "Никола", "Николай", "Николина", "Нина", "Никол"),
        MonthDay.of(12, 9) to d("aninden", "Анинден", "St Anne’s Day", "Анна", "Ана", "Ани", "Анелия", "Анка"),
        MonthDay.of(12, 12) to d("spiridon", "Св. Спиридон", "St Spyridon’s Day", "Спиридон", "Спиро"),
        MonthDay.of(12, 17) to d("daniil", "Св. пророк Даниил", "Prophet Daniel’s Day", "Даниел", "Даниела", "Данаил"),
        MonthDay.of(12, 20) to d("ignazhden", "Игнажден", "St Ignatius’ Day", "Игнат", "Игнатий", "Огнян", "Огняна", "Искра", "Пламен", "Пламена"),
        MonthDay.of(12, 22) to d("anastasia", "Св. Анастасия", "St Anastasia’s Day", "Анастасия", "Ася"),
        MonthDay.of(12, 25) to d("rozhdestvo", "Рождество Христово", "Christmas", "Христо", "Христина", "Христиан", "Емануил"),
        MonthDay.of(12, 27) to d("stefanovden", "Стефановден", "St Stephen’s Day", "Стефан", "Стефка", "Стефания", "Стоян", "Стоянка", "Венцислав"),
    )

    /** Подвижните именни дни: дни спрямо Великден (отрицателно — преди него). */
    val MOVABLE: Map<Int, NameDay> = linkedMapOf(
        // Тодорова събота — първата събота на Великия пост.
        -43 to d("todorovden", "Тодоровден", "St Theodore’s Day", "Тодор", "Тодорка", "Теодор", "Теодора"),
        -8 to d("lazarovden", "Лазаровден", "Lazarus Saturday", "Лазар", "Лазарина"),
        -7 to d("tsvetnitsa", "Цветница", "Palm Sunday", "Цветан", "Цветана", "Цветелина", "Лилия", "Виолета", "Маргарита", "Явор", "Камелия"),
        0 to d("velikden", "Великден", "Easter", "Велик", "Велико", "Велика"),
        39 to d("spasovden", "Спасовден", "Ascension Day", "Спас", "Спаска"),
    )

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
            )
        }
    }

    /** „Анна, Ана и Ани“ — запетаи и [and] („и“/„and“) пред последното име. */
    fun join(names: List<String>, and: String): String = when (names.size) {
        0 -> ""
        1 -> names[0]
        else -> names.dropLast(1).joinToString(", ") + " $and " + names.last()
    }
}
