package com.nuvio.app.features.home.components

import com.nuvio.app.core.ui.rememberAnimatedArtworkAnimation
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.nuvio.app.core.ui.RemotePosterItem
import com.nuvio.app.features.home.stableKey
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.format.formatReleaseDateForDisplay
import com.nuvio.app.core.ui.NuvioAsyncImage as AsyncImage
import com.nuvio.app.core.ui.NuvioAsyncImage
import com.nuvio.app.core.ui.NuvioCardDepthSurface
import com.nuvio.app.core.ui.NuvioPosterWatchedOverlay
import com.nuvio.app.features.library.rememberIsInLibrary
import com.nuvio.app.core.ui.NuvioPosterRemoveButton
import com.nuvio.app.core.ui.posterRemoveHover
import com.nuvio.app.core.ui.trackPointerInside
import com.nuvio.app.core.ui.SkeletonPoster
import com.nuvio.app.core.ui.skeleton
import com.nuvio.app.core.ui.desktopPosterHoverScale
import com.nuvio.app.core.ui.nuvioCardDepth
import com.nuvio.app.core.ui.posterCardClickable
import com.nuvio.app.core.ui.posterGlow
import com.nuvio.app.core.ui.rememberPosterGlowState
import com.nuvio.app.core.ui.RemoteNavigationFocusDestination
import com.nuvio.app.core.ui.remoteNavigationFocusDestination
import com.nuvio.app.core.ui.rememberPosterCardStyleUiState
import com.nuvio.app.core.ui.watchedPosterDim
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.home.PosterShape
import com.nuvio.app.features.watching.application.WatchingState
import com.nuvio.app.isDesktop

internal fun posterGridColumnCountForWidth(screenWidth: Dp): Int =
    com.nuvio.app.core.ui.posterGridColumnCountForWidth(screenWidth)

