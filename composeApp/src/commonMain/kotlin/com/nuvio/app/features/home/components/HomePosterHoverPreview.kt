package com.nuvio.app.features.home.components

import com.nuvio.app.core.ui.balancedLogoSize
import com.nuvio.app.core.ui.logoAspectRatioOrNull
import com.nuvio.app.core.ui.rememberLogoAspectRatio
import com.nuvio.app.core.ui.titleLogoOrNull
import com.nuvio.app.core.ui.navigationMotionDuration

import com.nuvio.app.core.ui.remoteNavigationTarget

import com.nuvio.app.core.ui.NuvioDesktopAnimation
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.nuvio.app.core.ui.collectIsRemoteHoveredAsState
import com.nuvio.app.core.ui.isRemoteKeyboardNavigationActive
import com.nuvio.app.core.ui.LocalRemoteCursorHidden
import com.nuvio.app.core.ui.remoteNavigationPointerIcon
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalWindowInfo
import com.nuvio.app.features.details.components.DetailHeroMetaBadge
import com.nuvio.app.features.details.components.RatingsRow
import com.nuvio.app.features.details.formatRuntimeForDisplay
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import com.nuvio.app.core.ui.PointerScrollActivity
import com.nuvio.app.core.ui.PosterCardStyleUiState
import com.nuvio.app.core.ui.remotePointerHover
import com.nuvio.app.core.ui.settledPointerHover
import com.nuvio.app.core.ui.trackPointerInside
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.nuvio.app.core.ui.LocalPosterGlowLayer
import com.nuvio.app.core.ui.PosterGlowOutset
import com.nuvio.app.core.ui.posterGlow
import com.nuvio.app.core.ui.rememberArtworkGlowState
import com.nuvio.app.features.details.MetaExternalRating
import com.nuvio.app.features.mdblist.MdbListMetadataService
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.nuvio.app.core.build.AppFeaturePolicy
import com.nuvio.app.core.build.TrailerPlaybackMode
import com.nuvio.app.core.format.extractReleaseYearForDisplay
import com.nuvio.app.core.ui.NuvioAsyncImage
import com.nuvio.app.core.ui.PosterCardStyleRepository
import com.nuvio.app.core.ui.TrailerVolumeControl
import com.nuvio.app.core.ui.TrailerVolumeGesture
import com.nuvio.app.core.ui.LocalNavigationGlassState
import com.nuvio.app.core.ui.navigationGlassSource
import dev.chrisbanes.haze.HazeState
import androidx.compose.foundation.layout.Row
import com.nuvio.app.core.ui.NuvioTokens
import com.nuvio.app.core.ui.ActionMenuCoordinator
import com.nuvio.app.core.ui.ActionMenuSource
import com.nuvio.app.core.ui.LocalActionMenuSource
import com.nuvio.app.core.ui.actionMenuSecondaryClick
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.core.ui.rememberPosterCardStyleUiState
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.trailer.TrailerPlaybackSource
import com.nuvio.app.isDesktop
import kotlinx.coroutines.delay
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.media_movie
import nuvio.composeapp.generated.resources.media_series
import nuvio.composeapp.generated.resources.media_tv
import nuvio.composeapp.generated.resources.poster_logo_content_description
import org.jetbrains.compose.resources.stringResource

