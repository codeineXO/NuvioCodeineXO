package com.nuvio.app.features.streams

import com.nuvio.app.core.ui.balancedLogoSize
import com.nuvio.app.core.ui.logoAspectRatioOrNull
import com.nuvio.app.core.ui.rememberLogoAspectRatio

import com.nuvio.app.core.ui.titleLogoOrNull
import com.nuvio.app.core.ui.LocalSurfaceStyle
import com.nuvio.app.core.ui.DarkGlassSurfaceColor
import com.nuvio.app.core.ui.DarkGlassPanelContent
import com.nuvio.app.features.settings.SurfaceStyle

import com.nuvio.app.core.ui.LocalFrostedGlassEnabled
import com.nuvio.app.core.ui.LocalDesktopSidebarContentInset
import com.nuvio.app.core.ui.nuvio
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.nuvio.app.core.ui.LocalNavigationGlassState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import com.nuvio.app.core.ui.NuvioTokens
import com.nuvio.app.core.ui.desktopPageHorizontalPaddingForWidth
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nuvio.app.core.ui.NuvioAsyncImage as AsyncImage
import com.nuvio.app.core.ui.DesktopBackdropVerticalBias
import com.nuvio.app.core.ui.StandardDesktopViewportAspectRatio
import com.nuvio.app.core.ui.StreamResultsWideArtworkAspectRatio
import com.nuvio.app.core.ui.WideDesktopViewportAspectRatio
import com.nuvio.app.core.ui.expandingWideArtworkWidthDp
import com.nuvio.app.core.ui.nuvioDesktopDragScroll
import com.nuvio.app.core.ui.FrostedGlassTokens
import com.nuvio.app.core.ui.frostedGlassShadow
import com.nuvio.app.core.ui.frostedGlassBorder
import com.nuvio.app.core.ui.navigationGlassSource
import com.nuvio.app.core.ui.navigationGlass
import androidx.compose.ui.platform.LocalLayoutDirection
import com.nuvio.app.core.ui.platformPhysicalTopInset
import com.nuvio.app.core.ui.shimmer
import com.nuvio.app.core.ui.LocalOnBackdrop
import com.nuvio.app.core.ui.LocalVerticalBarPadding
import com.nuvio.app.isIos
import com.nuvio.app.isDesktop
import com.nuvio.app.features.details.components.DetailBackdropImage
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import nuvio.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import com.nuvio.app.core.i18n.localizedEpisodeTitle

