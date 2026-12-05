package org.chyavorec.domain.model

/*
 * „Стани член“: заявлението за членство — същото като формуляра на chyavorec.org/chlenstvo
 * (pages/page-membership.html) и проверките на сървъра (api/membership.js → validate()).
 * Стойностите на [MembershipKind.apiValue] и [MembershipInterest.apiValue] са тези, които
 * сървърът приема — не са надписи за екрана (те са в ресурсите на приложението).
 */

/** Вид членство (радио бутоните на сайта). */
enum class MembershipKind(val apiValue: String, val letterLabel: String) {
    /** Индивидуално — действителен член (навършени 18 г.). */
    ADULT("adult", "Индивидуално — действителен член (навършени 18 г.)"),
    /** Индивидуално — спомагателен член (до 18 г.) — иска име на родител/настойник. */
    MINOR("minor", "Индивидуално — спомагателен член (до 18 г.)"),
    /** Колективно — организация — иска наименование. */
    ORG("org", "Колективно — организация"),
}

/** „Интересува ме“ — сървърът приема само тези стойности (останалите отпадат мълчаливо). */
enum class MembershipInterest(val apiValue: String) {
    LIBRARY("Библиотека"),
    FOLKLORE("Фолклорна група „Явор“"),
    DANCES("Народни танци"),
    KIDS("Яворски хлапета"),
    CLUBS("Клубове и кръжоци"),
    VOLUNTEERING("Доброволчество"),
}

/**
 * Полетата, за които сървърът може да върне грешка. [apiField] — името в отговора
 * `{"error": …, "field": "mbName"}` (id-то на полето в страницата на сайта).
 */
enum class MembershipField(val apiField: String) {
    NAME("mbName"), PLACE("mbPlace"), PHONE("mbPhone"), EMAIL("mbEmail"),
    KIND("kind"), PARENT("mbParent"), ORG("mbOrg"), AGREE("mbAgree");

    companion object {
        fun ofApi(field: String?): MembershipField? = entries.firstOrNull { it.apiField == field }
    }
}

/** Попълненото във формата (суровите стойности — почистват се при проверката и изпращането). */
data class MembershipApplication(
    val name: String = "",
    val place: String = "",
    val phone: String = "",
    val email: String = "",
    val kind: MembershipKind = MembershipKind.ADULT,
    val parent: String = "",
    val org: String = "",
    val interests: Set<MembershipInterest> = emptySet(),
    val note: String = "",
    val agree: Boolean = false,
)

/**
 * Правилата на сървъра (api/membership.js), едно към едно: почистване, граници на дължината
 * и проверките в същия ред. Приложението показва всички грешки наведнъж; сървърът връща
 * първата — [firstError] е същата като неговата.
 */
object MembershipRules {
    /** Граници на дължината — като LIMITS в api/membership.js (по-дългото сървърът отрязва). */
    const val NAME_MAX = 120
    const val PLACE_MAX = 200
    const val PHONE_MAX = 40
    const val EMAIL_MAX = 120
    const val PARENT_MAX = 120
    const val ORG_MAX = 160
    const val NOTE_MAX = 2000

    /** Годишният членски внос (в евроцента) — като на сайта: „2,00 €“. */
    const val ANNUAL_FEE_CENTS = 200

    /** Управляващи знаци (без нов ред) → интервал, като clean() на сървъра. */
    private val control = Regex("[\\u0000-\\u0009\\u000b-\\u001f\\u007f]")
    // Интервалите като \\s в JavaScript (и Unicode интервалите). Без флага (?U): Android го отхвърля.
    private const val WS = "[\\s\\u00a0\\u1680\\u2000-\\u200a\\u2028\\u2029\\u202f\\u205f\\u3000\\ufeff]"
    private val newline = Regex("$WS*\\n$WS*")
    private val spaces = Regex("$WS+")
    private val emailPattern = Regex("^[^\\s@<>\",;]+@[^\\s@<>\",;]+\\.[^\\s@<>\",;]+$")

    /** clean(): без управляващи знаци, подрязано, най-много [max] знака. */
    fun clean(value: String, max: Int): String = control.replace(value, " ").trim().take(max)

    /** oneLine(): като [clean], но на един ред. */
    fun oneLine(value: String, max: Int): String = newline.replace(clean(value, max), " ")

