package org.chyavorec.app

import android.os.Bundle
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.di.AppContainerOwner
import org.chyavorec.app.push.AppCheckProvider
import org.chyavorec.app.push.PushTopicSync
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.TimeUnit

/**
 * Временно (клон debug/w46-push): истинският Firebase проект — регистрация, теми, отписване, App Check.
 * Нищо не се изпраща. В изхода няма номера, токени и ключове — само изход и вид на грешката.
 */
@RunWith(AndroidJUnit4::class)
class FirebaseRealTest {
    private val ins = InstrumentationRegistry.getInstrumentation()
    private val app get() = ins.targetContext.applicationContext
    private val c get() = (app as AppContainerOwner).appContainer

    private fun say(text: String) = ins.sendStatus(0, Bundle().apply { putString("REAL", text) })
    private fun safe(e: Throwable?): String = generateSequence(e) { it.cause }.take(4).joinToString(" <- ") {
        it.javaClass.simpleName + ": " + it.message.orEmpty().replace(Regex("[A-Za-z0-9_:-]{18,}"), "***").take(160)
    }

    @Test fun registration() = runBlocking<Unit> {
        say("проект: " + (FirebaseApp.getApps(app).firstOrNull()?.options?.projectId ?: "няма") + ", известия: ${c.push.available}")
        with(c.settings) { setNotifyNews(true); setNotifyEvents(true); setNotifyMessages(true); setPushTest(true); setPushTopics(null, 0) }
        suspend fun step(name: String, before: suspend () -> Unit = {}) {
            before()
            var ok = false
            val t = System.currentTimeMillis()
            for (i in 1..4) { ok = PushTopicSync.sync(app, c); if (ok) break; Thread.sleep(8_000) }
            val s = c.settings.pushTopics()
            say("$name: ${if (ok) "успешно" else "НЕУСПЕШНО"} за ${System.currentTimeMillis() - t} ms; теми ${s?.topics?.map { it.id }}, регистрация ${s?.registered}")
        }
        step("абониране за трите теми и пробната")
        step("изключени новини") { c.settings.setNotifyNews(false) }
        step("всичко изключено") { with(c.settings) { setNotifyEvents(false); setNotifyMessages(false); setPushTest(false) } }
        for ((name, block) in listOf<Pair<String, suspend () -> Unit>>("пряко регистриране" to { c.push.register() }, "пряко отписване" to { c.push.unregister() })) {
            say(name + ": " + runCatching { block() }.fold({ "успешно" }, { safe(it) }))
        }
    }

    @Test fun appCheck() {
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(AppCheckProvider.factory(), false)
        val done = java.util.concurrent.CountDownLatch(1)
        FirebaseAppCheck.getInstance().getAppCheckToken(true).addOnCompleteListener { t ->
            say("App Check: " + if (t.isSuccessful) "токен получен" else safe(t.exception)); done.countDown()
        }
        if (!done.await(40, TimeUnit.SECONDS)) say("App Check: няма отговор")
        val t = System.currentTimeMillis()
        val sent = runBlocking { c.attestation.token() }
        say("заявка на ЯВОРА: ${if (sent == null) "без токен" else "с токен"}, изчакване ${System.currentTimeMillis() - t} ms")
    }
}
