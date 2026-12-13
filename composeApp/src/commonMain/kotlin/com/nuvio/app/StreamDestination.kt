package com.nuvio.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.currentStateAsState
import com.nuvio.app.core.ui.NuvioLoadingIndicator
import com.nuvio.app.core.ui.NuvioToastController
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.features.debrid.DirectDebridPlayableResult
import com.nuvio.app.features.debrid.DirectDebridPlaybackResolver
import com.nuvio.app.features.debrid.toastMessage
import com.nuvio.app.features.details.MetaDetailsRepository
import com.nuvio.app.features.details.MetaVideo
import com.nuvio.app.features.streams.DesktopStreamsBackdrop
import com.nuvio.app.features.p2p.P2pConsentDialog
import com.nuvio.app.features.p2p.P2pSettingsRepository
import com.nuvio.app.features.player.PlayerLaunch
import com.nuvio.app.features.player.PlayerLaunchStore
import com.nuvio.app.features.player.MediaClassifier
import com.nuvio.app.features.player.MediaClassificationHint
import com.nuvio.app.features.player.classificationFilename
import com.nuvio.app.features.player.classificationReleaseText
import com.nuvio.app.features.player.PlayerSettingsRepository
import com.nuvio.app.features.player.SubtitleRequestExtras
import com.nuvio.app.features.player.resolveContentLanguage
import com.nuvio.app.features.player.sanitizePlaybackHeaders
import com.nuvio.app.features.player.sanitizePlaybackResponseHeaders
import com.nuvio.app.features.servers.ServerPlayback
import com.nuvio.app.features.servers.serverPlaybackMessage
import com.nuvio.app.features.usenet.BUILT_IN_USENET_GROUP_ID
import com.nuvio.app.features.usenet.UsenetPlayback
import com.nuvio.app.features.streams.StreamBehaviorHints
import com.nuvio.app.features.streams.StreamItem
import com.nuvio.app.features.streams.StreamLaunchStore
import com.nuvio.app.features.streams.StreamLinkCacheRepository
import com.nuvio.app.features.streams.toPlaybackStream
import com.nuvio.app.features.streams.StreamsRepository
import com.nuvio.app.features.streams.StreamsScreen
import com.nuvio.app.features.streams.shouldShowAutoPlayLoading
import com.nuvio.app.features.streams.shouldUseLandscapeAutoPlayLoading
import com.nuvio.app.features.streams.StreamsUiState
import com.nuvio.app.features.streams.YouTubeStreamResolver
import com.nuvio.app.features.watchprogress.WatchProgressRepository
import com.nuvio.app.navigation.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import nuvio.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.getString
import androidx.compose.runtime.CompositionLocalProvider
import com.nuvio.app.features.party.PartyRepository
import com.nuvio.app.features.party.matches
import com.nuvio.app.features.party.partyMediaKey
import com.nuvio.app.features.streams.LocalLastPlayedStreamKey
import com.nuvio.app.features.streams.LocalSharedStream
import com.nuvio.app.features.streams.LocalStreamHighlight
import com.nuvio.app.features.streams.StreamAttemptMark
import com.nuvio.app.features.streams.StreamAttemptStore
import com.nuvio.app.features.streams.StreamHighlight
import com.nuvio.app.features.streams.StreamResumeState
import com.nuvio.app.features.streams.forPlayback
import com.nuvio.app.features.streams.SharedStream
import com.nuvio.app.features.streams.LocalStreamEpisodeStepper
import com.nuvio.app.features.streams.StreamEpisodeOrder
import com.nuvio.app.features.streams.StreamEpisodeStepper
import com.nuvio.app.features.anime.AnimeFillerSettingsRepository

private data class PendingP2pStreamOpen(
    val stream: StreamItem,
    val resumePositionMs: Long?,
    val resumeProgressFraction: Float?,
    val forceExternal: Boolean,
    val forceInternal: Boolean,
    val isAutoPlay: Boolean,
    val startFromBeginning: Boolean,
)

