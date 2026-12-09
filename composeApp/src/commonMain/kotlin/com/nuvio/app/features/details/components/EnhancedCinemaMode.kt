package com.nuvio.app.features.details.components

import com.nuvio.app.core.ui.balancedLogoSize
import com.nuvio.app.core.ui.logoAspectRatioOrNull
import com.nuvio.app.core.ui.rememberLogoAspectRatio

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Theaters
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.NuvioAsyncImage as AsyncImage
import com.nuvio.app.core.ui.NuvioTokens
import com.nuvio.app.core.ui.desktopBackButtonIconSize
import com.nuvio.app.core.ui.desktopBackButtonSize
import com.nuvio.app.core.ui.desktopWindowWidth
import com.nuvio.app.core.ui.frostedGlassSecondaryContentColor
import com.nuvio.app.core.ui.navigationGlass
import com.nuvio.app.core.ui.remoteNavigationModal
import com.nuvio.app.core.ui.remoteNavigationTarget
import com.nuvio.app.core.ui.titleLogoOrNull
import com.nuvio.app.core.ui.UserActivity
import androidx.compose.runtime.DisposableEffect
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.xo_details_cinema_exit_hint
import nuvio.composeapp.generated.resources.xo_details_cinema_mode
import org.jetbrains.compose.resources.stringResource

/** Glass circle beside the trailer controls that strips the page down to the artwork. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EnhancedCinemaButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonSize: Dp = desktopBackButtonSize(desktopWindowWidth()),
    iconSize: Dp = desktopBackButtonIconSize(desktopWindowWidth()),
) {
    val label = stringResource(Res.string.xo_details_cinema_mode)
    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = { PlainTooltip { Text(label) } },
        state = rememberTooltipState(),
        focusable = false,
    ) {
        Box(
            modifier = modifier
                .size(buttonSize)
                .navigationGlass(CircleShape)
                .remoteNavigationTarget(shape = CircleShape, onSelect = onClick)
                .pointerHoverIcon(PointerIcon.Hand)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = androidx.compose.foundation.LocalIndication.current,
                    role = Role.Button,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Theaters,
                contentDescription = label,
                tint = frostedGlassSecondaryContentColor(MaterialTheme.colorScheme.onBackground),
                modifier = Modifier.size(iconSize),
            )
        }
    }
}

/**
 * Cinema mode: everything but the backdrop or trailer is hidden behind this layer, which shows the
 * title over the artwork and leaves on any key, click or back.
 */
@Composable
internal fun EnhancedCinemaOverlay(
    title: String,
    logo: String?,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val requester = remember { FocusRequester() }
    val currentOnExit by rememberUpdatedState(onExit)
    LaunchedEffect(Unit) { runCatching { requester.requestFocus() } }
    // Leaving has one source: the app-wide signal (any key, click or wheel turn anywhere, including on the
    // hidden sidebar). The handlers below only swallow input so it can't act on the page behind.
    LaunchedEffect(Unit) { UserActivity.events.collect { currentOnExit() } }
    // Dormant like the persistent hero's hidden page: the leaving key, Escape included, is swallowed
    // ahead of every shortcut, so it only leaves and never also navigates back.
    DisposableEffect(Unit) {
        val owner = Any()
        UserActivity.dormantOwner = owner
        onDispose { if (UserActivity.dormantOwner === owner) UserActivity.dormantOwner = null }
    }
    val logoUrl = titleLogoOrNull(logo?.takeIf { it.isNotBlank() })
    var logoFailed by remember(logoUrl) { mutableStateOf(false) }
    Box(
        modifier = modifier
            .fillMaxSize()
            .remoteNavigationModal()
            .focusRequester(requester)
            // Swallow every key, press and release, so none acts on the page behind.
            .onPreviewKeyEvent { true }
            .focusable()
            .pointerInput(Unit) {
                // Consume the wheel rather than scrolling the hidden page underneath.
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        if (event.type == PointerEventType.Scroll) event.changes.forEach { it.consume() }
                    }
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            ),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(220.dp)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)))),
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = NuvioTokens.Space.s48, vertical = NuvioTokens.Space.s40),
            verticalAlignment = Alignment.Bottom,
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (logoUrl != null && !logoFailed) {
                    var logoAspect by rememberLogoAspectRatio(logoUrl)
                    AsyncImage(
                        model = logoUrl,
                        contentDescription = title,
                        modifier = Modifier.balancedLogoSize(
                            logoAspect,
                            maxWidth = 440.dp,
                            maxHeight = 96.dp,
                            verticalAlignment = Alignment.Bottom,
                        ),
                        alignment = Alignment.BottomStart,
                        contentScale = ContentScale.Fit,
                        onSuccess = { logoAspect = it.painter.logoAspectRatioOrNull() },
                        onError = { logoFailed = true },
                    )
                } else {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = NuvioTokens.Type.displayMd,
                            lineHeight = NuvioTokens.LineHeight.displayMd,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = NuvioTokens.LetterSpacing.none,
                        ),
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Text(
                text = stringResource(Res.string.xo_details_cinema_exit_hint),
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.78f),
            )
        }
    }
}
