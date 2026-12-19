package org.chyavorec.app.ui.screens.my

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.theme.AppMotion
import java.time.LocalDate

/*
 * Появяването на картите в „Моето“: една след друга (избледняване и леко изплуване), общо под
 * половин секунда — само при първото отваряне за деня. После (и при намалено движение) — веднага
 * в крайното състояние, без слой и без анимация.
 */

/**
 * Дали днес „Моето“ още не е посрещало читателя с появяване — веднъж на процес се решава (денят
 * се пази в SharedPreferences, четат се извън главната нишка), отбелязва се при първото показване.
 */
private object HubEntranceDay {
    private const val PREFS = "my_hub_entrance"
    private const val KEY = "day"
    @Volatile private var prefs: SharedPreferences? = null
    @Volatile private var firstToday: Boolean? = null
    private var consumed = false

    /** Блокиращо — само извън главната нишка. */
    @Synchronized
    fun load(context: Context): Boolean {
        firstToday?.let { return it }
        val first = runCatching {
            val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            prefs = p
            p.getString(KEY, null) != LocalDate.now().toString()
        }.getOrDefault(false)
        firstToday = first
        return first
    }

    /** true само при първото показване за деня (и само веднъж на процес); `null` — още не е прочетено. */
    @Synchronized
    fun take(): Boolean? {
        val first = firstToday ?: return null
        if (consumed) return false
        consumed = true
        if (first) runCatching { prefs?.edit()?.putString(KEY, LocalDate.now().toString())?.apply() }
        return first
    }
}

/**
 * Появяването на „Моето“ за това показване: [play] — `true` (днес за пръв път), `false` (веднага
 * готово) или `null` (още се чете — картите чакат невидими, обикновено за кадър-два).
 */
@Stable
internal class HubEntrance(play: Boolean?, val reduced: Boolean) {
    var play by mutableStateOf(play)
        internal set
}

@Composable
internal fun rememberHubEntrance(): HubEntrance {
    val reduced = rememberReducedMotion()
    val context = LocalContext.current
    val entrance = remember { HubEntrance(if (reduced) false else HubEntranceDay.take(), reduced) }
    if (entrance.play == null) {
        LaunchedEffect(entrance) {
            withContext(Dispatchers.IO) { HubEntranceDay.load(context) }
            entrance.play = HubEntranceDay.take() ?: false
        }
    }
    return entrance
}

/**
 * Картата с пореден номер [index] се появява след [index] × [AppMotion.StaggerMs] (до
 * [MAX_STAGGERED]) за [AppMotion.ShortMs]: при 6 карти — под 0,5 s общо. Стойността се чете само в
 * графичния слой (без прекомпозиране на кадър).
 */
@Composable
internal fun Modifier.hubEntrance(entrance: HubEntrance, index: Int): Modifier {
    if (entrance.reduced) return this
    val play = entrance.play
    var done by remember { mutableStateOf(false) }
    if (play == false || done) return this
    val progress = remember { Animatable(0f) }
    if (play == true) {
        LaunchedEffect(Unit) {
            delay(index.coerceIn(0, MAX_STAGGERED) * AppMotion.StaggerMs.toLong())
            progress.animateTo(1f, tween(AppMotion.ShortMs, easing = FastOutSlowInEasing))
            done = true
        }
    }
    return this.graphicsLayer {
        val p = progress.value
        alpha = p
        translationY = (1f - p) * EntranceRise.toPx()
    }
}

/** Най-голямото закъснение по ред — по-нататъшните карти тръгват заедно с шестата. */
internal const val MAX_STAGGERED = 6

/** Общото време на появяването (за теста „под половин секунда“). */
internal const val HUB_ENTRANCE_TOTAL_MS = MAX_STAGGERED * AppMotion.StaggerMs + AppMotion.ShortMs

private val EntranceRise = 16.dp
