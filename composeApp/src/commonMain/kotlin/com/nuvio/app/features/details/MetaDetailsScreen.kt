package com.nuvio.app.features.details

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import com.nuvio.app.core.ui.LocalFrostedGlassEnabled
import com.nuvio.app.core.ui.TrailerVolumeGesture
import com.nuvio.app.core.ui.remoteNavigationScrollToTop
import com.nuvio.app.core.ui.remoteNavigationTarget
import com.nuvio.app.core.ui.remoteNavigationGroup
import com.nuvio.app.core.ui.RemoteNavigationFocusDestination
import com.nuvio.app.core.ui.remoteNavigationDetailsEntry
import com.nuvio.app.core.ui.rememberRemotePrimaryFocus
import com.nuvio.app.core.ui.rememberRemoteNextSectionFocus
import com.nuvio.app.core.ui.BindRemotePrimaryFocusReveal
import com.nuvio.app.features.details.components.EnhancedDetailPage
import nuvio.composeapp.generated.resources.settings_meta_episodes
import nuvio.composeapp.generated.resources.meta_section_overview_title
import nuvio.composeapp.generated.resources.meta_section_details_title
import nuvio.composeapp.generated.resources.settings_meta_cast
import nuvio.composeapp.generated.resources.settings_meta_trailers
import nuvio.composeapp.generated.resources.meta_section_more_like_this_title
import nuvio.composeapp.generated.resources.settings_meta_comments
import com.nuvio.app.features.details.components.EnhancedLensTabRow
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.AnimatedVisibility
import com.nuvio.app.core.ui.PlatformBackHandler
import com.nuvio.app.features.details.components.EnhancedCinemaOverlay
import com.nuvio.app.features.details.components.EnhancedCompactHero
import com.nuvio.app.features.details.components.EnhancedCastGrid
import com.nuvio.app.features.details.components.EnhancedTrailerGrid
import com.nuvio.app.features.details.components.EnhancedPosterGrid
import com.nuvio.app.features.details.components.EnhancedReviewList
import com.nuvio.app.features.details.components.EnhancedLensHeaderActions
import com.nuvio.app.features.details.components.EnhancedLensTabReserve
import com.nuvio.app.features.details.components.LocalSeasonPosterPreview
import com.nuvio.app.features.details.components.SeasonPosterPreviewController
import com.nuvio.app.features.details.components.SeasonPosterPreviewOverlay
import com.nuvio.app.features.details.components.rememberSeasonPreviewScrollSuppressed
import com.nuvio.app.core.ui.remoteNavigationUp
import com.nuvio.app.core.ui.remoteNavigationDown
import com.nuvio.app.core.ui.remoteNavigationFocusDestination
import androidx.compose.foundation.layout.heightIn

import com.nuvio.app.features.anime.AnimeFillerSettingsRepository
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.Crossfade
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.togetherWith
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.PaddingValues
import com.nuvio.app.core.ui.NuvioLazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import com.nuvio.app.core.ui.nuvioConsumePointerEvents
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAddCheckCircle
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import com.nuvio.app.core.ui.NuvioLoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.nuvio.app.core.ui.HorizontalWheelEvents
import com.nuvio.app.core.ui.LocalRemoteNavigation
import com.nuvio.app.core.ui.excludeFromRemoteNavigation
import com.nuvio.app.core.ui.LocalHorizontalWheelEvents
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.nuvio.app.core.ui.navigationGlassSource
import androidx.compose.ui.draw.shadow
import com.nuvio.app.core.ui.NuvioTokens
import com.nuvio.app.core.ui.nuvio
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.core.ui.NuvioAsyncImage as AsyncImage
import co.touchlab.kermit.Logger
import com.nuvio.app.core.build.AppFeaturePolicy
import com.nuvio.app.core.build.TrailerPlaybackMode
import com.nuvio.app.core.format.formatReleaseDateForDisplay
import com.nuvio.app.core.network.NetworkCondition
import com.nuvio.app.core.network.NetworkStatusRepository
import com.nuvio.app.core.i18n.localizedEpisodeTitle
import com.nuvio.app.core.i18n.localizedSeasonEpisodeCode
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import com.nuvio.app.core.ui.ArtworkBackdrop
import com.nuvio.app.core.ui.rememberArtworkBackdrop
import com.nuvio.app.core.ui.LocalOnBackdrop
import com.nuvio.app.core.ui.AppPresenceState
import com.nuvio.app.core.ui.PresenceSnapshot
import com.nuvio.app.core.ui.desktopBackButtonStartPadding
import com.nuvio.app.core.ui.desktopBackButtonTopPadding
import com.nuvio.app.core.ui.NuvioBackButton
import com.nuvio.app.core.ui.NuvioDesktopVerticalScrollbar
import com.nuvio.app.core.ui.LocalDesktopSidebarContentInset
import com.nuvio.app.core.ui.LocalVerticalBarPadding
import com.nuvio.app.core.ui.verticalBarWidth
import com.nuvio.app.core.ui.NuvioActionMenu
import com.nuvio.app.core.ui.NuvioToastController
import com.nuvio.app.core.ui.ActionMenuInvocation
import com.nuvio.app.core.ui.ActionMenuInvocationHolder
import com.nuvio.app.core.ui.ActionMenuAction
import com.nuvio.app.features.remote.RemoteCardMenus
import com.nuvio.app.core.ui.desktopPageHorizontalPaddingForWidth
import com.nuvio.app.core.ui.nuvioDesktopDragScroll
import com.nuvio.app.core.ui.ScreenActivityEffect
import com.nuvio.app.core.ui.LocalScreenActive
import com.nuvio.app.core.ui.TrackingListPickerDialog
import com.nuvio.app.core.ui.nuvioSafeBottomPadding
import com.nuvio.app.core.ui.rememberHeroStretchState
import com.nuvio.app.core.ui.heroStretchOverscroll
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import com.nuvio.app.features.details.components.DetailActions
import com.nuvio.app.features.details.components.CommentDetailSheet
import com.nuvio.app.features.details.components.DetailAdditionalInfoSection
import com.nuvio.app.features.details.components.DetailCastSection
import com.nuvio.app.features.details.components.DetailCommentsSection
import com.nuvio.app.features.details.components.CinematicHeaderBackdrop
import com.nuvio.app.features.details.components.DetailFloatingHeader
import com.nuvio.app.features.details.components.DetailHero
import com.nuvio.app.features.details.components.DetailMetaInfo
import com.nuvio.app.features.details.components.DetailPosterRailSection
import com.nuvio.app.features.details.components.DetailProductionSection
import com.nuvio.app.features.details.components.DetailSeriesContent
import com.nuvio.app.features.details.components.DesktopDetailBackdrop
import com.nuvio.app.features.details.components.DesktopDetailHero
import com.nuvio.app.features.details.components.DetailSeriesListEpisode
import com.nuvio.app.features.details.components.DetailSeriesListHeader
import com.nuvio.app.features.details.components.DetailTrailersSection
import com.nuvio.app.features.details.components.SeasonWatchedActionMenu
import com.nuvio.app.features.details.components.RatingSheet
import com.nuvio.app.features.details.components.formatRating
import com.nuvio.app.features.details.components.ratingReference
import com.nuvio.app.features.details.components.rememberRatingState
import com.nuvio.app.features.details.components.TabletArtworkBackdropAlignment
import com.nuvio.app.features.details.components.TabletDetailBackdrop
import com.nuvio.app.features.details.components.TabletDetailHero
import com.nuvio.app.features.details.components.TrailerPlayerPopup
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.home.components.PersistentHeroBackdrop
import com.nuvio.app.features.home.components.PersistentHomeHero
import com.nuvio.app.features.mdblist.MdbListSettingsRepository
import com.nuvio.app.features.library.LibraryRepository
import com.nuvio.app.features.library.PendingTrackingMembershipRemoval
import com.nuvio.app.features.library.TrackingMembershipRemovalConfirmationHost
import com.nuvio.app.features.library.executeTrackingMembershipOperation
import com.nuvio.app.features.library.showTrackingMembershipRewriteFeedback
import com.nuvio.app.features.library.toLibraryItem
import com.nuvio.app.features.player.PlayerSettingsRepository
import com.nuvio.app.features.shuffle.EpisodeShuffleRepository
import com.nuvio.app.features.shuffle.EpisodeShuffleSheet
import com.nuvio.app.features.shuffle.ShuffleSurface
import com.nuvio.app.features.shuffle.rememberShuffleSave
import com.nuvio.app.features.shuffle.shufflePrimaryAction
import com.nuvio.app.features.profiles.ProfileRepository
import com.nuvio.app.features.streams.rememberPlaybackAvailability
import com.nuvio.app.features.streams.StreamAutoPlayPolicy
import com.nuvio.app.features.tmdb.TmdbSettingsRepository
import com.nuvio.app.features.tmdb.TmdbService
import com.nuvio.app.features.tmdb.originalTmdbImageUrl
import com.nuvio.app.features.trakt.TraktAuthRepository
import com.nuvio.app.features.trakt.TraktCommentReview
import com.nuvio.app.features.trakt.TraktCommentsRepository
import com.nuvio.app.features.trakt.TraktCommentsSettings
import com.nuvio.app.features.trakt.TraktConnectionMode
import com.nuvio.app.features.tracking.TrackingLibraryTab
import com.nuvio.app.features.tracking.TrackingMembershipApplyResult
import com.nuvio.app.features.tracking.toggleTrackingLibraryMembership
import com.nuvio.app.features.tracking.TrackingSettingsRepository
import com.nuvio.app.features.tracking.TrackingProviderId
import com.nuvio.app.features.tracking.TrackingRatings
import com.nuvio.app.features.trailer.resolvePreferredTrailerPlaybackSource
import com.nuvio.app.features.trailer.TrailerPlaybackSource
import com.nuvio.app.features.watched.WatchedRepository
import com.nuvio.app.features.watched.previousReleasedEpisodesBefore
import com.nuvio.app.features.watched.releasedPlayableEpisodes
import com.nuvio.app.features.watched.releasedEpisodesForSeason
import com.nuvio.app.features.watched.watchedItemKey
import com.nuvio.app.features.watchprogress.CurrentDateProvider
import com.nuvio.app.features.watchprogress.WatchProgressEntry
import com.nuvio.app.features.watchprogress.WatchProgressClock
import com.nuvio.app.features.watchprogress.WatchProgressRepository
import com.nuvio.app.features.watchprogress.buildPlaybackVideoId
import com.nuvio.app.features.watchprogress.ContinueWatchingPreferencesRepository
import com.nuvio.app.features.watching.application.WatchingActions
import com.nuvio.app.features.watching.application.WatchingState
import com.nuvio.app.isDesktop
import com.kmpalette.rememberDominantColorState
import com.kmpalette.extensions.painter.rememberPainterDominantColorState
import kotlinx.coroutines.delay
import com.nuvio.app.features.downloads.formatTimeLeft
import kotlinx.coroutines.launch
import nuvio.composeapp.generated.resources.*
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

private val watchedMarkerDiagnosticLog = Logger.withTag("WatchedMarkerDiag")
private const val DetailScrolledBackgroundDefaultMaxAlpha = 0.86f
private const val DetailScrolledBackgroundCinematicMaxAlpha = 0.36f
private const val DetailScrolledBackgroundFadeHeroFraction = 0.75f

internal fun detailScrolledBackgroundProgress(scrollOffsetPx: Float, heroHeightPx: Int): Float {
    if (scrollOffsetPx <= 0f || heroHeightPx <= 0) return 0f
    val fadeDistancePx = heroHeightPx * DetailScrolledBackgroundFadeHeroFraction
    return (scrollOffsetPx / fadeDistancePx).coerceIn(0f, 1f)
}

internal fun detailScrolledBackgroundAlpha(
    scrollOffsetPx: Float,
    heroHeightPx: Int,
    maxAlpha: Float = DetailScrolledBackgroundDefaultMaxAlpha,
): Float {
    return detailScrolledBackgroundProgress(scrollOffsetPx, heroHeightPx) * maxAlpha.coerceIn(0f, 1f)
}

