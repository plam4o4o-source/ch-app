package org.chyavorec.core

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import java.io.IOException
import java.net.SocketTimeoutException
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** Какво излиза от телефона при включени отчети: без лични данни, без излишни и без повторения. */
class ReportsTest {
    @AfterTest fun off() {
        Timings.sink = null
        Diagnostics.reporter = null
    }

    private class OddError(val code: Int) : RuntimeException("карта 7654321")

    @Test fun `почистената грешка е същият вид и стек, без номера и адреси`() {
        val cause = IllegalArgumentException("ПИН 4321 на Мария")
        val e = IllegalStateException("карта 1234567 https://chyavorec.org/api/x?pin=0000", cause)
        val c = SafeThrowable.clean(e)
        assertIs<IllegalStateException>(c)
        assertContentEquals(e.stackTrace, c.stackTrace)
        assertIs<IllegalArgumentException>(c.cause)
        val all = generateSequence<Throwable>(c) { it.cause }.joinToString("|") { it.message.orEmpty() }
        for (secret in listOf("1234567", "0000", "4321", "/api")) assertFalse(secret in all, all)
        assertTrue("https://chyavorec.org/…" in all, all)
        assertSame(c, SafeThrowable.clean(c), "второ почистване не променя нищо")
    }

    @Test fun `вид без текстов конструктор остава с името си`() {
        val c = SafeThrowable.clean(OddError(5))
        assertIs<SafeThrowable.Cleaned>(c)
        assertTrue("OddError" in c.message.orEmpty() && "7654321" !in c.message.orEmpty(), c.message)
    }

    @Test fun `чистата грешка, паметта и кръговите причини`() {
        val plain = IllegalStateException("closed")
        assertSame(plain, SafeThrowable.clean(plain))
        val oom = OutOfMemoryError("Failed to allocate 1234567 bytes")
        assertSame(oom, SafeThrowable.clean(oom))
        val a = RuntimeException("карта 1234567")
        val b = RuntimeException("b", a)
        a.initCause(b)
        assertFalse("1234567" in SafeThrowable.clean(a).message.orEmpty())
        val s = RuntimeException("ok").apply { addSuppressed(RuntimeException("карта 1234567")) }
        assertEquals(0, SafeThrowable.clean(s).suppressed.size)
    }

    @Test fun `значими са само дефектите, веднъж и ограничено`() {
        val f = NonFatalFilter(max = 3)
        assertFalse(f.accept("news", IOException("x")))
        assertFalse(f.accept("news", RuntimeException(SocketTimeoutException())))
        assertFalse(f.accept("news", CancellationException()))
        val e = IllegalStateException("x")
        assertTrue(f.accept("news", e))
        assertFalse(f.accept("news", e))
        assertTrue(f.accept("events", e))
        assertTrue(f.accept("catalog", e))
        assertFalse(f.accept("other", e))
    }

    @Test fun `дневникът подава грешката и на отчетите, а те не му пречат`() {
        val got = mutableListOf<String>()
        Diagnostics.reporter = { tag, _ -> got += tag; error("отказ") }
        Diagnostics.record("a.b", IllegalStateException())
        assertEquals(listOf("a.b"), got)
    }

    @Test fun `измерването отчита само изхода и не променя резултата`() = runTest {
        assertEquals(1, Timings.measure(Timings.Work.NEWS, { "ok" }) { 1 })
        val got = mutableListOf<String>()
        Timings.sink = Timings.Sink { w -> Timings.Span { got += "${w.id}:$it" } }
        assertEquals(2, Timings.measure(Timings.Work.NEWS, { "ok" }) { 2 })
        assertEquals(3, Timings.measure(Timings.Work.EVENTS, { null }) { 3 })
        assertFailsWith<IllegalStateException> { Timings.measure<Int>(Timings.Work.CATALOG, { "ok" }) { error("x") } }
        assertFailsWith<CancellationException> { Timings.measure<Int>(Timings.Work.YAVORA, { "ok" }) { throw CancellationException() } }
        assertEquals(listOf("news_load:ok", "catalog_load:error"), got)
        Timings.sink = Timings.Sink { error("отказ") }
        assertEquals(4, Timings.measure(Timings.Work.NEWS, { "ok" }) { 4 })
    }

    @Test fun `имената се побират в ограниченията на Firebase`() {
        Timings.Work.entries.forEach { assertTrue(Regex("[a-z_]{1,32}").matches(it.id)) }
    }
}
