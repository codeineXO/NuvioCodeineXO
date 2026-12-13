package com.nuvio.app.core.ui.jelly

import com.nuvio.app.core.ui.remoteNavigationTarget
import com.nuvio.app.core.ui.RemoteNavigationRole
import com.nuvio.app.isDesktop

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.constrainHeight
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nuvio.app.core.ui.FloatingNavigationItem
import com.nuvio.app.core.ui.FrostedGlassTokens
import com.nuvio.app.core.ui.LocalFrostedGlassEnabled
import com.nuvio.app.core.ui.accentBrush
import com.nuvio.app.core.ui.gradientMask
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.core.ui.themePalette
import com.nuvio.app.core.ui.visualNavIndex
import org.jetbrains.compose.resources.painterResource
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.unit.Constraints

private fun jellyTabLabelStyle(compactSize: Boolean, active: Boolean) = TextStyle(
    fontSize = if (compactSize) 12.sp else 13.sp,
    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
    textAlign = TextAlign.Center,
)

@Composable
internal fun jellyTabLabelHeight(items: List<FloatingNavigationItem>, compactSize: Boolean): Dp {
    val measurer = rememberTextMeasurer(cacheSize = items.size * 2)
    val normalStyle = jellyTabLabelStyle(compactSize, active = false)
    val boldStyle = jellyTabLabelStyle(compactSize, active = true)
    val height = items.maxOf { item ->
        maxOf(
            measurer.measure(item.label, normalStyle, maxLines = 1).size.height,
            measurer.measure(item.label, boldStyle, maxLines = 1).size.height,
        )
    }
    return with(LocalDensity.current) { height.toDp() }
}

@Composable
internal fun JellyTabRow(
    items: List<FloatingNavigationItem>,
    labelHeight: Dp,
    labelFraction: Float,
    motion: JellyMotion,
    active: Boolean,
    compactSize: Boolean,
    modifier: Modifier,
    horizontalLabels: Boolean = false,
    iconSize: Dp = if (compactSize) 24.dp else 28.dp,
) {
    val tokens = MaterialTheme.nuvio
    val palette = MaterialTheme.themePalette
    val color = if (horizontalLabels && active) tokens.colors.textPrimary else if (active) tokens.colors.accent else if (LocalFrostedGlassEnabled.current) FrostedGlassTokens.SecondaryContentColor else tokens.colors.textMuted
    val iconModifier = Modifier.size(if (horizontalLabels) iconSize - 10.dp else iconSize)
        .then(if (active && !horizontalLabels) Modifier.gradientMask(palette.accentBrush()) else Modifier)
    val iconTint = if (active) Color.White else color
    JellyCellRow(
        cells = motion.cells,
        modifier = modifier.padding(4.dp).clearAndSetSemantics {},
    ) {
        items.forEach { item ->
            Box(
                Modifier.fillMaxHeight().graphicsLayer {
                    val scale = if (active) motion.frame.contentScale else 1f
                    scaleX = scale
                    scaleY = scale
                },
                contentAlignment = Alignment.Center,
            ) {
                JellyTabContent(item.label, labelHeight, labelFraction, compactSize, horizontalLabels, iconSize, color, active, hasIcon = item.icon != null || item.drawable != null || item.iconContent != null || item.content != null) {
                    when {
                        item.iconContent != null -> item.iconContent.invoke(iconModifier, iconTint)
                        item.icon != null -> Icon(item.icon, null, iconModifier, tint = iconTint)
                        item.drawable != null -> Icon(painterResource(item.drawable), null, iconModifier, tint = iconTint)
                    }
                }
            }
        }
    }
}

@Composable
internal fun JellyTabTargets(
    items: List<FloatingNavigationItem>,
    labelHeight: Dp,
    labelFraction: Float,
    motion: JellyMotion,
    compactSize: Boolean,
    modifier: Modifier,
    horizontalLabels: Boolean = false,
    iconSize: Dp = if (compactSize) 24.dp else 28.dp,
    navigationRole: RemoteNavigationRole? = if (isDesktop) RemoteNavigationRole.TopBar else null,
    navigationEntry: Boolean = true,
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    JellyCellRow(motion.cells, modifier.padding(horizontal = 4.dp).selectableGroup()) {
        items.forEachIndexed { index, item ->
            val visualIndex = visualNavIndex(index, items.size, isRtl)
            val onClick = {
                motion.select(visualIndex)
                item.onClick()
            }
            Box(
                modifier = Modifier.fillMaxHeight()
                    .remoteNavigationTarget(role = navigationRole,
                        sidebarEntry = navigationEntry && item.selected).selectable(
                        selected = item.selected,
                        role = Role.Tab,
                        interactionSource = null,
                        indication = null,
                        onClick = onClick,
                    )
                    .clearAndSetSemantics {
                        role = Role.Tab
                        selected = item.selected
                        contentDescription = item.label
                        onClick { onClick(); true }
                    },
                contentAlignment = Alignment.Center,
            ) {
                if (item.content != null) {
                    Box(
                        modifier = Modifier.graphicsLayer {
                            val frame = motion.frame
                            val coverage = (1f - abs(frame.position - visualIndex)).coerceIn(0f, 1f)
                            val scale = 1f + (frame.contentScale - 1f) * coverage
                            scaleX = scale
                            scaleY = scale
                        },
                    ) {
                        JellyTabContent(item.label, labelHeight, labelFraction, compactSize, horizontalLabels, iconSize, Color.Transparent, false) {
                            item.content(onClick)
                        }
                    }
                }
            }
        }
    }
}

