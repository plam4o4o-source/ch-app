package org.chyavorec.app.ui.components

import android.content.Context
import androidx.annotation.RawRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.airbnb.lottie.LottieComposition
import com.airbnb.lottie.LottieCompositionFactory
import com.airbnb.lottie.LottieProperty
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieClipSpec
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieDynamicProperties
import com.airbnb.lottie.compose.LottieDynamicProperty
import com.airbnb.lottie.compose.rememberLottieAnimatable
import com.airbnb.lottie.compose.rememberLottieComposition
import com.airbnb.lottie.model.KeyPath
import kotlinx.coroutines.delay
import org.chyavorec.app.R
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.core.book.LivingBookVariant
import kotlin.math.max
import kotlin.math.min

/*
 * Lottie анимациите на приложението (официалната библиотека на Airbnb, lottie-compose).
 *
 * Файловете са в res/raw/lottie_<раздел>_<име>.json — собствени рисунки, генерирани от
 * tools/lottie/generate_lottie.py (ромбчета, кръстат бод, розетка, златни линии). Всяка е
 * еднократна (0,9–1,5 s) и завършва в спокоен кадър — той е и статичният кадър при намалено
 * движение. Безкрайни цикли няма: най-много [MAX_ITERATIONS] изигравания.
 *
 * Само за смислени моменти (успех, включено известие, отбелязан ден, празно състояние/грешка) —
 * не за украса навсякъде. Индикаторът за зареждане остава народната форма (ChLoadingIndicator), а
 * празните състояния с Canvas анимации (EmptyAnimations.kt) — както са. Изключения: дърпането за
 * опресняване (редицата следва пръста, а при дълго опресняване отстъпва на осморъката). Книгата при
 * зареждане, успех и в „Моята читателска година“ не е Lottie, а рисунка ([LivingBook]). Lottie не се зарежда при старта: композицията се чете чак когато някой екран я покаже, после се пази в кеша на Lottie.
 */

/** Анимациите (по раздели — както са в res/raw). */
enum class LottieSpec(@param:RawRes val res: Int) : SnackbarAnimation {
    /** Успешно действие: заявка за членство, удължаване, заявена книга. */
    SUCCESS_CHECK(R.raw.lottie_feedback_success_check),

    /** Включено известие: звънчето удря и замира. */
    NOTIFICATION_BELL(R.raw.lottie_notify_notification_bell),

    /** Зададено напомняне за събитие: денят в календара се отбелязва с бод. */
    CALENDAR_EVENT(R.raw.lottie_events_calendar_event),

    /** Книга в „Искам да прочета“: разтваря се. */
    OPEN_BOOK(R.raw.lottie_books_open_book),

    /** Търсене без резултати. */
    EMPTY_SEARCH(R.raw.lottie_states_empty_search),

    /** Празна галерия. */
    EMPTY_GALLERY(R.raw.lottie_states_empty_gallery),

    /** Грешка: скъсан конец в гергефа. */
    ERROR_STATE(R.raw.lottie_states_error_state),

    /** Фолклорните състави: фигури от шевица на хоро и ноти. */
    FOLK_MUSIC(R.raw.lottie_ensembles_folk_music),

    /** Яворовото листо (селото носи името на явора): пада, завърта се и ляга — знакът на марката. */
    MAPLE_LEAF(R.raw.lottie_brand_maple_leaf),

    /** Гайда: мехът се надува, от ручилото излитат ноти (до хорото в „За читалището“). */
    BAGPIPE(R.raw.lottie_ensembles_bagpipe),

    /** Тъпан: кукудата удря два пъти (до хорото в „За читалището“). */
    DRUM(R.raw.lottie_ensembles_drum),

    /** Совата библиотекар: примигва и върти глава — празните списъци на библиотеката и съобщенията. */
    LIBRARY_OWL(R.raw.lottie_states_library_owl),

    /** Скенерът чака: лъч минава през рамката с баркода (повтаря се само докато скенерът се отваря). */
    BARCODE_SWEEP(R.raw.lottie_scan_barcode_sweep),

    /** Разчетен код: рамката „щраква“ и светва в цвета на успеха ([successLottieColors]). */
    BARCODE_SUCCESS(R.raw.lottie_scan_barcode_success),

    /** Изпратено заявление и писмо от „Дари спомен“: пликът се запечатва с восък и отлита. */
    ENVELOPE_SEAL(R.raw.lottie_feedback_envelope_seal),