@Composable
@OptIn(ExperimentalSharedTransitionApi::class)
internal fun MetaDetailsScreen(
    type: String,
    id: String,
    onBack: () -> Unit,
    onPlay: ((type: String, videoId: String, parentMetaId: String, parentMetaType: String, title: String, logo: String?, poster: String?, background: String?, seasonNumber: Int?, episodeNumber: Int?, episodeTitle: String?, episodeThumbnail: String?, pauseDescription: String?, resumePositionMs: Long?) -> Unit)? = null,
    onPlayManually: ((type: String, videoId: String, parentMetaId: String, parentMetaType: String, title: String, logo: String?, poster: String?, background: String?, seasonNumber: Int?, episodeNumber: Int?, episodeTitle: String?, episodeThumbnail: String?, pauseDescription: String?, resumePositionMs: Long?) -> Unit)? = null,
    onStartFromBeginning: ((type: String, videoId: String, parentMetaId: String, parentMetaType: String, title: String, logo: String?, poster: String?, background: String?, seasonNumber: Int?, episodeNumber: Int?, episodeTitle: String?, episodeThumbnail: String?, pauseDescription: String?, resumePositionMs: Long?) -> Unit)? = null,
    onOpenMeta: ((MetaPreview) -> Unit)? = null,
    onCastClick: ((MetaPerson, String?) -> Unit)? = null,
    onCompanyClick: ((MetaCompany, String) -> Unit)? = null,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    modifier: Modifier = Modifier,
    heroDetails: PersistentHeroDetails? = null,
) {
    val playbackAvailability = rememberPlaybackAvailability()
    val shuffleProfile by remember {
        EpisodeShuffleRepository.ensureLoaded()
        EpisodeShuffleRepository.uiState
    }.collectAsStateWithLifecycle()
    val shuffleProfileId = ProfileRepository.activeProfileId
    var shuffleVisit by remember(type, id, shuffleProfileId) { mutableStateOf(WatchProgressClock.nowEpochMs()) }
    var shuffleWasInactive by remember(type, id, shuffleProfileId) { mutableStateOf(false) }
    var showShuffle by remember(type, id, shuffleProfileId) { mutableStateOf(false) }
    ScreenActivityEffect(type, id, shuffleProfileId) { active ->
        if (active && shuffleWasInactive) shuffleVisit += 1
        shuffleWasInactive = !active
    }
    val uiState by MetaDetailsRepository.uiState.collectAsStateWithLifecycle()
    val active = LocalScreenActive.current
    val requestState = uiState.takeIf { it.requestKey == "$type:$id" }
    val displayedMeta = requestState?.meta
        ?: MetaDetailsRepository.peek(type, id)

    LaunchedEffect(displayedMeta?.name, displayedMeta?.poster, displayedMeta?.imdbId, displayedMeta?.id, id) {
        detailsPresenceSnapshot(id, displayedMeta)?.let(AppPresenceState::publish)
    }
    val metaScreenSettingsUiState by remember {
        MetaScreenSettingsRepository.ensureLoaded()
        MetaScreenSettingsRepository.uiState
    }.collectAsStateWithLifecycle()
    val mdbListSettings by remember {
        MdbListSettingsRepository.ensureLoaded()
        MdbListSettingsRepository.uiState
    }.collectAsStateWithLifecycle()
    val traktAuthUiState by remember {
        TraktAuthRepository.ensureLoaded()
        TraktAuthRepository.uiState
    }.collectAsStateWithLifecycle()
    val trackingSettingsUiState by remember {
        TrackingSettingsRepository.ensureLoaded()
        TrackingSettingsRepository.uiState
    }.collectAsStateWithLifecycle()
    val tmdbSettingsUiState by remember {
        TmdbSettingsRepository.ensureLoaded()
        TmdbSettingsRepository.uiState
    }.collectAsStateWithLifecycle()
    val libraryUiState by remember {
        LibraryRepository.ensureLoaded()
        LibraryRepository.uiState
    }.collectAsStateWithLifecycle()
    val watchedUiState by remember {
        WatchedRepository.ensureLoaded()
        WatchedRepository.uiState
    }.collectAsStateWithLifecycle()
    val fullyWatchedSeriesKeys by WatchedRepository.fullyWatchedSeriesKeys.collectAsStateWithLifecycle()
    val watchProgressUiState by remember {
        WatchProgressRepository.ensureLoaded()
        WatchProgressRepository.uiState
    }.collectAsStateWithLifecycle()
    val progressByVideoId = remember(watchProgressUiState.entries, id) {
        watchProgressUiState.byVideoIdForContent(id)
    }
    val playerSettingsUiState by remember {
        PlayerSettingsRepository.ensureLoaded()
        PlayerSettingsRepository.uiState
    }.collectAsStateWithLifecycle()
    val networkStatusUiState by NetworkStatusRepository.uiState.collectAsStateWithLifecycle()
    var autoLoadAttempted by remember(type, id) { mutableStateOf(false) }
    var observedOfflineState by remember(type, id) { mutableStateOf(false) }
    var selectedEpisodeForActions by remember(type, id) { mutableStateOf<MetaVideo?>(null) }
    var selectedEpisodeMenuInvocation by remember(type, id) { mutableStateOf<ActionMenuInvocation?>(null) }
    var primaryPlayMenu by remember(type, id) { mutableStateOf<Pair<ActionMenuInvocation, List<ActionMenuAction>>?>(null) }
    var episodeToRate by remember(type, id) { mutableStateOf<MetaVideo?>(null) }
    val episodeOverlayHazeState = rememberHazeState()
    var selectedSeasonForActions by remember(type, id) { mutableStateOf<Int?>(null) }
    var selectedSeasonMenuInvocation by remember(type, id) { mutableStateOf<ActionMenuInvocation?>(null) }
    val openEpisodeActions: (MetaVideo) -> Unit = { video ->
        primaryPlayMenu = null
        selectedSeasonForActions = null
        selectedSeasonMenuInvocation = null
        selectedEpisodeMenuInvocation = ActionMenuInvocationHolder.consume()
        selectedEpisodeForActions = video
    }
    val openSeasonActions: (Int) -> Unit = { season ->
        primaryPlayMenu = null
        selectedEpisodeForActions = null
        selectedEpisodeMenuInvocation = null
        selectedSeasonMenuInvocation = ActionMenuInvocationHolder.consume()
        selectedSeasonForActions = season
    }
    val commentsEnabled by remember {
        TraktCommentsSettings.ensureLoaded()
        TraktCommentsSettings.enabled
    }.collectAsStateWithLifecycle()
    val isFillerEnabled by remember {
        AnimeFillerSettingsRepository.ensureLoaded()
        AnimeFillerSettingsRepository.enabled
    }.collectAsStateWithLifecycle()
    val hideFillerEpisodes by remember {
        AnimeFillerSettingsRepository.ensureLoaded()
        AnimeFillerSettingsRepository.hideFillers
    }.collectAsStateWithLifecycle()
    var comments by remember(type, id) { mutableStateOf<List<TraktCommentReview>>(emptyList()) }
    var commentsCurrentPage by remember(type, id) { mutableIntStateOf(0) }
    var commentsPageCount by remember(type, id) { mutableIntStateOf(0) }
    var isCommentsLoading by remember(type, id) { mutableStateOf(false) }
    var isCommentsLoadingMore by remember(type, id) { mutableStateOf(false) }
    var commentsError by remember(type, id) { mutableStateOf<String?>(null) }
    var selectedComment by remember(type, id) { mutableStateOf<TraktCommentReview?>(null) }
    val detailsScope = rememberCoroutineScope()
    var showLibraryListPicker by remember(type, id) { mutableStateOf(false) }
    var pickerTabs by remember(type, id) { mutableStateOf<List<TrackingLibraryTab>>(emptyList()) }
    var pickerMembership by remember(type, id) { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    var pickerPending by remember(type, id) { mutableStateOf(false) }
    var pickerError by remember(type, id) { mutableStateOf<String?>(null) }
    var pendingTrackingRemoval by remember(type, id) {
        mutableStateOf<PendingTrackingMembershipRemoval?>(null)
    }
    val trackingListsUpdateFailedMessage = stringResource(Res.string.tracking_lists_update_failed)
    var episodeImdbRatings by remember(type, id) { mutableStateOf<Map<Pair<Int, Int>, Double>>(emptyMap()) }
    var deferredMetaWorkAllowed by remember(type, id) { mutableStateOf(false) }

    LaunchedEffect(
        displayedMeta?.id,
        displayedMeta?.type,
        displayedMeta?.name,
        displayedMeta?.videos,
        watchedUiState.items,
        watchedUiState.isLoaded,
        watchedUiState.hasLoadedRemoteItems,
        fullyWatchedSeriesKeys,
        watchProgressUiState.entries,
        trackingSettingsUiState.watchProgressSource,
    ) {
        val meta = displayedMeta ?: return@LaunchedEffect
        val watchedSnapshot = watchedUiState
        val fullyWatchedSnapshot = fullyWatchedSeriesKeys
        val progressSnapshot = progressByVideoId
        val progressSource = trackingSettingsUiState.watchProgressSource
        withContext(Dispatchers.Default) {
            watchedMarkerDiagnosticLog.i {
                val posterKey = watchedItemKey(meta.type, meta.id)
                val expectedEpisodeKeys = meta.videos.map { episode ->
                    watchedItemKey(meta.type, meta.id, episode.season, episode.episode)
                }
                val matchedEpisodeKeys = expectedEpisodeKeys.filter(watchedSnapshot.watchedKeys::contains)
                val completedProgressMatches = meta.videos.count { episode ->
                    val videoId = buildPlaybackVideoId(
                        parentMetaId = meta.id,
                        seasonNumber = episode.season,
                        episodeNumber = episode.episode,
                        fallbackVideoId = episode.id,
                    )
                    progressSnapshot[videoId]?.isEffectivelyCompleted == true
                }
                val directItemKeys = watchedSnapshot.items
                    .asSequence()
                    .filter { item -> item.id == meta.id }
                    .take(10)
                    .joinToString(separator = ",") { item ->
                        watchedItemKey(item.type, item.id, item.season, item.episode)
                    }
                val titleCandidateKeys = watchedSnapshot.items
                    .asSequence()
                    .filter { item -> item.name.equals(meta.name, ignoreCase = true) }
                    .take(10)
                    .joinToString(separator = ",") { item ->
                        watchedItemKey(item.type, item.id, item.season, item.episode)
                    }
                "marker state requestedSource=$progressSource " +
                        "content=${meta.type}:${meta.id} repositoryLoaded=${watchedSnapshot.isLoaded} " +
                        "remoteLoaded=${watchedSnapshot.hasLoadedRemoteItems} repositoryItems=${watchedSnapshot.items.size} " +
                        "posterKey=$posterKey posterInWatched=${posterKey in watchedSnapshot.watchedKeys} " +
                        "posterInFullyWatched=${posterKey in fullyWatchedSnapshot} videos=${meta.videos.size} " +
                        "episodeMarkerMatches=${matchedEpisodeKeys.size} completedProgressMatches=$completedProgressMatches " +
                        "directItemKeys=[$directItemKeys] titleCandidateKeys=[$titleCandidateKeys] " +
                        "expectedEpisodeKeys=[${expectedEpisodeKeys.take(10).joinToString(",")}] " +
                        "repositoryKeySample=[${watchedSnapshot.watchedKeys.take(10).joinToString(",")}]"
            }
        }
    }

    val shouldShowComments = commentsEnabled &&
        traktAuthUiState.mode == TraktConnectionMode.CONNECTED &&
        displayedMeta != null &&
        displayedMeta.type.lowercase().let { it == "movie" || it == "series" || it == "show" || it == "tv" }

    LaunchedEffect(displayedMeta?.id) {
        deferredMetaWorkAllowed = false
        if (displayedMeta != null) {
            delay(250)
            deferredMetaWorkAllowed = true
        }
    }

    LaunchedEffect(displayedMeta?.id, shouldShowComments, deferredMetaWorkAllowed) {
        if (displayedMeta == null || !shouldShowComments) {
            comments = emptyList()
            commentsCurrentPage = 0
            commentsPageCount = 0
            commentsError = null
            return@LaunchedEffect
        }
        if (!deferredMetaWorkAllowed) return@LaunchedEffect
        isCommentsLoading = true
        commentsError = null
        try {
            val result = TraktCommentsRepository.getCommentsPage(displayedMeta, page = 1)
            comments = result.items
            commentsCurrentPage = result.currentPage
            commentsPageCount = result.pageCount
        } catch (e: Exception) {
            commentsError = e.message ?: getString(Res.string.details_comments_load_failed)
        }
        isCommentsLoading = false
    }

    LaunchedEffect(
        type,
        id,
        displayedMeta?.id,
        displayedMeta?.type,
        displayedMeta?.imdbId,
        displayedMeta?.videos,
        deferredMetaWorkAllowed,
        metaScreenSettingsUiState.episodeRatingsVisibility,
    ) {
        if (!metaScreenSettingsUiState.episodeRatingsVisibility.showRatings) {
            episodeImdbRatings = emptyMap()
            return@LaunchedEffect
        }
        val metaForRatings = displayedMeta
        if (!deferredMetaWorkAllowed) return@LaunchedEffect
        if (metaForRatings == null || !metaForRatings.isSeriesLikeForEpisodeRatings()) {
            episodeImdbRatings = emptyMap()
            return@LaunchedEffect
        }

        val imdbId = extractImdbId(metaForRatings.id)
            ?: extractImdbId(id)
            ?: extractImdbId(metaForRatings.imdbId)
        val tmdbId = extractTmdbId(metaForRatings.id)
            ?: extractTmdbId(id)
            ?: TmdbService.ensureTmdbId(metaForRatings.id, metaForRatings.type, fallbackImdbId = metaForRatings.imdbId)?.toIntOrNull()
            ?: TmdbService.ensureTmdbId(id, type, fallbackImdbId = metaForRatings.imdbId)?.toIntOrNull()

        if (imdbId == null && tmdbId == null) {
            episodeImdbRatings = emptyMap()
            return@LaunchedEffect
        }

        episodeImdbRatings = ImdbEpisodeRatingsRepository.getEpisodeRatings(
            imdbId = imdbId,
            tmdbId = tmdbId,
            addonEpisodes = metaForRatings.videos.map { AddonEpisodeAirDate(it.season, it.episode, it.released) },
        )
    }

    LaunchedEffect(active, type, id, displayedMeta, requestState?.isLoading, autoLoadAttempted) {
        if (active && (!autoLoadAttempted || requestState == null) && displayedMeta == null && requestState?.isLoading != true) {
            autoLoadAttempted = true
            MetaDetailsRepository.load(type, id)
        }
    }

    LaunchedEffect(
        active,
        type,
        id,
        displayedMeta?.id,
        requestState?.isLoading,
        trackingSettingsUiState.moreLikeThisSource,
        traktAuthUiState.mode,
        tmdbSettingsUiState.enabled,
        tmdbSettingsUiState.useMoreLikeThis,
        tmdbSettingsUiState.language,
        mdbListSettings,
        isFillerEnabled,
    ) {
        if (active && displayedMeta != null && requestState?.isLoading != true) {
            MetaDetailsRepository.load(type, id)
        }
    }

    LaunchedEffect(active, networkStatusUiState.condition, displayedMeta, requestState?.isLoading, type, id) {
        if (!active) return@LaunchedEffect
        when (networkStatusUiState.condition) {
            NetworkCondition.NoInternet,
            NetworkCondition.ServersUnreachable,
            -> {
                observedOfflineState = true
            }

            NetworkCondition.Online -> {
                if (!observedOfflineState) return@LaunchedEffect
                observedOfflineState = false
                if (displayedMeta == null && requestState?.isLoading != true) {
                    MetaDetailsRepository.load(type, id)
                }
            }

            NetworkCondition.Unknown,
            NetworkCondition.Checking,
            -> Unit
        }
    }

    Box(
        modifier = modifier
            .remoteNavigationDetailsEntry(rememberRows = metaScreenSettingsUiState.episodeCardStyle == MetaEpisodeCardStyle.Enhanced)
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Independent background for in-page glass; never captures the scrolling controls or video.
        Box(Modifier.matchParentSize().navigationGlassSource(zIndex = -1f).background(MaterialTheme.colorScheme.background))
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (LocalFrostedGlassEnabled.current &&
                        (selectedEpisodeMenuInvocation != null || selectedSeasonMenuInvocation != null || primaryPlayMenu != null)) {
                        Modifier.hazeSource(state = episodeOverlayHazeState)
                    } else {
                        Modifier
                    },
                )
                .background(MaterialTheme.colorScheme.background),
        ) {
            val carriedBackdrop = heroDetails?.backdrop
            // While meta loads, a carried hero (Home's persistent hero, Shuffle) shows its artwork under its own light
            // scrim. Without this the page's opaque backdrop and heavier scrims cut in over it once meta arrives,
            // after the navigation fade has already finished; instead they fade in over the carried frame.
            val carriedBackdropReveal = remember(type, id) {
                Animatable(if (displayedMeta == null && carriedBackdrop != null) 0f else 1f)
            }
            val carriedBackdropRevealing by remember(carriedBackdropReveal) { derivedStateOf { carriedBackdropReveal.value < 1f } }
            // A carried entry already fades its backdrop here, so the page-wide content reveal skips the backdrop:
            // stacking both multiplied their slow starts and the overlay crept in late.
            val carriedEntry = remember(carriedBackdropReveal) { carriedBackdropReveal.value < 1f }
            LaunchedEffect(carriedBackdropReveal, displayedMeta != null) {
                if (displayedMeta != null && carriedBackdropReveal.value < 1f) {
                    // Decelerating so the change shows on the first frame, even behind the heavy first composition.
                    carriedBackdropReveal.animateTo(1f, tween(300, easing = NuvioTokens.Motion.decelerate))
                }
            }
            val carriedRevealModifier = Modifier.graphicsLayer { alpha = carriedBackdropReveal.value }
            if (carriedBackdrop != null && (displayedMeta == null || carriedBackdropRevealing)) {
                BoxWithConstraints(Modifier.matchParentSize()) {
                    // Same layout test as the loaded page: the enhanced stage takes its flat overlay with the
                    // navigation fade instead of waiting for meta, so meta's arrival swaps like for like.
                    val enhancedStage = ((isDesktop && maxWidth >= 1000.dp) || maxWidth >= 720.dp) &&
                        metaScreenSettingsUiState.episodeCardStyle == MetaEpisodeCardStyle.Enhanced
                    if (enhancedStage) {
                        com.nuvio.app.features.details.components.EnhancedCarriedBackdrop(carriedBackdrop, Modifier.fillMaxSize())
                    } else {
                        PersistentHeroBackdrop(carriedBackdrop, Modifier.fillMaxSize())
                    }
                }
            }
            when {
            displayedMeta == null && requestState?.errorMessage == null -> {
                 val preview = heroDetails?.preview
                 if (preview != null) {
                     PersistentHeroDetailsPlaceholder(
                         preview = preview,
                         heroDetails = heroDetails,
                         settings = metaScreenSettingsUiState,
                         isMdbListActive = mdbListSettings.isActive,
                         modifier = Modifier.matchParentSize(),
                     )
                 } else {
                     NuvioLoadingIndicator(modifier = Modifier.align(Alignment.Center))
                 }
            }

            displayedMeta == null -> {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.details_failed_to_load),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = when (networkStatusUiState.condition) {
                            NetworkCondition.NoInternet -> stringResource(Res.string.details_check_connection)
                            NetworkCondition.ServersUnreachable -> stringResource(Res.string.details_servers_unreachable)
                            else -> requestState?.errorMessage.orEmpty()
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            NetworkStatusRepository.requestRefresh(force = true)
                            MetaDetailsRepository.load(type, id)
                        },
                     modifier = Modifier.remoteNavigationTarget(shape = androidx.compose.material3.ButtonDefaults.shape)) {
                        Text(stringResource(Res.string.action_retry))
                    }
                }
            }

            displayedMeta != null -> {
                val preview = heroDetails?.preview
                val meta = remember(displayedMeta, preview, mdbListSettings.isActive) {
                    if (preview == null) displayedMeta else displayedMeta.copy(
                        logo = displayedMeta.logo?.takeIf { it.isNotBlank() } ?: preview.logo,
                        description = displayedMeta.description?.takeIf { it.isNotBlank() } ?: preview.description,
                        releaseInfo = displayedMeta.releaseInfo?.takeIf { it.isNotBlank() } ?: preview.releaseInfo,
                        runtime = displayedMeta.runtime?.takeIf { it.isNotBlank() } ?: preview.runtime,
                        ageRating = displayedMeta.ageRating?.takeIf { it.isNotBlank() } ?: preview.ageRating,
                        status = displayedMeta.status?.takeIf { it.isNotBlank() } ?: preview.status,
                        language = displayedMeta.language?.takeIf { it.isNotBlank() } ?: preview.language,
                        genres = displayedMeta.genres.ifEmpty { preview.genres },
                        imdbRating = displayedMeta.imdbRating?.takeIf { it.isNotBlank() } ?: preview.imdbRating,
                        externalRatings = displayedMeta.externalRatings.ifEmpty {
                            if (mdbListSettings.isActive) preview.externalRatings else emptyList()
                        },
                    )
                }
                if (metaScreenSettingsUiState.episodeCardStyle == MetaEpisodeCardStyle.Enhanced) {
                    com.nuvio.app.features.details.components.PreloadSeasonPosterHoverPreviews(meta)
                }
                val metaPreview = remember(meta) { meta.toMetaPreview() }
                val todayIsoDate = CurrentDateProvider.todayIsoDate()
                val isSaved = remember(
                    libraryUiState.items,
                    libraryUiState.sections,
                    libraryUiState.sourceMode,
                    meta.id,
                    meta.type,
                ) {
                    LibraryRepository.isSaved(meta.id, meta.type)
                }
                val isWatched = remember(watchedUiState.watchedKeys, fullyWatchedSeriesKeys, metaPreview) {
                    WatchingState.isPosterWatched(
                        watchedKeys = watchedUiState.watchedKeys,
                        item = metaPreview,
                        fullyWatchedSeriesKeys = fullyWatchedSeriesKeys,
                    )
                }
                val openLibraryListPicker = remember(meta) {
                    {
                        val libraryItem = meta.toLibraryItem(savedAtEpochMs = 0L)
                        pickerTabs = LibraryRepository.libraryListTabs(libraryItem)
                        pickerMembership = pickerTabs.associate { it.key to false }
                        pickerPending = true
                        pickerError = null
                        showLibraryListPicker = true
                        detailsScope.launch {
                            runCatching {
                                val snapshot = LibraryRepository.getMembershipSnapshot(libraryItem)
                                val tabs = LibraryRepository.libraryListTabs(libraryItem)
                                pickerTabs = tabs
                                pickerMembership = tabs.associate { tab ->
                                    tab.key to (snapshot[tab.key] == true)
                                }
                            }.onFailure { error ->
                                pickerError = error.message ?: getString(Res.string.trakt_lists_load_failed)
                            }
                            pickerPending = false
                        }
                        Unit
                    }
                }
                val toggleSaved = remember(meta, trackingListsUpdateFailedMessage) {
                    {
                        val item = meta.toLibraryItem(savedAtEpochMs = 0L)
                        detailsScope.launch {
                            val toggleMembership: suspend (Set<TrackingProviderId>) ->
                                TrackingMembershipApplyResult = { confirmedProviders ->
                                LibraryRepository.toggleSaved(
                                    item = item,
                                    confirmedRemovalProviders = confirmedProviders,
                                )
                            }
                            executeTrackingMembershipOperation(
                                operation = { toggleMembership(emptySet()) },
                                onSuccess = { result ->
                                    if (result.requiresRemovalConfirmation) {
                                        pendingTrackingRemoval = PendingTrackingMembershipRemoval(
                                            itemTitle = item.name,
                                            confirmations = result.requiredRemovalConfirmations,
                                            retry = toggleMembership,
                                            onApplied = ::showTrackingMembershipRewriteFeedback,
                                            onFailure = { error ->
                                                NuvioToastController.show(
                                                    error.message ?: trackingListsUpdateFailedMessage,
                                                )
                                            },
                                        )
                                    } else {
                                        showTrackingMembershipRewriteFeedback(result)
                                    }
                                },
                                onFailure = { error ->
                                    NuvioToastController.show(
                                        error.message ?: trackingListsUpdateFailedMessage,
                                    )
                                },
                            )
                        }
                        Unit
                    }
                }
                val toggleWatched = remember(metaPreview) {
                    {
                        detailsScope.launch {
                            WatchingActions.togglePosterWatched(metaPreview)
                        }
                        Unit
                    }
                }
                LaunchedEffect(meta.id, meta.type, watchProgressUiState.hasLoadedRemoteProgress) {
                    if (meta.type.lowercase() in setOf("series", "show", "tv", "tvshow")) {
                        WatchProgressRepository.refreshEpisodeProgress(meta.id)
                    }
                }
                LaunchedEffect(
                    meta.id,
                    meta.type,
                    todayIsoDate,
                    watchedUiState.isLoaded,
                    watchProgressUiState.hasLoadedRemoteProgress,
                    watchedUiState.watchedKeys,
                    watchProgressUiState.entries,
                ) {
                    if (watchedUiState.isLoaded && watchProgressUiState.hasLoadedRemoteProgress) {
                        WatchingActions.reconcileSeriesWatchedState(
                            meta = meta,
                            todayIsoDate = todayIsoDate,
                        )
                    }
                }
                val movieProgress = progressByVideoId[meta.id]
                    ?.takeUnless { it.isCompleted }
                val cwPrefs by ContinueWatchingPreferencesRepository.uiState.collectAsStateWithLifecycle()
                val shuffleSettings = shuffleProfile.settings(meta.id, meta.type)
                val hasShuffleEpisodes = remember(meta.videos) {
                    meta.videos.any { (it.season ?: 0) > 0 && (it.episode ?: 0) > 0 }
                }
                val showShuffleButton = shuffleProfile.available &&
                    meta.type.lowercase() in setOf("series", "tv", "show", "tvshow") &&
                    (shuffleSettings.enabled || hasShuffleEpisodes)
                val saveShuffle = rememberShuffleSave(meta.id, shuffleProfileId, shuffleSettings)
                val seriesAction = remember(watchProgressUiState.entries, watchedUiState.items, meta, todayIsoDate, cwPrefs.upNextFromFurthestEpisode, watchedUiState.watchedKeys, shuffleSettings, shuffleVisit, shuffleProfileId) {
                    if (shuffleSettings.enabled) meta.shufflePrimaryAction(
                        profileId = shuffleProfileId,
                        settings = shuffleSettings,
                        entries = watchProgressUiState.entries,
                        watchedKeys = watchedUiState.watchedKeys,
                        visit = shuffleVisit,
                    ) else {
                        EpisodeShuffleRepository.shuffle.clearSelection(shuffleProfileId, meta.id, ShuffleSurface.DETAIL)
                        meta.seriesPrimaryAction(
                            entries = watchProgressUiState.entries,
                            watchedItems = watchedUiState.items,
                            todayIsoDate = todayIsoDate,
                            preferFurthestEpisode = cwPrefs.upNextFromFurthestEpisode,
                            watchedKeys = watchedUiState.watchedKeys,
                            allowRewatch = true,
                        )
                    }
                }
                val seriesActionVideo = remember(seriesAction, meta.id, meta.videos) {
                    val action = seriesAction ?: return@remember null
                    meta.videos.firstOrNull { video ->
                        if (action.seasonNumber != null && action.episodeNumber != null) {
                            video.season == action.seasonNumber &&
                                video.episode == action.episodeNumber
                        } else {
                            buildPlaybackVideoId(
                                parentMetaId = meta.id,
                                seasonNumber = video.season,
                                episodeNumber = video.episode,
                                fallbackVideoId = video.id,
                            ) == action.videoId || video.id == action.videoId
                        }
                    }
                }
                val seriesPauseDescription = remember(seriesActionVideo) {
                    seriesActionVideo?.overview
                }
                val seriesStreamVideoId = remember(seriesAction, seriesActionVideo) {
                    val action = seriesAction ?: return@remember null
                    seriesActionVideo?.id?.takeIf { it.isNotBlank() } ?: action.videoId
                }
                val hasEpisodes = meta.videos.any { it.season != null || it.episode != null }
                val shouldHideFillers = isFillerEnabled && hideFillerEpisodes

                val episodeListGroupedEpisodes = remember(
                    meta.videos,
                    meta.type,
                    metaScreenSettingsUiState.episodeCardStyle,
                    shouldHideFillers,
                ) {
                    if (metaScreenSettingsUiState.episodeCardStyle == MetaEpisodeCardStyle.List) {
                        meta.groupedEpisodesForDisplay(hideFillerEpisodes = shouldHideFillers)
                    } else {
                        emptyMap()
                    }
                }
                val episodeListSeasons = remember(episodeListGroupedEpisodes) {
                    episodeListGroupedEpisodes.keys.sortedBy(::seasonSortKey)
                }
                var selectedEpisodeListSeason by rememberSaveable(meta.id) {
                    mutableStateOf<Int?>(null)
                }
                val defaultEpisodeListSeason = seriesAction?.seasonNumber
                    ?.takeIf { it in episodeListGroupedEpisodes }
                    ?: episodeListSeasons.firstOrNull()
                val currentEpisodeListSeason = selectedEpisodeListSeason
                    ?.takeIf { it in episodeListGroupedEpisodes }
                    ?: defaultEpisodeListSeason
                val hasProductionSection = remember(meta) {
                    meta.productionCompanies.isNotEmpty() || meta.networks.isNotEmpty()
                }
                val hasAdditionalInfoSection = remember(meta) {
                    meta.status != null ||
                        meta.releaseInfo != null ||
                        meta.runtime != null ||
                        meta.ageRating != null ||
                        meta.country != null ||
                        meta.language != null
                }
                val hasCollectionSection = remember(meta) {
                    meta.collectionName != null && meta.collectionItems.isNotEmpty()
                }
                val hasMoreLikeThisSection = remember(meta) {
                    meta.moreLikeThis.isNotEmpty()
                }
                val hasTrailersSection = remember(meta) {
                    meta.trailers.isNotEmpty()
                }
                val uriHandler = LocalUriHandler.current
                val trailerPlaybackMode = AppFeaturePolicy.trailerPlaybackMode
                val inAppTrailerPlaybackEnabled = trailerPlaybackMode == TrailerPlaybackMode.IN_APP
                val trailerScope = rememberCoroutineScope()
                var selectedTrailer by remember(meta.id) { mutableStateOf<MetaTrailer?>(null) }
                var trailerPlaybackSource by remember(meta.id) { mutableStateOf<TrailerPlaybackSource?>(null) }
                var trailerLoading by remember(meta.id) { mutableStateOf(false) }
                var trailerErrorMessage by remember(meta.id) { mutableStateOf<String?>(null) }
                var trailerRequestToken by remember(meta.id) { mutableIntStateOf(0) }
                var isLeavingDetails by remember(meta.id) { mutableStateOf(false) }
                val heroTrailerCandidate = remember(meta.trailers) {
                    selectHeroTrailer(
                        meta.trailers.filter { AppFeaturePolicy.youTubeTrailerPlaybackEnabled || it.url != null },
                    )
                }
                val heroTrailerPlaybackEnabled = AppFeaturePolicy.heroTrailerPlaybackSupported &&
                    inAppTrailerPlaybackEnabled &&
                    metaScreenSettingsUiState.heroTrailerPlayback
                // The hero's play/stop toggle stays visible while autoplay is off so it can be turned back on.
                val heroTrailerToggleAvailable = AppFeaturePolicy.heroTrailerPlaybackSupported &&
                    inAppTrailerPlaybackEnabled &&
                    heroTrailerCandidate != null &&
                    !isLeavingDetails
                var heroTrailerPlaybackSource by remember(meta.id, heroTrailerCandidate?.id) { mutableStateOf<TrailerPlaybackSource?>(null) }
                var heroTrailerReady by remember(meta.id, heroTrailerCandidate?.id) { mutableStateOf(false) }
                var heroTrailerFinished by remember(meta.id, heroTrailerCandidate?.id) { mutableStateOf(false) }
                val heroTrailerMuted by HeroTrailerAudioState.muted.collectAsStateWithLifecycle()
                LaunchedEffect(
                    heroTrailerPlaybackEnabled,
                    heroTrailerCandidate?.id,
                    heroTrailerCandidate?.key,
                    deferredMetaWorkAllowed,
                ) {
                    heroTrailerPlaybackSource = null
                    heroTrailerReady = false
                    heroTrailerFinished = false
                    if (!deferredMetaWorkAllowed || !heroTrailerPlaybackEnabled || heroTrailerCandidate == null) {
                        return@LaunchedEffect
                    }
                    val resolvedSource = heroTrailerCandidate.url?.let { url ->
                        TrailerPlaybackSource(videoUrl = url)
                    } ?: runCatching {
                        resolvePreferredTrailerPlaybackSource(heroTrailerCandidate.youtubePlaybackUrl())
                    }.getOrNull()
                    if (resolvedSource == null) {
                        heroTrailerFinished = true
                    } else {
                        heroTrailerPlaybackSource = resolvedSource
                    }
                }
                val onBackFromDetails: () -> Unit = {
                    isLeavingDetails = true
                    heroTrailerReady = false
                    heroTrailerFinished = true
                    onBack()
                }
                val resolveTrailer: (MetaTrailer) -> Unit = remember(meta.id, trailerPlaybackMode, uriHandler) {
                    { trailer ->
                        val youtubeUrl = trailer.youtubePlaybackUrl()
                        when {
                            trailerPlaybackMode == TrailerPlaybackMode.EXTERNAL ||
                                (trailer.url == null && !AppFeaturePolicy.youTubeTrailerPlaybackEnabled) ->
                                runCatching { uriHandler.openUri(youtubeUrl) }
                            trailer.url != null -> {
                                selectedTrailer = trailer
                                trailerPlaybackSource = TrailerPlaybackSource(videoUrl = trailer.url)
                                trailerErrorMessage = null
                                trailerLoading = false
                                trailerRequestToken += 1
                            }
                            else -> {
                                selectedTrailer = trailer
                                trailerPlaybackSource = null
                                trailerErrorMessage = null
                                trailerLoading = true
                                trailerRequestToken += 1
                                val currentRequestToken = trailerRequestToken
                                trailerScope.launch {
                                    val resolvedSource = runCatching {
                                        resolvePreferredTrailerPlaybackSource(youtubeUrl)
                                    }.getOrNull()
                                    if (currentRequestToken != trailerRequestToken) {
                                        return@launch
                                    }
                                    trailerPlaybackSource = resolvedSource
                                    trailerErrorMessage = if (resolvedSource == null) {
                                        getString(Res.string.trailer_no_playable_stream)
                                    } else {
                                        null
                                    }
                                    trailerLoading = false
                                }
                            }
                        }
                    }
                }
                val primaryVideoId = seriesStreamVideoId ?: seriesAction?.videoId ?: meta.id
                val shufflePoolEmpty = shuffleSettings.enabled && seriesAction == null
                val isPrimaryPlayEnabled = shufflePoolEmpty || playbackAvailability.canPlay(
                    type = meta.type,
                    videoId = primaryVideoId,
                    parentMetaId = meta.id,
                    seasonNumber = seriesAction?.seasonNumber,
                    episodeNumber = seriesAction?.episodeNumber,
                )
                val playText = stringResource(Res.string.action_play)
                val resumeText = stringResource(Res.string.action_resume)
                val chooseEpisodesText = stringResource(Res.string.shuffle_change_selection)
                val playButtonLabel = remember(movieProgress, seriesAction, meta.type, hasEpisodes, playText, resumeText, shufflePoolEmpty, chooseEpisodesText) {
                    when {
                        shufflePoolEmpty -> chooseEpisodesText
                        (meta.type == "series" || hasEpisodes) && seriesAction != null ->
                            seriesAction.label
                        meta.type != "series" && !hasEpisodes && movieProgress != null ->
                            resumeText
                        else -> playText
                    }
                }
                // Enhanced play button context: progress fill plus time left, or the episode's runtime.
                val playResumeEntry = when {
                    shufflePoolEmpty -> null
                    (meta.type == "series" || hasEpisodes) && seriesAction != null ->
                        (seriesStreamVideoId ?: seriesAction.videoId).let { progressByVideoId[it] ?: progressByVideoId[seriesAction.videoId] }
                    else -> movieProgress
                }?.takeUnless { it.isCompleted }
                val playProgressFraction = playResumeEntry?.let { entry ->
                    when {
                        entry.durationMs > 0L && entry.lastPositionMs > 0L -> entry.lastPositionMs.toFloat() / entry.durationMs
                        else -> entry.progressPercent?.div(100f)
                    }
                }?.takeIf { it > 0f && it < 1f }
                val playSubLabel = when {
                    playResumeEntry != null && playProgressFraction != null && playResumeEntry.durationMs > 0L ->
                        formatTimeLeft(playResumeEntry.durationMs - playResumeEntry.lastPositionMs)
                    shufflePoolEmpty -> null
                    else -> seriesActionVideo?.runtime?.takeIf { it > 0 }?.let(::formatRuntimeFromMinutes)
                }
                val onPrimaryPlayClick: () -> Unit = {
                    when {
                        shufflePoolEmpty -> showShuffle = true
                        (meta.type == "series" || hasEpisodes) && seriesAction != null -> {
                            onPlay?.invoke(
                                meta.type,
                                seriesStreamVideoId ?: seriesAction.videoId,
                                meta.id,
                                meta.type,
                                meta.name,
                                meta.logo,
                                meta.poster,
                                meta.background,
                                seriesAction.seasonNumber,
                                seriesAction.episodeNumber,
                                seriesAction.episodeTitle,
                                seriesAction.episodeThumbnail,
                                seriesPauseDescription,
                                seriesAction.resumePositionMs,
                            )
                        }

                        else -> {
                            onPlay?.invoke(
                                meta.type,
                                meta.id,
                                meta.id,
                                meta.type,
                                meta.name,
                                meta.logo,
                                meta.poster,
                                meta.background,
                                null,
                                null,
                                null,
                                null,
                                meta.description,
                                movieProgress?.lastPositionMs,
                            )
                        }
                    }
                }
                val manualPlayHandler = onPlayManually
                val showManualPlayOption = manualPlayHandler != null && StreamAutoPlayPolicy.isEffectivelyEnabled(playerSettingsUiState)
                val onPrimaryManualPlayClick: (() -> Unit)? = manualPlayHandler
                    ?.takeIf { !shufflePoolEmpty && isPrimaryPlayEnabled && playbackAvailability.canStream(meta.type, primaryVideoId) }
                    ?.let { manualPlay ->
                        {
                            when {
                                (meta.type == "series" || hasEpisodes) && seriesAction != null -> {
                                    manualPlay(
                                        meta.type,
                                        seriesStreamVideoId ?: seriesAction.videoId,
                                        meta.id,
                                        meta.type,
                                        meta.name,
                                        meta.logo,
                                        meta.poster,
                                        meta.background,
                                        seriesAction.seasonNumber,
                                        seriesAction.episodeNumber,
                                        seriesAction.episodeTitle,
                                        seriesAction.episodeThumbnail,
                                        seriesPauseDescription,
                                        seriesAction.resumePositionMs,
                                    )
                                }

                                else -> {
                                    manualPlay(
                                        meta.type,
                                        meta.id,
                                        meta.id,
                                        meta.type,
                                        meta.name,
                                        meta.logo,
                                        meta.poster,
                                        meta.background,
                                        null,
                                        null,
                                        null,
                                        null,
                                        meta.description,
                                        movieProgress?.lastPositionMs,
                                    )
                                }
                            }
                        }
                    }
                val onPrimaryRestartClick: () -> Unit = {
                    when {
                        shufflePoolEmpty -> showShuffle = true
                        (meta.type == "series" || hasEpisodes) && seriesAction != null -> {
                            onStartFromBeginning?.invoke(
                                meta.type,
                                seriesStreamVideoId ?: seriesAction.videoId,
                                meta.id,
                                meta.type,
                                meta.name,
                                meta.logo,
                                meta.poster,
                                meta.background,
                                seriesAction.seasonNumber,
                                seriesAction.episodeNumber,
                                seriesAction.episodeTitle,
                                seriesAction.episodeThumbnail,
                                seriesPauseDescription,
                                0L,
                            )
                        }

                        else -> {
                            onStartFromBeginning?.invoke(
                                meta.type,
                                meta.id,
                                meta.id,
                                meta.type,
                                meta.name,
                                meta.logo,
                                meta.poster,
                                meta.background,
                                null,
                                null,
                                null,
                                null,
                                meta.description,
                                0L,
                            )
                        }
                    }
                }
                val manualPlayLabel = stringResource(Res.string.play_manually)
                val restartLabel = stringResource(Res.string.cw_action_start_from_beginning)
                val onPrimaryPlayLongClick: (() -> Unit)? = if (
                    !shufflePoolEmpty && isPrimaryPlayEnabled &&
                    (onPrimaryManualPlayClick != null || onStartFromBeginning != null)
                ) {
                    {
                        selectedEpisodeForActions = null
                        selectedEpisodeMenuInvocation = null
                        selectedSeasonForActions = null
                        selectedSeasonMenuInvocation = null
                        primaryPlayMenu = ActionMenuInvocationHolder.consume() to buildList {
                            onPrimaryManualPlayClick?.let { manualPlay ->
                                add(ActionMenuAction(Icons.Default.PlayArrow, manualPlayLabel, onSelected = manualPlay))
                            }
                            if (onStartFromBeginning != null) {
                                add(ActionMenuAction(Icons.Default.Replay, restartLabel, onSelected = onPrimaryRestartClick))
                            }
                        }
                    }
                } else null
                val onEpisodePlayClick: (MetaVideo) -> Unit = { video ->
                    val season = video.season
                    val episode = video.episode
                    val playbackVideoId = buildPlaybackVideoId(
                        parentMetaId = meta.id,
                        seasonNumber = season,
                        episodeNumber = episode,
                        fallbackVideoId = video.id,
                    )
                    val streamVideoId = video.id.takeIf { it.isNotBlank() } ?: playbackVideoId
                    val savedProgress = watchProgressUiState.progressForVideo(
                        videoId = streamVideoId,
                        parentMetaId = meta.id,
                        seasonNumber = season,
                        episodeNumber = episode,
                    )
                        ?.takeUnless { it.isCompleted }
                    onPlay?.invoke(
                        meta.type,
                        streamVideoId,
                        meta.id,
                        meta.type,
                        meta.name,
                        meta.logo,
                        meta.poster,
                        meta.background,
                        season,
                        episode,
                        video.title,
                        video.thumbnail,
                        video.overview,
                        savedProgress?.lastPositionMs,
                    )
                }
                val onEpisodeManualPlayClick: (MetaVideo) -> Unit = { video ->
                    val season = video.season
                    val episode = video.episode
                    val playbackVideoId = buildPlaybackVideoId(
                        parentMetaId = meta.id,
                        seasonNumber = season,
                        episodeNumber = episode,
                        fallbackVideoId = video.id,
                    )
                    val streamVideoId = video.id.takeIf { it.isNotBlank() } ?: playbackVideoId
                    val savedProgress = watchProgressUiState.progressForVideo(
                        videoId = streamVideoId,
                        parentMetaId = meta.id,
                        seasonNumber = season,
                        episodeNumber = episode,
                    )
                        ?.takeUnless { it.isCompleted }
                    onPlayManually?.invoke(
                        meta.type,
                        streamVideoId,
                        meta.id,
                        meta.type,
                        meta.name,
                        meta.logo,
                        meta.poster,
                        meta.background,
                        season,
                        episode,
                        video.title,
                        video.thumbnail,
                        video.overview,
                        savedProgress?.lastPositionMs,
                    )
                }
                // The phone remote shows this page and acts through these same buttons.
                val remoteDetailsKey = "${meta.type}:${meta.id}"
                androidx.compose.runtime.SideEffect {
                    if (active) com.nuvio.app.features.remote.RemoteAppBridge.publishDetails(
                        com.nuvio.app.features.remote.RemoteAppBridge.DetailsActions(
                            key = remoteDetailsKey,
                            playLabel = playButtonLabel,
                            isSaved = isSaved,
                            isWatched = isWatched,
                            play = onPrimaryPlayClick,
                            playEpisode = onEpisodePlayClick,
                            toggleSaved = { toggleSaved() },
                            toggleWatched = { toggleWatched() },
                            preferredSeasonNumber = seriesAction?.seasonNumber,
                            preferredEpisodeNumber = seriesAction?.episodeNumber,
                        ),
                    )
                }
                androidx.compose.runtime.DisposableEffect(remoteDetailsKey) {
                    onDispose { com.nuvio.app.features.remote.RemoteAppBridge.clearDetails(remoteDetailsKey) }
                }
                if (showShuffle && showShuffleButton) {
                    EpisodeShuffleSheet(
                        meta = meta,
                        settings = shuffleSettings,
                        onSave = saveShuffle,
                        watchedKeys = watchedUiState.watchedKeys,
                        progressEntries = watchProgressUiState.entries,
                        blurUnwatchedEpisodes = metaScreenSettingsUiState.blurUnwatchedEpisodes,
                        onDismiss = { showShuffle = false },
                        onPlay = onEpisodePlayClick,
                        onPlayManually = onEpisodeManualPlayClick.takeIf { showManualPlayOption },
                        onStartFromBeginning = { video ->
                            val playbackVideoId = buildPlaybackVideoId(meta.id, video.season, video.episode, video.id)
                            val streamVideoId = video.id.takeIf { it.isNotBlank() } ?: playbackVideoId
                            onStartFromBeginning?.invoke(meta.type, streamVideoId, meta.id, meta.type, meta.name, meta.logo,
                                meta.poster, meta.background, video.season, video.episode, video.title,
                                video.thumbnail, video.overview, 0L)
                        },
                    )
                }
                // Enhanced layout: the Main lens is the hero page, every other lens a subset of sections.
                val enhancedLenses = remember(
                    metaScreenSettingsUiState.items, meta, hasEpisodes, hasProductionSection, hasTrailersSection,
                    hasAdditionalInfoSection, hasCollectionSection, hasMoreLikeThisSection, shouldShowComments,
                    comments, isCommentsLoading, commentsError, metaScreenSettingsUiState.showMetadataInfo,
                ) {
                    enhancedDetailLenses(metaScreenSettingsUiState.items, showInfo = metaScreenSettingsUiState.showMetadataInfo) { key ->
                        // Crew-only titles still get the Cast lens: it lists directors and writers too.
                        (key == MetaScreenSectionKey.CAST && (meta.director.isNotEmpty() || meta.writer.isNotEmpty())) ||
                        metaSectionHasContent(
                            key = key,
                            meta = meta,
                            hasProductionSection = hasProductionSection,
                            hasTrailersSection = hasTrailersSection,
                            hasEpisodes = hasEpisodes,
                            hasAdditionalInfoSection = hasAdditionalInfoSection,
                            hasCollectionSection = hasCollectionSection,
                            hasMoreLikeThisSection = hasMoreLikeThisSection,
                            shouldShowComments = shouldShowComments,
                            comments = comments,
                            isCommentsLoading = isCommentsLoading,
                            commentsError = commentsError,
                        )
                    }
                }
                var enhancedLensName by rememberSaveable(type, id) { mutableStateOf(EnhancedDetailLens.Main.name) }
                val enhancedLens = EnhancedDetailLens.entries.firstOrNull { it.name == enhancedLensName }
                    ?.takeIf { it in enhancedLenses } ?: EnhancedDetailLens.Main
                val enhancedSecondPage = enhancedLens != EnhancedDetailLens.Main
                // Cinema mode: only the artwork or trailer stays on screen until any input.
                var cinemaMode by remember(type, id) { mutableStateOf(false) }
                LaunchedEffect(enhancedSecondPage) { if (enhancedSecondPage) cinemaMode = false }
                // Episode the enhanced hero follows while the rail has pointer or keyboard focus.
                var highlightedEpisode by remember(type, id) { mutableStateOf<MetaVideo?>(null) }
                LaunchedEffect(enhancedSecondPage) { if (enhancedSecondPage) highlightedEpisode = null }
                // Backdrop swaps only once the highlight settles, so sweeping the rail doesn't thrash image loads.
                var highlightBackdropUrl by remember(type, id) { mutableStateOf<String?>(null) }
                LaunchedEffect(highlightedEpisode?.id) {
                    val url = highlightedEpisode?.thumbnail?.takeIf { it.isNotBlank() }
                    if (url != null) delay(250)
                    highlightBackdropUrl = url
                }
                // One list for every lens: switching lenses swaps content in place instead of paging.
                val listState = rememberSaveable(type, id, saver = LazyListState.Saver) { LazyListState() }
                val seasonPreviewController = remember(type, id) { SeasonPosterPreviewController() }
                val seasonPreviewScrolling = rememberSeasonPreviewScrollSuppressed(listOf(listState))
                val pageStateHolder = rememberSaveableStateHolder()
                val horizontalWheelEvents = remember(type, id) { HorizontalWheelEvents() }
                val heroStretchState = rememberHeroStretchState(listState)
                val density = LocalDensity.current
                val safeAreaTopPx = with(density) {
                    WindowInsets.statusBars
                        .asPaddingValues()
                        .calculateTopPadding()
                        .toPx()
                }
                val heroHeightPx = rememberSaveable(meta.id) { mutableIntStateOf(0) }
                // Keep pixel-by-pixel list state reads out of this composition.
                val detailScrollOffsetPx = remember(listState, heroHeightPx, enhancedSecondPage) {
                    {
                        if (enhancedSecondPage) {
                            heroHeightPx.intValue.coerceAtLeast(1).toFloat()
                        } else if (listState.firstVisibleItemIndex == 0) {
                            listState.firstVisibleItemScrollOffset.toFloat()
                        } else {
                            heroHeightPx.intValue.toFloat() + listState.firstVisibleItemScrollOffset
                        }
                    }
                }
                val heroScrollOffset = remember(detailScrollOffsetPx) {
                    { detailScrollOffsetPx().toInt() }
                }
                val isHeroCollapsed = remember(listState, heroHeightPx, safeAreaTopPx) {
                    derivedStateOf {
                        if (listState.firstVisibleItemIndex > 0) {
                            true
                        } else {
                            val measuredHeroHeightPx = heroHeightPx.intValue
                            val thresholdPx = (measuredHeroHeightPx - safeAreaTopPx).coerceAtLeast(0f)
                            measuredHeroHeightPx > 0 && detailScrollOffsetPx() > thresholdPx
                        }
                    }
                }
                val heroTrailerSourceUrl = heroTrailerPlaybackSource
                    ?.videoUrl
                    ?.takeIf { it.isNotBlank() && heroTrailerPlaybackEnabled && !heroTrailerFinished && !isLeavingDetails }
                val heroTrailerSourceAudioUrl = heroTrailerPlaybackSource
                    ?.audioUrl
                    ?.takeIf { heroTrailerSourceUrl != null && it.isNotBlank() }
                val heroTrailerPlayWhenReady = heroTrailerSourceUrl != null &&
                    !isLeavingDetails &&
                    !enhancedSecondPage &&
                    !isHeroCollapsed.value
                val headerTarget = if (isHeroCollapsed.value) 1f else 0f
                val headerProgressState = animateFloatAsState(
                    targetValue = headerTarget,
                    animationSpec = tween(
                        durationMillis = if (headerTarget > 0f) 150 else 100,
                        easing = LinearOutSlowInEasing,
                    ),
                    label = "detail_floating_header_progress",
                )
                val headerProgressProvider = remember(headerProgressState) {
                    { headerProgressState.value }
                }
                val animatedShowHeroBackButton by remember(headerProgressState) {
                    derivedStateOf { headerProgressState.value <= 0.05f }
                }
                val showHeroBackButton = if (isDesktop) {
                    !isHeroCollapsed.value
                } else {
                    animatedShowHeroBackButton
                }
                val headerInteractive by remember(headerProgressState) {
                    derivedStateOf { headerProgressState.value > 0.05f }
                }

                val onShuffleClick: (() -> Unit)? = if (showShuffleButton) {
                    {
                        if (shuffleSettings.enabled) saveShuffle(shuffleSettings.copy(enabled = false)) else showShuffle = true
                    }
                } else {
                    null
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val colorScheme = MaterialTheme.colorScheme
                    val screenMaxWidth = maxWidth
                    val useTabletLayout = !isDesktop && minOf(maxWidth, maxHeight) >= 600.dp
                    val isTablet = useTabletLayout || screenMaxWidth >= 720.dp
                    val isSectionEnabled = { key: MetaScreenSectionKey ->
                        metaScreenSettingsUiState.items.any { it.key == key && it.enabled }
                    }
                    val useDesktopDetailLayout = isDesktop && screenMaxWidth >= 1000.dp
                    val isDesktopOrTablet = useDesktopDetailLayout || isTablet
                    val useEnhancedLayout = isDesktopOrTablet && metaScreenSettingsUiState.episodeCardStyle == MetaEpisodeCardStyle.Enhanced
                    LaunchedEffect(useEnhancedLayout) {
                        if (!useEnhancedLayout) enhancedLensName = EnhancedDetailLens.Main.name
                    }
                    BindRemotePrimaryFocusReveal(
                        listState,
                        hasPlayAction = useDesktopDetailLayout || useEnhancedLayout || isSectionEnabled(MetaScreenSectionKey.ACTIONS),
                    )
                    val enhancedSeriesFocus = remember(meta.id) { RemoteNavigationFocusDestination() }
                    val enhancedEpisodesFocus = remember(meta.id) { RemoteNavigationFocusDestination() }
                    val focusPrimary = rememberRemotePrimaryFocus()
                    // Item 0 holds the hero and the tabs; a lens's content starts at 1.
                    val focusEnhancedSections = rememberRemoteNextSectionFocus(listState, firstItemIndex = 1)
                    val enhancedTabsFocus = remember(meta.id) { RemoteNavigationFocusDestination() }
                    val enhancedLensContentFocus = remember(meta.id) { RemoteNavigationFocusDestination() }
                    val enhancedInfoCopyFocus = remember(meta.id) { RemoteNavigationFocusDestination() }
                    val switchEnhancedLens: (EnhancedDetailLens, EnhancedLensFocus) -> Unit = { target, focus ->
                        if (target != enhancedLens) {
                            enhancedLensName = target.name
                            detailsScope.launch {
                                withFrameNanos { }
                                // Keep the tabs on screen when the new lens is shorter than the scroll position.
                                if (listState.firstVisibleItemIndex > 0) listState.animateScrollToItem(0)
                                when (focus) {
                                    EnhancedLensFocus.None -> Unit
                                    EnhancedLensFocus.Tabs -> enhancedTabsFocus.requestFocus(restoreRememberedRow = false)
                                    EnhancedLensFocus.Primary -> focusPrimary()
                                    EnhancedLensFocus.Content -> focusEnhancedSections()
                                }
                            }
                        }
                    }
                    val selectEnhancedLens: (EnhancedDetailLens) -> Unit = { lens -> switchEnhancedLens(lens, EnhancedLensFocus.None) }
                    val enhancedLensLabels = enhancedLenses.map { lens ->
                        lens to stringResource(
                            when (lens) {
                                EnhancedDetailLens.Main ->
                                    if (hasEpisodes) Res.string.settings_meta_episodes else Res.string.meta_section_overview_title
                                EnhancedDetailLens.Details -> Res.string.meta_section_details_title
                                EnhancedDetailLens.Networks ->
                                    if (meta.type == "series" || hasEpisodes) Res.string.details_networks else Res.string.meta_section_production_title
                                EnhancedDetailLens.Cast -> Res.string.settings_meta_cast
                                EnhancedDetailLens.Trailers -> Res.string.settings_meta_trailers
                                EnhancedDetailLens.Related -> Res.string.meta_section_more_like_this_title
                                EnhancedDetailLens.Comments -> Res.string.settings_meta_comments
                                EnhancedDetailLens.Info -> Res.string.metadata_info_title
                            },
                        )
                    }
                    val showEnhancedLensTabs = enhancedLensLabels.size > 1
                    LaunchedEffect(useEnhancedLayout) { if (!useEnhancedLayout) cinemaMode = false }
                    val cinemaUiAlpha = animateFloatAsState(
                        targetValue = if (cinemaMode) 0f else 1f,
                        animationSpec = tween(durationMillis = 350, easing = LinearOutSlowInEasing),
                        label = "enhanced_cinema_ui_alpha",
                    )
                    val cinemaUiModifier = Modifier.graphicsLayer { alpha = cinemaUiAlpha.value }
                    PlatformBackHandler(enabled = cinemaMode) { cinemaMode = false }
                    // Lens pages push the stage back: the backdrop blurs and dims as the page slides in.
                    val enhancedLensDepth = animateFloatAsState(
                        targetValue = if (useEnhancedLayout && enhancedSecondPage) 1f else 0f,
                        animationSpec = tween(durationMillis = 420, easing = LinearOutSlowInEasing),
                        label = "enhanced_lens_backdrop_depth",
                    )
                    val compactHeroTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 80.dp
                    val viewportHeight = maxHeight
                    val screenHeight = maxHeight
                    val desktopPageHorizontalPadding = desktopPageHorizontalPaddingForWidth(screenMaxWidth.value)
                    val sidebarContentInset = LocalDesktopSidebarContentInset.current
                    val contentHorizontalPadding = if (isDesktop) {
                        desktopPageHorizontalPadding
                    } else if (isTablet) {
                        32.dp
                    } else {
                        18.dp
                    }
                    val contentMaxWidth = detailTabletContentMaxWidth(screenMaxWidth, isTablet)
                    val backdropUrl = meta.background ?: meta.poster
                    val backgroundMode = metaScreenSettingsUiState.backgroundMode
                    val cinematicBackground = backgroundMode == MetaScreenBackgroundMode.Cinematic &&
                        !backdropUrl.isNullOrBlank()
                    val cinematicBackdrop = if (cinematicBackground) {
                        rememberArtworkBackdrop(backdropUrl)
                    } else {
                        null
                    }
                    val dominantColorEnabled = backgroundMode == MetaScreenBackgroundMode.DominantColor &&
                        deferredMetaWorkAllowed &&
                        !backdropUrl.isNullOrBlank()
                    val adaptiveScrollbarColorEnabled = (useDesktopDetailLayout || useEnhancedLayout) &&
                        deferredMetaWorkAllowed &&
                        !backdropUrl.isNullOrBlank()
                    val backdropColorExtractionEnabled = dominantColorEnabled || adaptiveScrollbarColorEnabled
                    var dominantBackdropPainter by remember(meta.id, backdropUrl) {
                        mutableStateOf<Painter?>(null)
                    }
                    var dominantBackdropImageBitmap by remember(meta.id, backdropUrl) {
                        mutableStateOf<ImageBitmap?>(null)
                    }
                    val dominantImageBitmapColorState = rememberDominantColorState(
                        defaultColor = colorScheme.background,
                        defaultOnColor = colorScheme.onBackground,
                    )
                    val dominantPainterColorState = rememberPainterDominantColorState(
                        defaultColor = colorScheme.background,
                        defaultOnColor = colorScheme.onBackground,
                    )
                    LaunchedEffect(backdropColorExtractionEnabled, dominantBackdropImageBitmap, dominantBackdropPainter) {
                        val imageBitmap = dominantBackdropImageBitmap
                        val painter = dominantBackdropPainter
                        if (backdropColorExtractionEnabled) {
                            when {
                                imageBitmap != null -> runCatching {
                                    dominantImageBitmapColorState.updateFrom(imageBitmap)
                                }
                                painter != null -> runCatching {
                                    dominantPainterColorState.updateFrom(painter)
                                }
                            }
                        }
                    }
                    val extractedDominantColor = if (dominantBackdropImageBitmap != null) {
                        dominantImageBitmapColorState.color
                    } else {
                        dominantPainterColorState.color
                    }
                    val dominantBackdropTargetColor = if (dominantColorEnabled) {
                        dominantBackdropBlendColor(extractedDominantColor, colorScheme.background)
                    } else {
                        colorScheme.background
                    }
                    val dominantBackdropColor by animateColorAsState(
                        targetValue = dominantBackdropTargetColor,
                        animationSpec = tween(
                            durationMillis = 320,
                            easing = LinearOutSlowInEasing,
                        ),
                        label = "detail_dominant_backdrop_color",
                    )

                    // Hand this page's drawn backdrop to the stream page it opens, so that page shows the same
                    // image at once rather than uploading a fresh copy under its glass panels mid-transition.
                    val heroDetailsSource = LocalPersistentHeroDetailsSource.current
                    val handoffBackdrop = dominantBackdropPainter ?: carriedBackdrop
                    androidx.compose.runtime.DisposableEffect(active, heroDetailsSource, type, id, meta.id, handoffBackdrop) {
                        val capture: (String, String) -> PersistentHeroDetails? = { captureType, captureId ->
                            val matches = (captureType == type && captureId == id) ||
                                (captureType == meta.type && captureId == meta.id)
                            if (matches) PersistentHeroDetails(null, handoffBackdrop, null, false) else null
                        }
                        if (active && handoffBackdrop != null) heroDetailsSource?.capture = capture
                        onDispose {
                            if (heroDetailsSource?.capture === capture) heroDetailsSource.capture = null
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .detailsContentReveal(metaScreenSettingsUiState.posterTransitionEnabled && !carriedEntry),
                    ) {
                        if (useTabletLayout) {
                            TabletDetailBackdrop(
                                meta = meta,
                                cinematic = cinematicBackground,
                                backdropImage = dominantBackdropImageBitmap,
                                scrollOffsetPx = detailScrollOffsetPx,
                                heroHeightPx = { heroHeightPx.intValue },
                                heroTrailerSourceUrl = heroTrailerSourceUrl,
                                heroTrailerSourceAudioUrl = heroTrailerSourceAudioUrl,
                                heroTrailerReady = heroTrailerReady,
                                heroTrailerPlayWhenReady = { heroTrailerPlayWhenReady },
                                heroTrailerMuted = heroTrailerMuted,
                                heroGradientColor = dominantBackdropColor.takeIf { dominantColorEnabled },
                                onBackdropLoaded = { painter, imageBitmap ->
                                    dominantBackdropPainter = painter
                                    dominantBackdropImageBitmap = imageBitmap
                                },
                                onHeroTrailerReady = {
                                    if (!heroTrailerFinished) heroTrailerReady = true
                                },
                                onHeroTrailerFinished = {
                                    heroTrailerReady = false
                                    heroTrailerFinished = true
                                },
                            )
                        } else if (!useDesktopDetailLayout && !useEnhancedLayout) when (backgroundMode) {
                            // The desktop backdrop below paints its own opaque page, so these layers are never seen
                            // once settled. During a carried hero's reveal they fade as a separate layer under the
                            // half-faded backdrop, and the dominant-colour one popping in 250 ms after meta dims the
                            // whole screen before the backdrop catches up.
                            MetaScreenBackgroundMode.Normal -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .then(carriedRevealModifier)
                                        .navigationGlassSource(zIndex = -1f)
                                        .background(colorScheme.background),
                                )
                            }
                            MetaScreenBackgroundMode.Cinematic -> {
                                if (cinematicBackground && !useDesktopDetailLayout) {
                                    ArtworkBackdrop(image = cinematicBackdrop)
                                }
                                if (deferredMetaWorkAllowed && backdropUrl != null) {
                                    Box(Modifier.fillMaxSize().then(carriedRevealModifier).navigationGlassSource(zIndex = -1f)) {
                                        AsyncImage(
                                            model = if (isDesktop) originalTmdbImageUrl(backdropUrl) else backdropUrl,
                                            contentDescription = null,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .blur(30.dp),
                                            contentScale = ContentScale.Crop,
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    colorScheme.background.copy(
                                                        alpha = if (isDesktop) 0.48f else 0.92f,
                                                    ),
                                                ),
                                        )
                                    }
                                }
                            }
                            MetaScreenBackgroundMode.DominantColor -> if (deferredMetaWorkAllowed) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .then(carriedRevealModifier)
                                        .navigationGlassSource(zIndex = -1f)
                                        .background(dominantBackdropColor),
                                 )
                            }
                        }
                        if (useDesktopDetailLayout || useEnhancedLayout) {
                            DesktopDetailBackdrop(
                                meta = meta,
                                backdropPlaceholder = carriedBackdrop,
                                viewportHeight = viewportHeight,
                                heroTrailerSourceUrl = heroTrailerSourceUrl,
                                modifier = carriedRevealModifier,
                                heroTrailerSourceAudioUrl = heroTrailerSourceAudioUrl,
                                heroTrailerReady = heroTrailerReady,
                                heroTrailerPlayWhenReady = heroTrailerPlayWhenReady,
                                heroTrailerMuted = heroTrailerMuted,
                                heroGradientColor = dominantBackdropColor.takeIf { dominantColorEnabled },
                                removeSideFade = useEnhancedLayout,
                                highlightImageUrl = highlightBackdropUrl.takeIf { useEnhancedLayout && !enhancedSecondPage },
                                lensDepth = { enhancedLensDepth.value },
                                clearScrim = cinemaMode,
                                onBackdropLoaded = { painter -> dominantBackdropPainter = painter },
                                onHeroTrailerReady = {
                                    if (!heroTrailerFinished) heroTrailerReady = true
                                },
                                onHeroTrailerEnded = {
                                    heroTrailerReady = false
                                    heroTrailerFinished = true
                                },
                                onHeroTrailerError = {
                                    heroTrailerReady = false
                                    heroTrailerFinished = true
                                },
                            )

                            if (backgroundMode == MetaScreenBackgroundMode.Cinematic) {
                                DesktopDetailBackdrop(
                                    meta = meta,
                                    backdropPlaceholder = carriedBackdrop,
                                    viewportHeight = viewportHeight,
                                    heroTrailerSourceUrl = null,
                                    heroTrailerSourceAudioUrl = null,
                                    heroTrailerReady = false,
                                    heroTrailerPlayWhenReady = false,
                                    heroTrailerMuted = true,
                                    blurBackdrop = true,
                                    removeSideFade = useEnhancedLayout,
                                    onHeroTrailerReady = {},
                                    onHeroTrailerEnded = {},
                                    onHeroTrailerError = {},
                                    modifier = Modifier
                                        .zIndex(0.25f)
                                        .graphicsLayer {
                                            alpha = detailScrolledBackgroundProgress(
                                                scrollOffsetPx = detailScrollOffsetPx(),
                                                heroHeightPx = heroHeightPx.intValue,
                                            ) * carriedBackdropReveal.value
                                        },
                                )
                            }

                            // Enhanced keeps the flat artwork scrim on page 2 instead of fading to a colour wash.
                            if (!useEnhancedLayout) {
                            val scrolledBackgroundColor = if (dominantColorEnabled) {
                                dominantBackdropColor
                            } else {
                                colorScheme.background
                            }
                            Box(
                                modifier = Modifier
                                    .zIndex(0.5f)
                                    .fillMaxSize()
                                    .navigationGlassSource(zIndex = 0.5f)
                                    .graphicsLayer {
                                        alpha = detailScrolledBackgroundAlpha(
                                            scrollOffsetPx = detailScrollOffsetPx(),
                                            heroHeightPx = heroHeightPx.intValue,
                                            maxAlpha = if (backgroundMode == MetaScreenBackgroundMode.Cinematic) {
                                                DetailScrolledBackgroundCinematicMaxAlpha
                                            } else {
                                                DetailScrolledBackgroundDefaultMaxAlpha
                                            },
                                        )
                                    }
                                    .background(scrolledBackgroundColor),
                            )
                            }
                        }
                        val detailContent: LazyListScope.() -> Unit = {
                            if (useEnhancedLayout) {
                                val isMainLens = enhancedLens == EnhancedDetailLens.Main
                                val enhancedTop: @Composable LazyItemScope.() -> Unit = {
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                    // Pinned on other lenses: clicks on the header never reach the content scrolled under it.
                                    if (!isMainLens) Box(modifier = Modifier.matchParentSize().nuvioConsumePointerEvents())
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = if (isMainLens) viewportHeight else 0.dp),
                                        verticalArrangement = if (isMainLens && hasEpisodes) Arrangement.SpaceBetween else Arrangement.Top,
                                    ) {
                                        // The hero shrinks to a title bar on other lenses; the tabs below never leave.
                                        AnimatedContent(
                                            targetState = isMainLens,
                                            transitionSpec = {
                                                (fadeIn(tween(260, delayMillis = 60)) togetherWith fadeOut(tween(140)))
                                                    .using(SizeTransform(clip = false) { _, _ -> tween(320, easing = LinearOutSlowInEasing) })
                                            },
                                            label = "enhanced_hero_lens",
                                        ) { showFullHero ->
                                            if (showFullHero) {
                                                DesktopDetailHero(
                                                    meta = meta,
                                                    logoPlaceholder = heroDetails?.logo,
                                                    showOverallRatings = metaScreenSettingsUiState.showOverallRatings,
                                                    isMdbListActive = mdbListSettings.isActive,
                                                    playButtonLabel = playButtonLabel,
                                                    isPrimaryPlayEnabled = isPrimaryPlayEnabled,
                                                    isSaved = isSaved,
                                                    isWatched = isWatched,
                                                    onHeightChanged = { heroHeightPx.intValue = it },
                                                    heroTrailerSourceUrl = heroTrailerSourceUrl,
                                                    heroTrailerReady = heroTrailerReady,
                                                    heroTrailerMuted = heroTrailerMuted,
                                                    onHeroTrailerMuteToggle = {
                                                        HeroTrailerAudioState.toggleMuted()
                                                    },
                                                    heroTrailerToggleAvailable = heroTrailerToggleAvailable,
                                                    heroTrailerAutoplay = heroTrailerPlaybackEnabled,
                                                    onHeroTrailerAutoplayChange = { MetaScreenSettingsRepository.setHeroTrailerPlayback(it) },
                                                    onPlayClick = onPrimaryPlayClick,
                                                    onPlayLongClick = onPrimaryPlayLongClick,
                                                    onShuffleClick = onShuffleClick,
                                                    shuffleEnabled = shuffleSettings.enabled,
                                                    onWatchedClick = toggleWatched,
                                                    onSaveClick = toggleSaved,
                                                    onSaveLongClick = openLibraryListPicker,
                                                    modifier = if (hasEpisodes) Modifier.fillMaxWidth() else Modifier.fillMaxWidth().heightIn(
                                                        min = if (showEnhancedLensTabs) viewportHeight - EnhancedLensTabReserve else viewportHeight,
                                                    ),
                                                    compact = hasEpisodes,
                                                    isEnhanced = true,
                                                    playSubLabel = playSubLabel,
                                                    playProgress = playProgressFraction,
                                                    highlightedEpisode = highlightedEpisode,
                                                    highlightedEpisodeRating = highlightedEpisode?.let { ep ->
                                                        val s = ep.season
                                                        val e = ep.episode
                                                        (if (s != null && e != null) episodeImdbRatings[s to e] else null) ?: ep.rating
                                                    },
                                                    onCinemaClick = {
                                                        highlightedEpisode = null
                                                        cinemaMode = true
                                                    },
                                                    onPlayDown = if (isDesktop) ({
                                                        if (!(showEnhancedLensTabs && enhancedTabsFocus.requestFocus(restoreRememberedRow = false)) && hasEpisodes) {
                                                            enhancedSeriesFocus.requestFocus(restoreRememberedRow = false)
                                                        }
                                                        Unit
                                                    }) else null,
                                                )
                                            } else {
                                                EnhancedCompactHero(
                                                    meta = meta,
                                                    actions = {
                                                        EnhancedLensHeaderActions(
                                                            playButtonLabel = playButtonLabel,
                                                            isPrimaryPlayEnabled = isPrimaryPlayEnabled,
                                                            playSubLabel = playSubLabel,
                                                            playProgress = playProgressFraction,
                                                            isSaved = isSaved,
                                                            onPlayClick = onPrimaryPlayClick,
                                                            onPlayLongClick = onPrimaryPlayLongClick,
                                                            onSaveClick = toggleSaved,
                                                            onSaveLongClick = openLibraryListPicker,
                                                            onPlayDown = if (isDesktop) ({
                                                                enhancedTabsFocus.requestFocus(restoreRememberedRow = false)
                                                                Unit
                                                            }) else null,
                                                        )
                                                    },
                                                    modifier = Modifier.padding(
                                                        start = desktopPageHorizontalPadding + sidebarContentInset,
                                                        end = desktopPageHorizontalPadding,
                                                        top = compactHeroTopPadding,
                                                        bottom = NuvioTokens.Space.s24,
                                                    ),
                                                )
                                            }
                                        }

                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            if (showEnhancedLensTabs) {
                                                EnhancedLensTabRow(
                                                    lenses = enhancedLensLabels,
                                                    selected = enhancedLens,
                                                    onSelect = selectEnhancedLens,
                                                    focusDestination = enhancedTabsFocus.takeIf { isDesktop },
                                                    onUp = if (isDesktop) ({ focusPrimary(); Unit }) else null,
                                                    onDown = if (isDesktop) ({
                                                        if (isMainLens) {
                                                            if (hasEpisodes) enhancedSeriesFocus.requestFocus(restoreRememberedRow = false)
                                                        } else if (enhancedLens == EnhancedDetailLens.Details) {
                                                            // Details is read-only text: Down stays on the tabs.
                                                        } else if (enhancedLens == EnhancedDetailLens.Info) {
                                                            enhancedInfoCopyFocus.requestFocus(restoreRememberedRow = false)
                                                        } else if (!enhancedLensContentFocus.requestFocus(restoreRememberedRow = false)) {
                                                            focusEnhancedSections()
                                                        }
                                                        Unit
                                                    }) else null,
                                                    modifier = Modifier.padding(
                                                        start = desktopPageHorizontalPadding + sidebarContentInset,
                                                        end = desktopPageHorizontalPadding,
                                                        bottom = if (isMainLens && !hasEpisodes) NuvioTokens.Space.s24 else NuvioTokens.Space.s16,
                                                    ),
                                                )
                                            }

                                            if (isMainLens && hasEpisodes) {
                                                DetailSectionContainer(
                                                    startPadding = desktopPageHorizontalPadding + sidebarContentInset,
                                                    endPadding = desktopPageHorizontalPadding,
                                                    contentMaxWidth = Dp.Unspecified,
                                                    bottomPadding = NuvioTokens.Space.s32,
                                                ) {
                                                    DetailSeriesContent(
                                                        meta = meta,
                                                        showHeader = false,
                                                        horizontalScrollPadding = desktopPageHorizontalPadding,
                                                        preferredSeasonNumber = seriesAction?.seasonNumber,
                                                        preferredEpisodeNumber = seriesAction?.episodeNumber,
                                                        episodeCardStyle = MetaEpisodeCardStyle.Enhanced,
                                                        navigationEntry = enhancedSeriesFocus.takeIf { isDesktop },
                                                        episodeNavigationEntry = enhancedEpisodesFocus.takeIf { isDesktop },
                                                        onEntryUp = if (isDesktop) ({
                                                            if (!showEnhancedLensTabs || !enhancedTabsFocus.requestFocus(restoreRememberedRow = false)) focusPrimary()
                                                            Unit
                                                        }) else null,
                                                        onEpisodesDown = null,
                                                        onEpisodeHighlight = { highlightedEpisode = it },
                                                        progressByVideoId = progressByVideoId,
                                                        watchedKeys = watchedUiState.watchedKeys,
                                                        episodeRatings = episodeImdbRatings,
                                                        episodeRatingsVisibility = metaScreenSettingsUiState.episodeRatingsVisibility,
                                                        blurUnwatchedEpisodes = metaScreenSettingsUiState.blurUnwatchedEpisodes,
                                                        onEpisodeClick = onEpisodePlayClick,
                                                        onEpisodeLongPress = openEpisodeActions,
                                                        onSeasonLongPress = openSeasonActions,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    }
                                }
                                if (isMainLens) {
                                    item(key = "detail-enhanced-top", contentType = "detail-enhanced-top", content = enhancedTop)
                                } else {
                                    // Other lenses keep the compact hero and tabs pinned while their content scrolls.
                                    stickyHeader(key = "detail-enhanced-top", contentType = "detail-enhanced-top") { enhancedTop() }
                                }
                                if (!isMainLens) {
                                    val lensItemKey = "detail-enhanced-lens-${enhancedLens.name}"
                                    item(
                                        key = lensItemKey,
                                        contentType = "detail-enhanced-lens",
                                    ) {
                                        // Content rises in on each lens switch, the way the hero cross-fades above it.
                                        val reveal = remember { Animatable(0f) }
                                        LaunchedEffect(Unit) { reveal.animateTo(1f, tween(320, easing = LinearOutSlowInEasing)) }
                                        // The pinned header has no fill over the artwork, so content is cut off at its bottom edge.
                                        val clipUnderHeader = Modifier.drawWithContent {
                                            val items = listState.layoutInfo.visibleItemsInfo
                                            val header = items.firstOrNull { it.key == "detail-enhanced-top" }
                                            val self = items.firstOrNull { it.key == lensItemKey }
                                            val clipTop = if (header != null && self != null) {
                                                (header.offset + header.size - self.offset).coerceAtLeast(0).toFloat()
                                            } else {
                                                0f
                                            }
                                            if (clipTop <= 0f) drawContent() else clipRect(top = clipTop) { this@drawWithContent.drawContent() }
                                        }
                                        DetailSectionContainer(
                                            modifier = clipUnderHeader,
                                            startPadding = desktopPageHorizontalPadding + sidebarContentInset,
                                            endPadding = desktopPageHorizontalPadding,
                                            contentMaxWidth = Dp.Unspecified,
                                            bottomPadding = NuvioTokens.Space.s24,
                                        ) {
                                            Box(
                                                // Tabs move Down into the first focusable item of the lens through this.
                                                modifier = Modifier.remoteNavigationFocusDestination(enhancedLensContentFocus.takeIf { isDesktop }).graphicsLayer {
                                                    alpha = reveal.value
                                                    translationY = (1f - reveal.value) * 8.dp.toPx()
                                                },
                                            ) {
                                                when (enhancedLens) {
                                                    EnhancedDetailLens.Details -> DetailAdditionalInfoSection(meta = meta, showHeader = false)
                                                    EnhancedDetailLens.Networks -> DetailProductionSection(meta = meta, showHeader = false, large = true, onCompanyClick = onCompanyClick)
                                                    EnhancedDetailLens.Info -> MetadataInfoPanel(
                                                        meta = meta,
                                                        requestedId = id,
                                                        isFromCache = uiState.isFromCache,
                                                        plain = true,
                                                        copyFocus = enhancedInfoCopyFocus.takeIf { isDesktop },
                                                        modifier = Modifier.fillMaxWidth().wrapContentWidth(Alignment.Start).widthIn(max = 720.dp),
                                                    )
                                                    EnhancedDetailLens.Cast -> EnhancedCastGrid(
                                                        cast = meta.cast,
                                                        directors = meta.director,
                                                        writers = meta.writer,
                                                        onCastClick = onCastClick,
                                                    )
                                                    EnhancedDetailLens.Trailers -> EnhancedTrailerGrid(trailers = meta.trailers, onTrailerClick = resolveTrailer)
                                                    EnhancedDetailLens.Related -> Column(verticalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s32)) {
                                                        if (isSectionEnabled(MetaScreenSectionKey.COLLECTION) && !hasEpisodes && hasCollectionSection) {
                                                            EnhancedPosterGrid(
                                                                title = meta.collectionName,
                                                                items = meta.collectionItems,
                                                                watchedKeys = watchedUiState.watchedKeys,
                                                                fullyWatchedSeriesKeys = fullyWatchedSeriesKeys,
                                                                onPosterClick = onOpenMeta,
                                                            )
                                                        }
                                                        if (isSectionEnabled(MetaScreenSectionKey.MORE_LIKE_THIS) && hasMoreLikeThisSection) {
                                                            EnhancedPosterGrid(
                                                                title = stringResource(Res.string.details_more_like_this),
                                                                items = meta.moreLikeThis,
                                                                watchedKeys = watchedUiState.watchedKeys,
                                                                fullyWatchedSeriesKeys = fullyWatchedSeriesKeys,
                                                                onPosterClick = onOpenMeta,
                                                                footer = when (meta.moreLikeThisSource) {
                                                                    MoreLikeThisSource.TMDB -> stringResource(Res.string.detail_more_like_this_powered_by_tmdb)
                                                                    MoreLikeThisSource.TRAKT -> stringResource(Res.string.detail_more_like_this_powered_by_trakt)
                                                                    MoreLikeThisSource.SIMKL -> stringResource(Res.string.detail_more_like_this_powered_by_simkl)
                                                                    null -> null
                                                                },
                                                            )
                                                        }
                                                    }
                                                    EnhancedDetailLens.Comments -> EnhancedReviewList(
                                                        comments = comments,
                                                        isLoading = isCommentsLoading,
                                                        isLoadingMore = isCommentsLoadingMore,
                                                        canLoadMore = commentsCurrentPage < commentsPageCount,
                                                        error = commentsError,
                                                        onRetry = {
                                                            detailsScope.launch {
                                                                isCommentsLoading = true
                                                                commentsError = null
                                                                try {
                                                                    val result = TraktCommentsRepository.getCommentsPage(meta, page = 1, forceRefresh = true)
                                                                    comments = result.items
                                                                    commentsCurrentPage = result.currentPage
                                                                    commentsPageCount = result.pageCount
                                                                } catch (e: Exception) {
                                                                    commentsError = e.message ?: getString(Res.string.details_comments_load_failed)
                                                                }
                                                                isCommentsLoading = false
                                                            }
                                                        },
                                                        onLoadMore = {
                                                            detailsScope.launch {
                                                                isCommentsLoadingMore = true
                                                                try {
                                                                    val result = TraktCommentsRepository.getCommentsPage(meta, page = commentsCurrentPage + 1)
                                                                    val existingIds = comments.map { it.id }.toSet()
                                                                    comments = comments + result.items.filter { it.id !in existingIds }
                                                                    commentsCurrentPage = result.currentPage
                                                                    commentsPageCount = result.pageCount
                                                                } catch (_: Exception) { }
                                                                isCommentsLoadingMore = false
                                                            }
                                                        },
                                                    )
                                                    EnhancedDetailLens.Main -> Unit
                                                }
                                            }
                                        }
                                    }
                                }
                            } else if (useDesktopDetailLayout) {
                                item(
                                    key = "detail-desktop-hero",
                                    contentType = "detail-hero",
                                ) {
                                    DesktopDetailHero(
                                        modifier = Modifier.remoteNavigationScrollToTop(listState),
                                        meta = meta,
                                        logoPlaceholder = heroDetails?.logo,
                                        showOverallRatings = metaScreenSettingsUiState.showOverallRatings,
                                        isMdbListActive = mdbListSettings.isActive,
                                        playButtonLabel = playButtonLabel,
                                        isPrimaryPlayEnabled = isPrimaryPlayEnabled,
                                        isSaved = isSaved,
                                        isWatched = isWatched,
                                        onHeightChanged = { heroHeightPx.intValue = it },
                                        heroTrailerSourceUrl = heroTrailerSourceUrl,
                                        heroTrailerReady = heroTrailerReady,
                                        heroTrailerMuted = heroTrailerMuted,
                                        onHeroTrailerMuteToggle = {
                                            HeroTrailerAudioState.toggleMuted()
                                        },
                                        heroTrailerToggleAvailable = heroTrailerToggleAvailable,
                                        heroTrailerAutoplay = heroTrailerPlaybackEnabled,
                                        onHeroTrailerAutoplayChange = { MetaScreenSettingsRepository.setHeroTrailerPlayback(it) },
                                        onPlayClick = onPrimaryPlayClick,
                                        onPlayLongClick = onPrimaryPlayLongClick,
                                        onShuffleClick = if (showShuffleButton) ({
                                            if (shuffleSettings.enabled) saveShuffle(shuffleSettings.copy(enabled = false)) else showShuffle = true
                                        }) else null,
                                        shuffleEnabled = shuffleSettings.enabled,
                                        onWatchedClick = toggleWatched,
                                        onSaveClick = toggleSaved,
                                        onSaveLongClick = openLibraryListPicker,
                                    )
                                }
                                configuredMetaSectionItems(
                                    settings = metaScreenSettingsUiState.copy(
                                        items = metaScreenSettingsUiState.items.filterNot {
                                            it.key in desktopHeroOwnedMetaSectionKeys
                                        },
                                    ),
                                    isMdbListActive = mdbListSettings.isActive,
                                    meta = meta,
                                    isTablet = true,
                                    startPadding = desktopPageHorizontalPadding + sidebarContentInset,
                                    endPadding = desktopPageHorizontalPadding,
                                    contentMaxWidth = Dp.Unspecified,
                                    playButtonLabel = playButtonLabel,
                                    isPrimaryPlayEnabled = isPrimaryPlayEnabled,
                                    isSaved = isSaved,
                                    isWatched = isWatched,
                                    onPrimaryPlayClick = onPrimaryPlayClick,
                                    onShuffleClick = if (showShuffleButton) ({
                                        if (shuffleSettings.enabled) saveShuffle(shuffleSettings.copy(enabled = false)) else showShuffle = true
                                    }) else null,
                                    shuffleEnabled = shuffleSettings.enabled,
                                    onPrimaryPlayLongClick = onPrimaryPlayLongClick,
                                    onSaveClick = toggleSaved,
                                    onSaveLongClick = openLibraryListPicker,
                                    onWatchedClick = toggleWatched,
                                    showManualPlayOption = showManualPlayOption,
                                    preferredEpisodeSeasonNumber = seriesAction?.seasonNumber,
                                    preferredEpisodeNumber = seriesAction?.episodeNumber,
                                    hasProductionSection = hasProductionSection,
                                    hasTrailersSection = hasTrailersSection,
                                    hasEpisodes = hasEpisodes,
                                    hasAdditionalInfoSection = hasAdditionalInfoSection,
                                    hasCollectionSection = hasCollectionSection,
                                    hasMoreLikeThisSection = hasMoreLikeThisSection,
                                    shouldShowComments = shouldShowComments,
                                    comments = comments,
                                    isCommentsLoading = isCommentsLoading,
                                    isCommentsLoadingMore = isCommentsLoadingMore,
                                    commentsCurrentPage = commentsCurrentPage,
                                    commentsPageCount = commentsPageCount,
                                    commentsError = commentsError,
                                    episodeImdbRatings = episodeImdbRatings,
                                    episodeListGroupedEpisodes = episodeListGroupedEpisodes,
                                    episodeListSeasons = episodeListSeasons,
                                    episodeListCurrentSeason = currentEpisodeListSeason,
                                    onEpisodeListSeasonSelect = { selectedEpisodeListSeason = it },
                                    onRetryComments = {
                                        detailsScope.launch {
                                            isCommentsLoading = true
                                            commentsError = null
                                            try {
                                                val result = TraktCommentsRepository.getCommentsPage(meta, page = 1, forceRefresh = true)
                                                comments = result.items
                                                commentsCurrentPage = result.currentPage
                                                commentsPageCount = result.pageCount
                                            } catch (e: Exception) {
                                                commentsError = e.message ?: getString(Res.string.details_comments_load_failed)
                                            }
                                            isCommentsLoading = false
                                        }
                                    },
                                    onLoadMoreComments = {
                                        detailsScope.launch {
                                            isCommentsLoadingMore = true
                                            try {
                                                val nextPage = commentsCurrentPage + 1
                                                val result = TraktCommentsRepository.getCommentsPage(meta, page = nextPage)
                                                val existingIds = comments.map { it.id }.toSet()
                                                val newComments = result.items.filter { it.id !in existingIds }
                                                comments = comments + newComments
                                                commentsCurrentPage = result.currentPage
                                                commentsPageCount = result.pageCount
                                            } catch (_: Exception) { }
                                            isCommentsLoadingMore = false
                                        }
                                    },
                                    onCommentClick = { review -> selectedComment = review },
                                    onTrailerClick = resolveTrailer,
                                    progressByVideoId = progressByVideoId,
                                    watchedKeys = watchedUiState.watchedKeys,
                                    fullyWatchedSeriesKeys = fullyWatchedSeriesKeys,
                                    blurUnwatchedEpisodes = metaScreenSettingsUiState.blurUnwatchedEpisodes,
                                    onEpisodeClick = onEpisodePlayClick,
                                    onEpisodeLongPress = openEpisodeActions,
                                    onSeasonLongPress = openSeasonActions,
                                    onOpenMeta = onOpenMeta,
                                    onCastClick = onCastClick,
                                    onCompanyClick = onCompanyClick,
                                    sharedTransitionScope = sharedTransitionScope,
                                    animatedVisibilityScope = animatedVisibilityScope,
                                )
                            } else {
                                item(
                                    key = "detail-hero",
                                    contentType = "detail-hero",
                                ) {
                                    if (useTabletLayout) {
                                        TabletDetailHero(
                                            meta = meta,
                                            showOverview = isSectionEnabled(MetaScreenSectionKey.OVERVIEW),
                                            showOverallRatings = metaScreenSettingsUiState.showOverallRatings,
                                            isMdbListActive = mdbListSettings.isActive,
                                            horizontalPadding = contentHorizontalPadding,
                                            heroTrailerSourceUrl = heroTrailerSourceUrl,
                                            heroTrailerReady = heroTrailerReady,
                                            heroTrailerMuted = heroTrailerMuted,
                                            onHeroTrailerMuteToggle = HeroTrailerAudioState::toggleMuted,
                                            onHeightChanged = { heroHeightPx.intValue = it },
                                            actions = if (isSectionEnabled(MetaScreenSectionKey.ACTIONS)) {
                                                {
                                                    DetailActions(
                                                        playLabel = playButtonLabel,
                                                        playEnabled = isPrimaryPlayEnabled,
                                                        isSaved = isSaved,
                                                        isWatched = isWatched,
                                                        isTablet = true,
                                                        shuffleEnabled = shuffleSettings.enabled,
                                                        onPlayClick = onPrimaryPlayClick,
                                                        onPlayLongClick = onPrimaryPlayLongClick,
                                                        onShuffleClick = onShuffleClick,
                                                        onWatchedClick = toggleWatched,
                                                        onSaveClick = toggleSaved,
                                                        onSaveLongClick = openLibraryListPicker,
                                                    )
                                                }
                                            } else {
                                                null
                                            },
                                        )
                                    } else {
                                        DetailHero(
                                        meta = meta,
                                        backdropPlaceholder = carriedBackdrop,
                                        logoPlaceholder = heroDetails?.logo,
                                        isTablet = isTablet,
                                        contentMaxWidth = contentMaxWidth,
                                        viewportHeight = viewportHeight,
                                        scrollOffset = heroScrollOffset,
                                        stretchPx = { heroStretchState.stretchPx },
                                        onHeightChanged = { heroHeightPx.intValue = it },
                                        heroTrailerSourceUrl = heroTrailerSourceUrl,
                                        heroTrailerSourceAudioUrl = heroTrailerSourceAudioUrl,
                                        heroTrailerReady = heroTrailerReady,
                                        heroTrailerPlayWhenReady = { heroTrailerPlayWhenReady },
                                        heroTrailerMuted = heroTrailerMuted,
                                        heroGradientColor = dominantBackdropColor.takeIf { dominantColorEnabled },
                                        onBackdropLoaded = { painter, imageBitmap ->
                                            dominantBackdropPainter = painter
                                            dominantBackdropImageBitmap = imageBitmap
                                        },
                                        onHeroTrailerMuteToggle = {
                                            HeroTrailerAudioState.toggleMuted()
                                        },
                                        onHeroTrailerReady = {
                                            if (!heroTrailerFinished) {
                                                heroTrailerReady = true
                                            }
                                        },
                                        onHeroTrailerEnded = {
                                            heroTrailerReady = false
                                            heroTrailerFinished = true
                                        },
                                        onHeroTrailerError = {
                                            heroTrailerReady = false
                                            heroTrailerFinished = true
                                        },
                                    )
                                    }
                                }

                                configuredMetaSectionItems(
                                    settings = if (useTabletLayout) {
                                        metaScreenSettingsUiState.copy(
                                            items = metaScreenSettingsUiState.items.filterNot { it.key in tabletHeroSectionKeys },
                                        )
                                    } else {
                                        metaScreenSettingsUiState
                                    },
                                    isMdbListActive = mdbListSettings.enabled && mdbListSettings.hasApiKey,
                                    meta = meta,
                                    isTablet = isTablet,
                                    contentHorizontalPadding = contentHorizontalPadding,
                                    contentMaxWidth = if (isTablet && !useTabletLayout) contentMaxWidth else Dp.Unspecified,
                                    playButtonLabel = playButtonLabel,
                                    isPrimaryPlayEnabled = isPrimaryPlayEnabled,
                                    isSaved = isSaved,
                                    isWatched = isWatched,
                                    onShuffleClick = if (showShuffleButton) ({
                                        if (shuffleSettings.enabled) saveShuffle(shuffleSettings.copy(enabled = false)) else showShuffle = true
                                    }) else null,
                                    shuffleEnabled = shuffleSettings.enabled,
                                    onPrimaryPlayClick = onPrimaryPlayClick,
                                    onPrimaryPlayLongClick = onPrimaryPlayLongClick,
                                    onSaveClick = toggleSaved,
                                    onSaveLongClick = openLibraryListPicker,
                                    onWatchedClick = toggleWatched,
                                    showManualPlayOption = showManualPlayOption,
                                    preferredEpisodeSeasonNumber = seriesAction?.seasonNumber,
                                    preferredEpisodeNumber = seriesAction?.episodeNumber,
                                    hasProductionSection = hasProductionSection,
                                    hasTrailersSection = hasTrailersSection,
                                    hasEpisodes = hasEpisodes,
                                    hasAdditionalInfoSection = hasAdditionalInfoSection,
                                    hasCollectionSection = hasCollectionSection,
                                    hasMoreLikeThisSection = hasMoreLikeThisSection,
                                    shouldShowComments = shouldShowComments,
                                    comments = comments,
                                    isCommentsLoading = isCommentsLoading,
                                    isCommentsLoadingMore = isCommentsLoadingMore,
                                    commentsCurrentPage = commentsCurrentPage,
                                    commentsPageCount = commentsPageCount,
                                    commentsError = commentsError,
                                    episodeImdbRatings = episodeImdbRatings,
                                    episodeListGroupedEpisodes = episodeListGroupedEpisodes,
                                    episodeListSeasons = episodeListSeasons,
                                    episodeListCurrentSeason = currentEpisodeListSeason,
                                    onEpisodeListSeasonSelect = { selectedEpisodeListSeason = it },
                                    onRetryComments = {
                                        detailsScope.launch {
                                            isCommentsLoading = true
                                            commentsError = null
                                            try {
                                                val result = TraktCommentsRepository.getCommentsPage(meta, page = 1, forceRefresh = true)
                                                comments = result.items
                                                commentsCurrentPage = result.currentPage
                                                commentsPageCount = result.pageCount
                                            } catch (e: Exception) {
                                                commentsError = e.message ?: getString(Res.string.details_comments_load_failed)
                                            }
                                            isCommentsLoading = false
                                        }
                                    },
                                    onLoadMoreComments = {
                                        detailsScope.launch {
                                            isCommentsLoadingMore = true
                                            try {
                                                val nextPage = commentsCurrentPage + 1
                                                val result = TraktCommentsRepository.getCommentsPage(meta, page = nextPage)
                                                val existingIds = comments.map { it.id }.toSet()
                                                val newComments = result.items.filter { it.id !in existingIds }
                                                comments = comments + newComments
                                                commentsCurrentPage = result.currentPage
                                                commentsPageCount = result.pageCount
                                            } catch (_: Exception) { }
                                            isCommentsLoadingMore = false
                                        }
                                    },
                                    onCommentClick = { review -> selectedComment = review },
                                    onTrailerClick = resolveTrailer,
                                    progressByVideoId = progressByVideoId,
                                    watchedKeys = watchedUiState.watchedKeys,
                                    blurUnwatchedEpisodes = metaScreenSettingsUiState.blurUnwatchedEpisodes,
                                    onEpisodeClick = onEpisodePlayClick,
                                    onEpisodeLongPress = openEpisodeActions,
                                    onSeasonLongPress = openSeasonActions,
                                    onOpenMeta = onOpenMeta,
                                    onCastClick = onCastClick,
                                    onCompanyClick = onCompanyClick,
                                    sharedTransitionScope = sharedTransitionScope,
                                    animatedVisibilityScope = animatedVisibilityScope,
                                )
                            }

                            if (!useEnhancedLayout || enhancedSecondPage) {
                                // The enhanced layout gives the metadata panel a lens of its own.
                                if (metaScreenSettingsUiState.showMetadataInfo && !useEnhancedLayout) {
                                    item(key = "metadata-info", contentType = "metadata-info") {
                                        DetailSectionContainer(
                                            startPadding = desktopPageHorizontalPadding + sidebarContentInset,
                                            endPadding = desktopPageHorizontalPadding,
                                            contentMaxWidth = contentMaxWidth,
                                            bottomPadding = 12.dp,
                                        ) {
                                            MetadataInfoPanel(
                                                meta = meta,
                                                requestedId = id,
                                                isFromCache = uiState.isFromCache,
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        }
                                    }
                                }
                                item(
                                    key = "detail-bottom-spacer",
                                    contentType = "detail-spacer",
                                ) {
                                    Spacer(modifier = Modifier.height(nuvioSafeBottomPadding(if (useEnhancedLayout) 68.dp else 32.dp)))
                                }
                            }
                        }
                        CompositionLocalProvider(LocalOnBackdrop provides backgroundMode.usesBackdropBackground) {
                            Box(
                                Modifier.fillMaxSize().zIndex(1f).then(cinemaUiModifier)
                                    .detailsContentReveal(metaScreenSettingsUiState.posterTransitionEnabled && carriedEntry),
                            ) {
                                CompositionLocalProvider(
                                    LocalSeasonPosterPreview provides seasonPreviewController,
                                    LocalHorizontalWheelEvents provides horizontalWheelEvents,
                                ) {
                                    pageStateHolder.SaveableStateProvider("$type:$id:${if (useEnhancedLayout) "enhanced" else "standard"}") {
                                        NuvioLazyColumn(
                                            state = listState,
                                            flingBehavior = ScrollableDefaults.flingBehavior(),
                                            modifier = Modifier.then(if (heroTrailerSourceUrl == null) Modifier.navigationGlassSource(zIndex = 1f) else Modifier).remoteNavigationGroup()
                                                .fillMaxSize()
                                                .then(if (useEnhancedLayout) Modifier else Modifier.heroStretchOverscroll(heroStretchState)),
                                            content = detailContent,
                                        )
                                    }
                                }
                            }
                        }
                        SeasonPosterPreviewOverlay(
                            controller = seasonPreviewController,
                            suppressed = !useEnhancedLayout || enhancedSecondPage ||
                                isLeavingDetails || showLibraryListPicker || showShuffle || selectedTrailer != null,
                            pageScrolling = seasonPreviewScrolling,
                            modifier = Modifier.zIndex(4f),
                        )
                        NuvioDesktopVerticalScrollbar(
                            state = listState,
                            backgroundColor = extractedDominantColor.takeIf { adaptiveScrollbarColorEnabled },
                            modifier = Modifier
                                .then(cinemaUiModifier)
                                .align(Alignment.CenterEnd)
                                .fillMaxHeight()
                                .padding(vertical = 8.dp, horizontal = 4.dp)
                                .zIndex(2f),
                        )


                        // Sidebar, top bar and cursor step aside with the page; released as soon as cinema
                        // mode ends, so they fade back with the page rather than after the overlay's exit.
                        com.nuvio.app.core.ui.RequestImmersiveChrome(useEnhancedLayout && cinemaMode)
                        AnimatedVisibility(
                            visible = useEnhancedLayout && cinemaMode,
                            enter = fadeIn(tween(350)),
                            exit = fadeOut(tween(250)),
                            modifier = Modifier.zIndex(10f),
                        ) {
                            EnhancedCinemaOverlay(
                                title = meta.name,
                                logo = meta.logo,
                                onExit = { cinemaMode = false },
                            )
                        }

                        if (!useDesktopDetailLayout && !useTabletLayout && backgroundMode.usesBackdropBackground &&
                            deferredMetaWorkAllowed && heroHeightPx.intValue > 0
                        ) {
                            val blendColor = dominantBackdropColor.takeIf { dominantColorEnabled }
                                ?: colorScheme.background
                            Box(
                                modifier = Modifier
                                    .zIndex(0.5f)
                                    .fillMaxWidth()
                                    .height(132.dp)
                                    .graphicsLayer {
                                        translationY = heroHeightPx.intValue.toFloat() - detailScrollOffsetPx()
                                    }
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                blendColor.copy(alpha = 0.98f),
                                                blendColor.copy(alpha = 0.84f),
                                                blendColor.copy(alpha = 0.52f),
                                                Color.Transparent,
                                            ),
                                        ),
                                    ),
                            )
                        }

                        if (!isDesktop && !useDesktopDetailLayout && showHeroBackButton) {
                            NuvioBackButton(
                                usePageStyle = true,
                                onClick = onBackFromDetails,
                                modifier = Modifier.padding(
                                    start = 12.dp,
                                    top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 8.dp,
                                ).zIndex(2f),
                                containerColor = Color.Transparent,
                                contentColor = MaterialTheme.colorScheme.onBackground,
                            )
                        }

                        if (isDesktop) {
                            NuvioBackButton(
                                usePageStyle = true,
                                onClick = onBackFromDetails,
                                modifier = Modifier.remoteNavigationScrollToTop(listState)
                                    .then(if (useEnhancedLayout) Modifier.excludeFromRemoteNavigation() else Modifier)
                                    .statusBarsPadding()
                                    .padding(start = desktopBackButtonStartPadding, top = desktopBackButtonTopPadding)
                                    .zIndex(2f)
                                    .then(cinemaUiModifier),
                            )
                        }

                        if (!isDesktop) {
                            DetailFloatingHeader(
                                meta = meta,
                                isSaved = isSaved,
                                progressProvider = headerProgressProvider,
                                interactive = headerInteractive,
                                backgroundColor = dominantBackdropColor.takeIf { dominantColorEnabled },
                                background = if (cinematicBackground) {
                                    {
                                        CinematicHeaderBackdrop(
                                            image = cinematicBackdrop,
                                            screenHeight = screenHeight,
                                            alignment = if (useTabletLayout) {
                                                TabletArtworkBackdropAlignment
                                            } else {
                                                Alignment.Center
                                            },
                                        )
                                    }
                                } else {
                                    null
                                },
                                onBack = onBackFromDetails,
                                onToggleSaved = toggleSaved,
                                modifier = Modifier.zIndex(2f),
                            )
                        }

                        if (inAppTrailerPlaybackEnabled) {
                            TrailerPlayerPopup(
                                visible = selectedTrailer != null,
                                trailerTitle = selectedTrailer?.displayName ?: selectedTrailer?.name.orEmpty(),
                                trailerType = selectedTrailer?.type.orEmpty(),
                                contentTitle = meta.name,
                                playbackSource = trailerPlaybackSource,
                                isLoading = trailerLoading,
                                errorMessage = trailerErrorMessage,
                                onDismiss = {
                                    trailerRequestToken += 1
                                    trailerLoading = false
                                    trailerPlaybackSource = null
                                    trailerErrorMessage = null
                                    selectedTrailer = null
                                },
                                onRetry = selectedTrailer?.let { trailer ->
                                    { resolveTrailer(trailer) }
                                },
                            )
                        }

                        TrackingListPickerDialog(
                            visible = showLibraryListPicker,
                            title = meta.name,
                            tabs = pickerTabs,
                            membership = pickerMembership,
                            isPending = pickerPending,
                            errorMessage = pickerError,
                            onToggle = { listKey ->
                                pickerMembership = toggleTrackingLibraryMembership(
                                    tabs = pickerTabs,
                                    membership = pickerMembership,
                                    key = listKey,
                                )
                            },
                            onDismiss = {
                                if (!pickerPending) {
                                    showLibraryListPicker = false
                                }
                            },
                            onSave = {
                                detailsScope.launch {
                                    pickerPending = true
                                    pickerError = null
                                    val item = meta.toLibraryItem(savedAtEpochMs = 0L)
                                    val desiredMembership = pickerMembership.toMap()
                                    val applyMembership: suspend (Set<TrackingProviderId>) ->
                                        TrackingMembershipApplyResult = { confirmedProviders ->
                                        LibraryRepository.applyMembershipChanges(
                                            item = item,
                                            desiredMembership = desiredMembership,
                                            confirmedRemovalProviders = confirmedProviders,
                                        )
                                    }
                                    val completeMembershipUpdate: suspend (TrackingMembershipApplyResult) -> Unit = { result ->
                                        showTrackingMembershipRewriteFeedback(result)
                                        showLibraryListPicker = false
                                    }
                                    executeTrackingMembershipOperation(
                                        operation = { applyMembership(emptySet()) },
                                        onSuccess = { result ->
                                            if (result.requiresRemovalConfirmation) {
                                                pendingTrackingRemoval = PendingTrackingMembershipRemoval(
                                                    itemTitle = item.name,
                                                    confirmations = result.requiredRemovalConfirmations,
                                                    retry = applyMembership,
                                                    onApplied = completeMembershipUpdate,
                                                    onFailure = { error ->
                                                        pickerError = error.message
                                                            ?: trackingListsUpdateFailedMessage
                                                    },
                                                )
                                            } else {
                                                completeMembershipUpdate(result)
                                            }
                                        },
                                        onFailure = { error ->
                                            pickerError = error.message ?: trackingListsUpdateFailedMessage
                                        },
                                    )
                                    pickerPending = false
                                }
                            },
                        )

                        TrackingMembershipRemovalConfirmationHost(
                            pending = pendingTrackingRemoval,
                            onPendingChange = { pendingTrackingRemoval = it },
                        )

                        selectedComment?.let { comment ->
                            val commentIndex = comments.indexOfFirst { it.id == comment.id }.coerceAtLeast(0)
                            CommentDetailSheet(
                                comment = comment,
                                currentIndex = commentIndex,
                                totalCount = comments.size,
                                canGoBack = commentIndex > 0,
                                canGoForward = commentIndex < comments.size - 1,
                                onPrevious = {
                                    if (commentIndex > 0) {
                                        selectedComment = comments[commentIndex - 1]
                                    }
                                },
                                onNext = {
                                    val nextIndex = commentIndex + 1
                                    if (nextIndex < comments.size) {
                                        selectedComment = comments[nextIndex]
                                    }
                                    if (nextIndex >= comments.size - 3 && commentsCurrentPage < commentsPageCount) {
                                        detailsScope.launch {
                                            isCommentsLoadingMore = true
                                            try {
                                                val nextPage = commentsCurrentPage + 1
                                                val result = TraktCommentsRepository.getCommentsPage(meta, page = nextPage)
                                                val existingIds = comments.map { it.id }.toSet()
                                                val newComments = result.items.filter { it.id !in existingIds }
                                                comments = comments + newComments
                                                commentsCurrentPage = result.currentPage
                                                commentsPageCount = result.pageCount
                                            } catch (_: Exception) { }
                                            isCommentsLoadingMore = false
                                        }
                                    }
                                },
                                onDismiss = { selectedComment = null },
                            )
                        }
                    }
                }
            }
        }

        if (displayedMeta == null) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val loadingBackButtonStartPadding = if (isDesktop) {
                    desktopBackButtonStartPadding
                } else {
                    12.dp
                }
                val loadingBackButtonTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + if (isDesktop) {
                    desktopBackButtonTopPadding
                } else {
                    8.dp
                }
                NuvioBackButton(
                    usePageStyle = true,
                    onClick = onBack,
                    modifier = Modifier.padding(
                        start = loadingBackButtonStartPadding,
                        top = loadingBackButtonTopPadding,
                    ),
                    containerColor = if (isDesktop) Color.Black.copy(alpha = 0.34f) else Color.Transparent,
                    showContainerOnDesktop = isDesktop,
                    contentColor = MaterialTheme.colorScheme.onBackground,
                    buttonSize = if (isDesktop) 48.dp else 40.dp,
                    iconSize = 24.dp,
                )
            }
        }
        }

        primaryPlayMenu?.let { (invocation, actions) ->
            NuvioActionMenu(
                invocation = invocation,
                actions = actions,
                hazeState = episodeOverlayHazeState,
                onDismissed = {
                    if (primaryPlayMenu?.first === invocation) primaryPlayMenu = null
                },
            )
        }

        val meta = displayedMeta
        val episodeMenuActions: @Composable (MetaDetails, MetaVideo) -> List<ActionMenuAction> = { meta, selectedEpisode ->
            val todayIsoDate = CurrentDateProvider.todayIsoDate()
            val isSelectedEpisodeWatched = remember(meta, selectedEpisode, watchedUiState.watchedKeys, progressByVideoId) {
                isEpisodeWatchedForActions(
                    meta = meta,
                    episode = selectedEpisode,
                    watchedKeys = watchedUiState.watchedKeys,
                    progressByVideoId = progressByVideoId,
                )
            }
            val previousEpisodes = remember(meta, selectedEpisode, todayIsoDate) {
                meta.previousReleasedEpisodesBefore(
                    target = selectedEpisode,
                    todayIsoDate = todayIsoDate,
                )
            }
            val seasonEpisodes = remember(meta, selectedEpisode, todayIsoDate) {
                meta.releasedEpisodesForSeason(
                    seasonNumber = selectedEpisode.season,
                    todayIsoDate = todayIsoDate,
                )
            }
            val arePreviousEpisodesWatched = remember(previousEpisodes, watchedUiState.watchedKeys, progressByVideoId) {
                areEpisodesWatchedForActions(
                    meta = meta,
                    episodes = previousEpisodes,
                    watchedKeys = watchedUiState.watchedKeys,
                    progressByVideoId = progressByVideoId,
                )
            }
            val isSeasonWatched = remember(seasonEpisodes, watchedUiState.watchedKeys, progressByVideoId) {
                areEpisodesWatchedForActions(
                    meta = meta,
                    episodes = seasonEpisodes,
                    watchedKeys = watchedUiState.watchedKeys,
                    progressByVideoId = progressByVideoId,
                )
            }
            val seasonLabel = selectedEpisode.season?.let {
                stringResource(Res.string.episodes_season, it)
            } ?: stringResource(Res.string.episodes_specials)
            val episodeRating = remember(meta, selectedEpisode) {
                TrackingRatings.current(meta.ratingReference(selectedEpisode))
            }
            buildList {
                if (episodeRating.isAvailable) {
                    val rated = episodeRating.rating
                    add(
                        ActionMenuAction(
                            icon = if (rated != null) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            label = rated?.let { formatRating(it) } ?: stringResource(Res.string.rating_rate_episode),
                            onSelected = { episodeToRate = selectedEpisode },
                        ),
                    )
                }
                add(
                    ActionMenuAction(
                        icon = Icons.Default.CheckCircle,
                        label = if (isSelectedEpisodeWatched) {
                            stringResource(Res.string.episode_mark_unwatched)
                        } else {
                            stringResource(Res.string.episode_mark_watched)
                        },
                        onSelected = {
                            WatchingActions.toggleEpisodeWatched(
                                meta = meta,
                                episode = selectedEpisode,
                                isCurrentlyWatched = isSelectedEpisodeWatched,
                            )
                        },
                    ),
                )
                if (previousEpisodes.isNotEmpty()) {
                    add(
                        ActionMenuAction(
                            icon = Icons.Default.DoneAll,
                            label = if (arePreviousEpisodesWatched) {
                                stringResource(Res.string.episode_mark_previous_unwatched)
                            } else {
                                stringResource(Res.string.episode_mark_previous_watched)
                            },
                            onSelected = {
                                WatchingActions.togglePreviousEpisodesWatched(
                                    meta = meta,
                                    episodes = previousEpisodes,
                                    areCurrentlyWatched = arePreviousEpisodesWatched,
                                )
                            },
                        ),
                    )
                }
                add(
                    ActionMenuAction(
                        icon = Icons.Default.PlaylistAddCheckCircle,
                        label = if (isSeasonWatched) {
                            stringResource(Res.string.episode_mark_season_unwatched, seasonLabel)
                        } else {
                            stringResource(Res.string.episode_mark_season_watched, seasonLabel)
                        },
                        onSelected = {
                            WatchingActions.toggleSeasonWatched(
                                meta = meta,
                                episodes = seasonEpisodes,
                                areCurrentlyWatched = isSeasonWatched,
                            )
                        },
                    ),
                )
                if (onPlayManually != null && StreamAutoPlayPolicy.isEffectivelyEnabled(playerSettingsUiState)) {
                    add(
                        ActionMenuAction(
                            icon = Icons.Default.PlayArrow,
                            label = stringResource(Res.string.play_manually),
                            onSelected = {
                                val playbackVideoId = buildPlaybackVideoId(
                                    parentMetaId = meta.id,
                                    seasonNumber = selectedEpisode.season,
                                    episodeNumber = selectedEpisode.episode,
                                    fallbackVideoId = selectedEpisode.id,
                                )
                                val streamVideoId = selectedEpisode.id.takeIf { it.isNotBlank() } ?: playbackVideoId
                                val savedProgress = progressByVideoId[streamVideoId]
                                    ?.takeUnless { it.isCompleted }
                                onPlayManually.invoke(
                                    meta.type,
                                    streamVideoId,
                                    meta.id,
                                    meta.type,
                                    meta.name,
                                    meta.logo,
                                    meta.poster,
                                    meta.background,
                                    selectedEpisode.season,
                                    selectedEpisode.episode,
                                    selectedEpisode.title,
                                    selectedEpisode.thumbnail,
                                    selectedEpisode.overview,
                                    savedProgress?.lastPositionMs,
                                )
                            },
                        ),
                    )
                }
                val playbackVideoId = buildPlaybackVideoId(
                    parentMetaId = meta.id,
                    seasonNumber = selectedEpisode.season,
                    episodeNumber = selectedEpisode.episode,
                    fallbackVideoId = selectedEpisode.id,
                )
                val streamVideoId = selectedEpisode.id.takeIf { it.isNotBlank() } ?: playbackVideoId
                if (onStartFromBeginning != null && playbackAvailability.canPlay(
                        type = meta.type,
                        videoId = streamVideoId,
                        parentMetaId = meta.id,
                        seasonNumber = selectedEpisode.season,
                        episodeNumber = selectedEpisode.episode,
                    )) {
                    add(ActionMenuAction(
                        icon = Icons.Default.Replay,
                        label = stringResource(Res.string.cw_action_start_from_beginning),
                        onSelected = {
                            onStartFromBeginning.invoke(
                                meta.type, streamVideoId, meta.id, meta.type, meta.name, meta.logo,
                                meta.poster, meta.background, selectedEpisode.season, selectedEpisode.episode,
                                selectedEpisode.title, selectedEpisode.thumbnail, selectedEpisode.overview, 0L,
                            )
                        },
                    ))
                }
            }
        }

        RemoteCardMenus.Provide { target ->
            if (target is RemoteCardMenus.Target.Episode && meta != null && target.detailsKey == "${meta.type}:${meta.id}") {
                episodeMenuActions(meta, target.episode)
            } else null
        }

        val selectedEpisode = selectedEpisodeForActions
        val zoomAnchor = selectedEpisodeMenuInvocation
        if (meta != null && selectedEpisode != null && zoomAnchor != null) {
            NuvioActionMenu(
                invocation = zoomAnchor,
                actions = episodeMenuActions(meta, selectedEpisode),
                hazeState = episodeOverlayHazeState,
                onDismissed = {
                    if (selectedEpisodeMenuInvocation === zoomAnchor) {
                        selectedEpisodeForActions = null
                        selectedEpisodeMenuInvocation = null
                    }
                },
            )
        }

        val selectedSeason = selectedSeasonForActions
        val seasonInvocation = selectedSeasonMenuInvocation
        if (meta != null && selectedSeason != null && seasonInvocation != null) {
            val todayIsoDate = CurrentDateProvider.todayIsoDate()
            val seasonLabel = selectedSeasonLabel(selectedSeason)
            val seasonEpisodes = remember(meta, selectedSeason, todayIsoDate) {
                meta.releasedEpisodesForSeason(
                    seasonNumber = selectedSeason,
                    todayIsoDate = todayIsoDate,
                )
            }
            val previousSeasonEpisodes = remember(meta, selectedSeason, todayIsoDate) {
                val normalizedSelectedSeason = selectedSeason.coerceAtLeast(0)
                meta.releasedPlayableEpisodes(todayIsoDate)
                    .filter { episode ->
                        val season = episode.season?.coerceAtLeast(0) ?: 0
                        season > 0 && season < normalizedSelectedSeason
                    }
            }
            val isSeasonWatched = remember(seasonEpisodes, watchedUiState.watchedKeys, progressByVideoId) {
                areEpisodesWatchedForActions(
                    meta = meta,
                    episodes = seasonEpisodes,
                    watchedKeys = watchedUiState.watchedKeys,
                    progressByVideoId = progressByVideoId,
                )
            }
            val canMarkPreviousSeasons = remember(previousSeasonEpisodes, watchedUiState.watchedKeys, progressByVideoId) {
                previousSeasonEpisodes.any { episode ->
                    !isEpisodeWatchedForActions(
                        meta = meta,
                        episode = episode,
                        watchedKeys = watchedUiState.watchedKeys,
                        progressByVideoId = progressByVideoId,
                    )
                }
            }
            SeasonWatchedActionMenu(
                invocation = seasonInvocation,
                hazeState = episodeOverlayHazeState,
                seasonLabel = seasonLabel,
                isSeasonWatched = isSeasonWatched,
                canMarkPreviousSeasons = canMarkPreviousSeasons,
                onDismiss = {
                    if (selectedSeasonMenuInvocation === seasonInvocation) {
                        selectedSeasonForActions = null
                        selectedSeasonMenuInvocation = null
                    }
                },
                onToggleSeasonWatched = {
                    WatchingActions.toggleSeasonWatched(
                        meta = meta,
                        episodes = seasonEpisodes,
                        areCurrentlyWatched = isSeasonWatched,
                    )
                },
                onMarkPreviousSeasonsWatched = {
                    WatchingActions.togglePreviousEpisodesWatched(
                        meta = meta,
                        episodes = previousSeasonEpisodes,
                        areCurrentlyWatched = false,
                    )
                },
            )
        }

        val ratedEpisode = episodeToRate
        if (meta != null && ratedEpisode != null) {
            val ratingMedia = remember(meta, ratedEpisode) { meta.ratingReference(ratedEpisode) }
            val ratingState by rememberRatingState(ratingMedia)
            RatingSheet(
                media = ratingMedia,
                title = localizedEpisodeTitle(ratedEpisode.title, ratedEpisode.episode) ?: ratedEpisode.title,
                subtitle = localizedSeasonEpisodeCode(ratedEpisode.season, ratedEpisode.episode),
                state = ratingState,
                onDismiss = { episodeToRate = null },
            )
        }
    }
}