@Composable
internal fun StreamDestination(
    route: StreamRoute,
    navController: NuvioNavigator,
    p2pEnabled: Boolean,
    openExternalPlayback: suspend (PlayerLaunch) -> Boolean,
    openExternalStreamUrl: (String) -> Boolean,
    onLandscapeLoadingChanged: (Boolean) -> Unit,
) {
    val onBack = rememberGuardedPopBackStack(navController, route)
    val launch = StreamLaunchStore.get(route.launchId)
    if (launch == null) {
        LaunchedEffect(route.launchId) {
            onBack()
        }
        return
    }
    com.nuvio.app.features.player.PrefetchOpeningArtwork(launch.background ?: launch.poster)
    val pauseDescription = launch.pauseDescription
    val streamRouteScope = rememberCoroutineScope()
    var autoPlayNavigationStarted by remember(route.launchId, launch.seasonNumber, launch.episodeNumber) { mutableStateOf(false) }
    var resolvingDebridStream by rememberSaveable(route.launchId, launch.seasonNumber, launch.episodeNumber) { mutableStateOf(false) }
    var resolvingYouTubeStream by rememberSaveable(route.launchId, launch.seasonNumber, launch.episodeNumber) { mutableStateOf(false) }
    var preparingServerStream by remember(route.launchId, launch.seasonNumber, launch.episodeNumber) { mutableStateOf(false) }
    /** What automatic Usenet fallback is trying, shown while it prepares the next release. */
    var usenetFallbackMessage by remember(route.launchId, launch.seasonNumber, launch.episodeNumber) { mutableStateOf<String?>(null) }
    var pendingP2pStreamOpen by remember(launch.seasonNumber, launch.episodeNumber) { mutableStateOf<PendingP2pStreamOpen?>(null) }
    val shouldResolveEpisodeVideoId =
        launch.parentMetaId != null &&
            launch.seasonNumber != null &&
            launch.episodeNumber != null
    // Coming from the details page the title's episodes are already loaded, so take the episode id from
    // them while building the first frame instead of showing the resolving placeholder for a frame first.
    val cachedEpisodeVideoId = remember(
        launch.parentMetaType,
        launch.type,
        launch.parentMetaId,
        launch.seasonNumber,
        launch.episodeNumber,
    ) {
        if (!shouldResolveEpisodeVideoId) return@remember null
        val metaId = launch.parentMetaId ?: return@remember null
        MetaDetailsRepository.peekFetched(launch.parentMetaType ?: launch.type, metaId)
            ?.videos
            ?.firstOrNull { video -> video.season == launch.seasonNumber && video.episode == launch.episodeNumber }
            ?.id
            ?.takeIf { it.isNotBlank() }
    }
    var effectiveVideoId by rememberSaveable(
        launch.videoId,
        launch.parentMetaId,
        launch.seasonNumber,
        launch.episodeNumber,
    ) {
        mutableStateOf(cachedEpisodeVideoId ?: launch.videoId)
    }
    var hasResolvedVideoId by rememberSaveable(
        launch.videoId,
        launch.parentMetaId,
        launch.seasonNumber,
        launch.episodeNumber,
    ) {
        mutableStateOf(!shouldResolveEpisodeVideoId || cachedEpisodeVideoId != null)
    }

    LaunchedEffect(
        launch.videoId,
        launch.parentMetaId,
        launch.parentMetaType,
        launch.type,
        launch.seasonNumber,
        launch.episodeNumber,
    ) {
        if (cachedEpisodeVideoId != null) {
            effectiveVideoId = cachedEpisodeVideoId
            hasResolvedVideoId = true
            return@LaunchedEffect
        }
        effectiveVideoId = launch.videoId
        if (!shouldResolveEpisodeVideoId) {
            hasResolvedVideoId = true
            return@LaunchedEffect
        }

        hasResolvedVideoId = false
        val metaType = launch.parentMetaType ?: launch.type
        val metaId = launch.parentMetaId ?: return@LaunchedEffect
        val resolvedVideoId = runCatching {
            MetaDetailsRepository.fetch(metaType, metaId)
        }.onFailure { if (it is CancellationException) throw it }.getOrNull()
            ?.videos
            ?.firstOrNull { video ->
                video.season == launch.seasonNumber &&
                    video.episode == launch.episodeNumber
            }
            ?.id
            ?.takeIf { it.isNotBlank() }

        effectiveVideoId = resolvedVideoId ?: launch.videoId
        hasResolvedVideoId = true
    }

    val playerSettings by PlayerSettingsRepository.uiState.collectAsStateWithLifecycle()

    // Episode list for the previous/next pill. peek() is what the player reads: it prefers the details
    // page's copy, which is the one carrying filler flags (the plain cached copy has none). Collecting
    // uiState re-reads it once the details page finishes marking fillers.
    val episodeMetaType = launch.parentMetaType ?: launch.type
    val metaDetailsUiState by MetaDetailsRepository.uiState.collectAsStateWithLifecycle()
    val peekedEpisodeVideos = remember(metaDetailsUiState, episodeMetaType, launch.parentMetaId, shouldResolveEpisodeVideoId) {
        launch.parentMetaId
            ?.takeIf { shouldResolveEpisodeVideoId }
            ?.let { MetaDetailsRepository.peek(episodeMetaType, it) }
            ?.videos
            .orEmpty()
    }
    // Not opened from the details page: fetch() caches and marks fillers itself.
    var fetchedEpisodeVideos by remember(episodeMetaType, launch.parentMetaId) { mutableStateOf(emptyList<MetaVideo>()) }
    val episodeVideos = peekedEpisodeVideos.ifEmpty { fetchedEpisodeVideos }
    LaunchedEffect(episodeMetaType, launch.parentMetaId, shouldResolveEpisodeVideoId, peekedEpisodeVideos.isEmpty()) {
        if (!shouldResolveEpisodeVideoId || peekedEpisodeVideos.isNotEmpty() || fetchedEpisodeVideos.isNotEmpty()) return@LaunchedEffect
        val metaId = launch.parentMetaId ?: return@LaunchedEffect
        fetchedEpisodeVideos = runCatching { MetaDetailsRepository.fetch(episodeMetaType, metaId) }
            .onFailure { if (it is CancellationException) throw it }
            .getOrNull()
            ?.videos
            .orEmpty()
    }
    remember { AnimeFillerSettingsRepository.ensureLoaded() }
    val fillerTaggingEnabled by AnimeFillerSettingsRepository.enabled.collectAsStateWithLifecycle()
    val hideFillerEpisodes by AnimeFillerSettingsRepository.hideFillers.collectAsStateWithLifecycle()
    val episodeStepper = remember(
        episodeVideos,
        launch.seasonNumber,
        launch.episodeNumber,
        fillerTaggingEnabled,
        hideFillerEpisodes,
    ) {
        val season = launch.seasonNumber ?: return@remember null
        val episode = launch.episodeNumber ?: return@remember null
        val hideFillers = fillerTaggingEnabled && hideFillerEpisodes
        StreamEpisodeStepper(
            previous = StreamEpisodeOrder.adjacent(episodeVideos, season, episode, forward = false, hideFillers),
            next = StreamEpisodeOrder.adjacent(episodeVideos, season, episode, forward = true, hideFillers),
            episodes = StreamEpisodeOrder.all(episodeVideos, hideFillers),
            onSelect = select@{ video ->
                val targetEpisode = video.episode ?: return@select
                // Switch this page's episode in place. Replacing the route would let the old page's
                // disposal run StreamsRepository.clear() after the new episode's search had started.
                // Per-episode state here and in StreamsScreen is keyed on season/episode, so it resets.
                StreamLaunchStore.update(route.launchId) { current ->
                    current.copy(
                        videoId = video.id,
                        seasonNumber = video.season ?: 1,
                        episodeNumber = targetEpisode,
                        episodeTitle = video.title.takeIf { it.isNotBlank() },
                        episodeThumbnail = video.thumbnail,
                        pauseDescription = video.overview?.takeIf { it.isNotBlank() },
                        resumePositionMs = null,
                        resumeProgressFraction = null,
                        manualSelection = true,
                        startFromBeginning = false,
                    )
                }
            },
        )
    }

    fun attemptContentKey(): String =
        StreamAttemptStore.contentKey(effectiveVideoId, launch.seasonNumber, launch.episodeNumber)

    fun p2pSentinelUrl(infoHash: String, fileIdx: Int?): String =
        "torrent://$infoHash${fileIdx?.let { "?index=$it" }.orEmpty()}"

    fun resolveLaunchContentLanguage(fallbackLanguage: String? = null): String? {
        val meta = MetaDetailsRepository.peek(
            type = launch.parentMetaType ?: launch.type,
            id = launch.parentMetaId ?: effectiveVideoId,
        )
        return resolveContentLanguage(
            language = meta?.language?.takeIf { it.isNotBlank() } ?: fallbackLanguage,
            country = meta?.country,
        )
    }

    fun resolveLaunchClassification(stream: StreamItem? = null, filename: String? = null, streamTitle: String? = null,
        releaseText: String? = null, hint: MediaClassificationHint? = null): com.nuvio.app.features.player.MediaClassification {
        val meta = MetaDetailsRepository.peek(
            type = launch.parentMetaType ?: launch.type,
            id = launch.parentMetaId ?: effectiveVideoId,
        )
        return MediaClassifier.detectPlayback(
            meta = meta,
            fallbackItemType = launch.parentMetaType ?: launch.type,
            fallbackItemId = launch.parentMetaId ?: effectiveVideoId,
            stream = stream,
            filename = filename,
            streamTitle = streamTitle ?: launch.title,
            streamSubtitle = releaseText,
            hint = hint,
        )
    }

    suspend fun serverResumePositionMs(stream: StreamItem, startFromBeginning: Boolean = launch.startFromBeginning): Long? {
        if (stream.serverTarget == null || startFromBeginning) return null
        val saved = WatchProgressRepository.progressForVideo(
            videoId = effectiveVideoId,
            parentMetaId = launch.parentMetaId,
            seasonNumber = launch.seasonNumber,
            episodeNumber = launch.episodeNumber,
        )
        return ServerPlayback.newerResumePositionMs(stream.playableDirectUrl, saved?.lastUpdatedEpochMs)
    }

    fun openP2pStream(
        stream: StreamItem,
        resolvedResumePositionMs: Long?,
        resolvedResumeProgressFraction: Float?,
        replaceStreamRoute: Boolean,
        startFromBeginning: Boolean = launch.startFromBeginning,
    ) {
        val playbackResume = StreamResumeState(resolvedResumePositionMs, resolvedResumeProgressFraction)
            .forPlayback(startFromBeginning)
        val infoHash = stream.p2pInfoHash ?: return
        val sentinelUrl = p2pSentinelUrl(infoHash, stream.p2pFileIdx)
        if (playerSettings.streamReuseLastLinkEnabled) {
            val cacheKey = StreamLinkCacheRepository.contentKey(
                type = launch.type,
                videoId = effectiveVideoId,
                parentMetaId = launch.parentMetaId,
                season = launch.seasonNumber,
                episode = launch.episodeNumber,
            )
            StreamLinkCacheRepository.save(
                contentKey = cacheKey,
                url = "",
                streamName = stream.streamLabel,
                addonName = stream.addonName,
                addonId = stream.addonId,
                requestHeaders = emptyMap(),
                responseHeaders = emptyMap(),
                filename = stream.classificationFilename,
                videoHash = stream.behaviorHints.videoHash,
                videoSize = stream.behaviorHints.videoSize,
                infoHash = infoHash,
                fileIdx = stream.p2pFileIdx,
                sources = stream.sources,
                bingeGroup = stream.behaviorHints.bingeGroup,
                contentLanguage = resolveLaunchContentLanguage(),
                addonLogo = stream.addonLogo,
                streamDescription = stream.streamSubtitle,
                releaseText = stream.classificationReleaseText,
                classificationHint = resolveLaunchClassification(stream).toHint(),
            )
        }
        val playerLaunch = PlayerLaunch(
            profileId = launch.profileId,
            title = launch.title,
            sourceUrl = sentinelUrl,
            sourceHeaders = emptyMap(),
            sourceResponseHeaders = emptyMap(),
            streamType = stream.streamType,
            logo = launch.logo,
            poster = launch.poster,
            background = launch.background,
            seasonNumber = launch.seasonNumber,
            episodeNumber = launch.episodeNumber,
            episodeTitle = launch.episodeTitle,
            episodeThumbnail = launch.episodeThumbnail,
            streamTitle = stream.streamLabel,
            streamSubtitle = stream.streamSubtitle,
            bingeGroup = stream.behaviorHints.bingeGroup,
            pauseDescription = pauseDescription,
            providerName = stream.addonName,
            providerAddonId = stream.addonId,
            contentType = launch.type,
            videoId = effectiveVideoId,
            parentMetaId = launch.parentMetaId ?: effectiveVideoId,
            parentMetaType = launch.parentMetaType ?: launch.type,
            torrentInfoHash = infoHash,
            torrentFileIdx = stream.p2pFileIdx,
            torrentFilename = stream.classificationFilename,
            torrentTrackers = stream.p2pTrackers,
            subtitleExtras = SubtitleRequestExtras.from(stream.behaviorHints),
            initialPositionMs = playbackResume.positionMs ?: 0L,
            initialProgressFraction = playbackResume.progressFraction,
            contentLanguage = resolveLaunchContentLanguage(),
            streamLaunchId = route.launchId,
            mediaContentType = resolveLaunchClassification(stream).type,
            classificationHint = resolveLaunchClassification(stream).toHint(),
            playbackOrigin = if (launch.manualSelection) "manual_p2p" else "auto_p2p",
            sourceFilename = stream.classificationFilename,
            stream = stream,
        )

        autoPlayNavigationStarted = replaceStreamRoute
        val launchId = PlayerLaunchStore.put(playerLaunch)
        StreamsRepository.cancelLoading()
        navController.navigate(PlayerRoute(launchId = launchId, title = playerLaunch.title)) {
            if (replaceStreamRoute) {
                popUpTo<StreamRoute> { inclusive = true }
            }
        }
    }

    fun requestOrOpenP2pStream(
        stream: StreamItem,
        resolvedResumePositionMs: Long?,
        resolvedResumeProgressFraction: Float?,
        forceExternal: Boolean,
        forceInternal: Boolean,
        isAutoPlay: Boolean,
        startFromBeginning: Boolean = launch.startFromBeginning,
    ) {
        if (stream.p2pInfoHash == null) {
            if (isAutoPlay) StreamsRepository.skipAutoPlayStream(stream)
            return
        }
        if (!P2pSettingsRepository.isVisible) {
            if (isAutoPlay) StreamsRepository.skipAutoPlayStream(stream)
            return
        }
        if (!p2pEnabled) {
            pendingP2pStreamOpen = PendingP2pStreamOpen(
                stream = stream,
                resumePositionMs = resolvedResumePositionMs,
                resumeProgressFraction = resolvedResumeProgressFraction,
                forceExternal = forceExternal,
                forceInternal = forceInternal,
                isAutoPlay = isAutoPlay,
                startFromBeginning = startFromBeginning,
            )
            return
        }
        openP2pStream(
            stream = stream,
            resolvedResumePositionMs = resolvedResumePositionMs,
            resolvedResumeProgressFraction = resolvedResumeProgressFraction,
            replaceStreamRoute = isAutoPlay,
            startFromBeginning = startFromBeginning,
        )
    }

    var reuseHandled by rememberSaveable(launch.videoId, effectiveVideoId, launch.seasonNumber, launch.episodeNumber) { mutableStateOf(false) }
    var reuseNavigated by remember(route.launchId, launch.seasonNumber, launch.episodeNumber) { mutableStateOf(false) }
    LaunchedEffect(effectiveVideoId, hasResolvedVideoId, playerSettings.streamReuseLastLinkEnabled, launch.manualSelection) {
        if (!hasResolvedVideoId) return@LaunchedEffect
        if (reuseHandled) return@LaunchedEffect
        reuseHandled = true
        if (launch.manualSelection) return@LaunchedEffect
        if (!playerSettings.streamReuseLastLinkEnabled) return@LaunchedEffect
        val cacheKey = StreamLinkCacheRepository.contentKey(
            type = launch.type,
            videoId = effectiveVideoId,
            parentMetaId = launch.parentMetaId,
            season = launch.seasonNumber,
            episode = launch.episodeNumber,
        )
        val maxAgeMs = playerSettings.streamReuseLastLinkCacheHours * 60L * 60L * 1000L
        val cached = StreamLinkCacheRepository.getValid(cacheKey, maxAgeMs)
        if (cached != null && !cached.nzbUrl.isNullOrBlank()) {
            // A built-in Usenet release opens again with today's providers, unless it cannot or has
            // failed for good since; the list then shows as usual.
            val restored = UsenetPlayback.restoreForReuse(cached, series = !launch.type.equals("movie", ignoreCase = true))
                ?: return@LaunchedEffect
            reuseNavigated = true
            preparingServerStream = true
            // The engine opens it on the route's scope: resolving the video ID can restart this effect.
            streamRouteScope.launch {
                usenetFallbackMessage = getString(Res.string.usenet_opening)
                val prepared = try {
                    UsenetPlayback.prepare(restored, launch.seasonNumber, launch.episodeNumber)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    NuvioToastController.show(UsenetPlayback.failureMessage(error))
                    null
                } finally {
                    preparingServerStream = false
                    usenetFallbackMessage = null
                }
                val sourceUrl = prepared?.playableDirectUrl
                if (prepared == null || sourceUrl == null) {
                    StreamLinkCacheRepository.remove(cacheKey)
                    reuseNavigated = false
                    return@launch
                }
                UsenetPlayback.rememberForReuse(cacheKey, restored, resolveLaunchContentLanguage(cached.contentLanguage))
                val playerLaunch = PlayerLaunch(
                    profileId = launch.profileId,
                    title = launch.title,
                    sourceUrl = sourceUrl,
                    sourceHeaders = emptyMap(),
                    sourceResponseHeaders = emptyMap(),
                    externalSubtitles = prepared.externalSubtitles,
                    streamType = prepared.streamType,
                    logo = launch.logo,
                    poster = launch.poster,
                    background = launch.background,
                    seasonNumber = launch.seasonNumber,
                    episodeNumber = launch.episodeNumber,
                    episodeTitle = launch.episodeTitle,
                    episodeThumbnail = launch.episodeThumbnail,
                    streamTitle = prepared.streamLabel,
                    streamSubtitle = prepared.streamSubtitle,
                    bingeGroup = prepared.behaviorHints.bingeGroup,
                    pauseDescription = pauseDescription,
                    providerName = prepared.addonName,
                    providerAddonId = prepared.addonId,
                    contentType = launch.type,
                    videoId = effectiveVideoId,
                    parentMetaId = launch.parentMetaId ?: effectiveVideoId,
                    parentMetaType = launch.parentMetaType ?: launch.type,
                    initialPositionMs = launch.resumePositionMs ?: 0L,
                    initialProgressFraction = launch.resumeProgressFraction,
                    subtitleExtras = SubtitleRequestExtras.from(prepared.behaviorHints, sourceUrl),
                    contentLanguage = resolveLaunchContentLanguage(cached.contentLanguage),
                    sourceFilename = prepared.behaviorHints.filename,
                    stream = prepared,
                    sourceAutoSelected = true,
                )
                if (playerSettings.externalPlayerEnabled) {
                    openExternalPlayback(playerLaunch)
                    StreamsRepository.cancelLoading()
                    StreamsRepository.setOverlayVisible(false)
                    return@launch
                }
                StreamsRepository.clear()
                autoPlayNavigationStarted = true
                val launchId = PlayerLaunchStore.put(playerLaunch)
                navController.navigate(PlayerRoute(launchId = launchId, title = playerLaunch.title)) {
                    popUpTo<StreamRoute> { inclusive = true }
                }
            }
            return@LaunchedEffect
        }
        if (cached != null) {
            val cachedStream = cached.toPlaybackStream()
            if (cached.url.isBlank() && !cached.infoHash.isNullOrBlank()) {
                requestOrOpenP2pStream(
                    stream = cachedStream,
                    resolvedResumePositionMs = launch.resumePositionMs,
                    resolvedResumeProgressFraction = launch.resumeProgressFraction,
                    forceExternal = false,
                    forceInternal = true,
                    isAutoPlay = true,
                )
                reuseNavigated = true
                return@LaunchedEffect
            }
            val playerLaunch = PlayerLaunch(
                profileId = launch.profileId,
                title = launch.title,
                sourceUrl = cached.url,
                sourceHeaders = sanitizePlaybackHeaders(cached.requestHeaders),
                sourceResponseHeaders = sanitizePlaybackResponseHeaders(cached.responseHeaders),
                externalSubtitles = emptyList(),
                streamType = cached.streamType,
                logo = launch.logo,
                poster = launch.poster,
                background = launch.background,
                seasonNumber = launch.seasonNumber,
                episodeNumber = launch.episodeNumber,
                episodeTitle = launch.episodeTitle,
                episodeThumbnail = launch.episodeThumbnail,
                streamTitle = cached.streamName,
                streamSubtitle = cached.releaseText ?: cached.streamDescription,
                bingeGroup = cached.bingeGroup,
                pauseDescription = pauseDescription,
                providerName = cached.addonName,
                providerAddonId = cached.addonId,
                contentType = launch.type,
                videoId = effectiveVideoId,
                parentMetaId = launch.parentMetaId ?: effectiveVideoId,
                parentMetaType = launch.parentMetaType ?: launch.type,
                initialPositionMs = launch.resumePositionMs ?: 0L,
                initialProgressFraction = launch.resumeProgressFraction,
                subtitleExtras = SubtitleRequestExtras.from(
                    StreamBehaviorHints(filename = cached.filename, videoHash = cached.videoHash, videoSize = cached.videoSize),
                ),
                contentLanguage = resolveLaunchContentLanguage(cached.contentLanguage),
                streamLaunchId = route.launchId,
                mediaContentType = resolveLaunchClassification(filename = cached.filename, streamTitle = cached.streamName,
                    releaseText = cached.releaseText ?: cached.streamDescription, hint = cached.classificationHint).type,
                classificationHint = resolveLaunchClassification(filename = cached.filename, streamTitle = cached.streamName,
                    releaseText = cached.releaseText ?: cached.streamDescription, hint = cached.classificationHint).toHint(),
                playbackOrigin = "saved_link",
                sourceFilename = cached.filename,
                stream = cachedStream,
                sourceFromLinkCache = true,
                sourceAutoSelected = true,
            )
            if (externalPlayerSupported && playerSettings.externalPlayerEnabled && cached.clearKeys == null) {
                openExternalPlayback(playerLaunch)
                StreamsRepository.cancelLoading()
                StreamsRepository.setOverlayVisible(false)
                reuseNavigated = true
                return@LaunchedEffect
            }
            StreamsRepository.clear()
            reuseNavigated = true
            autoPlayNavigationStarted = true
            val launchId = PlayerLaunchStore.put(playerLaunch)
            navController.navigate(PlayerRoute(launchId = launchId, title = playerLaunch.title)) {
                popUpTo<StreamRoute> { inclusive = true }
            }
        }
    }

    val streamsUiState by StreamsRepository.uiState.collectAsStateWithLifecycle()
    val expectedStreamsRequestToken = StreamsRepository.requestToken(
        type = launch.type,
        videoId = effectiveVideoId,
        season = launch.seasonNumber,
        episode = launch.episodeNumber,
        manualSelection = launch.manualSelection,
    )
    val showLoadingScreen = autoPlayNavigationStarted || resolvingDebridStream || resolvingYouTubeStream || preparingServerStream || streamsUiState.shouldShowAutoPlayLoading(
        expectedRequestToken = expectedStreamsRequestToken,
        settings = playerSettings,
        manualSelection = launch.manualSelection,
    )
    val useLandscapeLoading = autoPlayNavigationStarted || streamsUiState.shouldUseLandscapeAutoPlayLoading(
        expectedRequestToken = expectedStreamsRequestToken,
        settings = playerSettings,
        manualSelection = launch.manualSelection,
    )
    SideEffect { onLandscapeLoadingChanged(useLandscapeLoading) }

    // With prefetching on, the first Usenet release opens once per search while the list is read.
    // Play claims that session; leaving the screen or the app drops it. Auto-play opens its own pick.
    val usenetPrefetchOwner = remember { Any() }
    var usenetPrefetchToken by remember { mutableStateOf<String?>(null) }
    val screenStarted = LocalLifecycleOwner.current.lifecycle.currentStateAsState().value.isAtLeast(Lifecycle.State.STARTED)
    val canPrefetchUsenet = screenStarted && !showLoadingScreen && !streamsUiState.isDirectAutoPlayFlow &&
        streamsUiState.requestToken == expectedStreamsRequestToken &&
        streamsUiState.groups.none { it.addonId == BUILT_IN_USENET_GROUP_ID && it.isLoading }
    LaunchedEffect(canPrefetchUsenet, streamsUiState.requestToken) {
        val token = streamsUiState.requestToken
        if (!canPrefetchUsenet || token == null || token == usenetPrefetchToken) return@LaunchedEffect
        usenetPrefetchToken = token
        UsenetPlayback.prefetchFirst(usenetPrefetchOwner, streamsUiState.allStreams, launch.seasonNumber, launch.episodeNumber)
    }
    LaunchedEffect(screenStarted) {
        if (!screenStarted) {
            UsenetPlayback.cancelPrefetch(usenetPrefetchOwner)
            usenetPrefetchToken = null
        }
    }
    DisposableEffect(usenetPrefetchOwner) {
        onDispose { UsenetPlayback.cancelPrefetch(usenetPrefetchOwner) }
    }
    var autoPlayHandled by rememberSaveable(launch.videoId, effectiveVideoId, launch.seasonNumber, launch.episodeNumber) { mutableStateOf(false) }
    LaunchedEffect(
        streamsUiState.autoPlayStream,
        streamsUiState.requestToken,
        expectedStreamsRequestToken,
        reuseHandled,
        reuseNavigated,
        launch.manualSelection,
    ) {
        if (!reuseHandled) return@LaunchedEffect
        if (launch.manualSelection) return@LaunchedEffect
        if (reuseNavigated) return@LaunchedEffect
        if (autoPlayHandled) return@LaunchedEffect
        if (streamsUiState.requestToken != expectedStreamsRequestToken) return@LaunchedEffect
        val selectedStream = streamsUiState.autoPlayStream ?: return@LaunchedEffect
        val stream = if (selectedStream.needsUsenetPreparation) {
            StreamsRepository.setOverlayVisible(true, getString(Res.string.usenet_opening))
            runCatching { UsenetPlayback.prepare(selectedStream, launch.seasonNumber, launch.episodeNumber) }
                .onFailure { if (it is CancellationException) throw it }
                .getOrElse { error ->
                    if (!StreamsRepository.skipAutoPlayStream(selectedStream)) {
                        NuvioToastController.show(UsenetPlayback.failureMessage(error))
                    }
                    return@LaunchedEffect
                }
        } else if (selectedStream.needsServerPreparation) {
            StreamsRepository.setOverlayVisible(true, getString(Res.string.player_loading_preparing))
            runCatching { ServerPlayback.prepare(selectedStream) }
                .onFailure { if (it is CancellationException) throw it }
                .getOrElse { error ->
                    if (!StreamsRepository.skipAutoPlayStream(selectedStream)) {
                        NuvioToastController.show(error.serverPlaybackMessage())
                    }
                    return@LaunchedEffect
                }
        } else if (DirectDebridPlaybackResolver.shouldResolveToPlayableStream(selectedStream)) {
            StreamsRepository.setOverlayVisible(true, getString(Res.string.debrid_resolving_stream))
            when (
                val resolved = DirectDebridPlaybackResolver.resolveToPlayableStream(
                    stream = selectedStream,
                    season = launch.seasonNumber,
                    episode = launch.episodeNumber,
                )
            ) {
                is DirectDebridPlayableResult.Success -> resolved.stream
                else -> {
                    val hasNextCandidate = StreamsRepository.skipAutoPlayStream(selectedStream)
                    if (!hasNextCandidate) {
                        resolved.toastMessage()?.let { NuvioToastController.show(it) }
                    }
                    if (!hasNextCandidate && resolved == DirectDebridPlayableResult.Stale) {
                        StreamsRepository.reload(
                            type = launch.type,
                            videoId = effectiveVideoId,
                            parentMetaId = launch.parentMetaId,
                            season = launch.seasonNumber,
                            episode = launch.episodeNumber,
                            manualSelection = launch.manualSelection,
                        )
                    }
                    return@LaunchedEffect
                }
            }
        } else {
            selectedStream
        }
        val sourceUrl = stream.playableDirectUrl
        if (sourceUrl == null && stream.needsLocalDebridResolve && stream.p2pInfoHash != null) {
            autoPlayHandled = true
            StreamAttemptStore.markPlayed(attemptContentKey(), selectedStream)
            requestOrOpenP2pStream(
                stream = stream,
                resolvedResumePositionMs = launch.resumePositionMs,
                resolvedResumeProgressFraction = launch.resumeProgressFraction,
                forceExternal = false,
                forceInternal = true,
                isAutoPlay = true,
            )
            StreamsRepository.consumeAutoPlay()
            return@LaunchedEffect
        }
        if (sourceUrl == null) {
            StreamsRepository.skipAutoPlayStream(selectedStream)
            return@LaunchedEffect
        }
        autoPlayHandled = true
        StreamAttemptStore.markPlayed(attemptContentKey(), selectedStream)
        val serverResumeMs = serverResumePositionMs(stream)
        // An engine link ends with its session, so it is never kept for reuse.
        if (playerSettings.streamReuseLastLinkEnabled && UsenetPlayback.isEngineUrl(sourceUrl)) {
            // The release is kept instead, to open again with today's providers.
            val cacheKey = StreamLinkCacheRepository.contentKey(
                type = launch.type,
                videoId = effectiveVideoId,
                parentMetaId = launch.parentMetaId,
                season = launch.seasonNumber,
                episode = launch.episodeNumber,
            )
            UsenetPlayback.rememberForReuse(cacheKey, selectedStream, resolveLaunchContentLanguage())
        }
        if (playerSettings.streamReuseLastLinkEnabled && stream.serverTarget == null && !UsenetPlayback.isEngineUrl(sourceUrl)) {
            val cacheKey = StreamLinkCacheRepository.contentKey(
                type = launch.type,
                videoId = effectiveVideoId,
                parentMetaId = launch.parentMetaId,
                season = launch.seasonNumber,
                episode = launch.episodeNumber,
            )
            StreamLinkCacheRepository.save(
                contentKey = cacheKey,
                url = sourceUrl,
                streamName = stream.streamLabel,
                addonName = stream.addonName,
                addonId = stream.addonId,
                requestHeaders = sanitizePlaybackHeaders(stream.behaviorHints.proxyHeaders?.request),
                responseHeaders = sanitizePlaybackResponseHeaders(stream.behaviorHints.proxyHeaders?.response),
                filename = stream.classificationFilename,
                videoHash = stream.behaviorHints.videoHash,
                videoSize = stream.behaviorHints.videoSize,
                infoHash = stream.p2pInfoHash,
                fileIdx = stream.p2pFileIdx,
                bingeGroup = stream.behaviorHints.bingeGroup,
                streamType = stream.streamType,
                contentLanguage = resolveLaunchContentLanguage(),
                addonLogo = stream.addonLogo,
                streamDescription = stream.streamSubtitle,
                releaseText = stream.classificationReleaseText,
                classificationHint = resolveLaunchClassification(stream).toHint(),
                clearKeys = stream.behaviorHints.clearKeys,
            )
        }
        val playerLaunch = PlayerLaunch(
            profileId = launch.profileId,
            title = launch.title,
            sourceUrl = sourceUrl,
            sourceHeaders = sanitizePlaybackHeaders(stream.behaviorHints.proxyHeaders?.request),
            sourceResponseHeaders = sanitizePlaybackResponseHeaders(stream.behaviorHints.proxyHeaders?.response),
            externalSubtitles = stream.externalSubtitles,
            streamType = stream.streamType,
            logo = launch.logo,
            poster = launch.poster,
            background = launch.background,
            seasonNumber = launch.seasonNumber,
            episodeNumber = launch.episodeNumber,
            episodeTitle = launch.episodeTitle,
            episodeThumbnail = launch.episodeThumbnail,
            streamTitle = stream.streamLabel,
            streamSubtitle = stream.streamSubtitle,
            bingeGroup = stream.behaviorHints.bingeGroup,
            pauseDescription = pauseDescription,
            providerName = stream.addonName,
            providerAddonId = stream.addonId,
            contentType = launch.type,
            videoId = effectiveVideoId,
            parentMetaId = launch.parentMetaId ?: effectiveVideoId,
            parentMetaType = launch.parentMetaType ?: launch.type,
            // No torrent fields: sourceUrl is a playable HTTP link here, and a torrent hash would
            // switch the player into P2P mode and wait on the engine forever. The hash for the
            // active-stream highlight is read from `stream`.
            initialPositionMs = serverResumeMs ?: launch.resumePositionMs ?: 0L,
            initialProgressFraction = launch.resumeProgressFraction.takeIf { serverResumeMs == null },
            subtitleExtras = SubtitleRequestExtras.from(stream.behaviorHints, sourceUrl),
            contentLanguage = resolveLaunchContentLanguage(),
            streamLaunchId = route.launchId,
            mediaContentType = resolveLaunchClassification(stream).type,
            classificationHint = resolveLaunchClassification(stream).toHint(),
            playbackOrigin = "auto_stream",
            sourceFilename = stream.classificationFilename,
            stream = stream,
            sourceAutoSelected = true,
        )
        if (externalPlayerSupported && playerSettings.externalPlayerEnabled && stream.serverTarget == null && stream.behaviorHints.clearKeys == null) {
            openExternalPlayback(playerLaunch)
            StreamsRepository.consumeAutoPlay()
            StreamsRepository.cancelLoading()
            return@LaunchedEffect
        }
        StreamsRepository.consumeAutoPlay()
        StreamsRepository.cancelLoading()
        autoPlayNavigationStarted = true
        val launchId = PlayerLaunchStore.put(playerLaunch)
        navController.navigate(PlayerRoute(launchId = launchId, title = playerLaunch.title)) {
            popUpTo<StreamRoute> { inclusive = true }
        }
    }

    if (!hasResolvedVideoId) {
        StreamLoadingScreen(
            visible = showLoadingScreen,
            launch = launch,
            state = StreamsUiState(),
            showStatus = playerSettings.showPlayerLoadingStatus,
            resolvingDebridStream = false,
            onBack = onBack,
        )
        if (showLoadingScreen && !isDesktop) return
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            // Hold the carried hero artwork while the episode resolves so the page never drops to blank.
            route.persistentHeroDetails?.backdrop?.let { carried ->
                DesktopStreamsBackdrop(
                    backdrop = launch.background ?: launch.poster,
                    carriedArtwork = carried,
                    hazeState = null,
                )
            }
            NuvioLoadingIndicator()
        }
        return
    }

    fun openSelectedStream(
        stream: StreamItem,
        resolvedResumePositionMs: Long?,
        resolvedResumeProgressFraction: Float?,
        forceExternal: Boolean,
        forceInternal: Boolean,
        saveForReuse: Boolean = true,
        startFromBeginning: Boolean = launch.startFromBeginning,
        recordAttempt: Boolean = true,
    ) {
        val playbackResume = StreamResumeState(resolvedResumePositionMs, resolvedResumeProgressFraction)
            .forPlayback(startFromBeginning)
        // Recorded as the card picked, before it is prepared or resolved into another link.
        if (recordAttempt) StreamAttemptStore.markPlayed(attemptContentKey(), stream)
        if (stream.needsUsenetPreparation) {
            if (preparingServerStream) return
            streamRouteScope.launch {
                preparingServerStream = true
                // With Automatic Usenet fallback on, a release that fails gives way to the next one shown.
                val prepared = try {
                    val session = UsenetPlayback.fallbackSession(stream, streamsUiState.allStreams)
                    UsenetPlayback.prepareWithFallback(session, stream, launch.seasonNumber, launch.episodeNumber) { message ->
                        usenetFallbackMessage = message
                    }.also {
                        if (saveForReuse && playerSettings.streamReuseLastLinkEnabled) {
                            // The release that opened, which fallback may have chosen in place of [stream].
                            val cacheKey = StreamLinkCacheRepository.contentKey(
                                type = launch.type,
                                videoId = effectiveVideoId,
                                parentMetaId = launch.parentMetaId,
                                season = launch.seasonNumber,
                                episode = launch.episodeNumber,
                            )
                            UsenetPlayback.rememberForReuse(cacheKey, session.current, resolveLaunchContentLanguage())
                        }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    NuvioToastController.show(UsenetPlayback.failureMessage(error))
                    return@launch
                } finally {
                    preparingServerStream = false
                    usenetFallbackMessage = null
                }
                openSelectedStream(
                    stream = prepared,
                    resolvedResumePositionMs = resolvedResumePositionMs,
                    resolvedResumeProgressFraction = resolvedResumeProgressFraction,
                    forceExternal = forceExternal,
                    forceInternal = forceInternal,
                    // An engine link ends with its session, so it is never kept for reuse.
                    saveForReuse = false,
                    startFromBeginning = startFromBeginning,
                    recordAttempt = false,
                )
            }
            return
        }
        if (stream.needsServerPreparation) {
            if (preparingServerStream) return
            streamRouteScope.launch {
                preparingServerStream = true
                val prepared = runCatching { ServerPlayback.prepare(stream) }
                    .onFailure { if (it is CancellationException) throw it }
                    .getOrElse { error ->
                        preparingServerStream = false
                        StreamAttemptStore.markPlayingFailed(attemptContentKey())
                        NuvioToastController.show(error.serverPlaybackMessage())
                        return@launch
                    }
                val serverResumeMs = serverResumePositionMs(prepared, startFromBeginning)
                preparingServerStream = false
                openSelectedStream(
                    stream = prepared,
                    resolvedResumePositionMs = serverResumeMs ?: playbackResume.positionMs,
                    resolvedResumeProgressFraction = playbackResume.progressFraction.takeIf { serverResumeMs == null },
                    forceExternal = false,
                    forceInternal = true,
                    startFromBeginning = startFromBeginning,
                    recordAttempt = false,
                )
            }
            return
        }
        if (DirectDebridPlaybackResolver.shouldResolveToPlayableStream(stream)) {
            if (resolvingDebridStream) return
            streamRouteScope.launch {
                resolvingDebridStream = true
                val resolved = DirectDebridPlaybackResolver.resolveToPlayableStream(
                    stream = stream,
                    season = launch.seasonNumber,
                    episode = launch.episodeNumber,
                )
                resolvingDebridStream = false
                when (resolved) {
                    is DirectDebridPlayableResult.Success -> openSelectedStream(
                        stream = resolved.stream,
                        resolvedResumePositionMs = playbackResume.positionMs,
                        resolvedResumeProgressFraction = playbackResume.progressFraction,
                        forceExternal = forceExternal,
                        forceInternal = forceInternal,
                        startFromBeginning = startFromBeginning,
                        recordAttempt = false,
                    )
                    else -> {
                        StreamAttemptStore.markPlayingFailed(attemptContentKey())
                        resolved.toastMessage()?.let { NuvioToastController.show(it) }
                        if (resolved == DirectDebridPlayableResult.Stale) {
                            StreamsRepository.reload(
                                type = launch.type,
                                videoId = effectiveVideoId,
                                parentMetaId = launch.parentMetaId,
                                season = launch.seasonNumber,
                                episode = launch.episodeNumber,
                                manualSelection = launch.manualSelection,
                            )
                        }
                    }
                }
            }
            return
        }
        if (stream.needsLocalDebridResolve && stream.p2pInfoHash != null) {
            requestOrOpenP2pStream(
                stream = stream,
                resolvedResumePositionMs = playbackResume.positionMs,
                resolvedResumeProgressFraction = playbackResume.progressFraction,
                forceExternal = forceExternal,
                forceInternal = forceInternal,
                isAutoPlay = false,
                startFromBeginning = startFromBeginning,
            )
            return
        }
        if (stream.youTubeIdToResolve != null) {
            if (resolvingYouTubeStream) return
            streamRouteScope.launch {
                resolvingYouTubeStream = true
                val resolved = YouTubeStreamResolver.Default.resolve(stream)
                resolvingYouTubeStream = false
                if (resolved == null) {
                    StreamAttemptStore.markPlayingFailed(attemptContentKey())
                    NuvioToastController.show(getString(Res.string.youtube_resolution_failed))
                    return@launch
                }
                openSelectedStream(
                    stream = resolved,
                    resolvedResumePositionMs = playbackResume.positionMs,
                    resolvedResumeProgressFraction = playbackResume.progressFraction,
                    forceExternal = forceExternal,
                    forceInternal = forceInternal,
                    startFromBeginning = startFromBeginning,
                    recordAttempt = false,
                    // The resolved URL expires after a few hours, so it isn't kept for reuse.
                    saveForReuse = false,
                )
            }
            return
        }
        if (stream.shouldOpenExternally) {
            val opened = stream.externalOpenUrl?.let { url -> openExternalStreamUrl(url) } == true
            if (opened) {
                StreamsRepository.cancelLoading()
            }
            return
        }
        val sourceUrl = stream.playableDirectUrl ?: return
        if (saveForReuse && playerSettings.streamReuseLastLinkEnabled && stream.serverTarget == null) {
            val cacheKey = StreamLinkCacheRepository.contentKey(
                type = launch.type,
                videoId = effectiveVideoId,
                parentMetaId = launch.parentMetaId,
                season = launch.seasonNumber,
                episode = launch.episodeNumber,
            )
            StreamLinkCacheRepository.save(
                contentKey = cacheKey,
                url = sourceUrl,
                streamName = stream.streamLabel,
                addonName = stream.addonName,
                addonId = stream.addonId,
                requestHeaders = sanitizePlaybackHeaders(stream.behaviorHints.proxyHeaders?.request),
                responseHeaders = sanitizePlaybackResponseHeaders(stream.behaviorHints.proxyHeaders?.response),
                filename = stream.classificationFilename,
                videoHash = stream.behaviorHints.videoHash,
                videoSize = stream.behaviorHints.videoSize,
                infoHash = stream.p2pInfoHash,
                fileIdx = stream.p2pFileIdx,
                bingeGroup = stream.behaviorHints.bingeGroup,
                streamType = stream.streamType,
                contentLanguage = resolveLaunchContentLanguage(),
                addonLogo = stream.addonLogo,
                streamDescription = stream.streamSubtitle,
                releaseText = stream.classificationReleaseText,
                classificationHint = resolveLaunchClassification(stream).toHint(),
                clearKeys = stream.behaviorHints.clearKeys,
            )
        }
        val playerLaunch = PlayerLaunch(
            profileId = launch.profileId,
            title = launch.title,
            sourceUrl = sourceUrl,
            sourceHeaders = sanitizePlaybackHeaders(stream.behaviorHints.proxyHeaders?.request),
            sourceResponseHeaders = sanitizePlaybackResponseHeaders(stream.behaviorHints.proxyHeaders?.response),
            externalSubtitles = stream.externalSubtitles,
            streamType = stream.streamType,
            logo = launch.logo,
            poster = launch.poster,
            background = launch.background,
            seasonNumber = launch.seasonNumber,
            episodeNumber = launch.episodeNumber,
            episodeTitle = launch.episodeTitle,
            episodeThumbnail = launch.episodeThumbnail,
            streamTitle = stream.streamLabel,
            streamSubtitle = stream.streamSubtitle,
            bingeGroup = stream.behaviorHints.bingeGroup,
            pauseDescription = pauseDescription,
            providerName = stream.addonName,
            providerAddonId = stream.addonId,
            contentType = launch.type,
            videoId = effectiveVideoId,
            parentMetaId = launch.parentMetaId ?: effectiveVideoId,
            parentMetaType = launch.parentMetaType ?: launch.type,
            // No torrent fields: sourceUrl is a playable HTTP link here, and a torrent hash would
            // switch the player into P2P mode and wait on the engine forever. The hash for the
            // active-stream highlight is read from `stream`.
            initialPositionMs = playbackResume.positionMs ?: 0L,
            initialProgressFraction = playbackResume.progressFraction,
            subtitleExtras = SubtitleRequestExtras.from(stream.behaviorHints, sourceUrl),
            contentLanguage = resolveLaunchContentLanguage(),
            streamLaunchId = route.launchId,
            mediaContentType = resolveLaunchClassification(stream).type,
            classificationHint = resolveLaunchClassification(stream).toHint(),
            playbackOrigin = "manual_stream",
            sourceFilename = stream.classificationFilename,
            stream = stream,
        )

        // External players cannot be handed ClearKey keys.
        if (!forceInternal && externalPlayerSupported && stream.behaviorHints.clearKeys == null && (forceExternal || playerSettings.externalPlayerEnabled)) {
            streamRouteScope.launch {
                openExternalPlayback(playerLaunch)
                StreamsRepository.cancelLoading()
            }
            return
        }

        val launchId = PlayerLaunchStore.put(playerLaunch)
        StreamsRepository.cancelLoading()
        navController.navigate(
            PlayerRoute(launchId = launchId, title = playerLaunch.title)
        )
    }

    LaunchedEffect(reuseNavigated) {
        if (reuseNavigated) {
            StreamsRepository.setOverlayVisible(false)
        }
    }

    val partyState by PartyRepository.state.collectAsStateWithLifecycle()
    val partyStream by PartyRepository.sharedStream.collectAsStateWithLifecycle()
    val party = partyState.party
    val contentKey = partyMediaKey(
        metaType = launch.parentMetaType ?: launch.type,
        metaId = launch.parentMetaId ?: effectiveVideoId,
        season = launch.seasonNumber,
        episode = launch.episodeNumber,
    )
    val partySource = party?.media?.takeIf { it.key == contentKey }?.source
    val partySourceLabel = stringResource(Res.string.party_source)
    val attemptsByContent by StreamAttemptStore.state.collectAsStateWithLifecycle()
    val streamAttempts = attemptsByContent[attemptContentKey()]
    val lastPlayedLabel = stringResource(Res.string.streams_last_played)
    val failedLabel = stringResource(Res.string.streams_failed)
    // The party source label wins when it marks the same card.
    val streamHighlight: (StreamItem) -> StreamHighlight? = remember(
        partySource, partySourceLabel, streamAttempts, lastPlayedLabel, failedLabel,
    ) {
        { stream ->
            if (partySource?.matches(stream) == true) {
                StreamHighlight(partySourceLabel)
            } else {
                when (streamAttempts?.markFor(stream)) {
                    StreamAttemptMark.Failed -> StreamHighlight(failedLabel, isError = true)
                    StreamAttemptMark.LastPlayed -> StreamHighlight(lastPlayedLabel)
                    null -> null
                }
            }
        }
    }
    val sharedLabel = stringResource(Res.string.party_shared_by, party?.member(party.hostMemberId)?.displayName.orEmpty())
    val isHost = party?.isHost == true
    val sharedStream = remember(partyStream, sharedLabel, isHost, contentKey) {
        partyStream
            ?.takeIf { !isHost && it.mediaKey == contentKey }
            ?.let { SharedStream(label = sharedLabel, stream = it.toStreamItem()) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CompositionLocalProvider(
            LocalStreamHighlight provides streamHighlight,
            LocalLastPlayedStreamKey provides streamAttempts?.lastPlayedKey,
            LocalSharedStream provides sharedStream,
            LocalStreamEpisodeStepper provides episodeStepper,
        ) {
            StreamsScreen(
                description = pauseDescription,
                showLoadingScreen = showLoadingScreen,
                carriedBackdrop = route.persistentHeroDetails?.backdrop,
                type = launch.type,
                videoId = effectiveVideoId,
                parentMetaId = launch.parentMetaId ?: effectiveVideoId,
                parentMetaType = launch.parentMetaType ?: launch.type,
                title = launch.title,
                logo = launch.logo,
                poster = launch.poster,
                background = launch.background,
                seasonNumber = launch.seasonNumber,
                episodeNumber = launch.episodeNumber,
                episodeTitle = launch.episodeTitle,
                episodeThumbnail = launch.episodeThumbnail,
                resumePositionMs = launch.resumePositionMs,
                resumeProgressFraction = launch.resumeProgressFraction,
                manualSelection = launch.manualSelection,
                startFromBeginning = launch.startFromBeginning,
                onStreamSelected = { stream, resolvedResumePositionMs, resolvedResumeProgressFraction, restartSelected ->
                    openSelectedStream(
                        stream = stream,
                        resolvedResumePositionMs = resolvedResumePositionMs,
                        resolvedResumeProgressFraction = resolvedResumeProgressFraction,
                        forceExternal = false,
                        forceInternal = false,
                        saveForReuse = stream != sharedStream?.stream,
                        startFromBeginning = restartSelected,
                    )
                },
                onStreamActionOpen = { stream, openExternally, resolvedResumePositionMs, resolvedResumeProgressFraction, restartSelected ->
                    openSelectedStream(
                        stream = stream,
                        resolvedResumePositionMs = resolvedResumePositionMs,
                        resolvedResumeProgressFraction = resolvedResumeProgressFraction,
                        forceExternal = openExternally,
                        forceInternal = !openExternally,
                        startFromBeginning = restartSelected,
                    )
                },
                onBack = onBack,
                modifier = Modifier.fillMaxSize(),
            )
        }
        pendingP2pStreamOpen?.let { pending ->
            P2pConsentDialog(
                onEnableP2p = {
                    P2pSettingsRepository.setP2pEnabled(true)
                    pendingP2pStreamOpen = null
                    openP2pStream(
                        stream = pending.stream,
                        resolvedResumePositionMs = pending.resumePositionMs,
                        resolvedResumeProgressFraction = pending.resumeProgressFraction,
                        replaceStreamRoute = pending.isAutoPlay,
                        startFromBeginning = pending.startFromBeginning,
                    )
                },
                onDismiss = {
                    if (pending.isAutoPlay) {
                        StreamsRepository.skipAutoPlayStream(pending.stream)
                        StreamsRepository.consumeAutoPlay()
                    }
                    pendingP2pStreamOpen = null
                },
            )
        }
        StreamLoadingScreen(
            visible = showLoadingScreen,
            launch = launch,
            state = streamsUiState.takeIf { it.requestToken == expectedStreamsRequestToken } ?: StreamsUiState(),
            showStatus = playerSettings.showPlayerLoadingStatus,
            resolvingDebridStream = resolvingDebridStream,
            resolvingYouTubeStream = resolvingYouTubeStream,
            onBack = onBack,
            preparingPlayback = preparingServerStream,
            preparingMessage = usenetFallbackMessage,
        )
    }
}
