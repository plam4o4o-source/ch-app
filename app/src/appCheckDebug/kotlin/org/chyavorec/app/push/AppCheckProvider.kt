package org.chyavorec.app.push

import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

/**
 * Само в prodDebug (виж androidComponents в app/build.gradle.kts): официалният Debug Provider. Тайният му
 * номер се създава на устройството и се вижда само в logcat; добавя се на ръка във Firebase Console и
 * не се записва в хранилището.
 */
internal object AppCheckProvider {
    fun factory(): AppCheckProviderFactory = DebugAppCheckProviderFactory.getInstance()
}
