package org.chyavorec.app

import android.content.ComponentCallbacks2
import coil3.annotation.ExperimentalCoilApi
import coil3.memory.MemoryCache
import org.chyavorec.app.ui.components.FolkPlateBitmaps
import org.chyavorec.app.ui.components.ShevitsaStill

/**
 * Паметта, когато интерфейсът не се вижда (onTrimMemory). Google Play следи паметта на
 * приложението (anonymous RSS + swap и паметта на картинките, P90 по устройства) и съветва
 * картинките, които не се виждат, да се освобождават, щом интерфейсът се скрие.
 *
 * Coil 3 сам не прави нищо при [ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN] (освен ако не е зададен
 * memoryCacheMaxSizePercentWhileInBackground — задаваме го в ChitalishteApp), а чисти кеша едва
 * при TRIM_MEMORY_BACKGROUND. Тук — изрично и при двете; на Android 14+ системата праща само тях.
 *
 * При връщане нищо видимо не се губи: снимките идват отново от кеша на диска (без мрежа), а
 * плочките на шевицата и фолклорните плочки се рисуват наново при първото им показване.
 */
internal object MemoryTrim {
    /** Колко от кеша на картинките остава, докато интерфейсът е скрит (останалото — от диска). */
    const val HIDDEN_IMAGE_SHARE = 0.25

    /**
     * [images] — кешът в паметта на Coil (null — ImageLoader още не е създаван, няма какво да се
     * освобождава); [releaseOther] — индексът на каталога и т.н. (само ако е стигнато до тях).
     * @return дали нещо е освобождавано (нивото е поне [ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN]).
     */
    // initialMaxSize — максимумът от ImageLoader-а (без смаляването на Coil във фонов режим).
    @OptIn(ExperimentalCoilApi::class)
    fun onTrimMemory(level: Int, images: MemoryCache?, releaseOther: () -> Unit = {}): Boolean {
        if (level < ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) return false
        images?.let { cache ->
            // Във фонов режим (в опашката за спиране) — всичко; само скрит — до четвърт.
            if (level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND) cache.trimToSize(0)
            else cache.trimToSize((cache.initialMaxSize * HIDDEN_IMAGE_SHARE).toLong())
        }
        // Готовите картинки на плочките и шевицата (общи за процеса).
        FolkPlateBitmaps.trimMemory()
        ShevitsaStill.trimMemory()
        releaseOther()
        return true
    }
}
