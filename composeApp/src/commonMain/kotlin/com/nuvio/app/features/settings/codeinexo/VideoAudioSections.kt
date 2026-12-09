package com.nuvio.app.features.settings.codeinexo

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.features.player.AnimeUpscalerOption
import com.nuvio.app.features.player.MAX_VOLUME_PERCENT_OPTIONS
import com.nuvio.app.features.player.NightMode
import com.nuvio.app.features.player.PlayerSettingsRepository
import com.nuvio.app.features.player.VideoEnhancementsHardwareNote
import com.nuvio.app.features.settings.AnimeUpscalerModeDialog
import com.nuvio.app.features.settings.AnimeUpscalerOptionDialog
import com.nuvio.app.features.settings.HlsMaxResolutionSetting
import com.nuvio.app.features.settings.LiveRewindBufferSetting
import com.nuvio.app.features.settings.LocalWindowsMpvConfigRow
import com.nuvio.app.features.settings.ParallelConnectionsSetting
import com.nuvio.app.features.settings.SettingsChoiceDialog
import com.nuvio.app.features.settings.PlaybackBufferSetting
import com.nuvio.app.features.settings.SettingsGroup
import com.nuvio.app.features.settings.SettingsGroupDivider
import com.nuvio.app.features.settings.SettingsNavigationRow
import com.nuvio.app.features.settings.SettingsSection
import com.nuvio.app.features.settings.SvpMotionOptionDialog
import com.nuvio.app.features.settings.nightModeLabel
import com.nuvio.app.isWindows
import nuvio.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PlaybackEngineSection(isTablet: Boolean) {
    SettingsSection(title = stringResource(CodeineXOSection.PlaybackEngine.titleRes), isTablet = isTablet) {
        SettingsGroup(isTablet = isTablet) {
            PlaybackBufferSetting(isTablet)
            SettingsGroupDivider(isTablet = isTablet)
            HlsMaxResolutionSetting(isTablet)
            if (isWindows) {
                SettingsGroupDivider(isTablet = isTablet)
                ParallelConnectionsSetting(isTablet)
                SettingsGroupDivider(isTablet = isTablet)
                LiveRewindBufferSetting(isTablet)
            }
        }
    }
}

@Composable
internal fun VideoEnhancementsSection(isTablet: Boolean) {
    val playerSettings by remember {
        PlayerSettingsRepository.ensureLoaded()
        PlayerSettingsRepository.uiState
    }.collectAsStateWithLifecycle()
    var showAnimeUpscalerOptionDialog by rememberSaveable { mutableStateOf(false) }
    var showAnimeUpscalerModeDialog by rememberSaveable { mutableStateOf(false) }
    var showSvpMotionOptionDialog by rememberSaveable { mutableStateOf(false) }

    SettingsSection(title = stringResource(CodeineXOSection.Video.titleRes), isTablet = isTablet) {
        SettingsGroup(isTablet = isTablet) {
            VideoEnhancementsHardwareNote()
            SettingsNavigationRow(
                title = stringResource(Res.string.xo_anime_upscaler),
                description = playerSettings.animeUpscalerOption.label,
                isTablet = isTablet,
                onClick = { showAnimeUpscalerOptionDialog = true },
            )
            if (playerSettings.animeUpscalerOption != AnimeUpscalerOption.OFF) {
                SettingsGroupDivider(isTablet = isTablet)
                SettingsNavigationRow(
                    title = stringResource(Res.string.xo_upscaler_mode),
                    description = playerSettings.animeUpscalerMode.label,
                    isTablet = isTablet,
                    onClick = { showAnimeUpscalerModeDialog = true },
                )
            }
            SettingsGroupDivider(isTablet = isTablet)
            SettingsNavigationRow(
                title = stringResource(Res.string.xo_motion_interpolation),
                description = playerSettings.svpMotionOption.label,
                isTablet = isTablet,
                onClick = { showSvpMotionOptionDialog = true },
            )
            if (isWindows) {
                SettingsGroupDivider(isTablet = isTablet)
                LocalWindowsMpvConfigRow.current(isTablet, !playerSettings.externalPlayerEnabled)
            }
        }
    }

    if (showAnimeUpscalerOptionDialog) {
        AnimeUpscalerOptionDialog(
            selectedOption = playerSettings.animeUpscalerOption,
            onOptionSelected = { option ->
                PlayerSettingsRepository.setAnimeUpscalerOption(option)
                showAnimeUpscalerOptionDialog = false
            },
            onDismiss = { showAnimeUpscalerOptionDialog = false },
        )
    }
    if (showAnimeUpscalerModeDialog) {
        AnimeUpscalerModeDialog(
            selectedMode = playerSettings.animeUpscalerMode,
            onModeSelected = { mode ->
                PlayerSettingsRepository.setAnimeUpscalerMode(mode)
                showAnimeUpscalerModeDialog = false
            },
            onDismiss = { showAnimeUpscalerModeDialog = false },
        )
    }
    if (showSvpMotionOptionDialog) {
        SvpMotionOptionDialog(
            selectedOption = playerSettings.svpMotionOption,
            onOptionSelected = { option ->
                PlayerSettingsRepository.setSvpMotionOption(option)
                showSvpMotionOptionDialog = false
            },
            onDismiss = { showSvpMotionOptionDialog = false },
        )
    }
}

