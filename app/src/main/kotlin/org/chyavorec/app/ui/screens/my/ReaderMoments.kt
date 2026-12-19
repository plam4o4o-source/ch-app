package org.chyavorec.app.ui.screens.my

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.LottieComposition
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieComposition
import org.chyavorec.app.R
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.components.AppLottie
import org.chyavorec.app.ui.components.LottieColors
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.darkTopHighlight
import org.chyavorec.app.ui.components.loadSync
import org.chyavorec.app.ui.components.rememberLottieThemeProperties
import org.chyavorec.app.ui.theme.Brand
import org.chyavorec.data.catalog.ReadingStreak
import org.chyavorec.domain.occasion.ReaderNameDay
import java.time.LocalDate

/*
 * Вълна 34 „reader“: личните мигове на читателя в „Моето“ —
 * - именният ден: китка здравец до „Честит имен ден, <Име>!“ (разтваря се веднъж за деня);
 * - серията на четене: пламъкът на кандилото расте с поредните седмици с върната книга;
 * - читателското дръвче в „Моята година“: по листо за всяка прочетена книга.
 * Анимациите са декоративни — TalkBack чете текста до тях (дръвчето — описанието на слайда).
 */

/* ---- Именният ден ---- */

/**
 * Поздравът за именния ден на влезлия читател (под картата с името в „Моето“) — само ако
 * малкото му име е сред днешните ([ReaderNameDay.match], същите данни като реда „Имен ден“ на
 * „Начало“). Букетът се разтваря веднъж за именния ден в годината (записва се в отпразнуваните,
 * [org.chyavorec.app.data.local.CelebrationStore]); после поздравът стои с готовия букет.
 */
@Composable
fun ReaderNameDayCard(fullName: String?, today: LocalDate, modifier: Modifier = Modifier) {
    val name = remember(fullName, today) { ReaderNameDay.match(fullName, today) } ?: return
    val c = LocalAppContainer.current
    // null — още се решава (рисунката чака, за да не мигне готовият букет преди разтварянето).
    val play by produceState<Boolean?>(null, today) {
        value = c.celebrations.claim { ReaderNameDay.claim(today, it) } != null
    }
    NameDayGreeting(name, play, today, modifier)
}

/** Колко е голяма китката до поздрава. */
private val GeraniumSize = 72.dp

/**
 * Картата с поздрава: китката здравец ([LottieSpec.NAME_DAY_GERANIUM]) и „Честит имен ден, <Име>!“.
 * [play]: `true` — разтваря се сега; `false` — вече е разтворена (кадърът в покой); `null` — още не
 * се знае (мястото е запазено, рисунката не се показва). [stillProgress] — един кадър (снимките).
 */
@Composable
internal fun NameDayGreeting(name: String, play: Boolean?, today: LocalDate, modifier: Modifier = Modifier, stillProgress: Float? = null) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp).darkTopHighlight(MaterialTheme.shapes.large),
    ) {
        Row(Modifier.padding(start = 8.dp, end = 16.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(GeraniumSize)) {
                if (play != null || stillProgress != null) {
                    AppLottie(
                        LottieSpec.NAME_DAY_GERANIUM, Modifier.fillMaxSize(),
                        play = if (play == true) "nameday-$today" else null,
                        stillProgress = stillProgress,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
                Text(
                    stringResource(R.string.nameday_reader_greeting, name),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    stringResource(R.string.nameday_reader_wish),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/* ---- Серията на четене ---- */

/** Кадрите на степените на пламъка (маркерите flame_1 … flame_4 в generate_lottie.py). */
internal val KANDILO_STAGE_FRAMES = intArrayOf(26, 46, 66, 88)

/** Кадрите на цялата анимация на кандилото. */
internal const val KANDILO_FRAMES = 90f

/** Докъде се изиграва кандилото за степента [stage] (1–4, [ReadingStreak.stage]). */
internal fun kandiloProgress(stage: Int): Float =
    KANDILO_STAGE_FRAMES[stage.coerceIn(1, ReadingStreak.MAX_STAGE) - 1] / KANDILO_FRAMES

/**
 * Серията на четене в „Моето четене“: кандилото, чийто пламък е толкова голям, колкото е
 * серията (1, 2–3, 4–7, от 8 седмици), и „3 седмици поред“. Пламва при появата и после стои;
 * при намалено движение — направо пламъкът на степента. Без серия ([weeks] ≤ 0) — нищо.
 * [shownWeeks] — ходът (0–1) на броенето на седмиците ([CountingText]); 1 — направо броят.
 */
@Composable
internal fun ReadingFlame(weeks: Int, modifier: Modifier = Modifier, stillProgress: Float? = null, shownWeeks: () -> Float = { 1f }) {
    val stage = ReadingStreak.stage(weeks)
    if (stage == 0) return
    Row(modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
        // Платното на кандилото е 64 × 96 (тясно — само кандилото на верижките).
        AppLottie(LottieSpec.READING_KANDILO, Modifier.size(width = 44.dp, height = 66.dp), endProgress = kandiloProgress(stage), stillProgress = stillProgress)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            CountingText(weeks, shownWeeks, MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)) { n ->
                pluralStringResource(R.plurals.reading_week_streak, n, n)
            }
            Text(
                stringResource(R.string.reading_week_streak_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/* ---- Читателското дръвче ---- */

/** Колко листа има дръвчето — от толкова книги нагоре е цялото. */
internal const val TREE_LEAVES = 24

/**
 * Докъде расте дръвчето за [books] книги: до кадъра, в който листото на последната книга е цяло
 * (листата поникват през равни кадри между маркерите leaf_first и leaf_last).
 */
internal fun treeProgress(composition: LottieComposition, books: Int): Float {
    if (books <= 0) return 0f
    val first = composition.getMarker("leaf_first") ?: return 1f
    val last = composition.getMarker("leaf_last") ?: return 1f
    val n = books.coerceAtMost(TREE_LEAVES)
    val frame = first.startFrame + (last.startFrame - first.startFrame) * (n - 1) / (TREE_LEAVES - 1)
    return composition.getProgressForFrame(frame)
}

/** Историята е винаги тъмна: злато, мекото червено и светлото злато за стъблото. */
internal val StoryLottieColors = LottieColors(accent = Brand.Gold, ink = Brand.Parchment, paper = Brand.Ink, muted = Brand.GoldLight)
    .festive(dark = true)

/**
 * Дръвчето на слайда в „Моята година“: расте до листото на [books]-ата книга, докато [grow] върви
 * от 0 до 1 (влизането на слайда; при намалено движение и в картата за споделяне — веднага 1).
 * Рисува се в кадъра (без прекомпозиране). В картата за споделяне ([share]) композицията се чете
 * веднага (от кеша на Lottie) — картинката се взима в първия кадър.
 */
@Composable
internal fun ReadingTree(books: Int, grow: () -> Float, modifier: Modifier = Modifier, share: Boolean = false) {
    val spec = LottieSpec.READING_TREE
    val context = LocalContext.current
    val async = rememberLottieComposition(LottieCompositionSpec.RawRes(spec.res), cacheKey = spec.cacheKey)
    val sync = if (share) remember(context) { spec.loadSync(context) } else null
    val composition = sync ?: async.value
    val end = remember(composition, books) { composition?.let { treeProgress(it, books) } ?: 0f }
    val properties = rememberLottieThemeProperties(StoryLottieColors)
    Box(modifier.clearAndSetSemantics { }) {
        if (composition != null) {
            LottieAnimation(composition, progress = { end * grow().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxSize(), dynamicProperties = properties)
        }
    }
}
