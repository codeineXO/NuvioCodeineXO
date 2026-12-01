package com.nuvio.app.features.streams

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.LayoutModifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nuvio.app.core.ui.AppOverlayInput
import com.nuvio.app.core.ui.DarkGlassPanelContent
import com.nuvio.app.core.ui.LocalDarkGlassSurfacePresent
import com.nuvio.app.core.ui.NuvioDesktopVerticalScrollbar
import com.nuvio.app.core.ui.PlatformBackHandler
import com.nuvio.app.core.ui.excludeFromRemoteNavigation
import com.nuvio.app.core.ui.navigationGlass
import com.nuvio.app.core.ui.navigationGlassFeedback
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.core.ui.nuvioDesktopDragScroll
import com.nuvio.app.features.details.MetaVideo
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.streams_episode_badge
import nuvio.composeapp.generated.resources.streams_episode_next
import nuvio.composeapp.generated.resources.streams_episode_previous
import org.jetbrains.compose.resources.stringResource

internal val LocalStreamEpisodeStepper = staticCompositionLocalOf<StreamEpisodeStepper?> { null }

private val PillHeight = 44.dp
private val MenuWidth = 148.dp
private val MenuMaxHeight = 360.dp
private val MenuItemHeight = 40.dp

/**
 * `‹ S1 E4 ›` on the current surface style (frosted, dark or flat). The arrows step episodes; the
 * centre opens a list of every episode. A missing side is dimmed and inert.
 */
