package com.nuvio.app.features.settings

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.features.anime.AnimeFillerSettingsRepository
import nuvio.composeapp.generated.resources.compose_settings_page_debrid
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.compose_settings_page_mdblist_ratings
import nuvio.composeapp.generated.resources.compose_settings_page_tmdb_enrichment
import nuvio.composeapp.generated.resources.settings_integrations_mdblist_description
import nuvio.composeapp.generated.resources.settings_integrations_debrid_description
import nuvio.composeapp.generated.resources.settings_integrations_section_title
import nuvio.composeapp.generated.resources.settings_integrations_tmdb_description
import nuvio.composeapp.generated.resources.compose_settings_page_usenet
import nuvio.composeapp.generated.resources.settings_integrations_usenet_description
import com.nuvio.app.features.usenet.UsenetRepository
import org.jetbrains.compose.resources.stringResource

internal fun LazyListScope.integrationsContent(
    isTablet: Boolean,
    onTmdbClick: () -> Unit,
    onMdbListClick: () -> Unit,
    onDebridClick: () -> Unit,
    onUsenetClick: () -> Unit,
) {
    item {
        val animeFillerEnabled by remember {
            AnimeFillerSettingsRepository.ensureLoaded()
            AnimeFillerSettingsRepository.enabled
        }.collectAsStateWithLifecycle()
        val animeHideFillers by remember {
            AnimeFillerSettingsRepository.ensureLoaded()
            AnimeFillerSettingsRepository.hideFillers
        }.collectAsStateWithLifecycle()

        SettingsSection(
            title = stringResource(Res.string.settings_integrations_section_title),
            isTablet = isTablet,
        ) {
            SettingsGroup(isTablet = isTablet) {
                SettingsNavigationRow(
                    title = stringResource(Res.string.compose_settings_page_tmdb_enrichment),
                    description = stringResource(Res.string.settings_integrations_tmdb_description),
                    iconPainter = integrationLogoPainter(IntegrationLogo.Tmdb),
                    isTablet = isTablet,
                    onClick = onTmdbClick,
                )
                SettingsGroupDivider(isTablet = isTablet)
                SettingsNavigationRow(
                    title = stringResource(Res.string.compose_settings_page_mdblist_ratings),
                    description = stringResource(Res.string.settings_integrations_mdblist_description),
                    iconPainter = integrationLogoPainter(IntegrationLogo.MdbList),
                    isTablet = isTablet,
                    onClick = onMdbListClick,
                )
                SettingsGroupDivider(isTablet = isTablet)
                SettingsNavigationRow(
                    title = stringResource(Res.string.compose_settings_page_debrid),
                    description = stringResource(Res.string.settings_integrations_debrid_description),
                    isTablet = isTablet,
                    onClick = onDebridClick,
                )
                // Directly after Debrid, where NuvioTV lists it.
                if (UsenetRepository.isSupported) {
                    SettingsGroupDivider(isTablet = isTablet)
                    SettingsNavigationRow(
                        title = stringResource(Res.string.compose_settings_page_usenet),
                        description = stringResource(Res.string.settings_integrations_usenet_description),
                        isTablet = isTablet,
                        onClick = onUsenetClick,
                    )
                }
                SettingsGroupDivider(isTablet = isTablet)
                SettingsSwitchRow(
                    title = "Anime Filler Detection",
                    description = "Identify and mark filler episodes across catalog and metadata addons",
                    checked = animeFillerEnabled,
                    isTablet = isTablet,
                    onCheckedChange = AnimeFillerSettingsRepository::setEnabled,
                )
                if (animeFillerEnabled) {
                    SettingsSwitchRow(
                        title = "Hide Anime Filler Episodes",
                        description = "Hide filler episodes from episode lists and skip them during playback (mixed episodes are kept)",
                        checked = animeHideFillers,
                        isTablet = isTablet,
                        onCheckedChange = AnimeFillerSettingsRepository::setHideFillers,
                    )
                }
            }
        }
    }
}
