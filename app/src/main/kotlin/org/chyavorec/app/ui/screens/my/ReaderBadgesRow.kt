package org.chyavorec.app.ui.screens.my

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.chyavorec.app.R
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.components.AppBottomSheet
import org.chyavorec.app.ui.components.AppCard
import org.chyavorec.app.ui.components.CrossStitchSpec
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.crossStitch
import org.chyavorec.app.ui.components.drawMedallion
import org.chyavorec.app.ui.components.rememberToday
import org.chyavorec.app.ui.components.stitchBurgundy
import org.chyavorec.app.ui.theme.AppSpacing
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.ui.theme.UdcCoverColors
import org.chyavorec.data.catalog.ReaderBadges
import org.chyavorec.data.catalog.ReaderBadges.Kind

/*
 * Вълна 35 „goals“ (15): значките с шевици в „Моето“ — първа книга, 10 книги, 4 седмици подред
 * и 5 раздела. Всяка е медальон (венецът от празните състояния, [drawMedallion]) със своя мотив
 * в кръстат бод; още неспечелената е бледа, с подсказка какво остава. Докосване — кратко обяснение.
 */

/**
 * Редът със значките. Само за влязъл читател с история (и изчислено „Моето четене“ — от него са
 * разделите); иначе — нищо.
 */
@Composable
fun ReaderBadgesRow(modifier: Modifier = Modifier) {
    val history by readerProgressViewModel().history.collectAsStateWithLifecycle()
    val stats by sharedReadingStatsViewModel().stats.collectAsStateWithLifecycle()
    val h = history ?: return
    val s = stats ?: return
    if (h.history.isEmpty()) return
    val zone = LocalAppContainer.current.clock.zone()
    val today = rememberToday()
    val badges = remember(h, s, today) {
        ReaderBadges.badges(ReaderBadges.counts(h.history, ReaderBadges.knownSections(s.sections), today, zone))
    }
    ReaderBadgesContent(badges, modifier)
}

/** Картата със значките; докосната значка отваря обяснението ([BadgeSheetContent]). */
@Composable
internal fun ReaderBadgesContent(badges: List<ReaderBadges.Badge>, modifier: Modifier = Modifier) {
    var open by rememberSaveable { mutableStateOf<Kind?>(null) }
    AppCard(modifier.fillMaxWidth().padding(horizontal = ScreenGutter)) {
        Column(Modifier.padding(top = AppSpacing.Large, bottom = AppSpacing.Medium)) {
            Text(
                stringResource(R.string.badges_title),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(horizontal = 16.dp).semantics { heading() },
            )
            Spacer(Modifier.height(8.dp))
            // При много едър шрифт — по две на ред: в четири колони думите се пренасят по букви.
            val perRow = if (LocalDensity.current.fontScale >= STACKED_FONT_SCALE) 2 else badges.size.coerceAtLeast(1)
            badges.chunked(perRow).forEach { row ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    row.forEach { b -> BadgeItem(b, onClick = { open = b.kind }, modifier = Modifier.weight(1f)) }
                }
            }
        }
    }
    val shown = open?.let { k -> badges.firstOrNull { it.kind == k } }
    if (shown != null) {
        AppBottomSheet(onDismissRequest = { open = null }) {
            BadgeSheetContent(shown, onClose = { open = null }, modifier = Modifier.verticalScroll(rememberScrollState()))
        }
    }
}

