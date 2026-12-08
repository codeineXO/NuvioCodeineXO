package com.nuvio.app.features.player

/**
 * Desktop player chrome auto-hide. [EDGES_ONLY] reveals the chrome only while the cursor is over the
 * top or bottom bar; app-driven reveals (pause, source switch) still fade after [delayMs].
 * PiP and the mini player ignore this and keep the built-in timing.
 */
enum class PlayerAutoHideMode(val storageKey: String, val delayMs: Int) {
    EDGES_ONLY("edges", 2000),
    SECONDS_1("1000", 1000),
    SECONDS_2("2000", 2000),
    SECONDS_3("3000", 3000),
    SECONDS_4("4000", 4000),
    SECONDS_5("5000", 5000);

    companion object {
        val Default = SECONDS_2

        fun fromStorageKey(key: String?): PlayerAutoHideMode =
            entries.firstOrNull { it.storageKey == key } ?: Default
    }
}
