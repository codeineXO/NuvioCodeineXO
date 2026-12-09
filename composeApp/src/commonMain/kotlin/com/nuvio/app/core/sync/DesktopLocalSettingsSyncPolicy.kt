package com.nuvio.app.core.sync

import com.nuvio.app.core.ui.PosterCardStyleUiState
import com.nuvio.app.core.ui.TitleDisplayMode
import com.nuvio.app.core.ui.WatchedTitlesMode
import com.nuvio.app.features.details.MetaEpisodeCardStyle
import com.nuvio.app.features.details.MetaScreenSettingsUiState
import com.nuvio.app.features.player.AnimeUpscalerMode
import com.nuvio.app.features.player.AnimeUpscalerOption
import com.nuvio.app.features.player.PlayerAutoHideMode
import com.nuvio.app.features.player.PlaybackBufferPreset
import com.nuvio.app.features.player.SeekPreviewSource
import com.nuvio.app.features.player.PlayerSettingsUiState
import com.nuvio.app.features.player.PlayerUiMode
import com.nuvio.app.features.player.SubtitleStyleState
import com.nuvio.app.features.player.SvpMotionOption
import com.nuvio.app.features.watchprogress.ContinueWatchingPreferencesUiState
import com.nuvio.app.isDesktop
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

// Fork-only poster fields stay per-machine: stock desktop clients would drop them when they push.
// Keys are the stored JSON names (heroKenBurnsEnabled is serialized as heroKenBurnsOptIn).
private val PosterLocalFields = setOf(
    "glowEnabled",
    "watchedTitlesMode",
    "titleDisplayMode",
    "hideYearEnabled",
    "heroKenBurnsOptIn",
    "showWatchedBadge",
    "showLibraryBadge",
)

// Unblur-on-hover toggles are per-machine too; keys are the stored JSON names.
private val MetaLocalFields = setOf("episodeCardStyle", "showMetadataInfo", "unblur_episodes_on_hover")
private val ContinueWatchingLocalFields = setOf("unblur_next_up_on_hover")

/** Filter the wire payload, not local storage: existing per-profile preferences need no migration. */
internal fun posterSettingsForSync(payload: String, desktop: Boolean = isDesktop): String =
    withoutLocalFields(payload, PosterLocalFields, desktop)

internal fun metaSettingsForSync(payload: String, desktop: Boolean = isDesktop): String =
    withoutLocalFields(payload, MetaLocalFields, desktop)

internal fun continueWatchingSettingsForSync(payload: String, desktop: Boolean = isDesktop): String =
    withoutLocalFields(payload, ContinueWatchingLocalFields, desktop)

internal fun restorePosterSettingsFromSync(
    remote: String,
    local: String?,
    desktop: Boolean = isDesktop,
): String = preservingLocalFields(remote, local, PosterLocalFields, desktop)

internal fun restoreMetaSettingsFromSync(
    remote: String,
    local: String?,
    desktop: Boolean = isDesktop,
): String = preservingLocalFields(remote, local, MetaLocalFields, desktop)

internal fun restoreContinueWatchingSettingsFromSync(
    remote: String,
    local: String?,
    desktop: Boolean = isDesktop,
): String = preservingLocalFields(remote, local, ContinueWatchingLocalFields, desktop)

private fun parsePayload(payload: String?): JsonObject? =
    payload?.takeIf { it.isNotBlank() }?.let {
        runCatching { Json.parseToJsonElement(it) as? JsonObject }.getOrNull()
    }

private fun withoutLocalFields(payload: String, keys: Set<String>, desktop: Boolean): String {
    if (!desktop) return payload
    val fields = parsePayload(payload) ?: return ""
    return JsonObject(fields.filterKeys { it !in keys }).toString()
}

private fun preservingLocalFields(remote: String, local: String?, keys: Set<String>, desktop: Boolean): String {
    if (!desktop) return remote
    val fields = parsePayload(remote).orEmpty().filterKeys { it !in keys }.toMutableMap()
    // Missing local values deliberately stay absent, so repository defaults apply.
    parsePayload(local)?.filterKeys { it in keys }?.let(fields::putAll)
    return if (fields.isEmpty()) "" else JsonObject(fields).toString()
}

/** State projections avoid reading disk before a repository's setter has persisted its new state. */
internal fun playerSettingsSyncState(state: PlayerSettingsUiState, desktop: Boolean = isDesktop): PlayerSettingsUiState =
    if (!desktop) state else state.copy(
        playerUiMode = PlayerUiMode.CODEINE_XO,
        animeUpscalerEnabled = false,
        animeUpscalerOption = AnimeUpscalerOption.OFF,
        animeUpscalerMode = AnimeUpscalerMode.FAST,
        svpMotionOption = SvpMotionOption.OFF,
        playbackBufferPreset = PlaybackBufferPreset.MEDIUM,
        nvidiaRtxSuperResolutionEnabled = false,
        nvidiaRtxHdrEnabled = false,
        showSeekbarWhileSeeking = true,
        showClockInPlayer = true,
        showRemainingTime = false,
        seekPreviewEnabled = true,
        seekPreviewWhileDragging = true,
        seekPreviewWhileHovering = true,
        seekPreviewWhileKeyboardSeeking = false,
        seekPreviewThumbnailCount = 5,
        seekPreviewSizePercent = 100,
        seekPreviewSource = SeekPreviewSource.THUMBFAST,
        seekrApiKey = "",
        eyeFilterEnabled = false,
        eyeFilterColor = "#000000",
        eyeFilterOpacity = 0.35f,
        grainFilterEnabled = false,
        playerAutoHideMode = PlayerAutoHideMode.Default,
        liveRewindBufferSeconds = com.nuvio.app.features.player.DefaultLiveRewindBufferSeconds,
        subtitleStyle = state.subtitleStyle.copy(
            fontName = SubtitleStyleState.DEFAULT.fontName,
            outlineEffect = SubtitleStyleState.DEFAULT.outlineEffect,
            textColor = SubtitleStyleState.DEFAULT.textColor,
            outlineColor = SubtitleStyleState.DEFAULT.outlineColor,
            outlineWidth = SubtitleStyleState.DEFAULT.outlineWidth,
        ),
    )

internal fun posterSettingsSyncState(state: PosterCardStyleUiState, desktop: Boolean = isDesktop): PosterCardStyleUiState =
    if (!desktop) state else state.copy(
        glowEnabled = true,
        watchedTitlesMode = WatchedTitlesMode.Off,
        titleDisplayMode = TitleDisplayMode.Logo,
        hideYearEnabled = false,
        heroKenBurnsEnabled = false,
        showWatchedBadge = true,
        showLibraryBadge = true,
    )

internal fun metaSettingsSyncState(state: MetaScreenSettingsUiState, desktop: Boolean = isDesktop): MetaScreenSettingsUiState =
    if (!desktop) state else state.copy(
        episodeCardStyle = MetaEpisodeCardStyle.Horizontal,
        showMetadataInfo = false,
        unblurEpisodesOnHover = false,
    )

internal fun continueWatchingSettingsSyncState(
    state: ContinueWatchingPreferencesUiState,
    desktop: Boolean = isDesktop,
): ContinueWatchingPreferencesUiState =
    if (!desktop) state else state.copy(unblurNextUpOnHover = false)
