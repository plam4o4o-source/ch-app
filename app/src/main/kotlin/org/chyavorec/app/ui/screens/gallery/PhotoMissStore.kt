package org.chyavorec.app.ui.screens.gallery

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

/**
 * [PhotoMisses] и [PhotoChecks] на диска (SharedPreferences: адрес → кога): след смърт на
 * процеса галерията, албумът и прегледът броят снимките както преди нея. Чете се веднъж,
 * извън главната нишка; дотогава ([ready] = false) галерията е със скелет, а прегледът — черен
 * (иначе броят би „скочил“ от 30 на 9, а индексът от мрежата на албума би сочил друга снимка).
 * Изтеклите и излишните записи се махат при зареждането.
 */
internal object PhotoMissStore {
    private const val MISSES = "photo_misses"
    private const val CHECKS = "photo_checks"

    private val started = AtomicBoolean(false)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO + CoroutineExceptionHandler { _, _ -> })
    private val _ready = MutableStateFlow(false)
    /** Записаното е заредено (или не можа да се прочете — тогава само в паметта). */
    val ready: StateFlow<Boolean> = _ready.asStateFlow()

    /** Започва зареждането (еднократно за процеса; безопасно за извикване от всеки екран). */
    fun ensureLoaded(context: Context) {
        if (!started.compareAndSet(false, true)) return
        val app = context.applicationContext
        scope.launch {
            runCatching { bind(app.getSharedPreferences(MISSES, Context.MODE_PRIVATE), PhotoMisses) }
            runCatching { bind(app.getSharedPreferences(CHECKS, Context.MODE_PRIVATE), PhotoChecks) }
            _ready.value = true
        }
    }

    internal fun bind(prefs: SharedPreferences, set: TimedUrlSet) {
        // Първо записът: отметките отсега нататък отиват на диска (и докато се слива по-долу).
        set.persistence = object : TimedUrlSet.Persistence {
            override fun put(url: String, at: Long) { scope.launch { prefs.edit().putLong(url, at).apply() } }
            override fun remove(url: String) { scope.launch { prefs.edit().remove(url).apply() } }
        }
        val saved = HashMap<String, Long>()
        prefs.all.forEach { (url, at) -> if (at is Long) saved[url] = at }
        val keep = set.restore(saved)
        // Само от прочетените: отметка, записана междувременно, остава.
        val stale = saved.keys - keep.keys
        val missing = keep.filter { (url, at) -> saved[url] != at }
        if (stale.isEmpty() && missing.isEmpty()) return
        val editor = prefs.edit()
        stale.forEach { editor.remove(it) }
        missing.forEach { (url, at) -> editor.putLong(url, at) }
        editor.apply()
    }
}

/** Заредени ли са записаните пропуски (за композицията); започва зареждането. */
@Composable
internal fun rememberPhotoMissesReady(): Boolean {
    val context = LocalContext.current
    LaunchedEffect(context) { PhotoMissStore.ensureLoaded(context) }
    val ready by PhotoMissStore.ready.collectAsStateWithLifecycle()
    return ready
}
