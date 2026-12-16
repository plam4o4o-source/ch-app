package org.chyavorec.app.ui.screens.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.chyavorec.app.R
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.rememberPersonalAreaOpen
import org.chyavorec.app.ui.components.rememberReducedMotion
import org.chyavorec.app.ui.theme.AppMotion
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.util.rememberDataLabels
import org.chyavorec.core.BgLatin
import org.chyavorec.data.repository.AuthState

/**
 * Поздравът на „Начало“ според часа: „Добро утро“ / „Добър ден“ / „Добър вечер“ — за влязъл
 * читател с малкото име („Добър ден, Мария“; на английски — на латиница, [BgLatin]).
 */
internal object HomeGreeting {
    enum class Part { MORNING, DAY, EVENING }

    /** Частта от деня по часа (0–23, по часовника на приложението): утро 4–11, ден 12–17, вечер 18–3. */
    fun partOf(hour: Int): Part = when (hour) {
        in 4..11 -> Part.MORNING
        in 12..17 -> Part.DAY
        else -> Part.EVENING
    }

    /**
     * Малкото име от пълното име на профила (първата дума; само ако е с букви — не номер или
     * инициал с точка); на английския интерфейс — на латиница. `null` — няма какво да се каже.
     */
    fun firstName(fullName: String?, english: Boolean): String? {
        val first = fullName?.trim()?.split(SPACES)?.firstOrNull()?.trim(',', '.', ';')
            ?.takeIf { it.length >= 2 && it.all { c -> c.isLetter() || c == '-' || c == '\'' } } ?: return null
        return if (english) BgLatin.of(first) else first
    }

    fun res(part: Part, named: Boolean): Int = when (part) {
        Part.MORNING -> if (named) R.string.home_hello_morning_name else R.string.home_hello_morning
        Part.DAY -> if (named) R.string.home_hello_day_name else R.string.home_hello_day
        Part.EVENING -> if (named) R.string.home_hello_evening_name else R.string.home_hello_evening
    }

    /**
     * Дали редът се показва: още неизвестен вход — не (мястото му не „скача“ после от празно към
     * име); в ден с празничен поздрав ([holiday]) — само личният (с име), иначе два поздрава един
     * под друг са излишни.
     */
    fun shown(authKnown: Boolean, holiday: Boolean, name: String?): Boolean = authKnown && (!holiday || name != null)

    private val SPACES = Regex("\\s+")
}

/** Поздравът се появява плавно веднъж на отваряне на приложението (процес) — после стои неподвижен. */
private object HelloReveal {
    @Volatile var played = false
}

/**
 * Тихият ред с поздрава под заглавката (не в нея — логото и редът му са на заглавката): часът се
 * опреснява при всяко връщане към приложението. Името е лично: при „Искай отключване за личните
 * екрани“ и заключена лична зона ([rememberPersonalAreaOpen]) — само поздравът без име.
 */
@Composable
internal fun HomeHello(holiday: Boolean, modifier: Modifier = Modifier) {
    val c = LocalAppContainer.current
    val auth by c.authRepository.state.collectAsStateWithLifecycle()
    val profile by c.profileRepository.state.collectAsStateWithLifecycle()
    val signedIn = auth is AuthState.SignedIn
    // Кешираният профил (без мрежа) — името, което „Моето“ вече показва.
    var profileRead by remember(signedIn) { mutableStateOf(false) }
    LaunchedEffect(signedIn) {
        if (signedIn && profile == null) runCatching { c.profileRepository.cachedProfile() }
        profileRead = true
    }
    val open = rememberPersonalAreaOpen()
    val english = rememberDataLabels().isEnglish
    var now by remember { mutableStateOf(c.clock.now()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { now = c.clock.now() }
    val part = HomeGreeting.partOf(now.atZone(c.clock.zone()).hour)
    val name = if (signedIn && open) HomeGreeting.firstName(profile?.data?.fullName, english) else null
    // Влязъл читател — едва след като профилът е прочетен (иначе „Добър ден“ → „Добър ден, Мария“).
    val known = auth !is AuthState.Unknown && (!signedIn || profileRead)
    if (!HomeGreeting.shown(known, holiday, name)) return
    val reduced = rememberReducedMotion()
    val reveal = remember { Animatable(if (reduced || HelloReveal.played) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (reveal.value < 1f) {
            HelloReveal.played = true
            reveal.animateTo(1f, tween(AppMotion.MediumMs))
        }
    }
    val text = if (name != null) stringResource(HomeGreeting.res(part, true), name) else stringResource(HomeGreeting.res(part, false))
    Text(
        text,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Normal, fontSize = 19.sp, lineHeight = 23.sp),
        color = LocalExtendedColors.current.heading.takeOrElse { MaterialTheme.colorScheme.primary },
        maxLines = 1, overflow = TextOverflow.Ellipsis,
        modifier = modifier.fillMaxWidth().padding(start = ScreenGutter, end = ScreenGutter, top = 2.dp, bottom = 2.dp)
            .graphicsLayer { alpha = reveal.value },
    )
}
