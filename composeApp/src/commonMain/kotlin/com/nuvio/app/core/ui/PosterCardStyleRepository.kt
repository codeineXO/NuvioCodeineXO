package com.nuvio.app.core.ui

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.math.roundToInt

internal const val DefaultPosterCardWidthDp = 126
internal const val DefaultPosterCardHeightDp = 189
internal const val DefaultPosterCardCornerRadiusDp = 12
internal const val DefaultHoverPreviewOpenDelayMillis = 2_000
internal const val MinHoverPreviewOpenDelayMillis = 500
internal const val MaxHoverPreviewOpenDelayMillis = 5_000
internal const val HoverPreviewOpenDelayStepMillis = 500
internal const val DefaultHoverPreviewTrailerStartSeconds = 0
internal const val MinHoverPreviewTrailerStartSeconds = 0
internal const val MaxHoverPreviewTrailerStartSeconds = 5
internal const val HoverPreviewTrailerStartStepSeconds = 1
internal const val DefaultTrailerVolume = 1f
internal const val DefaultPersistentHeroTrailerDelaySeconds = 2
internal const val MinPersistentHeroTrailerDelaySeconds = 2
internal const val MaxPersistentHeroTrailerDelaySeconds = 7
internal const val PersistentHeroTrailerDelayStepSeconds = 1

/** Whether titles show as their logo artwork or as plain text. */
enum class TitleDisplayMode {
    Logo,
    Text,
}

/** How Home surfaces treat titles the profile has watched. */
enum class WatchedTitlesMode {
    Off,
    Dim,
    Hide,
}

/** How animated GIF / WebP posters and episode thumbnails play on desktop. */
enum class AnimatedArtworkMode {
    Always,
    OnHover,
    Off,
}

fun AnimatedArtworkMode.toDesktopAnimation(): NuvioDesktopAnimation = when (this) {
    AnimatedArtworkMode.Always -> NuvioDesktopAnimation.Always
    AnimatedArtworkMode.OnHover -> NuvioDesktopAnimation.OnHover
    AnimatedArtworkMode.Off -> NuvioDesktopAnimation.Off
}

@Serializable
private data class StoredPosterCardStylePreferences(
    val glowEnabled: Boolean = true,
    val widthDp: Int = DefaultPosterCardWidthDp,
    val heightDp: Int = DefaultPosterCardHeightDp,
    val cornerRadiusDp: Int = DefaultPosterCardCornerRadiusDp,
    val catalogLandscapeModeEnabled: Boolean = false,
    val hideLabelsEnabled: Boolean = false,
    val hideYearEnabled: Boolean = false,
    val hoverPreviewEnabled: Boolean = true,
    val hoverPreviewOpenDelayMillis: Int = DefaultHoverPreviewOpenDelayMillis,
    val hoverPreviewTrailerEnabled: Boolean = false,
    val hoverPreviewTrailerSoundEnabled: Boolean = false,
    val hoverPreviewTrailerStartSeconds: Int = DefaultHoverPreviewTrailerStartSeconds,
    val homeHeroTrailerEnabled: Boolean = false,
    val persistentHeroTrailerDelaySeconds: Int = DefaultPersistentHeroTrailerDelaySeconds,
    val trailerVolume: Float = DefaultTrailerVolume,
    val alwaysShowLandscapeClearlogo: Boolean = false,
    val animatedArtworkMode: String = AnimatedArtworkMode.Always.name,
    val titleDisplayMode: String = TitleDisplayMode.Logo.name,
    @SerialName("heroKenBurnsOptIn")
    val heroKenBurnsEnabled: Boolean = false,
    val watchedTitlesMode: String = WatchedTitlesMode.Off.name,
    val showWatchedBadge: Boolean = true,
    val showLibraryBadge: Boolean = true,
)

