package com.nuvio.app.features.details.components

import com.nuvio.app.core.ui.balancedLogoSize
import com.nuvio.app.core.ui.logoAspectRatioOrNull
import com.nuvio.app.core.ui.rememberLogoAspectRatio

import androidx.compose.ui.draw.clipToBounds
import com.nuvio.app.core.ui.titleLogoOrNull
import com.nuvio.app.core.ui.TrailerVolumeControl
import com.nuvio.app.core.ui.remoteNavigationTarget

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import com.nuvio.app.core.ui.navigationGlassSource
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nuvio.app.core.build.AppFeaturePolicy
import com.nuvio.app.core.ui.NuvioAsyncImage as AsyncImage
import com.nuvio.app.core.ui.ArtworkRole
import com.nuvio.app.core.ui.rememberArtworkRequest
import com.nuvio.app.core.ui.NuvioTokens
import com.nuvio.app.core.ui.LocalDesktopSidebarContentInset
import com.nuvio.app.core.ui.DesktopBackdropVerticalBias
import com.nuvio.app.core.ui.StandardDesktopViewportAspectRatio
import com.nuvio.app.core.ui.desktopPageHorizontalPaddingForWidth
import com.nuvio.app.core.ui.desktopBackButtonSize
import com.nuvio.app.core.ui.desktopBackButtonStartPadding
import com.nuvio.app.core.ui.desktopWindowWidth
import com.nuvio.app.core.ui.desktopBackButtonTopPadding
import com.nuvio.app.core.ui.fullscreenActionHorizontalInsetForWidth
import com.nuvio.app.core.ui.expandingWideArtworkWidthDp
import com.nuvio.app.core.ui.WideDesktopViewportAspectRatio
import com.nuvio.app.features.details.MetaDetails
import com.nuvio.app.features.details.MetaExternalRating
import com.nuvio.app.features.details.MetaVideo
import com.nuvio.app.features.details.formatRuntimeFromMinutes
import com.nuvio.app.core.format.formatReleaseDateForDisplay
import nuvio.composeapp.generated.resources.streams_episode_badge
import kotlin.math.roundToInt
import com.nuvio.app.features.details.formatRuntimeForDisplay
import kotlinx.coroutines.launch
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.detail_logo_content_description
import nuvio.composeapp.generated.resources.hero_add_to_library
import nuvio.composeapp.generated.resources.hero_mark_unwatched
import nuvio.composeapp.generated.resources.media_movie
import nuvio.composeapp.generated.resources.media_series
import nuvio.composeapp.generated.resources.media_tv
import nuvio.composeapp.generated.resources.playback_unavailable
import nuvio.composeapp.generated.resources.random_episode_title
import nuvio.composeapp.generated.resources.shuffle_stop
import nuvio.composeapp.generated.resources.hero_mark_watched
import nuvio.composeapp.generated.resources.hero_remove_from_library
import nuvio.composeapp.generated.resources.rating_imdb
import nuvio.composeapp.generated.resources.source_imdb
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val EnhancedDetailArtworkScrimAlpha = 0.60f

// Lens pages push the stage back: artwork blurs to this radius and gains this much extra scrim.
private const val EnhancedLensBlurRadiusDp = 28f
private const val EnhancedLensExtraScrimAlpha = 0.18f

/**
 * The enhanced stage drawn from a carried hero's artwork while meta loads: same crop and flat scrim as
 * [DesktopDetailBackdrop] with removeSideFade, so the overlay is in place before anything else arrives.
 */
@Composable
internal fun EnhancedCarriedBackdrop(artwork: Painter, modifier: Modifier = Modifier) {
    Box(modifier.navigationGlassSource(zIndex = -1f).background(MaterialTheme.colorScheme.background)) {
        Image(
            painter = artwork,
            contentDescription = null,
            modifier = Modifier.fillMaxSize().navigationGlassSource(),
            alignment = BiasAlignment(0f, DesktopBackdropVerticalBias),
            contentScale = ContentScale.Crop,
        )
        Box(
            Modifier.fillMaxSize()
                .navigationGlassSource(zIndex = 0.5f)
                .background(Color.Black.copy(alpha = EnhancedDetailArtworkScrimAlpha)),
        )
    }
}

