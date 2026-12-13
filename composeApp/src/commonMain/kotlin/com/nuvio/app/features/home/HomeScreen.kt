package com.nuvio.app.features.home

import com.nuvio.app.core.ui.verticalRowAnchors
import com.nuvio.app.core.ui.LocalFrostedGlassEnabled
import com.nuvio.app.core.ui.remoteNavigationScrollToTop
import com.nuvio.app.core.ui.BindPosterNavigationPage
import com.nuvio.app.core.ui.PosterNavigationRow
import com.nuvio.app.core.ui.RemotePosterRow
import com.nuvio.app.features.home.stableKey
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.gestures.stopScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.nuvio.app.core.ui.LocalDesktopSidebarContentInset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.AppScreenTab
import com.nuvio.app.isDesktop
import com.nuvio.app.core.auth.AuthRepository
import com.nuvio.app.core.auth.AuthState
import com.nuvio.app.core.network.NetworkCondition
import com.nuvio.app.core.network.NetworkStatusRepository
import com.nuvio.app.core.ui.LocalNuvioBottomNavigationOverlayPadding
import com.nuvio.app.core.ui.LocalNuvioNavBarScrollState
import com.nuvio.app.core.ui.LocalVerticalBarPadding
import com.nuvio.app.core.ui.nuvioHorizontalScrollBleed
import com.nuvio.app.core.ui.ScreenActivityEffect
import com.nuvio.app.core.ui.NuvioScreen
import com.nuvio.app.core.ui.NuvioCardDepthSurface
import com.nuvio.app.core.ui.nuvioCardDepth
import com.nuvio.app.core.ui.NuvioNetworkOfflineCard
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.core.ui.nuvioSafeBottomPadding
import com.nuvio.app.core.ui.rememberHeroStretchState
import com.nuvio.app.core.ui.heroStretchOverscroll
import com.nuvio.app.core.ui.rememberPosterCardStyleUiState
import com.nuvio.app.core.ui.withDuplicateSafeLazyKeys
import com.nuvio.app.core.ui.collectMappedAsState
import com.nuvio.app.features.addons.AddonRepository
import com.nuvio.app.features.addons.ManagedAddon
import com.nuvio.app.features.addons.enabledAddons
import com.nuvio.app.features.servers.ServerRepository
import com.nuvio.app.features.addons.firstEnabledManifestError
import com.nuvio.app.features.calendar.CalendarRepository
import com.nuvio.app.features.cloud.CloudLibraryContentType
import com.nuvio.app.features.cloud.CloudLibraryRepository
import com.nuvio.app.features.cloud.CloudLibraryUiState
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.ui.Alignment
import com.nuvio.app.core.ui.FullscreenActionButton
import com.nuvio.app.core.ui.excludeFromRemoteNavigation
import com.nuvio.app.core.ui.requestAppExitConfirmation
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material3.Icon
import com.nuvio.app.core.ui.navigationGlass
import com.nuvio.app.core.ui.frostedGlassBorder
import com.nuvio.app.core.ui.LocalSurfaceStyle
import com.nuvio.app.features.settings.SurfaceStyle
import androidx.compose.runtime.derivedStateOf
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.nuvio.app.core.ui.desktopTopBarActionIconSize
import com.nuvio.app.core.ui.desktopTopBarPillHeight
import com.nuvio.app.core.ui.desktopTopBarPillTopPadding
import com.nuvio.app.core.ui.NuvioTokens
import com.nuvio.app.core.ui.fullscreenActionHorizontalInsetForWidth
import com.nuvio.app.core.ui.isFullscreenActionSupported
import com.nuvio.app.features.cloud.findPlaybackTargetForProgress
import com.nuvio.app.features.details.MetaDetails
import com.nuvio.app.features.details.MetaDetailsRepository
import com.nuvio.app.features.details.MetaVideo
import com.nuvio.app.features.details.SeriesPrimaryAction
import com.nuvio.app.features.details.seriesPrimaryAction
import com.nuvio.app.features.home.components.HomeCatalogRowSection
import com.nuvio.app.features.home.components.HomeContinueWatchingSection
import com.nuvio.app.features.home.components.HomeEmptyStateCard
import com.nuvio.app.features.home.components.HomeHeroReservedSpace
import com.nuvio.app.features.home.components.HomeHeroSection
import com.nuvio.app.features.home.components.HomeInteractiveGradientBackground
import com.nuvio.app.features.home.components.HomeSkeletonHero
import com.nuvio.app.features.home.components.HomeSkeletonRow
import com.nuvio.app.features.home.components.AppInterfaceCycleButton
import com.nuvio.app.features.home.components.HomeCatalogRail
import com.nuvio.app.features.home.components.HomeCatalogRailEntry
import com.nuvio.app.features.home.components.PersistentHeroPane
import com.nuvio.app.core.ui.ImmersiveChromeHost
import com.nuvio.app.features.home.components.persistentHeroHeight
import com.nuvio.app.features.home.components.persistentHeroRowReserve
import com.nuvio.app.features.home.components.persistentHeroTrailerPillReserve
import com.nuvio.app.features.home.components.toPersistentHeroPreview
import com.nuvio.app.features.home.components.ContinueWatchingLayout
import com.nuvio.app.features.tracking.TrackingSettingsRepository
import com.nuvio.app.features.tracking.WatchProgressSource
import com.nuvio.app.features.watched.WatchedItem
import com.nuvio.app.features.watched.WatchedRepository
import com.nuvio.app.features.watched.WatchedUiState
import com.nuvio.app.features.watched.episodePlaybackId
import com.nuvio.app.features.watched.resolveWatchedBadgesBulk
import com.nuvio.app.features.watched.watchedItemKey
import com.nuvio.app.features.watchprogress.CachedInProgressItem
import com.nuvio.app.features.watchprogress.CachedNextUpItem
import com.nuvio.app.features.watchprogress.ContinueWatchingClickAction
import com.nuvio.app.features.watchprogress.ContinueWatchingEnrichmentCache
import com.nuvio.app.features.watchprogress.CurrentDateProvider
import com.nuvio.app.features.watchprogress.ContinueWatchingPreferencesRepository
import com.nuvio.app.features.watchprogress.ContinueWatchingPreferencesUiState
import com.nuvio.app.features.watchprogress.ContinueWatchingItem
import com.nuvio.app.features.watchprogress.continueWatchingItemKey
import com.nuvio.app.features.watchprogress.ContinueWatchingSortMode
import com.nuvio.app.features.watchprogress.isMalformedNextUpSeedContentId
import com.nuvio.app.features.watchprogress.isSeriesTypeForContinueWatching
import com.nuvio.app.features.watchprogress.nextUpDismissKey
import com.nuvio.app.features.watchprogress.parseReleaseDateToEpochMs
import com.nuvio.app.features.watchprogress.resolvedProgressKey
import com.nuvio.app.features.watchprogress.shouldTreatAsInProgressForContinueWatching
import com.nuvio.app.features.watchprogress.shouldUseAsCompletedSeedForContinueWatching
import com.nuvio.app.features.watchprogress.WatchProgressClock
import com.nuvio.app.features.watchprogress.WatchProgressEntry
import com.nuvio.app.features.watchprogress.WatchProgressRepository
import com.nuvio.app.features.watchprogress.WatchProgressUiState
import com.nuvio.app.features.watchprogress.WatchProgressSourceCoordinator
import com.nuvio.app.features.watchprogress.buildContinueWatchingEpisodeSubtitle
import com.nuvio.app.features.watchprogress.continueWatchingEntries
import com.nuvio.app.features.watchprogress.toContinueWatchingItem
import com.nuvio.app.features.watchprogress.toUpNextContinueWatchingItem
import com.nuvio.app.core.ui.DisintegrationRequest
import com.nuvio.app.core.poster.withCustomPosterUrls
import com.nuvio.app.features.watching.application.WatchingState
import com.nuvio.app.features.watching.domain.WatchingContentRef
import com.nuvio.app.features.watching.domain.isReleasedBy
import com.nuvio.app.features.collection.CollectionRepository
import com.nuvio.app.features.collection.Collection
import com.nuvio.app.features.collection.collectionFolderCardKey
import com.nuvio.app.features.profiles.ProfileRepository
import com.nuvio.app.features.home.components.HomeCollectionRowSection
import com.nuvio.app.features.home.components.prefetchDesktopPosterItems
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.yield
import com.nuvio.app.core.ui.desktopCatalogShelfPosterBaseWidthDp
import com.nuvio.app.core.ui.landscapePosterWidth
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource
import com.nuvio.app.features.home.components.continueWatchingHeroViewportReserveHeight
import com.nuvio.app.features.home.components.homeCatalogPreviewLimitForWidth
import com.nuvio.app.features.home.components.homePosterGutterPaddingForWidth
import com.nuvio.app.features.home.components.homeSectionHorizontalPaddingForWidth
import com.nuvio.app.features.home.components.rememberContinueWatchingLayout
import kotlinx.coroutines.CancellationException
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import nuvio.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    topChromePadding: Dp? = null,
    animateCollectionGifs: Boolean = true,
    scrollToTopRequests: Flow<Unit> = emptyFlow(),
    onCatalogClick: ((HomeCatalogSection) -> Unit)? = null,
    onPosterClick: ((MetaPreview) -> Unit)? = null,
    onPosterLongClick: ((MetaPreview) -> Unit)? = null,
    onContinueWatchingClick: ((ContinueWatchingItem) -> Unit)? = null,
    onContinueWatchingLongPress: ((ContinueWatchingItem) -> Unit)? = null,
    onContinueWatchingRemove: ((ContinueWatchingItem) -> Unit)? = null,
    continueWatchingDisintegrationRequest: DisintegrationRequest<String>? = null,
    onFolderClick: ((collectionId: String, folderId: String) -> Unit)? = null,
    onCollectionClick: ((Collection) -> Unit)? = null,
    onFirstCatalogRendered: (() -> Unit)? = null,
    onContinueWatchingViewAll: ((shuffleVisit: Long) -> Unit)? = null,
) {
    LaunchedEffect(Unit) {
        withContext(Dispatchers.Default) {
            CollectionRepository.initialize()
            HomeCatalogSettingsRepository.snapshot()
        }
    }

    val addonSignals by AddonRepository.uiState.collectMappedAsState { state ->
        state.addons.enabledAddons().toHomeAddonSignals()
    }
    val repositoryHomeUiState by HomeRepository.uiState.collectAsStateWithLifecycle()
    val watchedTitlesFilter = rememberWatchedTitlesFilter()
    val homeUiState = remember(repositoryHomeUiState, watchedTitlesFilter) {
        watchedTitlesFilter.visible(repositoryHomeUiState)
    }
    val homeSettingsUiState by remember {
        HomeCatalogSettingsRepository.snapshot()
        HomeCatalogSettingsRepository.uiState
    }.collectAsStateWithLifecycle()
    val persistentHero = homeSettingsUiState.appInterface == AppInterface.PersistentHero
    val homeListState = rememberSaveable(homeSettingsUiState.appInterface, saver = LazyListState.Saver) { LazyListState() }
    val continueWatchingListState = rememberLazyListState()
    val upcomingListState = rememberLazyListState()
    ScreenActivityEffect(homeListState, continueWatchingListState, upcomingListState) { active ->
        if (!active) {
            homeListState.stopScroll(MutatePriority.PreventUserInput)
            continueWatchingListState.stopScroll(MutatePriority.PreventUserInput)
            upcomingListState.stopScroll(MutatePriority.PreventUserInput)
        }
    }
    val collections by CollectionRepository.collections.collectAsStateWithLifecycle()
    val continueWatchingPreferences by ContinueWatchingPreferencesRepository.uiState.collectAsStateWithLifecycle()
    val watchedUiState by WatchedRepository.uiState.collectAsStateWithLifecycle()
    val fullyWatchedSeriesKeys by WatchedRepository.fullyWatchedSeriesKeys.collectAsStateWithLifecycle()
    val watchProgressUiState by WatchProgressRepository.uiState.collectAsStateWithLifecycle()
    val effectiveWatchProgressSource = watchProgressUiState.source
    val profileState by ProfileRepository.state.collectMappedAsState { it.activeProfile?.profileIndex }
    val homeHeroState = rememberHomeHeroState(if (persistentHero) emptyList() else homeUiState.heroItems)
    val activeProfileId = profileState ?: 1
    val networkStatusUiState by NetworkStatusRepository.uiState.collectAsStateWithLifecycle()
    val navBarScrollState = LocalNuvioNavBarScrollState.current
    var observedOfflineState by remember { mutableStateOf(false) }

    ScreenActivityEffect(scrollToTopRequests, homeListState) { active ->
        if (!active) return@ScreenActivityEffect
        scrollToTopRequests.collect {
            homeListState.animateScrollToItem(0)
            navBarScrollState?.expand()
        }
    }

    LaunchedEffect(homeListState, navBarScrollState) {
        snapshotFlow {
            (homeListState.firstVisibleItemIndex * 80f) + homeListState.firstVisibleItemScrollOffset.toFloat()
        }.collect { calculatedOffset ->
            navBarScrollState?.updateScrollOffset(AppScreenTab.Home, calculatedOffset)
        }
    }

    ScreenActivityEffect(networkStatusUiState.condition) { active ->
        if (!active) return@ScreenActivityEffect
        when (networkStatusUiState.condition) {
            NetworkCondition.NoInternet,
            NetworkCondition.ServersUnreachable,
            -> {
                observedOfflineState = true
            }

            NetworkCondition.Online -> {
                if (observedOfflineState) {
                    observedOfflineState = false
                    HomeRepository.refresh(AddonRepository.uiState.value.addons.enabledAddons(), force = true)
                }
            }

            NetworkCondition.Unknown,
            NetworkCondition.Checking,
            -> Unit
        }
    }

    val shuffleVisit = rememberHomeShuffleVisit(activeProfileId)
    val (continueWatchingItems, upcomingItems) = rememberHomeContinueWatchingItems(
        activeProfileId = activeProfileId,
        preferences = continueWatchingPreferences,
        watchedUiState = watchedUiState,
        watchProgressUiState = watchProgressUiState,
        networkCondition = networkStatusUiState.condition,
        shuffleVisit = shuffleVisit,
    )
    val hasContinueWatchingRows = continueWatchingItems.isNotEmpty() || upcomingItems.isNotEmpty()
    // The phone remote shows the same Continue Watching row.
    LaunchedEffect(continueWatchingItems) {
        com.nuvio.app.features.remote.RemoteAppBridge.publishContinueWatching(continueWatchingItems)
    }

    LaunchedEffect(activeProfileId) {
        continueWatchingListState.scrollToItem(0)
        upcomingListState.scrollToItem(0)
    }
    ScreenActivityEffect(activeProfileId, collections) { active ->
        if (!active) return@ScreenActivityEffect
        HomeCatalogSettingsRepository.syncCollections(collections)
    }

    val hasActiveAddons = addonSignals.hasActiveAddons
    val serversUiState by remember {
        ServerRepository.ensureLoaded()
        ServerRepository.uiState
    }.collectAsStateWithLifecycle()
    val hasServerLibraries = serversUiState.enabledConnections.any { it.selectedLibraries.isNotEmpty() }
    val addonManifestsLoading = addonSignals.manifestsLoading
    val addonManifestErrorMessage = addonSignals.manifestErrorMessage
    val isResolvingHeroSources = addonManifestsLoading || homeUiState.isLoading
    var firstCatalogReported by remember { mutableStateOf(false) }

    LaunchedEffect(homeUiState.sections.firstOrNull()?.key, onFirstCatalogRendered) {
        if (firstCatalogReported || homeUiState.sections.isEmpty()) return@LaunchedEffect
        firstCatalogReported = true
        onFirstCatalogRendered?.invoke()
    }

    val visibleCollections = remember(collections) {
        collections.filter { it.folders.isNotEmpty() }
    }
    val collectionsMap = remember(visibleCollections) {
        visibleCollections.associateBy { "collection_${it.id}" }
    }
    val selectedContentType by HomeContentTypeFilter.selected.collectAsStateWithLifecycle()
    val sectionsMap = remember(homeUiState.sections, selectedContentType) {
        homeUiState.sections
            .filter(selectedContentType::matches)
            .associateBy(HomeCatalogSection::key)
    }
    val enabledHomeItems = remember(homeSettingsUiState.items) {
        homeSettingsUiState.items.filter { it.enabled }
    }
    val keyedEnabledHomeItems = remember(enabledHomeItems) {
        enabledHomeItems.withDuplicateSafeLazyKeys(HomeCatalogSettingsItem::key)
    }
    val resolvedBadgeInputs = remember(activeProfileId, effectiveWatchProgressSource) {
        mutableStateOf<Triple<WatchedUiState, List<WatchProgressEntry>, String>?>(null)
    }
    ScreenActivityEffect(
        activeProfileId,
        effectiveWatchProgressSource,
        watchedUiState,
        watchProgressUiState.entries,
    ) { active ->
        if (!active) return@ScreenActivityEffect
        val inputs = Triple(watchedUiState, watchProgressUiState.entries, CurrentDateProvider.todayIsoDate())
        if (resolvedBadgeInputs.value == inputs) return@ScreenActivityEffect
        if (
            resolveWatchedBadgesBulk(
                watchedItems = watchedUiState.items,
                progressEntries = watchProgressUiState.entries,
                todayIsoDate = inputs.third,
            )
        ) {
            resolvedBadgeInputs.value = inputs
        }
    }
    val hasRenderableCollectionRows = remember(enabledHomeItems, collectionsMap) {
        enabledHomeItems.any { item ->
            item.isCollection && collectionsMap[item.key] != null
        }
    }
    val hasRenderableHomeRows = homeUiState.sections.isNotEmpty() || hasRenderableCollectionRows
    val showHeroSlot = !persistentHero && shouldShowHomeHeroSlot(
        heroEnabled = homeSettingsUiState.heroEnabled,
        hasHeroItems = homeUiState.heroItems.isNotEmpty(),
        isResolvingHeroSources = isResolvingHeroSources,
        hasRenderableHomeRows = hasRenderableHomeRows,
    )
    MaintainHomeScrollPosition(
        listState = homeListState,
        profileId = activeProfileId,
        showHeroSlot = showHeroSlot,
    )
    val showHeroSkeleton = showHeroSlot &&
        homeUiState.heroItems.isEmpty() &&
        isResolvingHeroSources
    val isInitialHomeContentLoading = shouldShowInitialHomeLoading(
        hasRenderableHomeRows = hasRenderableHomeRows,
        addonManifestsLoading = addonManifestsLoading,
        homeCatalogLoading = homeUiState.isLoading,
    )
    // Shown only with the catalog rows, i.e. the last branch of the list below.
    val showContentTypeSelector = !isInitialHomeContentLoading &&
        (hasActiveAddons || hasServerLibraries || hasRenderableCollectionRows) &&
        !(
            homeUiState.sections.isEmpty() && homeUiState.heroItems.isEmpty() &&
                (!continueWatchingPreferences.isVisible || !hasContinueWatchingRows) &&
                !hasRenderableCollectionRows
            )

    val auraBackgroundEnabled by com.nuvio.app.features.settings.ThemeSettingsRepository.auraBackgroundEnabled.collectAsStateWithLifecycle()
    // Sample the rendered viewport, not the independently captured hero artwork.
    // Keep the fullscreen button outside these sources to avoid blur feedback.
    val fullscreenBackdropState = rememberHazeState()

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        if (auraBackgroundEnabled && !persistentHero) {
            HomeInteractiveGradientBackground(
                modifier = Modifier.fillMaxSize().then(if (LocalFrostedGlassEnabled.current) Modifier.hazeSource(fullscreenBackdropState, zIndex = -1f) else Modifier),
                heroBottomPx = if (showHeroSlot && homeSettingsUiState.appInterface == AppInterface.Official) {
                    {
                        val layout = homeListState.layoutInfo
                        layout.visibleItemsInfo.firstOrNull { it.key == HOME_HERO_KEY }
                            ?.let { it.offset + it.size - layout.viewportStartOffset } ?: 0
                    }
                } else null,
            )
        }

        val sidebarContentInset = LocalDesktopSidebarContentInset.current
        val contentWidth = (maxWidth - sidebarContentInset).coerceAtLeast(0.dp)
        val homeSectionPadding = homeSectionHorizontalPaddingForWidth(contentWidth.value)
        val posterCardStyle = rememberPosterCardStyleUiState()
        if (isDesktop && sectionsMap.isNotEmpty()) {
            // Warm the first posters of the next two catalog rows before they scroll into view.
            val platformContext = coil3.compose.LocalPlatformContext.current
            val isLandscapeMode = posterCardStyle.catalogLandscapeModeEnabled
            val alwaysShowLandscapeClearlogo = posterCardStyle.alwaysShowLandscapeClearlogo
            val animatedPrefetch = posterCardStyle.animatedArtworkMode != com.nuvio.app.core.ui.AnimatedArtworkMode.Off
            val orderedHomeRows = remember(keyedEnabledHomeItems, sectionsMap, collectionsMap) {
                keyedEnabledHomeItems.mapNotNull { keyedItem ->
                    val settingsItem = keyedItem.value
                    if (settingsItem.isCollection) {
                        collectionsMap[settingsItem.key] ?: return@mapNotNull null
                        keyedItem.lazyKey to null
                    } else {
                        val section = sectionsMap[settingsItem.key] ?: return@mapNotNull null
                        if (section.items.isEmpty()) return@mapNotNull null
                        keyedItem.lazyKey to section
                    }
                }
            }
            val homeRowIndexByKey = remember(orderedHomeRows) {
                orderedHomeRows.withIndex().associate { (index, pair) -> pair.first to index }
            }
            LaunchedEffect(
                homeListState,
                orderedHomeRows,
                isLandscapeMode,
                alwaysShowLandscapeClearlogo,
                animatedPrefetch,
            ) {
                snapshotFlow {
                    homeListState.layoutInfo.visibleItemsInfo
                        .lastOrNull { it.key in homeRowIndexByKey }
                        ?.key
                }
                    .distinctUntilChanged()
                    .collectLatest { lastVisibleRowKey ->
                        if (orderedHomeRows.isEmpty()) return@collectLatest
                        delay(80L)
                        val lastRowIndex = lastVisibleRowKey?.let { homeRowIndexByKey[it] } ?: -1
                        val startRow = (lastRowIndex + 1).coerceAtLeast(0)
                        val endRow = (startRow + 2).coerceAtMost(orderedHomeRows.size)
                        for (rowIndex in startRow until endRow) {
                            val section = orderedHomeRows[rowIndex].second ?: continue
                            prefetchDesktopPosterItems(
                                platformContext = platformContext,
                                items = section.items,
                                startIndex = 0,
                                endIndexExclusive = minOf(8, section.items.size),
                                isLandscapeMode = isLandscapeMode,
                                alwaysShowLandscapeClearlogo = alwaysShowLandscapeClearlogo,
                                animated = animatedPrefetch,
                            )
                        }
                    }
            }
        }
        val useGutterLayout = homeSettingsUiState.scrollPostersLayoutEnabled && isDesktop
        val basePosterWidthDp = desktopCatalogShelfPosterBaseWidthDp(posterCardStyle.widthDp)
        val effectivePosterWidth = if (posterCardStyle.catalogLandscapeModeEnabled) {
            landscapePosterWidth(basePosterWidthDp)
        } else {
            basePosterWidthDp.dp
        }
        val effectivePosterSectionPadding = if (useGutterLayout) {
            homePosterGutterPaddingForWidth(contentWidth.value, effectivePosterWidth, gutterSize = homeSettingsUiState.posterGutterSize)
        } else {
            homeSectionPadding
        }
        val sectionBottomPadding = if (useGutterLayout) 24.dp else 12.dp
        val homeCatalogPreviewLimit = if (isDesktop) {
            homeCatalogPreviewLimitForWidth(
                maxWidthDp = contentWidth.value,
                sectionPadding = effectivePosterSectionPadding,
                basePosterWidthDp = posterCardStyle.widthDp,
                useLandscapeMode = posterCardStyle.catalogLandscapeModeEnabled,
            )
        } else {
            HOME_CATALOG_PREVIEW_LIMIT
        }
        val continueWatchingLayout = rememberContinueWatchingLayout(contentWidth.value, posterCardStyle)
        val nativeBottomNavigationOverlayHeight =
            if (LocalNuvioBottomNavigationOverlayPadding.current > 0.dp) {
                nuvioSafeBottomPadding()
            } else {
                0.dp
            }
        val mobileHeroBelowSectionHeightHint = remember(
            maxWidth.value,
            continueWatchingPreferences.isVisible,
            continueWatchingPreferences.style,
            hasContinueWatchingRows,
            continueWatchingLayout,
            posterCardStyle.widthDp,
            nativeBottomNavigationOverlayHeight,
        ) {
            if (
                maxWidth.value < 600f &&
                continueWatchingPreferences.isVisible &&
                hasContinueWatchingRows
            ) {
                continueWatchingHeroViewportReserveHeight(
                    style = continueWatchingPreferences.style,
                    layout = continueWatchingLayout,
                    basePosterWidthDp = posterCardStyle.widthDp,
                ) + nativeBottomNavigationOverlayHeight
            } else {
                null
            }
        }

        val heroStretchState = rememberHeroStretchState(homeListState)
        val heroStretchModifier = if (showHeroSlot) {
            Modifier.heroStretchOverscroll(heroStretchState)
        } else {
            Modifier
        }

        val effectiveTopPadding = if (showHeroSlot || persistentHero) {
            0.dp
        } else {
            topChromePadding
        }

        val openContinueWatching = onContinueWatchingViewAll?.let { open -> { open(shuffleVisit) } }
        val showCatalogRail = isDesktop && persistentHero
        val catalogRailEntries = mutableListOf<HomeCatalogRailEntry>()
        val heroPosterRows = mutableMapOf<Any, List<MetaPreview>>()
        val continueWatchingTitle = stringResource(Res.string.compose_settings_page_continue_watching)
        val upcomingTitle = stringResource(Res.string.upcoming_section_title)
        val navigationRows = buildList {
            var index = if (showHeroSlot) 1 else 0
            fun addRow(key: Any, title: String, items: List<Any>) {
                add(PosterNavigationRow(key, items, index))
                if (showCatalogRail) catalogRailEntries.add(HomeCatalogRailEntry(key, title, index))
                index++
            }
            if (continueWatchingPreferences.isVisible) {
                if (continueWatchingItems.isNotEmpty()) {
                    addRow(HOME_CONTINUE_WATCHING_SECTION_KEY, continueWatchingTitle, continueWatchingItems.map(::continueWatchingItemKey))
                    if (persistentHero) {
                        heroPosterRows[HOME_CONTINUE_WATCHING_SECTION_KEY] = continueWatchingItems.map { it.toPersistentHeroPreview() }
                    }
                }
                if (upcomingItems.isNotEmpty()) {
                    addRow(HOME_UPCOMING_SECTION_KEY, upcomingTitle, upcomingItems.map(::continueWatchingItemKey))
                    if (persistentHero) {
                        heroPosterRows[HOME_UPCOMING_SECTION_KEY] = upcomingItems.map { it.toPersistentHeroPreview() }
                    }
                }
            }
            keyedEnabledHomeItems.forEach { keyed ->
                if (keyed.value.isCollection) {
                    collectionsMap[keyed.value.key]?.let { collection ->
                        addRow(keyed.lazyKey, collection.title, collection.folders.map { collectionFolderCardKey(collection.id, it.id) })
                    }
                } else {
                    val section = sectionsMap[keyed.value.key]
                    if (section != null && section.items.isNotEmpty()) {
                        addRow(keyed.lazyKey, section.title, section.items.map { it.stableKey() })
                        if (persistentHero) {
                            heroPosterRows[keyed.lazyKey] = if (isDesktop) section.items else section.items.take(homeCatalogPreviewLimit)
                        }
                    }
                }
            }
        }
        // The phone remote: the rows that show "View All" here, and its taps on them, opened like the buttons here.
        val remoteViewAll = buildSet {
            if (openContinueWatching != null && continueWatchingPreferences.isVisible && continueWatchingItems.isNotEmpty()) {
                add(com.nuvio.app.features.remote.RemoteViewAll.CONTINUE_WATCHING)
            }
            keyedEnabledHomeItems.forEach { keyed ->
                if (keyed.value.isCollection) {
                    if (onCollectionClick != null) collectionsMap[keyed.value.key]?.let { add(it.id) }
                } else {
                    sectionsMap[keyed.value.key]
                        ?.takeIf { onCatalogClick != null && it.items.isNotEmpty() && it.canOpenCatalog(homeCatalogPreviewLimit) }
                        ?.let { add(it.key) }
                }
            }
        }
        LaunchedEffect(remoteViewAll) { com.nuvio.app.features.remote.RemoteViewAll.publishRows("home", remoteViewAll) }
        val openRemoteViewAll = androidx.compose.runtime.rememberUpdatedState { key: String ->
            when (key) {
                com.nuvio.app.features.remote.RemoteViewAll.CONTINUE_WATCHING -> openContinueWatching?.invoke()
                else -> visibleCollections.firstOrNull { it.id == key }?.let { onCollectionClick?.invoke(it) }
                    ?: sectionsMap[key]?.let { onCatalogClick?.invoke(it) }
            }
        }
        LaunchedEffect(com.nuvio.app.features.remote.RemoteViewAll.requests) {
            com.nuvio.app.features.remote.RemoteViewAll.requests.collect { openRemoteViewAll.value(it) }
        }
        BindPosterNavigationPage(
            "home", activeProfileId to homeSettingsUiState.appInterface, navigationRows,
            homeListState, homeUiState.isLoading || addonManifestsLoading,
            enterFromViewport = showCatalogRail,
            snapRows = persistentHero,
        )

        val heroSeed = if (persistentHero) {
            val progressSeed = if (continueWatchingPreferences.isVisible) {
                (continueWatchingItems.firstOrNull() ?: upcomingItems.firstOrNull())?.toPersistentHeroPreview()
            } else null
            progressSeed ?: enabledHomeItems.firstNotNullOfOrNull { sectionsMap[it.key]?.items?.firstOrNull() }
        } else null
        val heroTopInset = topChromePadding ?: NuvioTokens.Space.s16
        PersistentHeroPane(
            enabled = persistentHero,
            onHeroClick = onPosterClick,
            page = "home",
            seed = heroSeed,
            loading = isResolvingHeroSources,
            rowScrollState = homeListState,
            rowAnchors = { homeListState.verticalRowAnchors() },
            posterRows = heroPosterRows,
            topInset = heroTopInset,
            startInset = sidebarContentInset,
            backdropModifier = if (LocalFrostedGlassEnabled.current) {
                Modifier.hazeSource(fullscreenBackdropState, zIndex = -1f)
            } else Modifier,
        ) {
            NuvioScreen(
                modifier = Modifier.fillMaxSize()
                    .then(if (LocalFrostedGlassEnabled.current && !persistentHero) Modifier.hazeSource(fullscreenBackdropState) else Modifier)
                    .then(heroStretchModifier),
                horizontalPadding = 0.dp,
                topPadding = effectiveTopPadding,
                verticalArrangement = if (useGutterLayout) Arrangement.Top else Arrangement.spacedBy(MaterialTheme.nuvio.spacing.listGap),
                listState = homeListState,
                backgroundColor = if (persistentHero || auraBackgroundEnabled) Color.Transparent else MaterialTheme.nuvio.colors.background,
            ) {
                if (showHeroSlot) {
                    item(key = HOME_HERO_KEY, contentType = "hero") {
                        val heroShape = RoundedCornerShape(posterCardStyle.cornerRadiusDp.dp)
                        val heroCardTopPadding = topChromePadding ?: NuvioTokens.Space.s16
                        // The card sits below the top chrome with a gap under it; size it to what remains.
                        val heroViewportHeight = if (useGutterLayout) {
                            (maxHeight - heroCardTopPadding - NuvioTokens.Space.s24).coerceAtLeast(0.dp)
                        } else {
                            maxHeight
                        }
                        val heroContainerModifier = if (useGutterLayout) {
                            Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = sidebarContentInset + effectivePosterSectionPadding,
                                    end = effectivePosterSectionPadding,
                                    top = heroCardTopPadding,
                                    bottom = NuvioTokens.Space.s24,
                                )
                                .clip(heroShape)
                                .background(MaterialTheme.nuvio.colors.surface)
                                .nuvioCardDepth(
                                    shape = heroShape,
                                    surface = NuvioCardDepthSurface.Posters,
                                )
                        } else {
                            Modifier
                        }
                        Crossfade(
                            modifier = heroContainerModifier.nuvioHorizontalScrollBleed(LocalVerticalBarPadding.current),
                            targetState = showHeroSkeleton,
                            animationSpec = tween(320),
                            label = "HomeHeroLoading",
                        ) { isLoading ->
                            when {
                                isLoading -> HomeSkeletonHero(
                                    modifier = Modifier,
                                    viewportHeight = heroViewportHeight,
                                    mobileBelowSectionHeightHint = mobileHeroBelowSectionHeightHint,
                                    sectionPadding = if (isDesktop && !useGutterLayout) homeSectionPadding else null,
                                    containerMode = useGutterLayout,
                                )

                                homeUiState.heroItems.isNotEmpty() -> HomeHeroSection(
                                    items = homeHeroState.items,
                                    modifier = Modifier.remoteNavigationScrollToTop(homeListState),
                                    viewportHeight = heroViewportHeight,
                                    mobileBelowSectionHeightHint = mobileHeroBelowSectionHeightHint,
                                    sectionPadding = if (isDesktop && !useGutterLayout) homeSectionPadding else null,
                                    containerMode = useGutterLayout,
                                    listState = homeListState,
                                    stretchPx = { heroStretchState.stretchPx },
                                    showImdbRating = homeHeroState.showImdbRating,
                                    showMdbListRatings = homeHeroState.showMdbListRatings,
                                    onItemClick = onPosterClick,
                                )

                                else -> HomeHeroReservedSpace(
                                    modifier = Modifier,
                                    viewportHeight = heroViewportHeight,
                                    mobileBelowSectionHeightHint = mobileHeroBelowSectionHeightHint,
                                    containerMode = useGutterLayout,
                                )
                            }
                        }
                    }
                }

                when {
                    isInitialHomeContentLoading -> {
                        homeContinueWatchingSections(
                            preferences = continueWatchingPreferences,
                            continueWatchingItems = continueWatchingItems,
                            upcomingItems = upcomingItems,
                            dataSourceKey = effectiveWatchProgressSource,
                            sectionPadding = effectivePosterSectionPadding,
                            layout = continueWatchingLayout,
                            continueWatchingListState = continueWatchingListState,
                            upcomingListState = upcomingListState,
                            useGutterLayout = useGutterLayout,
                            sectionBottomPadding = sectionBottomPadding,
                            onItemClick = onContinueWatchingClick,
                            onItemLongPress = onContinueWatchingLongPress,
                            onItemRemove = onContinueWatchingRemove,
                            onViewAllClick = openContinueWatching,
                            disintegrationRequest = continueWatchingDisintegrationRequest,
                        )
                        items(
                            count = 3,
                            key = { "home_skeleton_$it" },
                            contentType = { "skeleton" },
                        ) {
                            HomeSkeletonRow(
                                modifier = Modifier.padding(start = sidebarContentInset),
                                horizontalPadding = if (isDesktop) effectivePosterSectionPadding else 16.dp,
                                useGutterLayout = useGutterLayout,
                            )
                        }
                    }

                    !hasActiveAddons && !hasServerLibraries && !hasRenderableCollectionRows -> {
                        homeContinueWatchingSections(
                            preferences = continueWatchingPreferences,
                            continueWatchingItems = continueWatchingItems,
                            upcomingItems = upcomingItems,
                            dataSourceKey = effectiveWatchProgressSource,
                            sectionPadding = effectivePosterSectionPadding,
                            layout = continueWatchingLayout,
                            continueWatchingListState = continueWatchingListState,
                            upcomingListState = upcomingListState,
                            useGutterLayout = useGutterLayout,
                            sectionBottomPadding = sectionBottomPadding,
                            onItemClick = onContinueWatchingClick,
                            onItemLongPress = onContinueWatchingLongPress,
                            onItemRemove = onContinueWatchingRemove,
                            onViewAllClick = openContinueWatching,
                            disintegrationRequest = continueWatchingDisintegrationRequest,
                        )
                        item(key = "home_empty", contentType = "empty") {
                            when {
                                networkStatusUiState.isOfflineLike && addonManifestErrorMessage != null -> {
                                    NuvioNetworkOfflineCard(
                                        condition = networkStatusUiState.condition,
                                        modifier = Modifier.padding(start = sidebarContentInset).padding(
                                            horizontal = if (isDesktop) effectivePosterSectionPadding else 16.dp,
                                        ),
                                        onRetry = {
                                            NetworkStatusRepository.requestRefresh(force = true)
                                            AddonRepository.refreshAll()
                                        },
                                    )
                                }

                                addonManifestErrorMessage != null -> {
                                    HomeEmptyStateCard(
                                        modifier = Modifier.padding(start = sidebarContentInset).padding(
                                            horizontal = if (isDesktop) effectivePosterSectionPadding else 16.dp,
                                        ),
                                        title = stringResource(Res.string.home_load_failed_title),
                                        message = addonManifestErrorMessage,
                                        actionLabel = stringResource(Res.string.action_retry),
                                        onActionClick = {
                                            NetworkStatusRepository.requestRefresh(force = true)
                                            AddonRepository.refreshAll()
                                        },
                                    )
                                }

                                else -> {
                                    HomeEmptyStateCard(
                                        modifier = Modifier.padding(start = sidebarContentInset).padding(
                                            horizontal = if (isDesktop) effectivePosterSectionPadding else 16.dp,
                                        ),
                                        title = stringResource(Res.string.home_empty_no_sources_title),
                                        message = stringResource(Res.string.home_empty_no_sources_message),
                                    )
                                }
                            }
                        }
                    }

                    homeUiState.sections.isEmpty() && homeUiState.heroItems.isEmpty() &&
                        (!continueWatchingPreferences.isVisible || !hasContinueWatchingRows) &&
                        !hasRenderableCollectionRows -> {
                        item(key = "home_empty", contentType = "empty") {
                            val loadFailed = !homeUiState.errorMessage.isNullOrBlank()
                            if (networkStatusUiState.isOfflineLike && loadFailed) {
                                NuvioNetworkOfflineCard(
                                    condition = networkStatusUiState.condition,
                                    modifier = Modifier.padding(start = sidebarContentInset).padding(
                                        horizontal = if (isDesktop) effectivePosterSectionPadding else 16.dp,
                                    ),
                                    onRetry = {
                                        NetworkStatusRepository.requestRefresh(force = true)
                                        HomeRepository.refresh(AddonRepository.uiState.value.addons.enabledAddons(), force = true)
                                    },
                                )
                            } else {
                                HomeEmptyStateCard(
                                    modifier = Modifier.padding(start = sidebarContentInset).padding(
                                        horizontal = if (isDesktop) effectivePosterSectionPadding else 16.dp,
                                    ),
                                    title = stringResource(
                                        if (loadFailed) {
                                            Res.string.home_load_failed_title
                                        } else {
                                            Res.string.home_empty_no_rows_title
                                        },
                                    ),
                                    message = homeUiState.errorMessage
                                        ?: stringResource(Res.string.home_empty_no_rows_message),
                                    actionLabel = if (loadFailed) stringResource(Res.string.action_retry) else null,
                                    onActionClick = if (loadFailed) {
                                        {
                                            NetworkStatusRepository.requestRefresh(force = true)
                                            HomeRepository.refresh(AddonRepository.uiState.value.addons.enabledAddons(), force = true)
                                        }
                                    } else {
                                        null
                                    },
                                )
                            }
                        }
                    }

                    else -> {
                        homeContinueWatchingSections(
                            preferences = continueWatchingPreferences,
                            continueWatchingItems = continueWatchingItems,
                            upcomingItems = upcomingItems,
                            dataSourceKey = effectiveWatchProgressSource,
                            sectionPadding = effectivePosterSectionPadding,
                            layout = continueWatchingLayout,
                            continueWatchingListState = continueWatchingListState,
                            upcomingListState = upcomingListState,
                            useGutterLayout = useGutterLayout,
                            sectionBottomPadding = sectionBottomPadding,
                            onItemClick = onContinueWatchingClick,
                            onItemLongPress = onContinueWatchingLongPress,
                            onItemRemove = onContinueWatchingRemove,
                            onViewAllClick = openContinueWatching,
                            disintegrationRequest = continueWatchingDisintegrationRequest,
                        )

                        keyedEnabledHomeItems.forEach { keyedSettingsItem ->
                            val settingsItem = keyedSettingsItem.value
                            if (settingsItem.isCollection) {
                                val collection = collectionsMap[settingsItem.key]
                                if (collection != null) {
                                    item(key = keyedSettingsItem.lazyKey, contentType = "collection") {
                                        RemotePosterRow("home", keyedSettingsItem.lazyKey) {
                                        HomeCollectionRowSection(
                                            collection = collection,
                                            modifier = Modifier.padding(start = LocalDesktopSidebarContentInset.current, bottom = sectionBottomPadding),
                                            sectionPadding = effectivePosterSectionPadding,
                                            useGutterLayout = useGutterLayout,
                                            animateGifs = animateCollectionGifs,
                                            onFolderClick = onFolderClick,
                                            onViewAllClick = onCollectionClick?.let { open -> { open(collection) } },
                                        )
                                        }
                                    }
                                }
                            } else {
                                val section = sectionsMap[settingsItem.key]
                                if (section != null && section.items.isNotEmpty()) {
                                    item(key = keyedSettingsItem.lazyKey, contentType = "catalog") {
                                        RemotePosterRow("home", keyedSettingsItem.lazyKey) {
                                        HomeCatalogRowSection(
                                            section = section,
                                            entries = if (isDesktop) {
                                                // The row is lazy, so desktop can expose the fetched catalog without
                                                // composing every poster up front. Mobile keeps its compact preview.
                                                section.items
                                            } else {
                                                section.items.take(homeCatalogPreviewLimit)
                                            },
                                            modifier = Modifier.padding(start = LocalDesktopSidebarContentInset.current, bottom = sectionBottomPadding),
                                            sectionPadding = effectivePosterSectionPadding,
                                            useGutterLayout = useGutterLayout,
                                            onViewAllClick = if (section.canOpenCatalog(homeCatalogPreviewLimit)) {
                                                onCatalogClick?.let { { it(section) } }
                                            } else {
                                                null
                                            },
                                            watchedKeys = watchedUiState.watchedKeys,
                                            fullyWatchedSeriesKeys = fullyWatchedSeriesKeys,
                                            onPosterClick = onPosterClick,
                                            onPosterLongClick = onPosterLongClick,
                                        )
                                        }
                                    }
                                }
                            }
                        }

                        // A content type filter that matches none of the enabled catalog rows.
                        val filterMatchesNoRows = selectedContentType != HomeContentType.All &&
                            !homeUiState.isLoading &&
                            keyedEnabledHomeItems.none { keyed ->
                                !keyed.value.isCollection && sectionsMap[keyed.value.key]?.items?.isNotEmpty() == true
                            }
                        if (filterMatchesNoRows) {
                            item(key = "home_type_filter_empty", contentType = "empty") {
                                HomeEmptyStateCard(
                                    modifier = Modifier.padding(start = sidebarContentInset).padding(
                                        horizontal = if (isDesktop) effectivePosterSectionPadding else 16.dp,
                                    ),
                                    title = stringResource(Res.string.home_empty_type_filter_title),
                                    message = stringResource(Res.string.home_empty_type_filter_message),
                                    actionLabel = stringResource(Res.string.home_empty_type_filter_action),
                                    onActionClick = { HomeContentTypeFilter.select(HomeContentType.All) },
                                )
                            }
                        }

                        if (homeUiState.isLoading) {
                            item(key = "home_loading_more_catalogs", contentType = "skeleton") {
                                HomeSkeletonRow(
                                    modifier = Modifier.padding(start = sidebarContentInset),
                                    horizontalPadding = if (isDesktop) effectivePosterSectionPadding else 16.dp,
                                    useGutterLayout = useGutterLayout,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (isFullscreenActionSupported || isDesktop) {
            val space = NuvioTokens.Space
            val colorScheme = MaterialTheme.colorScheme
            val actionHorizontalInset = fullscreenActionHorizontalInsetForWidth(maxWidth.value)
            // Compact actions, the same pill height as the top bar and centred on its row.
            val desktopButtonSize = desktopTopBarPillHeight(maxWidth)
            // One icon box size for every pill action so glyphs read at the same optical size.
            val desktopIconSize = desktopTopBarActionIconSize(maxWidth) - 4.dp
            val desktopActionTopPadding = desktopTopBarPillTopPadding
            // Mirror the desktop top bar: transparent at the top (always in persistent hero),
            // frosted blur once scrolled in other layouts.
            val topBarActive = isDesktop && topChromePadding != null
            val topBarScrolled by remember(navBarScrollState) {
                derivedStateOf { (navBarScrollState?.totalScrollOffset ?: 0f) > 35f }
            }
            val actionsTransparent = topBarActive && (persistentHero || !topBarScrolled)
            @Composable
            fun Modifier.topBarActionGlass(shape: androidx.compose.ui.graphics.Shape): Modifier =
                if (actionsTransparent && LocalFrostedGlassEnabled.current &&
                    LocalSurfaceStyle.current == SurfaceStyle.FrostedGlass
                ) {
                    clip(shape).background(Color.White.copy(alpha = 0.04f)).frostedGlassBorder(shape)
                } else {
                    navigationGlass(shape, hazeState = fullscreenBackdropState)
                }
            val railGap = space.s16
            val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
            val railHeight = heroTopInset + persistentHeroHeight(maxHeight, heroTopInset, rowReserve = persistentHeroRowReserve()) -
                statusBarTop - desktopActionTopPadding - desktopButtonSize - railGap * 2 -
                (if (persistentHero) persistentHeroTrailerPillReserve() else 0.dp)
            if (showContentTypeSelector) {
                // Pinned content type pill: a jelly bar on the top bar's row, at the opposite edge to the action pill.
                val selectorStartInset = sidebarContentInset + if (isDesktop) space.s16 else actionHorizontalInset
                ImmersiveChromeHost(Modifier.align(Alignment.TopStart)) {
                    HomeContentTypeSelector(
                        // Keep to the left half so it never runs under the action pill on narrow windows.
                        maxWidth = (maxWidth / 2 - selectorStartInset - space.s16).coerceAtLeast(0.dp),
                        selected = selectedContentType,
                        onSelect = HomeContentTypeFilter::select,
                        isTopBarActive = topBarActive,
                        isScrolledAwayFromTop = topBarScrolled,
                        keepTransparentOnScroll = persistentHero,
                        hazeState = fullscreenBackdropState,
                        modifier = Modifier
                            .statusBarsPadding()
                            .padding(
                                top = if (isDesktop) desktopActionTopPadding
                                    else if (showHeroSlot) space.s32 else (topChromePadding ?: space.s32),
                                start = selectorStartInset,
                            ),
                    )
                }
            }
            // The action pill and catalog rail step aside with the rest of the chrome while a hero trailer plays.
            ImmersiveChromeHost(Modifier.align(Alignment.TopEnd)) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(
                        top = if (isDesktop) desktopActionTopPadding
                            else if (showHeroSlot) space.s32 else (topChromePadding ?: space.s32),
                        end = actionHorizontalInset,
                    ),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(railGap),
            ) {
                Row(
                    modifier = Modifier
                        .offset(x = if (isDesktop) actionHorizontalInset - space.s16 else 0.dp)
                        .height(if (isDesktop) desktopButtonSize else 48.dp)
                        .topBarActionGlass(RoundedCornerShape(NuvioTokens.Radius.full))
                        // Buttons are narrower than the pill height; pad by half the difference so
                        // the end icons sit centred in the rounded caps and spacing stays even.
                        .padding(horizontal = if (isDesktop && isFullscreenActionSupported) space.s4 / 2 else 0.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val actionModifier = if (isDesktop && isFullscreenActionSupported) {
                        Modifier.width(desktopButtonSize - space.s4)
                    } else {
                        Modifier
                    }
                    if (isDesktop) {
                        AppInterfaceCycleButton(
                            modifier = actionModifier,
                            value = homeSettingsUiState.appInterface,
                            onToggle = { HomeCatalogSettingsRepository.setAppInterface(homeSettingsUiState.appInterface.next()) },
                            buttonSize = desktopButtonSize,
                            iconSize = desktopIconSize,
                            hazeState = fullscreenBackdropState,
                            showBackground = false,
                        )
                    }
                    if (isFullscreenActionSupported) {
                        FullscreenActionButton(
                            modifier = actionModifier,
                            buttonSize = if (isDesktop) desktopButtonSize else 48.dp,
                            iconSize = if (isDesktop) desktopIconSize else 24.dp,
                            contentColor = colorScheme.onSurface,
                            hazeState = fullscreenBackdropState,
                            showBackground = false,
                        )
                    }
                    // Top bar mode: the power button lives in the pill, always right-most.
                    if (topBarActive) {
                        val closeLabel = stringResource(Res.string.compose_nav_close_app)
                        Box(
                            modifier = actionModifier
                                .size(desktopButtonSize)
                                .clip(CircleShape)
                                .excludeFromRemoteNavigation()
                                .clickable(role = Role.Button, onClick = ::requestAppExitConfirmation)
                                .semantics { contentDescription = closeLabel },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PowerSettingsNew,
                                contentDescription = null,
                                modifier = Modifier.size(desktopIconSize),
                                tint = colorScheme.onSurface,
                            )
                        }
                    }
                }
                if (catalogRailEntries.isNotEmpty() && railHeight >= 18.dp) {
                    Box(Modifier.height(railHeight), contentAlignment = Alignment.CenterEnd) {
                        HomeCatalogRail(
                            entries = catalogRailEntries,
                            homeListState = homeListState,
                            maxHeight = railHeight,
                        )
                    }
                }
            }
            }
        }
    }
}

@Composable
internal fun rememberHomeContinueWatchingItems(
    activeProfileId: Int,
    preferences: ContinueWatchingPreferencesUiState,
    watchedUiState: WatchedUiState,
    watchProgressUiState: WatchProgressUiState,
    networkCondition: NetworkCondition,
    shuffleVisit: Long,
): Pair<List<ContinueWatchingItem>, List<ContinueWatchingItem>> {
    LaunchedEffect(Unit) {
        withContext(Dispatchers.Default) {
            AddonRepository.initialize()
            ContinueWatchingPreferencesRepository.ensureLoaded()
            WatchedRepository.ensureLoaded()
            WatchProgressRepository.ensureLoaded()
        }
        val authState = AuthRepository.state.value
        if (authState !is AuthState.Authenticated || authState.isAnonymous) {
            WatchProgressSourceCoordinator.ensureStarted()
        }
    }

    val effectiveWatchProgressSource = watchProgressUiState.source
    val cloudLibraryUiState by CloudLibraryRepository.uiState.collectAsStateWithLifecycle()
    val trackingSettingsUiState by remember {
        TrackingSettingsRepository.ensureLoaded()
        TrackingSettingsRepository.uiState
    }.collectAsStateWithLifecycle()

    val progressProviderOwnsCompletedHistory = remember(effectiveWatchProgressSource) {
        WatchProgressRepository.activeProviderOwnsCompletedHistoryProjection()
    }
    val continueWatchingCutoffEpochMs = remember(
        effectiveWatchProgressSource,
        trackingSettingsUiState.continueWatchingDaysCap,
    ) {
        WatchProgressRepository.activeProviderContinueWatchingCutoffEpochMs(
            daysCap = trackingSettingsUiState.continueWatchingDaysCap,
            nowEpochMs = WatchProgressClock.nowEpochMs(),
        )
    }

    val nextUpWatchedItems = remember(watchedUiState.items, progressProviderOwnsCompletedHistory) {
        if (progressProviderOwnsCompletedHistory) emptyList() else watchedUiState.items
    }

    val effectiveWatchProgressEntries = remember(
        watchProgressUiState.entries,
        watchProgressUiState.hiddenContentIds,
        continueWatchingCutoffEpochMs,
    ) {
        val droppedShows = HashMap<String, Boolean>()
        val visibleProviderEntries = watchProgressUiState.entries.filterNot { entry ->
            entry.parentMetaId in watchProgressUiState.hiddenContentIds ||
                droppedShows.getOrPut(entry.parentMetaId) {
                    WatchProgressRepository.isDroppedShow(entry.parentMetaId)
                }
        }
        filterEntriesForContinueWatchingWindow(
            entries = visibleProviderEntries,
            cutoffEpochMs = continueWatchingCutoffEpochMs,
        )
    }

    val allNextUpSeedCandidates = remember(
        watchProgressUiState.entries,
        watchProgressUiState.hiddenContentIds,
        nextUpWatchedItems,
        progressProviderOwnsCompletedHistory,
        preferences.upNextFromFurthestEpisode,
    ) {
        buildHomeNextUpSeedCandidates(
            progressEntries = watchProgressUiState.entries,
            watchedItems = nextUpWatchedItems,
            providerOwnsCompletedHistory = progressProviderOwnsCompletedHistory,
            preferFurthestEpisode = preferences.upNextFromFurthestEpisode,
            nowEpochMs = WatchProgressClock.nowEpochMs(),
            shouldUseProgressSeed = WatchProgressRepository::shouldUseAsNextUpSeed,
            isContentHidden = { contentId ->
                contentId in watchProgressUiState.hiddenContentIds ||
                    WatchProgressRepository.isDroppedShow(contentId)
            },
        )
    }

    val recentNextUpSeedCandidates = remember(
        allNextUpSeedCandidates,
        continueWatchingCutoffEpochMs,
    ) {
        filterHomeNextUpCandidatesForContinueWatchingWindow(
            candidates = allNextUpSeedCandidates,
            cutoffEpochMs = continueWatchingCutoffEpochMs,
        )
    }

    val activeNextUpSeedContentIds = remember(allNextUpSeedCandidates) {
        allNextUpSeedCandidates.mapTo(mutableSetOf()) { candidate -> candidate.content.id }
    }

    val currentNextUpSeedByContentId = remember(allNextUpSeedCandidates) {
        allNextUpSeedCandidates.associate { candidate ->
            candidate.content.id to (candidate.seasonNumber to candidate.episodeNumber)
        }.toMap()
    }

    val visibleContinueWatchingEntries = remember(effectiveWatchProgressEntries) {
        effectiveWatchProgressEntries.continueWatchingEntries(limit = HomeContinueWatchingMaxRecentProgressItems)
    }

    val watchProgressSeedKey = remember(watchProgressUiState.entries) {
        watchProgressUiState.entries.map { entry ->
            Triple(entry.parentMetaId, entry.seasonNumber, entry.episodeNumber)
        }
    }

    ScreenActivityEffect(visibleContinueWatchingEntries) { active ->
        if (!active) return@ScreenActivityEffect
        if (visibleContinueWatchingEntries.any(WatchProgressEntry::isCloudLibraryProgressEntry)) {
            CloudLibraryRepository.ensureLoaded()
        }
    }

    val latestCompletedAtBySeries = remember(allNextUpSeedCandidates) {
        allNextUpSeedCandidates
            .groupBy { candidate -> candidate.content.id }
            .mapValues { (_, candidates) -> candidates.maxOfOrNull { candidate -> candidate.markedAtEpochMs } ?: Long.MIN_VALUE }
    }

    val nextUpSuppressedSeriesIds = remember(visibleContinueWatchingEntries, latestCompletedAtBySeries) {
        visibleContinueWatchingEntries
            .asSequence()
            .filter { entry -> entry.parentMetaType.isSeriesTypeForContinueWatching() }
            .filter { entry ->
                shouldTreatAsActiveInProgressForNextUpSuppression(
                    progress = entry,
                    latestCompletedAt = latestCompletedAtBySeries[entry.parentMetaId],
                )
            }
            .map { entry -> entry.parentMetaId }
            .filter(String::isNotBlank)
            .toSet()
    }

    val completedSeriesCandidates = remember(recentNextUpSeedCandidates, nextUpSuppressedSeriesIds) {
        recentNextUpSeedCandidates.filter { candidate ->
            candidate.content.id !in nextUpSuppressedSeriesIds
        }
    }
    val cwCacheGeneration by ContinueWatchingEnrichmentCache.generation.collectAsStateWithLifecycle()
    var nextUpItemsBySeries by remember(activeProfileId, effectiveWatchProgressSource) {
        mutableStateOf<Map<String, Pair<Long, ContinueWatchingItem>>>(emptyMap())
    }
    var processedNextUpContentIds by remember(activeProfileId, effectiveWatchProgressSource) {
        mutableStateOf<Set<String>>(emptySet())
    }

    LaunchedEffect(activeProfileId, effectiveWatchProgressSource, cwCacheGeneration) {
        nextUpItemsBySeries = emptyMap()
        processedNextUpContentIds = emptySet()
    }

    var cachedSnapshots by remember(activeProfileId, effectiveWatchProgressSource, cwCacheGeneration) {
        mutableStateOf(
            ContinueWatchingEnrichmentCache.getSnapshots(
                profileId = activeProfileId,
                source = effectiveWatchProgressSource,
            ),
        )
    }
    var cachedProjectionGeneration by remember(activeProfileId, effectiveWatchProgressSource, cwCacheGeneration) {
        mutableStateOf(0)
    }
    ScreenActivityEffect(activeProfileId, effectiveWatchProgressSource, cwCacheGeneration) { active ->
        if (!active) return@ScreenActivityEffect
        cachedSnapshots = ContinueWatchingEnrichmentCache.getSnapshots(
            profileId = activeProfileId,
            source = effectiveWatchProgressSource,
        )
        cachedProjectionGeneration += 1
    }
    val cachedNextUpReleases = remember(cachedSnapshots.first) {
        cachedSnapshots.first.map(::CachedNextUpRelease)
    }
    val shouldValidateMissingNextUpSeeds = remember(
        watchProgressUiState.hasLoadedRemoteProgress,
        watchedUiState.isLoaded,
        watchedUiState.hasLoadedRemoteItems,
        progressProviderOwnsCompletedHistory,
    ) {
        isHomeNextUpSeedSourceLoaded(
            providerOwnsCompletedHistory = progressProviderOwnsCompletedHistory,
            hasLoadedRemoteProgress = watchProgressUiState.hasLoadedRemoteProgress,
            hasLoadedWatchedItems = watchedUiState.isLoaded,
            hasLoadedRemoteWatchedItems = watchedUiState.hasLoadedRemoteItems,
        )
    }
    val cachedNextUpItems = remember(
        cachedNextUpReleases,
        cachedProjectionGeneration,
        preferences.dismissedNextUpKeys,
        activeNextUpSeedContentIds,
        currentNextUpSeedByContentId,
        progressProviderOwnsCompletedHistory,
        watchProgressUiState.hasLoadedRemoteProgress,
        shouldValidateMissingNextUpSeeds,
        processedNextUpContentIds,
        nextUpItemsBySeries,
        preferences.showUnairedNextUp,
        watchedUiState.isLoaded,
        watchProgressUiState.hiddenContentIds,
    ) {
        val nowEpochMs = WatchProgressClock.nowEpochMs()
        cachedNextUpReleases.mapNotNull { cachedRelease ->
            val cached = cachedRelease.item
            if (
                shouldValidateMissingNextUpSeeds &&
                cached.contentId !in activeNextUpSeedContentIds
            ) {
                return@mapNotNull null
            }
            val currentSeed = currentNextUpSeedByContentId[cached.contentId]
            if (currentSeed != null) {
                val (currentSeason, currentEpisode) = currentSeed
                if (
                    hasHomeNextUpSeedChangedFromCache(
                        currentSeason = currentSeason,
                        currentEpisode = currentEpisode,
                        cachedSeason = cached.seedSeason,
                        cachedEpisode = cached.seedEpisode,
                    )
                ) {
                    return@mapNotNull null
                }
            }
            if (
                progressProviderOwnsCompletedHistory &&
                watchProgressUiState.hasLoadedRemoteProgress &&
                cached.contentId in processedNextUpContentIds &&
                cached.contentId !in nextUpItemsBySeries.keys
            ) {
                return@mapNotNull null
            }
            if (nextUpDismissKey(cached.contentId, cached.seedSeason, cached.seedEpisode) in preferences.dismissedNextUpKeys) {
                return@mapNotNull null
            }
            val releaseEpochMs = cachedRelease.epochMs()
            if (
                !cachedNextUpHasAired(cached, nowEpochMs, releaseEpochMs) &&
                !preferences.showUnairedNextUp
            ) {
                return@mapNotNull null
            }
            if (
                cached.contentId in watchProgressUiState.hiddenContentIds ||
                WatchProgressRepository.isDroppedShow(cached.contentId)
            ) {
                return@mapNotNull null
            }
            val item = cached.toContinueWatchingItem(releaseEpochMs, nowEpochMs)
            val sortTimestamp = if (item.isReleaseAlert) {
                releaseEpochMs ?: cached.lastWatched
            } else {
                cached.lastWatched
            }
            cached.contentId to (sortTimestamp to item)
        }.toMap()
    }
    val cachedInProgressItems = remember(
        cachedSnapshots.second,
        effectiveWatchProgressSource,
        watchProgressUiState.hiddenContentIds,
    ) {
        cachedSnapshots.second.mapNotNull { cached ->
            if (
                cached.contentId in watchProgressUiState.hiddenContentIds ||
                WatchProgressRepository.isDroppedShow(cached.contentId)
            ) {
                return@mapNotNull null
            }
            cached.resolvedProgressKey() to cached.toContinueWatchingItem()
        }.toMap()
    }

    val effectivNextUpItems = remember(
        nextUpItemsBySeries,
        cachedNextUpItems,
        preferences.dismissedNextUpKeys,
        activeNextUpSeedContentIds,
        currentNextUpSeedByContentId,
        shouldValidateMissingNextUpSeeds,
        processedNextUpContentIds,
    ) {
        val liveNextUpItems = filterNextUpItemsByCurrentSeeds(
            nextUpItemsBySeries = nextUpItemsBySeries,
            activeSeedContentIds = activeNextUpSeedContentIds,
            currentSeedByContentId = currentNextUpSeedByContentId,
            shouldDropItemsWithoutActiveSeed = shouldValidateMissingNextUpSeeds,
        ).filterValues { (_, item) ->
            nextUpDismissKey(
                item.parentMetaId,
                item.nextUpSeedSeasonNumber,
                item.nextUpSeedEpisodeNumber,
            ) !in preferences.dismissedNextUpKeys
        }
        mergeHomeNextUpItemsWithCache(
            resolvedItems = liveNextUpItems,
            cachedItems = cachedNextUpItems,
            conclusivelyProcessedContentIds = processedNextUpContentIds,
        )
    }

    val libraryPremiereSeries by CalendarRepository.premieres.collectAsStateWithLifecycle(initialValue = emptyList())
    var libraryPremiereClockMs by remember { mutableLongStateOf(WatchProgressClock.nowEpochMs()) }
    LaunchedEffect(libraryPremiereSeries) {
        while (true) {
            val nowMs = WatchProgressClock.nowEpochMs()
            libraryPremiereClockMs = nowMs
            val nextMs = nextLibraryPremiereChangeMs(libraryPremiereSeries, nowMs) ?: break
            delay((nextMs - nowMs + PREMIERE_RECHECK_MARGIN_MS).coerceAtMost(PREMIERE_RECHECK_MAX_WAIT_MS))
        }
    }
    val libraryPremiereItems = remember(
        libraryPremiereSeries,
        libraryPremiereClockMs,
        preferences.dismissedNextUpKeys,
        preferences.showUnairedNextUp,
        preferences.showPremieresInCw,
    ) {
        if (!preferences.showPremieresInCw) return@remember emptyMap()
        libraryPremiereItems(
            series = libraryPremiereSeries,
            nowMs = libraryPremiereClockMs,
            dismissedNextUpKeys = preferences.dismissedNextUpKeys,
            showUnairedNextUp = preferences.showUnairedNextUp,
        )
    }
    ScreenActivityEffect(activeProfileId) { active ->
        if (!active) return@ScreenActivityEffect
        delay(PREMIERE_REFRESH_DELAY_MS)
        CalendarRepository.premiereRefreshIds.collect { ids -> CalendarRepository.refresh(ids) }
    }

    val cwPosterPattern by remember {
        val repo = com.nuvio.app.core.poster.CustomPosterUrlRepository
        repo.ensureLoaded()
        kotlinx.coroutines.flow.combine(repo.pattern, repo.enabledScreens) { pattern, screens ->
            if (com.nuvio.app.core.poster.CustomPosterScreen.CONTINUE_WATCHING in screens) pattern else ""
        }
    }.collectAsStateWithLifecycle(initialValue = com.nuvio.app.core.poster.CustomPosterUrlRepository.patternForScreen(com.nuvio.app.core.poster.CustomPosterScreen.CONTINUE_WATCHING))

    val allContinueWatchingItems = remember(
        visibleContinueWatchingEntries,
        cachedInProgressItems,
        effectivNextUpItems,
        libraryPremiereItems,
        nextUpSuppressedSeriesIds,
        preferences.sortMode,
        cloudLibraryUiState,
        cwPosterPattern,
    ) {
        buildHomeContinueWatchingItems(
            visibleEntries = visibleContinueWatchingEntries,
            cachedInProgressByProgressKey = cachedInProgressItems,
            nextUpItemsBySeries = effectivNextUpItems.withLibraryPremieres(libraryPremiereItems),
            nextUpSuppressedSeriesIds = nextUpSuppressedSeriesIds,
            sortMode = preferences.sortMode,
            todayIsoDate = CurrentDateProvider.todayIsoDate(),
            cloudLibraryUiState = cloudLibraryUiState,
        ).withoutShownPremieres().let { items ->
            items.withCustomPosterUrls(cwPosterPattern)
        }
    }
    val shuffleCandidates = remember(completedSeriesCandidates, preferences.dismissedNextUpKeys) {
        completedSeriesCandidates.filter { candidate ->
            nextUpDismissKey(candidate.content.id, candidate.seasonNumber, candidate.episodeNumber) !in
                preferences.dismissedNextUpKeys
        }
    }
    val rawShuffledContinueWatchingItems = rememberShuffleHomeItems(
        activeProfileId, allContinueWatchingItems, shuffleCandidates,
        watchProgressUiState.entries, watchedUiState.watchedKeys, visibleContinueWatchingEntries,
        shuffleVisit,
    )
    val shuffledContinueWatchingItems = remember(rawShuffledContinueWatchingItems, cwPosterPattern) {
        rawShuffledContinueWatchingItems.withCustomPosterUrls(cwPosterPattern)
    }
    val (continueWatchingItems, upcomingItems) = remember(
        shuffledContinueWatchingItems,
        preferences.sortMode,
    ) {
        splitUpcomingItems(
            items = shuffledContinueWatchingItems,
            mode = preferences.sortMode,
        )
    }

    val addonSignals by AddonRepository.uiState.collectMappedAsState { state ->
        state.addons.enabledAddons().toHomeAddonSignals()
    }
    val metaProviderKey = addonSignals.metaProviderKey
    val metaProviderReadinessKey = addonSignals.metaProviderReadinessKey
    val hideFillerEpisodes by remember {
        com.nuvio.app.features.anime.AnimeFillerSettingsRepository.ensureLoaded()
        com.nuvio.app.features.anime.AnimeFillerSettingsRepository.hideFillers
    }.collectAsStateWithLifecycle()
    var nextUpResolutionRetryAttempt by remember(
        activeProfileId,
        effectiveWatchProgressSource,
        completedSeriesCandidates,
        metaProviderKey,
        metaProviderReadinessKey,
        networkCondition,
        preferences.showUnairedNextUp,
        hideFillerEpisodes,
        preferences.upNextFromFurthestEpisode,
        preferences.dismissedNextUpKeys,
        cwCacheGeneration,
    ) {
        mutableStateOf(0)
    }

    val preparedProjectionGeneration = cachedProjectionGeneration
    ScreenActivityEffect(
        preparedProjectionGeneration,
        completedSeriesCandidates,
        metaProviderKey,
        metaProviderReadinessKey,
        networkCondition,
        nextUpResolutionRetryAttempt,
        preferences.showUnairedNextUp,
        hideFillerEpisodes,
        preferences.upNextFromFurthestEpisode,
        preferences.dismissedNextUpKeys,
        watchProgressSeedKey,
        visibleContinueWatchingEntries,
        nextUpWatchedItems,
        watchedUiState.isLoaded,
        watchedUiState.hasLoadedRemoteItems,
        watchProgressUiState.hasLoadedRemoteProgress,
        activeProfileId,
        effectiveWatchProgressSource,
        cwCacheGeneration,
    ) { active ->
        if (!active || preparedProjectionGeneration != cachedProjectionGeneration) return@ScreenActivityEffect
        if (
            !isHomeNextUpSeedSourceLoaded(
                providerOwnsCompletedHistory = progressProviderOwnsCompletedHistory,
                hasLoadedRemoteProgress = watchProgressUiState.hasLoadedRemoteProgress,
                hasLoadedWatchedItems = watchedUiState.isLoaded,
                hasLoadedRemoteWatchedItems = watchedUiState.hasLoadedRemoteItems,
            )
        ) {
            return@ScreenActivityEffect
        }

        if (completedSeriesCandidates.isEmpty()) {
            nextUpItemsBySeries = emptyMap()
            processedNextUpContentIds = emptySet()
            saveContinueWatchingSnapshots(
                profileId = activeProfileId,
                source = effectiveWatchProgressSource,
                cacheGeneration = cwCacheGeneration,
                nextUpItemsBySeries = emptyMap(),
                visibleContinueWatchingEntries = visibleContinueWatchingEntries,
                todayIsoDate = CurrentDateProvider.todayIsoDate(),
                seedLastWatchedMap = emptyMap(),
            )
            return@ScreenActivityEffect
        }

        withContext(Dispatchers.Default) {
            val cachedResolvedNextUpItems = completedSeriesCandidates.mapNotNull { candidate ->
                val cached = cachedNextUpItems[candidate.content.id] ?: return@mapNotNull null
                val item = cached.second
                if (
                    item.nextUpSeedSeasonNumber != candidate.seasonNumber ||
                    item.nextUpSeedEpisodeNumber != candidate.episodeNumber
                ) {
                    return@mapNotNull null
                }
                if (!hasUsableHomeNextUpMetadata(item)) {
                    return@mapNotNull null
                }
                candidate.content.id to cached
            }.toMap()
            val candidatesToResolve = completedSeriesCandidates.filter { candidate ->
                candidate.content.id !in cachedResolvedNextUpItems
            }
            val resolutionPlan = planHomeNextUpResolutionCandidates(candidatesToResolve)
            val resolutionCandidates = resolutionPlan.initialCandidates
            val deferredResolutionCandidates = resolutionPlan.deferredCandidates
            val seedLastWatchedMap = completedSeriesCandidates.associate { it.content.id to it.markedAtEpochMs }
            if (candidatesToResolve.isEmpty()) {
                val cachedResults = mergeHomeNextUpItemsWithCache(
                    resolvedItems = cachedResolvedNextUpItems,
                    cachedItems = cachedNextUpItems,
                    conclusivelyProcessedContentIds = cachedResolvedNextUpItems.keys,
                )
                withContext(Dispatchers.Main) {
                    nextUpItemsBySeries = cachedResults
                    processedNextUpContentIds = cachedResolvedNextUpItems.keys
                }
                saveContinueWatchingSnapshots(
                    profileId = activeProfileId,
                    source = effectiveWatchProgressSource,
                    cacheGeneration = cwCacheGeneration,
                    nextUpItemsBySeries = cachedResults,
                    visibleContinueWatchingEntries = visibleContinueWatchingEntries,
                    todayIsoDate = CurrentDateProvider.todayIsoDate(),
                    seedLastWatchedMap = seedLastWatchedMap,
                )
                return@withContext
            }

            val todayIsoDate = CurrentDateProvider.todayIsoDate()
            val semaphore = Semaphore(NEXT_UP_RESOLUTION_CONCURRENCY)
            val freshResults = mutableMapOf<String, Pair<Long, ContinueWatchingItem>>()
            val processedFreshContentIds = mutableSetOf<String>()

            suspend fun resolveCandidatesStreaming(
                candidates: List<CompletedSeriesCandidate>,
            ) {
                if (candidates.isEmpty()) return

                val results = Channel<HomeNextUpCandidateResolution>(Channel.UNLIMITED)
                candidates.forEach { completedEntry ->
                    launch {
                        val attempt = try {
                            semaphore.withPermit {
                                resolveHomeNextUpCandidate(
                                    completedEntry = completedEntry,
                                    watchProgressEntries = watchProgressUiState.entries,
                                    watchedItems = nextUpWatchedItems,
                                    cachedFallbackItem = cachedNextUpItems[completedEntry.content.id]?.second,
                                    todayIsoDate = todayIsoDate,
                                    preferFurthestEpisode = preferences.upNextFromFurthestEpisode,
                                    showUnairedNextUp = preferences.showUnairedNextUp,
                                    dismissedNextUpKeys = preferences.dismissedNextUpKeys,
                                    providerOwnsCompletedHistory = progressProviderOwnsCompletedHistory,
                                )
                            }
                        } catch (error: Throwable) {
                            if (error is CancellationException) throw error
                            HomeNextUpResolutionAttempt.transientFailure()
                        }
                        results.send(
                            HomeNextUpCandidateResolution(
                                candidate = completedEntry,
                                attempt = attempt,
                            ),
                        )
                    }
                }

                var remaining = candidates.size
                var lastPublish = TimeSource.Monotonic.markNow()
                while (remaining > 0) {
                    var shouldPublish = false
                    var resolution: HomeNextUpCandidateResolution? = results.receive()
                    while (resolution != null) {
                        remaining -= 1
                        if (resolution.attempt.isConclusive) {
                            processedFreshContentIds += resolution.candidate.content.id
                            shouldPublish = true
                        }
                        resolution.attempt.resolved?.let { (contentId, item) ->
                            if (cachedResolvedNextUpItems.size + freshResults.size < HomeContinueWatchingMaxRecentProgressItems) {
                                val previous = freshResults.put(contentId, item)
                                if (previous != item) shouldPublish = true
                            }
                        }
                        resolution = if (remaining == 0) {
                            null
                        } else {
                            results.tryReceive().getOrNull()
                                ?: withTimeoutOrNull(NEXT_UP_PUBLISH_INTERVAL - lastPublish.elapsedNow()) {
                                    results.receive()
                                }
                        }
                    }

                    if (shouldPublish) {
                        lastPublish = TimeSource.Monotonic.markNow()
                        val resolvedResults = cachedResolvedNextUpItems + freshResults
                        val conclusiveContentIds = cachedResolvedNextUpItems.keys + processedFreshContentIds
                        val progressiveResults = mergeHomeNextUpItemsWithCache(
                            resolvedItems = resolvedResults,
                            cachedItems = cachedNextUpItems,
                            conclusivelyProcessedContentIds = conclusiveContentIds,
                        )
                        withContext(Dispatchers.Main) {
                            nextUpItemsBySeries = progressiveResults
                            processedNextUpContentIds = conclusiveContentIds
                        }
                        saveContinueWatchingSnapshots(
                            profileId = activeProfileId,
                            source = effectiveWatchProgressSource,
                            cacheGeneration = cwCacheGeneration,
                            nextUpItemsBySeries = progressiveResults,
                            visibleContinueWatchingEntries = visibleContinueWatchingEntries,
                            todayIsoDate = todayIsoDate,
                            seedLastWatchedMap = seedLastWatchedMap,
                        )
                    }
                    yield()
                }
                results.close()
            }

            resolveCandidatesStreaming(candidates = resolutionCandidates)

            val resolvedResults = cachedResolvedNextUpItems + freshResults
            val conclusiveContentIds = cachedResolvedNextUpItems.keys + processedFreshContentIds
            val results = mergeHomeNextUpItemsWithCache(
                resolvedItems = resolvedResults,
                cachedItems = cachedNextUpItems,
                conclusivelyProcessedContentIds = conclusiveContentIds,
            )
            withContext(Dispatchers.Main) {
                nextUpItemsBySeries = results
                processedNextUpContentIds = conclusiveContentIds
            }

            saveContinueWatchingSnapshots(
                profileId = activeProfileId,
                source = effectiveWatchProgressSource,
                cacheGeneration = cwCacheGeneration,
                nextUpItemsBySeries = results,
                visibleContinueWatchingEntries = visibleContinueWatchingEntries,
                todayIsoDate = todayIsoDate,
                seedLastWatchedMap = seedLastWatchedMap,
            )

            if (deferredResolutionCandidates.isNotEmpty()) {
                resolveCandidatesStreaming(
                    candidates = deferredResolutionCandidates,
                )

                val deferredResolvedResults = cachedResolvedNextUpItems + freshResults
                val deferredConclusiveContentIds = cachedResolvedNextUpItems.keys + processedFreshContentIds
                val deferredResults = mergeHomeNextUpItemsWithCache(
                    resolvedItems = deferredResolvedResults,
                    cachedItems = cachedNextUpItems,
                    conclusivelyProcessedContentIds = deferredConclusiveContentIds,
                )
                withContext(Dispatchers.Main) {
                    nextUpItemsBySeries = deferredResults
                    processedNextUpContentIds = deferredConclusiveContentIds
                }
                saveContinueWatchingSnapshots(
                    profileId = activeProfileId,
                    source = effectiveWatchProgressSource,
                    cacheGeneration = cwCacheGeneration,
                    nextUpItemsBySeries = deferredResults,
                    visibleContinueWatchingEntries = visibleContinueWatchingEntries,
                    todayIsoDate = todayIsoDate,
                    seedLastWatchedMap = seedLastWatchedMap,
                )
            }

            val transientContentIds = candidatesToResolve
                .asSequence()
                .map { candidate -> candidate.content.id }
                .filterNot { contentId -> contentId in processedFreshContentIds }
                .toList()
            if (
                transientContentIds.isNotEmpty() &&
                nextUpResolutionRetryAttempt < MAX_NEXT_UP_RESOLUTION_RETRIES &&
                networkCondition == NetworkCondition.Online
            ) {
                val retryDelayMs = NEXT_UP_RESOLUTION_RETRY_BASE_DELAY_MS *
                    (1L shl nextUpResolutionRetryAttempt)
                delay(retryDelayMs)
                withContext(Dispatchers.Main) {
                    nextUpResolutionRetryAttempt += 1
                }
            }
        }
    }

    return continueWatchingItems to upcomingItems
}

private fun LazyListScope.homeContinueWatchingSections(
    preferences: ContinueWatchingPreferencesUiState,
    continueWatchingItems: List<ContinueWatchingItem>,
    upcomingItems: List<ContinueWatchingItem>,
    dataSourceKey: WatchProgressSource,
    sectionPadding: Dp,
    layout: ContinueWatchingLayout,
    continueWatchingListState: LazyListState,
    upcomingListState: LazyListState,
    useGutterLayout: Boolean = false,
    sectionBottomPadding: Dp = 12.dp,
    onItemClick: ((ContinueWatchingItem) -> Unit)?,
    onItemLongPress: ((ContinueWatchingItem) -> Unit)?,
    onItemRemove: ((ContinueWatchingItem) -> Unit)?,
    onViewAllClick: (() -> Unit)?,
    disintegrationRequest: DisintegrationRequest<String>?,
) {
    if (!preferences.isVisible) return

    if (continueWatchingItems.isNotEmpty()) {
        item(key = HOME_CONTINUE_WATCHING_SECTION_KEY, contentType = "continue_watching") {
            RemotePosterRow("home", HOME_CONTINUE_WATCHING_SECTION_KEY) {
            HomeContinueWatchingSection(
                items = continueWatchingItems,
                dataSourceKey = dataSourceKey,
                style = preferences.style,
                useEpisodeThumbnails = preferences.useEpisodeThumbnails,
                blurNextUp = preferences.blurNextUp,
                unblurOnHover = preferences.unblurNextUpOnHover,
                modifier = Modifier.padding(start = LocalDesktopSidebarContentInset.current, bottom = sectionBottomPadding),
                sectionPadding = sectionPadding,
                useGutterLayout = useGutterLayout,
                layout = layout,
                listState = continueWatchingListState,
                onViewAllClick = onViewAllClick,
                onItemClick = onItemClick,
                onItemLongPress = onItemLongPress,
                onItemRemove = onItemRemove,
                disintegrationRequest = disintegrationRequest,
            )
            }
        }
    }

    if (upcomingItems.isNotEmpty()) {
        item(key = HOME_UPCOMING_SECTION_KEY, contentType = "continue_watching") {
            RemotePosterRow("home", HOME_UPCOMING_SECTION_KEY) {
            HomeContinueWatchingSection(
                items = upcomingItems,
                dataSourceKey = dataSourceKey,
                style = preferences.style,
                useEpisodeThumbnails = preferences.useEpisodeThumbnails,
                blurNextUp = preferences.blurNextUp,
                unblurOnHover = preferences.unblurNextUpOnHover,
                modifier = Modifier.padding(start = LocalDesktopSidebarContentInset.current, bottom = sectionBottomPadding),
                title = stringResource(Res.string.upcoming_section_title),
                sectionPadding = sectionPadding,
                useGutterLayout = useGutterLayout,
                layout = layout,
                listState = upcomingListState,
                onItemClick = onItemClick,
                onItemLongPress = onItemLongPress,
                disintegrationRequest = disintegrationRequest,
            )
            }
        }
    }
}

private const val HOME_CATALOG_PREVIEW_LIMIT = 18
private const val HOME_HERO_KEY = "home_hero"
internal const val HOME_CONTINUE_WATCHING_SECTION_KEY = "home_continue_watching"
private const val HOME_UPCOMING_SECTION_KEY = "home_upcoming"
internal const val HomeContinueWatchingMaxRecentProgressItems = 300
internal const val HomeNextUpInitialResolutionLimit = 32
private const val NEXT_UP_RESOLUTION_CONCURRENCY = 4
private val NEXT_UP_PUBLISH_INTERVAL = 400.milliseconds
private const val MAX_NEXT_UP_RESOLUTION_RETRIES = 3
private const val NEXT_UP_RESOLUTION_RETRY_BASE_DELAY_MS = 1_500L

internal data class HomeNextUpResolutionPlan(
    val initialCandidates: List<CompletedSeriesCandidate>,
    val deferredCandidates: List<CompletedSeriesCandidate>,
)

internal fun planHomeNextUpResolutionCandidates(
    candidates: List<CompletedSeriesCandidate>,
): HomeNextUpResolutionPlan =
    HomeNextUpResolutionPlan(
        initialCandidates = candidates.take(HomeNextUpInitialResolutionLimit),
        deferredCandidates = candidates.drop(HomeNextUpInitialResolutionLimit),
    )

internal fun filterEntriesForContinueWatchingWindow(
    entries: List<WatchProgressEntry>,
    cutoffEpochMs: Long?,
): List<WatchProgressEntry> = cutoffEpochMs
    ?.let { cutoff -> entries.filter { entry -> entry.lastUpdatedEpochMs >= cutoff } }
    ?: entries

internal fun filterHomeNextUpCandidatesForContinueWatchingWindow(
    candidates: List<CompletedSeriesCandidate>,
    cutoffEpochMs: Long?,
): List<CompletedSeriesCandidate> = cutoffEpochMs
    ?.let { cutoff -> candidates.filter { candidate -> candidate.markedAtEpochMs >= cutoff } }
    ?: candidates

internal fun buildHomeNextUpSeedCandidates(
    progressEntries: List<WatchProgressEntry>,
    watchedItems: List<WatchedItem>,
    providerOwnsCompletedHistory: Boolean,
    preferFurthestEpisode: Boolean,
    nowEpochMs: Long,
    shouldUseProgressSeed: (WatchProgressEntry, Long) -> Boolean = { entry, _ ->
        entry.shouldUseAsCompletedSeedForContinueWatching()
    },
    isContentHidden: (String) -> Boolean = { false },
): List<CompletedSeriesCandidate> {
    val hiddenByContentId = HashMap<String, Boolean>()
    val isHidden = { contentId: String -> hiddenByContentId.getOrPut(contentId) { isContentHidden(contentId) } }
    val progressSeeds = progressEntries
        .asSequence()
        .filterNot { entry -> isHidden(entry.parentMetaId) }
        .filter { entry -> entry.parentMetaType.isSeriesTypeForContinueWatching() }
        .filter { entry -> entry.seasonNumber != null && entry.episodeNumber != null && entry.seasonNumber != 0 }
        .filter { entry -> !isMalformedNextUpSeedContentId(entry.parentMetaId) }
        .filter { entry -> shouldUseProgressSeed(entry, nowEpochMs) }
        .toList()
    val watchedSeeds = if (providerOwnsCompletedHistory) {
        emptyList()
    } else {
        watchedItems.filter { item ->
            !isHidden(item.id) &&
                item.type.isSeriesTypeForContinueWatching() &&
                item.season != null &&
                item.episode != null &&
                item.season != 0 &&
                !isMalformedNextUpSeedContentId(item.id)
        }
    }

    return WatchingState.latestCompletedBySeries(
        progressEntries = progressSeeds,
        watchedItems = watchedSeeds,
        preferFurthestEpisode = preferFurthestEpisode,
    ).mapNotNull { (content, completed) ->
        if (!content.type.isSeriesTypeForContinueWatching()) return@mapNotNull null
        if (completed.seasonNumber == 0) return@mapNotNull null
        if (isMalformedNextUpSeedContentId(content.id)) return@mapNotNull null
        CompletedSeriesCandidate(
            content = content,
            seasonNumber = completed.seasonNumber,
            episodeNumber = completed.episodeNumber,
            markedAtEpochMs = completed.markedAtEpochMs,
        )
    }.sortedWith(
        compareByDescending<CompletedSeriesCandidate> { candidate -> candidate.markedAtEpochMs }
            .thenByDescending { candidate -> candidate.seasonNumber }
            .thenByDescending { candidate -> candidate.episodeNumber },
    )
}

internal fun filterNextUpItemsByCurrentSeeds(
    nextUpItemsBySeries: Map<String, Pair<Long, ContinueWatchingItem>>,
    activeSeedContentIds: Set<String>,
    currentSeedByContentId: Map<String, Pair<Int, Int>>,
    shouldDropItemsWithoutActiveSeed: Boolean,
): Map<String, Pair<Long, ContinueWatchingItem>> =
    nextUpItemsBySeries.filter { (contentId, pair) ->
        if (shouldDropItemsWithoutActiveSeed && contentId !in activeSeedContentIds) {
            return@filter false
        }
        val item = pair.second
        val currentSeed = currentSeedByContentId[contentId] ?: return@filter true
        item.nextUpSeedSeasonNumber == currentSeed.first &&
            item.nextUpSeedEpisodeNumber == currentSeed.second
    }

internal fun isHomeNextUpSeedSourceLoaded(
    providerOwnsCompletedHistory: Boolean,
    hasLoadedRemoteProgress: Boolean,
    hasLoadedWatchedItems: Boolean,
    hasLoadedRemoteWatchedItems: Boolean,
): Boolean = hasLoadedRemoteProgress && (
    providerOwnsCompletedHistory || (hasLoadedWatchedItems && hasLoadedRemoteWatchedItems)
)

internal fun cachedNextUpHasAired(
    cached: CachedNextUpItem,
    nowEpochMs: Long = WatchProgressClock.nowEpochMs(),
    releaseEpochMs: Long? = com.nuvio.app.features.watchprogress.parseReleaseDateToEpochMs(cached.released),
): Boolean =
    releaseEpochMs?.let { nowEpochMs >= it }
        ?: cached.hasAired

internal fun hasHomeNextUpSeedChangedFromCache(
    currentSeason: Int,
    currentEpisode: Int,
    cachedSeason: Int?,
    cachedEpisode: Int?,
): Boolean {
    if (cachedSeason == null || cachedEpisode == null) return false
    return currentSeason != cachedSeason || currentEpisode != cachedEpisode
}

internal fun hasUsableHomeNextUpMetadata(item: ContinueWatchingItem): Boolean {
    val hasResolvedTitle = item.title.isNotBlank() &&
        !item.title.equals(item.parentMetaId, ignoreCase = true)
    val hasArtwork = listOf(
        item.imageUrl,
        item.poster,
        item.background,
        item.episodeThumbnail,
    ).any { value -> !value.isNullOrBlank() }
    return hasResolvedTitle && hasArtwork
}

internal fun mergeHomeNextUpItemsWithCache(
    resolvedItems: Map<String, Pair<Long, ContinueWatchingItem>>,
    cachedItems: Map<String, Pair<Long, ContinueWatchingItem>>,
    conclusivelyProcessedContentIds: Set<String>,
): Map<String, Pair<Long, ContinueWatchingItem>> {
    val retainedCachedItems = cachedItems.filterKeys { contentId ->
        contentId !in conclusivelyProcessedContentIds || contentId in resolvedItems
    }
    val resolvedItemsWithCacheFallback = resolvedItems.mapValues { (contentId, pair) ->
        pair.first to pair.second.withFallbackMetadata(cachedItems[contentId]?.second)
    }
    return retainedCachedItems + resolvedItemsWithCacheFallback
}

internal enum class HomeNextUpCandidateMetadataOutcome {
    Ready,
    Dismissed,
    Transient,
}

internal data class HomeNextUpCandidateMetadataDecision(
    val item: ContinueWatchingItem,
    val outcome: HomeNextUpCandidateMetadataOutcome,
)

internal fun classifyHomeNextUpCandidateMetadata(
    freshItem: ContinueWatchingItem,
    cachedFallbackItem: ContinueWatchingItem?,
    dismissedNextUpKeys: Set<String>,
): HomeNextUpCandidateMetadataDecision {
    val mergedItem = freshItem.withFallbackMetadata(cachedFallbackItem)
    val dismissKey = nextUpDismissKey(
        mergedItem.parentMetaId,
        mergedItem.nextUpSeedSeasonNumber,
        mergedItem.nextUpSeedEpisodeNumber,
    )
    val outcome = when {
        dismissKey in dismissedNextUpKeys -> HomeNextUpCandidateMetadataOutcome.Dismissed
        hasUsableHomeNextUpMetadata(mergedItem) -> HomeNextUpCandidateMetadataOutcome.Ready
        else -> HomeNextUpCandidateMetadataOutcome.Transient
    }
    return HomeNextUpCandidateMetadataDecision(
        item = mergedItem,
        outcome = outcome,
    )
}

private suspend fun resolveHomeNextUpCandidate(
    completedEntry: CompletedSeriesCandidate,
    watchProgressEntries: List<WatchProgressEntry>,
    watchedItems: List<WatchedItem>,
    cachedFallbackItem: ContinueWatchingItem?,
    todayIsoDate: String,
    preferFurthestEpisode: Boolean,
    showUnairedNextUp: Boolean,
    dismissedNextUpKeys: Set<String>,
    providerOwnsCompletedHistory: Boolean,
): HomeNextUpResolutionAttempt {
    val contentId = completedEntry.content.id
    val meta = try {
        MetaDetailsRepository.fetch(
            type = completedEntry.content.type,
            id = contentId,
        )
    } catch (error: Throwable) {
        if (error is CancellationException) throw error
        null
    }
    if (meta == null) {
        return HomeNextUpResolutionAttempt.transientFailure()
    }

    val resolvedProgressEntries = WatchProgressRepository.prepareNextUpProgressEntries(
        entries = watchProgressEntries,
        contentId = contentId,
    )
    val resolvedWatchedItems = watchedItems
    val resolvedWatchedKeys = resolvedWatchedItems.mapTo(linkedSetOf()) { item ->
        watchedItemKey(item.type, item.id, item.season, item.episode)
    }

    if (!providerOwnsCompletedHistory) {
        WatchedRepository.reconcileFullyWatchedSeriesState(
            meta = meta,
            todayIsoDate = todayIsoDate,
            isEpisodeWatched = { episode ->
                watchedItemKey(meta.type, meta.id, episode.season, episode.episode) in resolvedWatchedKeys
            },
            isEpisodeCompleted = { episode ->
                val playbackId = meta.episodePlaybackId(episode)
                resolvedProgressEntries.any { entry ->
                    entry.videoId == playbackId && entry.isEffectivelyCompleted
                }
            },
        )
    }

    val action = meta.seriesPrimaryAction(
        content = completedEntry.content,
        entries = resolvedProgressEntries,
        watchedItems = resolvedWatchedItems,
        todayIsoDate = todayIsoDate,
        preferFurthestEpisode = preferFurthestEpisode,
        showUnairedNextUp = showUnairedNextUp,
    )
    if (action == null) {
        return HomeNextUpResolutionAttempt.conclusiveNone()
    }
    if (action.resumePositionMs != null) {
        return HomeNextUpResolutionAttempt.conclusiveNone()
    }

    val nextEpisode = meta.videoForSeriesAction(action)
    if (nextEpisode == null) {
        return HomeNextUpResolutionAttempt.conclusiveNone()
    }
    val metadataDecision = classifyHomeNextUpCandidateMetadata(
        freshItem = completedEntry.toContinueWatchingSeed(meta)
            .toUpNextContinueWatchingItem(nextEpisode),
        cachedFallbackItem = cachedFallbackItem,
        dismissedNextUpKeys = dismissedNextUpKeys,
    )
    val item = metadataDecision.item
    if (metadataDecision.outcome == HomeNextUpCandidateMetadataOutcome.Dismissed) {
        return HomeNextUpResolutionAttempt.conclusiveNone()
    }
    if (metadataDecision.outcome == HomeNextUpCandidateMetadataOutcome.Transient) {
        return HomeNextUpResolutionAttempt.transientFailure()
    }

    val sortTimestamp = if (item.isReleaseAlert) {
        com.nuvio.app.features.watchprogress.parseReleaseDateToEpochMs(item.released) ?: completedEntry.markedAtEpochMs
    } else {
        completedEntry.markedAtEpochMs
    }
    return HomeNextUpResolutionAttempt.success(
        contentId to (sortTimestamp to item),
    )
}

private fun MetaDetails.videoForSeriesAction(action: SeriesPrimaryAction): MetaVideo? {
    if (action.seasonNumber != null && action.episodeNumber != null) {
        videos.firstOrNull { video ->
            video.season == action.seasonNumber &&
                video.episode == action.episodeNumber
        }?.let { return it }
    }
    return videos.firstOrNull { video ->
        com.nuvio.app.features.watchprogress.buildPlaybackVideoId(
            parentMetaId = id,
            seasonNumber = video.season,
            episodeNumber = video.episode,
            fallbackVideoId = video.id,
        ) == action.videoId || video.id == action.videoId
    }
}

private fun shouldTreatAsActiveInProgressForNextUpSuppression(
    progress: WatchProgressEntry,
    latestCompletedAt: Long?,
): Boolean {
    if (!progress.shouldTreatAsInProgressForContinueWatching()) return false
    if (latestCompletedAt == null || latestCompletedAt == Long.MIN_VALUE) return true
    return progress.lastUpdatedEpochMs >= latestCompletedAt
}

internal fun buildHomeContinueWatchingItems(
    visibleEntries: List<WatchProgressEntry>,
    cachedInProgressByProgressKey: Map<String, ContinueWatchingItem> = emptyMap(),
    nextUpItemsBySeries: Map<String, Pair<Long, ContinueWatchingItem>>,
    nextUpSuppressedSeriesIds: Set<String>? = null,
    sortMode: ContinueWatchingSortMode = ContinueWatchingSortMode.DEFAULT,
    todayIsoDate: String = "",
    cloudLibraryUiState: CloudLibraryUiState? = null,
): List<ContinueWatchingItem> {
    val suppressedSeriesIds = nextUpSuppressedSeriesIds
        ?: visibleEntries
            .asSequence()
            .filter { entry -> entry.parentMetaType.isSeriesTypeForContinueWatching() }
            .map { entry -> entry.parentMetaId }
            .filter(String::isNotBlank)
            .toSet()

    val candidates = buildList {
        addAll(
            visibleEntries.map { entry ->
                val liveItem = entry.toContinueWatchingItem()
                HomeContinueWatchingCandidate(
                    lastUpdatedEpochMs = entry.lastUpdatedEpochMs,
                    item = liveItem
                        .withFallbackMetadata(
                            fallback = cachedInProgressByProgressKey[entry.resolvedProgressKey()],
                            preserveFallbackPlaybackIdentity = true,
                        )
                        .withCloudLibraryMetadata(cloudLibraryUiState),
                    isProgressEntry = true,
                )
            },
        )
        addAll(
            nextUpItemsBySeries.values.mapNotNull { (lastUpdatedEpochMs, item) ->
                if (item.parentMetaId in suppressedSeriesIds) return@mapNotNull null
                HomeContinueWatchingCandidate(
                    lastUpdatedEpochMs = lastUpdatedEpochMs,
                    item = item,
                    isProgressEntry = false,
                )
            },
        )
    }

    // Deduplicate by series/content id first (order-stable)
    val seen = mutableSetOf<String>()
    val deduplicated = candidates
        .sortedWith(
            compareByDescending<HomeContinueWatchingCandidate> { it.lastUpdatedEpochMs }
                .thenByDescending { it.isProgressEntry },
        )
        .filter { candidate -> candidate.item.shouldDisplayInContinueWatching() }
        .filter { candidate ->
            val key = candidate.item.parentMetaId.ifBlank { candidate.item.videoId }
            seen.add(key)
        }

    return when (sortMode) {
        ContinueWatchingSortMode.DEFAULT,
        ContinueWatchingSortMode.SPLIT_UPCOMING,
        -> deduplicated.map(HomeContinueWatchingCandidate::item)
        ContinueWatchingSortMode.STREAMING_STYLE -> applyStreamingStyleSort(deduplicated, todayIsoDate)
    }
}

/**
 * Splits unaired next-up episodes into a dedicated row when [ContinueWatchingSortMode.SPLIT_UPCOMING]
 * is active. The main row keeps its recency ordering, while Upcoming is ordered by the nearest
 * release instant with unknown dates last.
 */
internal fun splitUpcomingItems(
    items: List<ContinueWatchingItem>,
    mode: ContinueWatchingSortMode,
    nowEpochMs: Long = WatchProgressClock.nowEpochMs(),
): Pair<List<ContinueWatchingItem>, List<ContinueWatchingItem>> {
    if (mode != ContinueWatchingSortMode.SPLIT_UPCOMING) {
        return items to emptyList()
    }

    val (upcoming, main) = items.partition { item -> item.isUpcoming(nowEpochMs) }
    val sortedUpcoming = upcoming.sortedWith { first, second ->
        val firstRelease = parseReleaseDateToEpochMs(first.released)
        val secondRelease = parseReleaseDateToEpochMs(second.released)
        when {
            firstRelease == null && secondRelease == null -> 0
            firstRelease == null -> 1
            secondRelease == null -> -1
            else -> firstRelease.compareTo(secondRelease)
        }
    }
    return main to sortedUpcoming
}

internal fun ContinueWatchingItem.isUpcoming(nowEpochMs: Long = WatchProgressClock.nowEpochMs()): Boolean =
    isNextUp && parseReleaseDateToEpochMs(released)
        ?.let { releaseEpochMs -> releaseEpochMs > nowEpochMs } == true

internal fun ContinueWatchingClickAction.opensDetails(
    item: ContinueWatchingItem,
    nowEpochMs: Long = WatchProgressClock.nowEpochMs(),
): Boolean = when (this) {
    ContinueWatchingClickAction.STREAM -> false
    ContinueWatchingClickAction.DETAILS -> true
    ContinueWatchingClickAction.DETAILS_FOR_UPCOMING -> item.isUpcoming(nowEpochMs)
}

private fun applyStreamingStyleSort(
    candidates: List<HomeContinueWatchingCandidate>,
    todayIsoDate: String,
): List<ContinueWatchingItem> {
    val (released, unreleased) = candidates.partition { candidate ->
        val item = candidate.item
        if (!item.isNextUp) {
            true // in-progress items are always "released"
        } else {
            val itemReleased = item.released
            if (itemReleased.isNullOrBlank() || todayIsoDate.isBlank()) {
                true // no date info → treat as released
            } else {
                isReleasedBy(todayIsoDate = todayIsoDate, releasedDate = itemReleased)
            }
        }
    }

    // Released: most recently watched first (already sorted by dedup pass)
    val sortedReleased = released.map(HomeContinueWatchingCandidate::item)

    // Unaired: soonest air date first; unknown dates go to the end
    val sortedUnreleased = unreleased
        .sortedWith { a, b ->
            val dateA = a.item.released?.takeIf { it.isNotBlank() }
            val dateB = b.item.released?.takeIf { it.isNotBlank() }
            when {
                dateA == null && dateB == null -> 0
                dateA == null -> 1
                dateB == null -> -1
                else -> dateA.compareTo(dateB)
            }
        }
        .map(HomeContinueWatchingCandidate::item)

    return sortedReleased + sortedUnreleased
}

internal data class CompletedSeriesCandidate(
    val content: WatchingContentRef,
    val seasonNumber: Int,
    val episodeNumber: Int,
    val markedAtEpochMs: Long,
)

private data class HomeContinueWatchingCandidate(
    val lastUpdatedEpochMs: Long,
    val item: ContinueWatchingItem,
    val isProgressEntry: Boolean,
)

private data class HomeNextUpCandidateResolution(
    val candidate: CompletedSeriesCandidate,
    val attempt: HomeNextUpResolutionAttempt,
)

private data class HomeNextUpResolutionAttempt(
    val resolved: Pair<String, Pair<Long, ContinueWatchingItem>>?,
    val isConclusive: Boolean,
) {
    companion object {
        fun success(
            resolved: Pair<String, Pair<Long, ContinueWatchingItem>>,
        ): HomeNextUpResolutionAttempt =
            HomeNextUpResolutionAttempt(
                resolved = resolved,
                isConclusive = true,
            )

        fun conclusiveNone(): HomeNextUpResolutionAttempt =
            HomeNextUpResolutionAttempt(
                resolved = null,
                isConclusive = true,
            )

        fun transientFailure(): HomeNextUpResolutionAttempt =
            HomeNextUpResolutionAttempt(
                resolved = null,
                isConclusive = false,
            )
    }
}

private fun saveContinueWatchingSnapshots(
    profileId: Int,
    source: WatchProgressSource,
    cacheGeneration: Int,
    nextUpItemsBySeries: Map<String, Pair<Long, ContinueWatchingItem>>,
    visibleContinueWatchingEntries: List<WatchProgressEntry>,
    todayIsoDate: String,
    seedLastWatchedMap: Map<String, Long>,
) {
    val nextUpCache = nextUpItemsBySeries.mapNotNull { (contentId, pair) ->
        val item = pair.second
        CachedNextUpItem(
            contentId = contentId,
            contentType = item.parentMetaType,
            name = item.title,
            poster = item.poster,
            backdrop = item.background,
            logo = item.logo,
            videoId = item.videoId,
            season = item.seasonNumber,
            episode = item.episodeNumber,
            episodeTitle = item.episodeTitle,
            episodeThumbnail = item.episodeThumbnail,
            pauseDescription = item.pauseDescription,
            released = item.released,
            hasAired = item.released?.let { released ->
                isReleasedBy(todayIsoDate = todayIsoDate, releasedDate = released)
            } ?: true,
            lastWatched = seedLastWatchedMap[contentId] ?: pair.first,
            sortTimestamp = pair.first,
            seedSeason = item.nextUpSeedSeasonNumber,
            seedEpisode = item.nextUpSeedEpisodeNumber,
            isReleaseAlert = item.isReleaseAlert,
            isNewSeasonRelease = item.isNewSeasonRelease,
        )
    }
    val inProgressCache = buildHomeInProgressCacheSnapshot(
        visibleEntries = visibleContinueWatchingEntries,
        cachedEntries = ContinueWatchingEnrichmentCache.getInProgressSnapshot(
            profileId = profileId,
            source = source,
        ),
    )
    ContinueWatchingEnrichmentCache.saveSnapshots(
        profileId = profileId,
        source = source,
        generation = cacheGeneration,
        nextUp = nextUpCache,
        inProgress = inProgressCache,
    )
}

internal fun buildHomeInProgressCacheSnapshot(
    visibleEntries: List<WatchProgressEntry>,
    cachedEntries: List<CachedInProgressItem>,
): List<CachedInProgressItem> {
    val cachedByProgressKey = cachedEntries.associateBy(CachedInProgressItem::resolvedProgressKey)
    return visibleEntries.map { entry ->
        val item = entry
            .toContinueWatchingItem()
            .withFallbackMetadata(
                fallback = cachedByProgressKey[entry.resolvedProgressKey()]?.toContinueWatchingItem(),
                preserveFallbackPlaybackIdentity = true,
            )
        CachedInProgressItem(
            contentId = entry.parentMetaId,
            contentType = entry.contentType,
            name = item.title,
            poster = item.poster,
            backdrop = item.background,
            logo = item.logo,
            videoId = entry.videoId,
            season = entry.seasonNumber,
            episode = entry.episodeNumber,
            episodeTitle = item.episodeTitle,
            episodeThumbnail = item.episodeThumbnail,
            pauseDescription = item.pauseDescription,
            position = entry.lastPositionMs,
            duration = entry.durationMs,
            lastWatched = entry.lastUpdatedEpochMs,
            progressPercent = entry.progressPercent,
            progressKey = entry.resolvedProgressKey(),
        )
    }
}

internal fun CompletedSeriesCandidate.toContinueWatchingSeed(meta: com.nuvio.app.features.details.MetaDetails) =
    WatchProgressEntry(
        contentType = content.type,
        parentMetaId = content.id,
        parentMetaType = content.type,
        videoId = "${content.id}:${seasonNumber}:${episodeNumber}",
        title = meta.name,
        logo = meta.logo,
        poster = meta.poster,
        background = meta.background,
        seasonNumber = seasonNumber,
        episodeNumber = episodeNumber,
        lastPositionMs = 0L,
        durationMs = 0L,
        lastUpdatedEpochMs = markedAtEpochMs,
        isCompleted = true,
    )

private fun ContinueWatchingItem.shouldDisplayInContinueWatching(): Boolean =
    isNextUp || progressFraction < 0.995f

private fun CachedNextUpItem.toContinueWatchingItem(
    releaseEpochMs: Long?,
    nowEpochMs: Long,
): ContinueWatchingItem {
    val alertState = com.nuvio.app.features.watchprogress.calculateReleaseAlertState(
        seedLastUpdatedEpochMs = lastWatched,
        seedSeasonNumber = seedSeason,
        nextSeasonNumber = season,
        releasedIso = released,
        releaseEpochMs = releaseEpochMs,
        nowEpochMs = nowEpochMs,
    )
    val resolvedPoster = poster.nonBlankOrNull()
    val resolvedBackdrop = backdrop.nonBlankOrNull()
    val resolvedEpisodeThumbnail = episodeThumbnail.nonBlankOrNull()
    return ContinueWatchingItem(
        parentMetaId = contentId,
        parentMetaType = contentType,
        videoId = videoId,
        title = name,
        subtitle = buildContinueWatchingEpisodeSubtitle(
            seasonNumber = season,
            episodeNumber = episode,
            episodeTitle = episodeTitle,
        ),
        imageUrl = resolvedEpisodeThumbnail ?: resolvedBackdrop ?: resolvedPoster,
        logo = logo.nonBlankOrNull(),
        poster = resolvedPoster,
        background = resolvedBackdrop,
        seasonNumber = season,
        episodeNumber = episode,
        episodeTitle = episodeTitle.nonBlankOrNull(),
        episodeThumbnail = resolvedEpisodeThumbnail,
        pauseDescription = pauseDescription.nonBlankOrNull(),
        released = released.nonBlankOrNull(),
        isNextUp = true,
        nextUpSeedSeasonNumber = seedSeason,
        nextUpSeedEpisodeNumber = seedEpisode,
        resumePositionMs = 0L,
        resumeProgressFraction = null,
        durationMs = 0L,
        progressFraction = 0f,
        isReleaseAlert = alertState.isReleaseAlert,
        isNewSeasonRelease = alertState.isNewSeasonRelease,
    )
}

private fun CachedInProgressItem.toContinueWatchingItem(): ContinueWatchingItem {
    val explicitResumeProgressFraction = progressPercent
        ?.takeIf { duration <= 0L && it > 0f }
        ?.let { (it / 100f).coerceIn(0f, 1f) }
    val normalizedProgressFraction = progressPercent
        ?.let { (it / 100f).coerceIn(0f, 1f) }
        ?: if (duration > 0L) {
            (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
    val resolvedPoster = poster.nonBlankOrNull()
    val resolvedBackdrop = backdrop.nonBlankOrNull()
    val resolvedEpisodeThumbnail = episodeThumbnail.nonBlankOrNull()

    return ContinueWatchingItem(
        parentMetaId = contentId,
        parentMetaType = contentType,
        videoId = videoId,
        title = name,
        subtitle = buildContinueWatchingEpisodeSubtitle(
            seasonNumber = season,
            episodeNumber = episode,
            episodeTitle = episodeTitle,
        ),
        imageUrl = resolvedEpisodeThumbnail ?: resolvedBackdrop ?: resolvedPoster,
        logo = logo.nonBlankOrNull(),
        poster = resolvedPoster,
        background = resolvedBackdrop,
        seasonNumber = season,
        episodeNumber = episode,
        episodeTitle = episodeTitle.nonBlankOrNull(),
        episodeThumbnail = resolvedEpisodeThumbnail,
        pauseDescription = pauseDescription.nonBlankOrNull(),
        isNextUp = false,
        nextUpSeedSeasonNumber = null,
        nextUpSeedEpisodeNumber = null,
        resumePositionMs = if (explicitResumeProgressFraction != null) 0L else position,
        resumeProgressFraction = explicitResumeProgressFraction,
        durationMs = duration,
        progressFraction = normalizedProgressFraction,
    )
}

private fun ContinueWatchingItem.withFallbackMetadata(
    fallback: ContinueWatchingItem?,
    preserveFallbackPlaybackIdentity: Boolean = false,
): ContinueWatchingItem {
    val nonBlankFallbackTitle = fallback?.title?.takeIf { it.isNotBlank() }
    val fallbackHasPlaceholderTitle = fallback?.hasPlaceholderHomeTitle() == true
    val fallbackTitle = nonBlankFallbackTitle
        ?.takeUnless { fallbackHasPlaceholderTitle }

    return copy(
        title = when {
            title.isBlank() && nonBlankFallbackTitle != null -> nonBlankFallbackTitle
            hasPlaceholderHomeTitle() && fallbackTitle != null -> fallbackTitle
            else -> title
        },
        subtitle = when {
            subtitle.isBlank() -> fallback?.subtitle?.takeIf { it.isNotBlank() }.orEmpty()
            preserveFallbackPlaybackIdentity && !fallback?.subtitle.isNullOrBlank() -> fallback.subtitle
            else -> subtitle
        },
        imageUrl = imageUrl.orNonBlank(fallback?.imageUrl),
        logo = logo.orNonBlank(fallback?.logo),
        poster = poster.orNonBlank(fallback?.poster),
        background = background.orNonBlank(fallback?.background),
        videoId = if (preserveFallbackPlaybackIdentity) {
            fallback?.videoId?.takeIf { it.isNotBlank() } ?: videoId
        } else {
            videoId
        },
        episodeTitle = episodeTitle.orNonBlank(fallback?.episodeTitle),
        episodeThumbnail = episodeThumbnail.orNonBlank(fallback?.episodeThumbnail),
        pauseDescription = pauseDescription.orNonBlank(fallback?.pauseDescription),
        released = released.orNonBlank(fallback?.released),
    )
}

private fun String?.nonBlankOrNull(): String? = this?.takeIf { it.isNotBlank() }

private fun String?.orNonBlank(fallback: String?): String? =
    nonBlankOrNull() ?: fallback.nonBlankOrNull()

private fun ContinueWatchingItem.withCloudLibraryMetadata(
    cloudLibraryUiState: CloudLibraryUiState?,
): ContinueWatchingItem {
    if (!isCloudLibraryContinueWatchingItem() || cloudLibraryUiState == null) return this
    val target = cloudLibraryUiState.findPlaybackTargetForProgress(
        contentId = parentMetaId,
        videoId = videoId,
    ) ?: return this
    val fileName = target.file.name.trim().takeIf { it.isNotBlank() }
        ?: target.item.name.trim().takeIf { it.isNotBlank() }
        ?: return this
    return copy(
        title = fileName,
        pauseDescription = pauseDescription
            ?: target.item.name.takeIf { itemName -> itemName.isNotBlank() && itemName != fileName },
    )
}

private fun ContinueWatchingItem.hasPlaceholderHomeTitle(): Boolean {
    val normalizedTitle = title.trim()
    return normalizedTitle.equals(parentMetaId, ignoreCase = true) ||
        (isCloudLibraryContinueWatchingItem() && normalizedTitle.equals(videoId, ignoreCase = true))
}

private fun ContinueWatchingItem.isCloudLibraryContinueWatchingItem(): Boolean =
    parentMetaType.equals(CloudLibraryContentType, ignoreCase = true)

private fun WatchProgressEntry.isCloudLibraryProgressEntry(): Boolean =
    contentType.equals(CloudLibraryContentType, ignoreCase = true) ||
        parentMetaType.equals(CloudLibraryContentType, ignoreCase = true)

private data class HomeAddonSignals(
    val metaProviderKey: List<String>,
    val metaProviderReadinessKey: String,
    val hasActiveAddons: Boolean,
    val manifestsLoading: Boolean,
    val manifestErrorMessage: String?,
)

private fun List<ManagedAddon>.toHomeAddonSignals(): HomeAddonSignals =
    HomeAddonSignals(
        metaProviderKey = mapNotNull { addon -> addon.manifest }
            .filter { manifest -> manifest.resources.any { resource -> resource.name == "meta" } }
            .map { manifest -> manifest.transportUrl }
            .sorted(),
        metaProviderReadinessKey = sortedBy { addon -> addon.manifestUrl }
            .joinToString(separator = "|") { addon ->
                "${addon.manifestUrl}:${addon.manifest != null}:${addon.isRefreshing}:${addon.errorMessage.orEmpty()}"
            },
        hasActiveAddons = any { it.manifest != null },
        manifestsLoading = any { it.isRefreshing },
        manifestErrorMessage = firstEnabledManifestError(),
    )