data class PosterCardStyleUiState(
    val glowEnabled: Boolean = true,
    val widthDp: Int = DefaultPosterCardWidthDp,
    val heightDp: Int = DefaultPosterCardHeightDp,
    val cornerRadiusDp: Int = DefaultPosterCardCornerRadiusDp,
    val catalogLandscapeModeEnabled: Boolean = false,
    val hideLabelsEnabled: Boolean = false,
    val hideYearEnabled: Boolean = false,
    val hoverPreviewEnabled: Boolean = true,
    val hoverPreviewOpenDelayMillis: Int = DefaultHoverPreviewOpenDelayMillis,
    val hoverPreviewTrailerEnabled: Boolean = false,
    val hoverPreviewTrailerSoundEnabled: Boolean = false,
    val hoverPreviewTrailerStartSeconds: Int = DefaultHoverPreviewTrailerStartSeconds,
    val homeHeroTrailerEnabled: Boolean = false,
    val persistentHeroTrailerDelaySeconds: Int = DefaultPersistentHeroTrailerDelaySeconds,
    val trailerVolume: Float = DefaultTrailerVolume,
    val alwaysShowLandscapeClearlogo: Boolean = false,
    val animatedArtworkMode: AnimatedArtworkMode = AnimatedArtworkMode.Always,
    val titleDisplayMode: TitleDisplayMode = TitleDisplayMode.Logo,
    val heroKenBurnsEnabled: Boolean = false,
    val watchedTitlesMode: WatchedTitlesMode = WatchedTitlesMode.Off,
    val showWatchedBadge: Boolean = true,
    val showLibraryBadge: Boolean = true,
)

object PosterCardStyleRepository {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val _uiState = MutableStateFlow(PosterCardStyleUiState())
    val uiState: StateFlow<PosterCardStyleUiState> = _uiState.asStateFlow()

    private var hasLoaded = false

    fun ensureLoaded() {
        if (hasLoaded) return
        loadFromDisk()
    }

    fun onProfileChanged() {
        loadFromDisk()
    }

    fun clearLocalState() {
        hasLoaded = false
        _uiState.value = PosterCardStyleUiState()
    }

    fun setWidthDp(widthDp: Int) {
        ensureLoaded()
        val nextWidth = widthDp
        val nextHeight = (nextWidth * 3) / 2
        if (_uiState.value.widthDp == nextWidth && _uiState.value.heightDp == nextHeight) return
        _uiState.value = _uiState.value.copy(
            widthDp = nextWidth,
            heightDp = nextHeight,
        )
        persist()
    }

    fun setCornerRadiusDp(cornerRadiusDp: Int) {
        ensureLoaded()
        if (_uiState.value.cornerRadiusDp == cornerRadiusDp) return
        _uiState.value = _uiState.value.copy(cornerRadiusDp = cornerRadiusDp)
        persist()
    }

    fun setCatalogLandscapeModeEnabled(enabled: Boolean) {
        ensureLoaded()
        if (_uiState.value.catalogLandscapeModeEnabled == enabled) return
        _uiState.value = _uiState.value.copy(catalogLandscapeModeEnabled = enabled)
        persist()
    }

    fun setHideLabelsEnabled(enabled: Boolean) {
        ensureLoaded()
        if (_uiState.value.hideLabelsEnabled == enabled) return
        _uiState.value = _uiState.value.copy(hideLabelsEnabled = enabled)
        persist()
    }

    fun setHideYearEnabled(enabled: Boolean) {
        ensureLoaded()
        if (_uiState.value.hideYearEnabled == enabled) return
        _uiState.value = _uiState.value.copy(hideYearEnabled = enabled)
        persist()
    }

    fun setGlowEnabled(enabled: Boolean) {
        ensureLoaded()
        if (_uiState.value.glowEnabled == enabled) return
        _uiState.value = _uiState.value.copy(glowEnabled = enabled)
        persist()
    }

    fun setHoverPreviewEnabled(enabled: Boolean) {
        ensureLoaded()
        if (_uiState.value.hoverPreviewEnabled == enabled) return
        _uiState.value = _uiState.value.copy(hoverPreviewEnabled = enabled)
        persist()
    }

