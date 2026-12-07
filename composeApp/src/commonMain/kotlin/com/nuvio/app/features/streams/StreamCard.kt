package com.nuvio.app.features.streams

import com.nuvio.app.core.ui.LocalSurfaceStyle
import com.nuvio.app.core.ui.DarkGlassSurfaceColor
import com.nuvio.app.features.settings.SurfaceStyle

import com.nuvio.app.core.ui.LocalFrostedGlassEnabled
import com.nuvio.app.core.ui.frostedGlassSecondaryContentColor
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.core.ui.remoteNavigationTarget
import com.nuvio.app.core.ui.PosterRemoveFadeIn
import com.nuvio.app.core.ui.PosterRemoveFadeOut
import com.nuvio.app.core.ui.posterRemoveHover
import com.nuvio.app.core.ui.trackPointerInside

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nuvio.app.core.ui.NuvioAsyncImage as AsyncImage
import com.nuvio.app.core.ui.secondaryClickAt
import com.nuvio.app.core.ui.navigationGlassFeedback
import com.nuvio.app.core.ui.SkeletonBlock
import com.nuvio.app.features.debrid.DebridProviders
import com.nuvio.app.isDesktop
import com.nuvio.app.features.usenet.isLabelBadge
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.streams_copy_link
import nuvio.composeapp.generated.resources.streams_download_file
import org.jetbrains.compose.resources.stringResource

/** A label marking one stream card; [isError] draws it in the error color instead of the accent. */
internal data class StreamHighlight(val label: String, val isError: Boolean = false)

internal val LocalStreamHighlight = staticCompositionLocalOf<(StreamItem) -> StreamHighlight?> { { null } }

/** The identity key of the stream last played for the episode on screen, which the list scrolls to. */
internal val LocalLastPlayedStreamKey = staticCompositionLocalOf<String?> { null }

internal data class SharedStream(
    val label: String,
    val stream: StreamItem,
)

internal val LocalSharedStream = staticCompositionLocalOf<SharedStream?> { null }