private fun MetaDetails.isSeriesLikeForEpisodeRatings(): Boolean {
    val normalizedType = type.trim().lowercase()
    val hasNumberedEpisodes = videos.any { it.season != null && it.episode != null }
    return hasNumberedEpisodes && normalizedType in setOf("series", "show", "tv", "tvshow")
}

@Composable
private fun selectedSeasonLabel(season: Int): String =
    if (season == 0) {
        stringResource(Res.string.episodes_specials)
    } else {
        stringResource(Res.string.episodes_season, season)
    }

private fun isEpisodeWatchedForActions(
    meta: MetaDetails,
    episode: MetaVideo,
    watchedKeys: Set<String>,
    progressByVideoId: Map<String, WatchProgressEntry>,
): Boolean {
    val episodeVideoId = buildPlaybackVideoId(
        parentMetaId = meta.id,
        seasonNumber = episode.season,
        episodeNumber = episode.episode,
        fallbackVideoId = episode.id,
    )
    return progressByVideoId[episodeVideoId]?.isEffectivelyCompleted == true ||
        WatchingState.isEpisodeWatched(
            watchedKeys = watchedKeys,
            metaType = meta.type,
            metaId = meta.id,
            episode = episode,
        )
}

private fun areEpisodesWatchedForActions(
    meta: MetaDetails,
    episodes: Collection<MetaVideo>,
    watchedKeys: Set<String>,
    progressByVideoId: Map<String, WatchProgressEntry>,
): Boolean = episodes.isNotEmpty() && episodes.all { episode ->
    isEpisodeWatchedForActions(
        meta = meta,
        episode = episode,
        watchedKeys = watchedKeys,
        progressByVideoId = progressByVideoId,
    )
}