    /** Стара снимка се проявява в тавата: галерията, докато се зарежда, и „Дари спомен“. */
    PHOTO_DEVELOP(R.raw.lottie_gallery_photo_develop),

    /** Печатът „Върната“: ударът, вълничката и капките мастило (в цвета на печата — ReturnSeal). */
    RETURN_STAMP(R.raw.lottie_loans_return_stamp),

    /** Срокът наближава (≤ 3 дни): пясъкът в часовника тече (DueHourglass). */
    HOURGLASS_RUNNING(R.raw.lottie_loans_hourglass_running),

    /** Срокът изтече: пясъчният часовник се обръща и трепва (DueHourglass). */
    HOURGLASS_OVERDUE(R.raw.lottie_loans_hourglass_overdue),

    /** Първият вход: картата излиза от чекмеджето на каталога и логото се отпечатва (SampleCardPreview). */
    CARD_ISSUE(R.raw.lottie_loans_card_issue),

    /** Дърпане за опресняване: ред шевица се бродира с дърпането, после конецът минава по нея (LeafRefresh.kt). */
    REFRESH_STITCH(R.raw.lottie_refresh_shevitsa_row),

    /** Постижение (10-ата прочетена книга, краят на „Моята година“, първата желана книга): конфети от ромбчета. */
    MILESTONE_CONFETTI(R.raw.lottie_celebrate_milestone_confetti),

    /** 1 януари до поздрава на „Начало“: сурвачка. */
    HOLIDAY_SURVACHKA(R.raw.lottie_holiday_survachka),

    /** 1 март: мартеница — Пижо и Пенда се спускат от конеца, завъртат се и се полюшват. */
    HOLIDAY_MARTENITSA(R.raw.lottie_holiday_martenitsa),

    /** Великден: червено яйце с шевица. */
    HOLIDAY_EASTER_EGG(R.raw.lottie_holiday_easter_egg),

    /** 24 май: книга и буквите А, Б, В. */
    HOLIDAY_LETTERS(R.raw.lottie_holiday_letters_day),

    /** 25 декември: осмолъчна коледна звезда. */
    HOLIDAY_CHRISTMAS_STAR(R.raw.lottie_holiday_christmas_star),

    /** „Тема“ в Настройките: лампата за четене светва (тъмна тема) … */
    READING_LAMP_ON(R.raw.lottie_settings_reading_lamp_on),

    /** … и угасва (светла тема). */
    READING_LAMP_OFF(R.raw.lottie_settings_reading_lamp_off),

    /** Въведението, „Добре дошли“: вратата на читалището се отваря и отвътре блика светлина. */
    ONBOARDING_DOOR(R.raw.lottie_onboarding_door_open),

    /** Въведението, „Удобно за теб“: книга излита от рафта и се разтваря. */
    ONBOARDING_BOOK(R.raw.lottie_onboarding_book_flight),

    /** Въведението, „Вход и читателска карта“: хорото пристъпва в кръг. */
    ONBOARDING_HORO(R.raw.lottie_onboarding_horo_ring),

    /** „Стани член“: ръкостискане, което става сърце от кръстати бодове (попълнено заявление и изпратено). */
    JOIN_HEART(R.raw.lottie_membership_handshake_heart),

    /** Шевицата е довършена (запазена): иглата с червен конец прави последния бод и връзва възел. */
    EMBROIDERY_KNOT(R.raw.lottie_embroidery_needle_knot),

    /** Червейчето книгояд (до совата): наднича от книга до препоръките — „За теб“, „Подобни книги“, „Книга на седмицата“ ([BookwormMascot]). */
    BOOKWORM(R.raw.lottie_books_bookworm),

    /** Заявена книга: лентичката пада по корицата и се завързва на панделка (снекбарът и „Заявена“). */
    HOLD_PLACED(R.raw.lottie_books_hold_placed),

    /** Удължен срок: стрелките на часовника се връщат назад, листът на календара се обръща (снекбарът). */
    RENEW_CLOCK(R.raw.lottie_loans_renew_clock),

    /** Сезонната сцена в заглавката на „Начало“ (SeasonScene.kt): есен — яворови листа падат от клонката. */
    SEASON_AUTUMN(R.raw.lottie_season_autumn),

    /** … зима — снежинка от шевицата и малки снежинки над пряспа. */
    SEASON_WINTER(R.raw.lottie_season_winter),