    fun setHoverPreviewOpenDelayMillis(delayMillis: Int) {
        ensureLoaded()
        val normalizedDelay = normalizeHoverPreviewOpenDelayMillis(delayMillis)
        if (_uiState.value.hoverPreviewOpenDelayMillis == normalizedDelay) return
        _uiState.value = _uiState.value.copy(hoverPreviewOpenDelayMillis = normalizedDelay)
        persist()
    }

    fun setHoverPreviewTrailerEnabled(enabled: Boolean) {
        ensureLoaded()
        if (_uiState.value.hoverPreviewTrailerEnabled == enabled) return
        _uiState.value = _uiState.value.copy(hoverPreviewTrailerEnabled = enabled)
        persist()
    }

    fun setHomeHeroTrailerEnabled(enabled: Boolean) {
        ensureLoaded()
        if (_uiState.value.homeHeroTrailerEnabled == enabled) return
        _uiState.value = _uiState.value.copy(homeHeroTrailerEnabled = enabled)
        persist()
    }

    fun setPersistentHeroTrailerDelaySeconds(seconds: Int) {
        ensureLoaded()
        val normalized = normalizePersistentHeroTrailerDelaySeconds(seconds)
        if (_uiState.value.persistentHeroTrailerDelaySeconds == normalized) return
        _uiState.value = _uiState.value.copy(persistentHeroTrailerDelaySeconds = normalized)
        persist()
    }

    fun setHoverPreviewTrailerSoundEnabled(enabled: Boolean) {
        ensureLoaded()
        if (_uiState.value.hoverPreviewTrailerSoundEnabled == enabled) return
        _uiState.value = _uiState.value.copy(hoverPreviewTrailerSoundEnabled = enabled)
        persist()
    }

    /** Trailer volume (0..1) shared by every trailer surface; drags update memory and persist once on release. */
    fun setTrailerVolume(volume: Float, persist: Boolean = true) {
        ensureLoaded()
        val normalized = volume.coerceIn(0f, 1f)
        if (_uiState.value.trailerVolume != normalized) {
            _uiState.value = _uiState.value.copy(trailerVolume = normalized)
        }
        if (persist) persist()
    }

    fun setHoverPreviewTrailerStartSeconds(startSeconds: Int) {
        ensureLoaded()
        val normalizedStartSeconds = normalizeHoverPreviewTrailerStartSeconds(startSeconds)
        if (_uiState.value.hoverPreviewTrailerStartSeconds == normalizedStartSeconds) return
        _uiState.value = _uiState.value.copy(
            hoverPreviewTrailerStartSeconds = normalizedStartSeconds,
        )
        persist()
    }

    fun setAlwaysShowLandscapeClearlogo(enabled: Boolean) {
        ensureLoaded()
        if (_uiState.value.alwaysShowLandscapeClearlogo == enabled) return
        _uiState.value = _uiState.value.copy(alwaysShowLandscapeClearlogo = enabled)
        persist()
    }

    fun setAnimatedArtworkMode(mode: AnimatedArtworkMode) {
        ensureLoaded()
        if (_uiState.value.animatedArtworkMode == mode) return
        _uiState.value = _uiState.value.copy(animatedArtworkMode = mode)
        persist()
    }

    fun setTitleDisplayMode(mode: TitleDisplayMode) {
        ensureLoaded()
        if (_uiState.value.titleDisplayMode == mode) return
        _uiState.value = _uiState.value.copy(titleDisplayMode = mode)
        persist()
    }

    fun setHeroKenBurnsEnabled(enabled: Boolean) {
        ensureLoaded()
        if (_uiState.value.heroKenBurnsEnabled == enabled) return
        _uiState.value = _uiState.value.copy(heroKenBurnsEnabled = enabled)
        persist()
    }

    fun setWatchedTitlesMode(mode: WatchedTitlesMode) {
        ensureLoaded()
        if (_uiState.value.watchedTitlesMode == mode) return
        _uiState.value = _uiState.value.copy(watchedTitlesMode = mode)
        persist()
    }

