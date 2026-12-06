package com.nuvio.app.features.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.core.ui.NuvioDropdownOption
import com.nuvio.app.core.ui.PosterCardStyleRepository
import com.nuvio.app.core.ui.WatchedTitlesMode
import nuvio.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

/** Show / Dim / Hide for watched titles on Home surfaces; stored per profile, never synced. */
@Composable
internal fun WatchedTitlesSettingsRow(isTablet: Boolean) {
    val posterCardStyle by remember {
        PosterCardStyleRepository.ensureLoaded()
        PosterCardStyleRepository.uiState
    }.collectAsStateWithLifecycle()
    val showLabel = stringResource(Res.string.layout_ratings_show)
    val dimLabel = stringResource(Res.string.settings_watched_titles_dim)
    val hideLabel = stringResource(Res.string.layout_ratings_hide)
    val options = remember(showLabel, dimLabel, hideLabel) {
        listOf(
            NuvioDropdownOption(WatchedTitlesMode.Off.name, showLabel),
            NuvioDropdownOption(WatchedTitlesMode.Dim.name, dimLabel),
            NuvioDropdownOption(WatchedTitlesMode.Hide.name, hideLabel),
        )
    }
    val selected = posterCardStyle.watchedTitlesMode
    SettingsDropdownRow(
        title = stringResource(Res.string.settings_watched_titles),
        description = stringResource(Res.string.settings_watched_titles_description),
        selectedKey = selected.name,
        selectedLabel = options.first { it.key == selected.name }.label,
        options = options,
        isTablet = isTablet,
        onSelected = { option ->
            WatchedTitlesMode.entries.firstOrNull { it.name == option.key }
                ?.let(PosterCardStyleRepository::setWatchedTitlesMode)
        },
    )
}