    /** … пролет — кокичета израстват и се разтварят. */
    SEASON_SPRING(R.raw.lottie_season_spring),

    /** … лято — слънчогледи обръщат главите си към слънцето. */
    SEASON_SUMMER(R.raw.lottie_season_summer),

    /** 3 март: трикольорът се развява ([LottieRoles.FLAG] — цветовете на знамето). */
    HOLIDAY_TRICOLOR(R.raw.lottie_holiday_tricolor),

    /** 6 май, Гергьовден: зелен венец и люлка в него. */
    HOLIDAY_GERGYOVDEN(R.raw.lottie_holiday_gergyovden),

    /** 24 юни, Еньовден: китка билки, вързана с червен конец. */
    HOLIDAY_ENYOVDEN(R.raw.lottie_holiday_enyovden),

    /** 6 декември, Никулден: рибка изскача от водата. */
    HOLIDAY_NIKULDEN(R.raw.lottie_holiday_nikulden),

    /** 1 ноември, будителите: свещ се запалва, перо пише. */
    HOLIDAY_ENLIGHTENERS(R.raw.lottie_holiday_enlighteners),

    /** Рожденият ден на читалището (17 декември): перо изписва „1922“, свещта се запалва (в поздрава). */
    CHITALISHTE_BIRTHDAY(R.raw.lottie_holiday_chitalishte_birthday),

    /** Именният ден на читателя в „Моето“: китка здравец, вързана с панделка (NameDayGreeting). */
    NAME_DAY_GERANIUM(R.raw.lottie_reader_name_day_geranium),

    /** Серията на четене: пламъкът на кандилото расте на степени — маркерите flame_1 … flame_4 (ReadingFlame). */
    READING_KANDILO(R.raw.lottie_reader_reading_kandilo),

    /** „Моята година“: дръвчето — по листо за книга; маркерите leaf_first / leaf_last (ReadingTree). */
    READING_TREE(R.raw.lottie_reader_reading_tree),

    /** Викторината, верен отговор: кавалът засвирва и от него изплуват ноти. */
    QUIZ_KAVAL(R.raw.lottie_quiz_kaval),

    /** Викторината, грешен отговор: стомната се олюлява, но не пада. */
    QUIZ_JUG(R.raw.lottie_quiz_jug),

    /** Резултатът от викторината: венец — повече листа за повече верни, злато при всички верни (спира по-рано — QuizWreath). */
    QUIZ_WREATH(R.raw.lottie_quiz_wreath),

    /** Статия от вестника се сваля: печатната преса притиска листа и той се изплъзва (само докато се сваля). */
    NEWSPAPER_PRESS(R.raw.lottie_newspaper_press),

    /** Лентата на времето: перото изписва годината в медалията (TimelineQuill — една композиция за списъка). */
    TIMELINE_QUILL(R.raw.lottie_timeline_quill),
    ;

    /** Ключът в кеша на Lottie — една и съща разчетена композиция за всички екрани. */
    val cacheKey: String get() = "lottie_$name"

    /** Кадърът в покой (и при намалено движение): краят — всяка анимация свършва в цялата рисунка. */
    val restProgress: Float get() = 1f
}

/** Най-много изигравания подред — повече би било постоянен цикъл (батерия, разсейване). */
const val MAX_ITERATIONS = 2

/** Имената на слоевете в JSON-а — ролите на цветовете (виж tools/lottie/generate_lottie.py). */
object LottieRoles {
    const val ACCENT = "accent"
    const val INK = "ink"
    const val PAPER = "paper"
    const val MUTED = "muted"
    val ALL = listOf(ACCENT, INK, PAPER, MUTED)

    /** Празничните: червеното и бялото на мартеницата и яйцето (и в конфетито) — не са в палитрата. */
    const val RED = "red"
    const val WHITE = "white"

    /** Зеленото на знамето (3 март) — и стъблата и листата в сезонните сцени. Не е в палитрата. */
    const val GREEN = "green"

    /** Слънчогледът (лятната сцена): жълтите листенца и слънцето, кафявата среда — не са в палитрата. */
    const val YELLOW = "yellow"
    const val BROWN = "brown"

    /** Трите цвята на знамето — истинските, независими от палитрата. */
    val FLAG = listOf(WHITE, GREEN, RED)
    val FESTIVE = listOf(RED, WHITE, GREEN, YELLOW, BROWN)
}

