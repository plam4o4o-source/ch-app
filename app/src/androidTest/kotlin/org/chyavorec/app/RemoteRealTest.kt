package org.chyavorec.app

import android.os.Bundle
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.di.AppContainerOwner
import org.junit.Test
import org.junit.runner.RunWith

/** Временно (клон debug/w46-push): дистанционните настройки от истинския проект — само четене. */
@RunWith(AndroidJUnit4::class)
class RemoteRealTest {
    private val ins = InstrumentationRegistry.getInstrumentation()

    @Test fun remote() = runBlocking<Unit> {
        fun say(text: String) = ins.sendStatus(0, Bundle().apply { putString("REAL", text) })
        val c = (ins.targetContext.applicationContext as AppContainerOwner).appContainer
        val (auto, _) = c.settings.remoteTimes()
        say("изтеглени при отварянето: ${auto > 0}, отчети: ${c.telemetry.available}")
        c.settings.setRemote("{}", 0); c.settings.setRemoteTried(0)
        val t = System.currentTimeMillis()
        c.remote.refresh()
        val (at, _) = c.settings.remoteTimes()
        say("пряко изтегляне: ${if (at > 0) "успешно" else "НЕУСПЕШНО"} за ${System.currentTimeMillis() - t} ms; настройки ${c.settings.current().remote}")
        c.remote.refresh()
        say("второ питане веднага: ${if (c.settings.remoteTimes().first == at) "без мрежа (12 ч)" else "НОВА ЗАЯВКА"}")
    }

    /** Измерванията при принудително зареждане: само публични данни от сайта, без ЯВОРА и без вход. */
    @Test fun timings() = runBlocking<Unit> {
        val c = (ins.targetContext.applicationContext as AppContainerOwner).appContainer
        c.settings.setSharePerformance(true)
        Thread.sleep(6_000)
        c.newsRepository.latest(force = true)
        c.eventsRepository.events(force = true)
        c.catalogRepository.searcher(force = true)
        c.catalogRepository.clear()
        c.catalogRepository.searcher(force = true)
        Thread.sleep(3_000)
        c.settings.setSharePerformance(false)
        Thread.sleep(2_000)
    }
}
