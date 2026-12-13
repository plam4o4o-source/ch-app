package org.chyavorec.app.update

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Самообновяването извън Google Play — това, което останалото приложение вижда от него.
 *
 * Истинската реализация ([AppUpdater]: update.json, изтегляне, PackageInstaller) е само в
 * build-овете извън Google Play — src/selfUpdate (debug, release); Google Play build-ът
 * (prodPlay и производните му) компилира празната от src/noSelfUpdate: в него няма код за
 * инсталиране, адрес на update.json, настройки или диалог за обновяване (правилата на Play —
 * там обновява самият Google Play). Изборът е в app/build.gradle.kts (androidComponents).
 */
interface SelfUpdate {
    /** Включено (само prodRelease с адрес на update.json). Изключено — нищо не се показва и не се проверява. */
    val enabled: Boolean

    /** Тиха проверка при стартиране на приложението. */
    fun checkOnLaunch()

    /** Показва диалога (докоснато известие или връзка „update“). */
    fun showPrompt()

    /** „Провери за нова версия“ от настройките: проверка и диалогът. */
    fun checkNow()

    /** Фоновата проверка (PeriodicSyncWorker): изтегляне по Wi-Fi, тихо инсталиране или известие. */
    suspend fun checkInBackground()

    /** Диалогът за нова версия и „Какво ново“ след обновяване — над всички екрани. */
    @Composable
    fun Dialog()

    /** „Настройки › Обновления“: картата с готовата/наличната версия (иначе нищо). */
    @Composable
    fun ReadyCard(modifier: Modifier)

    /** „Настройки › Обновления“: кратък текст за състоянието под „Провери за нова версия“. */
    @Composable
    fun statusText(): String
}
