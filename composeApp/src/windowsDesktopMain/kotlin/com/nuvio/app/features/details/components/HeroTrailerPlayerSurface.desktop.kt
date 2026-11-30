package com.nuvio.app.features.details.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.nuvio.app.core.ui.rememberPosterCardStyleUiState
import com.nuvio.app.features.trailer.desktop.NativeMpvSurfacePlayer
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.collectLatest

@Composable
actual fun HeroTrailerPlayerSurface(
    sourceUrl: String,
    sourceAudioUrl: String?,
    playWhenReady: Boolean,
    muted: Boolean,
    startPositionMillis: Long,
    fillFrame: Boolean,
    modifier: Modifier,
    onReady: () -> Unit,
    onEnded: () -> Unit,
    onError: () -> Unit,
) {
    key(sourceUrl, sourceAudioUrl, startPositionMillis) {
        WindowsMpvTrailerPlayerSession(
            sourceUrl = sourceUrl,
            sourceAudioUrl = sourceAudioUrl,
            playWhenReady = playWhenReady,
            muted = muted,
            startPositionMillis = startPositionMillis,
            fillFrame = fillFrame,
            modifier = modifier,
            onReady = onReady,
            onEnded = onEnded,
            onError = onError,
        )
    }
}

@Composable
private fun WindowsMpvTrailerPlayerSession(
    sourceUrl: String,
    sourceAudioUrl: String?,
    playWhenReady: Boolean,
    muted: Boolean,
    startPositionMillis: Long,
    fillFrame: Boolean,
    modifier: Modifier,
    onReady: () -> Unit,
    onEnded: () -> Unit,
    onError: () -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    val volume = rememberPosterCardStyleUiState().trailerVolume
    val latestOnReady = rememberUpdatedState(onReady)
    val latestOnEnded = rememberUpdatedState(onEnded)
    val latestOnError = rememberUpdatedState(onError)

    val player = remember(sourceUrl, sourceAudioUrl, startPositionMillis, fillFrame) {
        NativeMpvSurfacePlayer(
            videoUrl = sourceUrl,
            audioUrl = sourceAudioUrl,
            startPositionMillis = startPositionMillis,
            playWhenReady = playWhenReady,
            initialMuted = muted,
            initialVolume = volume,
            fillFrame = fillFrame,
            scope = coroutineScope,
            onReady = { latestOnReady.value() },
            onEnded = { latestOnEnded.value() },
            onError = { latestOnError.value() },
        )
    }

    DisposableEffect(player) {
        onDispose {
            player.dispose()
        }
    }

    LaunchedEffect(player, playWhenReady) {
        player.setPaused(!playWhenReady)
    }

    LaunchedEffect(player, muted) {
        player.setMuted(muted)
    }

    LaunchedEffect(player, volume) {
        player.setVolume(volume)
    }

    val surfaceAlpha by animateFloatAsState(
        targetValue = if (playWhenReady) 1f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "hero_surface_alpha",
    )

    // The first measured crop snaps in (it lands before the first frame shows); later refinements animate.
    val contentBoundsAnim = remember(player) { Animatable(player.contentBounds.value, Rect.VectorConverter) }
    LaunchedEffect(player) {
        snapshotFlow { player.contentBounds.value }.collectLatest { target ->
            if (player.currentFrame == null || target == player.initialContentBounds) {
                contentBoundsAnim.snapTo(target)
            } else {
                contentBoundsAnim.animateTo(target, tween(durationMillis = 400))
            }
        }
    }
    val contentBounds = contentBoundsAnim.value

    BoxWithConstraints(modifier = modifier.clipToBounds()) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx().roundToInt() }
        val heightPx = with(density) { maxHeight.toPx().roundToInt() }

        LaunchedEffect(player, widthPx, heightPx) {
            if (widthPx > 0 && heightPx > 0) {
                player.setSize(widthPx, heightPx)
            }
        }

        Canvas(
            modifier = Modifier.fillMaxSize(),
        ) {
            // Reading the tick redraws this canvas whenever the player publishes a new frame.
            player.frameTick.intValue
            val frame = player.currentFrame
            if (frame != null && surfaceAlpha > 0.001f && size.width > 0f && size.height > 0f) {
                // Center-crop the picture area (black bars removed) so it covers the whole surface.
                var srcLeft = contentBounds.left * frame.width
                var srcTop = contentBounds.top * frame.height
                var srcWidth = contentBounds.width * frame.width
                var srcHeight = contentBounds.height * frame.height
                if (fillFrame && srcWidth > 0f && srcHeight > 0f) {
                    val targetAspect = size.width / size.height
                    if (srcWidth / srcHeight > targetAspect) {
                        val cropped = srcHeight * targetAspect
                        srcLeft += (srcWidth - cropped) / 2f
                        srcWidth = cropped
                    } else {
                        val cropped = srcWidth / targetAspect
                        srcTop += (srcHeight - cropped) / 2f
                        srcHeight = cropped
                    }
                }
                drawImage(
                    image = frame,
                    srcOffset = IntOffset(srcLeft.roundToInt(), srcTop.roundToInt()),
                    srcSize = IntSize(
                        srcWidth.roundToInt().coerceIn(1, frame.width - srcLeft.roundToInt()),
                        srcHeight.roundToInt().coerceIn(1, frame.height - srcTop.roundToInt()),
                    ),
                    dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                    alpha = surfaceAlpha,
                    filterQuality = FilterQuality.High,
                )
            }
        }
    }
}