/**
 * Цветовете на ролите: [accent] — златните линии (акцентът на палитрата), [ink] — конецът на
 * бодовете, [paper] — платното/хартията под тях, [muted] — второстепенните детайли.
 */
@Immutable
data class LottieColors(
    val accent: Color,
    val ink: Color,
    val paper: Color,
    val muted: Color,
    /** Празничните [LottieRoles.FESTIVE]: червеното и бялото (в тъмна тема — по-меки, [festive]). */
    val red: Color = FestiveRed,
    val white: Color = Color.White,
    /** Зеленото на знамето и на стъблата ([LottieRoles.GREEN]). */
    val green: Color = FlagGreen,
    /** Жълтото и кафявото на слънчогледа ([LottieRoles.YELLOW], [LottieRoles.BROWN]). */
    val yellow: Color = SunflowerYellow,
    val brown: Color = SunflowerBrown,
) {
    fun of(role: String): Color = when (role) {
        LottieRoles.ACCENT -> accent
        LottieRoles.INK -> ink
        LottieRoles.PAPER -> paper
        LottieRoles.RED -> red
        LottieRoles.WHITE -> white
        LottieRoles.GREEN -> green
        LottieRoles.YELLOW -> yellow
        LottieRoles.BROWN -> brown
        else -> muted
    }

    /** Същите цветове с червеното и бялото за светла или тъмна повърхност. */
    fun festive(dark: Boolean): LottieColors = copy(
        red = if (dark) FestiveRedDark else FestiveRed, white = if (dark) FestiveWhiteDark else Color.White,
        green = if (dark) FlagGreenDark else FlagGreen,
        yellow = if (dark) SunflowerYellowDark else SunflowerYellow,
        brown = if (dark) SunflowerBrownDark else SunflowerBrown,
    )

    companion object {
        /** Цветовете на текущата палитра и тема (светла, тъмна, OLED, висок контраст, „Нощ“ …). */
        @Composable
        fun theme(): LottieColors {
            val scheme = MaterialTheme.colorScheme
            val accent = LocalExtendedColors.current.gold
            return LottieColors(
                accent = accent,
                ink = inkFor(accent, scheme.primary, scheme.secondary),
                paper = scheme.surface,
                muted = scheme.onSurfaceVariant,
            ).festive(LocalExtendedColors.current.isDark)
        }

        /** Върху обърнатата повърхност (снекбарът): светли линии на тъмно и обратно. */
        @Composable
        fun onInverse(): LottieColors {
            val scheme = MaterialTheme.colorScheme
            return LottieColors(
                accent = scheme.inversePrimary,
                ink = scheme.inverseOnSurface,
                paper = scheme.inverseSurface,
                muted = scheme.inverseOnSurface.copy(alpha = 0.7f),
            )
        }
    }
}

/** Червеното на мартеницата: наситено върху светло, по-светло и меко върху тъмно (не „свети“). */
private val FestiveRed = Color(0xFFC62828)
private val FestiveRedDark = Color(0xFFE35D55)

/** Бялото върху тъмно — леко топло (чисто бяло блести в „Нощ“ и OLED). */
private val FestiveWhiteDark = Color(0xFFEFE8DC)

/** Зеленото на знамето (и на стъблата): истинското върху светло, по-светло и меко върху тъмно. */
private val FlagGreen = Color(0xFF00966E)
private val FlagGreenDark = Color(0xFF3FAE8A)

/** Слънчогледът: наситено жълто и кафяво върху светло; върху тъмно — по-меко жълто и по-светло кафяво. */
private val SunflowerYellow = Color(0xFFE8A300)
private val SunflowerYellowDark = Color(0xFFE0B54A)
private val SunflowerBrown = Color(0xFF6B4226)
private val SunflowerBrownDark = Color(0xFF8A5A3A)

/**
 * Конецът на бодовете: от основния и вторичния цвят на палитрата — този, който е по-различен от
 * акцента (в „Яворец“ акцентът е златото = основният, затова конецът е бордото; в „Левски“ —
 * зеленото; в „Шевица“ — черното до червеното). Така двата цвята на шевицата не се сливат в никоя палитра.
 */
internal fun inkFor(accent: Color, primary: Color, secondary: Color): Color =
    if (distance(primary, accent) >= distance(secondary, accent)) primary else secondary

private fun distance(a: Color, b: Color): Float {
    val dr = a.red - b.red
    val dg = a.green - b.green
    val db = a.blue - b.blue
    return dr * dr + dg * dg + db * db
}