@Composable
internal fun StreamEpisodePill(
    seasonNumber: Int,
    episodeNumber: Int,
    modifier: Modifier = Modifier,
) {
    val stepper = LocalStreamEpisodeStepper.current
    // The pill sits on artwork, not inside a dark panel, so Dark Glass must paint its own fill.
    DarkGlassPanelContent(enabled = false) {
        Row(
            modifier = modifier
                .height(PillHeight)
                .navigationGlass(shape = CircleShape, backgroundOnly = true),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EpisodeStepArrow(
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                label = stringResource(Res.string.streams_episode_previous),
                target = stepper?.previous,
                onSelect = stepper?.onSelect,
            )
            EpisodeListButton(
                seasonNumber = seasonNumber,
                episodeNumber = episodeNumber,
                episodes = stepper?.episodes.orEmpty(),
                onSelect = stepper?.onSelect,
            )
            EpisodeStepArrow(
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                label = stringResource(Res.string.streams_episode_next),
                target = stepper?.next,
                onSelect = stepper?.onSelect,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EpisodeStepArrow(
    icon: ImageVector,
    label: String,
    target: MetaVideo?,
    onSelect: ((MetaVideo) -> Unit)?,
) {
    val enabled = target != null && onSelect != null
    val interactionSource = remember { MutableInteractionSource() }
    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = { PlainTooltip { Text(label) } },
        state = rememberTooltipState(),
        focusable = false,
        enableUserInput = enabled,
    ) {
        Box(
            modifier = Modifier
                .size(PillHeight)
                .clip(CircleShape)
                .excludeFromRemoteNavigation()
                .then(if (enabled) Modifier.navigationGlassFeedback(interactionSource, CircleShape) else Modifier)
                .clickable(interactionSource = interactionSource, indication = null, enabled = enabled) {
                    if (target != null) onSelect?.invoke(target)
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.nuvio.colors.textPrimary.copy(alpha = if (enabled) 0.95f else 0.3f),
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

@Composable
private fun EpisodeListButton(
    seasonNumber: Int,
    episodeNumber: Int,
    episodes: List<MetaVideo>,
    onSelect: ((MetaVideo) -> Unit)?,
) {
    val tokens = MaterialTheme.nuvio
    val enabled = episodes.isNotEmpty() && onSelect != null
    var expanded by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    PlatformBackHandler(enabled = expanded, onBack = { expanded = false })

    Box {
        Row(
            modifier = Modifier
                .height(PillHeight)
                .clip(CircleShape)
                .excludeFromRemoteNavigation()
                .then(if (enabled) Modifier.navigationGlassFeedback(interactionSource, CircleShape) else Modifier)
                .clickable(interactionSource = interactionSource, indication = null, enabled = enabled) {
                    expanded = true
                }
                .padding(start = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = stringResource(Res.string.streams_episode_badge, seasonNumber, episodeNumber),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = tokens.colors.textMuted.copy(alpha = if (enabled) 1f else 0.4f),
                modifier = Modifier.size(18.dp),
            )
        }

        EpisodeListMenu(
            expanded = expanded,
            episodes = episodes,
            seasonNumber = seasonNumber,
            episodeNumber = episodeNumber,
            onDismiss = { expanded = false },
            onSelect = { video ->
                expanded = false
                if ((video.season ?: 1) != seasonNumber || video.episode != episodeNumber) onSelect?.invoke(video)
            },
        )
    }
}

@Composable
private fun EpisodeListMenu(
    expanded: Boolean,
    episodes: List<MetaVideo>,
    seasonNumber: Int,
    episodeNumber: Int,
    onDismiss: () -> Unit,
    onSelect: (MetaVideo) -> Unit,
) {
    val tokens = MaterialTheme.nuvio
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val currentIndex = episodes.indexOfFirst { (it.season ?: 1) == seasonNumber && it.episode == episodeNumber }

    LaunchedEffect(expanded, currentIndex) {
        if (!expanded || currentIndex < 0) return@LaunchedEffect
        // Wait for the menu's first layout so maxValue is known, then centre the current episode.
        withFrameNanos { }
        withFrameNanos { }
        val itemPx = with(density) { MenuItemHeight.roundToPx() }
        val viewportPx = with(density) { MenuMaxHeight.roundToPx() }
        scrollState.scrollTo((currentIndex * itemPx - (viewportPx - itemPx) / 2).coerceIn(0, scrollState.maxValue))
    }

    // A popup floats above its host, so it paints its own fill rather than inheriting transparency.
    CompositionLocalProvider(LocalDarkGlassSurfacePresent provides false) {
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismiss,
            modifier = Modifier.navigationGlass(
                shape = tokens.shapes.compactCard,
                panel = true,
                backgroundOnly = true,
                popover = true,
            ),
            containerColor = Color.Transparent,
            shape = tokens.shapes.compactCard,
            tonalElevation = tokens.elevation.flat,
            shadowElevation = tokens.elevation.flat,
            border = BorderStroke(tokens.borders.thin, tokens.colors.borderDefault),
        ) {
            AppOverlayInput {
                Box(
                    Modifier
                        .then(EpisodeMenuViewport)
                        .width(MenuWidth)
                        .heightIn(max = MenuMaxHeight)
                        .onPreviewKeyEvent {
                            if ((it.key == Key.Escape || it.key == Key.Back) && it.type == KeyEventType.KeyDown) {
                                onDismiss()
                                true
                            } else false
                        },
                ) {
                    Column(
                        Modifier
                            .verticalScroll(scrollState)
                            .nuvioDesktopDragScroll(scrollState, Orientation.Vertical)
                            .padding(start = 6.dp, end = 14.dp),
                    ) {
                        episodes.forEach { video ->
                            val season = video.season ?: 1
                            val episode = video.episode ?: return@forEach
                            EpisodeMenuItem(
                                label = stringResource(Res.string.streams_episode_badge, season, episode),
                                selected = season == seasonNumber && episode == episodeNumber,
                                onClick = { onSelect(video) },
                            )
                        }
                    }
                    if (scrollState.maxValue > 0) {
                        Box(Modifier.matchParentSize()) {
                            NuvioDesktopVerticalScrollbar(
                                scrollState,
                                Modifier.align(Alignment.CenterEnd).fillMaxHeight().padding(vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EpisodeMenuItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val tokens = MaterialTheme.nuvio
    val shape = tokens.shapes.compactCard
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(MenuItemHeight)
            .clip(shape)
            .background(if (selected) tokens.colors.accent.copy(alpha = tokens.opacity.selected) else Color.Transparent)
            .navigationGlassFeedback(interactionSource, shape)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (selected) tokens.colors.accent else tokens.colors.textPrimary,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
        )
    }
}

/** Menu intrinsics describe the viewport, never the full height of the scrollable list. */
private object EpisodeMenuViewport : LayoutModifier {
    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) { placeable.placeRelative(0, 0) }
    }

    override fun IntrinsicMeasureScope.minIntrinsicWidth(measurable: IntrinsicMeasurable, height: Int) = MenuWidth.roundToPx()
    override fun IntrinsicMeasureScope.maxIntrinsicWidth(measurable: IntrinsicMeasurable, height: Int) = MenuWidth.roundToPx()
    override fun IntrinsicMeasureScope.minIntrinsicHeight(measurable: IntrinsicMeasurable, width: Int) = MenuMaxHeight.roundToPx()
    override fun IntrinsicMeasureScope.maxIntrinsicHeight(measurable: IntrinsicMeasurable, width: Int) = MenuMaxHeight.roundToPx()
}