private const val HoverPreviewCloseDelayMillis = 120L
private val HoverPreviewEnterDurationMillis get() = navigationMotionDuration(NuvioTokens.Motion.sheetEnterMillis)
private val HoverPreviewExitDurationMillis get() = navigationMotionDuration(170)
private const val HoverTrailerExtractionDebounceMillis = 1_000L
private val HoverPreviewWidth = 600.dp

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun HomePosterHoverPreview(
    item: MetaPreview,
    onClick: (() -> Unit)?,
    onLongClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    content: @Composable (Modifier) -> Unit,
) {
    if (LocalPersistentHeroSelection.current != null) {
        content(modifier.then(persistentHeroTarget(item)))
        return
    }
    if (!isDesktop) {
        content(modifier)
        return
    }

    val posterCardStyle = rememberPosterCardStyleUiState()
    if (!posterCardStyle.hoverPreviewEnabled) {
        content(modifier)
        return
    }

    val actionMenuSource = remember(item.type, item.id) { ActionMenuSource() }
    val pointerInside = remember { mutableStateOf(false) }
    val anchorFocused = remember(item.type, item.id) { mutableStateOf(false) }
    // Cards sliding past stay on this cheap path; the preview machinery is composed once
    // the pointer settles on the card or focus reaches it, and kept for this item after.
    var engaged by remember(item.type, item.id) { mutableStateOf(false) }
    val settledInside by remember(pointerInside) {
        derivedStateOf { pointerInside.value && !PointerScrollActivity.moving }
    }
    val engagedNow = engaged || anchorFocused.value || settledInside
    if (engagedNow && !engaged) SideEffect { engaged = true }

    Box(modifier = modifier) {
        CompositionLocalProvider(LocalActionMenuSource provides actionMenuSource) {
            content(
                Modifier
                    .onFocusChanged { anchorFocused.value = it.hasFocus }
                    .trackPointerInside(pointerInside)
            )
        }

        if (engagedNow) {
            HomePosterHoverPreviewEngine(
                item = item,
                onClick = onClick,
                onLongClick = onLongClick,
                posterCardStyle = posterCardStyle,
                actionMenuSource = actionMenuSource,
                pointerInside = pointerInside,
                anchorFocused = anchorFocused.value,
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun HomePosterHoverPreviewEngine(
    item: MetaPreview,
    onClick: (() -> Unit)?,
    onLongClick: (() -> Unit)?,
    posterCardStyle: PosterCardStyleUiState,
    actionMenuSource: ActionMenuSource,
    pointerInside: State<Boolean>,
    anchorFocused: Boolean,
) {
    val keyboardNavigation = isRemoteKeyboardNavigationActive
    val remoteCursorHidden = LocalRemoteCursorHidden.current?.value == true
    val trailerPlaybackEnabled = AppFeaturePolicy.trailerPlaybackMode == TrailerPlaybackMode.IN_APP &&
        posterCardStyle.hoverPreviewTrailerEnabled
    val actionMenuOpen = ActionMenuCoordinator.active != null

    val previewInteractionSource = remember { MutableInteractionSource() }
    val anchorHovered by pointerInside.remotePointerHover().settledPointerHover()
    val previewHovered by previewInteractionSource.collectIsRemoteHoveredAsState().settledPointerHover()
    var previewVisible by remember(item.type, item.id) { mutableStateOf(false) }
    var popupMounted by remember(item.type, item.id) { mutableStateOf(false) }
    var previewDismissedByScroll by remember(item.type, item.id) { mutableStateOf(false) }
    var trailerRequestId by remember(item.type, item.id) { mutableIntStateOf(0) }
    var trailerResolutionPending by remember(item.type, item.id) { mutableStateOf(false) }
    var trailerPlaybackSource by remember(item.type, item.id) {
        mutableStateOf<TrailerPlaybackSource?>(null)
    }

    DisposableEffect(item.type, item.id) {
        onDispose {
            previewVisible = false
            popupMounted = false
            trailerResolutionPending = false
            trailerPlaybackSource = null
        }
    }

    val density = LocalDensity.current
    val positionProvider = remember(density) {
        HomePosterPreviewPositionProvider(
            edgeMarginPx = with(density) { NuvioTokens.Space.s16.roundToPx() },
        )
    }

    val isKeyboardTarget = keyboardNavigation && anchorFocused
    val isHoverTarget = !keyboardNavigation && (anchorHovered || previewHovered)
    val isPreviewActive = isKeyboardTarget || isHoverTarget

    LaunchedEffect(
        isPreviewActive,
        actionMenuOpen,
        keyboardNavigation,
        remoteCursorHidden,
        posterCardStyle.hoverPreviewOpenDelayMillis,
        previewDismissedByScroll,
    ) {
        if (actionMenuOpen) {
            previewVisible = false
            popupMounted = false
            return@LaunchedEffect
        }
        if (previewDismissedByScroll) {
            if (!isPreviewActive) {
                previewDismissedByScroll = false
            }
            return@LaunchedEffect
        }
        if (isPreviewActive) {
            if (!popupMounted) {
                delay(posterCardStyle.hoverPreviewOpenDelayMillis.toLong())
                popupMounted = true
                withFrameNanos { }
            }
            previewVisible = true
        } else if (popupMounted) {
            if (keyboardNavigation || remoteCursorHidden) {
                previewVisible = false
                popupMounted = false
            } else {
                delay(HoverPreviewCloseDelayMillis)
                previewVisible = false
                delay(HoverPreviewExitDurationMillis.toLong())
                popupMounted = false
            }
        }
    }

    // The preview popup covers the poster, so hovering the preview itself must keep the trailer alive.
    val trailerActive = trailerPlaybackEnabled && isPreviewActive

    LaunchedEffect(trailerActive, trailerPlaybackEnabled, keyboardNavigation) {
        if (
            trailerActive &&
            trailerPlaybackSource == null &&
            !trailerResolutionPending
        ) {
            delay(HoverTrailerExtractionDebounceMillis)
            trailerResolutionPending = true
            trailerRequestId += 1
        }
    }

    LaunchedEffect(
        trailerRequestId,
        trailerPlaybackEnabled,
        trailerActive,
        item.type,
        item.id,
    ) {
        if (!trailerActive) {
            trailerRequestId = 0
            trailerPlaybackSource = null
            trailerResolutionPending = false
            return@LaunchedEffect
        }
        if (trailerRequestId == 0) return@LaunchedEffect
        try {
            trailerPlaybackSource = resolveHomePosterHoverTrailerPlaybackSource(item)
        } finally {
            trailerResolutionPending = false
        }
    }

    if (popupMounted && !actionMenuOpen) {
        val previewState = rememberHomePosterPreviewState(item)
        val glowOutset = if (posterCardStyle.glowEnabled) PosterGlowOutset else 0.dp
        val windowSize = LocalWindowInfo.current.containerSize
        val availableWidth = with(density) { windowSize.width.toDp() } - (NuvioTokens.Space.s16 + glowOutset) * 2
        val availableHeight = with(density) { windowSize.height.toDp() } - (NuvioTokens.Space.s16 + glowOutset) * 2
        Popup(
            popupPositionProvider = positionProvider,
            properties = PopupProperties(focusable = false),
        ) {
            // A popup owns its glow rather than writing into the shelf behind it.
            CompositionLocalProvider(LocalPosterGlowLayer provides null) {
                AnimatedVisibility(
                    visible = previewVisible,
                    enter = fadeIn(
                        animationSpec = tween(
                            durationMillis = HoverPreviewEnterDurationMillis,
                            easing = NuvioTokens.Motion.standard,
                        ),
                    ) + scaleIn(
                        animationSpec = tween(
                            durationMillis = HoverPreviewEnterDurationMillis,
                            easing = NuvioTokens.Motion.emphasized,
                        ),
                        initialScale = 0.96f,
                    ) + slideInVertically(
                        animationSpec = tween(
                            durationMillis = HoverPreviewEnterDurationMillis,
                            easing = NuvioTokens.Motion.standard,
                        ),
                        initialOffsetY = { height -> height / 18 },
                    ),
                    exit = fadeOut(
                        animationSpec = tween(HoverPreviewExitDurationMillis),
                    ) + scaleOut(
                        animationSpec = tween(HoverPreviewExitDurationMillis),
                        targetScale = 0.97f,
                    ) + slideOutVertically(
                        animationSpec = tween(HoverPreviewExitDurationMillis),
                        targetOffsetY = { height -> height / 32 },
                    ),
                ) {
                    HomePosterPreviewCard(
                        actionMenuSource = actionMenuSource,
                        item = previewState.item,
                        ratingSources = previewState.ratingSources,
                        previewWidth = minOf(HoverPreviewWidth, availableWidth.coerceAtLeast(1.dp)),
                        previewMaxHeight = availableHeight.coerceAtLeast(1.dp),
                        trailerEnabled = trailerPlaybackEnabled,
                        trailerSoundEnabled = posterCardStyle.hoverPreviewTrailerSoundEnabled,
                        trailerStartSeconds = posterCardStyle.hoverPreviewTrailerStartSeconds,
                        trailerPlaybackSource = trailerPlaybackSource,
                        modifier = Modifier
                            .remoteNavigationPointerIcon()
                            .padding(glowOutset)
                            .hoverable(previewInteractionSource)
                            .onPointerEvent(PointerEventType.Scroll) {
                                if (TrailerVolumeGesture.wheelHovered) return@onPointerEvent
                                previewDismissedByScroll = true
                                previewVisible = false
                                popupMounted = false
                            },
                        onClick = onClick,
                        onLongClick = onLongClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun HomePosterPreviewCard(
    actionMenuSource: ActionMenuSource,
    item: MetaPreview,
    ratingSources: List<String>,
    previewWidth: androidx.compose.ui.unit.Dp,
    previewMaxHeight: androidx.compose.ui.unit.Dp,
    trailerEnabled: Boolean,
    trailerSoundEnabled: Boolean,
    trailerStartSeconds: Int,
    trailerPlaybackSource: TrailerPlaybackSource?,
    modifier: Modifier,
    onClick: (() -> Unit)?,
    onLongClick: (() -> Unit)?,
) {
    val tokens = MaterialTheme.nuvio
    val shape = RoundedCornerShape(NuvioTokens.Radius.xl)
    val previewBackground = tokens.colors.background
    val clickInteractionSource = remember { MutableInteractionSource() }
    var logoLoadError by remember(item.type, item.id, item.logo) { mutableStateOf(false) }
    val logoUrl = titleLogoOrNull(item.logo?.takeIf { it.isNotBlank() && !logoLoadError })
    val artworkUrl = listOf(item.banner, item.landscapePoster, item.poster)
        .firstOrNull { !it.isNullOrBlank() }
    val glow = rememberArtworkGlowState(artworkUrl)
    var trailerPlaying by remember(item.type, item.id) { mutableStateOf(false) }
    val trailerSupported = AppFeaturePolicy.trailerPlaybackMode == TrailerPlaybackMode.IN_APP
    val hasTrailer by produceState(false, item.type, item.id, trailerSupported) {
        value = trailerSupported && homePosterHasTrailer(item)
    }
    val cardGlassState = remember { HazeState() }

    Box(
        modifier = modifier
            .width(previewWidth)
            .sizeIn(maxHeight = previewMaxHeight)
            .posterGlow(glow, shape, forceActive = true)
            .shadow(tokens.elevation.overlay, shape)
            .clip(shape)
            .background(previewBackground)
            .border(tokens.borders.hairline, tokens.colors.borderStrong, shape)
            .remoteNavigationTarget(shape = shape)
            .clickable(
                interactionSource = clickInteractionSource,
                indication = null,
                enabled = onClick != null,
            ) { onClick?.invoke() }
            .actionMenuSecondaryClick(onLongClick, actionMenuSource),
    ) {
        // The popup cannot sample the page behind it; glass controls sample the card artwork and trailer.
        CompositionLocalProvider(LocalNavigationGlassState provides cardGlassState) {
            if (artworkUrl != null) {
                NuvioAsyncImage(
                    model = artworkUrl,
                    contentDescription = item.name,
                    modifier = Modifier.matchParentSize().navigationGlassSource(),
                    contentScale = ContentScale.Crop,
                    desktopAnimation = NuvioDesktopAnimation.Always,
                    onSuccess = { result -> glow?.painter = result.painter },
                )
            }
            if (trailerEnabled) {
                HomePosterHoverTrailer(
                    playbackSource = trailerPlaybackSource,
                    soundEnabled = trailerSoundEnabled,
                    startPositionSeconds = trailerStartSeconds,
                    modifier = Modifier.matchParentSize().navigationGlassSource(zIndex = 0.25f),
                    onPlayingChange = { trailerPlaying = it },
                )
            }
            Box(
                modifier = Modifier.matchParentSize().navigationGlassSource(zIndex = 0.5f).background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.35f to Color.Black.copy(alpha = 0.15f),
                        0.7f to Color.Black.copy(alpha = 0.78f),
                        1f to Color.Black.copy(alpha = 0.98f),
                    ),
                ),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minOf(previewWidth * 9f / 16f, previewMaxHeight))
                    .verticalScroll(rememberScrollState())
                    .padding(NuvioTokens.Space.s18),
                verticalArrangement = Arrangement.Bottom,
            ) {
                // Keep a clear artwork area even when wrapping ratings increase the card height.
                Spacer(Modifier.height(previewWidth * 0.25f))
                if (logoUrl != null) {
                    var logoAspect by rememberLogoAspectRatio(logoUrl)
                    NuvioAsyncImage(
                        model = logoUrl,
                        contentDescription = stringResource(Res.string.poster_logo_content_description, item.name),
                        modifier = Modifier.balancedLogoSize(
                            logoAspect,
                            maxWidth = 220.dp,
                            maxHeight = 56.dp,
                            verticalAlignment = Alignment.Bottom,
                        ),
                        alignment = Alignment.CenterStart,
                        contentScale = ContentScale.Fit,
                        clipToBounds = false,
                        onSuccess = { logoAspect = it.painter.logoAspectRatioOrNull() },
                        onError = { logoLoadError = true },
                    )
                } else {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(NuvioTokens.Space.s10))
                Column(verticalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s10)) {
                    PreviewFactsLine(item)
                    item.genres.filter { it.isNotBlank() }.take(3).joinToString(" • ").takeIf { it.isNotBlank() }?.let { genres ->
                        Text(
                            text = genres,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.65f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    item.description?.takeIf { it.isNotBlank() }?.let { description ->
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f),
                            textAlign = TextAlign.Justify,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    PreviewRatingsStrip(item, ratingSources)
                }
            }
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(NuvioTokens.Space.s10),
                horizontalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s8),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (trailerSupported && (hasTrailer || trailerPlaying)) {
                    TrailerVolumeControl(
                        muted = !trailerSoundEnabled,
                        onMutedChange = { muted -> PosterCardStyleRepository.setHoverPreviewTrailerSoundEnabled(!muted) },
                        autoplayEnabled = trailerEnabled,
                        onAutoplayChange = PosterCardStyleRepository::setHoverPreviewTrailerEnabled,
                        showMute = trailerEnabled && trailerPlaying,
                    )
                }
            }
        }
    }
}

/** Year · runtime (movies) · type, then the age-rating badge; genres get their own line. */
@Composable
private fun PreviewFactsLine(item: MetaPreview) {
    val type = item.type.trim().lowercase()
    val isSeries = type == "series" || type == "tv"
    val typeLabel = when (type) {
        "movie" -> stringResource(Res.string.media_movie)
        "series" -> stringResource(Res.string.media_series)
        "tv" -> stringResource(Res.string.media_tv)
        else -> item.type.replaceFirstChar(Char::uppercase)
    }
    val facts = listOfNotNull(
        item.releaseInfo?.takeIf { it.isNotBlank() }
            ?.let { if (isSeries) it.trim() else extractReleaseYearForDisplay(it)?.toString() ?: it },
        formatRuntimeForDisplay(item.runtime)?.takeIf { it.isNotBlank() && !isSeries },
        typeLabel.takeIf { it.isNotBlank() },
    ).joinToString(" • ")
    val ageRating = item.ageRating?.trim()?.takeIf { it.isNotBlank() }
    if (facts.isBlank() && ageRating == null) return
    Row(
        horizontalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (facts.isNotBlank()) {
            Text(
                text = facts,
                modifier = Modifier.weight(1f, fill = false),
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        ageRating?.let { DetailHeroMetaBadge(text = it, contentColor = Color.White) }
    }
}

/** Ratings under a hairline; enabled source slots are reserved so the card doesn't grow when they land. */
@Composable
private fun PreviewRatingsStrip(item: MetaPreview, ratingSources: List<String>) {
    if (ratingSources.isEmpty() && item.externalRatings.isEmpty() && item.imdbRating.isNullOrBlank()) return
    Column(verticalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s8)) {
        HorizontalDivider(thickness = 1.dp, color = Color.White.copy(alpha = 0.14f))
        PreviewRatings(item, ratingSources)
    }
}

/** Reserve enabled source slots before the request completes, including wrap rows. */
@Composable
private fun PreviewRatings(item: MetaPreview, ratingSources: List<String>) {
    val reservedRatings = remember(ratingSources) {
        ratingSources.map { source ->
            val maximum = when (source) {
                MdbListMetadataService.PROVIDER_IMDB,
                MdbListMetadataService.PROVIDER_LETTERBOXD,
                MdbListMetadataService.PROVIDER_MAL -> 10.0
                else -> 100.0
            }
            MetaExternalRating(source, maximum)
        }
    }
    val ratings = item.externalRatings.ifEmpty {
        item.imdbRating?.trim()?.toDoubleOrNull()?.takeIf { it > 0.0 }
            ?.let { listOf(MetaExternalRating(MdbListMetadataService.PROVIDER_IMDB, it)) }
            .orEmpty()
    }
    Box(Modifier.fillMaxWidth()) {
        RatingsRow(
            ratings = reservedRatings,
            modifier = Modifier.fillMaxWidth().alpha(0f).clearAndSetSemantics {},
            wrap = true,
            compact = true,
        )
        RatingsRow(
            ratings = ratings,
            modifier = Modifier.fillMaxWidth(),
            wrap = true,
            compact = true,
        )
    }
}

private class HomePosterPreviewPositionProvider(
    private val edgeMarginPx: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val maxX = (windowSize.width - popupContentSize.width - edgeMarginPx)
            .coerceAtLeast(edgeMarginPx)
        val maxY = (windowSize.height - popupContentSize.height - edgeMarginPx)
            .coerceAtLeast(edgeMarginPx)
        val centeredX = anchorBounds.left + (anchorBounds.width - popupContentSize.width) / 2
        val centeredY = anchorBounds.top + (anchorBounds.height - popupContentSize.height) / 2

        return IntOffset(
            x = centeredX.coerceIn(edgeMarginPx, maxX),
            y = centeredY.coerceIn(edgeMarginPx, maxY),
        )
    }
}