/**
 * Динамичните свойства, които оцветяват слоевете по роли (KeyPath(<роля>, "**") — всички
 * запълвания (COLOR) и контури (STROKE_COLOR) в слоя). Същото като rememberLottieDynamicProperties,
 * но с ключ цветовете: rememberLottieDynamicProperty прави нов KeyPath при всяка рекомпозиция
 * (vararg масивът е ключ на remember), а оттам LottieAnimation прилага свойствата наново при
 * следващото рисуване.
 */
@Composable
internal fun rememberLottieThemeProperties(colors: LottieColors): LottieDynamicProperties = remember(colors) {
    LottieDynamicProperties(
        (LottieRoles.ALL + LottieRoles.FESTIVE).flatMap { role ->
            val path = KeyPath(role, "**")
            val argb = colors.of(role).toArgb()
            listOf(LottieDynamicProperty(LottieProperty.COLOR, path, argb), LottieDynamicProperty(LottieProperty.STROKE_COLOR, path, argb))
        },
    )
}

/** Колко чака разчитането, преди да покаже резервната рисунка (обикновено е от кеша — кадър-два). */
private const val FALLBACK_DELAY_MS = 250L

/**
 * Lottie анимация в цветовете на темата.
 *
 * - [play]: всяка нова стойност изиграва анимацията отначало (веднъж или [iterations] пъти, най-много
 *   [MAX_ITERATIONS]); `Unit` (подразбирането) — веднъж при появата; `null` — само кадърът в покой
 *   (напр. звънчето в настройките, докато не се включи известие).
 * - [paused] — спира на текущия кадър (и продължава оттам).
 * - [onComplete] — след изиграването; веднага, ако анимацията изобщо няма да тръгне (намалено
 *   движение, непрочетен файл).
 * - Намалено движение / „Премахване на анимациите“ (мащаб 0): само кадърът в покой, без изиграване.
 * - Тръгва чак когато поне [START_VISIBLE_FRACTION] от рисунката се вижда — в прозореца и в
 *   превъртащия се изглед (не при първия показал се пиксел: иначе хорото в „За читалището“
 *   свършва, докато е наполовина под ръба) — и приложението е поне STARTED. Тръгнала, продължава,
 *   докато се вижда някаква част; изцяло извън екрана или под STARTED спира и после продължава оттам.
 * - [fallback] — докато файлът се чете по-дълго от обичайното или ако не се прочете (обикновено
 *   досегашната икона/илюстрация).
 * - Декоративна по подразбиране (без семантика); с [contentDescription] — изображение с име.
 * - [stillProgress] — точно този кадър без изиграване (снимките в тестовете).
 * - [endProgress] — изиграва се само до този кадър и спира в него (и при намалено движение е той):
 *   една рисунка за няколко степени (напр. пламъкът на кандилото). `null` — до края.
 *
 * Дай ѝ размер в [modifier] — рисува се вписана в него.
 */
@Composable
fun AppLottie(
    spec: LottieSpec,
    modifier: Modifier = Modifier,
    play: Any? = Unit,
    paused: Boolean = false,
    iterations: Int = 1,
    colors: LottieColors = LottieColors.theme(),
    contentDescription: String? = null,
    onComplete: (() -> Unit)? = null,
    stillProgress: Float? = null,
    fallback: @Composable () -> Unit = {},
    endProgress: Float? = null,
) = LottieView(
    spec.res, spec.cacheKey, endProgress?.coerceIn(0f, 1f) ?: spec.restProgress, modifier, play, paused, iterations, colors,
    contentDescription, onComplete, stillProgress, fallback,
)

