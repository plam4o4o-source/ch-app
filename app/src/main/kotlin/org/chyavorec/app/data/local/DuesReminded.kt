package org.chyavorec.app.data.local

/**
 * Показаните напомняния за членския внос — „година:брой:отпечатък“ за всеки член с вход на този телефон, разделени
 * с „;“. Телефонът може да е общ: напомнянето до единия не бива да мине за напомняне и до другия. Само за последната
 * година; номерът не се пази ([fingerprint]).
 *
 * Записът отпреди (само „година:брой“) не казва чий е — важи за всеки, докато не бъде заменен: повторено
 * напомняне е по-лошо от едно пропуснато.
 */
internal object DuesReminded {
    /** Повече членове на един телефон не се очакват; най-старият запис отпада. */
    private const val MAX_MEMBERS = 8

    private class Entry(val year: Int, val count: Int, val member: String?) {
        override fun toString() = listOfNotNull(year, count, member).joinToString(":")
    }

    private fun decode(raw: String?): List<Entry> = raw.orEmpty().split(';').mapNotNull { part ->
        val f = part.split(':')
        val year = f.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
        val count = f.getOrNull(1)?.toIntOrNull()?.takeIf { it > 0 } ?: return@mapNotNull null
        Entry(year, count, f.getOrNull(2)?.takeIf { it.isNotEmpty() })
    }

    fun count(raw: String?, year: Int, member: String): Int {
        val all = decode(raw).filter { it.year == year }
        val key = key(member)
        return (all.firstOrNull { it.member == key } ?: all.firstOrNull { it.member == null })?.count ?: 0
    }

    /** [raw] с [count] за [member]; другите членове за същата година остават. */
    fun with(raw: String?, year: Int, member: String, count: Int): String {
        val key = key(member)
        val others = decode(raw).filter { it.year == year && it.member != null && it.member != key }
        return (others + Entry(year, count, key)).takeLast(MAX_MEMBERS).joinToString(";")
    }

    private fun key(member: String) = fingerprint("member-dues", member).take(16)
}