@Composable
internal fun EnhancedDetailPage(
    viewportHeight: Dp,
    hasEpisodes: Boolean,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().heightIn(min = viewportHeight),
        verticalArrangement = if (hasEpisodes) androidx.compose.foundation.layout.Arrangement.SpaceBetween
            else androidx.compose.foundation.layout.Arrangement.Top,
    ) { content() }
}

@Composable
fun DesktopDetailBackdrop(
    meta: MetaDetails,
    viewportHeight: Dp,
    heroTrailerSourceUrl: String?,
    heroTrailerSourceAudioUrl: String?,
    heroTrailerReady: Boolean,
    heroTrailerPlayWhenReady: Boolean,
    heroTrailerMuted: Boolean,
    heroGradientColor: Color? = null,
    blurBackdrop: Boolean = false,
    removeSideFade: Boolean = false,
    enableGlassSource: Boolean = true,
    onBackdropLoaded: (Painter) -> Unit = {},
    onHeroTrailerReady: () -> Unit,
    onHeroTrailerEnded: () -> Unit,
    onHeroTrailerError: () -> Unit,
    modifier: Modifier = Modifier,
    backdropPlaceholder: Painter? = null,
    highlightImageUrl: String? = null,
    lensDepth: () -> Float = { 0f },
    clearScrim: Boolean = false,
) {
    val colorScheme = MaterialTheme.colorScheme
    val sideGradientColor = heroGradientColor ?: colorScheme.background
    val opacity = NuvioTokens.Opacity
    val trailerAlpha by animateFloatAsState(
        targetValue = if (heroTrailerReady) 1f else 0f,
        animationSpec = tween(durationMillis = NuvioTokens.Motion.sheetEnterMillis),
        label = "desktop_detail_hero_trailer_alpha",
    )
    val gradientIntensity by animateFloatAsState(
        targetValue = if (heroTrailerReady) 0.3f else 1f,
        animationSpec = tween(durationMillis = NuvioTokens.Motion.sheetEnterMillis),
        label = "desktop_detail_hero_gradient_intensity",
    )
    // Enhanced flat scrim clears while the trailer is actually playing so the video reads clean.
    val enhancedScrimAlpha by animateFloatAsState(
        targetValue = if (clearScrim || (heroTrailerReady && heroTrailerPlayWhenReady)) 0f else 1f,
        animationSpec = tween(durationMillis = NuvioTokens.Motion.sheetEnterMillis),
        label = "desktop_detail_enhanced_scrim_alpha",
    )
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .navigationGlassSource(zIndex = -1f, enabled = enableGlassSource)
            .background(sideGradientColor),
    ) {
        val aspectRatio = maxWidth.value / viewportHeight.value
        val useWideArtworkFrame = aspectRatio > StandardDesktopViewportAspectRatio
        val cropSideBackdrop = aspectRatio > WideDesktopViewportAspectRatio
        val backdropWidth = if (useWideArtworkFrame) {
            expandingWideArtworkWidthDp(maxWidth.value, viewportHeight.value).dp
        } else {
            maxWidth
        }
        val backdropModifier = if (removeSideFade) {
            Modifier.fillMaxSize()
        } else {
            Modifier
                .align(Alignment.CenterEnd)
                .width(backdropWidth)
                .fillMaxHeight()
        }
        val artworkModifier = if (blurBackdrop) {
            backdropModifier.blur(30.dp)
        } else {
            // Read in the layer block so the depth animation only redraws, never recomposes.
            backdropModifier.graphicsLayer {
                val radius = lensDepth() * EnhancedLensBlurRadiusDp.dp.toPx()
                renderEffect = if (radius > 0.5f) BlurEffect(radius, radius, TileMode.Clamp) else null
            }
        }
        val bottomSpreadStrength = ((21f / 9f - aspectRatio) / (5f / 9f)).coerceIn(0f, 1f)
        val baseSideFade = Brush.horizontalGradient(
            colorStops = arrayOf(
                0.00f to sideGradientColor,
                0.12f to sideGradientColor.copy(alpha = 0.98f * gradientIntensity),
                0.34f to sideGradientColor.copy(alpha = opacity.overlayHeavy * gradientIntensity),
                0.62f to sideGradientColor.copy(alpha = opacity.overlayLight * gradientIntensity),
                0.86f to sideGradientColor.copy(alpha = opacity.subtle * gradientIntensity),
                1.00f to Color.Transparent,
            ),
        )
        val imageUrl = meta.background ?: meta.poster
        if (imageUrl != null || backdropPlaceholder != null) {
            DetailBackdropImage(
                model = rememberArtworkRequest(imageUrl, if (meta.background != null) ArtworkRole.Backdrop else ArtworkRole.Poster),
                contentDescription = meta.name,
                carriedArtwork = backdropPlaceholder,
                modifier = artworkModifier.navigationGlassSource(enabled = enableGlassSource),
                alignment = BiasAlignment(0f, DesktopBackdropVerticalBias),
                contentScale = if (removeSideFade) ContentScale.Crop else if (useWideArtworkFrame && !cropSideBackdrop) ContentScale.Fit else ContentScale.Crop,
                onSuccess = { state -> onBackdropLoaded(state.painter) },
            )
        } else {
            DesktopStripePlaceholder(modifier = backdropModifier)
        }

        if (heroTrailerSourceUrl != null) {
            HeroTrailerPlayerSurface(
                sourceUrl = heroTrailerSourceUrl,
                sourceAudioUrl = heroTrailerSourceAudioUrl,
                playWhenReady = heroTrailerPlayWhenReady,
                muted = heroTrailerMuted,
                fillFrame = true,
                // Between the backdrop (0) and the scrims (0.5) so glass controls sample the video.
                modifier = artworkModifier
                    .navigationGlassSource(zIndex = 0.25f, enabled = enableGlassSource)
                    .graphicsLayer { alpha = trailerAlpha },
                onReady = onHeroTrailerReady,
                onEnded = onHeroTrailerEnded,
                onError = onHeroTrailerError,
            )
        }

        // Enhanced: the highlighted episode's still takes over the stage while the rail has focus.
        HighlightBackdropStack(
            url = highlightImageUrl,
            modifier = artworkModifier.navigationGlassSource(zIndex = 0.3f, enabled = enableGlassSource),
        )

        if (removeSideFade) {
            Box(
                modifier = backdropModifier
                    .navigationGlassSource(zIndex = 0.5f, enabled = enableGlassSource)
                    // Flat scrim matching the stream selection backdrop so the hand-off reads as one surface.
                    .drawBehind {
                        drawRect(
                            Color.Black.copy(
                                alpha = (EnhancedDetailArtworkScrimAlpha * enhancedScrimAlpha + EnhancedLensExtraScrimAlpha * lensDepth())
                                    .coerceAtMost(1f),
                            ),
                        )
                    },
            )
        } else {
            Box(
                modifier = backdropModifier
                    .navigationGlassSource(zIndex = 0.5f, enabled = enableGlassSource)
                    .drawWithCache {
                        val bottomSpread = Brush.radialGradient(
                            colorStops = arrayOf(
                                0.00f to sideGradientColor.copy(alpha = 0.12f * gradientIntensity * bottomSpreadStrength),
                                0.55f to sideGradientColor.copy(alpha = 0.12f * gradientIntensity * bottomSpreadStrength),
                                1.00f to Color.Transparent,
                            ),
                            center = Offset(0f, size.height * 1.15f),
                            radius = size.width * 0.72f,
                        )
                        onDrawBehind {
                            drawRect(baseSideFade)
                            if (bottomSpreadStrength > 0f) drawRect(bottomSpread)
                        }
                    },
            )
        }
    }
}

