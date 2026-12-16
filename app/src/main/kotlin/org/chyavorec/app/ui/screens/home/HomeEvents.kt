package org.chyavorec.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.chyavorec.app.ui.components.BrandedImageFallback
import org.chyavorec.app.ui.components.PressableCard
import org.chyavorec.app.ui.components.SiteImage
import org.chyavorec.app.ui.screens.events.DateBadge
import org.chyavorec.app.ui.screens.events.EventCard
import org.chyavorec.app.ui.screens.events.EventPlaceLine
import org.chyavorec.app.ui.theme.Brand
import org.chyavorec.app.util.rememberDataLabels
import org.chyavorec.domain.model.Event

/**
 * Мястото на проява на „Начало“: показва се само ако не е обичайното — адресът на читалището,
 * който сайтът слага на почти всяка проява ([common] — най-честото място в календара).
 */
internal object EventPlace {
    /** Най-честото място сред проявите (обикновено адресът на читалището) или `null`. */
    fun common(events: List<Event>): String? =
        events.mapNotNull { it.place?.let(::key)?.takeIf(String::isNotEmpty) }.groupingBy { it }.eachCount().maxByOrNull { it.value }?.key

    /** Мястото за картата или `null` — няма, обичайното ([common]) или самото читалище с адреса му. */
    fun shown(place: String?, common: String?): String? {
        val p = place?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val k = key(p)
        if (k.isEmpty() || k == common || CENTRE_MARKERS.any { it in k }) return null
        return p
    }

    /** Ключ за сравнение: малки букви, без кавички, тирета и препинателни знаци, единични интервали. */
    fun key(place: String): String =
        place.lowercase().map { if (it.isLetterOrDigit()) it else ' ' }.joinToString("").trim().replace(SPACES, " ")

    /** Адресът и името на читалището (както в индекса на сайта: „НЧ „Васил Левски – 1922“, пл. 9-ти септември 3…“). */
    private val CENTRE_MARKERS = listOf("9 ти септември 3", "васил левски 1922")
    private val SPACES = Regex(" +")
}

/** Височината на картите в реда на „Начало“, когато поне една е със снимка (при шрифт 1). */
internal val EventPhotoCardHeight = 168.dp

/**
 * Карта на проява на „Начало“: със снимка (от сайта) — снимката с мастилен воал отдолу, значката
 * с датата („18–23 / ДЕК“, ромб за проява без ден — както в текстовата карта) и заглавието върху
 * нея; без снимка — обичайната карта ([EventCard]). [place] — само ако не е обичайното място.
 * [minHeight] — еднаква височина на картите в реда, в който има снимка.
 */
@Composable
internal fun HomeEventCard(e: Event, place: String?, onClick: () -> Unit, modifier: Modifier = Modifier, minHeight: Dp = Dp.Unspecified, titleMaxLines: Int = 3) {
    if (e.imageUrl.isNullOrBlank()) {
        EventCard(e, onClick = onClick, modifier = modifier, titleMaxLines = titleMaxLines, minHeight = minHeight, place = place)
        return
    }
    PressableCard(onClick = onClick, modifier = modifier) {
        Box(Modifier.fillMaxWidth()) {
            var failed by remember(e.imageUrl) { mutableStateOf(false) }
            if (failed) {
                BrandedImageFallback(Modifier.matchParentSize())
            } else {
                SiteImage(
                    url = e.imageUrl, width = EventPhotoImageWidth, contentDescription = null, containerColor = Brand.InkSoft,
                    thumbnail = true, onFailure = { failed = true }, modifier = Modifier.matchParentSize(),
                )
            }
            // Воалът: лек горе (значката е плътна), плътен отдолу — заглавието се чете върху всяка снимка.
            Box(Modifier.matchParentSize().background(Brush.verticalGradient(PhotoScrim)))
            Column(
                Modifier.fillMaxWidth().heightIn(min = minHeight).padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                DateBadge(e)
                Column(Modifier.padding(top = 10.dp)) {
                    e.category?.let { c ->
                        Text(
                            rememberDataLabels().category(c).uppercase(), style = MaterialTheme.typography.labelSmall, color = Brand.GoldLight,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                    }
                    Text(e.title, style = MaterialTheme.typography.titleMedium, color = Brand.Parchment, maxLines = titleMaxLines, overflow = TextOverflow.Ellipsis)
                    // Часът и мястото — един ред („18:30 · Площадът“); само час — без карфица.
                    val soft = Brand.Parchment.copy(alpha = 0.88f)
                    val time = e.time
                    when {
                        place != null -> EventPlaceLine(listOfNotNull(time, place).joinToString(" · "), soft, Modifier.padding(top = 2.dp))
                        time != null -> Text(time, style = MaterialTheme.typography.bodySmall, color = soft, maxLines = 1, modifier = Modifier.padding(top = 2.dp))
                    }
                }
            }
        }
    }
}

/** Ширината на снимката (адресът в кеша) — като картата при едър шрифт, без да се тегли по-голяма. */
private val EventPhotoImageWidth = 364.dp

private val PhotoScrim = listOf(
    Brand.Ink.copy(alpha = 0.30f),
    Brand.Ink.copy(alpha = 0.10f),
    Brand.Ink.copy(alpha = 0.62f),
    Brand.Ink.copy(alpha = 0.90f),
)
