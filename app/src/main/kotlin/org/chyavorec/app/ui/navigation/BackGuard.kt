package org.chyavorec.app.ui.navigation

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import androidx.navigation.NavDestination

/**
 * Пазачът на навигацията (виж [navigationSettled]) и за системното „Назад“ (бутонът, жестът).
 * Стрелката в приложението минава през него, а системното „Назад“ — през собствения обработчик на
 * NavHost (вътрешен, не може да се пази отвън): две бързи натискания в „Настройки“ махаха и „Още“
 * (→ „Начало“). Затова над него — обработчик, който е включен само докато новият екран отгоре още
 * влиза (не е RESUMED), и поглъща натискането. Включва се синхронно при смяната на екрана, т.е. и
 * за второ натискане в същия кадър.
 *
 * Предсказуемият жест (Android 14+) не се пипа: докато жестът тече, екранът отгоре не е сменен
 * (NavHost само го подготвя за прехода), така че пазачът е изключен и жестът е на NavHost.
 *
 * Трябва да се извика СЛЕД NavHost в същата композиция: по-късно добавеният обработчик е с предимство.
 */
@Composable
internal fun NavigationBackGuard(nav: NavController) {
    val dispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher ?: return
    val host = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(nav, dispatcher, host) {
        val guard = TransitionBackGuard(host)
        dispatcher.addCallback(guard)
        nav.addOnDestinationChangedListener(guard)
        onDispose {
            nav.removeOnDestinationChangedListener(guard)
            guard.release()
            guard.remove()
        }
    }
}

/**
 * Поглъща „Назад“, докато екранът, станал току-що най-горен, не е RESUMED (и приложението е на преден
 * план). Изключва се при ON_RESUME на екрана или най-късно след [maxMs] (ако преходът заседне,
 * „Назад“ не остава блокирано).
 */
internal class TransitionBackGuard(
    private val host: Lifecycle,
    private val maxMs: Long = GUARD_MAX_MS,
    private val handler: Handler = Handler(Looper.getMainLooper()),
) : OnBackPressedCallback(false), NavController.OnDestinationChangedListener {
    private var watched: Lifecycle? = null
    private val observer = LifecycleEventObserver { _, _ -> if (navigationSettled(watched?.currentState, host.currentState)) release() }
    private val timeout = Runnable { release() }

    override fun onDestinationChanged(controller: NavController, destination: NavDestination, arguments: Bundle?) {
        arrived(controller.currentBackStackEntry?.lifecycle)
    }

    /** Нов екран отгоре ([top]): пазачът е включен, докато той не стане RESUMED. */
    fun arrived(top: Lifecycle?) {
        release()
        if (navigationSettled(top?.currentState, host.currentState)) return
        watched = top
        isEnabled = true
        handler.postDelayed(timeout, maxMs)
        top?.addObserver(observer)
    }

    fun release() {
        isEnabled = false
        handler.removeCallbacks(timeout)
        watched?.removeObserver(observer)
        watched = null
    }

    // Второто „Назад“ по време на прехода — пренебрегнато (като при стрелката).
    override fun handleOnBackPressed() = Unit
}

/** Най-дълго толкова пазачът е включен — над най-дългия преход между екраните (AppMotion.LongMs). */
private const val GUARD_MAX_MS = 1_000L