@Composable
fun DesktopDetailHero(
    meta: MetaDetails,
    showOverallRatings: Boolean,
    isMdbListActive: Boolean,
    playButtonLabel: String,
    isPrimaryPlayEnabled: Boolean,
    isSaved: Boolean,
    isWatched: Boolean,
    onHeightChanged: (Int) -> Unit,
    heroTrailerSourceUrl: String?,
    heroTrailerReady: Boolean,
    heroTrailerMuted: Boolean,
    onHeroTrailerMuteToggle: () -> Unit,
    heroTrailerToggleAvailable: Boolean = false,
    heroTrailerAutoplay: Boolean = false,
    onHeroTrailerAutoplayChange: (Boolean) -> Unit = {},
    onPlayClick: () -> Unit,
    onPlayLongClick: (() -> Unit)?,
    onShuffleClick: (() -> Unit)?,
    shuffleEnabled: Boolean,
    onWatchedClick: () -> Unit,
    onSaveClick: () -> Unit,
    onSaveLongClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    isEnhanced: Boolean = false,
    onPlayDown: (suspend () -> Unit)? = null,
    logoPlaceholder: Painter? = null,
    playSubLabel: String? = null,
    playProgress: Float? = null,
    highlightedEpisode: MetaVideo? = null,
    highlightedEpisodeRating: Double? = null,
    onCinemaClick: (() -> Unit)? = null,
) {
    val colorScheme = MaterialTheme.colorScheme
    val space = NuvioTokens.Space
    var logoLoadError by remember(meta.id, meta.logo) { mutableStateOf(false) }
    val logoUrl = titleLogoOrNull(meta.logo?.takeIf { it.isNotBlank() })
    val logoPlaceholder = titleLogoOrNull(logoPlaceholder)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .then(if (compact) Modifier.wrapContentHeight() else Modifier.heightIn(min = 660.dp))
            .onSizeChanged { onHeightChanged(it.height) },
    ) {
        val actionHorizontalInset = fullscreenActionHorizontalInsetForWidth(maxWidth.value)
        val pageHorizontalPadding = desktopPageHorizontalPaddingForWidth(maxWidth.value)
        val heroAlignment = when {
            compact -> Alignment.TopStart
            isEnhanced -> Alignment.CenterStart
            else -> Alignment.BottomStart
        }

        Column(
            modifier = Modifier
                .align(heroAlignment)
                .widthIn(max = 760.dp)
                .then(if (isEnhanced && compact) Modifier.statusBarsPadding() else Modifier)
                .padding(
                    start = pageHorizontalPadding + LocalDesktopSidebarContentInset.current,
                    end = space.s32,
                    top = if (isEnhanced && compact) desktopBackButtonTopPadding + desktopBackButtonSize(desktopWindowWidth()) + space.s8 else 0.dp,
                    bottom = if (compact) space.s8 else space.s40,
                ),
        ) {
            // The series block alone sizes this box; an episode's info is drawn into the same space,
            // so hovering the rail never moves the actions below.
            val shownEpisode = highlightedEpisode.takeIf { isEnhanced }
            val seriesInfoAlpha by animateFloatAsState(
                targetValue = if (shownEpisode == null) 1f else 0f,
                animationSpec = tween(if (shownEpisode == null) 220 else 160),
                label = "desktop_detail_hero_series_alpha",
            )
            Box(modifier = if (isEnhanced) Modifier.heightIn(min = 220.dp) else Modifier) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .graphicsLayer { alpha = seriesInfoAlpha },
                ) {
                    run {
                        if (logoPlaceholder != null) {
                            Image(
                                painter = logoPlaceholder,
                                contentDescription = stringResource(Res.string.detail_logo_content_description, meta.name),
                                modifier = Modifier.balancedLogoSize(
                                    logoPlaceholder.logoAspectRatioOrNull(),
                                    maxWidth = 560.dp,
                                    maxHeight = 120.dp,
                                    verticalAlignment = Alignment.Bottom,
                                ),
                                alignment = Alignment.CenterStart,
                                contentScale = ContentScale.Fit,
                            )
                        } else if (logoUrl != null && !logoLoadError) {
                            var logoAspect by rememberLogoAspectRatio(logoUrl)
                            AsyncImage(
                                model = logoUrl,
                                contentDescription = stringResource(Res.string.detail_logo_content_description, meta.name),
                                modifier = Modifier.balancedLogoSize(
                                    logoAspect,
                                    maxWidth = 560.dp,
                                    maxHeight = 120.dp,
                                    verticalAlignment = Alignment.Bottom,
                                ),
                                alignment = Alignment.CenterStart,
                                contentScale = ContentScale.Fit,
                                onSuccess = { logoAspect = it.painter.logoAspectRatioOrNull() },
                                onError = { logoLoadError = true },
                            )
                        } else {
                            Text(
                                text = meta.name,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = NuvioTokens.Type.displayMd,
                                    lineHeight = NuvioTokens.LineHeight.displayMd,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = NuvioTokens.LetterSpacing.none,
                                ),
                                color = colorScheme.onBackground,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.height(if (compact) space.s12 else space.s20))
                        DesktopHeroMetaRow(
                            meta = meta,
                            showOverallRatings = showOverallRatings && !isMdbListActive && !isEnhanced,
                            externalRatings = emptyList(),
                            factsLine = isEnhanced,
                        )
                        if (!isEnhanced && isMdbListActive && meta.externalRatings.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(if (compact) space.s8 else space.s12))
                            DetailRatingsRow(
                                ratings = meta.externalRatings,
                                imdbId = meta.imdbId ?: meta.id,
                                modifier = Modifier.widthIn(max = 520.dp),
                            )
                        }
                        if (meta.genres.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(if (compact) space.s8 else space.s12))
                            Text(
                                text = meta.genres.take(4).joinToString(" \u2022 "),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = NuvioTokens.Type.bodyMd,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = NuvioTokens.LetterSpacing.none,
                                ),
                                color = if (isEnhanced) colorScheme.onSurface else colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        meta.description?.takeIf { it.isNotBlank() }?.let { synopsis ->
                            Spacer(modifier = Modifier.height(if (compact) space.s10 else space.s16))
                            ExpandableDescription(
                                text = synopsis,
                                collapsedMaxLines = if (compact) 3 else 4,
                                // Right edge matches the action row (Add to Library), shuffle or not.
                                modifier = Modifier.widthIn(max = 520.dp),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = if (isEnhanced) NuvioTokens.Type.bodyMd else NuvioTokens.Type.bodyLg,
                                    lineHeight = if (isEnhanced) NuvioTokens.LineHeight.bodyMd else NuvioTokens.LineHeight.bodyLg,
                                    letterSpacing = NuvioTokens.LetterSpacing.none,
                                    textAlign = TextAlign.Justify,
                                ),
                                color = colorScheme.onSurface,
                            )
                        }
                        if (isEnhanced) {
                            val stripExternal = if (isMdbListActive) meta.externalRatings else emptyList()
                            val stripImdb = meta.imdbRating
                                ?.takeIf { raw -> raw.toDoubleOrNull()?.let { it > 0.0 } == true }
                                ?.takeIf { showOverallRatings && !isMdbListActive }
                            if (stripExternal.isNotEmpty() || stripImdb != null) {
                                Spacer(modifier = Modifier.height(if (compact) space.s10 else space.s16))
                                HorizontalDivider(
                                    modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                                    thickness = NuvioTokens.Border.thin,
                                    color = colorScheme.onBackground.copy(alpha = 0.14f),
                                )
                                Spacer(modifier = Modifier.height(if (compact) space.s8 else space.s12))
                                DesktopHeroMetaRow(
                                    metaItems = emptyList(),
                                    ageRating = null,
                                    imdbRating = stripImdb,
                                    imdbId = meta.imdbId ?: meta.id,
                                    externalRatings = stripExternal,
                                    modifier = Modifier.widthIn(max = 520.dp),
                                )
                            }
                        }
                    }
                }
                if (isEnhanced) {
                    AnimatedContent(
                        targetState = shownEpisode,
                        contentKey = { it?.id },
                        transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
                        modifier = Modifier.matchParentSize(),
                        label = "desktop_detail_hero_focus",
                    ) { episode ->
                        if (episode != null) {
                            Column(
                                modifier = Modifier.fillMaxSize().clipToBounds(),
                                verticalArrangement = Arrangement.Bottom,
                            ) {
                                DesktopHeroEpisodeInfo(episode = episode, rating = highlightedEpisodeRating, compact = compact)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(if (compact) space.s16 else space.s28))
            val shuffleAction = onShuffleClick?.let { onClick ->
                DetailSecondaryAction(
                    label = stringResource(if (shuffleEnabled) Res.string.shuffle_stop else Res.string.random_episode_title),
                    icon = Icons.Default.Shuffle,
                    isActive = shuffleEnabled,
                    onClick = onClick,
                )
            }
            DetailActionButtons(
                onPlayDown = onPlayDown,
                modifier = Modifier.widthIn(max = 520.dp),
                playLabel = if (isPrimaryPlayEnabled) playButtonLabel else stringResource(Res.string.playback_unavailable),
                playEnabled = isPrimaryPlayEnabled,
                playSubLabel = playSubLabel,
                playProgress = playProgress,
                pinnedAction = shuffleAction?.takeIf { shuffleEnabled && !isEnhanced },
                style = if (isEnhanced) DetailActionStyle.Hero else DetailActionStyle.Default,
                secondaryActions = buildList {
                    if (!shuffleEnabled && !isEnhanced) shuffleAction?.let(::add)
                    add(DetailSecondaryAction(
                        label = if (isWatched) {
                            stringResource(Res.string.hero_mark_unwatched)
                        } else {
                            stringResource(Res.string.hero_mark_watched)
                        },
                        icon = if (isWatched) {
                            Icons.Default.CheckCircle
                        } else {
                            Icons.Default.CheckCircleOutline
                        },
                        isActive = isWatched,
                        onClick = onWatchedClick,
                    ))
                    add(DetailSecondaryAction(
                        label = if (isSaved) {
                            stringResource(Res.string.hero_remove_from_library)
                        } else {
                            stringResource(Res.string.hero_add_to_library)
                        },
                        icon = if (isSaved) {
                            Icons.Default.Bookmark
                        } else {
                            Icons.Default.BookmarkBorder
                        },
                        isActive = isSaved,
                        onClick = onSaveClick,
                        onLongClick = onSaveLongClick,
                    ))
                    // The enhanced hero keeps shuffle last, after watched and library.
                    if (isEnhanced) shuffleAction?.let(::add)
                },
                isTablet = true,
                onPlayClick = onPlayClick,
                onPlayLongClick = onPlayLongClick,
            )
        }

        val showTrailerControl = heroTrailerToggleAvailable || heroTrailerSourceUrl != null
        val cinemaClick = onCinemaClick.takeIf { isEnhanced }
        if (showTrailerControl || cinemaClick != null) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(
                        top = desktopBackButtonTopPadding,
                        end = desktopBackButtonStartPadding,
                    ),
                horizontalArrangement = Arrangement.spacedBy(space.s10),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                cinemaClick?.let { EnhancedCinemaButton(onClick = it) }
                if (showTrailerControl) {
                    TrailerVolumeControl(
                        muted = heroTrailerMuted,
                        onMutedChange = { if (it != heroTrailerMuted) onHeroTrailerMuteToggle() },
                        autoplayEnabled = heroTrailerAutoplay,
                        onAutoplayChange = onHeroTrailerAutoplayChange,
                        showMute = heroTrailerAutoplay && heroTrailerSourceUrl != null && heroTrailerReady,
                    )
                }
            }
        }

    }
}

