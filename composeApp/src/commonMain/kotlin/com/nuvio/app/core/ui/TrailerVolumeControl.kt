package com.nuvio.app.core.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.compose_player_volume
import nuvio.composeapp.generated.resources.player_shortcut_mute
import org.jetbrains.compose.resources.stringResource

private val TrailerVolumeSliderWidth = 92.dp
private val TrailerVolumeTrackHeight = 4.dp
private val TrailerVolumeThumbSize = 12.dp
private const val TrailerVolumeExpandMillis = 180
private const val TrailerVolumeRestoreLevel = 0.5f

/**
 * Trailer mute button sized like the desktop back button, drawn in the selected surface style. Hovering it
 * reveals a volume slider on its start side; the volume is shared by every trailer and persisted locally.
 */
@Composable
internal fun TrailerVolumeControl(
    muted: Boolean,
    onMutedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    buttonSize: Dp = desktopBackButtonSize(desktopWindowWidth()),
    iconSize: Dp = desktopBackButtonIconSize(desktopWindowWidth()),
) {
    val volume = rememberPosterCardStyleUiState().trailerVolume
    val latestMuted by rememberUpdatedState(muted)
    val latestOnMutedChange by rememberUpdatedState(onMutedChange)
    val hoverSource = remember { MutableInteractionSource() }
    val buttonSource = remember { MutableInteractionSource() }
    val hovered by hoverSource.collectIsHoveredAsState()
    val focused by buttonSource.collectIsFocusedAsState()
    var dragging by remember { mutableStateOf(false) }
    val expanded = enabled && (hovered || focused || dragging)
    val silent = muted || volume <= 0f
    val contentColor = frostedGlassSecondaryContentColor(MaterialTheme.colorScheme.onBackground)
    val pillShape = RoundedCornerShape(50)

    fun changeVolume(value: Float, persist: Boolean) {
        PosterCardStyleRepository.setTrailerVolume(value, persist)
        if (latestMuted && value > 0f) latestOnMutedChange(false)
    }

    Row(
        modifier = modifier
            .height(buttonSize)
            // Desktop Haze does not re-blur when source content changes, so redraw per frame to follow the video.
            .navigationGlass(pillShape, forceRedraw = true)
            .hoverable(hoverSource),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = expandHorizontally(tween(TrailerVolumeExpandMillis), expandFrom = Alignment.End) +
                fadeIn(tween(TrailerVolumeExpandMillis)),
            exit = shrinkHorizontally(tween(TrailerVolumeExpandMillis), shrinkTowards = Alignment.End) +
                fadeOut(tween(TrailerVolumeExpandMillis)),
        ) {
            TrailerVolumeSlider(
                value = if (muted) 0f else volume,
                color = contentColor,
                onDraggingChange = { dragging = it },
                onValueChange = { changeVolume(it, persist = false) },
                onValueChangeFinished = { PosterCardStyleRepository.setTrailerVolume(volume = latestVolume(), persist = true) },
                modifier = Modifier
                    .width(TrailerVolumeSliderWidth)
                    .height(buttonSize)
                    .padding(start = NuvioTokens.Space.s14, end = NuvioTokens.Space.s4),
            )
        }
        Box(
            modifier = Modifier
                .size(buttonSize)
                .remoteNavigationTarget(shape = CircleShape)
                .clickable(
                    interactionSource = buttonSource,
                    indication = androidx.compose.foundation.LocalIndication.current,
                    enabled = enabled,
                    role = Role.Button,
                ) {
                    if (silent && volume <= 0f) {
                        PosterCardStyleRepository.setTrailerVolume(TrailerVolumeRestoreLevel)
                        if (muted) onMutedChange(false)
                    } else {
                        onMutedChange(!muted)
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = when {
                    silent -> Icons.AutoMirrored.Rounded.VolumeOff
                    volume < 0.5f -> Icons.AutoMirrored.Rounded.VolumeDown
                    else -> Icons.AutoMirrored.Rounded.VolumeUp
                },
                contentDescription = stringResource(Res.string.player_shortcut_mute),
                tint = contentColor,
                modifier = Modifier.size(iconSize),
            )
        }
    }
}

/**
 * Set while the volume slider holds a pointer. Parent pagers that listen on the Initial pass see the drag
 * before the slider can consume it, so they check this to leave the gesture alone.
 */
internal object TrailerVolumeGesture {
    var active: Boolean = false
        internal set
}

private fun latestVolume(): Float = PosterCardStyleRepository.uiState.value.trailerVolume

@Composable
private fun TrailerVolumeSlider(
    value: Float,
    color: androidx.compose.ui.graphics.Color,
    onDraggingChange: (Boolean) -> Unit,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val latestOnFinished by rememberUpdatedState(onValueChangeFinished)
    val latestOnDragging by rememberUpdatedState(onDraggingChange)
    val label = stringResource(Res.string.compose_player_volume)
    Box(
        modifier = modifier
            .semantics { contentDescription = label }
            .pointerInput(Unit) {
                val thumbRadius = TrailerVolumeThumbSize.toPx() / 2f
                fun fractionAt(x: Float): Float {
                    val usable = (size.width - thumbRadius * 2f).coerceAtLeast(1f)
                    return ((x - thumbRadius) / usable).coerceIn(0f, 1f)
                }
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    TrailerVolumeGesture.active = true
                    latestOnDragging(true)
                    latestOnValueChange(fractionAt(down.position.x))
                    try {
                        drag(down.id) { change ->
                            change.consume()
                            latestOnValueChange(fractionAt(change.position.x))
                        }
                    } finally {
                        TrailerVolumeGesture.active = false
                        latestOnDragging(false)
                        latestOnFinished()
                    }
                }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val thumbRadius = TrailerVolumeThumbSize.toPx() / 2f
            val trackHeight = TrailerVolumeTrackHeight.toPx()
            val usable = size.width - thumbRadius * 2f
            val centerY = size.height / 2f
            val trackTop = centerY - trackHeight / 2f
            val corner = CornerRadius(trackHeight / 2f)
            drawRoundRect(
                color = color.copy(alpha = 0.28f),
                topLeft = Offset(thumbRadius, trackTop),
                size = Size(usable, trackHeight),
                cornerRadius = corner,
            )
            val activeWidth = usable * value.coerceIn(0f, 1f)
            if (activeWidth > 0f) {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(thumbRadius, trackTop),
                    size = Size(activeWidth, trackHeight),
                    cornerRadius = corner,
                )
            }
            drawCircle(
                color = color,
                radius = thumbRadius,
                center = Offset(thumbRadius + activeWidth, centerY),
            )
        }
    }
}
