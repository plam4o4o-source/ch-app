package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.ui.screens.embroidery.EmbroideryEditor
import org.chyavorec.app.ui.screens.embroidery.EmbroideryScaffold
import org.chyavorec.app.ui.screens.embroidery.EmbroideryTemplate
import org.chyavorec.app.ui.share.GREETING_ART
import org.chyavorec.app.ui.share.GreetingArtRenderer
import org.chyavorec.app.ui.share.GreetingBody
import org.chyavorec.app.ui.share.GreetingComposerBody
import org.chyavorec.app.ui.share.GreetingKind
import org.chyavorec.app.ui.share.GreetingTexts
import org.chyavorec.app.ui.share.ShareCard
import org.chyavorec.app.ui.share.ShareCardContent
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.domain.embroidery.Symmetry
import org.chyavorec.domain.occasion.CardTexts
import org.chyavorec.domain.occasion.CustomGreeting
import org.chyavorec.domain.occasion.GreetingCards
import org.chyavorec.domain.occasion.HolidayCalendar
import org.chyavorec.domain.occasion.Occasion
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Честитките (картичката и редакторът) и „Извези шевица“: снимки за преглед (клонът „screenshots“). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w360dp-h640dp-xxhdpi")
class GreetingCardScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private val url = "https://chyavorec.org"
    private val context get() = ApplicationProvider.getApplicationContext<Application>()

    // Рисунката се чертае веднага, за да е на снимката още в първия кадър.
    @Before fun drawInPlace() { GreetingArtRenderer.dispatcher = Dispatchers.Unconfined }
    @After fun restore() { GreetingArtRenderer.dispatcher = Dispatchers.Default }

    private fun save(name: String): Bitmap {
        compose.waitForIdle()
        val bmp = compose.onNodeWithTag("card").captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return bmp
    }

    private fun shoot(card: ShareCard, name: String): Bitmap {
        compose.setContent {
            Box(Modifier.requiredSize(card.format.widthDp, card.format.heightDp).testTag("card")) { ShareCardContent(card, null) }
        }
        return save(name)
    }

    /** Картичката с текстовете от приложението за [date] — както я прави редакторът. */
    private fun card(date: LocalDate, line: String = "", kind: GreetingKind? = null, name: Int = 0): ShareCard.Greeting {
        val decor = HolidayCalendar.decorFor(date)
        val o = decor.greeting!!
        assertTrue(GreetingCards.available(decor), "$date")
        return GreetingTexts.card(context, o, date, url, kind ?: GreetingTexts.kinds(o).first(), name, GreetingCards.sanitizeLine(line))!!
    }

    // Шестте одобрени картички.
    @Test fun christmasEve() {
        val c = card(LocalDate.of(2026, 12, 24), "За баба Мария и дядо Иван")
        assertEquals("christmas_eve", c.art)
        assertEquals("ОБИЧАЯТ", c.factLabel)
        val shot = shoot(c, "w40-card-01-christmas-eve")
        // Рисунката е начертана: в средата на питата не е цветът на фона, а горният ръб е тъмен.
        assertEquals(1080, shot.width)
        val bread = shot.getPixel(440, 560)
        assertTrue(android.graphics.Color.red(bread) > 150, Integer.toHexString(bread))
        assertTrue(android.graphics.Color.red(shot.getPixel(20, 80)) < 90, Integer.toHexString(shot.getPixel(20, 80)))
    }

    @Test fun christmas() { shoot(card(LocalDate.of(2026, 12, 25), "За цялото семейство"), "w40-card-02-christmas") }

    @Test fun stefanovden() {
        val c = card(LocalDate.of(2026, 12, 27), "За Стефка и Стефан")
        assertEquals("w_laurel", c.art)
        assertEquals("С", c.initial)
        assertEquals("27 ДЕКЕМВРИ", c.date)
        assertEquals("Празнуват Стефан, Стефка, Стефания, Стоян, Стоянка, Станислав и други.", c.names)
        shoot(c, "w40-card-03-stefanovden")
    }

    @Test fun newYear() {
        val c = card(LocalDate.of(2027, 1, 1))
        assertEquals("2027", c.year)
        assertEquals(3, c.wish.lines().size)
        shoot(c, "w40-card-04-new-year")
    }

    @Test fun babaMarta() { shoot(card(LocalDate.of(2027, 3, 1), "За Мария"), "w40-card-05-baba-marta") }

    @Test fun easter() { shoot(card(LocalDate.of(2027, 5, 2), "За мама и татко"), "w40-card-06-easter") }

    /** Най-дългото: 60 знака личен ред, пожелание 125, факт 170 и шест имена — над долния ред. */
    @Test fun longTexts() {
        val c = card(LocalDate.of(2026, 12, 27), "За леля Цвета, кака Лили, баба Роза и дядо Иван — с обич!!!!").copy(
            wish = "Името Стефан идва от гръцката дума за „венец“. Носете го със здраве и радост, а домът ви да е пълен с добри хора и с песни!",
            fact = "Св. първомъченик и архидякон Стефан — третият ден на Коледа. В храма се отслужва тържествена литургия, а имениците посрещат гости с богата трапеза и песни до късно вечерта.",
        )
        shoot(c, "w40-card-07-long")
    }

    /** Празник от сайта с най-дългите допустими текстове и личен ред без интервали — нищо не излиза от картичката. */
    @Test fun siteHolidayWithTheLongestTexts() {
        val o = Occasion(
            "site_fair", HolidayCalendar.SITE,
            custom = CustomGreeting(
                "Празник на селото и среща на всички поколения яворчани с песни, хора и игри на мегдана пред читалището в Яворец — 2027",
                "Заповядайте на мегдана! ".repeat(12).trim(), null, null,
            ),
        )
        val c = GreetingTexts.card(context, o, LocalDate.of(2027, 9, 6), url, GreetingKind.HOLIDAY, line = GreetingCards.sanitizeLine("Ш".repeat(80) + " 🎉"))!!
        assertEquals("", c.fact)
        shoot(c, "w40-card-08-site-long")
    }

    /** Мащабът: всички готови текстове, на двата езика, с дълъг личен ред, свършват над долния ред. */
    @Test fun everyCardFitsAboveTheFooter() {
        lateinit var measurer: TextMeasurer
        val density = Density(2f, 1f)
        compose.setContent { CompositionLocalProvider(LocalDensity provides density) { measurer = rememberTextMeasurer(cacheSize = 0) } }
        compose.waitForIdle()
        val line = "За леля Цвета, кака Лили, баба Роза и дядо Иван — с обич!!!!"
        var d = LocalDate.of(2026, 1, 1)
        val seen = HashSet<String>()
        while (d.year < 2028) {
            val o = HolidayCalendar.decorFor(d).takeIf { GreetingCards.available(it) }?.greeting
            if (o != null) for (kind in GreetingTexts.kinds(o)) {
                if (!seen.add("$kind ${o.id} ${o.nameDay?.id}")) continue
                val c = GreetingTexts.card(context, o, d, url, kind, line = line) ?: error("${o.id} на $d — без текст")
                val body = GreetingBody.fit(c, GREETING_ART.getValue(c.art), measurer, density)
                assertTrue(body.bottom <= GreetingBody.LIMIT, "${c.title}: ${body.bottom} при мащаб ${body.scale}")
                assertTrue(body.scale >= 0.6f, "${c.title}: мащаб ${body.scale}")
            }
            d = d.plusDays(1)
        }
        assertTrue(seen.size > 120, "${seen.size}")
    }

    /** Всяка рисунка, която текстовете искат, е в приложението и се чертае докрай. */
    @Test fun everyArtOfTheTextsIsDrawn() = runBlocking<Unit> {
        val used = (CardTexts.OCCASIONS.values + CardTexts.NAME_DAYS.values).map { it.art }.toSet()
        assertEquals(emptySet(), used - GREETING_ART.keys)
        for (id in GREETING_ART.keys) {
            val p = GreetingArtRenderer.load(context, id, 270)!!
            assertEquals(270 to 480, p.back.width to p.back.height, id)
            // Фонът е плътен навсякъде — и по краищата.
            val bmp = p.back.asAndroidBitmap()
            for ((x, y) in listOf(0 to 0, 269 to 0, 0 to 479, 269 to 479, 135 to 400)) {
                assertEquals(255, android.graphics.Color.alpha(bmp.getPixel(x, y)), "$id ($x, $y)")
            }
        }
    }

    @Test fun aninden() {
        val c = card(LocalDate.of(2026, 12, 9), "За баба Ани")
        assertEquals("Честит Анинден!", c.title)
        assertEquals("Празнуват Анна, Ана, Анелия, Анета, Аня, Яна и други.", c.names)
        assertEquals("А", c.initial)
        shoot(c, "w40-card-09-aninden")
    }

    /** Слят имен ден (7 юни 2026: Св. Валерия и Неделя на всички светии): текстът следва избраното име. */
    @Test fun mergedNameDay() {
        val date = LocalDate.of(2026, 6, 7)
        val names = GreetingTexts.names(context, HolidayCalendar.decorFor(date).greeting!!)
        val c = card(date, "За кака Валя", name = names.indexOf("Панайот"))
        assertEquals("П", c.initial)
        assertEquals("В", card(date).initial)
        assertTrue(c.wish != card(date).wish)
        shoot(c, "w40-card-10-merged")
    }

    /** Рожденият ден на читалището: годините са в рисунката, а празникът е и имен ден. */
    @Test fun birthday() {
        val c = card(LocalDate.of(2026, 12, 17))
        assertEquals("birthday" to "104", c.art to c.initial)
        shoot(c, "w40-card-13-birthday")
        assertEquals("Д", card(LocalDate.of(2026, 12, 17), kind = GreetingKind.NAME_DAY).initial)
    }

    @Test fun ivanovden() { shoot(card(LocalDate.of(2027, 1, 7), "За дядо Иван"), "w40-card-14-ivanovden") }

    @Test fun ascension() { shoot(card(LocalDate.of(2027, 6, 10)), "w40-card-15-ascension") }

    /** Чиповете обещават смяна на буквата само ако рисунката има място за нея. */
    @Test fun namesAreOfferedOnlyWhenTheyChangeTheCard() {
        fun names(y: Int, m: Int, d: Int) = GreetingTexts.names(context, HolidayCalendar.decorFor(LocalDate.of(y, m, d)).greeting!!)
        assertEquals(6, names(2026, 12, 27).size)
        assertEquals(emptyList(), names(2026, 12, 6)) // Никулден: рибата е без буква
        assertEquals(emptyList(), names(2027, 1, 19)) // Св. Макарий: едно име
        assertTrue(names(2026, 6, 7).size > 4) // слети дни
    }

    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    @Test fun english() {
        val c = card(LocalDate.of(2026, 12, 25), "For Grandma Maria and Grandpa Ivan, with love")
        assertEquals("Merry Christmas!", c.title)
        assertEquals("THE CUSTOM", c.factLabel)
        shoot(c, "w40-card-11-christmas-en")
    }

    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    @Test fun englishNameDay() {
        val c = card(LocalDate.of(2026, 12, 27), "For Stefka and Stefan")
        assertEquals("S", c.initial)
        assertEquals("27 DECEMBER", c.date)
        assertEquals("Celebrating: Stefan, Stefka, Stefania, Stoyan, Stoyanka, Stanislav and others.", c.names)
        shoot(c, "w40-card-12-stefanovden-en")
    }

    /** Споделеният текст: заглавие, личен ред, пожелание, имена, адрес. */
    @Test fun sharedText() {
        val o = HolidayCalendar.decorFor(LocalDate.of(2026, 12, 6)).greeting!!
        assertEquals(listOf(GreetingKind.HOLIDAY, GreetingKind.NAME_DAY), GreetingTexts.kinds(o))
        val holiday = card(LocalDate.of(2026, 12, 6), "За дядо Никола")
        val lines = GreetingTexts.shareText(context, holiday, o, GreetingKind.HOLIDAY).lines()
        assertEquals(listOf("Честит Никулден!", "За дядо Никола", holiday.wish), lines.take(3))
        assertEquals("Честит имен ден на Никола, Николай, Николина, Нина, Никол и всички, които празнуват!", lines[3])
        assertTrue(lines[4].startsWith("Имен ден: Никола, "), lines[4])
        assertEquals(url, lines.last())
        val stefan = HolidayCalendar.decorFor(LocalDate.of(2026, 12, 27)).greeting!!
        val text = GreetingTexts.shareText(context, card(LocalDate.of(2026, 12, 27)), stefan, GreetingKind.NAME_DAY).lines()
        assertEquals("Честит Стефановден!", text[0])
        assertTrue(text[2].startsWith("Имен ден: Стефан, Стефка"), text[2])
        assertEquals(4, text.size)
    }

    private fun composer(date: LocalDate, dark: Boolean = false, scale: Float = 1f, text: String = "", onShare: (ShareCard.Greeting, GreetingKind) -> Unit = { _, _ -> }) {
        val occasion = HolidayCalendar.decorFor(date).greeting!!
        compose.setContent {
            ChitalishteTheme(mode = if (dark) ThemeMode.DARK else ThemeMode.LIGHT) {
                val density = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(density.density, scale)) {
                    androidx.compose.material3.Surface(Modifier.fillMaxSize().testTag("card"), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                        GreetingComposerBody(occasion, date, url, rememberTextFieldState(text), busy = false, onShare = onShare)
                    }
                }
            }
        }
    }

    @Config(qualifiers = "bg-w411dp-h891dp-xhdpi")
    @Test fun composerLight() {
        composer(LocalDate.of(2027, 3, 1), text = "За баба Мария")
        save("w40-composer-01-light")
    }

    /** Чист имен ден: чиповете сменят буквата, а „Сподели“ дава същата картичка. */
    @Config(qualifiers = "bg-w411dp-h891dp-xhdpi")
    @Test fun composerNameDayPicksTheLetter() {
        var shared: Pair<ShareCard.Greeting, GreetingKind>? = null
        composer(LocalDate.of(2026, 12, 9), text = "За баба Яна") { card, kind -> shared = card to kind }
        compose.onNode(hasText("Празник") and hasClickAction()).assertDoesNotExist()
        compose.onNode(hasText("Анна") and hasClickAction()).assertIsSelected()
        compose.onNode(hasText("Яна") and hasClickAction()).performScrollTo().performClick()
        compose.onNode(hasText("Яна") and hasClickAction()).assertIsSelected()
        save("w40-composer-02-name-day")
        compose.onNode(hasText("Сподели картичката")).performClick()
        assertEquals("Я", shared?.first?.initial)
        assertEquals("За баба Яна", shared?.first?.line)
        assertEquals(GreetingKind.NAME_DAY, shared?.second)
    }

    /** Празник и имен ден: по подразбиране — празникът; „Имен ден“ сменя картичката. */
    @Config(qualifiers = "bg-w411dp-h891dp-xhdpi")
    @Test fun composerHolidayOrNameDay() {
        var shared: Pair<ShareCard.Greeting, GreetingKind>? = null
        composer(LocalDate.of(2026, 12, 25), dark = true) { card, kind -> shared = card to kind }
        compose.onNode(hasText("Празник") and hasClickAction()).assertIsSelected()
        compose.onNode(hasText("Христо") and hasClickAction()).assertDoesNotExist()
        save("w40-composer-03-holiday-dark")
        compose.onNode(hasText("Имен ден") and hasClickAction()).performClick()
        // Коледната рисунка е без буква — няма и чипове, които да я обещават.
        compose.onNode(hasText("Христо") and hasClickAction()).assertDoesNotExist()
        save("w40-composer-04-holiday-as-name-day-dark")
        compose.onNode(hasText("Сподели картичката")).performClick()
        assertEquals("Празнуват Христо, Христина, Емил, Младен, Радослав, Радослава и други.", shared?.first?.names)
        assertEquals(GreetingKind.NAME_DAY, shared?.second)
    }

    /** Малък телефон и шрифт 200%: „Сподели“ остава на екрана, всичко друго се превърта. */
    @Test fun composerSmallPhoneLargeFont() {
        composer(LocalDate.of(2026, 12, 25), scale = 2f, text = "За баба Мария и дядо Иван")
        compose.onNode(hasText("Сподели картичката")).assertIsDisplayed()
        compose.onNode(hasSetTextAction()).performScrollTo().assertIsDisplayed()
        save("w40-composer-05-font200")
    }

    @Config(qualifiers = "en-w800dp-h1280dp-xhdpi")
    @Test fun composerTabletEnglish() {
        composer(LocalDate.of(2026, 12, 27), text = "For Stefka")
        save("w40-composer-06-tablet-en")
    }
}

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class EmbroideryScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    private fun shot(name: String) {
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Composable
    private fun Screen(editor: EmbroideryEditor, dark: Boolean, scale: Float) {
        ChitalishteTheme(mode = if (dark) ThemeMode.DARK else ThemeMode.LIGHT) {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, scale)) {
                EmbroideryScaffold(editor, remember { SnackbarHostState() }, onBack = {}, onSave = {}, onOpenMine = {}, onShare = {})
            }
        }
    }

    private fun withTemplate(t: EmbroideryTemplate, symmetry: Symmetry = Symmetry.NONE) = EmbroideryEditor().apply {
        chooseSymmetry(symmetry)
        load(t.pattern())
    }

    @Test fun treeOfLifeLight() {
        compose.setContent { Screen(withTemplate(EmbroideryTemplate.TREE), dark = false, scale = 1f) }
        shot("embroidery-01-tree-light")
    }

    @Test fun rosetteDarkMirrored() {
        compose.setContent { Screen(withTemplate(EmbroideryTemplate.ROSETTE, Symmetry.QUAD), dark = true, scale = 1f) }
        shot("embroidery-02-rosette-dark")
    }

    @Test fun zigzagLargeFont() {
        compose.setContent { Screen(withTemplate(EmbroideryTemplate.ZIGZAG, Symmetry.MIRROR), dark = false, scale = 1.6f) }
        shot("embroidery-03-zigzag-large")
    }

    @Test fun cursorModeShowsThePad() {
        val editor = withTemplate(EmbroideryTemplate.RHOMBUS).apply { cursorMode = true; moveCursor(-3, -2) }
        compose.setContent { Screen(editor, dark = false, scale = 1f) }
        shot("embroidery-04-cursor")
    }

    /**
     * Тесен телефон (320 dp) и шрифт 1.3: имената на мотивите се пренасят само между думите
     * („Осморъка“ — на един ред, „Дърво на / живота“), а действията са мрежа от хапчета ≥ 48 dp.
     */
    @Config(qualifiers = "bg-w320dp-h1400dp-xhdpi")
    @Test fun narrowFont13TemplateNamesKeepWords() {
        compose.setContent { Screen(withTemplate(EmbroideryTemplate.TREE), dark = false, scale = 1.3f) }
        compose.assertNoMidWordBreak("Осморъка", maxLines = 1)
        compose.assertNoMidWordBreak("Дърво на живота", maxLines = 2)
        compose.assertNoMidWordBreak("Кривулица", maxLines = 1)
        compose.assertNoMidWordBreak("Изчисти платното")
        compose.assertNoMidWordBreak("Запази шевицата")
        compose.assertNoMidWordBreak("Моите шевици")
        compose.onNode(hasText("Изчисти платното") and hasClickAction()).assertHeightIsAtLeast(48.dp)
        compose.onNode(hasText("Курсор") and hasClickAction()).assertHeightIsAtLeast(48.dp)
        compose.onNode(hasText("Осморъка")).performScrollTo()
        shot("embroidery-05-narrow-font13")
    }

    /** Легнал телефон: платното е цяло на екрана — колоната му не се превърта и долните редове иначе са недостъпни. */
    @Config(qualifiers = "bg-w891dp-h411dp-land-xhdpi")
    @Test fun canvasIsWholeOnALyingPhone() {
        compose.setContent { Screen(withTemplate(EmbroideryTemplate.TREE), dark = false, scale = 1f) }
        val canvas = compose.onNode(hasContentDescription("Платно", substring = true)).fetchSemanticsNode()
        assertTrue(canvas.boundsInRoot.height >= canvas.size.height - 1, "от платното ${canvas.size} се вижда ${canvas.boundsInRoot}")
        assertTrue(canvas.size.height > compose.onRoot().fetchSemanticsNode().size.height * 0.6f, "платното е дребно: ${canvas.size}")
        shot("w48-embroidery-landscape")
    }

    /** TalkBack: „1 бод“, а не „1 бода“. */
    @Test fun oneStitchIsSingular() {
        val editor = EmbroideryEditor().apply { cursorMode = true; placeAtCursor() }
        compose.setContent { Screen(editor, dark = false, scale = 1f) }
        val said = compose.onNode(hasContentDescription("Платно", substring = true)).fetchSemanticsNode()
            .config[androidx.compose.ui.semantics.SemanticsProperties.ContentDescription].joinToString()
        assertTrue(", 1 бод." in said, said)
    }

    /** Курсорът слага и маха бод; „Върни“ работи през бутона в лентата. */
    @Test fun cursorPlacesAndRemovesAStitchAndUndoWorks() {
        val editor = EmbroideryEditor().apply { cursorMode = true }
        compose.setContent { Screen(editor, dark = false, scale = 1f) }
        assertEquals(0, editor.stitchCount)
        editor.placeAtCursor()
        compose.waitForIdle()
        assertEquals(1, editor.stitchCount)
        editor.placeAtCursor()
        assertEquals(0, editor.stitchCount)
        editor.undo()
        assertEquals(1, editor.stitchCount)
        compose.onNode(hasContentDescription("Върни")).performClick()
        compose.waitForIdle()
        assertEquals(0, editor.stitchCount)
        assertTrue(editor.canRedo)
    }

    @Test fun templatesAre15x15AndNotEmpty() {
        for (t in EmbroideryTemplate.entries) {
            val p = t.pattern()
            assertEquals(15, p.size, t.name)
            assertTrue(p.stitchCount > 20, t.name)
        }
    }
}
