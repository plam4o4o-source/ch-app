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

    private fun check(vararg facts: String) {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val shown = lines(app.getString(R.string.privacy_body) + "\n\n" + app.getString(R.string.privacy_body_more))
        assertTrue(shown.size > 30)
        assertEquals(emptyList(), shown.filterNot { it in published })
        // Нищо от публикуваното не липсва (политиката е в две части заради ограничението на aapt2).
        assertTrue(published.any { shown.last() == it } && shown.any { "Firebase Cloud Messaging" in it })
        // Каквото приложението и сървърът наистина правят — двата текста могат и заедно да изостанат.
        facts.forEach { f -> assertTrue(shown.any { f in it }, "липсва: $f") }
    }

    @Config(qualifiers = "bg")
    @Test fun bulgarian() = check(
        "Остават и когато сесията изтече или библиотеката я прекрати",
        "вместо адреса се записва само шифрован отпечатък",
        "въпросът пак се изпраща, но отговаря BgGPT, а не Claude",
        "За член на читалището под 14 години съгласието за електронната членска карта дава родител или настойник",
    )

    @Config(qualifiers = "en")
    @Test fun english() = check(
        "They also stay when the session expires or is ended by the library",
        "only an encrypted fingerprint recorded instead of the address",
        "the question is still sent, but BgGPT answers instead of Claude",
        "For a member of the centre under 14, consent to the electronic membership card is given by a parent or guardian",
    )
}