@Composable
internal fun StreamCard(
    stream: StreamItem,
    enabled: Boolean,
    appendInstantServiceToDefaultName: Boolean,
    showFileSizeBadges: Boolean,
    showAddonLogo: Boolean,
    badgePlacement: StreamBadgePlacement,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    onSecondaryClick: ((Offset) -> Unit)? = null,
    modifier: Modifier = Modifier,
    isCurrent: Boolean = false,
    currentLabel: String? = null,
    outlined: Boolean = false,
    desktopDragMomentumEnabled: Boolean = false,
    /** Desktop corner shortcuts for the context menu's Copy link and Download; pointer-only, skipped by keyboard navigation. */
    onCopyLink: (() -> Unit)? = null,
    onDownload: (() -> Unit)? = null,
) {
    val highlight = if (isCurrent) null else LocalStreamHighlight.current(stream)
    val highlightLabel = highlight?.label
    val marked = isCurrent || highlight != null
    val cardShape = RoundedCornerShape(12.dp)
    val resultsGlass = LocalStreamResultsGlass.current
    val detailColor = frostedGlassSecondaryContentColor(if (resultsGlass) {
        lerp(MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.onSurface, 0.4f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    })
    val interactionSource = remember { MutableInteractionSource() }
    val primaryColor = if (highlight?.isError == true) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val surfaceStyle = LocalSurfaceStyle.current
    val cardElevation = if (surfaceStyle == SurfaceStyle.DarkGlass) 0.dp else 2.dp
    val badgeImages = stream.badges.filter { it.imageURL.isNotBlank() }
    val streamSize = stream.resolvedVideoSize
    val labelBadges = stream.badges.filter { it.isLabelBadge() }
    val hasBadges = badgeImages.isNotEmpty() || labelBadges.isNotEmpty() ||
        (showFileSizeBadges && streamSize != null && streamSize > 0L)
    var cardPositionInRoot by remember { mutableStateOf(Offset.Zero) }
    val hasQuickActions = isDesktop && (onCopyLink != null || onDownload != null)
    val quickActionsHover = remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .shadow(
                elevation = cardElevation,
                shape = cardShape,
                ambientColor = if (surfaceStyle == SurfaceStyle.DarkGlass) Color.Transparent else if (surfaceStyle == SurfaceStyle.Flat) Color.Black.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.04f),
                spotColor = if (surfaceStyle == SurfaceStyle.DarkGlass) Color.Transparent else if (surfaceStyle == SurfaceStyle.Flat) Color.Black.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.04f),
            )
            .clip(cardShape)
            .then(
                if (resultsGlass) {
                    Modifier.streamResultsSurface().then(
                        if (marked) Modifier.background(primaryColor.copy(alpha = 0.12f)) else Modifier,
                    )
                } else if (LocalSurfaceStyle.current == SurfaceStyle.DarkGlass) {
                    Modifier.background(DarkGlassSurfaceColor).then(
                        if (marked) Modifier.background(primaryColor.copy(alpha = 0.12f)) else Modifier,
                    )
                } else {
                    Modifier.background(
                        if (!LocalFrostedGlassEnabled.current) {
                            val surface = MaterialTheme.nuvio.colors.surfaceCard.copy(alpha = 1f)
                            if (marked) primaryColor.copy(alpha = 0.12f).compositeOver(surface) else surface
                        } else if (marked) {
                            primaryColor.copy(alpha = 0.12f)
                        } else {
                            Color.White.copy(alpha = 0.05f)
                        },
                    )
                },
            )
            .then(
                if (marked || outlined) {
                    Modifier.border(
                        width = 1.dp,
                        color = primaryColor.copy(alpha = 0.52f),
                        shape = cardShape,
                    )
                } else if (resultsGlass) {
                    Modifier.streamResultsBorder(cardShape)
                } else {
                    Modifier
                },
            )
            .then(
                if (isDesktop) {
                    Modifier.onGloballyPositioned { coordinates ->
                        cardPositionInRoot = coordinates.positionInRoot()
                    }
                } else {
                    Modifier
                },
            )
            .then(if (hasQuickActions) Modifier.trackPointerInside(quickActionsHover) else Modifier)
            .then(
                if (resultsGlass) Modifier
                    .navigationGlassFeedback(interactionSource, cardShape)
                    .hoverable(interactionSource)
                else Modifier,
            )
            .remoteNavigationTarget(shape = cardShape).combinedClickable(
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                enabled = enabled,
                onClick = onClick,
                onLongClick = if (isDesktop) null else onLongClick,
            )
            .secondaryClickAt(
                if (isDesktop && enabled && onSecondaryClick != null) {
                    { localPosition -> onSecondaryClick(cardPositionInRoot + localPosition) }
                } else {
                    null
                },
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 68.dp)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (hasBadges && badgePlacement == StreamBadgePlacement.TOP) {
                    StreamCardBadgeRow(
                        badgeImages = badgeImages,
                        labelBadges = labelBadges,
                        stream = stream,
                        showFileSizeBadges = showFileSizeBadges,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }

                StreamNameWithInstantService(
                    stream = stream,
                    appendInstantServiceToDefaultName = appendInstantServiceToDefaultName,
                ) {
                    if (isCurrent && !currentLabel.isNullOrBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        CurrentStreamBadge(label = currentLabel)
                    }
                    if (highlightLabel != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = highlightLabel,
                            color = primaryColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                val subtitle = stream.streamSubtitle
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                        ),
                        color = detailColor,
                    )
                }

                if (hasBadges && badgePlacement == StreamBadgePlacement.BOTTOM) {
                    Spacer(modifier = Modifier.height(5.dp))
                    StreamCardBadgeRow(
                        badgeImages = badgeImages,
                        labelBadges = labelBadges,
                        stream = stream,
                        showFileSizeBadges = showFileSizeBadges,
                    )
                }
            }

            if (showAddonLogo) {
                Spacer(modifier = Modifier.width(12.dp))
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (!stream.addonLogo.isNullOrBlank()) {
                        AsyncImage(
                            model = stream.addonLogo,
                            contentDescription = stream.addonName,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            contentScale = ContentScale.Fit,
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stream.addonName,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = detailColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        if (hasQuickActions) {
            // Overlays the card's top-right corner on hover; the text keeps its full width underneath.
            AnimatedVisibility(
                visible = quickActionsHover.posterRemoveHover(),
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 6.dp, end = 6.dp),
                enter = PosterRemoveFadeIn,
                exit = PosterRemoveFadeOut,
            ) {
                StreamCardQuickActions(
                    onCopyLink = onCopyLink,
                    onDownload = onDownload,
                )
            }
        }
    }
}

