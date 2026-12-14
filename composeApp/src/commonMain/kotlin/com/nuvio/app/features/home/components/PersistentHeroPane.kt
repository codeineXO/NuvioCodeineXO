package com.nuvio.app.features.home.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.input.pointer.pointerInput
import com.nuvio.app.core.ui.RequestImmersiveChrome
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.nuvio.app.core.ui.UserActivity
import com.nuvio.app.core.ui.balancedLogoSize
import com.nuvio.app.core.ui.logoAspectRatioOrNull
import com.nuvio.app.core.ui.titleLogoOrNull
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.xo_details_cinema_exit_hint
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.SingletonImageLoader
import coil3.compose.LocalPlatformContext
import com.nuvio.app.core.build.AppFeaturePolicy
import com.nuvio.app.core.build.TrailerPlaybackMode
import com.nuvio.app.core.ui.ActionMenuCoordinator
import com.nuvio.app.core.ui.PosterCardStyleRepository
import com.nuvio.app.core.ui.TrailerVolumeControl
import com.nuvio.app.core.ui.desktopBackButtonSize
import com.nuvio.app.core.ui.desktopWindowWidth
import com.nuvio.app.core.ui.DesktopBackdropVerticalBias
import com.nuvio.app.core.ui.LocalSnapVerticalRows
import com.nuvio.app.core.ui.LocalVerticalWheelOwner
import com.nuvio.app.core.ui.NuvioPosterShape
import com.nuvio.app.core.ui.NuvioTokens
import com.nuvio.app.core.ui.PosterGlowOutset
import com.nuvio.app.core.ui.aspectRatio
import com.nuvio.app.core.ui.desktopCatalogShelfPosterBaseWidthDp
import com.nuvio.app.core.ui.landscapePosterHeightForWidth
import com.nuvio.app.core.ui.settledPointerHover
import com.nuvio.app.core.ui.landscapePosterWidth
import com.nuvio.app.core.ui.rememberPosterCardStyleUiState
import com.nuvio.app.core.ui.fullscreenActionHorizontalInsetForWidth
import com.nuvio.app.core.ui.nuvioVerticalMouseWheelScroll
import com.nuvio.app.core.ui.navigationGlassSource
import com.nuvio.app.core.ui.LocalScreenActive
import com.nuvio.app.core.ui.LocalRemoteNavigation
import com.nuvio.app.core.ui.LocalPosterNavigationItem
import com.nuvio.app.core.ui.collectIsRemoteHoveredAsState
import com.nuvio.app.core.ui.isRemoteKeyboardNavigationActive
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.features.details.MetaScreenSettingsRepository
import com.nuvio.app.features.details.MetaTrailer
import com.nuvio.app.features.details.selectHeroTrailer
import com.nuvio.app.features.details.LocalPersistentHeroDetailsSource
import com.nuvio.app.features.details.PersistentHeroDetails
import com.nuvio.app.features.details.MetaDetails
import com.nuvio.app.features.home.HomeHeroMeta
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.home.withHeroMeta
import com.nuvio.app.features.trailer.TrailerPlaybackSource
import com.nuvio.app.features.home.stableKey
import com.nuvio.app.features.mdblist.MdbListSettings
import com.nuvio.app.features.mdblist.MdbListSettingsRepository
import com.nuvio.app.features.profiles.ProfileRepository
import com.nuvio.app.features.remote.RemoteAppBridge
import com.nuvio.app.features.tmdb.TmdbSettings
import com.nuvio.app.features.tmdb.TmdbSettingsRepository
import com.nuvio.app.isDesktop
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.TimeSource

internal val LocalPersistentHeroSelection = staticCompositionLocalOf<((PersistentHeroTarget) -> Unit)?> { null }
internal val LocalPersistentHeroPageState = staticCompositionLocalOf<PersistentHeroPageState?> { null }

internal class PersistentHeroPageState(
    val contentGeneration: Int = 0,
    handoff: LoadedHero? = null,
) {
    var handoff by mutableStateOf(handoff)
    var captureDisplayed: (() -> LoadedHero?)? = null

    private data class PageKey(
        val page: Any,
        val profileIndex: Int?,
        val mdbList: MdbListSettings,
        val tmdbSettings: TmdbSettings,
    )

    private var key: PageKey? = null
    private var selection = PersistentHeroSelection()

    fun selectionFor(page: Any, profileIndex: Int?, mdbList: MdbListSettings, tmdbSettings: TmdbSettings): PersistentHeroSelection {
        val pageKey = PageKey(page, profileIndex, mdbList, tmdbSettings)
        if (key != pageKey) {
            key = pageKey
            selection = PersistentHeroSelection()
        }
        return selection
    }
}