/**
 * The details presence for a title. The navigation host and the details screen both publish it; one
 * recipe means they publish equal snapshots, which the presence flow drops instead of re-sending.
 * Uses the loaded meta when it has a name, else the route's title and poster.
 */
internal fun detailsPresenceSnapshot(
    id: String,
    meta: MetaDetails?,
    fallbackTitle: String? = null,
    fallbackPosterUrl: String? = null,
): PresenceSnapshot.Details? {
    val metaName = meta?.name?.takeIf { it.isNotBlank() }
    val title = metaName ?: fallbackTitle?.takeIf { it.isNotBlank() } ?: return null
    return PresenceSnapshot.Details(
        title = title,
        posterUrl = if (metaName != null) meta?.poster else fallbackPosterUrl,
        imdbId = extractImdbId(id) ?: extractImdbId(meta?.id) ?: extractImdbId(meta?.imdbId),
    )
}

private fun extractImdbId(value: String?): String? =
    value
        ?.trim()
        ?.split(':', '/', '?', '&')
        ?.firstOrNull { part -> part.startsWith("tt", ignoreCase = true) }
        ?.takeIf { it.length > 2 }

private fun extractTmdbId(value: String?): Int? {
    val trimmed = value?.trim().orEmpty()
    if (trimmed.isBlank()) return null
    return trimmed
        .takeIf { it.startsWith("tmdb:", ignoreCase = true) }
        ?.substringAfter(':')
        ?.substringBefore(':')
        ?.substringBefore('/')
        ?.toIntOrNull()
}

