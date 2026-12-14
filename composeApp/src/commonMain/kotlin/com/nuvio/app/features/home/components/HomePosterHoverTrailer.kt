package com.nuvio.app.features.home.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.nuvio.app.features.details.MetaDetailsRepository
import com.nuvio.app.features.details.MetaTrailer
import com.nuvio.app.features.details.components.HeroTrailerPlayerSurface
import com.nuvio.app.features.details.selectHeroTrailer
import com.nuvio.app.features.details.youtubePlaybackUrl
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.trailer.resolvePreferredTrailerPlaybackSource
import com.nuvio.app.features.trailer.TrailerPlaybackSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

private const val HoverTrailerFadeDurationMillis = 480

@Composable
internal fun HomePosterHoverTrailer(
    playbackSource: TrailerPlaybackSource?,
    soundEnabled: Boolean,
    startPositionSeconds: Int,
    modifier: Modifier = Modifier,
    onFinished: () -> Unit = {},
    onPlayingChange: (Boolean) -> Unit = {},
) {
    var trailerReady by remember(playbackSource?.videoUrl, playbackSource?.audioUrl) { mutableStateOf(false) }
    var trailerFinished by remember(playbackSource?.videoUrl, playbackSource?.audioUrl) { mutableStateOf(false) }
    var playerMounted by remember(playbackSource?.videoUrl, playbackSource?.audioUrl) {
        mutableStateOf(playbackSource != null)
    }
    val trailerAlpha by animateFloatAsState(
        targetValue = if (trailerReady && !trailerFinished) 1f else 0f,
        animationSpec = tween(durationMillis = HoverTrailerFadeDurationMillis),
        label = "poster_hover_trailer_alpha",
    )

    val playing = trailerReady && !trailerFinished && playbackSource != null
    val latestOnPlayingChange by rememberUpdatedState(onPlayingChange)
    LaunchedEffect(playing) { latestOnPlayingChange(playing) }
    DisposableEffect(Unit) { onDispose { latestOnPlayingChange(false) } }

    LaunchedEffect(trailerFinished, playbackSource) {
        if (trailerFinished && playbackSource != null) {
            delay(HoverTrailerFadeDurationMillis.toLong())
            playerMounted = false
            onFinished()
        }
    }

    playbackSource?.takeIf { playerMounted }?.let { source ->
        HeroTrailerPlayerSurface(
            sourceUrl = source.videoUrl,
            sourceAudioUrl = source.audioUrl,
            playWhenReady = !trailerFinished,
            muted = !soundEnabled,
            startPositionMillis = startPositionSeconds.toLong() * 1_000L,
            fillFrame = true,
            modifier = modifier.graphicsLayer { alpha = trailerAlpha },
            onReady = {
                if (!trailerFinished) {
                    trailerReady = true
                }
            },
            onEnded = {
                trailerReady = false
                trailerFinished = true
            },
            onError = {
                trailerReady = false
                trailerFinished = true
            },
        )
    }
}

/** Whether the item's metadata lists a playable trailer, without resolving its stream. */
internal suspend fun homePosterHasTrailer(item: MetaPreview): Boolean {
    val meta = MetaDetailsRepository.peek(type = item.type, id = item.id)
        ?: MetaDetailsRepository.fetch(type = item.type, id = item.id)
    return selectHeroTrailer(meta?.trailers.orEmpty()) != null
}

internal suspend fun resolveHomePosterHoverTrailerPlaybackSource(
    item: MetaPreview,
): TrailerPlaybackSource? {
    val meta = MetaDetailsRepository.peek(type = item.type, id = item.id)
        ?: MetaDetailsRepository.fetch(type = item.type, id = item.id)
    return resolveHeroTrailerPlaybackSource(meta?.trailers.orEmpty())
}

/** The playable stream for the best of [trailers], or null when none is playable. */
internal suspend fun resolveHeroTrailerPlaybackSource(trailers: List<MetaTrailer>): TrailerPlaybackSource? {
    val trailer = selectHeroTrailer(trailers) ?: return null
    return try {
        resolvePreferredTrailerPlaybackSource(trailer.youtubePlaybackUrl())
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Throwable) {
        null
    }
}
