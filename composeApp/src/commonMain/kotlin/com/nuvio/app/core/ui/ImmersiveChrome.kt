package com.nuvio.app.core.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import kotlinx.coroutines.delay
import kotlin.time.TimeSource
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput

/**
 * App chrome (sidebar, top bar, page action pills) steps aside while a screen shows only its artwork:
 * the persistent hero's trailer fade-out and the details page's cinema mode.
 */
internal object ImmersiveChrome {
    private val owners = mutableStateListOf<Any>()

    val active: Boolean get() = owners.isNotEmpty()

    fun enter(owner: Any) {
        if (owner !in owners) owners += owner
    }

    fun exit(owner: Any) {
        owners.remove(owner)
    }
}

/** Hides app chrome while [active]; released when the caller leaves composition. */
@Composable
internal fun RequestImmersiveChrome(active: Boolean) {
    val owner = remember { Any() }
    DisposableEffect(active) {
        if (active) ImmersiveChrome.enter(owner)
        onDispose { ImmersiveChrome.exit(owner) }
    }
}

private const val ImmersiveChromeFadeMs = 600

private const val CursorIdleHideMs = 3_000L
private const val CursorTravelPx = 2f

/**
 * Hides the pointer over the whole window while chrome has stepped aside; apply once at the app root.
 * Moving the mouse shows it (without bringing the chrome back) until it rests for [CursorIdleHideMs],
 * like the player. Only real travel counts: desktop also sends synthetic moves under a still cursor.
 */
internal fun Modifier.immersiveChromeCursor(): Modifier = composed {
    val icon = LocalRemoteHiddenPointerIcon.current
    if (icon == null) return@composed this
    val active = ImmersiveChrome.active
    var revealed by remember { mutableStateOf(false) }
    val lastMove = remember { arrayOf(TimeSource.Monotonic.markNow()) }
    LaunchedEffect(active, revealed) {
        if (!active) {
            revealed = false
            return@LaunchedEffect
        }
        while (revealed) {
            val idle = lastMove[0].elapsedNow().inWholeMilliseconds
            if (idle >= CursorIdleHideMs) revealed = false else delay(CursorIdleHideMs - idle)
        }
    }
    val hidden = active && !revealed
    this
        .pointerInput(Unit) {
            awaitPointerEventScope {
                var last: Offset? = null
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val position = event.changes.firstOrNull()?.position ?: continue
                    val previous = last
                    last = position
                    if (event.type == PointerEventType.Move && previous != null &&
                        (position - previous).getDistance() >= CursorTravelPx && ImmersiveChrome.active
                    ) {
                        lastMove[0] = TimeSource.Monotonic.markNow()
                        revealed = true
                    }
                }
            }
        }
        // Stays attached so a still cursor updates as soon as the state changes.
        .pointerHoverIcon(if (hidden) icon else PointerIcon.Default, overrideDescendants = hidden)
}

/**
 * Wraps a piece of app chrome so it fades out while [ImmersiveChrome] is active. While hidden, a cover
 * keeps it from being hovered or clicked; the app-wide [UserActivity] listener still sees the click.
 */
@Composable
internal fun ImmersiveChromeHost(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val hidden = ImmersiveChrome.active
    val alpha by animateFloatAsState(
        targetValue = if (hidden) 0f else 1f,
        animationSpec = tween(ImmersiveChromeFadeMs, easing = FastOutSlowInEasing),
        label = "Immersive chrome alpha",
    )
    Box(modifier.graphicsLayer { this.alpha = alpha }) {
        content()
        if (hidden) {
            Box(
                Modifier.matchParentSize().pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) awaitPointerEvent().changes.forEach { it.consume() }
                    }
                },
            )
        }
    }
}
