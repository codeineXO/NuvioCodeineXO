package com.nuvio.app.features.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.features.player.ParallelConnectionCountRange
import com.nuvio.app.features.player.PlayerSettingsRepository
import nuvio.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

/** Desktop: parallel range connections for direct HTTP streams (toggle + per-stream connection count). */
@Composable
internal fun ParallelConnectionsSetting(isTablet: Boolean) {
    val settings by remember {
        PlayerSettingsRepository.ensureLoaded()
        PlayerSettingsRepository.uiState
    }.collectAsStateWithLifecycle()
    var showDialog by rememberSaveable { mutableStateOf(false) }
    SettingsSwitchRow(
        title = stringResource(Res.string.parallel_connections_title),
        description = stringResource(Res.string.parallel_connections_description),
        checked = settings.parallelConnectionsEnabled,
        isTablet = isTablet,
        onCheckedChange = PlayerSettingsRepository::setParallelConnectionsEnabled,
    )
    if (settings.parallelConnectionsEnabled) {
        SettingsGroupDivider(isTablet = isTablet)
        SettingsNavigationRow(
            title = stringResource(Res.string.parallel_connections_count_title),
            description = stringResource(Res.string.parallel_connections_count_value, settings.parallelConnectionCount),
            isTablet = isTablet,
            onClick = { showDialog = true },
        )
    }
    if (showDialog) {
        SettingsChoiceDialog(
            title = stringResource(Res.string.parallel_connections_count_title),
            options = ParallelConnectionCountOptions,
            selected = settings.parallelConnectionCount,
            label = { stringResource(Res.string.parallel_connections_count_value, it) },
            onSelect = {
                PlayerSettingsRepository.setParallelConnectionCount(it)
                showDialog = false
            },
            onDismiss = { showDialog = false },
        )
    }
}

private val ParallelConnectionCountOptions: List<Int> =
    listOf(2, 3, 4, 6, 8, 12, 16).filter { it in ParallelConnectionCountRange }
