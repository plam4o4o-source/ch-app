package org.chyavorec.data.yavora

/**
 * Доказателство, че заявката идва от истинското приложение (Firebase App Check с Play Integrity).
 * Не замества нищо от досегашното — съгласието, границите и проверките на сървъра остават.
 */
interface RequestAttestation {
    /** Краткотрайният токен или `null`, ако го няма; никога не хвърля и не бави заявката дълго. */
    suspend fun token(): String?

    /** Подготвя токена предварително (отворен екран на ЯВОРА), за да не чака въпросът. */
    fun warm() {}

    object None : RequestAttestation {
        override suspend fun token(): String? = null
    }
}
