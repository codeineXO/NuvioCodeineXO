package com.nuvio.app.features.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.features.player.LiveRewindBufferSecondsOptions
import com.nuvio.app.features.player.PlayerSettingsRepository
import nuvio.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

/** How far the desktop player can rewind a live stream behind its live edge. */
@Composable
internal fun LiveRewindBufferSetting(isTablet: Boolean) {
    val settings by remember {
        PlayerSettingsRepository.ensureLoaded()
        PlayerSettingsRepository.uiState
    }.collectAsStateWithLifecycle()
    var showDialog by rememberSaveable { mutableStateOf(false) }
    SettingsNavigationRow(
        title = stringResource(Res.string.live_rewind_buffer_title),
        description = liveRewindBufferLabel(settings.liveRewindBufferSeconds) + " · " +
            stringResource(Res.string.live_rewind_buffer_description),
        isTablet = isTablet,
        onClick = { showDialog = true },
    )
    if (showDialog) {
        SettingsChoiceDialog(
            title = stringResource(Res.string.live_rewind_buffer_title),
            options = LiveRewindBufferSecondsOptions,
            selected = settings.liveRewindBufferSeconds,
            label = { liveRewindBufferLabel(it) },
            onSelect = {
                PlayerSettingsRepository.setLiveRewindBufferSeconds(it)
                showDialog = false
            },
            onDismiss = { showDialog = false },
        )
    }
}

@Composable
private fun liveRewindBufferLabel(seconds: Int): String =
    if (seconds <= 0) {
        stringResource(Res.string.live_rewind_buffer_off)
    } else {
        stringResource(Res.string.live_rewind_buffer_seconds, seconds.toString())
    }
