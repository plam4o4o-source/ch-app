package org.chyavorec.app.ui.screens.catalog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellationException
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.components.LivingBookState
import org.chyavorec.domain.model.Celebrations

/**
 * Голямата „Жива книга“ при първото отваряне на каталога (веднъж на инсталация): докато се зарежда —
 * над skeleton-а, а щом списъкът дойде — в началото му, на същото място и в същия кадър ([book] е
 * едно за двете). Стои до края на посещението и се превърта със списъка; излизането от екрана я
 * маха завинаги.
 *
 * Решава се веднъж на посещение ([update]): само при обикновено отваряне на списъка. Търсене, автор от
 * друг екран, книга отдясно, „Полица“ или нисък екран — без нея, и тя остава за следващия път.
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
     * заявката е началната; [fits] — има място; [hasResults] и [searchId] — от CatalogUiState.
     */
    fun update(seen: Boolean?, shelf: Boolean?, direct: Boolean, plain: Boolean, fits: Boolean, hasResults: Boolean, searchId: Int): Boolean? {
        if (visible == null) {
            visible = when {
                !direct || !plain || !fits || seen == true || shelf == true -> false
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

/** Показана ли е вече голямата книга; `null` — още се чете (само първия път в процеса). */
@Composable
internal fun rememberFirstBookSeen(container: AppContainer): Boolean? {
    val store = container.celebrations
    var seen by remember {
        // Тестовете на останалите екрани отварят каталога без нея (както молбата за известия).
        mutableStateOf(if (container.config.environment == "test") true else store.known?.contains(Celebrations.FIRST_CATALOGUE))
    }
    if (seen == null) LaunchedEffect(Unit) {
        seen = try {
            Celebrations.FIRST_CATALOGUE in store.celebrated()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            true
        }
    }
    return seen
}
