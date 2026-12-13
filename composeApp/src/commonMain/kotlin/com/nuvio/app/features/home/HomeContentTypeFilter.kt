package com.nuvio.app.features.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.core.ui.DarkGlassSurfaceColor
import com.nuvio.app.core.ui.FloatingNavigationItem
import com.nuvio.app.core.ui.FrostedGlassTokens
import com.nuvio.app.core.ui.LocalFrostedGlassEnabled
import com.nuvio.app.core.ui.RemoteNavigationRole
import com.nuvio.app.core.ui.LocalSurfaceStyle
import com.nuvio.app.core.ui.NuvioTokens
import com.nuvio.app.core.ui.collectIsRemoteHoveredAsState
import com.nuvio.app.core.ui.desktopTopBarPillHeight
import com.nuvio.app.core.ui.desktopWindowWidth
import com.nuvio.app.core.ui.frostedGlassBorder
import com.nuvio.app.core.ui.jelly.JellyNavigationBar
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.features.settings.SurfaceStyle
import com.nuvio.app.features.settings.ThemeSettingsRepository
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.library_type_all
import nuvio.composeapp.generated.resources.media_movies
import nuvio.composeapp.generated.resources.media_series
import nuvio.composeapp.generated.resources.media_tv
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** The content type the home catalog rows are narrowed to. Continue Watching, the hero and collections are not filtered. */
internal enum class HomeContentType(val contentType: String?, val label: StringResource) {
    All(null, Res.string.library_type_all),
    Movies("movie", Res.string.media_movies),
    Series("series", Res.string.media_series),
    Tv("tv", Res.string.media_tv),
    ;

    fun matches(section: HomeCatalogSection): Boolean =
        contentType == null || section.target.contentType.trim().equals(contentType, ignoreCase = true)
}

/** Held for the app session only: every launch starts on [HomeContentType.All]. */
internal object HomeContentTypeFilter {
    private val _selected = MutableStateFlow(HomeContentType.All)
    val selected: StateFlow<HomeContentType> = _selected.asStateFlow()

    fun select(type: HomeContentType) {
        _selected.value = type
    }
}

/**
 * Content type switcher pinned to the home's top-left, drawn as the desktop top bar's jelly pill:
 * text tabs, accent selection blob, tap or drag to change, and the same surface.
 *
 * Keyboard: its tabs share the top bar role. With the top bar shown ([isTopBarActive]) they are
 * reached with Left from its first tab; otherwise the selected tab is that role's entry, so Up from
 * the top of the home content lands here. Down returns to the content in both cases.
 */
@Composable
internal fun HomeContentTypeSelector(
    selected: HomeContentType,
    onSelect: (HomeContentType) -> Unit,
    isTopBarActive: Boolean,
    isScrolledAwayFromTop: Boolean,
    keepTransparentOnScroll: Boolean,
    hazeState: HazeState?,
    modifier: Modifier = Modifier,
    /** Widest the pill may grow; tabs shrink proportionally (labels ellipsize) past it. */
    maxWidth: Dp = Dp.Infinity,
) {
    val glowEnabled by ThemeSettingsRepository.navBarGlowEnabled.collectAsStateWithLifecycle()
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsRemoteHoveredAsState()
    val isFrosted = isHovered || (isScrolledAwayFromTop && !keepTransparentOnScroll)
    val glassElevation by animateFloatAsState(
        targetValue = if (LocalFrostedGlassEnabled.current && isFrosted) 6f else 0f,
        animationSpec = tween(320),
        label = "home_content_type_elevation",
    )
    val surfaceColor by animateColorAsState(
        targetValue = if (isFrosted) FrostedGlassTokens.TintColor else Color.White.copy(alpha = 0.04f),
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "home_content_type_surface",
    )
    val glowStrength by animateFloatAsState(
        targetValue = if (glowEnabled) 1f else 0f,
        animationSpec = tween(420, easing = NuvioTokens.Motion.standard),
        label = "home_content_type_glow",
    )
    val labels = HomeContentType.entries.map { stringResource(it.label) }
    val items = remember(selected, labels, onSelect) {
        HomeContentType.entries.mapIndexed { index, type ->
            FloatingNavigationItem(
                label = labels[index],
                selected = type == selected,
                onClick = { onSelect(type) },
            )
        }
    }
    // Each tab hugs its own label (jelly bar horizontal label style) plus room for the selection blob.
    val measurer = rememberTextMeasurer(cacheSize = labels.size)
    val labelStyle = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium)
    val density = LocalDensity.current
    val cellWidths = remember(labels, labelStyle, density) {
        with(density) {
            labels.map { measurer.measure(it, labelStyle, maxLines = 1).size.width.toDp() + 24.dp }
        }
    }
    val cellWeights = remember(cellWidths) { cellWidths.map { it.value } }
    val trackHeight = desktopTopBarPillHeight(desktopWindowWidth())
    val trackWidth = cellWidths.fold(8.dp) { total, cell -> total + cell }.coerceAtMost(maxWidth)
    val frostedGlass = LocalFrostedGlassEnabled.current
    val surfaceStyle = LocalSurfaceStyle.current
    val popoverColor = MaterialTheme.nuvio.colors.surfacePopover
    JellyNavigationBar(
        items = items,
        labelFraction = 1f,
        glowStrength = glowStrength,
        surfaceShadowElevation = glassElevation.dp,
        horizontalLabels = true,
        navigationRole = RemoteNavigationRole.TopBar,
        navigationEntry = !isTopBarActive,
        cellWeights = cellWeights,
        modifier = modifier.width(trackWidth).height(trackHeight).hoverable(interactionSource),
    ) {
        val pillShape = RoundedCornerShape(50)
        Box(
            modifier = Modifier.matchParentSize()
                .clip(pillShape)
                .then(if (frostedGlass) Modifier.frostedGlassBorder(pillShape) else Modifier)
                .then(
                    if (frostedGlass && isFrosted && hazeState != null) {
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
                .background(
                    when {
                        surfaceStyle == SurfaceStyle.DarkGlass -> DarkGlassSurfaceColor
                        frostedGlass -> if (isFrosted && hazeState?.areas?.isNotEmpty() != true) {
                            FrostedGlassTokens.FallbackColor
                        } else {
                            surfaceColor
                        }
                        else -> popoverColor.copy(alpha = 1f)
                    },
                ),
        )
    }
}