/** [AppLottie] за произволен raw ресурс — само за тестовете (напр. непрочитаем файл → [fallback]). */
@Composable
internal fun LottieView(
    @RawRes res: Int,
    cacheKey: String?,
    restProgress: Float,
    modifier: Modifier = Modifier,
    play: Any? = Unit,
    paused: Boolean = false,
    iterations: Int = 1,
    colors: LottieColors = LottieColors.theme(),
    contentDescription: String? = null,
    onComplete: (() -> Unit)? = null,
    stillProgress: Float? = null,
    fallback: @Composable () -> Unit = {},
) {
    val result = rememberLottieComposition(LottieCompositionSpec.RawRes(res), cacheKey = cacheKey)
    val composition = result.value
    val failed = result.isFailure
    val reduced = rememberReducedMotion()
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    // Докато не е разположена (напр. елемент на LazyColumn, подготвен извън екрана) — „не се вижда“.
    var inView by remember { mutableStateOf(InView.NONE) }
    val animatable = rememberLottieAnimatable()
    val finishedOnce by rememberUpdatedState(onComplete)
    // Кой [play] вече е тръгнал — същият след пауза продължава, новият започва отначало.
    val started = remember { PlayMemo() }
    var done by remember(play) { mutableStateOf(false) }
    // Тръгнала ли е за това [play] — оттам нататък стига да се вижда частично.
    var begun by remember(play) { mutableStateOf(false) }
    // onComplete — веднъж за всяко [play] (и ако намаленото движение и грешката дойдат една след друга).
    val notified = remember(play) { booleanArrayOf(false) }
    val complete = {
        if (!notified[0]) {
            notified[0] = true
            finishedOnce?.invoke()
        }
    }
    val still = stillProgress ?: if (reduced || play == null) restProgress else null
    val visible = if (begun) inView != InView.NONE else inView == InView.MOSTLY
    val canPlay = still == null && !done && composition != null && !paused && visible && lifecycle.isAtLeast(Lifecycle.State.STARTED)
    LaunchedEffect(composition, play, canPlay) {
        if (!canPlay || composition == null) return@LaunchedEffect
        val resume = started.key == play && animatable.progress < restProgress
        started.key = play
        begun = true
        animatable.animate(
            composition,
            iteration = if (resume) animatable.iteration else 1,
            iterations = iterations.coerceIn(1, MAX_ITERATIONS),
            // Кадърът в покой преди края (една от степените) — изиграва се само дотам.
            clipSpec = if (restProgress < 1f) LottieClipSpec.Progress(0f, restProgress) else null,
            initialProgress = if (resume) animatable.progress else 0f,
        )
        done = true
        complete()
    }
    // Няма да тръгне (намалено движение, грешка при четенето) — onComplete веднага, за да не чака никой.
    LaunchedEffect(play, reduced, failed) {
        if (play != null && stillProgress == null && (reduced || failed)) complete()
    }
    var slow by remember { mutableStateOf(false) }
    if (composition == null && !failed) LaunchedEffect(Unit) { delay(FALLBACK_DELAY_MS); slow = true }

    val semantics = if (contentDescription == null) Modifier.clearAndSetSemantics { }
    else Modifier.clearAndSetSemantics { this.contentDescription = contentDescription; role = Role.Image }
    Box(
        modifier.then(semantics).onGloballyPositioned { c ->
            // Колко от нея се вижда (превъртяно, под друг раздел, извън прозореца) — само прагът,
            // не всеки пиксел на превъртането (иначе рекомпозиция на всеки кадър).
            val now = InView.of(visibleFraction(c))
            if (now != inView) inView = now
        },
        contentAlignment = Alignment.Center,
    ) {
        if (composition != null) {
            LottieAnimation(
                composition = composition,
                progress = { still ?: animatable.progress },
                modifier = Modifier.fillMaxSize(),
                dynamicProperties = rememberLottieThemeProperties(colors),
            )
        } else if (failed || slow) {
            fallback()
        }
    }
}

/** Каква част от площта на анимацията трябва да се вижда, за да тръгне ([AppLottie]). */
const val START_VISIBLE_FRACTION = 0.6f

/** Колко от [AppLottie] се вижда: нищо, по-малко от [START_VISIBLE_FRACTION], поне толкова. */
internal enum class InView {
    NONE, PARTLY, MOSTLY;

    companion object {
        fun of(fraction: Float): InView = when {
            fraction <= 0f -> NONE
            fraction < START_VISIBLE_FRACTION -> PARTLY
            else -> MOSTLY
        }
    }
}

/**
 * Видимата част от площта на [c] (0–1): изрязаната от предците ѝ (превъртащият се изглед,
 * LazyColumn, рамки с clip) и от корена (прозореца) площ спрямо цялата ѝ площ — и двете в
 * координатите на корена, т.е. с мащаба на предците (снекбарът, който се появява с мащаб 0,8,
 * пак е изцяло видим).
 */