@Composable
internal fun StreamCardSkeleton(modifier: Modifier = Modifier) {
    val cardShape = RoundedCornerShape(12.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .clip(cardShape)
            .then(
                if (LocalStreamResultsGlass.current) {
                    Modifier.streamResultsSurface()
                } else if (LocalSurfaceStyle.current == SurfaceStyle.DarkGlass) {
                    Modifier.background(DarkGlassSurfaceColor)
                } else {
                    Modifier.background(if (LocalFrostedGlassEnabled.current) Color.White.copy(alpha = 0.05f) else MaterialTheme.nuvio.colors.surfaceCard.copy(alpha = 1f))
                },
            )
            .then(
                if (LocalStreamResultsGlass.current) {
                    Modifier.streamResultsBorder(cardShape)
                } else {
                    Modifier
                },
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
        SkeletonBlock(modifier = Modifier.fillMaxWidth(0.55f), height = 14.dp, cornerRadius = 4.dp)
        SkeletonBlock(modifier = Modifier.fillMaxWidth(0.85f), height = 10.dp, cornerRadius = 4.dp)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StreamCardBadgeRow(
    badgeImages: List<StreamBadge>,
    labelBadges: List<StreamBadge>,
    stream: StreamItem,
    showFileSizeBadges: Boolean,
    modifier: Modifier = Modifier,
) {
    // Wrap onto extra lines instead of scrolling, so no badge is cut off at the card edge.
    FlowRow(
        modifier = modifier,
        itemVerticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        labelBadges.forEach { badge ->
            StreamLabelBadge(badge = badge)
        }
        badgeImages.forEach { badge ->
            StreamBadgeImage(badge = badge)
        }
        if (showFileSizeBadges && (stream.resolvedVideoSize ?: 0L) > 0L) {
            StreamFileSizeBadge(stream = stream)
        }
    }
}

@Composable
private fun StreamNameWithInstantService(
    stream: StreamItem,
    appendInstantServiceToDefaultName: Boolean,
    trailingContent: @Composable RowScope.() -> Unit = {},
) {
    val nameStyle = MaterialTheme.typography.bodyMedium.copy(
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
    )
    val instantLabel = if (appendInstantServiceToDefaultName) {
        stream.instantServiceLabel()
    } else {
        null
    }
    val showInstantLabel = instantLabel != null
    val visibleState = remember(stream.streamLabel) {
        MutableTransitionState(showInstantLabel)
    }
    visibleState.targetState = showInstantLabel

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stream.streamLabel,
            modifier = Modifier.weight(1f, fill = false),
            style = nameStyle,
            color = MaterialTheme.colorScheme.onSurface,
        )
        AnimatedVisibility(
            visibleState = visibleState,
            enter = fadeIn(animationSpec = tween(durationMillis = 260)) +
                expandHorizontally(
                    animationSpec = tween(durationMillis = 260),
                    expandFrom = Alignment.Start,
                ),
            exit = fadeOut(animationSpec = tween(durationMillis = 120)) +
                shrinkHorizontally(
                    animationSpec = tween(durationMillis = 120),
                    shrinkTowards = Alignment.Start,
                ),
            label = "streamNameInstantService",
        ) {
            Text(
                text = " ${instantLabel.orEmpty()}",
                style = nameStyle,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        trailingContent()
    }
}

@Composable
private fun CurrentStreamBadge(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun StreamItem.instantServiceLabel(): String? {
    val status = debridCacheStatus ?: return null
    if (status.state != StreamDebridCacheState.CACHED) return null
    val providerLabel = DebridProviders.shortName(status.providerId)
        .ifBlank { status.providerName.trim() }
        .ifBlank { DebridProviders.displayName(status.providerId) }
    return "- $providerLabel Instant"
}

/** Copy link / Download handlers for the desktop stream-card corner shortcuts; null where the screen offers none. */
internal class StreamCardQuickActionHandlers(
    val onCopyLink: (StreamItem) -> Unit,
    val onDownload: ((StreamItem) -> Unit)?,
)

internal val LocalStreamCardQuickActions = staticCompositionLocalOf<StreamCardQuickActionHandlers?> { null }

@Composable
private fun StreamCardQuickActions(
    onCopyLink: (() -> Unit)?,
    onDownload: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black.copy(alpha = 0.28f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onCopyLink != null) {
            StreamCardQuickActionButton(
                icon = Icons.Rounded.ContentCopy,
                contentDescription = stringResource(Res.string.streams_copy_link),
                onClick = onCopyLink,
            )
        }
        if (onDownload != null) {
            StreamCardQuickActionButton(
                icon = Icons.Rounded.Download,
                contentDescription = stringResource(Res.string.streams_download_file),
                onClick = onDownload,
            )
        }
    }
}

@Composable
private fun StreamCardQuickActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(8.dp))
            // Pointer-only: keyboard and remote navigation skip these.
            .focusProperties { canFocus = false }
            .hoverable(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onClick,
            )
            .pointerHoverIcon(PointerIcon.Hand),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(16.dp),
            tint = Color.White.copy(alpha = if (hovered) 1f else 0.78f),
        )
    }
}