internal class PersistentHeroSelection {
    class Request(val item: MetaPreview)

    var requested by mutableStateOf<Request?>(null)
        private set
    var displayed by mutableStateOf<LoadedHero?>(null)
        private set

    var target by mutableStateOf<PersistentHeroTarget?>(null)
        private set
    var previous: PersistentHeroTarget? = null
        private set

    fun select(next: PersistentHeroTarget) {
        if (target == next) return
        previous = target
        target = next
        if (requested?.item != next.item) {
            requested = Request(next.item)
        }
    }

    fun publish(request: Request, hero: LoadedHero) {
        if (requested === request) displayed = hero
    }
}

internal data class LoadedHero(
    val item: MetaPreview,
    val backdrop: Painter?,
    val logo: Painter?,
    val metadataReady: Boolean = false,
    /** The title logo is still being looked up: the title slot stays empty rather than showing text it would swap out. */
    val titlePending: Boolean = false,
    /** The fetched metadata behind [item], kept to hand the details page its own merge of it. */
    val meta: MetaDetails? = null,
) {
    /** A catalog age rating shows at once; otherwise the badge waits for the fetched metadata. */
    val showMetadataBadge: Boolean
        get() = metadataReady || !item.ageRating.isNullOrBlank()

    /**
     * What the details page is handed on opening, merged as before this hero kept catalog values first:
     * fetched genres, runtime, status, age rating, language and IMDb rating win over the catalog's, so the
     * opening frame matches what the details page then loads.
     */
    val detailsItem: MetaPreview
        get() = meta?.let { item.withHeroMeta(HomeHeroMeta(details = it, ratings = item.externalRatings)) } ?: item

    /** The details page's badge rule, likewise unchanged. */
    val detailsMetadataBadge: Boolean
        get() = detailsItem.let { metadataReady || (!it.ageRating.isNullOrBlank() && !it.status.isNullOrBlank()) }
}

/** Whether the page has stepped aside for a playing trailer. */
private class PersistentHeroChromeState {
    var hidden by mutableStateOf(false)
}

private const val HeroContentGraceMs = 200L
private const val TitleLogoHoldMs = 700L
private const val HeroTransitionMs = 240
private const val ResizeSettleMs = 300L
/** Recently shown titles kept loaded beside the neighbours, so stepping back is instant. */
private const val PersistentHeroRecentTitles = 5

