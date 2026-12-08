package com.nuvio.app.features.details.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.NuvioTokens
import com.nuvio.app.core.ui.RemoteNavigationFocusDestination
import com.nuvio.app.core.ui.collectIsRemoteHoveredAsState
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.core.ui.remoteNavigationDown
import com.nuvio.app.core.ui.remoteNavigationFocusDestination
import com.nuvio.app.core.ui.remoteNavigationGroup
import com.nuvio.app.core.ui.remoteNavigationTarget
import com.nuvio.app.core.ui.remoteNavigationUp
import com.nuvio.app.features.details.EnhancedDetailLens
import com.nuvio.app.features.details.MetaDetails

/** Underlined text tabs for the enhanced details lenses; the selected tab is the focus entry. */
@Composable
internal fun EnhancedLensTabRow(
    lenses: List<Pair<EnhancedDetailLens, String>>,
    selected: EnhancedDetailLens,
    onSelect: (EnhancedDetailLens) -> Unit,
    modifier: Modifier = Modifier,
    focusDestination: RemoteNavigationFocusDestination? = null,
    onUp: (suspend () -> Unit)? = null,
    onDown: (suspend () -> Unit)? = null,
) {
    val colors = MaterialTheme.nuvio.colors
    val dividerColor = colors.textPrimary.copy(alpha = 0.12f)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val y = size.height - 0.5.dp.toPx()
                drawLine(dividerColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
            }
            .remoteNavigationGroup(rememberRow = true)
            .remoteNavigationUp(onUp)
            .remoteNavigationDown(onDown)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s28),
        verticalAlignment = Alignment.Bottom,
    ) {
        lenses.forEach { (lens, label) ->
            val isSelected = lens == selected
            val interaction = remember { MutableInteractionSource() }
            val hovered by interaction.collectIsRemoteHoveredAsState()
            val textColor by animateColorAsState(
                targetValue = when {
                    isSelected -> colors.textPrimary
                    hovered -> colors.textPrimary.copy(alpha = 0.86f)
                    else -> colors.textMuted
                },
                animationSpec = tween(160),
                label = "enhanced_lens_tab_text",
            )
            Box(
                modifier = Modifier
                    .remoteNavigationFocusDestination(focusDestination.takeIf { isSelected })
                    .remoteNavigationTarget(
                        shape = RoundedCornerShape(NuvioTokens.Radius.sm),
                        onSelect = { onSelect(lens) },
                    )
                    .hoverable(interaction)
                    .selectable(
                        selected = isSelected,
                        role = Role.Tab,
                        interactionSource = interaction,
                        indication = null,
                        onClick = { onSelect(lens) },
                    ),
            ) {
                Column(
                    modifier = Modifier.width(IntrinsicSize.Max).padding(horizontal = NuvioTokens.Space.s4),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = label,
                        modifier = Modifier.padding(top = NuvioTokens.Space.s12),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            letterSpacing = NuvioTokens.LetterSpacing.none,
                        ),
                        color = textColor,
                        maxLines = 1,
                    )
                    Spacer(modifier = Modifier.height(NuvioTokens.Space.s10))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(
                                if (isSelected) colors.accent else Color.Transparent,
                                RoundedCornerShape(1.dp),
                            ),
                    )
                }
            }
        }
    }
}

/** Height the hero page leaves under a movie hero for the tab row. */
internal val EnhancedLensTabReserve = 72.dp

/** The hero as other lenses show it: title and a one-line meta row, with play and save at the end. */
@Composable
internal fun EnhancedCompactHero(
    meta: MetaDetails,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit,
) {
    val colors = MaterialTheme.nuvio.colors
    val metaLine = remember(meta) {
        listOfNotNull(
            desktopYearLabel(meta),
            meta.genres.take(2).takeIf { it.isNotEmpty() }?.joinToString(", "),
            desktopSeasonCountLabel(meta),
            meta.imdbRating?.takeIf { raw -> raw.toDoubleOrNull()?.let { it > 0.0 } == true }?.let { "IMDb $it" },
        ).joinToString("  ·  ")
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s24),
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s10)) {
            Text(
                text = meta.name,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = NuvioTokens.Type.displaySm,
                    lineHeight = NuvioTokens.LineHeight.displaySm,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = NuvioTokens.LetterSpacing.none,
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (metaLine.isNotEmpty()) {
                Text(
                    text = metaLine,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary.copy(alpha = 0.82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        actions()
    }
}
