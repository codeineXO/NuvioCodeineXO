package com.nuvio.app.features.library

/** Not kept between launches here: lookups run again each session. */
internal actual object LibraryWatchedMetaStorage {
    actual fun loadPayload(profileId: Int): String? = null

    actual fun savePayload(profileId: Int, payload: String) = Unit

    actual fun removePayload(profileId: Int) = Unit
}