/** Play plus save, sized for the enhanced lens page header. */
@Composable
internal fun EnhancedLensHeaderActions(
    playButtonLabel: String,
    isPrimaryPlayEnabled: Boolean,
    playSubLabel: String?,
    playProgress: Float?,
    isSaved: Boolean,
    onPlayClick: () -> Unit,
    onPlayLongClick: (() -> Unit)?,
    onSaveClick: () -> Unit,
    onSaveLongClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onPlayDown: (suspend () -> Unit)? = null,
) {
    DetailActionButtons(
        modifier = modifier,
        style = DetailActionStyle.HeroCompact,
        playLabel = if (isPrimaryPlayEnabled) playButtonLabel else stringResource(Res.string.playback_unavailable),
        playEnabled = isPrimaryPlayEnabled,
        playSubLabel = playSubLabel,
        playProgress = playProgress,
        secondaryActions = listOf(
            DetailSecondaryAction(
                label = stringResource(if (isSaved) Res.string.hero_remove_from_library else Res.string.hero_add_to_library),
                icon = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                isActive = isSaved,
                onClick = onSaveClick,
                onLongClick = onSaveLongClick,
            ),
        ),
        isTablet = true,
        onPlayClick = onPlayClick,
        onPlayLongClick = onPlayLongClick,
        onPlayDown = onPlayDown,
    )
}