internal fun visibleFraction(c: LayoutCoordinates): Float {
    if (!c.isAttached) return 0f
    val root = c.findRootCoordinates()
    val a = root.localPositionOf(c, Offset.Zero)
    val b = root.localPositionOf(c, Offset(c.size.width.toFloat(), c.size.height.toFloat()))
    val whole = (max(a.x, b.x) - min(a.x, b.x)) * (max(a.y, b.y) - min(a.y, b.y))
    if (whole <= 0f) return 0f
    val window = Rect(0f, 0f, root.size.width.toFloat(), root.size.height.toFloat())
    val shown = root.localBoundingBoxOf(c, clipBounds = true).intersect(window)
    if (shown.isEmpty) return 0f
    return (shown.width * shown.height / whole).coerceIn(0f, 1f)
}

/** Кой [AppLottie] `play` е започнал (не е състояние — не предизвиква рекомпозиция). */
private class PlayMemo {
    var key: Any? = NONE

    companion object {
        val NONE = Any()
    }
}

/**
 * Чете композицията синхронно и я слага в кеша (под същия ключ като [AppLottie]) — за тестовете
 * и за предварително зареждане извън главната нишка. `null` — файлът не се чете.
 */
fun LottieSpec.loadSync(context: Context): LottieComposition? =
    LottieCompositionFactory.fromRawResSync(context, res, cacheKey).value

/* ---- Снекбар с анимация ---- */

/** Рисунката пред съобщението: Lottie ([LottieSpec]) или [LivingBookSuccess]. */
sealed interface SnackbarAnimation

/** „Живата книга“ с отметка ([LivingBook]): книга е добавена в „Искам да прочета“. */
data object LivingBookSuccess : SnackbarAnimation

/** Съобщение с малка анимация отпред (успех, звънче, календар) — показва го [AppSnackbarHost]. */
class AnimatedSnackbarVisuals(
    override val message: String,
    val animation: SnackbarAnimation,
    override val duration: SnackbarDuration = SnackbarDuration.Short,
    override val actionLabel: String? = null,
) : SnackbarVisuals {
    override val withDismissAction: Boolean get() = false
}

/** Снекбар с [animation] отпред (в хост [AppSnackbarHost]; в обикновения — само текстът). */
suspend fun SnackbarHostState.showAnimated(
    message: String,
    animation: SnackbarAnimation,
    duration: SnackbarDuration = SnackbarDuration.Short,
    actionLabel: String? = null,
): SnackbarResult = showSnackbar(AnimatedSnackbarVisuals(message, animation, duration, actionLabel))

/**
 * SnackbarHost на приложението: обикновените съобщения — както досега; [AnimatedSnackbarVisuals] —
 * с анимацията (веднъж, при намалено движение — кадърът в покой) пред текста. Анимацията е
 * декоративна — TalkBack чете само съобщението.
 */
@Composable
fun AppSnackbarHost(state: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(state, modifier) { data ->
        val animated = data.visuals as? AnimatedSnackbarVisuals
        if (animated == null) Snackbar(data) else AnimatedSnackbar(animated, onAction = { data.performAction() })
    }
}

/** Снекбарът на [AppSnackbarHost] с анимацията отпред ([stillProgress] — един кадър, за снимките). */
@Composable
internal fun AnimatedSnackbar(visuals: AnimatedSnackbarVisuals, onAction: () -> Unit, stillProgress: Float? = null) {
    Snackbar(
        action = visuals.actionLabel?.let { label ->
            @Composable {
                TextButton(
                    onClick = onAction,
                    colors = ButtonDefaults.textButtonColors(contentColor = SnackbarDefaults.actionColor),
                ) { Text(label) }
            }
        },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            when (val animation = visuals.animation) {
                is LottieSpec -> AppLottie(
                    animation, Modifier.size(SnackbarAnimationSize), colors = LottieColors.onInverse(), stillProgress = stillProgress,
                )
                LivingBookSuccess -> LivingBook(
                    LivingBookVariant.SUCCESS, Modifier.size(SnackbarAnimationSize), colors = LivingBookColors.onInverse(),
                    stillProgress = stillProgress,
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(visuals.message)
        }
    }
}

private val SnackbarAnimationSize = 36.dp

/**
 * Фолклорните състави: фигури от шевица на хоро и ноти (веднъж при появата, после спокойни).
 * Готово за страницата „За читалището“ (ансамблите и групите); декоративно, ако няма [contentDescription].
 */
@Composable
fun FolkEnsembleAnimation(modifier: Modifier = Modifier, contentDescription: String? = null) {
    AppLottie(LottieSpec.FOLK_MUSIC, modifier, contentDescription = contentDescription)
}
