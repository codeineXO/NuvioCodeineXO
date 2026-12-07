package com.nuvio.app.features.details.components

import com.nuvio.app.core.ui.remoteNavigationTarget
import com.nuvio.app.core.ui.remoteNavigationGroup
import com.nuvio.app.core.ui.remoteNavigationDown

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.AppIconResource
import com.nuvio.app.core.ui.appIconPainter
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import com.nuvio.app.core.ui.ActionMenuInvocation
import com.nuvio.app.core.ui.ActionMenuInvocationHolder
import com.nuvio.app.core.ui.secondaryClickAt
import com.nuvio.app.core.ui.secondaryClick
import com.nuvio.app.core.ui.navigationGlass
import com.nuvio.app.core.ui.navigationGlassFeedback
import com.nuvio.app.core.ui.nuvio
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.action_play
import nuvio.composeapp.generated.resources.details_actions_menu_label
import nuvio.composeapp.generated.resources.hero_add_to_library
import nuvio.composeapp.generated.resources.hero_mark_unwatched
import nuvio.composeapp.generated.resources.hero_mark_watched
import nuvio.composeapp.generated.resources.hero_remove_from_library
import nuvio.composeapp.generated.resources.playback_unavailable
import nuvio.composeapp.generated.resources.random_episode_title
import nuvio.composeapp.generated.resources.shuffle_stop
import org.jetbrains.compose.resources.stringResource

// Outer focus ring: white buttons hide an inset ring when the accent is light.
private val FocusRingWidth = 3.dp
private val FocusRingGap = 3.dp

