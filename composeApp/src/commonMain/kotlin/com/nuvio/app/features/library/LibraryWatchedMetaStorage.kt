package com.nuvio.app.features.library

/** Where [LibraryWatchedMetaCache] keeps looked-up names and posters between launches, per profile. */
internal expect object LibraryWatchedMetaStorage {
    fun loadPayload(profileId: Int): String?
    fun savePayload(profileId: Int, payload: String)
    fun removePayload(profileId: Int)
}