    /** Почистените стойности — каквито ги вижда сървърът. Полетата на другите видове членство са празни. */
    fun normalized(a: MembershipApplication): MembershipApplication = a.copy(
        name = oneLine(a.name, NAME_MAX),
        place = oneLine(a.place, PLACE_MAX),
        phone = oneLine(a.phone, PHONE_MAX),
        email = oneLine(a.email, EMAIL_MAX),
        parent = if (a.kind == MembershipKind.MINOR) oneLine(a.parent, PARENT_MAX) else "",
        org = if (a.kind == MembershipKind.ORG) oneLine(a.org, ORG_MAX) else "",
        note = clean(a.note, NOTE_MAX),
    )

    fun nameOk(name: String): Boolean = oneLine(name, NAME_MAX).split(spaces).count { it.isNotEmpty() } >= 2
    fun phoneOk(phone: String): Boolean = oneLine(phone, PHONE_MAX).count { it in '0'..'9' } >= 6
    fun emailOk(email: String): Boolean = oneLine(email, EMAIL_MAX).let { it.isEmpty() || emailPattern.matches(it) }

    /** Всички грешни полета — в реда на проверките на сървъра. Празно — заявлението може да тръгне. */
    fun errors(a: MembershipApplication): List<MembershipField> = buildList {
        if (!nameOk(a.name)) add(MembershipField.NAME)
        if (oneLine(a.place, PLACE_MAX).isEmpty()) add(MembershipField.PLACE)
        if (!phoneOk(a.phone)) add(MembershipField.PHONE)
        if (!emailOk(a.email)) add(MembershipField.EMAIL)
        if (a.kind == MembershipKind.MINOR && oneLine(a.parent, PARENT_MAX).isEmpty()) add(MembershipField.PARENT)
        if (a.kind == MembershipKind.ORG && oneLine(a.org, ORG_MAX).isEmpty()) add(MembershipField.ORG)
        if (!a.agree) add(MembershipField.AGREE)
    }

    /** Първата грешка — същата, която би върнал сървърът. */
    fun firstError(a: MembershipApplication): MembershipField? = errors(a).firstOrNull()

    /** Първото име (за „Благодарим, Иван!“). */
    fun firstName(name: String): String = oneLine(name, NAME_MAX).split(spaces).firstOrNull { it.isNotEmpty() }.orEmpty()

    /** Декларацията от заявлението на сайта (DECL в api/membership.js). */
    const val DECLARATION = "Желая да бъда приет/а за член на НЧ „Васил Левски – 1922“, с. Яворец. Запознат/а съм с Устава " +
        "и се задължавам да плащам годишния членски внос. Съгласен/на съм данните ми да се ползват от " +
        "читалището само за целите на членството."

    /**
     * Текстът на заявлението — като „Копирай текста“/„От моя имейл“ на сайта (резервният път,
     * когато автоматичното изпращане не става). На български: отива до читалището.
     */
    fun letter(a: MembershipApplication, date: String): String {
        val d = normalized(a)
        val rows = buildList {
            add("Имена" to d.name)
            add("Населено място и адрес" to d.place)
            add("Телефон" to d.phone)
            if (d.email.isNotEmpty()) add("Имейл" to d.email)
            add("Вид членство" to d.kind.letterLabel)
            if (d.kind == MembershipKind.MINOR) add("Родител / настойник" to d.parent)
            if (d.kind == MembershipKind.ORG) add("Организация" to d.org)
            val ints = MembershipInterest.entries.filter { it in d.interests }
            if (ints.isNotEmpty()) add("Интереси" to ints.joinToString(", ") { it.apiValue })
            if (d.note.isNotEmpty()) add("Бележка" to d.note)
        }
        return "ДО НАСТОЯТЕЛСТВОТО НА НЧ „ВАСИЛ ЛЕВСКИ – 1922“, С. ЯВОРЕЦ\n\nЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО\n\n" +
            rows.joinToString("\n") { (k, v) -> "$k: $v" } + "\n\n" + DECLARATION + "\n\nДата: " + date + "\n"
    }

    /** Темата на писмото — като на сайта. */
    fun letterSubject(a: MembershipApplication): String = "Заявление за членство — " + oneLine(a.name, NAME_MAX)
}
