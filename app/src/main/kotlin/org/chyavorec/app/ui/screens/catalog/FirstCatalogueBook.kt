package org.chyavorec.app.ui.screens.catalog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellationException
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.remote.LocalRemoteLook
import org.chyavorec.app.ui.components.LivingBookState
import org.chyavorec.domain.model.Celebrations

/**
 * Голямата „Жива книга“ при първото отваряне на каталога за деня (веднъж на ден): докато се зарежда —
 * над skeleton-а, а щом списъкът дойде — в началото му, на същото място и в същия кадър ([book] е
 * едно за двете). Стои до края на посещението и се превърта със списъка; излизането от екрана я
 * маха до следващия ден.
 *
 * Решава се веднъж на посещение ([update]): само при обикновено отваряне на списъка в началото му.
 * Търсене, автор от друг екран, книга отдясно, „Полица“, нисък екран или списък, оставен превъртян
 * (книгата би била над видимото) — без нея, и тя остава за следващия път.
 */
internal class FirstCatalogueBook {
    val book = LivingBookState()

    /** `null` — още не е ясно (настройките и постиженията се четат). */
    var visible: Boolean? = null
        private set

    /** Търсенето, с чиито резултати е показана; следващото вече е по желание на читателя. */
    private var search: Int? = null

    /**
     * [seen] и [shelf] — `null`, докато се четат; [direct] — нищо друго не е довело тук; [plain] —
     * заявката е началната; [fits] — има място; [atTop] — списъкът е в началото си (гледа се само при
     * решението); [hasResults] и [searchId] — от CatalogUiState.
     */
    fun update(seen: Boolean?, shelf: Boolean?, direct: Boolean, plain: Boolean, fits: Boolean, atTop: Boolean, hasResults: Boolean, searchId: Int): Boolean? {
        if (visible == null) {
            visible = when {
                !direct || !plain || !fits || !atTop || seen == true || shelf == true -> false
                seen == null || shelf == null -> null
                else -> true
            }
        }
        if (visible == true) {
            if (shelf == true || !fits) visible = false
            else if (hasResults) {
                val first = search
                if (first == null) {
                    search = searchId
                    if (!plain) visible = false
                } else if (first != searchId) {
                    visible = false
                }
            }
        }
        return visible
    }
}

/** Показана ли е вече голямата книга днес; `null` — още се чете (само първия път в процеса). */
@Composable
internal fun rememberFirstBookSeen(container: AppContainer): Boolean? {
    val store = container.celebrations
    // Изключена дистанционно: каталогът се отваря направо, както през останалата част от деня.
    if (!LocalRemoteLook.current.bookAnimation) return true
    // Денят е този на влизането в екрана: решението е едно на посещение.
    val day = remember { container.clock.today() }
    var seen by remember {
        // Тестовете на останалите екрани отварят каталога без нея (както молбата за известия).
        mutableStateOf(if (container.config.environment == "test") true else store.known?.let { Celebrations.catalogueSeen(day, it) })
    }
    if (seen == null) LaunchedEffect(Unit) {
        seen = try {
            Celebrations.catalogueSeen(day, store.celebrated())
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            true
        }
    }
    return seen
}