@Composable
internal fun PersistentHeroPane(
    enabled: Boolean,
    page: Any,
    seed: MetaPreview?,
    loading: Boolean,
    rowScrollState: ScrollableState,
    rowAnchors: () -> List<Int>,
    posterRows: Map<Any, List<MetaPreview>>,
    onHeroClick: ((MetaPreview) -> Unit)?,
    backdropModifier: Modifier = Modifier,
    modifier: Modifier = Modifier,
    topInset: Dp = 0.dp,
    startInset: Dp = 0.dp,
    showInitialPreview: Boolean = false,
    initialPreview: MetaPreview? = null,
    header: (@Composable () -> Unit)? = null,
    rail: (@Composable (maxHeight: Dp) -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    if (!enabled) {
        Column(modifier.fillMaxSize()) {
            header?.invoke()
            Box(Modifier.weight(1f)) { content() }
        }
        return
    }

    val profile by ProfileRepository.state.collectAsStateWithLifecycle()
    val mdbList by remember {
        MdbListSettingsRepository.ensureLoaded()
        MdbListSettingsRepository.uiState
    }.collectAsStateWithLifecycle()
    val metaSettings by remember {
        MetaScreenSettingsRepository.ensureLoaded()
        MetaScreenSettingsRepository.uiState
    }.collectAsStateWithLifecycle()
    val tmdbSettings by remember {
        TmdbSettingsRepository.ensureLoaded()
        TmdbSettingsRepository.uiState
    }.collectAsStateWithLifecycle()
    val pageState = LocalPersistentHeroPageState.current ?: remember { PersistentHeroPageState() }
    val selection = pageState.selectionFor(page, profile.activeProfile?.profileIndex, mdbList, tmdbSettings)
    val active = LocalScreenActive.current
    val submit = remember(selection, active) {
        { target: PersistentHeroTarget -> if (active) selection.select(target) }
    }
    LaunchedEffect(active, selection, seed) {
        if (active && selection.requested == null && seed != null) selection.select(PersistentHeroTarget(seed))
    }
    val handoff = pageState.handoff
    val displayedHero = selection.displayed
    LaunchedEffect(active, handoff, displayedHero, loading, seed) {
        if (active && handoff != null && (displayedHero != null || (!loading && seed == null))) {
            pageState.handoff = null
        }
    }
    val detailsSource = LocalPersistentHeroDetailsSource.current
    DisposableEffect(active, pageState, selection, detailsSource) {
        // Shown again on return before anything reloads: a title slot still waiting for its logo shows the text.
        val captureDisplayed: () -> LoadedHero? = { (selection.displayed ?: pageState.handoff)?.copy(titlePending = false) }
        val capture: (String, String) -> PersistentHeroDetails? = { type, id ->
            val key = "$type:$id"
            val hero = selection.displayed?.takeIf { it.item.stableKey() == key }
                ?: selection.requested?.item?.takeIf { it.stableKey() == key }?.let { LoadedHero(it, null, null) }
            hero?.let { PersistentHeroDetails(it.detailsItem, it.backdrop, it.logo, it.detailsMetadataBadge) }
        }
        if (active) {
            pageState.captureDisplayed = captureDisplayed
            detailsSource?.capture = capture
        }
        onDispose {
            if (pageState.captureDisplayed === captureDisplayed) pageState.captureDisplayed = null
            if (detailsSource?.capture === capture) detailsSource.capture = null
        }
    }

    // Keep a title opened away from Home queued until its hero can load it.
    if (page == "home") {
        LaunchedEffect(active, selection, RemoteAppBridge.heroPicks) {
            if (active) RemoteAppBridge.heroPicks.collect { pick ->
                if (pick != null && RemoteAppBridge.consumeHeroPick(pick)) {
                    selection.select(PersistentHeroTarget(pick.item, pick.row, pick.index, navigationPage = "home"))
                }
            }
        }
    }

    val currentRowAnchors by rememberUpdatedState(rowAnchors)
    val anchors = remember { { currentRowAnchors() } }
    // While a trailer plays, the page steps aside after a moment without input; any key, mouse click or
    // wheel turn anywhere in the window brings it back (mouse movement only shows the cursor).
    val chrome = remember { PersistentHeroChromeState() }
    var chromeHidden by chrome::hidden
    // The sidebar, top bar and page action pills step aside too, and the cursor hides.
    RequestImmersiveChrome(chromeHidden)
    // While hidden, the key that brings the page back does only that, like leaving cinema mode.
    DisposableEffect(chrome, chromeHidden) {
        if (chromeHidden) UserActivity.dormantOwner = chrome
        onDispose { if (UserActivity.dormantOwner === chrome) UserActivity.dormantOwner = null }
    }
    val lastInput = remember { arrayOf(TimeSource.Monotonic.markNow()) }
    LaunchedEffect(Unit) {
        UserActivity.events.collect {
            lastInput[0] = TimeSource.Monotonic.markNow()
            chromeHidden = false
        }
    }
    BoxWithConstraints(modifier.fillMaxSize().nuvioVerticalMouseWheelScroll(rowScrollState, rowAnchors = anchors)) {
        var headerHeight by remember { mutableStateOf(0.dp) }
        val heroHeight = persistentHeroHeight(
            maxHeight,
            topInset,
            hasHeader = header != null,
            rowReserve = persistentHeroRowReserve(),
            headerHeight = headerHeight,
        )
        val railEndInset = fullscreenActionHorizontalInsetForWidth(maxWidth.value)
        val context = LocalPlatformContext.current
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.roundToPx().coerceAtLeast(1) }
        val heightPx = with(density) { maxHeight.roundToPx().coerceAtLeast(1) }
        val logoHeightPx = with(density) { DesktopHeroMaxLogoHeight.roundToPx().coerceAtLeast(1) }
        val showMdbListRatings = mdbList.isActive && mdbList.showOnHero && mdbList.enabledProvidersInPriorityOrder().isNotEmpty()
        val request = selection.requested
        val scope = rememberCoroutineScope()
        val loader = remember(selection, context, logoHeightPx) {
            PersistentHeroLoader(
                scope, context, SingletonImageLoader.get(context), widthPx, heightPx, logoHeightPx,
                mdbList.takeIf { showMdbListRatings },
            )
        }
        // Resizing keeps the loader. Once the size has settled on a new decode step, the shown title's
        // artwork reloads at it; dragging a window edge across several steps reloads once, not per step.
        val decodeStep = persistentHeroDecodeStep(widthPx) to persistentHeroDecodeStep(heightPx)
        var decodeSize by remember { mutableStateOf(decodeStep) }
        LaunchedEffect(decodeStep) {
            delay(ResizeSettleMs)
            decodeSize = decodeStep
        }
        SideEffect { loader.resize(decodeSize.first, decodeSize.second) }
        val recentTitles = remember(loader) { ArrayDeque<String>() }
        DisposableEffect(loader) { onDispose { loader.retain(emptySet()) } }

        LaunchedEffect(active, loader, request, initialPreview) {
            if (active && request == null && initialPreview != null) loader.preload(initialPreview)
        }

        LaunchedEffect(active, selection, request, loader, decodeSize) {
            if (!active || request == null) return@LaunchedEffect
            val preview = request.item
            val previous = selection.displayed?.takeIf { it.item.stableKey() == preview.stableKey() }
            var item = previous?.item ?: preview
            var logo = previous?.logo
            var backdrop = previous?.backdrop
            var metadataReady = previous?.metadataReady == true
            var titleSettled = previous?.let { !it.titlePending } == true || logo != null
            var meta = previous?.meta
            var revealed = false
            fun publish() = selection.publish(
                request,
                LoadedHero(item, backdrop, logo, metadataReady, titlePending = !titleSettled, meta = meta),
            )

            val artwork = async { loader.backdrop(preview, foreground = true) }
            val metadata = launch {
                val fetched = loader.meta(preview, foreground = true)
                meta = fetched ?: meta
                item = (fetched?.let(preview::withPersistentHeroMeta) ?: preview).copy(
                    logo = item.logo,
                    externalRatings = item.externalRatings,
                )
                metadataReady = true
                if (revealed) publish()
            }
            val titleLogo = launch {
                val currentLogo = previous?.logo?.let { painter ->
                    previous.item.logo.nonBlank()?.let { PersistentHeroLoader.Logo(it, painter) }
                }
                loader.logo(preview, foreground = true, currentLogo = currentLogo)?.let { (url, painter) ->
                    item = item.copy(logo = url)
                    logo = painter
                }
                titleSettled = true
                if (revealed) publish()
            }
            val ratings = launch {
                loader.ratings(preview, foreground = true)?.let {
                    item = item.copy(externalRatings = it)
                    if (revealed) publish()
                }
            }
            backdrop = artwork.await() ?: backdrop
            // Commit one title/backdrop pair even when some optional assets miss the reveal window.
            if (backdrop != null || !showInitialPreview) {
                withTimeoutOrNull(HeroContentGraceMs) { joinAll(metadata, titleLogo, ratings) }
            }
            revealed = true
            publish()
            // A logo still loading gets a moment to land in the empty slot before the title text stands in.
            if (!titleSettled) {
                delay(TitleLogoHoldMs)
                if (!titleSettled) {
                    titleSettled = true
                    publish()
                }
            }
        }

        val navigation = LocalRemoteNavigation.current
        val neighbors = remember(posterRows, selection.target) {
            selection.target?.let { target ->
                val shelves = target.navigationPage?.let { navigation?.posterPages?.get(it)?.shelves }
                // Shelf positions are sampled once per selection, never observed.
                Snapshot.withoutReadObservation {
                    persistentHeroNeighbors(posterRows, target, selection.previous) { row ->
                        shelves?.get(row)?.firstVisibleItemIndex
                    }
                }
            }.orEmpty()
        }
        LaunchedEffect(active, loader, request, neighbors) {
            if (!active || request == null) return@LaunchedEffect
            val current = request.item.stableKey()
            recentTitles.remove(current)
            recentTitles.addFirst(current)
            while (recentTitles.size > PersistentHeroRecentTitles) recentTitles.removeLast()
            val keep = neighbors.mapTo(recentTitles.toMutableSet(), MetaPreview::stableKey)
            loader.retain(keep)
            delay(100)
            neighbors.forEach { item -> launch { loader.preload(item) } }
        }
        val hero = displayedHero
            ?: handoff?.takeIf { loading || seed != null }
            ?: (request?.item ?: seed ?: initialPreview)?.takeIf { showInitialPreview }?.let { LoadedHero(it, null, null) }
        val heroTransition = updateTransition(hero, label = "Persistent hero")
        val posterStyle = rememberPosterCardStyleUiState()
        val trailerSupported = AppFeaturePolicy.trailerPlaybackMode == TrailerPlaybackMode.IN_APP
        val trailerAutoplay = trailerSupported && posterStyle.homeHeroTrailerEnabled
        var trailerMuted by rememberSaveable { mutableStateOf(true) }
        var trailerPlaying by remember { mutableStateOf(false) }
        // Only the settled title plays: one the selection has moved past never starts.
        val trailerItem = displayedHero?.item?.takeIf { it.stableKey() == request?.item?.stableKey() }
        // Only a new selection ends a trailer: context menus and row changes that select nothing leave it playing.
        val trailerCanPlay = active && trailerAutoplay
        LaunchedEffect(trailerPlaying, active) {
            chromeHidden = false
            if (!trailerPlaying || !active) return@LaunchedEffect
            lastInput[0] = TimeSource.Monotonic.markNow()
            while (true) {
                val idle = lastInput[0].elapsedNow().inWholeMilliseconds
                if (idle >= TrailerChromeIdleMs) {
                    chromeHidden = true
                    delay(TrailerChromeIdlePollMs)
                } else {
                    delay(TrailerChromeIdleMs - idle)
                }
            }
        }
        val chromeAlpha by animateFloatAsState(
            targetValue = if (chromeHidden) 0f else 1f,
            animationSpec = tween(TrailerChromeFadeMs, easing = FastOutSlowInEasing),
            label = "Persistent hero chrome alpha",
        )
        PersistentHeroBackdropFrame(
            backdropModifier,
            kenBurns = true,
            trailerPlaying = trailerPlaying,
            chromeAlpha = { chromeAlpha },
            trailer = {
                if (trailerItem != null) {
                    key(trailerItem.stableKey()) {
                        PersistentHeroTrailerLayer(
                            item = trailerItem,
                            trailers = { loader.trailers(trailerItem) },
                            canPlay = trailerCanPlay,
                            delaySeconds = posterStyle.persistentHeroTrailerDelaySeconds,
                            muted = trailerMuted,
                            onPlayingChange = { trailerPlaying = it },
                        )
                    }
                }
            },
        ) {
            heroTransition.AnimatedContent(
                modifier = Modifier.fillMaxSize(),
                contentKey = { displayed -> displayed?.takeIf { it.backdrop != null }?.item?.stableKey() },
                transitionSpec = {
                    (fadeIn(tween(HeroTransitionMs, easing = FastOutSlowInEasing)) togetherWith
                        ExitTransition.KeepUntilTransitionsFinished).apply { targetContentZIndex = 1f }
                },
            ) { displayed ->
                PersistentHeroBackdropImage(displayed?.backdrop)
            }
        }
        Column(Modifier.fillMaxSize().graphicsLayer { alpha = chromeAlpha }.padding(top = topInset)) {
            if (header != null) {
                Box(Modifier.onSizeChanged { headerHeight = with(density) { it.height.toDp() } }) { header() }
            }
            val showSkeleton = loading || request != null || seed != null
            Box(Modifier.fillMaxWidth().height(heroHeight)) {
                heroTransition.AnimatedContent(
                    modifier = Modifier.fillMaxSize().padding(start = startInset),
                    transitionSpec = {
                        fadeIn(tween(HeroTransitionMs, easing = FastOutSlowInEasing)) togetherWith
                            fadeOut(tween(HeroTransitionMs, easing = FastOutSlowInEasing))
                    },
                    contentKey = { it?.item?.stableKey() },
                ) { displayed ->
                    if (displayed != null) {
                        PersistentHomeHero(
                            item = displayed.item,
                            onDetailsClick = onHeroClick.takeIf {
                                active && displayed.item.stableKey() == displayedHero?.item?.stableKey()
                            },
                            logo = displayed.logo,
                            titlePending = displayed.titlePending,
                            animateLateDetails = true,
                            showImdbRating = metaSettings.showOverallRatings,
                            showMdbListRatings = showMdbListRatings,
                            showMetadataBadge = displayed.showMetadataBadge,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else if (showSkeleton) {
                        HomeSkeletonHero(modifier = Modifier.fillMaxSize(), containerMode = true)
                    } else {
                        Box(Modifier.fillMaxSize())
                    }
                }
                if (isDesktop && rail != null) {
                    val railGap = NuvioTokens.Space.s16
                    // Centred between the hero top and the trailer pill below it.
                    val railHeight = (heroHeight - railGap * 2 - persistentHeroTrailerPillReserve()).coerceAtLeast(0.dp)
                    Box(
                        Modifier.align(Alignment.TopEnd)
                            .padding(top = railGap, end = railEndInset)
                            .height(railHeight),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        rail(railHeight)
                    }
                }
                val pillItem = displayedHero?.item
                val pillItemHasTrailer by produceState(false, pillItem?.stableKey(), trailerSupported) {
                    value = false
                    delay(TrailerCheckSettleMs)
                    value = trailerSupported && pillItem != null &&
                        loader.trailers(pillItem)?.let(::selectHeroTrailer) != null
                }
                if (active && (pillItemHasTrailer || trailerPlaying)) {
                    TrailerVolumeControl(
                        muted = trailerMuted,
                        onMutedChange = { trailerMuted = it },
                        autoplayEnabled = trailerAutoplay,
                        onAutoplayChange = PosterCardStyleRepository::setHomeHeroTrailerEnabled,
                        showMute = trailerAutoplay && trailerPlaying,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = railEndInset, bottom = NuvioTokens.Space.s16),
                    )
                }
            }
            Box(Modifier.fillMaxWidth().weight(1f)) {
                CompositionLocalProvider(
                    LocalPersistentHeroSelection provides submit,
                    LocalSnapVerticalRows provides true,
                    LocalVerticalWheelOwner provides rowScrollState,
                ) {
                    content()
                }
            }
        }
        if (chromeHidden) PersistentHeroInputShield(Modifier.matchParentSize())
        val idleHero = displayedHero
        val idleTitleShown by remember { derivedStateOf { chromeAlpha < 1f } }
        if (idleTitleShown && idleHero != null) {
            PersistentHeroIdleTitle(
                hero = idleHero,
                alpha = { 1f - chromeAlpha },
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}

/**
 * Covers hidden page chrome so it can't be hovered, clicked or scrolled. It sits above the hidden
 * elements, so they get no pointer events; the app-wide click listener sits above it and still sees the click.
 */
@Composable
private fun PersistentHeroInputShield(modifier: Modifier) {
    Box(
        modifier.pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) awaitPointerEvent().changes.forEach { it.consume() }
            }
        },
    )
}

/**
 * The title and a hint while the page steps aside for a trailer. Laid out like the details page's
 * cinema mode (EnhancedCinemaOverlay): bottom scrim, title bottom-left, hint bottom-right.
 */
@Composable
private fun PersistentHeroIdleTitle(hero: LoadedHero, alpha: () -> Float, modifier: Modifier) {
    Box(modifier.graphicsLayer { this.alpha = alpha() }) {
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(220.dp)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)))),
        )
        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = NuvioTokens.Space.s48, vertical = NuvioTokens.Space.s40),
            verticalAlignment = Alignment.Bottom,
        ) {
            Box(Modifier.weight(1f)) {
                // Follows the title display setting, like the hero itself: text when logos are off.
                val logo = titleLogoOrNull(hero.logo)
                if (logo != null) {
                    Image(
                        painter = logo,
                        contentDescription = hero.item.name,
                        modifier = Modifier.balancedLogoSize(
                            logo.logoAspectRatioOrNull(),
                            maxWidth = 440.dp,
                            maxHeight = 96.dp,
                            verticalAlignment = Alignment.Bottom,
                        ),
                        alignment = Alignment.BottomStart,
                        contentScale = ContentScale.Fit,
                    )
                } else {
                    Text(
                        text = hero.item.name,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = NuvioTokens.Type.displayMd,
                            lineHeight = NuvioTokens.LineHeight.displayMd,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = NuvioTokens.LetterSpacing.none,
                        ),
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Text(
                text = stringResource(Res.string.xo_details_cinema_exit_hint),
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.78f),
            )
        }
    }
}

