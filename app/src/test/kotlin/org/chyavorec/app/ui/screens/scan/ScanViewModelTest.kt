package org.chyavorec.app.ui.screens.scan

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import android.content.Context
import android.content.ContextWrapper
import kotlinx.coroutines.CompletableDeferred
import org.chyavorec.app.FakeBarcodeScanner
import org.chyavorec.app.MainDispatcherRule
import org.chyavorec.app.data.scan.BarcodeScanner
import org.chyavorec.app.data.scan.ScanOutcome
import org.chyavorec.app.TestResources
import org.chyavorec.app.ui.RefreshOnReconnect
import org.chyavorec.app.ui.wantsReconnectRefresh
import org.chyavorec.core.AppError
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.core.ScanTarget
import org.chyavorec.data.catalog.KatalogParser
import org.chyavorec.data.repository.CatalogRepository
import org.chyavorec.domain.model.CatalogSnapshot
import org.chyavorec.domain.repository.InMemoryPayloadCache
import org.chyavorec.domain.service.CatalogService
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Скенерът без връзка и без кеш на каталога (напр. веднага след „Изчисти кеша“): не виси
 * на „Зареждаме каталога…“, а показва грешка; сканираният код не се губи и се търси, щом
 * каталогът се зареди — с „Опитай отново“ или сам, при връщане на връзката.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ScanViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @get:Rule val main = MainDispatcherRule(dispatcher)
    private val clock = FixedClock(java.time.Instant.parse("2026-09-26T10:00:00Z"))

    private class Service : CatalogService {
        var online = false
        var fetches = 0
        var raw = TestResources.text("katalog-sample.json")
        override suspend fun fetchCatalog(): Outcome<Pair<String, CatalogSnapshot>> {
            fetches++
            if (!online) return Outcome.Failure(AppError.Network)
            return Outcome.Success(raw to KatalogParser.parse(raw))
        }
    }

    private fun repo(service: CatalogService) = CatalogRepository(service, InMemoryPayloadCache(), clock, dispatcher)

    @Test fun offlineWithoutCacheShowsAnErrorAndKeepsTheScannedCodeUntilReconnect() = runTest(dispatcher) {
        val service = Service()
        val vm = ScanViewModel(repo(service), FakeBarcodeScanner())
        assertEquals(ScanCatalogStatus.LOADING, vm.catalogStatus.value)
        advanceUntilIdle()
        assertEquals(ScanCatalogStatus.UNAVAILABLE, vm.catalogStatus.value, "грешка, не безкраен „Зареждаме каталога…“")
        assertIs<RefreshOnReconnect>(vm)
        assertTrue(vm.reconnectState.wantsReconnectRefresh(), "при връщане на връзката опитва сам")

        vm.onCode("399666")
        advanceUntilIdle()
        assertNull(vm.result.value)
        assertEquals(ScanTarget.Inventory(399666), vm.waiting.value, "кодът е запазен")

        // Връзката се върна.
        service.online = true
        vm.refreshOnReconnect()
        advanceUntilIdle()
        assertEquals(ScanCatalogStatus.READY, vm.catalogStatus.value)
        assertNull(vm.waiting.value)
        val hit = assertIs<ScanResult.Hit>(vm.result.value, "запазеният код е потърсен")
        assertEquals(399666L, hit.book.inv)
        assertFalse(vm.reconnectState.wantsReconnectRefresh(), "каталогът е готов — без повторно зареждане")
    }

    @Test fun retryLoadsTheCatalogAndLaterCodesAreLookedUpDirectly() = runTest(dispatcher) {
        val service = Service()
        val vm = ScanViewModel(repo(service), FakeBarcodeScanner())
        advanceUntilIdle()
        assertEquals(ScanCatalogStatus.UNAVAILABLE, vm.catalogStatus.value)
        vm.retry()
        assertEquals(ScanCatalogStatus.LOADING, vm.catalogStatus.value)
        advanceUntilIdle()
        assertEquals(ScanCatalogStatus.UNAVAILABLE, vm.catalogStatus.value, "пак без връзка — пак грешка")

        service.online = true
        vm.retry()
        advanceUntilIdle()
        assertEquals(ScanCatalogStatus.READY, vm.catalogStatus.value)
        assertNull(vm.result.value, "нищо не е чакало")
        val fetches = service.fetches
        vm.retry()
        advanceUntilIdle()
        assertEquals(fetches, service.fetches, "готовият каталог не се зарежда пак")

        vm.onCode("399666")
        advanceUntilIdle()
        assertEquals(399666L, assertIs<ScanResult.Hit>(vm.result.value).book.inv)
        vm.dismiss()
        vm.onCode("12345678")
        advanceUntilIdle()
        assertEquals(ScanTarget.Inventory(12345678), assertIs<ScanResult.Miss>(vm.result.value).target)
    }

    @Test fun codesThatAreNotBooksDoNotWaitForTheCatalog() = runTest(dispatcher) {
        val service = Service()
        val vm = ScanViewModel(repo(service), FakeBarcodeScanner())
        advanceUntilIdle()
        vm.onCode("https://example.com/x")
        advanceUntilIdle()
        assertIs<ScanTarget.Unknown>(assertIs<ScanResult.Miss>(vm.result.value).target)
        assertNull(vm.waiting.value)
    }

    @Test fun clearingTheCacheReloadsTheCatalog() = runTest(dispatcher) {
        val service = Service().apply { online = true }
        val repo = repo(service)
        val vm = ScanViewModel(repo, FakeBarcodeScanner())
        advanceUntilIdle()
        assertEquals(ScanCatalogStatus.READY, vm.catalogStatus.value)

        service.online = false
        repo.clear()
        advanceUntilIdle()
        assertEquals(ScanCatalogStatus.UNAVAILABLE, vm.catalogStatus.value, "без търсачка към изчистения каталог")
        vm.onCode("399666")
        advanceUntilIdle()
        assertEquals(ScanTarget.Inventory(399666), vm.waiting.value)
        service.online = true
        vm.refreshOnReconnect()
        advanceUntilIdle()
        assertEquals(399666L, assertIs<ScanResult.Hit>(vm.result.value).book.inv)
    }

    /** „Въведи номера на ръка“: същата справка като при сканиране, без изчакването между еднакви кодове. */
    @Test fun manualEntryLooksUpTheSameWayAsAScan() = runTest(dispatcher) {
        val vm = ScanViewModel(repo(Service().apply { online = true }), FakeBarcodeScanner())
        advanceUntilIdle()
        vm.onManual("399666")
        advanceUntilIdle()
        assertEquals(399666L, assertIs<ScanResult.Hit>(vm.result.value).book.inv)
        vm.dismiss()
        // Същият номер веднага пак — ръчното въвеждане не се „отскача“ като камерата.
        vm.onManual(" 399666 ")
        advanceUntilIdle()
        assertEquals(399666L, assertIs<ScanResult.Hit>(vm.result.value).book.inv)
        vm.dismiss()
        vm.onManual("абв")
        advanceUntilIdle()
        assertIs<ScanTarget.Unknown>(assertIs<ScanResult.Miss>(vm.result.value).target)
    }

    /** Книга, добавена след последното сваляне на каталога: каталогът се опреснява веднъж и се намира. */
    @Test fun missingCodeRefreshesAStaleCatalogOnce() = runTest(dispatcher) {
        val service = Service().apply { online = true }
        val vm = ScanViewModel(repo(service), FakeBarcodeScanner())
        advanceUntilIdle()
        assertEquals(1, service.fetches)
        clock.advanceSeconds(10 * 60)
        service.raw = service.raw.replace("\"inv\": 399666,", "\"inv\": 399667,")

        vm.onManual("399667")
        advanceUntilIdle()
        assertEquals(399667L, assertIs<ScanResult.Hit>(vm.result.value).book.inv)
        assertEquals(2, service.fetches)
        vm.dismiss()
        // Следващата липсваща книга веднага след това — „няма я“ без ново сваляне.
        vm.onManual("12345678")
        advanceUntilIdle()
        assertIs<ScanResult.Miss>(vm.result.value)
        assertEquals(2, service.fetches)
    }

    private val activity = ContextWrapper(null)

    /** Скенерът на Google се отваря сам веднъж; разчетеният код минава през същата справка. */
    @Test fun scannedCodeIsLookedUpAndTheScannerOpensByItselfOnlyOnce() = runTest(dispatcher) {
        val scanner = FakeBarcodeScanner(ScanOutcome.Code("399666"))
        val vm = ScanViewModel(repo(Service().apply { online = true }), scanner)
        advanceUntilIdle()
        vm.scan(activity, auto = true)
        advanceUntilIdle()
        assertEquals(1, scanner.calls)
        assertEquals(ScannerState.IDLE, vm.scannerState.value)
        assertEquals(399666L, assertIs<ScanResult.Hit>(vm.result.value).book.inv)
        vm.dismiss()
        // Повторното показване на екрана (напр. след завъртане) не отваря скенера пак…
        vm.scan(activity, auto = true)
        advanceUntilIdle()
        assertEquals(1, scanner.calls)
        // …а „Сканирай баркод“ — да.
        vm.scan(activity)
        advanceUntilIdle()
        assertEquals(2, scanner.calls)
    }

    /** „Назад“ от скенера: без резултат, екранът остава; без Play услуги — „недостъпен“ (ръчно въвеждане). */
    @Test fun cancelledAndUnavailableScanner() = runTest(dispatcher) {
        val scanner = FakeBarcodeScanner(ScanOutcome.Cancelled, ScanOutcome.Unavailable)
        val vm = ScanViewModel(repo(Service().apply { online = true }), scanner)
        advanceUntilIdle()
        vm.scan(activity, auto = true)
        advanceUntilIdle()
        assertEquals(ScannerState.IDLE, vm.scannerState.value)
        assertNull(vm.result.value)
        vm.scan(activity)
        advanceUntilIdle()
        assertEquals(ScannerState.UNAVAILABLE, vm.scannerState.value)
        assertNull(vm.result.value)
        // Ръчното въвеждане работи и без скенер.
        vm.onManual("399666")
        advanceUntilIdle()
        assertEquals(399666L, assertIs<ScanResult.Hit>(vm.result.value).book.inv)
    }

    /** Скенер, който не отговаря на първото отваряне ([left]), а на следващите — с книгата. */
    private class LeftBehindScanner : BarcodeScanner {
        val left = CompletableDeferred<ScanOutcome>()
        var calls = 0
        override suspend fun scan(activity: Context): ScanOutcome = if (calls++ == 0) left.await() else ScanOutcome.Code("399666")
    }

    /**
     * Android 8–10: скенерът е отделна задача — човекът отива в друго приложение и се връща през нашата карта, без
     * отговор от него. „Сканирай баркод“ пак работи и отваря нов, а изоставеният вече не отговаря.
     */
    @Test fun aScannerLeftBehindDoesNotBlockTheButton() = runTest(dispatcher) {
        val scanner = LeftBehindScanner()
        val vm = ScanViewModel(repo(Service().apply { online = true }), scanner)
        advanceUntilIdle()
        vm.launcher.onShown()
        vm.scan(activity, auto = true)
        vm.scan(activity)
        advanceUntilIdle()
        assertEquals(ScannerState.OPEN, vm.scannerState.value)
        assertEquals(1, scanner.calls, "докато скенерът се отваря, второ докосване не отваря друг")

        vm.launcher.onHidden()
        vm.launcher.onShown()
        assertEquals(ScannerState.IDLE, vm.scannerState.value)
        vm.scan(activity)
        advanceUntilIdle()
        assertEquals(2, scanner.calls)
        assertEquals(399666L, assertIs<ScanResult.Hit>(vm.result.value).book.inv)
        vm.dismiss()
        scanner.left.complete(ScanOutcome.Code("12345678"))
        advanceUntilIdle()
        assertNull(vm.result.value)
        assertEquals(ScannerState.IDLE, vm.scannerState.value)
    }

    /** Обикновеното затваряне: екранът се показва миг преди отговора — кодът пак се търси. */
    @Test fun theAnswerMayComeAfterTheScreenIsBack() = runTest(dispatcher) {
        val scanner = LeftBehindScanner()
        val vm = ScanViewModel(repo(Service().apply { online = true }), scanner)
        advanceUntilIdle()
        vm.scan(activity, auto = true)
        advanceUntilIdle()
        vm.launcher.onHidden()
        vm.launcher.onShown()
        scanner.left.complete(ScanOutcome.Code("399666"))
        advanceUntilIdle()
        assertEquals(399666L, assertIs<ScanResult.Hit>(vm.result.value).book.inv)
    }
}
