package com.nuvio.app.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.isSpecified
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** Logo area as a multiple of slotHeight², so wide and stacked logos carry similar visual weight. */
private const val LogoTargetAreaRatio = 2.2f
private const val LogoMinHeightFraction = 0.45f

/** Width / height of a loaded logo, or null while unknown. */
fun Painter.logoAspectRatioOrNull(): Float? {
    val size = intrinsicSize
    return if (size.isSpecified && size.width > 0f && size.height > 0f) size.width / size.height else null
}

private const val LogoAspectCacheSize = 512

/** Aspect ratios of logos seen this session, so a revisited logo is sized on its first frame. Main thread only. */
private val logoAspectCache = LinkedHashMap<Any, Float>()

private class CachedLogoAspect(
    private val key: Any?,
    private val state: MutableState<Float?>,
) : MutableState<Float?> by state {
    override var value: Float?
        get() = state.value
        set(value) {
            state.value = value
            if (key == null || value == null) return
            logoAspectCache.remove(key)
            logoAspectCache[key] = value
            if (logoAspectCache.size > LogoAspectCacheSize) logoAspectCache.remove(logoAspectCache.keys.first())
        }
}

/**
 * Holds the loaded logo's aspect ratio; feed it from AsyncImage's onSuccess. Keyed by the logo URL and
 * seeded from logos already seen, so carousels don't resize a logo after it appears.
 */
@Composable
fun rememberLogoAspectRatio(key: Any?): MutableState<Float?> = remember(key) {
    CachedLogoAspect(key, mutableStateOf(key?.let { logoAspectCache[it] }))
}

/**
 * Size, in px, for a title logo of [aspectRatio] inside a [maxWidth] × [maxHeight] slot. Every logo aims
 * for the same area, so wide logos come out shorter and stacked ones narrower, clamped to the slot.
 */
internal fun balancedLogoSize(aspectRatio: Float?, maxWidth: Float, maxHeight: Float): Pair<Float, Float> {
    if (aspectRatio == null || aspectRatio <= 0f) return maxWidth to maxHeight
    var height = sqrt(maxHeight * maxHeight * LogoTargetAreaRatio / aspectRatio)
        .coerceIn(maxHeight * LogoMinHeightFraction, maxHeight)
    var width = height * aspectRatio
    if (width > maxWidth) {
        width = maxWidth
        height = width / aspectRatio
    }
    return width to height
}

/**
 * Sizes a title logo (drawn with ContentScale.Fit) by [aspectRatio] instead of filling its slot.
 * The slot is the incoming constraints narrowed by [widthFraction], [maxWidth], [maxHeight] and
 * [slotAspectRatio] (width / height). The element keeps the slot's full height so nothing around it
 * shifts once the logo loads, takes the logo's width, and places the logo by [verticalAlignment].
 * Until [aspectRatio] is known the logo is measured at slot size but kept invisible.
 */
fun Modifier.balancedLogoSize(
    aspectRatio: Float?,
    maxWidth: Dp = Dp.Unspecified,
    maxHeight: Dp = Dp.Unspecified,
    widthFraction: Float = 1f,
    slotAspectRatio: Float? = null,
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
): Modifier = layout { measurable, constraints ->
    var slotW = if (constraints.hasBoundedWidth) constraints.maxWidth * widthFraction else Float.POSITIVE_INFINITY
    if (maxWidth.isSpecified) slotW = min(slotW, maxWidth.toPx())
    var slotH = if (constraints.hasBoundedHeight) constraints.maxHeight.toFloat() else Float.POSITIVE_INFINITY
    if (maxHeight.isSpecified) slotH = min(slotH, maxHeight.toPx())
    if (slotAspectRatio != null && slotW.isFinite()) slotH = min(slotH, slotW / slotAspectRatio)
    if (!slotW.isFinite() || !slotH.isFinite() || slotW < 1f || slotH < 1f) {
        val placeable = measurable.measure(constraints)
        return@layout layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }
    val (w, h) = balancedLogoSize(aspectRatio, slotW, slotH)
    val placeable = measurable.measure(
        Constraints.fixed(w.roundToInt().coerceAtLeast(1), h.roundToInt().coerceAtLeast(1)),
    )
    val height = slotH.roundToInt().coerceAtLeast(placeable.height)
    layout(placeable.width, height) {
        val y = verticalAlignment.align(placeable.height, height)
        // Hidden until the logo's shape is known, so it never shows at slot size and then shrinks.
        if (aspectRatio == null) placeable.placeWithLayer(0, y) { alpha = 0f } else placeable.place(0, y)
    }
}
