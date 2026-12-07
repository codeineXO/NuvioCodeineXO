package com.nuvio.app.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Hover and keyboard-focus state of a card whose spoiler-blurred thumbnail may be revealed. */
@Stable
internal class SpoilerReveal {
    val pointerInside: MutableState<Boolean> = mutableStateOf(false)
    var focused by mutableStateOf(false)
}

@Composable
internal fun rememberSpoilerReveal(): SpoilerReveal = remember { SpoilerReveal() }

/** Episodes "Unblur on Hover" setting, provided once at the app root. */
val LocalUnblurEpisodesOnHover = compositionLocalOf { false }

/** Reveal state for an episode card, or null when its thumbnail is not blurred or the setting is off. */
@Composable
internal fun rememberEpisodeSpoilerReveal(blurred: Boolean): SpoilerReveal? =
    if (blurred && LocalUnblurEpisodesOnHover.current) rememberSpoilerReveal() else null

/**
 * Marks the card that reveals its thumbnail while hovered or holding keyboard focus.
 * Put it before the card's clickable/focusable so focus of the card or its children is seen.
 * A no-op when [reveal] is null (the unblur-on-hover setting is off).
 */
internal fun Modifier.spoilerRevealTarget(reveal: SpoilerReveal?): Modifier =
    if (reveal == null) {
        this
    } else {
        this
            .trackPointerInside(reveal.pointerInside)
            .onFocusChanged { reveal.focused = it.hasFocus }
    }

private const val SpoilerRevealFadeMillis = 200

/** Spoiler blur that fades out while [reveal]'s card is hovered or keyboard-focused. */
@Composable
internal fun Modifier.spoilerBlur(
    blurred: Boolean,
    reveal: SpoilerReveal?,
    radius: Dp = 18.dp,
): Modifier {
    if (!blurred) return this
    if (reveal == null) return blur(radius)
    val hovered by reveal.pointerInside.remotePointerHover().settledPointerHover()
    val revealed = hovered || (reveal.focused && isRemoteKeyboardNavigationActive)
    val amount by animateFloatAsState(
        targetValue = if (revealed) 0f else 1f,
        animationSpec = tween(SpoilerRevealFadeMillis),
        label = "spoilerBlur",
    )
    return if (amount <= 0f) this else blur(radius * amount)
}
