package com.nuvio.app.core.ui.jelly

import kotlin.math.floor

/**
 * Horizontal cell geometry of a jelly bar, as fractions of its inner width. Cells are equal unless
 * [weights] (one positive value per cell, in visual order) give them proportional widths.
 * Fractional positions between two cells interpolate their centres and widths, so the pill
 * stretches between differently sized tabs.
 */
internal class JellyCells(val weights: List<Float>?, val count: Int) {
    private val edges = FloatArray(count + 1)

    init {
        val resolved = weights?.takeIf { it.size == count && it.all { w -> w > 0f } } ?: List(count) { 1f }
        val total = resolved.sum()
        var sum = 0f
        resolved.forEachIndexed { index, weight ->
            edges[index] = if (total > 0f) sum / total else 0f
            sum += weight
        }
        edges[count] = 1f
    }

    fun start(index: Int): Float = edges[index]
    fun width(index: Int): Float = edges[index + 1] - edges[index]
    private fun center(index: Int): Float = (edges[index] + edges[index + 1]) / 2

    /** Piecewise linear; past either end it continues the end segment, as spring overshoot needs. */
    private inline fun interpolate(position: Float, value: (Int) -> Float): Float {
        if (count <= 0) return 0f
        if (count == 1) return value(0)
        val index = floor(position).toInt().coerceIn(0, count - 2)
        return value(index) + (value(index + 1) - value(index)) * (position - index)
    }

    fun centerAt(position: Float): Float = interpolate(position, ::center)
    fun widthAt(position: Float): Float = interpolate(position, ::width)

    /** Cell under [fraction] of the inner width. */
    fun indexAt(fraction: Float): Int =
        (0 until count).firstOrNull { fraction < edges[it + 1] } ?: (count - 1).coerceAtLeast(0)

    /** Inverse of [centerAt]: the position whose centre lies at [fraction]. */
    fun positionAt(fraction: Float): Float {
        if (count <= 1 || fraction <= center(0)) return 0f
        for (index in 0 until count - 1) {
            val from = center(index)
            val to = center(index + 1)
            if (fraction <= to) return index + (fraction - from) / (to - from)
        }
        return (count - 1).toFloat()
    }
}