/** Cells at exact fractional positions from [cells], matching the pill math (unlike Row weights, which round per pixel). */
@Composable
private fun JellyCellRow(cells: JellyCells, modifier: Modifier, content: @Composable () -> Unit) {
    Layout(content, modifier) { measurables, constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val rtl = layoutDirection == LayoutDirection.Rtl
        val count = measurables.size
        val geometry = if (cells.count == count) cells else JellyCells(null, count)
        // Cells are in visual order; RTL lays logical items out from the right.
        val placed = measurables.mapIndexed { i, measurable ->
            val visual = if (rtl) count - 1 - i else i
            val cell = width * geometry.width(visual)
            val cellPx = cell.roundToInt()
            val x = width * geometry.start(visual) + (cell - cellPx) / 2f
            measurable.measure(Constraints.fixed(cellPx, height)) to x
        }
        layout(width, height) {
            placed.forEach { (placeable, x) ->
                val ix = floor(x).toInt()
                placeable.placeWithLayer(ix, 0) { translationX = x - ix }
            }
        }
    }
}

@Composable
private fun JellyTabContent(
    label: String,
    labelHeight: Dp,
    labelFraction: Float,
    compactSize: Boolean,
    horizontal: Boolean,
    iconSize: Dp,
    color: Color,
    active: Boolean,
    hasIcon: Boolean = true,
    icon: @Composable () -> Unit,
) {
    val labelStyle = if (horizontal) {
        MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium)
    } else {
        jellyTabLabelStyle(compactSize, active)
    }
    val iconContent: @Composable () -> Unit = {
        Box(
            Modifier.size(iconSize).graphicsLayer {
                if (!horizontal) translationY = 2.dp.toPx() * labelFraction
            },
            contentAlignment = Alignment.Center,
        ) { icon() }
    }
    val labelContent: @Composable () -> Unit = {
        Text(
            text = label,
            color = color,
            style = labelStyle,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.alpha(labelFraction)
                .then(
                    if (horizontal) {
                        Modifier
                    } else {
                        Modifier.fillMaxWidth()
                            .wrapContentHeight(Alignment.Top, unbounded = true)
                            .padding(horizontal = 4.dp)
                    },
                ),
        )
    }
    if (horizontal && !hasIcon) {
        // Text-only tab: the label alone, centred in its cell.
        Box(Modifier.padding(horizontal = 8.dp), contentAlignment = Alignment.Center) { labelContent() }
    } else if (horizontal) {
        Layout(
            modifier = Modifier.padding(horizontal = 8.dp).clipToBounds(),
            content = {
                iconContent()
                labelContent()
            },
        ) { measurables, constraints ->
            val iconPlaceable = measurables[0].measure(constraints.copy(minWidth = 0, minHeight = 0))
            val gap = 6.dp.roundToPx()
            // Measure the label at its natural width while the bar animates; constraining it to the
            // growing cell re-ellipsized the text every frame, which read as vibration.
            val labelMaxWidth = if (labelFraction >= 1f && constraints.hasBoundedWidth) {
                (constraints.maxWidth - iconPlaceable.width - gap).coerceAtLeast(0)
            } else {
                Constraints.Infinity
            }
            val labelPlaceable = measurables[1].measure(
                constraints.copy(minWidth = 0, minHeight = 0, maxWidth = labelMaxWidth),
            )
            val contentWidth = iconPlaceable.width + (labelPlaceable.width + gap) * labelFraction
            val width = if (constraints.hasBoundedWidth) constraints.maxWidth else ceil(contentWidth).toInt()
            val visibleContent = contentWidth.coerceAtMost(width.toFloat())
            val start = (width - visibleContent) / 2f
            val labelVisible = (visibleContent - iconPlaceable.width - gap).coerceAtLeast(0f)
            val height = maxOf(iconPlaceable.height, labelPlaceable.height)
            val rtl = layoutDirection == LayoutDirection.Rtl
            layout(width, constraints.constrainHeight(height)) {
                // Positions stay fractional (layer translation) so centering doesn't snap per pixel.
                fun Placeable.placeAt(x: Float, clipWidth: Float? = null) {
                    val mirrored = if (rtl) width - x - this.width else x
                    val ix = floor(mirrored).toInt()
                    placeWithLayer(ix, (height - this.height) / 2) {
                        translationX = mirrored - ix
                        if (clipWidth != null) {
                            clip = true
                            val w = clipWidth
                            shape = GenericShape { size, dir ->
                                val left = if (dir == LayoutDirection.Rtl) size.width - w else 0f
                                addRect(Rect(left, 0f, left + w, size.height))
                            }
                        }
                    }
                }
                iconPlaceable.placeAt(start)
                labelPlaceable.placeAt(start + iconPlaceable.width + gap, labelVisible)
            }
        }
    } else {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            iconContent()
            Box(Modifier.height(labelHeight * labelFraction).fillMaxWidth().clipToBounds()) {
                labelContent()
            }
        }
    }
}
