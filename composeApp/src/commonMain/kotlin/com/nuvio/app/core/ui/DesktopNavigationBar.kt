package com.nuvio.app.core.ui

import com.nuvio.app.features.settings.SurfaceStyle

import androidx.compose.material3.MaterialTheme
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.nuvio.app.core.ui.collectIsRemoteHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.jelly.JellyNavigationBar
import com.nuvio.app.features.settings.NavBarStyle
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

@Composable
internal fun DesktopNavigationBar(
    items: List<FloatingNavigationItem>,
    modifier: Modifier = Modifier,
    scrollState: NuvioNavBarScrollState? = null,
    hazeState: HazeState? = null,
    contentPadding: PaddingValues = PaddingValues(top = 10.dp, bottom = 8.dp),
    navBarStyle: NavBarStyle = NavBarStyle.ADAPTIVE,
    isHeroEnabled: Boolean = false,
    profileSwitcherOpen: Boolean = false,
    windowWidth: Dp? = null,
    glowEnabled: Boolean = true,
    navigationRoute: Any = LocalRemoteRoute.current,
    /** Keeps the unscrolled transparent look regardless of scroll (persistent hero). */
    keepTransparentOnScroll: Boolean = false,
) {
    if (items.isEmpty()) return
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsRemoteHoveredAsState()
    val isHomeSelected = items.first().selected
    val isSettingsSelected = items.last().selected
    val isScrolledAwayFromTop by remember(scrollState, isSettingsSelected) {
        derivedStateOf {
            (scrollState?.totalScrollOffset ?: 0f) > if (isSettingsSelected) 70f else 35f
        }
    }
    val isFrosted = isHovered || profileSwitcherOpen ||
        ((isHomeSelected || isSettingsSelected) && isScrolledAwayFromTop &&
            !(isHomeSelected && keepTransparentOnScroll))
    val labelFraction by animateFloatAsState(
        targetValue = desktopNavigationLabelFraction(navBarStyle, isHomeSelected, isHeroEnabled, isHovered, profileSwitcherOpen, isScrolledAwayFromTop),
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "desktop_nav_labels",
    )
    val glassElevation by animateFloatAsState(
        targetValue = if (LocalFrostedGlassEnabled.current && isFrosted) 6f else 0f,
        animationSpec = tween(320),
        label = "glass_elevation",
    )
    val surfaceColor by animateColorAsState(
        targetValue = if (isFrosted) FrostedGlassTokens.TintColor else Color.White.copy(alpha = 0.04f),
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "desktop_nav_surface",
    )
    val glowStrength by animateFloatAsState(
        targetValue = if (glowEnabled) 1f else 0f,
        animationSpec = tween(420, easing = NuvioTokens.Motion.standard),
        label = "desktop_nav_glow",
    )
    BoxWithConstraints(
        modifier = modifier.fillMaxWidth().nuvioTrackTopBarFocus().padding(contentPadding).padding(horizontal = 16.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        val viewportWidth = windowWidth ?: maxWidth
        val iconSize = when {
            viewportWidth < 800.dp -> 26.dp
            viewportWidth > 1600.dp -> 30.dp
            else -> 28.dp
        }
        // Same compact height as the home pills, centred on the unchanged top bar row.
        val trackHeight = desktopTopBarPillHeight(viewportWidth)
        // Each tab grows from an icon-only square to its own icon + label width, so long labels
        // (Downloads) aren't clipped and short ones don't leave gaps.
        val measurer = rememberTextMeasurer(cacheSize = items.size)
        val labelStyle = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium)
        val density = LocalDensity.current
        val labels = items.map(FloatingNavigationItem::label)
        val expandedWidths = remember(labels, labelStyle, density, iconSize, trackHeight) {
            with(density) {
                labels.map { label ->
                    val labelWidth = measurer.measure(label, labelStyle, maxLines = 1).size.width.toDp()
                    // 16dp content padding + 8dp breathing room, the same 24dp as the home pill.
                    maxOf(trackHeight, iconSize + 6.dp + labelWidth + 24.dp)
                }
            }
        }
        val cellWidths = expandedWidths.map { trackHeight + (it - trackHeight) * labelFraction }
        val cellWeights = cellWidths.map { it.value }
        val trackWidth = cellWidths.fold(8.dp) { total, cell -> total + cell }.coerceAtMost(maxWidth)
        CompositionLocalProvider(
            LocalRemoteNavigationRole provides RemoteNavigationRole.TopBar,
            LocalRemoteRoute provides navigationRoute,
        ) {
        JellyNavigationBar(
            items = items,
            labelFraction = labelFraction,
            glowStrength = glowStrength,
            surfaceShadowElevation = glassElevation.dp,
            horizontalLabels = true,
            iconSize = iconSize,
            cellWeights = cellWeights,
            modifier = Modifier.padding(vertical = desktopTopBarPillInset / 2).width(trackWidth).height(trackHeight).hoverable(interactionSource),
        ) {
            val pillShape = RoundedCornerShape(50)
            Box(
                modifier = Modifier.matchParentSize()
                    .clip(pillShape)
                    .then(if (LocalFrostedGlassEnabled.current) Modifier.frostedGlassBorder(pillShape) else Modifier)
                    .then(
                        if (LocalFrostedGlassEnabled.current && isFrosted && hazeState != null) {
                            Modifier.hazeEffect(state = hazeState) {
                                blurRadius = FrostedGlassTokens.BlurRadius
                                noiseFactor = FrostedGlassTokens.NoiseFactor
                                tints = emptyList()
                                fallbackTint = HazeTint(FrostedGlassTokens.FallbackColor)
                                inputScale = FrostedGlassTokens.InputScale
                            }
                        } else {
                            Modifier
                        },
                    )
                    .background(if (LocalSurfaceStyle.current == SurfaceStyle.DarkGlass) DarkGlassSurfaceColor else if (LocalFrostedGlassEnabled.current) (if (isFrosted && hazeState?.areas?.isNotEmpty() != true) FrostedGlassTokens.FallbackColor else surfaceColor) else MaterialTheme.nuvio.colors.surfacePopover.copy(alpha = 1f)),
            )
        }
        }
    }
}

internal fun desktopNavigationLabelFraction(
    style: NavBarStyle,
    isHomeSelected: Boolean,
    isHeroEnabled: Boolean,
    isHovered: Boolean,
    profileSwitcherOpen: Boolean,
    isScrolledAwayFromTop: Boolean,
): Float = when (style) {
    NavBarStyle.EXPANDED -> 1f
    NavBarStyle.COMPACT -> 0f
    else -> when {
        isHovered || profileSwitcherOpen -> 1f
        isHomeSelected && isHeroEnabled -> 0f
        isHomeSelected && isScrolledAwayFromTop -> 0f
        else -> 1f
    }
}
