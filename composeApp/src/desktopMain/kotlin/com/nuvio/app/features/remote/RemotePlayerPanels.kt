package com.nuvio.app.features.remote

import com.nuvio.app.features.player.AnimeUpscalerMode
import com.nuvio.app.features.player.AudioTrack
import com.nuvio.app.features.player.PlayerControlFilterItem
import com.nuvio.app.features.player.PlayerControlSourceItem
import com.nuvio.app.features.player.PlayerControlsState
import com.nuvio.app.features.player.PlayerSettingsRepository
import com.nuvio.app.features.player.SubtitleColorSwatches
import com.nuvio.app.features.player.SubtitleOutlineColorSwatches
import com.nuvio.app.features.player.SubtitleOutlineEffect
import com.nuvio.app.features.player.backgroundBoxColor
import com.nuvio.app.features.player.desktop.HlsQualityControls
import com.nuvio.app.features.player.toStorageHexString
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.add
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/**
 * The data behind the player's bar and panels, for the phone to draw the same panels. Only what those panels show:
 * the controls state also holds things like API keys, which never leave the PC.
 */
internal object RemotePlayerPanels {
    /** `{"k":"player","active":false}`, or the player's bar and panels while it is open. */
    fun message(
        state: PlayerControlsState?,
        audioTracks: List<AudioTrack>,
        quality: HlsQualityControls? = null,
    ): String = buildJsonObject {
        put("k", "player")
        put("active", state != null)
        if (state == null) return@buildJsonObject
        put("title", state.title)
        // The artwork, logo and synopsis the player shows on its loading screen and pause overlay.
        put("artwork", state.openingArtwork.orEmpty())
        put("logo", (state.pauseOverlayLogo ?: state.openingLogo).orEmpty())
        put("episodeInfo", state.pauseOverlayEpisodeInfo)
        put("episodeTitle", state.pauseOverlayEpisodeTitle)
        put("description", state.pauseOverlayDescription)
        put("playing", state.isPlaying)
        put("volume", state.volumeLevel ?: 1f)
        put("speed", state.playbackSpeedLabel)
        put("aspect", state.resizeModeLabel)
        put("eyeFilter", state.eyeFilterEnabled)
        put("eyeFilterColor", state.eyeFilterColor)
        put("eyeFilterOpacity", state.eyeFilterOpacity)
        put("frostedFilter", PlayerSettingsRepository.uiState.value.grainFilterEnabled)
        put("nextEpisodePlayable", state.nextEpisodePlayable)
        put("closeModalsToken", state.closeModalsToken)
        // The PC's "Playback error" screen, when a source failed and no fallback is left.
        if (state.playbackErrorMessage.isNotBlank()) {
            putJsonObject("error") {
                put("title", state.playbackErrorTitle)
                put("message", state.playbackErrorMessage)
                put("actionLabel", state.playbackErrorActionLabel)
            }
        }
        if (state.showP2pConsent) {
            putJsonObject("p2pConsent") {
                put("title", state.p2pConsentTitle)
                put("body", state.p2pConsentBody)
                put("enableLabel", state.p2pConsentEnableLabel)
                put("cancelLabel", state.p2pConsentCancelLabel)
            }
        }
        if (state.skipPromptVisible) {
            putJsonObject("skipSegment") {
                put("label", state.skipPromptLabel)
                put("targetMs", state.skipPromptEndMs)
            }
        }
        sources(state)
        episodes(state)
        subtitles(state)
        audio(state, audioTracks)
        enhancements(state)
        if (quality != null && quality.options.size > 1) {
            putJsonObject("quality") {
                put("title", quality.title)
                put("selected", quality.selectedIndex)
                put("switching", quality.switching)
                putJsonArray("options") {
                    quality.options.forEach { addJsonObject { put("variantIndex", it.variantIndex); put("label", it.label) } }
                }
            }
        }
        putJsonArray("chapters") {
            state.chapterControls.chapters.forEach { addJsonObject { put("title", it.title); put("startMs", it.startMs) } }
        }
    }.toString()

    private fun JsonObjectBuilder.sources(state: PlayerControlsState) = putJsonObject("sources") {
        put("loading", state.sourceIsLoading)
        sourceFilters(state.sourceFilters)
        sourceItems(state.sourceItems)
    }

    private fun JsonObjectBuilder.episodes(state: PlayerControlsState) = putJsonObject("episodes") {
        put("available", state.showEpisodes)
        put("blurUnwatched", state.blurUnwatchedEpisodes)
        putJsonArray("seasons") {
            state.episodeSeasons.forEach { season ->
                addJsonObject {
                    put("number", season.season)
                    put("label", season.label)
                    put("current", season.isSelected)
                }
            }
        }
        putJsonArray("items") {
            state.episodeItems.forEach { episode ->
                addJsonObject {
                    put("index", episode.index)
                    put("season", episode.season)
                    put("code", episode.code)
                    put("title", episode.title)
                    put("image", episode.thumbnail)
                    put("overview", episode.overview)
                    put("released", episode.released)
                    put("rating", episode.rating)
                    put("current", episode.isCurrent)
                    put("watched", episode.isWatched)
                    if (episode.isMixed) put("fillerLabel", "Mixed")
                    else if (episode.isFiller) put("fillerLabel", "Filler")
                }
            }
        }
        if (state.episodeStreamsVisible) {
            putJsonObject("streams") {
                put("title", state.selectedEpisodeLabel)
                put("loading", state.episodeStreamsIsLoading)
                sourceFilters(state.episodeStreamFilters)
                sourceItems(state.episodeStreamItems)
            }
        }
    }