/** Space kept clear under a right-edge rail for the hero's trailer pill: its height plus one gap. */
@Composable
internal fun persistentHeroTrailerPillReserve(): Dp =
    if (AppFeaturePolicy.trailerPlaybackMode == TrailerPlaybackMode.IN_APP) {
        desktopBackButtonSize(desktopWindowWidth()) + NuvioTokens.Space.s16
    } else {
        0.dp
    }

private const val TrailerCheckSettleMs = 300L
private const val TrailerChromeIdleMs = 4_000L
private const val TrailerChromeIdlePollMs = 250L
private const val TrailerChromeFadeMs = 600
/** Share of the side darkening kept while the hero text is hidden. */
private const val TrailerChromeMinScrim = 0.3f
private const val TrailerLookupLeadMs = 1_000L

/**
 * Plays the settled hero title's trailer once it has stayed selected for [delaySeconds].
 * The lookup starts a second early so playback lands on time; a finished trailer fades back to the
 * backdrop and does not replay until the selection leaves the title and returns. A trailer stopped
 * by the screen going inactive starts over, after the delay, when it becomes active again.
 */
@Composable
private fun PersistentHeroTrailerLayer(
    item: MetaPreview,
    trailers: suspend () -> List<MetaTrailer>?,
    canPlay: Boolean,
    delaySeconds: Int,
    muted: Boolean,
    onPlayingChange: (Boolean) -> Unit,
) {
    val latestOnPlayingChange by rememberUpdatedState(onPlayingChange)
    DisposableEffect(Unit) { onDispose { latestOnPlayingChange(false) } }
    var source by remember { mutableStateOf<TrailerPlaybackSource?>(null) }
    var armed by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(canPlay, delaySeconds) {
        armed = false
        if (!canPlay || finished) return@LaunchedEffect
        val start = TimeSource.Monotonic.markNow()
        val totalMs = delaySeconds * 1_000L
        delay((totalMs - TrailerLookupLeadMs).coerceAtLeast(0L))
        val resolved = source ?: HomeHeroTrailerSources.cached(item)
            ?: trailers()?.let { list -> HomeHeroTrailerSources.resolve(item) { list } }
        if (resolved == null) {
            finished = true
            return@LaunchedEffect
        }
        source = resolved
        delay((totalMs - start.elapsedNow().inWholeMilliseconds).coerceAtLeast(0L))
        armed = true
    }

    if (canPlay && armed && !finished) {
        HomePosterHoverTrailer(
            playbackSource = source,
            soundEnabled = !muted,
            startPositionSeconds = 0,
            modifier = Modifier.fillMaxSize(),
            onFinished = { finished = true },
            onPlayingChange = { latestOnPlayingChange(it) },
        )
    }
}