    fun setShowWatchedBadge(enabled: Boolean) {
        ensureLoaded()
        if (_uiState.value.showWatchedBadge == enabled) return
        _uiState.value = _uiState.value.copy(showWatchedBadge = enabled)
        persist()
    }

    fun setShowLibraryBadge(enabled: Boolean) {
        ensureLoaded()
        if (_uiState.value.showLibraryBadge == enabled) return
        _uiState.value = _uiState.value.copy(showLibraryBadge = enabled)
        persist()
    }

    fun resetToDefaults() {
        ensureLoaded()
        val defaults = PosterCardStyleUiState(
            hoverPreviewEnabled = _uiState.value.hoverPreviewEnabled,
            hoverPreviewOpenDelayMillis = _uiState.value.hoverPreviewOpenDelayMillis,
            hoverPreviewTrailerEnabled = _uiState.value.hoverPreviewTrailerEnabled,
            hoverPreviewTrailerSoundEnabled = _uiState.value.hoverPreviewTrailerSoundEnabled,
            hoverPreviewTrailerStartSeconds = _uiState.value.hoverPreviewTrailerStartSeconds,
            homeHeroTrailerEnabled = _uiState.value.homeHeroTrailerEnabled,
            persistentHeroTrailerDelaySeconds = _uiState.value.persistentHeroTrailerDelaySeconds,
            trailerVolume = _uiState.value.trailerVolume,
            animatedArtworkMode = _uiState.value.animatedArtworkMode,
            titleDisplayMode = _uiState.value.titleDisplayMode,
            heroKenBurnsEnabled = _uiState.value.heroKenBurnsEnabled,
            watchedTitlesMode = _uiState.value.watchedTitlesMode,
        )
        if (_uiState.value == defaults) return
        _uiState.value = defaults
        persist()
    }

    private fun loadFromDisk() {
        hasLoaded = true

        val payload = PosterCardStyleStorage.loadPayload().orEmpty().trim()
        if (payload.isEmpty()) {
            _uiState.value = PosterCardStyleUiState()
            return
        }

        val stored = runCatching {
            json.decodeFromString<StoredPosterCardStylePreferences>(payload)
        }.getOrNull()

        _uiState.value = if (stored != null) {
            val widthDp = stored.widthDp.takeIf { it > 0 } ?: DefaultPosterCardWidthDp
            val heightDp = stored.heightDp.takeIf { it > 0 } ?: ((widthDp * 3) / 2)
            val cornerRadiusDp = stored.cornerRadiusDp.coerceAtLeast(0)
            PosterCardStyleUiState(
                glowEnabled = stored.glowEnabled,
                widthDp = widthDp,
                heightDp = heightDp,
                cornerRadiusDp = cornerRadiusDp,
                catalogLandscapeModeEnabled = stored.catalogLandscapeModeEnabled,
                hideLabelsEnabled = stored.hideLabelsEnabled,
                hideYearEnabled = stored.hideYearEnabled,
                hoverPreviewEnabled = stored.hoverPreviewEnabled,
                hoverPreviewOpenDelayMillis = normalizeHoverPreviewOpenDelayMillis(
                    stored.hoverPreviewOpenDelayMillis,
                ),
                hoverPreviewTrailerEnabled = stored.hoverPreviewTrailerEnabled,
                hoverPreviewTrailerSoundEnabled = stored.hoverPreviewTrailerSoundEnabled,
                hoverPreviewTrailerStartSeconds = normalizeHoverPreviewTrailerStartSeconds(
                    stored.hoverPreviewTrailerStartSeconds,
                ),
                homeHeroTrailerEnabled = stored.homeHeroTrailerEnabled,
                persistentHeroTrailerDelaySeconds = normalizePersistentHeroTrailerDelaySeconds(
                    stored.persistentHeroTrailerDelaySeconds,
                ),
                trailerVolume = stored.trailerVolume.coerceIn(0f, 1f),
                alwaysShowLandscapeClearlogo = stored.alwaysShowLandscapeClearlogo,
                animatedArtworkMode = AnimatedArtworkMode.entries
                    .firstOrNull { it.name == stored.animatedArtworkMode }
                    ?: AnimatedArtworkMode.Always,
                titleDisplayMode = TitleDisplayMode.entries
                    .firstOrNull { it.name == stored.titleDisplayMode }
                    ?: TitleDisplayMode.Logo,
                heroKenBurnsEnabled = stored.heroKenBurnsEnabled,
                watchedTitlesMode = WatchedTitlesMode.entries
                    .firstOrNull { it.name == stored.watchedTitlesMode }
                    ?: WatchedTitlesMode.Off,
                showWatchedBadge = stored.showWatchedBadge,
                showLibraryBadge = stored.showLibraryBadge,
            )
        } else {
            PosterCardStyleUiState()
        }
    }