/**
 * Stand-in for the details hero while a carried Persistent Hero title loads. It lays the carried preview out
 * exactly like the loaded [DesktopDetailHero], so the logo and metadata do not first appear in the home hero's
 * bottom-anchored layout stretched over the whole screen and then jump into place.
 */
@Composable
private fun PersistentHeroDetailsPlaceholder(
    preview: MetaPreview,
    heroDetails: PersistentHeroDetails,
    settings: MetaScreenSettingsUiState,
    isMdbListActive: Boolean,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier) {
        val useDesktopDetailLayout = isDesktop && maxWidth >= 1000.dp
        val isDesktopOrTablet = useDesktopDetailLayout || maxWidth >= 720.dp
        val useEnhancedLayout = isDesktopOrTablet && settings.episodeCardStyle == MetaEpisodeCardStyle.Enhanced
        if (!useDesktopDetailLayout && !useEnhancedLayout) {
            PersistentHomeHero(
                item = preview,
                onDetailsClick = null,
                logo = heroDetails.logo,
                showImdbRating = settings.showOverallRatings,
                showMdbListRatings = isMdbListActive,
                modifier = Modifier.fillMaxSize(),
                showMetadataBadge = heroDetails.showMetadataBadge,
            )
            return@BoxWithConstraints
        }
        val meta = remember(preview) {
            MetaDetails(
                id = preview.id,
                type = preview.type,
                name = preview.name,
                imdbId = preview.imdbId,
                poster = preview.poster,
                background = preview.banner,
                logo = preview.logo,
                description = preview.description,
                releaseInfo = preview.releaseInfo,
                status = preview.status,
                imdbRating = preview.imdbRating,
                ageRating = preview.ageRating,
                runtime = preview.runtime,
                externalRatings = if (isMdbListActive) preview.externalRatings else emptyList(),
                genres = preview.genres,
                language = preview.language,
                imdbScore = preview.imdbScore,
                tmdbScore = preview.tmdbScore,
            )
        }
        val playLabel = stringResource(Res.string.action_play)
        val isSaved = remember(preview.id, preview.type) { LibraryRepository.isSaved(preview.id, preview.type) }
        val hero: @Composable (Modifier, Boolean) -> Unit = { heroModifier, compact ->
            DesktopDetailHero(
                meta = meta,
                logoPlaceholder = heroDetails.logo,
                showOverallRatings = settings.showOverallRatings,
                isMdbListActive = isMdbListActive,
                playButtonLabel = playLabel,
                isPrimaryPlayEnabled = false,
                isSaved = isSaved,
                isWatched = false,
                onHeightChanged = {},
                heroTrailerSourceUrl = null,
                heroTrailerReady = false,
                heroTrailerMuted = true,
                onHeroTrailerMuteToggle = {},
                onPlayClick = {},
                onPlayLongClick = null,
                onShuffleClick = null,
                shuffleEnabled = false,
                onWatchedClick = {},
                onSaveClick = {},
                onSaveLongClick = null,
                modifier = heroModifier,
                compact = compact,
                isEnhanced = useEnhancedLayout,
            )
        }
        if (useEnhancedLayout) {
            // Episodes are not known yet; series almost always have them, which compacts the hero to the top.
            val hasEpisodes = preview.type.equals("series", ignoreCase = true)
            val viewportHeight = maxHeight
            Box(Modifier.heightIn(min = viewportHeight).fillMaxWidth()) {
                EnhancedDetailPage(viewportHeight, hasEpisodes) {
                    hero(
                        if (hasEpisodes) Modifier.fillMaxWidth() else Modifier.fillMaxWidth().heightIn(min = viewportHeight),
                        hasEpisodes,
                    )
                }
            }
        } else {
            hero(Modifier, false)
        }
    }
}