data class DetailSecondaryAction(
    val label: String,
    val icon: ImageVector,
    val isActive: Boolean = false,
    val onClick: () -> Unit = {},
    val onLongClick: (() -> Unit)? = null,
)

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DetailActionButtons(
    modifier: Modifier = Modifier,
    playLabel: String = stringResource(Res.string.action_play),
    playEnabled: Boolean = true,
    pinnedAction: DetailSecondaryAction? = null,
    secondaryActions: List<DetailSecondaryAction> = emptyList(),
    alwaysShowSecondaryActions: Boolean = true,
    actionsMenuLabel: String = stringResource(Res.string.details_actions_menu_label),
    isTablet: Boolean = false,
    onPlayClick: () -> Unit = {},
    onPlayLongClick: (() -> Unit)? = null,
    onPlayDown: (suspend () -> Unit)? = null,
) {
    val playPainter = appIconPainter(AppIconResource.PlayerPlay)
    val buttonHeight = if (isTablet) 56.dp else 52.dp
    val iconButtonSize = buttonHeight
    val playShape = RoundedCornerShape(40.dp)
    val playFocusRequester = remember { FocusRequester() }
    var playBounds by remember { mutableStateOf<Rect?>(null) }
    DisposableEffect(Unit) {
        onDispose { playBounds = null }
    }
    fun openPlayMenu(pointer: Offset? = null) {
        if (!playEnabled || onPlayLongClick == null) return
        ActionMenuInvocationHolder.stash(ActionMenuInvocation(
            cardBounds = playBounds,
            pointerPosition = pointer,
            sourceAvailable = { playBounds != null },
            restoreFocus = { playFocusRequester.requestFocus() },
        ))
        onPlayLongClick()
    }
    val onPlayContext: (() -> Unit)? = onPlayLongClick?.takeIf { playEnabled }?.let { { openPlayMenu() } }
    val hapticFeedback = LocalHapticFeedback.current
    var actionsExpanded by remember { mutableStateOf(false) }
    val menuInteractionSource = remember { MutableInteractionSource() }
    val menuProgress by animateFloatAsState(
        targetValue = if (actionsExpanded) 1f else 0f,
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        label = "detail_action_menu_progress",
    )
    val hasSecondaryActions = secondaryActions.isNotEmpty()

    Box(
        modifier = modifier
            .widthIn(max = if (isTablet) 520.dp else 420.dp)
            .fillMaxWidth()
            .height(buttonHeight),
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .remoteNavigationGroup(rememberRow = true)
                .remoteNavigationDown(onPlayDown)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(buttonHeight)
                    .focusRequester(playFocusRequester)
                    .onGloballyPositioned { playBounds = it.boundsInRoot() }
                    .remoteNavigationTarget(
                        shape = playShape,
                        initialFocus = true,
                        onSelect = onPlayClick.takeIf { playEnabled },
                        onContext = onPlayContext,
                        focusOutlineWidth = FocusRingWidth,
                        focusOutlineOutset = FocusRingGap,
                    )
                    .clip(playShape)
                    .combinedClickable(
                        enabled = playEnabled,
                        onClick = {
                            onPlayClick()
                        },
                        onLongClick = onPlayContext,
                        role = Role.Button,
                    )
                    .secondaryClickAt(onPlayContext?.let { { local -> openPlayMenu(playBounds?.topLeft?.plus(local)) } }),
                shape = playShape,
                color = Color.White.copy(alpha = if (playEnabled) 1f else 0.38f),
                contentColor = Color.Black.copy(alpha = if (playEnabled) 1f else 0.6f),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(buttonHeight),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = playPainter,
                        contentDescription = null,
                        modifier = Modifier.size(if (isTablet) 20.dp else 18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = playLabel,
                        style = if (isTablet) {
                            MaterialTheme.typography.titleMedium
                        } else {
                            MaterialTheme.typography.titleSmall
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (pinnedAction != null) {
                Spacer(modifier = Modifier.width(12.dp))
                DetailIconAction(
                    label = pinnedAction.label,
                    icon = pinnedAction.icon,
                    active = pinnedAction.isActive,
                    progress = 1f,
                    size = iconButtonSize,
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                        pinnedAction.onClick()
                    },
                )
            }

            if (hasSecondaryActions) {
                if (alwaysShowSecondaryActions) {
                    secondaryActions.forEach { action ->
                        Spacer(modifier = Modifier.width(12.dp))
                        val actionInteractionSource = remember { MutableInteractionSource() }
                        TooltipBox(
                            positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                            tooltip = { PlainTooltip { Text(action.label) } },
                            state = rememberTooltipState(),
                            focusable = false,
                        ) {
                            Surface(
                                modifier = Modifier
                                    .size(iconButtonSize)
                                    .remoteNavigationTarget(
                                        shape = CircleShape,
                                        focusOutlineWidth = FocusRingWidth,
                                        focusOutlineOutset = FocusRingGap,
                                            onSelect = {
                                                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                                action.onClick()
                                            },
                                            onContext = action.onLongClick?.let { longClick ->
                                                {
                                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    longClick()
                                                }
                                            },
                                    )
                                    .clip(CircleShape)
                                    .navigationGlassFeedback(actionInteractionSource, CircleShape)
                                    .hoverable(actionInteractionSource)
                                    .combinedClickable(
                                            interactionSource = actionInteractionSource,
                                            indication = androidx.compose.foundation.LocalIndication.current,
                                            onClick = {
                                                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                                action.onClick()
                                            },
                                            onLongClick = action.onLongClick?.let { longClick ->
                                                {
                                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    longClick()
                                                }
                                            },
                                            role = Role.Button,
                                        )
                                    .secondaryClick(action.onLongClick),
                                shape = CircleShape,
                                color = detailActionContainerColor(action.isActive),
                                contentColor = detailActionContentColor(action.isActive),
                            ) {
                                Box(
                                    modifier = Modifier.size(iconButtonSize),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = action.icon,
                                        contentDescription = action.label,
                                        modifier = Modifier.size(21.dp),
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.width(12.dp))
                    Row(
                        modifier = if (menuProgress > 0.01f) {
                            Modifier.navigationGlass(shape = playShape, panel = true, backgroundOnly = true)
                        } else Modifier,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        secondaryActions.forEachIndexed { index, action ->
                            Box(
                                modifier = Modifier
                                    .width(iconButtonSize * menuProgress)
                                    .height(iconButtonSize)
                                    .graphicsLayer {
                                        clip = true
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (actionsExpanded || menuProgress > 0.01f) {
                                    DetailIconAction(
                                        label = action.label,
                                        icon = action.icon,
                                        active = action.isActive,
                                        progress = menuProgress,
                                        size = iconButtonSize,
                                        glassMenuItem = true,
                                        onClick = {
                                            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                            action.onClick()
                                        },
                                        onLongClick = action.onLongClick?.let { longClick ->
                                            {
                                                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                                longClick()
                                            }
                                        },
                                    )
                                }
                            }

                            if (index != secondaryActions.lastIndex) {
                                Spacer(modifier = Modifier.width(12.dp * menuProgress))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp * menuProgress))
                    }

                    Surface(
                        modifier = Modifier.size(iconButtonSize),
                        shape = CircleShape,
                        color = Color.White,
                        contentColor = Color.Black,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(iconButtonSize)
                                .navigationGlassFeedback(menuInteractionSource, CircleShape, selected = actionsExpanded)
                            .hoverable(menuInteractionSource)
                            .remoteNavigationTarget(
                                shape = CircleShape,
                                onSelect = {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    actionsExpanded = !actionsExpanded
                                },
                            ).clickable(interactionSource = menuInteractionSource, indication = null, role = Role.Button) {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                actionsExpanded = !actionsExpanded
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreHoriz,
                            contentDescription = actionsMenuLabel,
                            modifier = Modifier
                                .size(24.dp)
                                .graphicsLayer {
                                    rotationZ = 90f * menuProgress
                                },
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
fun DetailActions(
    playLabel: String,
    playEnabled: Boolean,
    isSaved: Boolean,
    isWatched: Boolean,
    isTablet: Boolean,
    shuffleEnabled: Boolean,
    onPlayClick: () -> Unit,
    onPlayLongClick: (() -> Unit)?,
    onShuffleClick: (() -> Unit)?,
    onWatchedClick: () -> Unit,
    onSaveClick: () -> Unit,
    onSaveLongClick: (() -> Unit)?,
) {
    val shuffleAction = onShuffleClick?.let { onClick ->
        DetailSecondaryAction(
            label = stringResource(if (shuffleEnabled) Res.string.shuffle_stop else Res.string.random_episode_title),
            icon = Icons.Default.Shuffle,
            isActive = shuffleEnabled,
            onClick = onClick,
        )
    }
    DetailActionButtons(
        playLabel = if (playEnabled) playLabel else stringResource(Res.string.playback_unavailable),
        playEnabled = playEnabled,
        pinnedAction = shuffleAction?.takeIf { shuffleEnabled },
        secondaryActions = buildList {
            if (!shuffleEnabled) shuffleAction?.let(::add)
            add(
                DetailSecondaryAction(
                    label = stringResource(if (isWatched) Res.string.hero_mark_unwatched else Res.string.hero_mark_watched),
                    icon = if (isWatched) Icons.Default.CheckCircle else Icons.Default.CheckCircleOutline,
                    isActive = isWatched,
                    onClick = onWatchedClick,
                ),
            )
            add(
                DetailSecondaryAction(
                    label = stringResource(if (isSaved) Res.string.hero_remove_from_library else Res.string.hero_add_to_library),
                    icon = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    isActive = isSaved,
                    onClick = onSaveClick,
                    onLongClick = onSaveLongClick,
                ),
            )
        },
        isTablet = isTablet,
        onPlayClick = onPlayClick,
        onPlayLongClick = onPlayLongClick,
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun DetailIconAction(
    label: String,
    icon: ImageVector,
    active: Boolean,
    progress: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp,
    onLongClick: (() -> Unit)? = null,
    glassMenuItem: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier.graphicsLayer {
            alpha = progress
            scaleX = 0.86f + (0.14f * progress)
            scaleY = 0.86f + (0.14f * progress)
        }
            .remoteNavigationTarget(
                shape = CircleShape,
                onSelect = onClick,
                onContext = onLongClick,
                focusOutlineWidth = FocusRingWidth,
                focusOutlineOutset = FocusRingGap,
            )
            .clip(CircleShape)
                .then(if (glassMenuItem) {
                    Modifier.navigationGlassFeedback(interactionSource, CircleShape)
                        .hoverable(interactionSource)
                } else Modifier)
            .combinedClickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.foundation.LocalIndication.current,
                    onClick = onClick,
                    onLongClick = onLongClick,
                    role = Role.Button,
                )
            .secondaryClick(onLongClick),
        shape = CircleShape,
        color = detailActionContainerColor(active),
        contentColor = detailActionContentColor(active),
        tonalElevation = if (glassMenuItem) 0.dp else 6.dp,
    ) {
        Box(
            modifier = Modifier
                .size(size),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(21.dp),
            )
        }
    }
}

/** Active actions invert to an accent fill so the icon stays legible regardless of theme accent. */
@Composable
private fun detailActionContainerColor(active: Boolean): Color =
    if (active) MaterialTheme.nuvio.colors.accent else Color.White

@Composable
private fun detailActionContentColor(active: Boolean): Color {
    if (!active) return Color.Black
    return if (MaterialTheme.nuvio.colors.accent.luminance() > 0.5f) Color.Black else Color.White
}
