package org.chyavorec.app.push

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.suspendCancellableCoroutine
import org.chyavorec.domain.model.PushTopic
import com.google.android.gms.tasks.Task
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Firebase Cloud Messaging (безплатният план). Автоматичното регистриране е изключено в манифеста:
 * телефонът се регистрира едва когато има включен и разрешен вид известия ([PushTopicSync]).
 */
class FirebasePush(private val context: Context) : PushTransport {
    override val available: Boolean by lazy { runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false) }

    private val messaging get() = FirebaseMessaging.getInstance()

    override suspend fun register() {
        // Оттук нататък смяната на регистрацията от Google се следи и подновява сама.
        messaging.isAutoInitEnabled = true
        messaging.register().await()
    }

    override suspend fun subscribe(topic: PushTopic) = messaging.subscribeToTopic(topic.id).await()
    override suspend fun unsubscribe(topic: PushTopic) = messaging.unsubscribeFromTopic(topic.id).await()

    override suspend fun unregister() {
        messaging.isAutoInitEnabled = false
        messaging.unregister().await()
    }
}

/** Резултатът на Google Task без допълнителна библиотека (kotlinx-coroutines-play-services). */
internal suspend fun Task<Void>.await() = value().let { }

internal suspend fun <T> Task<T>.value(): T? = suspendCancellableCoroutine { cont ->
    addOnCompleteListener { t ->
        val e = t.exception
        when {
            e != null -> cont.resumeWithException(e)
            t.isCanceled -> cont.cancel()
            else -> cont.resume(t.result)
        }
    }
}