internal fun MetaDetails.toMetaPreview(): MetaPreview =
    MetaPreview(
        id = id,
        type = type,
        name = name,
        poster = poster,
        banner = background,
        logo = logo,
        description = description,
        releaseInfo = releaseInfo,
        imdbRating = imdbRating,
        genres = genres,
    )

private fun LazyListScope.configuredMetaSectionItems(
    settings: MetaScreenSettingsUiState,
    isMdbListActive: Boolean,
    meta: MetaDetails,
    isTablet: Boolean,
    contentHorizontalPadding: Dp = 0.dp,
    startPadding: Dp = contentHorizontalPadding,
    endPadding: Dp = contentHorizontalPadding,
    contentMaxWidth: Dp,
    playButtonLabel: String,
    isPrimaryPlayEnabled: Boolean,
    isSaved: Boolean,
    isWatched: Boolean,
    onPrimaryPlayClick: () -> Unit,
    onShuffleClick: (() -> Unit)?,
    shuffleEnabled: Boolean,
    onPrimaryPlayLongClick: (() -> Unit)?,
    onSaveClick: () -> Unit,
    onSaveLongClick: (() -> Unit)?,
    onWatchedClick: () -> Unit,
    showManualPlayOption: Boolean,
    preferredEpisodeSeasonNumber: Int?,
    preferredEpisodeNumber: Int?,
    hasProductionSection: Boolean,
    hasTrailersSection: Boolean,
    hasEpisodes: Boolean,
    hasAdditionalInfoSection: Boolean,
    hasCollectionSection: Boolean,
    hasMoreLikeThisSection: Boolean,
    shouldShowComments: Boolean,
    comments: List<TraktCommentReview>,
    isCommentsLoading: Boolean,
    isCommentsLoadingMore: Boolean,
    commentsCurrentPage: Int,
    commentsPageCount: Int,
    commentsError: String?,
    episodeImdbRatings: Map<Pair<Int, Int>, Double>,
    episodeListGroupedEpisodes: Map<Int, List<MetaVideo>>,
    episodeListSeasons: List<Int>,
    episodeListCurrentSeason: Int?,
    onEpisodeListSeasonSelect: (Int) -> Unit,
    onRetryComments: () -> Unit,
    onLoadMoreComments: () -> Unit,
    onCommentClick: (TraktCommentReview) -> Unit,
    onTrailerClick: (MetaTrailer) -> Unit,
    progressByVideoId: Map<String, WatchProgressEntry>,
    watchedKeys: Set<String>,
    fullyWatchedSeriesKeys: Set<String> = emptySet(),
    blurUnwatchedEpisodes: Boolean,
    onEpisodeClick: (MetaVideo) -> Unit,
    onEpisodeLongPress: (MetaVideo) -> Unit,
    onSeasonLongPress: (Int) -> Unit,
    onOpenMeta: ((MetaPreview) -> Unit)?,
    onCastClick: ((MetaPerson, String?) -> Unit)?,
    onCompanyClick: ((MetaCompany, String) -> Unit)?,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
) {
    val enabledItems = settings.items.filter { it.enabled }
    fun sectionHasContent(key: MetaScreenSectionKey): Boolean =
        metaSectionHasContent(
            key = key,
            meta = meta,
            hasProductionSection = hasProductionSection,
            hasTrailersSection = hasTrailersSection,
            hasEpisodes = hasEpisodes,
            hasAdditionalInfoSection = hasAdditionalInfoSection,
            hasCollectionSection = hasCollectionSection,
            hasMoreLikeThisSection = hasMoreLikeThisSection,
            shouldShowComments = shouldShowComments,
            comments = comments,
            isCommentsLoading = isCommentsLoading,
            commentsError = commentsError,
        )

    fun addSectionItem(
        key: String,
        sectionItems: List<MetaScreenSectionItem>,
        forceTabLayout: Boolean = settings.tabLayout,
    ) {
        item(key = key) {
            DetailSectionContainer(
                startPadding = startPadding,
                endPadding = endPadding,
                contentMaxWidth = contentMaxWidth,
            ) {
                ConfiguredMetaSections(
                    settings = settings.copy(
                        items = sectionItems,
                        tabLayout = forceTabLayout,
                    ),
                    isMdbListActive = isMdbListActive,
                    meta = meta,
                    isTablet = isTablet,
                    horizontalScrollPadding = endPadding,
                    playButtonLabel = playButtonLabel,
                    isPrimaryPlayEnabled = isPrimaryPlayEnabled,
                    isSaved = isSaved,
                    isWatched = isWatched,
                    onPrimaryPlayClick = onPrimaryPlayClick,
                    onShuffleClick = onShuffleClick,
                    shuffleEnabled = shuffleEnabled,
                    onPrimaryPlayLongClick = onPrimaryPlayLongClick,
                    onSaveClick = onSaveClick,
                    onSaveLongClick = onSaveLongClick,
                    onWatchedClick = onWatchedClick,
                    showManualPlayOption = showManualPlayOption,
                    preferredEpisodeSeasonNumber = preferredEpisodeSeasonNumber,
                    preferredEpisodeNumber = preferredEpisodeNumber,
                    hasProductionSection = hasProductionSection,
                    hasTrailersSection = hasTrailersSection,
                    hasEpisodes = hasEpisodes,
                    hasAdditionalInfoSection = hasAdditionalInfoSection,
                    hasCollectionSection = hasCollectionSection,
                    hasMoreLikeThisSection = hasMoreLikeThisSection,
                    shouldShowComments = shouldShowComments,
                    comments = comments,
                    isCommentsLoading = isCommentsLoading,
                    isCommentsLoadingMore = isCommentsLoadingMore,
                    commentsCurrentPage = commentsCurrentPage,
                    commentsPageCount = commentsPageCount,
                    commentsError = commentsError,
                    episodeImdbRatings = episodeImdbRatings,
                    onRetryComments = onRetryComments,
                    onLoadMoreComments = onLoadMoreComments,
                    onCommentClick = onCommentClick,
                    onTrailerClick = onTrailerClick,
                    progressByVideoId = progressByVideoId,
                    watchedKeys = watchedKeys,
                    fullyWatchedSeriesKeys = fullyWatchedSeriesKeys,
                    blurUnwatchedEpisodes = blurUnwatchedEpisodes,
                    onEpisodeClick = onEpisodeClick,
                    onEpisodeLongPress = onEpisodeLongPress,
                    onSeasonLongPress = onSeasonLongPress,
                    onOpenMeta = onOpenMeta,
                    onCastClick = onCastClick,
                    onCompanyClick = onCompanyClick,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope,
                )
            }
        }
    }

    fun addLazyEpisodeListItems(key: String) {
        val currentSeason = episodeListCurrentSeason ?: return
        val episodes = episodeListGroupedEpisodes[currentSeason].orEmpty()

        item(
            key = "$key-header",
            contentType = "detail-episode-header",
        ) {
            DetailSectionContainer(
                startPadding = startPadding,
                endPadding = endPadding,
                contentMaxWidth = contentMaxWidth,
                bottomPadding = if (isDesktop) 8.dp else 12.dp,
            ) {
                DetailSeriesListHeader(
                    meta = meta,
                    groupedEpisodes = episodeListGroupedEpisodes,
                    seasons = episodeListSeasons,
                    currentSeason = currentSeason,
                    horizontalScrollPadding = endPadding,
                    onSeasonSelect = onEpisodeListSeasonSelect,
                    onSeasonLongPress = onSeasonLongPress,
                )
            }
        }

        if (episodes.isEmpty()) {
            item(
                key = "$key-empty",
                contentType = "detail-episode-empty",
            ) {
                val isFillerEnabled by remember {
                    AnimeFillerSettingsRepository.ensureLoaded()
                    AnimeFillerSettingsRepository.enabled
                }.collectAsStateWithLifecycle()
                val hideFillerEpisodes by remember {
                    AnimeFillerSettingsRepository.ensureLoaded()
                    AnimeFillerSettingsRepository.hideFillers
                }.collectAsStateWithLifecycle()
                val isHidingFillers = isFillerEnabled && hideFillerEpisodes

                DetailSectionContainer(
                    startPadding = startPadding,
                    endPadding = endPadding,
                    contentMaxWidth = contentMaxWidth,
                    bottomPadding = 20.dp,
                ) {
                    Text(
                        text = if (isHidingFillers) {
                            stringResource(Res.string.anime_filler_all_hidden)
                        } else {
                            stringResource(Res.string.compose_player_no_episodes_available)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp),
                    )
                }
            }
            return
        }

        itemsIndexed(
            items = episodes,
            key = { index, episode ->
                "$key-episode-$currentSeason-${episode.episode}-${episode.id}-$index"
            },
            contentType = { _, _ -> "detail-episode" },
        ) { index, episode ->
            DetailSectionContainer(
                startPadding = startPadding,
                endPadding = endPadding,
                contentMaxWidth = contentMaxWidth,
                bottomPadding = if (index == episodes.lastIndex) 20.dp else 12.dp,
            ) {
                DetailSeriesListEpisode(
                    meta = meta,
                    episode = episode,
                    progressByVideoId = progressByVideoId,
                    watchedKeys = watchedKeys,
                    episodeRatings = episodeImdbRatings,
                    episodeRatingsVisibility = settings.episodeRatingsVisibility,
                    blurUnwatchedEpisodes = blurUnwatchedEpisodes,
                    onEpisodeClick = onEpisodeClick,
                    onEpisodeLongPress = onEpisodeLongPress,
                )
            }
        }
    }

    fun addStandaloneSection(
        section: MetaScreenSectionItem,
        key: String,
        forceTabLayout: Boolean = false,
    ) {
        if (section.key == MetaScreenSectionKey.EPISODES && settings.episodeCardStyle == MetaEpisodeCardStyle.List) {
            addLazyEpisodeListItems(key)
        } else {
            addSectionItem(
                key = key,
                sectionItems = listOf(section),
                forceTabLayout = forceTabLayout,
            )
        }
    }

    if (!settings.tabLayout) {
        enabledItems
            .filter { sectionHasContent(it.key) }
            .forEach { section ->
                addStandaloneSection(
                    section = section,
                    key = "detail-section-${section.key.name}",
                )
            }
        return
    }

    val processedGroups = mutableSetOf<Int>()
    enabledItems.forEach { section ->
        val groupId = section.tabGroupForRendering(settings.episodeCardStyle)
        if (groupId == null) {
            if (sectionHasContent(section.key)) {
                addStandaloneSection(
                    section = section,
                    key = "detail-section-${section.key.name}",
                    forceTabLayout = true,
                )
            }
        } else if (groupId !in processedGroups) {
            processedGroups.add(groupId)
            val groupMembers = enabledItems.filter { item ->
                item.tabGroupForRendering(settings.episodeCardStyle) == groupId && sectionHasContent(item.key)
            }
            if (groupMembers.isNotEmpty()) {
                if (groupMembers.size == 1) {
                    addStandaloneSection(
                        section = groupMembers.single(),
                        key = "detail-section-group-$groupId",
                    )
                } else {
                    addSectionItem(
                        key = "detail-section-group-$groupId",
                        sectionItems = groupMembers,
                        forceTabLayout = true,
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailSectionContainer(
    horizontalPadding: Dp = 0.dp,
    startPadding: Dp = horizontalPadding,
    endPadding: Dp = horizontalPadding,
    contentMaxWidth: Dp,
    bottomPadding: Dp = 20.dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = startPadding, end = endPadding)
            .padding(bottom = bottomPadding),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (contentMaxWidth == Dp.Unspecified) {
                        Modifier
                    } else {
                        Modifier.widthIn(max = contentMaxWidth)
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalVerticalBarPadding provides PaddingValues(), content)
        }
    }
}

private fun metaSectionHasContent(
    key: MetaScreenSectionKey,
    meta: MetaDetails,
    hasProductionSection: Boolean,
    hasTrailersSection: Boolean,
    hasEpisodes: Boolean,
    hasAdditionalInfoSection: Boolean,
    hasCollectionSection: Boolean,
    hasMoreLikeThisSection: Boolean,
    shouldShowComments: Boolean,
    comments: List<TraktCommentReview>,
    isCommentsLoading: Boolean,
    commentsError: String?,
): Boolean =
    when (key) {
        MetaScreenSectionKey.ACTIONS -> true
        MetaScreenSectionKey.OVERVIEW -> true
        MetaScreenSectionKey.PRODUCTION -> hasProductionSection
        MetaScreenSectionKey.CAST -> meta.cast.isNotEmpty()
        MetaScreenSectionKey.COMMENTS -> shouldShowComments && (isCommentsLoading || comments.isNotEmpty() || !commentsError.isNullOrBlank())
        MetaScreenSectionKey.TRAILERS -> hasTrailersSection
        MetaScreenSectionKey.EPISODES -> hasEpisodes
        MetaScreenSectionKey.DETAILS -> hasAdditionalInfoSection
        MetaScreenSectionKey.COLLECTION -> !hasEpisodes && hasCollectionSection
        MetaScreenSectionKey.MORE_LIKE_THIS -> hasMoreLikeThisSection
    }

@Composable
@OptIn(ExperimentalSharedTransitionApi::class)
private fun ConfiguredMetaSections(
    settings: MetaScreenSettingsUiState,
    isMdbListActive: Boolean,
    meta: MetaDetails,
    isTablet: Boolean,
    horizontalScrollPadding: Dp,
    playButtonLabel: String,
    isPrimaryPlayEnabled: Boolean,
    isSaved: Boolean,
    isWatched: Boolean,
    onPrimaryPlayClick: () -> Unit,
    onShuffleClick: (() -> Unit)?,
    shuffleEnabled: Boolean,
    onPrimaryPlayLongClick: (() -> Unit)?,
    onSaveClick: () -> Unit,
    onSaveLongClick: (() -> Unit)?,
    onWatchedClick: () -> Unit,
    showManualPlayOption: Boolean,
    preferredEpisodeSeasonNumber: Int?,
    preferredEpisodeNumber: Int?,
    hasProductionSection: Boolean,
    hasTrailersSection: Boolean,
    hasEpisodes: Boolean,
    hasAdditionalInfoSection: Boolean,
    hasCollectionSection: Boolean,
    hasMoreLikeThisSection: Boolean,
    shouldShowComments: Boolean,
    comments: List<TraktCommentReview>,
    isCommentsLoading: Boolean,
    isCommentsLoadingMore: Boolean,
    commentsCurrentPage: Int,
    commentsPageCount: Int,
    commentsError: String?,
    episodeImdbRatings: Map<Pair<Int, Int>, Double>,
    onRetryComments: () -> Unit,
    onLoadMoreComments: () -> Unit,
    onCommentClick: (TraktCommentReview) -> Unit,
    onTrailerClick: (MetaTrailer) -> Unit,
    progressByVideoId: Map<String, WatchProgressEntry>,
    watchedKeys: Set<String>,
    fullyWatchedSeriesKeys: Set<String> = emptySet(),
    blurUnwatchedEpisodes: Boolean,
    onEpisodeClick: (MetaVideo) -> Unit,
    onEpisodeLongPress: (MetaVideo) -> Unit,
    onSeasonLongPress: (Int) -> Unit,
    onOpenMeta: ((MetaPreview) -> Unit)?,
    onCastClick: ((MetaPerson, String?) -> Unit)?,
    onCompanyClick: ((MetaCompany, String) -> Unit)?,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
) {
    val enabledItems = settings.items.filter { it.enabled }

    // Helper to check if a section actually has content to show
    val sectionHasContent: (MetaScreenSectionKey) -> Boolean = { key ->
        when (key) {
            MetaScreenSectionKey.ACTIONS -> true
            MetaScreenSectionKey.OVERVIEW -> true
            MetaScreenSectionKey.PRODUCTION -> hasProductionSection
            MetaScreenSectionKey.CAST -> meta.cast.isNotEmpty()
            MetaScreenSectionKey.COMMENTS -> shouldShowComments && (isCommentsLoading || comments.isNotEmpty() || !commentsError.isNullOrBlank())
            MetaScreenSectionKey.TRAILERS -> hasTrailersSection
            MetaScreenSectionKey.EPISODES -> hasEpisodes
            MetaScreenSectionKey.DETAILS -> hasAdditionalInfoSection
            MetaScreenSectionKey.COLLECTION -> !hasEpisodes && hasCollectionSection
            MetaScreenSectionKey.MORE_LIKE_THIS -> hasMoreLikeThisSection
        }
    }

    @Composable
    fun RenderSection(key: MetaScreenSectionKey, showHeader: Boolean = true) {
        when (key) {
            MetaScreenSectionKey.ACTIONS -> {
                DetailActions(
                    playLabel = playButtonLabel,
                    playEnabled = isPrimaryPlayEnabled,
                    isSaved = isSaved,
                    isWatched = isWatched,
                    isTablet = isTablet,
                    shuffleEnabled = shuffleEnabled,
                    onPlayClick = onPrimaryPlayClick,
                    onPlayLongClick = onPrimaryPlayLongClick,
                    onShuffleClick = onShuffleClick,
                    onWatchedClick = onWatchedClick,
                    onSaveClick = onSaveClick,
                    onSaveLongClick = onSaveLongClick,
                )
            }
            MetaScreenSectionKey.OVERVIEW -> {
                DetailMetaInfo(
                    meta = meta,
                    showOverallRatings = settings.showOverallRatings,
                    isMdbListActive = isMdbListActive,
                    horizontalScrollPadding = horizontalScrollPadding,
                )
            }
            MetaScreenSectionKey.PRODUCTION -> {
                if (hasProductionSection) {
                    DetailProductionSection(meta = meta, showHeader = showHeader, onCompanyClick = onCompanyClick)
                }
            }
            MetaScreenSectionKey.CAST -> {
                DetailCastSection(
                    cast = meta.cast,
                    showHeader = showHeader,
                    horizontalScrollPadding = horizontalScrollPadding,
                    onCastClick = onCastClick,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope,
                )
            }
            MetaScreenSectionKey.COMMENTS -> {
                if (shouldShowComments && (isCommentsLoading || comments.isNotEmpty() || !commentsError.isNullOrBlank())) {
                    DetailCommentsSection(
                        comments = comments,
                        isLoading = isCommentsLoading,
                        isLoadingMore = isCommentsLoadingMore,
                        canLoadMore = commentsCurrentPage < commentsPageCount,
                        error = commentsError,
                        onRetry = onRetryComments,
                        onLoadMore = onLoadMoreComments,
                        onCommentClick = onCommentClick,
                        showHeader = showHeader,
                        horizontalScrollPadding = horizontalScrollPadding,
                    )
                }
            }
            MetaScreenSectionKey.TRAILERS -> {
                if (hasTrailersSection) {
                    DetailTrailersSection(
                        trailers = meta.trailers,
                        onTrailerClick = onTrailerClick,
                        showHeader = showHeader,
                        horizontalScrollPadding = horizontalScrollPadding,
                        fallbackThumbnail = meta.background ?: meta.poster,
                    )
                }
            }
            MetaScreenSectionKey.EPISODES -> {
                if (hasEpisodes) {
                    DetailSeriesContent(
                        meta = meta,
                        showHeader = showHeader,
                        horizontalScrollPadding = horizontalScrollPadding,
                        preferredSeasonNumber = preferredEpisodeSeasonNumber,
                        preferredEpisodeNumber = preferredEpisodeNumber,
                        episodeCardStyle = settings.episodeCardStyle,
                        progressByVideoId = progressByVideoId,
                        watchedKeys = watchedKeys,
                        episodeRatings = episodeImdbRatings,
                        episodeRatingsVisibility = settings.episodeRatingsVisibility,
                        blurUnwatchedEpisodes = blurUnwatchedEpisodes,
                        onEpisodeClick = onEpisodeClick,
                        onEpisodeLongPress = onEpisodeLongPress,
                        onSeasonLongPress = onSeasonLongPress,
                    )
                }
            }
            MetaScreenSectionKey.DETAILS -> {
                if (hasAdditionalInfoSection) {
                    DetailAdditionalInfoSection(meta = meta, showHeader = showHeader)
                }
            }
            MetaScreenSectionKey.COLLECTION -> {
                if (!hasEpisodes && hasCollectionSection) {
                    DetailPosterRailSection(
                        title = meta.collectionName.orEmpty(),
                        items = meta.collectionItems,
                        watchedKeys = watchedKeys,
                        fullyWatchedSeriesKeys = fullyWatchedSeriesKeys,
                        showHeader = showHeader,
                        horizontalScrollPadding = horizontalScrollPadding,
                        onPosterClick = onOpenMeta,
                    )
                }
            }
            MetaScreenSectionKey.MORE_LIKE_THIS -> {
                if (hasMoreLikeThisSection) {
                    val sourceLabel = when (meta.moreLikeThisSource) {
                        MoreLikeThisSource.TMDB -> stringResource(Res.string.detail_more_like_this_powered_by_tmdb)
                        MoreLikeThisSource.TRAKT -> stringResource(Res.string.detail_more_like_this_powered_by_trakt)
                        MoreLikeThisSource.SIMKL -> stringResource(Res.string.detail_more_like_this_powered_by_simkl)
                        null -> null
                    }
                    DetailPosterRailSection(
                        title = stringResource(Res.string.details_more_like_this),
                        items = meta.moreLikeThis,
                        watchedKeys = watchedKeys,
                        fullyWatchedSeriesKeys = fullyWatchedSeriesKeys,
                        showHeader = showHeader,
                        horizontalScrollPadding = horizontalScrollPadding,
                        sourceLabel = sourceLabel,
                        onPosterClick = onOpenMeta,
                    )
                }
            }
        }
    }

    if (!settings.tabLayout) {
        // Standard mode: render sections individually in order
        enabledItems.forEach { section -> RenderSection(section.key) }
    } else {
        // Tab layout mode: group sections by tabGroup, render grouped ones as tabs
        val processedGroups = mutableSetOf<Int>()

        enabledItems.forEach { section ->
            val groupId = section.tabGroup
            if (groupId == null) {
                // Standalone section
                RenderSection(section.key)
            } else if (groupId !in processedGroups) {
                // First encounter of this group — render the whole tabbed group
                processedGroups.add(groupId)
                val groupMembers = enabledItems
                    .filter { it.tabGroup == groupId && sectionHasContent(it.key) }
                if (groupMembers.isEmpty()) return@forEach
                if (groupMembers.size == 1) {
                    // Only one member with content — render standalone
                    RenderSection(groupMembers.first().key)
                } else {
                    TabbedSectionGroup(
                        tabs = groupMembers.map { it.key to it.title },
                    ) { activeKey ->
                        RenderSection(activeKey, showHeader = false)
                    }
                }
            }
            // else: already processed as part of group, skip
        }
    }
}

@Composable
private fun TabbedSectionGroup(
    tabs: List<Pair<MetaScreenSectionKey, String>>,
    content: @Composable (MetaScreenSectionKey) -> Unit,
) {
    if (tabs.isEmpty()) return

    var selectedIndex by remember { mutableIntStateOf(0) }
    val clampedIndex = selectedIndex.coerceIn(0, tabs.lastIndex)
    if (clampedIndex != selectedIndex) selectedIndex = clampedIndex

    val headerColor = MaterialTheme.colorScheme.onBackground

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Tab row using the same style as DetailSectionTitle
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val titleSize = if (maxWidth >= 720.dp) 22.sp else 20.sp
            val headerStyle = MaterialTheme.typography.titleLarge.copy(
                fontSize = titleSize,
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                tabs.forEachIndexed { index, (_, title) ->
                    if (index > 0) {
                        Text(
                            text = "|",
                            style = headerStyle,
                            color = headerColor.copy(alpha = 0.45f),
                            modifier = Modifier.padding(horizontal = 10.dp),
                        )
                    }

                    Text(
                        text = title,
                        style = headerStyle,
                        color = if (index == selectedIndex) {
                            headerColor
                        } else {
                            headerColor.copy(alpha = 0.55f)
                        },
                        maxLines = 1,
                        modifier = Modifier
                            .remoteNavigationTarget().clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { selectedIndex = index },
                    )
                }
            }
        }

        // Content with crossfade
        Crossfade(
            targetState = tabs[selectedIndex].first,
            animationSpec = tween(durationMillis = 200),
            label = "tabbedSectionCrossfade",
        ) { activeKey ->
            content(activeKey)
        }
    }
}

private val tabletHeroSectionKeys = setOf(
    MetaScreenSectionKey.ACTIONS,
    MetaScreenSectionKey.OVERVIEW,
)

private fun detailTabletContentMaxWidth(maxWidth: Dp, isTablet: Boolean): Dp =
    if (!isTablet) {
        maxWidth
    } else {
        (maxWidth * 0.6f).coerceIn(520.dp, 680.dp)
    }

private fun dominantBackdropBlendColor(dominantColor: Color, backgroundColor: Color): Color =
    backgroundColor.blendTowards(dominantColor, fraction = 0.42f)

private fun Color.blendTowards(target: Color, fraction: Float): Color {
    val clamped = fraction.coerceIn(0f, 1f)
    return Color(
        red = red + (target.red - red) * clamped,
        green = green + (target.green - green) * clamped,
        blue = blue + (target.blue - blue) * clamped,
        alpha = alpha + (target.alpha - alpha) * clamped,
    )
}
