package org.chyavorec.core

import java.io.IOException
import java.util.Collections
import java.util.IdentityHashMap

/**
 * Грешка за отчет извън телефона: същият вид и същият стек, а съобщенията — през [DiagnosticSanitizer]
 * (без номера, имена, текст от данните и пътя на адресите). Ако няма какво да се чисти, е самата тя.
 */
object SafeThrowable {
    /** Заместител, когато видът на грешката не може да се създаде наново — той е в съобщението. */
    class Cleaned(message: String) : RuntimeException(message)

    private const val MAX_DEPTH = 8

    fun clean(error: Throwable): Throwable {
        // Препълнена памет или стек: без излишна работа; съобщенията на машината са само числа за паметта.
        if (error is VirtualMachineError) return error
        return try {
            if (isClean(error)) error else copy(error, 0, seen())
        } catch (_: Throwable) {
            Cleaned(error.javaClass.name).apply { stackTrace = error.stackTrace }
        }
    }

    private fun outgoing(message: String?): String = DiagnosticSanitizer.text(message, paths = false)

    private fun seen(): MutableSet<Throwable> = Collections.newSetFromMap(IdentityHashMap())

    private fun isClean(error: Throwable): Boolean {
        val seen = seen()
        var t: Throwable? = error
        while (t != null && seen.add(t)) {
            val raw = t.message
            if (!raw.isNullOrEmpty() && outgoing(raw) != raw) return false
            // Прибавените грешки (suppressed) също стигат до отчета.
            if (t.suppressed.isNotEmpty()) return false
            t = t.cause
        }
        return true
    }

    private fun copy(t: Throwable, depth: Int, seen: MutableSet<Throwable>): Throwable {
        seen += t
        val message = outgoing(t.message)
        val out = sameKind(t, message) ?: Cleaned("${t.javaClass.name}: $message")
        out.stackTrace = t.stackTrace
        val cause = t.cause?.takeIf { it !in seen && depth < MAX_DEPTH }
        // Някои видове вече имат причина от конструктора — тогава остава без нея.
        if (cause != null) runCatching { out.initCause(copy(cause, depth + 1, seen)) }
        return out
    }

    private fun sameKind(t: Throwable, message: String): Throwable? = runCatching {
        val made = t.javaClass.getConstructor(String::class.java).newInstance(message)
        made.takeIf { it.message.orEmpty() == message && it.cause == null }
    }.getOrNull()
}

/**
 * Кои прихванати грешки са значими извън телефона: липсата на връзка и отговорите на мрежата не са
 * дефект; една и съща се отчита веднъж, а всичко — най-много [max] пъти за едно пускане.
 */
class NonFatalFilter(private val max: Int = 10) {
    private val sent = HashSet<String>()

    fun accept(tag: String, error: Throwable): Boolean {
        if (DiagnosticSanitizer.isCancellation(error) || chain(error).any { it is IOException }) return false
        val place = error.stackTrace.firstOrNull { it.className.startsWith("org.chyavorec") } ?: error.stackTrace.firstOrNull()
        return synchronized(sent) { sent.size < max && sent.add("$tag|${error.javaClass.name}|$place") }
    }

    private fun chain(t: Throwable): Sequence<Throwable> = generateSequence(t) { it.cause.takeIf { c -> c !== it } }.take(10)
}
