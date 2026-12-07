package com.nuvio.app.features.library

import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.core.storage.ProfileScopedKey

internal actual object LibraryWatchedMetaStorage {
    // "cache" in the name keeps this high-churn store out of the debug log's settings breadcrumbs.
    private val store = DesktopStorage.store("nuvio_library_watched_meta_cache")

    actual fun loadPayload(profileId: Int): String? =
        store.getString(ProfileScopedKey.of(StorageKey, profileId))

    actual fun savePayload(profileId: Int, payload: String) {
        store.putString(ProfileScopedKey.of(StorageKey, profileId), payload)
    }

    actual fun removePayload(profileId: Int) {
        store.remove(ProfileScopedKey.of(StorageKey, profileId))
    }
}

private const val StorageKey = "library_watched_meta"