@Composable
internal fun AudioEnhancementSection(isTablet: Boolean) {
    val playerSettings by remember {
        PlayerSettingsRepository.ensureLoaded()
        PlayerSettingsRepository.uiState
    }.collectAsStateWithLifecycle()
    var showMaxVolumeDialog by remember { mutableStateOf(false) }
    var showNightModeDialog by remember { mutableStateOf(false) }

    SettingsSection(title = stringResource(CodeineXOSection.Audio.titleRes), isTablet = isTablet) {
        SettingsGroup(isTablet = isTablet) {
            SettingsNavigationRow(
                title = stringResource(Res.string.settings_playback_night_mode),
                description = stringResource(Res.string.settings_playback_audio_night_mode_desc),
                isTablet = isTablet,
                trailingContent = {
                    Text(
                        text = nightModeLabel(playerSettings.nightMode),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.nuvio.colors.textSecondary,
                    )
                },
                onClick = { showNightModeDialog = true },
            )
            SettingsGroupDivider(isTablet = isTablet)
            SettingsNavigationRow(
                title = stringResource(Res.string.settings_playback_max_volume),
                description = stringResource(Res.string.settings_playback_max_volume_description),
                isTablet = isTablet,
                trailingContent = {
                    Text(
                        text = "${playerSettings.maxVolumePercent}%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.nuvio.colors.textSecondary,
                    )
                },
                onClick = { showMaxVolumeDialog = true },
            )
        }
    }

    if (showMaxVolumeDialog) {
        SettingsChoiceDialog(
            title = stringResource(Res.string.settings_playback_max_volume),
            options = MAX_VOLUME_PERCENT_OPTIONS,
            selected = playerSettings.maxVolumePercent,
            label = { "$it%" },
            onSelect = {
                PlayerSettingsRepository.setMaxVolumePercent(it)
                showMaxVolumeDialog = false
            },
            onDismiss = { showMaxVolumeDialog = false },
        )
    }

    if (showNightModeDialog) {
        SettingsChoiceDialog(
            title = stringResource(Res.string.settings_playback_night_mode),
            options = NightMode.entries,
            selected = playerSettings.nightMode,
            label = { nightModeLabel(it) },
            description = {
                when (it) {
                    NightMode.OFF -> null
                    NightMode.LIGHT -> stringResource(Res.string.settings_playback_night_mode_light_desc)
                    NightMode.MEDIUM -> stringResource(Res.string.settings_playback_night_mode_medium_desc)
                    NightMode.STRONG -> stringResource(Res.string.settings_playback_night_mode_strong_desc)
                }
            },
            onSelect = {
                PlayerSettingsRepository.setNightMode(it)
                showNightModeDialog = false
            },
            onDismiss = { showNightModeDialog = false },
        )
    }
}