@Composable
private fun BadgeItem(badge: ReaderBadges.Badge, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val state = stringResource(if (badge.earned) R.string.badge_earned else R.string.badge_not_yet)
    Column(
        modifier
            .heightIn(min = 48.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { stateDescription = state }
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BadgeMedallion(badge.kind, badge.earned, size = 56.dp)
        Spacer(Modifier.height(6.dp))
        Text(
            stringResource(badgeTitle(badge.kind)),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (badge.earned) FontWeight.SemiBold else FontWeight.Normal,
            color = if (badge.earned) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
        if (!badge.earned) {
            Text(
                badgeHint(badge),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Обяснението на значката: медальонът, спечелена ли е (или какво остава), как се печели и мотивът. */
@Composable
internal fun BadgeSheetContent(badge: ReaderBadges.Badge, onClose: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BadgeMedallion(badge.kind, badge.earned, size = 104.dp)
        Spacer(Modifier.height(12.dp))
        Text(
            stringResource(badgeTitle(badge.kind)),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(4.dp))
        Text(
            if (badge.earned) stringResource(R.string.badge_earned) else stringResource(R.string.badge_not_yet) + " · " + badgeHint(badge),
            style = MaterialTheme.typography.labelLarge,
            color = if (badge.earned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
        Text(stringResource(badgeText(badge.kind)), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(badgeMotif(badge.kind)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onClose, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.action_close)) }
    }
}

private fun badgeTitle(k: Kind): Int = when (k) {
    Kind.FIRST_BOOK -> R.string.badge_first_book
    Kind.TEN_BOOKS -> R.string.badge_ten_books
    Kind.FOUR_WEEKS -> R.string.badge_four_weeks
    Kind.FIVE_SECTIONS -> R.string.badge_five_sections
}

private fun badgeText(k: Kind): Int = when (k) {
    Kind.FIRST_BOOK -> R.string.badge_first_book_text
    Kind.TEN_BOOKS -> R.string.badge_ten_books_text
    Kind.FOUR_WEEKS -> R.string.badge_four_weeks_text
    Kind.FIVE_SECTIONS -> R.string.badge_five_sections_text
}

private fun badgeMotif(k: Kind): Int = when (k) {
    Kind.FIRST_BOOK -> R.string.badge_first_book_motif
    Kind.TEN_BOOKS -> R.string.badge_ten_books_motif
    Kind.FOUR_WEEKS -> R.string.badge_four_weeks_motif
    Kind.FIVE_SECTIONS -> R.string.badge_five_sections_motif
}

/** Какво остава до още неспечелената значка. */
@Composable
private fun badgeHint(b: ReaderBadges.Badge): String = when (b.kind) {
    Kind.FIRST_BOOK -> stringResource(R.string.badge_first_book_hint)
    Kind.TEN_BOOKS -> pluralStringResource(R.plurals.badge_books_left, b.remaining, b.remaining)
    Kind.FOUR_WEEKS -> if (b.progress > 0) pluralStringResource(R.plurals.badge_weeks_best, b.progress, b.progress) else stringResource(R.string.badge_four_weeks_hint)
    Kind.FIVE_SECTIONS -> stringResource(R.string.badge_sections_progress, b.progress)
}

/**
 * Мотивите 7 × 7 в кръстат бод: „g“ — злато, „b“ — бордо, „1“–„5“ — конците на разделите,
 * „.“ — празно. Семе (ромб), осмолъчна звезда, четири ромба, цвете с пет листа.
 */
internal val BadgeMotifs: Map<Kind, List<String>> = mapOf(
    Kind.FIRST_BOOK to listOf(
        "...b...",
        "..bgb..",
        ".bg.gb.",
        "bg.b.gb",
        ".bg.gb.",
        "..bgb..",
        "...b...",
    ),
    Kind.TEN_BOOKS to listOf(
        "g..b..g",
        ".g.b.g.",
        "..gbg..",
        "bbbgbbb",
        "..gbg..",
        ".g.b.g.",
        "g..b..g",
    ),
    Kind.FOUR_WEEKS to listOf(
        ".b...b.",
        "bgb.bgb",
        ".b...b.",
        "...g...",
        ".b...b.",
        "bgb.bgb",
        ".b...b.",
    ),
    Kind.FIVE_SECTIONS to listOf(
        "...1...",
        "..111..",
        "5.ggg.2",
        "55gbg22",
        "..ggg..",
        ".4...3.",
        "44...33",
    ),
)

/** Разделите на петте листа на цветето: художествена литература, история, природа, общество, изкуство. */
private val FlowerSections = intArrayOf(8, 9, 5, 3, 7)

/**
 * Медальонът на значката: спечелената — в цветовете на темата (злато, бордо, конците на
 * разделите); неспечелената — бледа, само с контура на мотива. Декоративен (текстът е до него).
 */
@Composable
internal fun BadgeMedallion(kind: Kind, earned: Boolean, size: Dp, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val gold = LocalExtendedColors.current.gold
    val burgundy = stitchBurgundy()
    val field = if (earned) scheme.primaryContainer else scheme.surfaceContainerHighest
    // Неспечелената — сив конец на половин сила: личи си, но не спори със спечелените.
    val muted = scheme.onSurfaceVariant.copy(alpha = 0.4f)
    val motif = BadgeMotifs.getValue(kind)
    Canvas(modifier.size(size).clearAndSetSemantics { }) {
        if (earned) drawMedallion(field, gold, burgundy) else drawMedallion(field, muted, muted)
        drawMotif(motif) { ch ->
            when {
                !earned -> muted
                ch == 'g' -> gold
                ch == 'b' -> burgundy
                ch in '1'..'5' -> UdcCoverColors[FlowerSections[ch - '1']] ?: gold
                else -> null
            }
        }
    }
}

/** Мотивът в средата на медальона (в квадрата, вписан в полето му). */
private fun DrawScope.drawMotif(rows: List<String>, colorOf: (Char) -> Color?) {
    val n = rows.size
    val side = size.minDimension * 0.47f
    val cell = side / n
    val left0 = center.x - side / 2f
    val top0 = center.y - side / 2f
    val inset = cell * CrossStitchSpec.INSET
    for ((y, row) in rows.withIndex()) {
        for ((x, ch) in row.withIndex()) {
            if (ch == '.') continue
            val color = colorOf(ch) ?: continue
            val l = left0 + x * cell
            val t = top0 + y * cell
            crossStitch(l + inset, t + inset, l + cell - inset, t + cell - inset, color, cell)
        }
    }
}
