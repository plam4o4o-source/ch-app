package org.chyavorec.core

import kotlinx.coroutines.CancellationException

/**
 * Кратките измервания „колко отне“ — само вид на работата и изход („ok“, „error“), никога адреси, заявки или
 * съдържание. Без получател ([sink]) не прави нищо; приложението задава такъв само при съгласие на читателя.
 */
object Timings {
    /** Имената са постоянни: малко на брой, за да се сравняват между версиите. */
    enum class Work(val id: String) {
        CATALOG("catalog_load"), NEWS("news_load"), EVENTS("events_load"), YAVORA("yavora_answer"),
    }

    /** Започнато измерване; неприключеното не се изпраща. */
    fun interface Span {
        fun stop(result: String)
    }

    fun interface Sink {
        fun begin(work: Work): Span?
    }

    @Volatile var sink: Sink? = null

    @PublishedApi internal fun begin(work: Work): Span? = sink?.let { s -> runCatching { s.begin(work) }.getOrNull() }

    /** Изпълнява [block] и отчита времето му; [result] — изходът с една дума, `null` — не се отчита. */
    suspend inline fun <T> measure(work: Work, result: (T) -> String?, block: suspend () -> T): T {
        val span = begin(work) ?: return block()
        val value = try {
            block()
        } catch (e: CancellationException) {
            // Екранът е затворен — не е нито успех, нито грешка.
            throw e
        } catch (e: Throwable) {
            runCatching { span.stop("error") }
            throw e
        }
        result(value)?.let { runCatching { span.stop(it) } }
        return value
    }
}

/** Изходът на [Outcome] за [Timings]. */
fun Outcome<*>.timingResult(): String = if (this is Outcome.Success) "ok" else "error"
