package org.chyavorec.app.data.local

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class DuesRemindedTest {
    @Test fun eachMemberHasItsOwnCount() {
        var raw: String? = null
        assertEquals(0, DuesReminded.count(raw, 2026, "7"))
        raw = DuesReminded.with(raw, 2026, "7", 2)
        raw = DuesReminded.with(raw, 2026, "8", 1)
        assertEquals(listOf(2, 1, 0), listOf("7", "8", "9").map { DuesReminded.count(raw, 2026, it) })
        assertFalse(raw.contains("member") || raw.split(';').any { it.endsWith(":7") || it.endsWith(":8") }, "номерът не се пази: $raw")
        // Новата година започва отначало и старите записи отпадат.
        assertEquals(0, DuesReminded.count(raw, 2027, "7"))
        raw = DuesReminded.with(raw, 2027, "7", 1)
        assertEquals(1, raw.split(';').size)
    }

    /** Записът от 1.2.68 и по-старите („година:брой“) не кара никой да получи напомнянето втори път. */
    @Test fun theOldRecordCountsForWhoeverIsSignedIn() {
        assertEquals(1, DuesReminded.count("2026:1", 2026, "7"))
        val next = DuesReminded.with("2026:1", 2026, "7", 2)
        assertEquals(2, DuesReminded.count(next, 2026, "7"))
        assertEquals(0, DuesReminded.count(next, 2026, "8"))
        for (broken in listOf("", "боклук", "2026", "2026:", ":1", "2026:x:y")) assertEquals(0, DuesReminded.count(broken, 2026, "7"), broken)
    }

    @Test fun theListStaysShort() {
        val raw = (1..30).fold(null as String?) { r, n -> DuesReminded.with(r, 2026, "$n", 1) }!!
        assertEquals(8, raw.split(';').size)
        assertEquals(1, DuesReminded.count(raw, 2026, "30"))
    }
}