private val PersistentHeroMinHeight = 180.dp

/** Shrinks the hero before it covers the first full poster row (labels included), down to a floor. */
internal fun persistentHeroHeight(
    viewportHeight: Dp,
    topInset: Dp,
    hasHeader: Boolean = false,
    rowReserve: Dp = 0.dp,
    headerHeight: Dp = 0.dp,
): Dp {
    val available = (viewportHeight - topInset).coerceAtLeast(0.dp)
    val fraction = if (hasHeader) 0.44f else 0.56f
    val target = minOf(440.dp, available * fraction)
    if (rowReserve <= 0.dp) return target
    val fitted = (available - headerHeight - rowReserve).coerceAtLeast(PersistentHeroMinHeight)
    return minOf(target, fitted)
}

/** Height of one poster shelf: header, poster, title and year lines, plus glow/hover overdraw. */
@Composable
internal fun persistentHeroRowReserve(): Dp {
    val style = rememberPosterCardStyleUiState()
    val typography = MaterialTheme.typography
    val density = LocalDensity.current
    val base = desktopCatalogShelfPosterBaseWidthDp(style.widthDp)
    val posterHeight = if (style.catalogLandscapeModeEnabled) {
        landscapePosterHeightForWidth(landscapePosterWidth(base))
    } else {
        (base / NuvioPosterShape.Poster.aspectRatio).dp
    }
    val labels = with(density) {
        if (style.hideLabelsEnabled) NuvioTokens.Space.s6
        else NuvioTokens.Space.s6 * 2 + typography.bodyMedium.lineHeight.toDp() +
            (if (style.hideYearEnabled) 0.dp else typography.labelSmall.lineHeight.toDp())
    }
    val overdraw = if (isDesktop && style.glowEnabled) PosterGlowOutset * 2 else NuvioTokens.Space.s8
    val header = NuvioTokens.Space.s40 + NuvioTokens.Space.s8 + NuvioTokens.Space.s2
    return header + posterHeight + labels + overdraw + NuvioTokens.Space.s12
}

