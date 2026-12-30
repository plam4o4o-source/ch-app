package org.chyavorec.app.push

import org.chyavorec.domain.model.PushTopic

/**
 * Доставката на известията от читалището (Firebase Cloud Messaging) — само в production варианта
 * (src/prod: FirebasePush). В dev и в тестовете я няма: [None]. Останалият код не знае за Firebase,
 * затова без него всичко работи както преди — с проверките на [org.chyavorec.app.messages.MessagePollWorker].
 */
interface PushTransport {
    /** Има настроен Firebase. Без услугите на Google Play абонирането просто не успява. */
    val available: Boolean

    /** Регистрира телефона (технически номер на инсталацията). Хвърля при неуспех. */
    suspend fun register()
    suspend fun subscribe(topic: PushTopic)
    suspend fun unsubscribe(topic: PushTopic)

    /** Маха регистрацията — вече няма как да дойде известие. */
    suspend fun unregister()

    object None : PushTransport {
        override val available = false
        override suspend fun register() = Unit
        override suspend fun subscribe(topic: PushTopic) = Unit
        override suspend fun unsubscribe(topic: PushTopic) = Unit
        override suspend fun unregister() = Unit
    }
}