/**
 * Episode stills stacked over the series backdrop. A new still fades in on top only once it has loaded,
 * while the previous one stays fully opaque underneath, so moving between episodes never lets the series
 * backdrop show through. Only leaving the rail (null url) fades the whole stack out.
 */
@Composable
private fun HighlightBackdropStack(url: String?, modifier: Modifier) {
    val layers = remember { mutableStateListOf<String>() }
    val stackAlpha = remember { Animatable(1f) }
    val fade = tween<Float>(durationMillis = NuvioTokens.Motion.sheetEnterMillis)
    LaunchedEffect(url) {
        if (url == null) {
            if (layers.isEmpty()) return@LaunchedEffect
            stackAlpha.animateTo(0f, fade)
            layers.clear()
            stackAlpha.snapTo(1f)
        } else {
            // Back on the rail mid fade-out: don't resurface stale stills under the new one.
            if (stackAlpha.value < 1f) layers.retainAll { it == url }
            layers.remove(url)
            layers.add(url)
            stackAlpha.animateTo(1f, fade)
        }
    }
    // Once a still covers the stage, the ones beneath it are hidden and can go.
    fun dropBelow(layerUrl: String) {
        val index = layers.indexOf(layerUrl)
        repeat(index.coerceAtLeast(0)) { layers.removeAt(0) }
    }
    Box(modifier.graphicsLayer { alpha = stackAlpha.value }) {
        layers.forEach { layerUrl ->
            key(layerUrl) {
                val layerAlpha = remember { Animatable(0f) }
                val scope = rememberCoroutineScope()
                AsyncImage(
                    model = rememberArtworkRequest(layerUrl, ArtworkRole.Backdrop),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().graphicsLayer { alpha = layerAlpha.value },
                    alignment = BiasAlignment(0f, DesktopBackdropVerticalBias),
                    contentScale = ContentScale.Crop,
                    onSuccess = {
                        scope.launch {
                            layerAlpha.animateTo(1f, fade)
                            dropBelow(layerUrl)
                        }
                    },
                    // No still for this episode: fall back to the series backdrop.
                    onError = { dropBelow(layerUrl) },
                )
            }
        }
    }
}