@Composable
internal fun PersistentHeroBackdrop(artwork: Painter?, modifier: Modifier) {
    PersistentHeroBackdropFrame(modifier) {
        AnimatedContent(
            targetState = artwork,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                (fadeIn(tween(if (initialState == null) 320 else 240, easing = FastOutSlowInEasing)) togetherWith
                    ExitTransition.KeepUntilTransitionsFinished).apply { targetContentZIndex = 1f }
            },
            label = "Persistent hero artwork",
        ) { painter ->
            PersistentHeroBackdropImage(painter)
        }
    }
}

@Composable
private fun PersistentHeroBackdropImage(painter: Painter?) {
    if (painter != null) {
        Image(
            painter = painter,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = BiasAlignment(0f, DesktopBackdropVerticalBias),
            modifier = Modifier.fillMaxSize(),
        )
    } else {
        Box(Modifier.fillMaxSize().background(MaterialTheme.nuvio.colors.background))
    }
}

@Composable
internal fun PersistentHeroBackdropFrame(
    modifier: Modifier,
    kenBurns: Boolean = false,
    trailerPlaying: Boolean = false,
    /** 1 while the hero text shows; toward 0 the side darkening lightens to a faint edge. */
    chromeAlpha: () -> Float = { 1f },
    trailer: @Composable () -> Unit = {},
    artwork: @Composable () -> Unit,
) {
    val zoom = kenBurns && rememberPosterCardStyleUiState().heroKenBurnsEnabled
    // The zoomed copy sits above the glass source, so it steps aside while a trailer plays there.
    val zoomAlpha by animateFloatAsState(
        targetValue = if (trailerPlaying) 0f else 1f,
        animationSpec = tween(HeroTransitionMs, easing = FastOutSlowInEasing),
        label = "Persistent hero zoom alpha",
    )
    val background = MaterialTheme.nuvio.colors.background
    Box(modifier.fillMaxSize().background(background)) {
        // The glass samples a static artwork copy so the zoom never invalidates its blur; a trailer is sampled live.
        Box(Modifier.matchParentSize().navigationGlassSource(zIndex = -1f).background(background)) {
            artwork()
            trailer()
        }
        if (zoom && zoomAlpha > 0f) {
            Box(Modifier.matchParentSize().graphicsLayer { alpha = zoomAlpha }.kenBurns()) { artwork() }
        }
        Box(
            Modifier.fillMaxSize().graphicsLayer {
                alpha = TrailerChromeMinScrim + (1f - TrailerChromeMinScrim) * chromeAlpha()
            }.background(
                Brush.horizontalGradient(
                    0f to Color.Black.copy(alpha = 0.72f),
                    0.55f to Color.Black.copy(alpha = 0.32f),
                    1f to Color.Transparent,
                ),
            ),
        )
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to Color.Black.copy(alpha = 0.20f),
                    0.22f to Color.Transparent,
                    0.51f to Color.Transparent,
                    1f to Color.Black.copy(alpha = 0.34f),
                ),
            ),
        )
    }
}

