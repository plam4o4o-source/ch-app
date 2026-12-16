package org.chyavorec.app.ui.screens.home

import android.app.Application
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.navigation.Routes
import org.chyavorec.data.repository.AuthState
import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.GalleryAlbum
import org.chyavorec.domain.model.GalleryPhoto
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Вълна 32 „home“: логиката зад поздрава (часът, малкото име, кога редът се вижда), бързите
 * действия за гост и читател, албума за „Начало“ и мястото на проявите.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class HomeW32LogicTest {

    // ——— Поздравът ———

    @Test fun partOfDayFollowsTheHour() {
        assertEquals(HomeGreeting.Part.EVENING, HomeGreeting.partOf(0))
        assertEquals(HomeGreeting.Part.EVENING, HomeGreeting.partOf(3))
        assertEquals(HomeGreeting.Part.MORNING, HomeGreeting.partOf(4))
        assertEquals(HomeGreeting.Part.MORNING, HomeGreeting.partOf(11))
        assertEquals(HomeGreeting.Part.DAY, HomeGreeting.partOf(12))
        assertEquals(HomeGreeting.Part.DAY, HomeGreeting.partOf(17))
        assertEquals(HomeGreeting.Part.EVENING, HomeGreeting.partOf(18))
        assertEquals(HomeGreeting.Part.EVENING, HomeGreeting.partOf(23))
    }

    @Test fun firstNameIsTheFirstWordAndLatinInEnglish() {
        assertEquals("Мария", HomeGreeting.firstName("Мария Петрова", english = false))
        assertEquals("Maria", HomeGreeting.firstName("Мария Петрова", english = true))
        assertEquals("Zhivko", HomeGreeting.firstName("  Живко   Иванов ", english = true))
        assertEquals("Анна-Мария", HomeGreeting.firstName("Анна-Мария Колева", english = false))
        // Латиница остава, каквато е.
        assertEquals("John", HomeGreeting.firstName("John Smith", english = true))
        // Няма име, номер или инициал — без име („Добър ден“).
        assertNull(HomeGreeting.firstName(null, english = false))
        assertNull(HomeGreeting.firstName("", english = false))
        assertNull(HomeGreeting.firstName("   ", english = false))
        assertNull(HomeGreeting.firstName("R-0042", english = false))
        assertNull(HomeGreeting.firstName("М. Петрова", english = false))
    }

    @Test fun greetingWaitsForTheSignInAndStepsAsideOnHolidays() {
        // Входът още се чете — нищо (после не „скача“ от „Добър ден“ към „Добър ден, Мария“).
        assertTrue(!HomeGreeting.shown(authKnown = false, holiday = false, name = null))
        assertTrue(HomeGreeting.shown(authKnown = true, holiday = false, name = null))
        assertTrue(HomeGreeting.shown(authKnown = true, holiday = false, name = "Мария"))
        // В празник: личният поздрав остава, общият („Добър ден“) — не (поздравът за празника стига).
        assertTrue(HomeGreeting.shown(authKnown = true, holiday = true, name = "Мария"))
        assertTrue(!HomeGreeting.shown(authKnown = true, holiday = true, name = null))
    }

    // ——— Бързите действия ———

    @Test fun quickActionsForReaderAndGuest() {
        assertEquals(
            listOf(Routes.LOANS, Routes.CARD, Routes.WANT_TO_READ, Routes.CONTACTS),
            quickActions(QuickActionsFor.READER).map { it.route },
        )
        assertEquals(
            listOf(Routes.EVENTS, Routes.GALLERY, Routes.ABOUT_CHITALISHTE, Routes.CONTACTS),
            quickActions(QuickActionsFor.GUEST).map { it.route },
        )
        // Еднакъв брой — смяната на групата не мени височината на реда (и правилото 2 × 2 е едно).
        assertEquals(quickActions(QuickActionsFor.READER).size, quickActions(QuickActionsFor.GUEST).size)
        assertEquals(2, quickActionsPerRow(320.dp, 1.3f))
    }

    @Test fun quickActionsWaitUntilSignInAndCardAreKnown() {
        // Влязъл или с карта — веднага читател (без да чака другото).
        assertEquals(QuickActionsFor.READER, quickActionsFor(AuthState.SignedIn("R1"), cardLoaded = false, hasCard = false))
        assertEquals(QuickActionsFor.READER, quickActionsFor(AuthState.Unknown, cardLoaded = true, hasCard = true))
        // Гост — едва когато и двете са прочетени.
        assertNull(quickActionsFor(AuthState.Unknown, cardLoaded = true, hasCard = false))
        assertNull(quickActionsFor(AuthState.SignedOut, cardLoaded = false, hasCard = false))
        assertEquals(QuickActionsFor.GUEST, quickActionsFor(AuthState.SignedOut, cardLoaded = true, hasCard = false))
        // Сесия, която временно не се чете — интерфейсът е като без вход.
        assertEquals(QuickActionsFor.GUEST, quickActionsFor(AuthState.Unavailable, cardLoaded = true, hasCard = false))
    }

    // ——— Галерията ———

    private fun photo(album: String, n: Int) = GalleryPhoto("$album:$n", "", "https://x/$album-$n.jpg", "https://x/$album-$n.jpg", album, "https://x/$album")

    private fun album(name: String, count: Int) = GalleryAlbum(name, (1..count).map { photo(name, it) })

    @Test fun firstAlbumWithThreePhotosButNotTheNews() {
        val albums = listOf(album(GalleryAlbum.NEWS, 9), album("Фотодокументална изложба", 2), album("Фолклорна група „Явор“", 5), album("Природата", 8))
        val p = HomeGalleryPick.pick(albums)!!
        assertEquals("Фолклорна група „Явор“", p.album.name)
        assertEquals(listOf("Фолклорна група „Явор“:1", "Фолклорна група „Явор“:2", "Фолклорна група „Явор“:3"), p.photos.map { it.id })
        // Само „Новини“ или малки албуми — редът не се показва.
        assertNull(HomeGalleryPick.pick(listOf(album(GalleryAlbum.NEWS, 9), album("А", 2))))
        assertNull(HomeGalleryPick.pick(emptyList()))
        assertNull(HomeGalleryPick.pick(null))
    }

    @Test fun galleryHeightFollowsTheWidthWithinLimits() {
        assertEquals(379.dp * 0.62f, HomeGalleryPick.height(379.dp))
        assertEquals(180.dp, HomeGalleryPick.height(200.dp))
        assertEquals(320.dp, HomeGalleryPick.height(1200.dp))
    }

    // ——— Мястото на проявите ———

    private val centre = "НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец"

    private fun event(id: String, place: String?) = Event(id = id, title = id, date = "2026-10-0${id.length}", place = place, sourceUrl = "https://x/events")

    @Test fun placeIsShownOnlyWhenItIsNotTheCentre() {
        val events = listOf(event("a", centre), event("b", centre), event("c", "Площадът на селото"), event("d", null))
        val common = EventPlace.common(events)
        assertEquals(EventPlace.key(centre), common)
        assertNull(EventPlace.shown(centre, common))
        assertNull(EventPlace.shown(null, common))
        assertNull(EventPlace.shown("  ", common))
        assertEquals("Площадът на селото", EventPlace.shown("Площадът на селото", common))
        // Адресът на читалището, записан малко иначе (и без общо място), пак не се повтаря.
        assertNull(EventPlace.shown("НЧ \"Васил Левски - 1922\", пл. 9-ти септември 3", null))
        assertNull(EventPlace.shown("пл. 9-ти септември 3, с. Яворец", "друго"))
        assertEquals("Църквата „Св. Димитър“", EventPlace.shown("Църквата „Св. Димитър“", common))
    }
}