    private fun persist() {
        PosterCardStyleStorage.savePayload(
            json.encodeToString(
                StoredPosterCardStylePreferences(
                    glowEnabled = _uiState.value.glowEnabled,
                    widthDp = _uiState.value.widthDp,
                    heightDp = _uiState.value.heightDp,
                    cornerRadiusDp = _uiState.value.cornerRadiusDp,
                    catalogLandscapeModeEnabled = _uiState.value.catalogLandscapeModeEnabled,
                    hideLabelsEnabled = _uiState.value.hideLabelsEnabled,
                    hideYearEnabled = _uiState.value.hideYearEnabled,
                    hoverPreviewEnabled = _uiState.value.hoverPreviewEnabled,
                    hoverPreviewOpenDelayMillis = _uiState.value.hoverPreviewOpenDelayMillis,
                    hoverPreviewTrailerEnabled = _uiState.value.hoverPreviewTrailerEnabled,
                    hoverPreviewTrailerSoundEnabled = _uiState.value.hoverPreviewTrailerSoundEnabled,
                    hoverPreviewTrailerStartSeconds = _uiState.value.hoverPreviewTrailerStartSeconds,
                    homeHeroTrailerEnabled = _uiState.value.homeHeroTrailerEnabled,
                    persistentHeroTrailerDelaySeconds = _uiState.value.persistentHeroTrailerDelaySeconds,
                    trailerVolume = _uiState.value.trailerVolume,
                    alwaysShowLandscapeClearlogo = _uiState.value.alwaysShowLandscapeClearlogo,
                    animatedArtworkMode = _uiState.value.animatedArtworkMode.name,
                    titleDisplayMode = _uiState.value.titleDisplayMode.name,
                    heroKenBurnsEnabled = _uiState.value.heroKenBurnsEnabled,
                    watchedTitlesMode = _uiState.value.watchedTitlesMode.name,
                    showWatchedBadge = _uiState.value.showWatchedBadge,
                    showLibraryBadge = _uiState.value.showLibraryBadge,
                ),
            ),
        )
    }
}

private fun normalizeHoverPreviewOpenDelayMillis(delayMillis: Int): Int =
    ((delayMillis.coerceIn(
        MinHoverPreviewOpenDelayMillis,
        MaxHoverPreviewOpenDelayMillis,
    ) / HoverPreviewOpenDelayStepMillis.toFloat()).roundToInt() * HoverPreviewOpenDelayStepMillis)
        .coerceIn(MinHoverPreviewOpenDelayMillis, MaxHoverPreviewOpenDelayMillis)

private fun normalizeHoverPreviewTrailerStartSeconds(startSeconds: Int): Int =
    ((startSeconds.coerceIn(
        MinHoverPreviewTrailerStartSeconds,
        MaxHoverPreviewTrailerStartSeconds,
    ) / HoverPreviewTrailerStartStepSeconds.toFloat()).roundToInt() * HoverPreviewTrailerStartStepSeconds)
        .coerceIn(MinHoverPreviewTrailerStartSeconds, MaxHoverPreviewTrailerStartSeconds)

private fun normalizePersistentHeroTrailerDelaySeconds(seconds: Int): Int =
    seconds.coerceIn(MinPersistentHeroTrailerDelaySeconds, MaxPersistentHeroTrailerDelaySeconds)