@Composable
internal fun persistentHeroTarget(item: MetaPreview): Modifier {
    val select = LocalPersistentHeroSelection.current ?: return Modifier
    val active = LocalScreenActive.current
    val keyboard = isRemoteKeyboardNavigationActive
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsRemoteHoveredAsState().settledPointerHover()
    val menuOpen = ActionMenuCoordinator.active != null
    val position = LocalPosterNavigationItem.current
    val selectCurrent by rememberUpdatedState {
        if (active && !menuOpen) select(PersistentHeroTarget(item, position?.row, position?.index, position?.page))
    }
    LaunchedEffect(hovered, active, menuOpen) {
        if (!hovered || !active || menuOpen) return@LaunchedEffect
        // The pointer must rest a moment, so sweeping across a row doesn't flip through titles; focus is instant.
        delay(PersistentHeroHoverSettleMs)
        selectCurrent()
    }
    return Modifier
        .onFocusChanged { if (it.hasFocus) selectCurrent() }
        .hoverable(source, enabled = active && !keyboard)
}

private const val PersistentHeroHoverSettleMs = 250L

private const val KenBurnsCycleMs = 24_000
private const val KenBurnsTickMs = 66L
private const val KenBurnsMaxZoom = 0.08f

/** Slow ping-pong zoom toward the artwork side, stepped at ~15 fps; pauses on hidden tabs. */
@Composable
private fun Modifier.kenBurns(): Modifier {
    val active = LocalScreenActive.current
    val phase = remember { floatArrayOf(0f) }
    val progress = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        val step = KenBurnsTickMs.toFloat() / KenBurnsCycleMs
        while (true) {
            delay(KenBurnsTickMs)
            phase[0] = (phase[0] + step) % 2f
            val x = if (phase[0] <= 1f) phase[0] else 2f - phase[0]
            progress.floatValue = x * x * (3f - 2f * x)
        }
    }
    return clipToBounds().graphicsLayer {
        val scale = 1f + KenBurnsMaxZoom * progress.floatValue
        scaleX = scale
        scaleY = scale
        transformOrigin = KenBurnsOrigin
    }
}

private val KenBurnsOrigin = TransformOrigin(0.68f, 0.38f)
