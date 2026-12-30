package org.chyavorec.app.ui

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.R
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Политиката в приложението е дума по дума тази от store/privacy-policy.md (оттам е и страницата на сайта). */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class PrivacyPolicyTest {
    private val published = lines(File("../store/privacy-policy.md").readText())

    private fun lines(text: String) = text.lines().map { it.trimStart('#').trim().replace("**", "") }.filter { it.isNotEmpty() }

    private fun check() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val shown = lines(app.getString(R.string.privacy_body) + "\n\n" + app.getString(R.string.privacy_body_more))
        assertTrue(shown.size > 30)
        assertEquals(emptyList(), shown.filterNot { it in published })
        // Нищо от публикуваното не липсва (политиката е в две части заради ограничението на aapt2).
        assertTrue(published.any { shown.last() == it } && shown.any { "Firebase Cloud Messaging" in it })
    }

    @Config(qualifiers = "bg")
    @Test fun bulgarian() = check()

    @Config(qualifiers = "en")
    @Test fun english() = check()
}
