package com.nuvio.app.core.ui

import com.nuvio.app.AppScreenTab
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal object AppPresenceState {
    private val _playerSnapshot = MutableStateFlow<PresenceSnapshot.Player?>(null)
    private val _navigationSnapshot = MutableStateFlow<PresenceSnapshot?>(null)
    private val _current = MutableStateFlow<PresenceSnapshot?>(null)
    val current: StateFlow<PresenceSnapshot?> = _current.asStateFlow()

    /**
     * The player session allowed to publish. A player keeps reporting for a moment after it is closed
     * (exit animation, a live stream's reconnect); without this, that late report would bring the
     * closed player back and leave it showing until the next playback.
     */
    private var activePlayer: Any? = null

    fun openPlayer(owner: Any) {
        activePlayer = owner
    }

    fun publish(snapshot: PresenceSnapshot?) {
        // Player snapshots go through publishPlayer, which checks the player is still open.
        if (snapshot is PresenceSnapshot.Player) return
        _navigationSnapshot.value = snapshot
        _current.value = _playerSnapshot.value ?: _navigationSnapshot.value
    }

    /** Publishes [snapshot] only while [owner] is the open player; reports from a closed one are dropped. */
    fun publishPlayer(owner: Any, snapshot: PresenceSnapshot.Player) {
        if (activePlayer !== owner) return
        _playerSnapshot.value = snapshot
        _current.value = snapshot
    }

    /** Closes whichever player is open. */
    fun clearPlayer() {
        activePlayer = null
        _playerSnapshot.value = null
        _current.value = _navigationSnapshot.value
    }

    /** Closes [owner]'s session; a newer player that already took over is left alone. */
    fun clearPlayer(owner: Any) {
        if (activePlayer === owner) clearPlayer()
    }

    fun reset() {
        activePlayer = null
        _playerSnapshot.value = null
        _navigationSnapshot.value = null
        _current.value = null
    }
}

internal sealed interface PresenceSnapshot {
    data class Tab(val tab: AppScreenTab) : PresenceSnapshot

    data class Details(
        val title: String,
        val posterUrl: String? = null,
        val imdbId: String? = null,
    ) : PresenceSnapshot

    data class StreamSelection(
        val title: String,
        val posterUrl: String? = null,
        val episodeLabel: String? = null,
        val imdbId: String? = null,
    ) : PresenceSnapshot

    data class Player(
        val title: String,
        val episodeLabel: String?,
        val posterUrl: String?,
        val episodeThumbnailUrl: String? = null,
        val isPlaying: Boolean,
        /** Playback position; for live, the time watched since this playback began. */
        val positionMs: Long,
        val durationMs: Long,
        val imdbId: String? = null,
        val episodeImdbId: String? = null,
        val seasonNumber: Int? = null,
        val episodeNumber: Int? = null,
        val isSeries: Boolean = false,
        /** Live TV: no progress bar, just the time watched. */
        val isLive: Boolean = false,
    ) : PresenceSnapshot
}
