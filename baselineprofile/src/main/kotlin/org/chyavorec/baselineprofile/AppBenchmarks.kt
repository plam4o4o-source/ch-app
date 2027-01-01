package org.chyavorec.baselineprofile

import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.ExperimentalMetricApi
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.MemoryUsageMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Измерване (Macrobenchmark) на build-а `benchmarkRelease` на :app (минифициран като release,
 * създаден от Baseline Profile плъгина): старт — студен без и с Baseline профила, топъл (процесът е жив,
 * екранът се прави наново) и горещ (връщане от заден план) — и плавност и памет при превъртане на
 * „Начало“ и на каталога. Без проверки на числата — само отчет (в CI: baseline-profile.yml с
 * „benchmark“, ръчно). Измерване без съдържание на екрана пропада с грешка, вместо да отчете нула кадри.
 *
 * Не върви в обикновения CI (няма устройство; android.yml само го компилира). Ръчно, на свързано
 * устройство или емулатор с API 33+:
 *     ./gradlew :baselineprofile:connectedProdBenchmarkReleaseAndroidTest \
 *         -Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.enabledRules=Macrobenchmark
 * (на емулатор и `…androidx.benchmark.suppressErrors=EMULATOR` — числата там са само ориентир).
 * Резултатите (файловете …-benchmarkData.json): baselineprofile/build/outputs/connected_android_test_additional_output/.
 * При генерирането на профила (`:app:generateBaselineProfile`) плъгинът пуска само BaselineProfileRule —
 * тези тестове се пропускат.
 */
@RunWith(AndroidJUnit4::class)
class AppBenchmarks {

    @get:Rule
    val rule = MacrobenchmarkRule()

    /** Студен старт без AOT компилация — както след инсталиране без профил. */
    @Test
    fun startupWithoutBaselineProfile() = startup(CompilationMode.None(), StartupMode.COLD)

    /** Студен старт с Baseline профила (както след инсталиране от Google Play или с ProfileInstaller). */
    @Test
    fun startupWithBaselineProfile() = startup(WITH_PROFILE, StartupMode.COLD)

    /** Топъл старт: процесът е жив, екранът се създава наново (напр. след „Назад“). */
    @Test
    fun startupWarm() = startup(WITH_PROFILE, StartupMode.WARM)

    /** Горещ старт: приложението се връща от заден план. */
    @Test
    fun startupHot() = startup(WITH_PROFILE, StartupMode.HOT)

    /** Плавност и памет при превъртане на „Начало“ (картите, редовете с книги, събитията, новините). */
    @Test
    fun homeScroll() = scroll(open = { true }) { scrollHomeForBenchmark() }

    /** Плавност и памет при превъртане на каталога. */
    @Test
    fun catalogScroll() = scroll(open = { openCatalogForBenchmark() }) { scrollCatalogForBenchmark() }

    @OptIn(ExperimentalMetricApi::class)
    private fun scroll(open: MacrobenchmarkScope.() -> Boolean, block: MacrobenchmarkScope.() -> Unit) = rule.measureRepeated(
        packageName = targetPackage(),
        metrics = listOf(FrameTimingMetric(), MemoryUsageMetric(MemoryUsageMetric.Mode.Max)),
        compilationMode = WITH_PROFILE,
        iterations = SCROLL_ITERATIONS,
        setupBlock = {
            // Нов процес всеки път: иначе след първото измерване отгоре остава превъртеният екран,
            // съдържанието не се намира и останалите измервания са с нула кадри.
            killProcess()
            coldStartToHome()
            check(open()) { "Екранът за измерване не се зареди (виж logcat, BaselineProfile)" }
        },
        measureBlock = block,
    )

    private fun startup(mode: CompilationMode, startup: StartupMode) {
        var prepared = false
        rule.measureRepeated(
            packageName = targetPackage(),
            metrics = listOf(StartupTimingMetric()),
            compilationMode = mode,
            iterations = STARTUP_ITERATIONS,
            startupMode = startup,
            setupBlock = {
                // Веднъж: въведението да не влиза в измерването (при студен старт след това процесът се
                // спира и всяко измерване е истински студен старт към „Начало“).
                if (!prepared) {
                    coldStartToHome()
                    prepared = true
                }
                pressHome()
            },
        ) {
            startActivityAndWait()
        }
    }

    /** applicationId на целевото приложение (както в [BaselineProfileGenerator]). */
    private fun targetPackage(): String =
        InstrumentationRegistry.getArguments().getString("androidx.benchmark.targetPackageName")
            ?.takeIf { it.isNotBlank() }
            ?: "org.chyavorec.app"

    private companion object {
        const val STARTUP_ITERATIONS = 10
        const val SCROLL_ITERATIONS = 5
        val WITH_PROFILE = CompilationMode.Partial(baselineProfileMode = BaselineProfileMode.Require)
    }
}
