package com.nuvio.app.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import kotlin.math.max

/** True on Home surfaces whose watched-titles setting is Dim; watched posters there are greyed out. */
val LocalDimWatchedPosters = compositionLocalOf { false }

private const val DimmedBrightness = 0.55f

/**
 * Greys out and darkens a watched poster, back to full colour while it is focused or hovered.
 * A no-op unless [watched] and [LocalDimWatchedPosters] are both set.
 */
fun Modifier.watchedPosterDim(watched: Boolean): Modifier = composed {
    if (!watched || !LocalDimWatchedPosters.current) return@composed Modifier
    var focused by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val restored by animateFloatAsState(
        targetValue = if (focused || hovered) 1f else 0f,
        animationSpec = tween(durationMillis = 180),
        label = "watchedPosterDim",
    )
    this
        .onFocusChanged { focused = it.hasFocus }
        .hoverable(interactionSource)
        .drawWithCache {
            if (restored >= 1f) return@drawWithCache onDrawWithContent { drawContent() }
            val brightness = DimmedBrightness + (1f - DimmedBrightness) * restored
            val matrix = ColorMatrix().apply { setToSaturation(restored) }
            matrix *= ColorMatrix().apply { setToScale(brightness, brightness, brightness, 1f) }
            val paint = Paint().apply { colorFilter = ColorFilter.colorMatrix(matrix) }
            // Glow and hover scale paint outside the bounds; keep them inside the layer.
            val bounds = size.toRect().inflate(max(size.width, size.height))
            onDrawWithContent {
                drawIntoCanvas { canvas ->
                    canvas.saveLayer(bounds, paint)
                    drawContent()
                    canvas.restore()
                }
            }
        }
}