    private fun JsonObjectBuilder.sourceFilters(filters: List<PlayerControlFilterItem>) = putJsonArray("filters") {
        filters.forEach { filter ->
            addJsonObject {
                put("id", filter.id)
                put("label", filter.label)
                put("loading", filter.isLoading)
            }
        }
    }

    private fun JsonObjectBuilder.sourceItems(items: List<PlayerControlSourceItem>) = putJsonArray("items") {
        items.forEach { item ->
            addJsonObject {
                put("index", item.index)
                put("filterId", item.filterId)
                put("label", item.label)
                put("subtitle", item.subtitle)
                put("current", item.isCurrent)
                put("enabled", item.isEnabled)
                put("size", item.formattedSize)
                putJsonArray("badges") { item.badges.filter { it.imageURL.isNotBlank() }.forEach { add(it.imageURL) } }
            }
        }
    }

    private fun JsonObjectBuilder.subtitles(state: PlayerControlsState) = putJsonObject("subtitles") {
        val slots = state.subtitleAppearance.slots
        if (slots.supported) {
            putJsonObject("slots") {
                put("secondarySelected", slots.secondarySelected)
                put("primaryLabel", slots.primaryLabel)
                put("secondaryLabel", slots.secondaryLabel)
            }
        }
        put("language", state.selectedSubtitleLanguageKey)
        put("selected", state.selectedSubtitleOptionId)
        putJsonArray("languages") {
            state.subtitleLanguageItems.forEach {
                addJsonObject { put("key", it.key); put("label", it.label); put("count", it.count) }
            }
        }
        customization(state)
        putJsonArray("options") {
            state.subtitleOptionItems.forEach {
                addJsonObject {
                    put("id", it.id)
                    put("language", it.languageKey)
                    put("kind", it.kind)
                    put("index", it.index)
                    put("source", it.sourceLabel)
                    put("title", it.title)
                    put("metadata", it.metadata)
                    put("selected", it.isSelected)
                }
            }
        }
    }

    /** The Subtitles panel's Customization tab. Colors are `#AARRGGBB`, like the player sends them. */
    private fun JsonObjectBuilder.customization(state: PlayerControlsState) = putJsonObject("style") {
        val style = state.subtitleStyle
        val boxed = style.outlineEffect == SubtitleOutlineEffect.BACKGROUND_BOX
        put("delayMs", state.subtitleDelayMs)
        put("custom", state.customSubtitleStylingEnabled)
        put("fontSize", style.fontSizeSp)
        put("bottomOffset", style.bottomOffset)
        put("font", state.fontPicker.items.firstOrNull { it.id == style.importedFontId }?.label ?: style.fontName)
        put("bold", style.bold)
        put("textColor", style.textColor.toStorageHexString())
        put("effect", style.outlineEffect.id)
        put("effectLabel", style.outlineEffect.label)
        put("effectColor", (if (boxed) style.backgroundBoxColor else style.outlineColor).toStorageHexString())
        put("outlineWidth", style.outlineWidth)
        putJsonArray("textSwatches") { SubtitleColorSwatches.forEach { add(it.toStorageHexString()) } }
        putJsonArray("outlineSwatches") { SubtitleOutlineColorSwatches.forEach { add(it.toStorageHexString()) } }
        putJsonObject("autoSync") {
            put("enabled", state.hasSelectedAddonSubtitle)
            put("loading", state.subtitleAutoSyncIsLoading)
            put("error", state.subtitleAutoSyncErrorMessage)
            putJsonArray("cues") {
                state.subtitleAutoSyncCues.forEach {
                    addJsonObject { put("index", it.index); put("time", it.timeLabel); put("text", it.text) }
                }
            }
        }
    }

    private fun JsonObjectBuilder.audio(state: PlayerControlsState, tracks: List<AudioTrack>) = putJsonObject("audio") {
        put("nightMode", state.audioNightMode)
        putJsonArray("nightModeLabels") { state.audioNightModeLabels.forEach { add(it) } }
        putJsonArray("tracks") {
            tracks.forEach {
                addJsonObject {
                    put("id", it.id.toIntOrNull() ?: -1)
                    put("index", it.index)
                    put("label", it.label)
                    put("language", it.language)
                    put("selected", it.isSelected)
                }
            }
        }
    }

    private fun JsonObjectBuilder.enhancements(state: PlayerControlsState) = putJsonObject("enhancements") {
        put("upscaler", state.animeUpscalerOption.storageKey)
        put("mode", state.animeUpscalerModeIndex)
        putJsonArray("modes") {
            AnimeUpscalerMode.entries.forEach {
                addJsonObject { put("index", it.index); put("label", it.label); put("description", it.description) }
            }
        }
        put("svp", state.svpMode)
        put("svpAvailable", state.svpAvailable)
        put("content", state.mediaContentType.name.lowercase())
    }
}