@Composable
private fun DesktopHeroEpisodeInfo(
    episode: MetaVideo,
    rating: Double?,
    compact: Boolean,
) {
    val colorScheme = MaterialTheme.colorScheme
    val space = NuvioTokens.Space
    val season = episode.season
    val number = episode.episode
    if (season != null && number != null) {
        Text(
            text = stringResource(Res.string.streams_episode_badge, season, number),
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = NuvioTokens.LetterSpacing.none,
            ),
            color = colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(space.s8))
    }
    Text(
        text = episode.title,
        style = MaterialTheme.typography.displayLarge.copy(
            fontSize = NuvioTokens.Type.displaySm,
            lineHeight = NuvioTokens.LineHeight.displaySm,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = NuvioTokens.LetterSpacing.none,
        ),
        color = colorScheme.onBackground,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
    val metaItems = listOfNotNull(
        episode.released?.takeIf { it.isNotBlank() }?.let(::formatReleaseDateForDisplay),
        episode.runtime?.takeIf { it > 0 }?.let(::formatRuntimeFromMinutes),
    )
    val ratingLabel = rating?.takeIf { it > 0.0 }?.let { ((it * 10).roundToInt() / 10.0).toString() }
    if (metaItems.isNotEmpty() || ratingLabel != null) {
        Spacer(modifier = Modifier.height(if (compact) space.s12 else space.s20))
        DesktopHeroMetaRow(
            metaItems = metaItems,
            ageRating = null,
            imdbRating = ratingLabel,
            imdbId = episode.imdbId,
        )
    }
    episode.overview?.takeIf { it.isNotBlank() }?.let { overview ->
        Spacer(modifier = Modifier.height(if (compact) space.s10 else space.s16))
        Text(
            text = overview,
            modifier = Modifier.widthIn(max = 520.dp),
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = NuvioTokens.Type.bodyMd,
                lineHeight = NuvioTokens.LineHeight.bodyMd,
                letterSpacing = NuvioTokens.LetterSpacing.none,
                textAlign = TextAlign.Justify,
            ),
            color = colorScheme.onSurface,
            maxLines = if (compact) 3 else 4,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DesktopHeroMetaRow(
    meta: MetaDetails,
    showOverallRatings: Boolean,
    externalRatings: List<MetaExternalRating>,
    factsLine: Boolean = false,
) {
    val isSeries = meta.type.trim().lowercase().let { it == "series" || it == "tv" }
    val typeLabel = when (meta.type.trim().lowercase()) {
        "movie" -> stringResource(Res.string.media_movie)
        "series" -> stringResource(Res.string.media_series)
        "tv" -> stringResource(Res.string.media_tv)
        else -> meta.type.replaceFirstChar(Char::uppercase)
    }
    val validImdbRating = meta.imdbRating
        ?.takeIf { raw -> raw.toDoubleOrNull()?.let { it > 0.0 } == true }
    val ratingMedia = remember(meta) { meta.ratingReference() }
    val ratingState by rememberRatingState(ratingMedia)
    if (factsLine) {
        // Year · seasons (series) or runtime (movies) · type, then the age-rating badge; genres get their own line.
        val facts = listOfNotNull(
            desktopYearRangeLabel(meta, isSeries),
            if (isSeries) desktopSeasonCountLabel(meta) else formatRuntimeForDisplay(meta.runtime),
            typeLabel.takeIf { it.isNotBlank() },
        ).joinToString(" • ")
        val contentColor = MaterialTheme.colorScheme.onBackground
        Row(
            modifier = Modifier.heightIn(min = metaBadgeHeight()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s10),
        ) {
            if (facts.isNotBlank()) {
                Text(
                    text = facts,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = NuvioTokens.Type.bodyLg,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = NuvioTokens.LetterSpacing.none,
                    ),
                    color = contentColor,
                    maxLines = 1,
                )
            }
            meta.ageRating?.trim()?.takeIf { it.isNotBlank() }?.let {
                DetailHeroMetaBadge(text = it, contentColor = contentColor)
            }
            if (ratingState.isAvailable) {
                DetailRating(media = ratingMedia, title = meta.name, state = ratingState)
            }
        }
        return
    }
    val metaItems = buildList {
        desktopYearLabel(meta)?.let(::add)
        desktopSeasonCountLabel(meta)?.let(::add)
        formatRuntimeForDisplay(meta.runtime)?.let(::add)
    }
    DesktopHeroMetaRow(
        metaItems = metaItems,
        ageRating = meta.ageRating,
        imdbRating = validImdbRating.takeIf { showOverallRatings },
        imdbId = meta.imdbId ?: meta.id,
        externalRatings = externalRatings,
        trailingContent = {
            if (ratingState.isAvailable) {
                DetailRating(
                    media = ratingMedia,
                    title = meta.name,
                    state = ratingState,
                )
            }
        },
    )
}

@Composable
internal fun DesktopHeroMetaRow(
    metaItems: List<String>,
    ageRating: String?,
    imdbRating: String?,
    imdbId: String? = null,
    modifier: Modifier = Modifier,
    externalRatings: List<MetaExternalRating> = emptyList(),
    trailingContent: @Composable () -> Unit = {},
) {
    val colorScheme = MaterialTheme.colorScheme
    val space = NuvioTokens.Space
    val opacity = NuvioTokens.Opacity
    val ratings: @Composable () -> Unit = {
        if (externalRatings.isNotEmpty()) {
            DetailRatingsRow(ratings = externalRatings, imdbId = imdbId)
        } else if (imdbRating != null) {
            val imdbTextStyle = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.sp,
            )
            ClickableRatingBadge(url = formatImdbTitleUrl(imdbId)) {
                ImdbRatingSourceLabel(
                    storeTextStyle = imdbTextStyle,
                    storeTextColor = ImdbYellow,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = imdbRating,
                    style = imdbTextStyle,
                    color = ImdbYellow,
                )
            }
        }
    }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(space.s16),
    ) {
        metaItems.forEach { item ->
            Text(
                text = item,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = NuvioTokens.Type.bodyLg,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = NuvioTokens.LetterSpacing.none,
                ),
                color = colorScheme.onBackground,
                maxLines = 1,
            )
        }
        ageRating?.takeIf { it.isNotBlank() }?.let { rating ->
            Box(
                modifier = Modifier
                    .border(
                        NuvioTokens.Border.thin,
                        colorScheme.onBackground.copy(alpha = opacity.overlayLight),
                        RoundedCornerShape(NuvioTokens.Radius.sm),
                    )
                    .padding(horizontal = space.s8, vertical = space.s2),
            ) {
                Text(
                    text = rating,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = NuvioTokens.Type.bodySm,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = NuvioTokens.LetterSpacing.none,
                    ),
                    color = colorScheme.onSurfaceVariant,
                )
            }
        }
        ratings()
        trailingContent()
    }
}