@Composable
internal fun TabletStreamsLayout(
    metadataInfoContent: (@Composable () -> Unit)? = null,
    description: String? = null,
    isEpisode: Boolean,
    title: String,
    logo: String?,
    poster: String?,
    background: String?,
    episodeThumbnail: String?,
    seasonNumber: Int?,
    episodeNumber: Int?,
    episodeTitle: String?,
    uiState: StreamsUiState,
    debridEnabled: Boolean,
    appendInstantServiceToDefaultName: Boolean,
    resumePositionMs: Long?,
    resumeProgressFraction: Float?,
    resumeControls: @Composable (Modifier) -> Unit,
    onStreamSelected: (stream: StreamItem, resumePositionMs: Long?, resumeProgressFraction: Float?) -> Unit,
    onStreamLongPress: (StreamItem) -> Unit,
    onStreamSecondaryClick: (StreamItem, Offset) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    carriedBackdrop: Painter? = null,
) {
    if (!isDesktop) {
        LegacyTabletStreamsLayout(
            metadataInfoContent = metadataInfoContent,
            description = description,
            isEpisode = isEpisode,
            title = title,
            logo = logo,
            poster = poster,
            background = background,
            episodeThumbnail = episodeThumbnail,
            seasonNumber = seasonNumber,
            episodeNumber = episodeNumber,
            episodeTitle = episodeTitle,
            uiState = uiState,
            debridEnabled = debridEnabled,
            appendInstantServiceToDefaultName = appendInstantServiceToDefaultName,
            resumePositionMs = resumePositionMs,
            resumeProgressFraction = resumeProgressFraction,
            resumeControls = resumeControls,
            onStreamSelected = onStreamSelected,
            onStreamLongPress = onStreamLongPress,
            onStreamSecondaryClick = onStreamSecondaryClick,
            onRefresh = onRefresh,
            modifier = modifier,
        )
        return
    }

    val resultsNavigation = remember { StreamResultsNavigation() }
    val resultTabs = listOf<String?>(null) + uiState.groups
        .filter { it.streams.isNotEmpty() || it.isLoading }
        .map { it.addonId }
    LaunchedEffect(uiState.selectedFilter) {
        if (resultsNavigation.pending?.filter != uiState.selectedFilter) resultsNavigation.pending = null
    }
    val hazeState = rememberHazeState()
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val aspectRatio = maxWidth.value / maxHeight.value
        val isWideLayout = aspectRatio >= 2f
        val baseArtworkWidth = (maxHeight.value * StandardDesktopViewportAspectRatio).dp.coerceAtMost(maxWidth)
        val resultsWidth = (if (isWideLayout) baseArtworkWidth * 0.36f else maxWidth * 0.36f).coerceAtMost(maxWidth)

        DesktopStreamsBackdrop(
            backdrop = background ?: poster,
            carriedArtwork = carriedBackdrop,
            hazeState = hazeState,
        )

        val sidebarContentInset = LocalDesktopSidebarContentInset.current
        val infoPanelAreaWidth = (maxWidth - resultsWidth).coerceAtLeast(0.dp)
        val infoPanelCenterOffset = (sidebarContentInset / 2)

        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .width(infoPanelAreaWidth)
                .fillMaxHeight()
                .padding(
                    start = sidebarContentInset + desktopPageHorizontalPaddingForWidth(maxWidth.value),
                    end = 32.dp,
                )
                .padding(vertical = 24.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (isEpisode && seasonNumber != null && episodeNumber != null) {
                // The episode pill blurs the same backdrop as the results panel.
                CompositionLocalProvider(LocalNavigationGlassState provides hazeState) {
                    TabletEpisodeInfoPanel(
                        description = description,
                        logo = logo,
                        seasonNumber = seasonNumber,
                        episodeNumber = episodeNumber,
                        episodeTitle = episodeTitle,
                        showTitle = title,
                    )
                }
            } else {
                TabletMovieInfoPanel(
                    description = description,
                    title = title,
                    logo = logo,
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(resultsWidth)
                .fillMaxHeight()
                .padding(
                    top = 36.dp,
                    end = 12.dp,
                    bottom = 36.dp,
                ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationGlass(shape = RoundedCornerShape(24.dp), panel = true, hazeState = hazeState),
            ) {
                DarkGlassPanelContent {
                    CompositionLocalProvider(
                        LocalStreamResultsGlass provides true,
                        LocalStreamResultsNavigation provides resultsNavigation,
                    ) {
                    Column(
                        modifier = Modifier
                            .streamResultsNavigation(resultsNavigation, resultTabs, uiState.selectedFilter) {
                                StreamsRepository.selectFilter(it)
                            }
                            .fillMaxSize()
                            .padding(16.dp),
                    ) {
                        resumeControls(Modifier.padding(bottom = 8.dp))

                        metadataInfoContent?.invoke()
                        ProviderFilterRow(
                            // Provider controls follow the optional metadata panel.
                            desktopDragMomentumEnabled = true,
                            groups = uiState.groups,
                            selectedFilter = uiState.selectedFilter,
                            onFilterSelected = { addonId -> StreamsRepository.selectFilter(addonId) },
                            onRefresh = onRefresh,
                        )

                        ActiveScrapersStatusBlock(
                            groups = uiState.groups,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )

                        StreamList(
                            uiState = uiState,
                            debridEnabled = debridEnabled,
                            appendInstantServiceToDefaultName = appendInstantServiceToDefaultName,
                            onStreamSelected = onStreamSelected,
                            onStreamLongPress = onStreamLongPress,
                            onStreamSecondaryClick = onStreamSecondaryClick,
                            resumePositionMs = resumePositionMs,
                            resumeProgressFraction = resumeProgressFraction,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
    }
}

/**
 * Desktop stream-page artwork. [carriedArtwork] is the persistent hero's already-loaded painter for the same
 * title; it is drawn as is, without loading [backdrop] again, so there is no blank frame or self-crossfade.
 */
@Composable
internal fun DesktopStreamsBackdrop(
    backdrop: String?,
    carriedArtwork: Painter?,
    hazeState: HazeState?,
    modifier: Modifier = Modifier,
) {
    // No dominant colour here: extracting it redraws the full-size backdrop into a bitmap on the UI thread,
    // ~90ms that landed before the first frame and swallowed the page's fade-in.
    val colorScheme = MaterialTheme.colorScheme
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val aspectRatio = maxWidth.value / maxHeight.value
        // Near-16:9 windows (e.g. maximized with taskbar) fill and crop; only true ultrawide pins a framed artwork.
        val useWideArtworkFrame = aspectRatio >= WideDesktopViewportAspectRatio
        val cropWideArtwork = aspectRatio > StreamResultsWideArtworkAspectRatio
        val artworkWidth = expandingWideArtworkWidthDp(
            maxWidth.value,
            maxHeight.value,
            StreamResultsWideArtworkAspectRatio,
        ).dp
        val artworkModifier = if (useWideArtworkFrame) {
            Modifier
                .align(Alignment.CenterStart)
                .width(artworkWidth)
                .fillMaxHeight()
        } else {
            Modifier.fillMaxSize()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .navigationGlassSource(zIndex = -1f)
                .background(colorScheme.background)
                .then(
                    if (hazeState != null && LocalFrostedGlassEnabled.current) {
                        Modifier.hazeSource(state = hazeState, zIndex = -1f)
                    } else Modifier,
                ),
        ) {
            if (backdrop != null || carriedArtwork != null) {
                DetailBackdropImage(
                    // The artwork carried from the previous page is this same backdrop, already decoded. Loading it again
                    // only crossfades the picture into itself, and redrawing that under the glass panels costs
                    // several ~100ms frames in the middle of the page's fade-in.
                    model = if (carriedArtwork != null) null else backdrop,
                    contentDescription = null,
                    carriedArtwork = carriedArtwork,
                    modifier = artworkModifier,
                    alignment = BiasAlignment(-0.05f, DesktopBackdropVerticalBias),
                    contentScale = if (useWideArtworkFrame && !cropWideArtwork) ContentScale.Fit else ContentScale.Crop,
                    onSuccess = {},
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f)),
            )
        }
    }
}

@Composable
private fun LegacyTabletStreamsLayout(
    metadataInfoContent: (@Composable () -> Unit)? = null,
    description: String?,
    isEpisode: Boolean,
    title: String,
    logo: String?,
    poster: String?,
    background: String?,
    episodeThumbnail: String?,
    seasonNumber: Int?,
    episodeNumber: Int?,
    episodeTitle: String?,
    uiState: StreamsUiState,
    debridEnabled: Boolean,
    appendInstantServiceToDefaultName: Boolean,
    resumePositionMs: Long?,
    resumeProgressFraction: Float?,
    resumeControls: @Composable (Modifier) -> Unit,
    onStreamSelected: (stream: StreamItem, resumePositionMs: Long?, resumeProgressFraction: Float?) -> Unit,
    onStreamLongPress: (StreamItem) -> Unit,
    onStreamSecondaryClick: (StreamItem, Offset) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hazeState = rememberHazeState()
    val tabletBackdrop = remember(background, poster) {
        background ?: poster
    }
    var backdropVisible by remember(tabletBackdrop) { mutableStateOf(false) }

    LaunchedEffect(tabletBackdrop) {
        backdropVisible = tabletBackdrop == null
        if (tabletBackdrop != null) {
            backdropVisible = true
        }
    }

    val backdropAlpha by animateFloatAsState(
        targetValue = if (backdropVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 520),
        label = "tablet_backdrop_alpha",
    )
    val backdropScale by animateFloatAsState(
        targetValue = if (backdropVisible) 1f else 1.05f,
        animationSpec = tween(durationMillis = 620),
        label = "tablet_backdrop_scale",
    )

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .navigationGlassSource()
                .then(if (LocalFrostedGlassEnabled.current) Modifier.hazeSource(state = hazeState) else Modifier),
        ) {
            if (tabletBackdrop != null) {
                AsyncImage(
                    model = tabletBackdrop,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = backdropAlpha
                            scaleX = backdropScale
                            scaleY = backdropScale
                        },
                    contentScale = ContentScale.Crop,
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.2f),
                                Color.Black.copy(alpha = 0.4f),
                                Color.Black.copy(alpha = 0.6f),
                            ),
                        ),
                    ),
            )
        }

        val verticalBar = LocalVerticalBarPadding.current
        val layoutDirection = LocalLayoutDirection.current
        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(0.4f)
                    .fillMaxHeight()
                    .padding(start = verticalBar.calculateStartPadding(layoutDirection))
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (isEpisode && seasonNumber != null && episodeNumber != null) {
                    TabletEpisodeInfoPanel(
                        description = description,
                        logo = logo,
                        seasonNumber = seasonNumber,
                        episodeNumber = episodeNumber,
                        episodeTitle = episodeTitle,
                        showTitle = title,
                    )
                } else {
                    TabletMovieInfoPanel(
                        description = description,
                        title = title,
                        logo = logo,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(0.6f)
                    .fillMaxHeight()
                    .padding(end = verticalBar.calculateEndPadding(layoutDirection))
                    .padding(
                        top = if (isIos) platformPhysicalTopInset() + 60.dp else 60.dp,
                        end = 12.dp,
                        bottom = 12.dp,
                    ),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (LocalFrostedGlassEnabled.current) {
                                Modifier.frostedGlassShadow(RoundedCornerShape(24.dp), 12.dp)
                            } else Modifier,
                        )
                        .clip(RoundedCornerShape(24.dp))
                        .then(if (LocalFrostedGlassEnabled.current) Modifier.frostedGlassBorder(RoundedCornerShape(24.dp)) else Modifier)
                        .then(
                            if (LocalFrostedGlassEnabled.current) {
                                Modifier.hazeEffect(state = hazeState) {
                                    inputScale = FrostedGlassTokens.PanelInputScale
                                    blurRadius = FrostedGlassTokens.PanelBlurRadius
                                    noiseFactor = FrostedGlassTokens.NoiseFactor
                                    tints = emptyList()
                                    fallbackTint = HazeTint(FrostedGlassTokens.FallbackColor)
                                }
                            } else Modifier,
                        )
                        .background(if (LocalSurfaceStyle.current == SurfaceStyle.DarkGlass) DarkGlassSurfaceColor else if (LocalFrostedGlassEnabled.current) (if (hazeState.areas.isNotEmpty()) FrostedGlassTokens.PanelTintColor else FrostedGlassTokens.FallbackColor) else MaterialTheme.nuvio.colors.surfacePopover.copy(alpha = 1f)),
                ) {
                    DarkGlassPanelContent {
                        CompositionLocalProvider(
                            LocalStreamResultsGlass provides true,
                            LocalOnBackdrop provides true,
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                            ) {
                                resumeControls(Modifier.padding(bottom = 8.dp))

                                metadataInfoContent?.invoke()
                                ProviderFilterRow(

                                    desktopDragMomentumEnabled = true,
                                    groups = uiState.groups,
                                    selectedFilter = uiState.selectedFilter,
                                    onFilterSelected = { addonId -> StreamsRepository.selectFilter(addonId) },
                                    onRefresh = onRefresh,
                                )

                                ActiveScrapersStatusBlock(
                                    groups = uiState.groups,
                                    modifier = Modifier.padding(bottom = 4.dp),
                                )

                                StreamList(
                                    uiState = uiState,
                                    debridEnabled = debridEnabled,
                                    appendInstantServiceToDefaultName = appendInstantServiceToDefaultName,
                                    onStreamSelected = onStreamSelected,
                                    onStreamLongPress = onStreamLongPress,
                                    onStreamSecondaryClick = onStreamSecondaryClick,
                                    resumePositionMs = resumePositionMs,
                                    resumeProgressFraction = resumeProgressFraction,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Placement mirrors the enhanced movie details hero: left-aligned, vertically centred, 560dp x 120dp logo.

@Composable
private fun InfoPanelColumn(
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.widthIn(max = InfoPanelMaxWidth).fillMaxWidth()
            .then(
                if (isDesktop) Modifier
                else Modifier.clip(RoundedCornerShape(20.dp)).background(Color.Black.copy(alpha = 0.68f)).padding(20.dp),
            ),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center,
    ) {
        DarkGlassPanelContent { content() }
    }
}

@Composable
private fun InfoPanelLogo(
    logoUrl: String,
    contentDescription: String,
    onError: () -> Unit,
) {
    var logoAspect by rememberLogoAspectRatio(logoUrl)
    AsyncImage(
        model = logoUrl,
        contentDescription = contentDescription,
        modifier = Modifier.balancedLogoSize(
            logoAspect,
            maxWidth = 560.dp,
            maxHeight = 120.dp,
            verticalAlignment = Alignment.Bottom,
        ),
        alignment = Alignment.CenterStart,
        contentScale = ContentScale.Fit,
        onSuccess = { logoAspect = it.painter.logoAspectRatioOrNull() },
        onError = { onError() },
    )
}

@Composable
private fun InfoPanelTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.displayLarge.copy(
            fontSize = NuvioTokens.Type.displayMd,
            lineHeight = NuvioTokens.LineHeight.displayMd,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = NuvioTokens.LetterSpacing.none,
        ),
        color = Color.White,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun TabletMovieInfoPanel(
    description: String? = null,
    title: String,
    logo: String?,
    modifier: Modifier = Modifier,
) {
    var logoLoadError by remember(logo) { mutableStateOf(false) }
    val logoUrl = titleLogoOrNull(logo?.takeIf { it.isNotBlank() })

    InfoPanelColumn(modifier) {
        if (logoUrl != null && !logoLoadError) {
            InfoPanelLogo(logoUrl, title) { logoLoadError = true }
        } else if (title.isNotBlank()) {
            InfoPanelTitle(title)
        } else {
            Text(
                text = stringResource(Res.string.streams_no_metadata),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 16.sp,
                    fontStyle = FontStyle.Italic,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        StreamSynopsis(description, heroStyle = true)
    }
}

@Composable
private fun TabletEpisodeInfoPanel(
    description: String? = null,
    logo: String?,
    seasonNumber: Int,
    episodeNumber: Int,
    episodeTitle: String?,
    showTitle: String,
    modifier: Modifier = Modifier,
) {
    var logoLoadError by remember(logo) { mutableStateOf(false) }
    val logoUrl = titleLogoOrNull(logo?.takeIf { it.isNotBlank() })

    InfoPanelColumn(modifier) {
        if (logoUrl != null && !logoLoadError) {
            InfoPanelLogo(logoUrl, showTitle) { logoLoadError = true }
        } else {
            InfoPanelTitle(showTitle)
        }

        Spacer(modifier = Modifier.height(NuvioTokens.Space.s20))
        StreamEpisodePill(seasonNumber = seasonNumber, episodeNumber = episodeNumber)
        Spacer(modifier = Modifier.height(NuvioTokens.Space.s16))
        // The panel is centred, so its height must not change between episodes or the logo and pill
        // would shift. Reserve room for the longest title (2 lines) and synopsis (4 lines + gap);
        // shorter text leaves the slack below it.
        val density = LocalDensity.current
        val reservedTextHeight = with(density) {
            (NuvioTokens.LineHeight.bodyLg * 2).toDp() + NuvioTokens.Space.s16 + (NuvioTokens.LineHeight.bodyMd * 4).toDp()
        }
        Column(modifier = Modifier.heightIn(min = reservedTextHeight)) {
            Text(
                text = localizedEpisodeTitle(episodeTitle, episodeNumber)
                    ?: episodeTitle?.takeIf { it.isNotBlank() }
                    ?: stringResource(Res.string.streams_episode_fallback_title),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = NuvioTokens.Type.bodyLg,
                    lineHeight = NuvioTokens.LineHeight.bodyLg,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = NuvioTokens.LetterSpacing.none,
                ),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            StreamSynopsis(description, heroStyle = true)
        }
    }
}

/** Same column cap as the details hero, so the synopsis wraps at the same width. */
private val InfoPanelMaxWidth = 760.dp

@Composable
internal fun StreamSynopsis(description: String?, heroStyle: Boolean = false) {
    val synopsis = description?.trim()?.takeIf { it.isNotEmpty() } ?: return
    if (heroStyle) {
        Text(
            text = synopsis,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = NuvioTokens.Type.bodyMd,
                lineHeight = NuvioTokens.LineHeight.bodyMd,
                letterSpacing = NuvioTokens.LetterSpacing.none,
                textAlign = TextAlign.Justify,
            ),
            color = MaterialTheme.colorScheme.onSurface,
            // Same cap as the details hero synopsis (action row edge).
            modifier = Modifier.padding(top = NuvioTokens.Space.s16).widthIn(max = 520.dp),
        )
        return
    }
    Text(
        text = synopsis,
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White.copy(alpha = 0.9f),
        textAlign = TextAlign.Center,
        maxLines = 5,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(top = 12.dp),
    )
}

@Composable
private fun ActiveScrapersStatusBlock(
    groups: List<AddonStreamGroup>,
    modifier: Modifier = Modifier,
) {
    val activeScrapers = remember(groups) {
        groups.filter { it.isLoading }.map { it.addonName }.distinct()
    }
    if (activeScrapers.isEmpty()) return
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = stringResource(Res.string.streams_active_scrapers),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .nuvioDesktopDragScroll(scrollState)
                .horizontalScroll(scrollState),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            activeScrapers.forEach { addonName ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .then(if (LocalStreamResultsGlass.current) Modifier.streamResultsSurface().streamResultsBorder(RoundedCornerShape(6.dp)) else Modifier.background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = addonName,
                        modifier = Modifier.shimmer(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
