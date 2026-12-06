package com.nuvio.app.features.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.core.ui.WatchedTitlesMode
import com.nuvio.app.core.ui.rememberPosterCardStyleUiState
import com.nuvio.app.features.watched.WatchedRepository
import com.nuvio.app.features.watching.application.WatchingState

/** The watched-titles setting plus the watched state it needs, for Home and the screens opened from it. */
internal data class WatchedTitlesFilter(
    val mode: WatchedTitlesMode,
    val watchedKeys: Set<String>,
    val fullyWatchedSeriesKeys: Set<String>,
) {
    val hides: Boolean get() = mode == WatchedTitlesMode.Hide
    val dims: Boolean get() = mode == WatchedTitlesMode.Dim

    fun isWatched(item: MetaPreview): Boolean =
        WatchingState.isPosterWatched(watchedKeys, item, fullyWatchedSeriesKeys)

    /** [items] without watched titles in Hide mode; the same list otherwise or when nothing is watched. */
    fun visible(items: List<MetaPreview>): List<MetaPreview> {
        if (!hides || items.none(::isWatched)) return items
        return items.filterNot(::isWatched)
    }

    /** Sections and hero without watched titles in Hide mode; rows left empty are dropped. */
    fun visible(state: HomeUiState): HomeUiState {
        if (!hides) return state
        return state.copy(
            heroItems = visible(state.heroItems),
            sections = state.sections.mapNotNull { section ->
                val items = visible(section.items)
                when {
                    items.isEmpty() -> null
                    items === section.items -> section
                    else -> section.copy(items = items)
                }
            },
        )
    }

    companion object {
        val Off = WatchedTitlesFilter(WatchedTitlesMode.Off, emptySet(), emptySet())
    }
}

@Composable
internal fun rememberWatchedTitlesFilter(): WatchedTitlesFilter {
    val mode = rememberPosterCardStyleUiState().watchedTitlesMode
    val watchedUiState by WatchedRepository.uiState.collectAsStateWithLifecycle()
    val fullyWatchedSeriesKeys by WatchedRepository.fullyWatchedSeriesKeys.collectAsStateWithLifecycle()
    return remember(mode, watchedUiState.watchedKeys, fullyWatchedSeriesKeys) {
        if (mode == WatchedTitlesMode.Off) {
            WatchedTitlesFilter.Off
        } else {
            WatchedTitlesFilter(mode, watchedUiState.watchedKeys, fullyWatchedSeriesKeys)
        }
    }
}
