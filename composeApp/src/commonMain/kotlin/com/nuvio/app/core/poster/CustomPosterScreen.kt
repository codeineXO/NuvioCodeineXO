package com.nuvio.app.core.poster

enum class CustomPosterScreen(val key: String) {
    /** Home catalog rows */
    HOME("home"),
    /** Continue Watching and Upcoming sections */
    CONTINUE_WATCHING("continue_watching"),
    /** Collection / folder detail screens */
    COLLECTIONS("collections"),
    /** Library screen */
    LIBRARY("library"),
    /** Search results */
    SEARCH("search"),
    /** Detail screen (recommendations, collection items, person credits) */
    DETAILS("details");

    companion object {
        /** All screens enabled — the default state. */
        val ALL: Set<CustomPosterScreen> = entries.toSet()

        /** Sync marker for "every screen disabled"; a blank sync value means "never set". */
        private const val SYNC_NONE = "none"

        /** Deserialize from stored key strings. Returns [ALL] only when nothing was stored. */
        fun fromKeys(keys: Set<String>?): Set<CustomPosterScreen> {
            if (keys == null) return ALL
            return keys.mapNotNull { key -> entries.find { it.key == key } }.toSet()
        }

        /** Serialize to storable key strings. */
        fun toKeys(screens: Set<CustomPosterScreen>): Set<String> =
            screens.map { it.key }.toSet()

        /** Encode stored keys for the sync blob: blank = unset, [SYNC_NONE] = empty set. */
        fun toSyncValue(keys: Set<String>?): String = when {
            keys == null -> ""
            keys.isEmpty() -> SYNC_NONE
            else -> keys.sorted().joinToString(",")
        }

        /** Decode a sync blob value back to stored keys (null = unset). */
        fun fromSyncValue(value: String): Set<String>? {
            val trimmed = value.trim()
            return when {
                trimmed.isBlank() -> null
                trimmed == SYNC_NONE -> emptySet()
                else -> trimmed.split(",").map(String::trim).filter(String::isNotEmpty).toSet()
            }
        }
    }
}