@Composable
internal fun PosterGridRow(
    items: List<MetaPreview>,
    columns: Int,
    modifier: Modifier = Modifier,
    watchedKeys: Set<String> = emptySet(),
    fullyWatchedSeriesKeys: Set<String> = emptySet(),
    onPosterClick: ((MetaPreview) -> Unit)? = null,
    onPosterLongClick: ((MetaPreview) -> Unit)? = null,
    onPosterRemove: ((MetaPreview) -> Unit)? = null,
    firstPosterFocus: RemoteNavigationFocusDestination? = null,
    posterBackgroundColor: Color = MaterialTheme.colorScheme.surface,
    showWatchedMarker: Boolean = true,
    showLibraryMarker: Boolean = true,
) {
    val posterCardStyle = rememberPosterCardStyleUiState()

    Row(
        modifier = modifier.fillMaxWidth()
            .padding(horizontal = if (isDesktop && posterCardStyle.glowEnabled) 16.dp else 0.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        items.forEachIndexed { index, item ->
            RemotePosterItem(item.stableKey(), index) {
            PosterGridTile(
                item = item,
                cornerRadiusDp = posterCardStyle.cornerRadiusDp,
                hideLabels = posterCardStyle.hideLabelsEnabled,
                backgroundColor = posterBackgroundColor,
                modifier = Modifier.weight(1f).remoteNavigationFocusDestination(firstPosterFocus.takeIf { index == 0 }),
                isWatched = showWatchedMarker && WatchingState.isPosterWatched(
                    watchedKeys = watchedKeys,
                    item = item,
                    fullyWatchedSeriesKeys = fullyWatchedSeriesKeys,
                ),
                onClick = onPosterClick?.let { { it(item) } },
                onLongClick = onPosterLongClick?.let { { it(item) } },
                onRemove = onPosterRemove?.let { { it(item) } },
                showLibraryMarker = showLibraryMarker,
            )
            }
        }
        repeat(columns - items.size) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
internal fun PosterGridSkeletonRow(
    columns: Int,
    modifier: Modifier = Modifier,
) {
    val posterCardStyle = rememberPosterCardStyleUiState()

    Row(
        modifier = modifier.fillMaxWidth()
            .padding(horizontal = if (isDesktop && posterCardStyle.glowEnabled) 16.dp else 0.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(columns) {
            SkeletonPoster(
                modifier = Modifier.weight(1f),
                cornerRadius = posterCardStyle.cornerRadiusDp.dp,
                showLabels = !posterCardStyle.hideLabelsEnabled,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PosterGridTile(
    item: MetaPreview,
    cornerRadiusDp: Int,
    hideLabels: Boolean,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    isWatched: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onRemove: (() -> Unit)? = null,
    showLibraryMarker: Boolean = true,
) {
    val posterCardStyle = rememberPosterCardStyleUiState()
    val glowArtworkKey = "${item.poster}\n${item.rawPosterUrl}"
    val glow = if (isDesktop && posterCardStyle.glowEnabled && item.poster != null) {
        rememberPosterGlowState(glowArtworkKey)
    } else null
    val removeHover = remember { mutableStateOf(false) }
    HomePosterHoverPreview(
        item = item,
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = modifier.watchedPosterDim(isWatched),
    ) {
        Column(
            modifier = Modifier
                .desktopPosterHoverScale()
                .fillMaxWidth()
                .then(it),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(item.posterShape.posterGridAspectRatio())
                    .posterGlow(glow, glowArtworkKey, RoundedCornerShape(cornerRadiusDp.dp))
                    .clip(RoundedCornerShape(cornerRadiusDp.dp))
                    .background(backgroundColor)
                    // A title whose details are still loading (Library Watched placeholders).
                    .then(if (item.poster == null && item.name.isBlank()) Modifier.skeleton(RoundedCornerShape(cornerRadiusDp.dp)) else Modifier)
                    .nuvioCardDepth(
                        shape = RoundedCornerShape(cornerRadiusDp.dp),
                        surface = NuvioCardDepthSurface.Posters,
                    )
                    .posterCardClickable(
                        onClick = onClick,
                        onLongClick = onLongClick,
                        zoomImageUrl = item.poster,
                        zoomCornerRadius = cornerRadiusDp.dp,
                        hoverScaleEnabled = false,
                    )
                    .then(if (onRemove != null) Modifier.trackPointerInside(removeHover) else Modifier),
            ) {
                if (item.poster != null) {
                    val platformContext = coil3.compose.LocalPlatformContext.current
                    val hasFallback = !item.rawPosterUrl.isNullOrBlank() && item.rawPosterUrl != item.poster
                    val imageModel = remember(item.poster, item.rawPosterUrl, platformContext) {
                        if (hasFallback) {
                            coil3.request.ImageRequest.Builder(platformContext)
                                .data(item.poster)
                                .memoryCacheKeyExtras(
                                    mapOf(com.nuvio.app.core.poster.CustomPosterFallbackInterceptor.FALLBACK_URL_KEY to item.rawPosterUrl!!)
                                )
                                .build()
                        } else {
                            item.poster
                        }
                    }
                    if (isDesktop) {
                        NuvioAsyncImage(
                            model = imageModel,
                            contentDescription = item.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            desktopAnimation = rememberAnimatedArtworkAnimation(),
                            onSuccess = { result -> glow?.painter = result.painter },
                        )
                    } else {
                        AsyncImage(
                            model = imageModel,
                            contentDescription = item.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                    }
                }
                NuvioPosterWatchedOverlay(
                    isWatched = isWatched,
                    isInLibrary = showLibraryMarker && rememberIsInLibrary(item.id, item.type),
                )
                if (onRemove != null) {
                    NuvioPosterRemoveButton(
                        onRemove = onRemove,
                        visible = removeHover.posterRemoveHover(),
                        modifier = Modifier.align(Alignment.TopStart).padding(5.dp),
                    )
                }
            }
            if (!hideLabels) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                val detail = if (!posterCardStyle.hideYearEnabled) item.releaseInfo?.let { formatReleaseDateForDisplay(it) } else null
                if (detail != null) {
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

private fun PosterShape.posterGridAspectRatio(): Float =
    when (this) {
        PosterShape.Poster -> 0.68f
        PosterShape.Square -> 1f
        PosterShape.Landscape -> 1.78f
    }
