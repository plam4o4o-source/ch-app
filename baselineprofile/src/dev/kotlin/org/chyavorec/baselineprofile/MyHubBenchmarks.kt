package org.chyavorec.baselineprofile

import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Плавността на „Моето“ след вход (Macrobenchmark, времето на кадрите) — на dev варианта с демо данни
 * (вход DEMO-0001, без истински профил): в prod няма демо вход, затова пътищата на профила спират до госта.
 *
 * Изолирано от изданията: вариантът „dev“ на модула съществува само с -PdevBenchmark=true (виж
 * build.gradle.kts), а класът е в src/dev — генераторът на профила не го компилира. Ръчно, на
 * устройство или емулатор с API 33+ (в CI — baseline-profile.yml с „benchmark“, задачата „benchmark-my“):
 *     ./gradlew -PdevBenchmark=true :baselineprofile:connectedDevBenchmarkReleaseAndroidTest \
 *         -Pandroid.testInstrumentationRunnerArguments.class=org.chyavorec.baselineprofile.MyHubBenchmarks
 */
@RunWith(AndroidJUnit4::class)
class MyHubBenchmarks {

    @get:Rule
    val rule = MacrobenchmarkRule()

    /** Превъртане на „Днес“: картите, сроковете, „Сега чета“. */
    @Test
    fun myScroll() = measure { scrollSignedInMyForBenchmark() }

    /** Днес → Четене (и превъртане: целта, графиките, значките) → Профил → Днес. */
    @Test
    fun myTabs() = measure { switchHubTabsForBenchmark() }

    private fun measure(block: MacrobenchmarkScope.() -> Unit) = rule.measureRepeated(
        packageName = TARGET,
        metrics = listOf(FrameTimingMetric()),
        compilationMode = CompilationMode.Partial(baselineProfileMode = BaselineProfileMode.Require),
        iterations = ITERATIONS,
        setupBlock = {
            // Нов процес — първото отваряне на разделите е и първото изпълнение на кода им.
            killProcess()
            coldStartToHome()
            check(openSignedInMyForBenchmark()) { "„Моето“ след вход не се отвори (виж logcat, BaselineProfile)" }
        },
        measureBlock = block,
    )

    private companion object {
        const val TARGET = "org.chyavorec.app.dev"
        const val ITERATIONS = 5
    }
}
