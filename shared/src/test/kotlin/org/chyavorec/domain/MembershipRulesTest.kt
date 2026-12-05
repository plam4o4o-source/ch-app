package org.chyavorec.domain

import org.chyavorec.domain.model.MembershipApplication
import org.chyavorec.domain.model.MembershipField
import org.chyavorec.domain.model.MembershipInterest
import org.chyavorec.domain.model.MembershipKind
import org.chyavorec.domain.model.MembershipRules
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Проверките на заявлението — същите случаи като scripts/membership.test.js на сайта. */
class MembershipRulesTest {
    private val good = MembershipApplication(
        name = "Иван Петров Иванов", place = "с. Яворец, ул. Първа 1", phone = "0888 123 456",
        email = "ivan@example.com", kind = MembershipKind.ADULT, interests = setOf(MembershipInterest.LIBRARY),
        note = "Здравейте!\nБлагодаря.", agree = true,
    )

    @Test fun goodApplicationPasses() {
        assertEquals(emptyList(), MembershipRules.errors(good))
        assertNull(MembershipRules.firstError(good))
    }

    @Test fun sameRulesAsTheServer() {
        assertEquals(MembershipField.NAME, MembershipRules.firstError(good.copy(name = "Иван")))
        assertEquals(MembershipField.NAME, MembershipRules.firstError(good.copy(name = "  Иван  ")))
        assertEquals(MembershipField.PLACE, MembershipRules.firstError(good.copy(place = " ")))
        assertEquals(MembershipField.PHONE, MembershipRules.firstError(good.copy(phone = "12")))
        assertEquals(MembershipField.PHONE, MembershipRules.firstError(good.copy(phone = "тел. 12-34-5")))
        assertEquals(MembershipField.EMAIL, MembershipRules.firstError(good.copy(email = "ivan@")))
        assertEquals(MembershipField.EMAIL, MembershipRules.firstError(good.copy(email = "ivan@abv")))
        assertEquals(MembershipField.EMAIL, MembershipRules.firstError(good.copy(email = "a<b>@abv.bg")))
        assertNull(MembershipRules.firstError(good.copy(email = "")))
        assertNull(MembershipRules.firstError(good.copy(email = "  ")))
        assertEquals(MembershipField.PARENT, MembershipRules.firstError(good.copy(kind = MembershipKind.MINOR)))
        assertNull(MembershipRules.firstError(good.copy(kind = MembershipKind.MINOR, parent = "Петър Иванов")))
        assertEquals(MembershipField.ORG, MembershipRules.firstError(good.copy(kind = MembershipKind.ORG)))
        assertNull(MembershipRules.firstError(good.copy(kind = MembershipKind.ORG, org = "СНЦ „Яворец“")))
        assertEquals(MembershipField.AGREE, MembershipRules.firstError(good.copy(agree = false)))
        assertEquals(MembershipField.NAME, MembershipRules.firstError(MembershipApplication()))
    }

    @Test fun allErrorsInServerOrder() {
        assertEquals(
            listOf(MembershipField.NAME, MembershipField.PLACE, MembershipField.PHONE, MembershipField.PARENT, MembershipField.AGREE),
            MembershipRules.errors(MembershipApplication(kind = MembershipKind.MINOR)),
        )
    }

    @Test fun parentOrOrgOfTheOtherKindIsIgnored() {
        // Родителят е попълнен, но видът е „организация“ — иска се организацията, родителят отпада.
        val a = good.copy(kind = MembershipKind.ORG, parent = "Петър Иванов", org = "Клуб")
        val n = MembershipRules.normalized(a)
        assertEquals("", n.parent)
        assertEquals("Клуб", n.org)
    }

    @Test fun cleaningLikeTheServer() {
        // Управляващите знаци стават интервали, новите редове — интервал на един ред; бележката пази редовете.
        assertEquals("Иван Петров", MembershipRules.oneLine(" Иван\n  Петров\t", 120))
        assertEquals("a b", MembershipRules.oneLine("a\u0007b", 120))
        assertEquals("ред 1\nред 2", MembershipRules.clean("ред 1\nред 2", 2000))
        assertEquals(120, MembershipRules.oneLine("я".repeat(500), MembershipRules.NAME_MAX).length)
        // Неразделящ интервал между имената също е разделител (\s в JavaScript е Unicode).
        assertTrue(MembershipRules.nameOk("Иван Петров"))
        assertEquals("Иван", MembershipRules.firstName("  Иван Петров"))
    }

    @Test fun letterMatchesTheSiteText() {
        val text = MembershipRules.letter(good.copy(interests = setOf(MembershipInterest.VOLUNTEERING, MembershipInterest.LIBRARY)), "05.12.2026")
        assertTrue(text.startsWith("ДО НАСТОЯТЕЛСТВОТО НА НЧ „ВАСИЛ ЛЕВСКИ – 1922“, С. ЯВОРЕЦ\n\nЗАЯВЛЕНИЕ ЗА ЧЛЕНСТВО\n\nИмена: Иван Петров Иванов\n"))
        assertTrue("Вид членство: Индивидуално — действителен член (навършени 18 г.)" in text)
        // Интересите — в реда на формуляра.
        assertTrue("Интереси: Библиотека, Доброволчество" in text)
        assertTrue(text.contains(MembershipRules.DECLARATION))
        assertTrue(text.endsWith("Дата: 05.12.2026\n"))
        assertEquals("Заявление за членство — Иван Петров Иванов", MembershipRules.letterSubject(good))
    }
}
