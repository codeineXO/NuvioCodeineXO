package com.nuvio.app.core.ui

import androidx.compose.foundation.focusGroup
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.focusable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.*
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.modifier.modifierLocalOf
import androidx.compose.ui.modifier.modifierLocalProvider
import androidx.compose.ui.modifier.modifierLocalConsumer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.foundation.lazy.LazyListState
import kotlinx.coroutines.Job
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.first
import androidx.compose.foundation.gestures.animateScrollBy
import com.nuvio.app.isDesktop

internal class RemoteNavigationSession {
    var activeShelf: PosterShelfController? = null
    var keyboard by mutableStateOf(false)
    var pointerHoverReady by mutableStateOf(true)
    var enterHeld = false
    var leftHeld = false
    var leftMovedDuringHold = false
    var arrowHeldKey: Key? = null
    var streamSourceMovedDuringHold = false
    val rememberedFocus = mutableMapOf<Any, Int>()
    val rememberedContentFocus = mutableMapOf<Any, Int>()
    val rememberedPosterFocus = mutableMapOf<Any, PosterNavigationItem>()
    var lastFocused: FocusRequester? = null
    val targets = mutableStateListOf<RemoteFocusTarget>()
    var explicitFocusTransfers = 0
    val explicitFocusTransfer get() = explicitFocusTransfers > 0
    val primaryRevealers = mutableStateMapOf<Any, suspend () -> Unit>()
    var focusedTarget by mutableStateOf<RemoteFocusTarget?>(null)
    var activeRoute: Any? = null
    val contentRoutes = mutableStateMapOf<Any, Any>()
    var contentFocusJob: Job? = null
    val rememberedBounds = mutableMapOf<Any, Rect>()
    val posterPages = mutableMapOf<String, PosterNavigationPage>()
    var posterMoveJob: Job? = null
    var posterMoveSource: RemoteFocusTarget? = null
    var posterMoveDirection: FocusDirection? = null
    var posterMovePage: String? = null
    var pendingPosterMove: PosterMoveCommand? = null
    var posterPressedDirection: FocusDirection? = null
    var posterRepeatingDirection: FocusDirection? = null
    val fastPosterScroll get() = posterMoveDirection != null && posterRepeatingDirection == posterMoveDirection
    var posterMoveGeneration = 0
    var navigationScope: CoroutineScope? = null
    val contentViewports = mutableListOf<RemoteContentViewport>()
    val pendingViewportRoutes = mutableSetOf<Any>()
    var hostBounds: Rect? = null
    var modalDepth by mutableStateOf(0)
    var inputGeneration = 0
    var contentEntryPending by mutableStateOf(false)
    var preferContentEntry = false
    val rowMemoryRoutes = mutableSetOf<Any>()
    val rowMemories = mutableMapOf<Pair<Any, Int>, RemoteRowBookmark>()
    val controlRowMemories = mutableMapOf<Pair<Any, Int>, Int>()
    var rowMoveJob: Job? = null
    var focusTransferReason by mutableStateOf(RemoteFocusTransferReason.Navigation)

    fun focusContent(route: Any? = null, fromSidebar: Boolean = false): Boolean {
        if (modalDepth > 0) return false
        val requestedRoute = route ?: focusedTarget?.route ?: activeRoute ?: return false
        val key = contentRoutes[requestedRoute] ?: requestedRoute
        val manager = focusedTarget?.manager
        val bookmark = rememberedPosterFocus[key]
        val enterFromViewport = posterPages.values.any { it.active && it.route == key && it.enterFromViewport }
        // Home's catalog rail sits above the poster viewport and has its own focus targets.
        val viewports = if (enterFromViewport) contentViewports.filter { it.route == key } else emptyList()
        fun candidates() = targets.filter {
            it.route == key && (manager == null || it.manager === manager) &&
                !it.role.isNavigation &&
                it.bounds?.let { bounds -> bounds.width > 0 && bounds.height > 0 } == true &&
                (!enterFromViewport || it.visibleBounds?.let { visible ->
                    visible.width > 0 && visible.height > 0 && viewports.any { viewport ->
                        viewport.manager === it.manager && viewport.bounds?.overlaps(visible) == true
                    }
                } == true)
        }
        fun fallback(includeDefault: Boolean = !fromSidebar || enterFromViewport): Boolean = candidates().filter {
            includeDefault || it.identity == rememberedContentFocus[key]
        }.sortedWith(
            compareBy<RemoteFocusTarget> { if (it.identity == rememberedContentFocus[key]) 0 else if (it.initialFocus) 1 else 2 }
                .thenBy { it.bounds!!.top }.thenBy { it.bounds!!.left },
        ).any { it.requester.requestFocus() }

        val page = bookmark?.let { posterPages[it.page] }?.takeIf { it.active && it.route == key }
        val row = page?.rows?.firstOrNull { it.key == bookmark?.row && it.items.isNotEmpty() }
        if (bookmark != null && row != null) {
            val index = row.items.indexOf(bookmark.content).takeIf { it >= 0 }
                ?: bookmark.index.coerceIn(0, row.items.lastIndex)
            val ready = candidates().firstOrNull {
                it.poster?.let { item -> item.page == bookmark.page && item.row == row.key && item.index == index } == true
            }
            if (ready != null && ready.requester.requestFocus()) return true
            val scope = navigationScope
            if (scope != null) {
                if (contentFocusJob?.isActive == true) return true
                val source = focusedTarget
                val ownerRoute = activeRoute
                contentFocusJob = scope.launch {
                    explicitFocusTransfers++
                    try {
                        revealPosterRow(bookmark.page, row)
                        if (activeRoute != ownerRoute || (contentRoutes[requestedRoute] ?: requestedRoute) != key ||
                            focusedTarget !== source || page?.active != true || page.route != key) return@launch
                        if (!focusPoster(bookmark.page, row, index)) {
                            rememberedPosterFocus.remove(key)
                            fallback(includeDefault = true)
                        }
                    } finally { explicitFocusTransfers-- }
                }
                return true
            }
        }
        return fallback()
    }

    fun navigationTarget(route: Any, manager: FocusManager, role: RemoteNavigationRole = RemoteNavigationRole.Sidebar): RemoteFocusTarget? {
        val root = contentRoutes.entries.firstOrNull { it.value == route }?.key ?: route
        return targets.firstOrNull { it.route == root && it.manager === manager && it.role == role && it.sidebarEntry }
    }

    fun canEnterSidebar(): Boolean = !leftMovedDuringHold

    fun sidebarFocusBlocked(route: Any): Boolean =
        (preferContentEntry && contentEntryPending) ||
            // The bookmark exists before the retained page is reactivated and marks
            // restoration pending, so cover that first composition frame as well.
            posterPages.values.any { it.route == route && !it.active && it.origin != null } ||
            posterRestorationPending(route)

    fun exitKeyboardNavigation(discardPosterOrigins: Boolean = false) {
        keyboard = false
        resetHoldState()
        if (discardPosterOrigins) {
            posterPages.values.forEach { it.cancelRestoration(discardBookmark = true) }
        }
    }

    fun resetHoldState() {
        contentFocusJob?.cancel()
        rowMoveJob?.cancel()
        activeShelf?.stop()
        activeShelf = null
        cancelPosterNavigation()
        leftHeld = false
        leftMovedDuringHold = false
        arrowHeldKey = null
        streamSourceMovedDuringHold = false
    }

    fun onPreviewKeyEvent(event: KeyEvent): Boolean {
        if (event.type == KeyEventType.KeyDown && event.key != Key.DirectionLeft && event.key != Key.DirectionRight) {
            activeShelf?.stop()
            activeShelf = null
        }
        if (event.type == KeyEventType.KeyUp) remoteDirection(event.key)?.let { releasePosterDirection(it); activeShelf?.release(it) }
        if ((event.key == Key.Enter || event.key == Key.NumPadEnter) && !RemoteTextEditing.isTextInputFocused) {
            if (event.type == KeyEventType.KeyDown) {
                if (enterHeld) return true
                enterHeld = true
            } else enterHeld = false
        }
        val isArrowKey = event.key == Key.DirectionUp || event.key == Key.DirectionDown ||
            event.key == Key.DirectionLeft || event.key == Key.DirectionRight
        if (isArrowKey && !RemoteTextEditing.isTextInputFocused) {
            if (event.type == KeyEventType.KeyDown) {
                if (arrowHeldKey != event.key) {
                    arrowHeldKey = event.key
                    streamSourceMovedDuringHold = false
                }
            } else if (event.type == KeyEventType.KeyUp) {
                if (arrowHeldKey == event.key) {
                    arrowHeldKey = null
                    streamSourceMovedDuringHold = false
                }
            }
        } else if (event.type == KeyEventType.KeyDown && !RemoteTextEditing.isTextInputFocused) {
            arrowHeldKey = null
            streamSourceMovedDuringHold = false
        }
        if (event.key == Key.DirectionLeft && !RemoteTextEditing.isTextInputFocused) {
            if (event.type == KeyEventType.KeyDown) {
                if (!leftHeld) {
                    leftHeld = true
                    leftMovedDuringHold = false
                }
            } else if (event.type == KeyEventType.KeyUp) {
                leftHeld = false
                leftMovedDuringHold = false
            }
        } else if (event.type == KeyEventType.KeyDown && event.key != Key.DirectionLeft && !RemoteTextEditing.isTextInputFocused) {
            leftHeld = false
            leftMovedDuringHold = false
        }
        return false
    }

    fun restoreFocus(route: Any, manager: FocusManager): RemoteFocusRestoration {
        if (posterRestorationPending(route)) return RemoteFocusRestoration.Pending
        val contentRoute = contentRoutes[route] ?: route
        val bounds = rememberedBounds[contentRoute] ?: rememberedBounds[route]
        val candidates = targets.filter {
            (it.route == route || it.route == contentRoute) && it.manager === manager &&
                (!preferContentEntry || !it.role.isNavigation) && (
                it.initialFocus ||
                it.identity == rememberedFocus[route] ||
                it.bounds?.let { b -> b.width > 0 && b.height > 0 } == true
            )
        }
        val restored = candidates.sortedBy {
            when {
                it.identity == rememberedFocus[route] -> -1f
                it.route == contentRoute && it.identity == rememberedContentFocus[contentRoute] -> -0.75f
                rememberedFocus[route] == null && it.initialFocus -> -0.5f
                bounds != null && it.bounds != null -> (it.bounds!!.center - bounds.center).getDistanceSquared()
                else -> candidates.indexOf(it).toFloat()
            }
        }.any { it.requester.requestFocus() }
        return if (restored) RemoteFocusRestoration.Restored else RemoteFocusRestoration.Unavailable
    }

    fun moveFocus(route: Any, direction: FocusDirection, manager: FocusManager, sourceOverride: RemoteFocusTarget? = null): Boolean {
        val source = sourceOverride ?: focusedTarget ?: targets.firstOrNull { it.route == route && (it.initialFocus || it.identity == rememberedFocus[route]) }
        if (direction != FocusDirection.Up) return moveFocusFrom(source, route, direction, manager)
        // Nothing sits above the top bar row: a held Up stays on the tab it reached.
        if (source?.role == RemoteNavigationRole.TopBar) return true
        val moved = moveFocusFrom(source, route, direction, manager)
        // Entering the top bar row from below always lands on its entry (the selected top bar tab),
        // never on whichever tab sits above the source, such as the home content type pill.
        val landed = focusedTarget
        if (landed != null && landed !== source && landed.role == RemoteNavigationRole.TopBar && !landed.sidebarEntry) {
            navigationTarget(landed.route, landed.manager, RemoteNavigationRole.TopBar)?.requester?.requestFocus()
        }
        return moved
    }

    private fun moveFocusFrom(source: RemoteFocusTarget?, route: Any, direction: FocusDirection, manager: FocusManager): Boolean {
        if (source?.role == RemoteNavigationRole.TopBar && direction == FocusDirection.Down) {
            if (focusContent(route)) return true
            if (modalDepth > 0) {
                val targetRoute = contentRoutes[route] ?: route
                val targetId = rememberedContentFocus[targetRoute] ?: rememberedContentFocus[route]
                val modalCandidate = targets.firstOrNull {
                    (it.route == route || it.route == targetRoute) && it.identity == targetId && !it.role.isNavigation &&
                        it.bounds?.let { b -> b.width > 0 && b.height > 0 } == true
                } ?: targets.filter {
                    (it.route == route || it.route == targetRoute) && !it.role.isNavigation &&
                        it.bounds?.let { b -> b.width > 0 && b.height > 0 && b.top >= (source.bounds?.bottom ?: 0f) } == true
                }.minWithOrNull(compareBy<RemoteFocusTarget> { it.bounds!!.top }.thenBy { it.bounds!!.left })
                if (modalCandidate?.requester?.requestFocus() == true) return true
            }
        }
        // Cross the shell boundary explicitly: spatial search can miss a centered
        // top bar from a wide field or a separately scoped Settings pane.
        if (source != null && !source.role.isNavigation && source.role != RemoteNavigationRole.Back &&
            source.pageBoundary == null && direction == FocusDirection.Up && source.bounds != null &&
            contentViewports.none { it.route == route && it.manager === manager && it.state.canScrollBackward } &&
            targets.none {
                it !== source && it.route == route && it.manager === manager && !it.role.isNavigation &&
                    it.role != RemoteNavigationRole.Back && it.bounds?.let { bounds ->
                        bounds.width > 0 && bounds.height > 0 && bounds.center.y < source.bounds!!.top
                    } == true
            }) {
            if (navigationTarget(route, manager, RemoteNavigationRole.TopBar)?.requester?.requestFocus() == true) return true
        }
        if (source?.role == RemoteNavigationRole.SectionNavigation) {
            when (direction) {
                FocusDirection.Right -> return focusContent(route)
                FocusDirection.Left -> return navigationTarget(route, manager)?.requester?.requestFocus() == true
                FocusDirection.Up, FocusDirection.Down -> {
                    val siblings = targets.filter { it.route == route && it.manager === manager && it.role == source.role && it.bounds != null }
                        .sortedBy { it.bounds!!.top }
                    val next = siblings.getOrNull(siblings.indexOf(source) + if (direction == FocusDirection.Up) -1 else 1)
                    if (next == null && direction == FocusDirection.Up) {
                        navigationTarget(route, manager, RemoteNavigationRole.TopBar)?.requester?.requestFocus()
                    }
                    next?.requester?.requestFocus()
                    return true
                }
                else -> Unit
            }
        }
        val sectionEntry = navigationTarget(route, manager, RemoteNavigationRole.SectionNavigation)
        if (sectionEntry != null && source?.role?.isNavigation == false) {
            val before = source.bounds
            if (direction == FocusDirection.Left && before != null && targets.none {
                    it !== source && it.route == route && !it.role.isNavigation && it.bounds?.let { b ->
                        b.center.x < before.center.x && b.bottom > before.top && b.top < before.bottom
                    } == true
                }) return sectionEntry.requester.requestFocus()
            // Keep vertical traversal in the content pane, including lazy-list edges.
            if (direction == FocusDirection.Up || direction == FocusDirection.Down) {
                val moved = manager.moveFocus(direction)
                if (moved && direction == FocusDirection.Up && focusedTarget?.role == RemoteNavigationRole.TopBar) return true
                if (moved && (focusedTarget == null || focusedTarget?.role?.isNavigation == true || focusedTarget?.route != route)) {
                    source.requester.requestFocus()
                    return false
                }
                return moved
            }
        }
        val horizontal = direction == FocusDirection.Left || direction == FocusDirection.Right
        // Top bar rows (the bar and the home content type pill) step to the nearest top bar tab on the
        // same row; spatial search preferred hero content that overlaps horizontally.
        if (horizontal && source?.role == RemoteNavigationRole.TopBar) {
            val origin = source.bounds
            val next = if (origin == null) null else targets.filter {
                it !== source && it.route == route && it.manager === manager && it.role == RemoteNavigationRole.TopBar &&
                    it.bounds?.let { b ->
                        // Wholly beyond the source edge, so a target nested in a tab (the profile avatar) isn't a step.
                        b.width > 0 && b.height > 0 && b.bottom > origin.top && b.top < origin.bottom &&
                            if (direction == FocusDirection.Left) b.right <= origin.left + 1f else b.left >= origin.right - 1f
                    } == true
            }.minByOrNull {
                val b = it.bounds!!
                if (direction == FocusDirection.Left) origin.left - b.right else b.left - origin.right
            }
            if (next?.requester?.requestFocus() == true) return true
        }
        if (horizontal && source?.verticalOnly == true) return true
        if ((direction == FocusDirection.Up || direction == FocusDirection.Down) && source?.verticalGroup != null) {
            val origin = source.bounds
            val next = targets.filter { candidate ->
                candidate !== source && candidate.route == route && candidate.manager === manager &&
                    candidate.verticalGroup === source.verticalGroup && candidate.bounds?.let { bounds ->
                        origin != null && if (direction == FocusDirection.Up) bounds.center.y < origin.center.y
                            else bounds.center.y > origin.center.y
                    } == true
            }.minByOrNull { kotlin.math.abs(it.bounds!!.center.y - origin!!.center.y) }
            if (next?.requester?.requestFocus() == true) return true
        }
        if (source?.pageBoundary != null) return movePageFocus(source, direction)
        source?.let { moveControlFocus(it, direction) }?.let { return it }
        val isSourceSidebar = source?.role == RemoteNavigationRole.Sidebar
        val isSourceTopBar = source?.role == RemoteNavigationRole.TopBar
        val isSourceStreamSource = source?.role == RemoteNavigationRole.StreamSource
        val sidebarEntry = navigationTarget(route, manager)
        if (isSourceSidebar && direction == FocusDirection.Right) {
            if (focusContent(route, fromSidebar = true)) return true
        }
        val restoreDestinationRow = !horizontal && route in rowMemoryRoutes
        if (restoreDestinationRow) explicitFocusTransfers++
        val moved = try { manager.moveFocus(direction) }
            finally { if (restoreDestinationRow) explicitFocusTransfers-- }
        if (moved && horizontal && focusedTarget?.verticalOnly == true && focusedTarget !== source) {
            source?.requester?.requestFocus()
        } else if (moved && focusedTarget != null && focusedTarget !== source) {
            val destination = focusedTarget
            val isDestinationSidebar = destination?.role == RemoteNavigationRole.Sidebar
            val isDestinationStreamSource = destination?.role == RemoteNavigationRole.StreamSource
            if (!isSourceSidebar && isDestinationSidebar) {
                if (direction != FocusDirection.Left || !canEnterSidebar()) {
                    source?.requester?.requestFocus()
                    return false
                }
                if (sidebarEntry != null && destination !== sidebarEntry) {
                    return sidebarEntry.requester.requestFocus()
                }
            }
            if (isSourceStreamSource && !isDestinationStreamSource) {
                if (streamSourceMovedDuringHold) {
                    source?.requester?.requestFocus()
                    return false
                }
            }
            if (!isSourceSidebar && !isDestinationSidebar && direction == FocusDirection.Left) {
                leftMovedDuringHold = true
            }
            if (isSourceStreamSource && isDestinationStreamSource) {
                streamSourceMovedDuringHold = true
            }
            if (restoreDestinationRow && destination != null) {
                if (destination.rowKey != source?.rowKey) requestRowFocus(destination) else rememberRow(destination)
            }
            return true
        }
        val origin = source?.bounds ?: return moved
        val candidates = targets.filter {
            it.route == route && it.manager === manager && it !== source && (!horizontal || !it.verticalOnly) && it.bounds?.let { b -> b.width > 0 && b.height > 0 } == true &&
                (!isSourceStreamSource || !streamSourceMovedDuringHold || it.role == RemoteNavigationRole.StreamSource)
        }
        val fallback = when {
            isSourceSidebar -> when (direction) {
                FocusDirection.Up -> candidates.filter { it.role == RemoteNavigationRole.Sidebar && it.bounds!!.center.y < origin.center.y }
                FocusDirection.Down -> candidates.filter { it.role == RemoteNavigationRole.Sidebar && it.bounds!!.center.y > origin.bottom }
                FocusDirection.Right -> candidates.filter { it.role != RemoteNavigationRole.Sidebar }
                else -> emptyList()
            }
            direction == FocusDirection.Up -> candidates.filter {
                it.role != RemoteNavigationRole.Sidebar && it.bounds!!.center.y < origin.center.y && (
                    it.role == RemoteNavigationRole.Back ||
                    isSourceStreamSource ||
                    (it.bounds!!.right > origin.left - origin.width && it.bounds!!.left < origin.right + origin.width)
                )
            }
            direction == FocusDirection.Left -> candidates.filter {
                it.bounds!!.center.x < origin.center.x && (
                    (it.role == RemoteNavigationRole.Sidebar && !isSourceSidebar && canEnterSidebar()) ||
                    (it.role != RemoteNavigationRole.Sidebar && kotlin.math.abs(it.bounds!!.center.y - origin.center.y) < maxOf(origin.height, it.bounds!!.height) * 2.5f)
                )
            }
            direction == FocusDirection.Right -> candidates.filter {
                it.role != RemoteNavigationRole.Sidebar && it.bounds!!.center.x > origin.center.x &&
                    kotlin.math.abs(it.bounds!!.center.y - origin.center.y) < maxOf(origin.height, it.bounds!!.height) * 2.5f
            }
            source?.role == RemoteNavigationRole.Back && (direction == FocusDirection.Down || direction == FocusDirection.Right) ->
                candidates.filter { it.role != RemoteNavigationRole.Back && it.role != RemoteNavigationRole.Sidebar }
            direction == FocusDirection.Down -> candidates.filter {
                it.role != RemoteNavigationRole.Sidebar && it.bounds!!.center.y > origin.center.y && it.bounds!!.bottom > origin.bottom
            }
            else -> emptyList()
        }
        return fallback.sortedBy { candidate ->
            if (source?.role == RemoteNavigationRole.Back && candidate.initialFocus) -1f
            else if (((isSourceSidebar && direction == FocusDirection.Right) || (isSourceTopBar && direction == FocusDirection.Down)) &&
                candidate.identity == (rememberedContentFocus[route] ?: rememberedFocus[route])) -1f
            else {
                val b = candidate.bounds!!
                when (direction) {
                    FocusDirection.Up -> {
                        val dy = (origin.top - b.bottom).coerceAtLeast(0f)
                        val dx = kotlin.math.abs(b.center.x - origin.center.x)
                        dy * 1000f + dx
                    }
                    FocusDirection.Down -> {
                        val dy = (b.top - origin.bottom).coerceAtLeast(0f)
                        val dx = kotlin.math.abs(b.center.x - origin.center.x)
                        dy * 1000f + dx
                    }
                    FocusDirection.Left -> {
                        if (candidate.role == RemoteNavigationRole.Sidebar) {
                            500000f + kotlin.math.abs(b.center.y - origin.center.y)
                        } else {
                            val dx = (origin.left - b.right).coerceAtLeast(0f)
                            val dy = kotlin.math.abs(b.center.y - origin.center.y)
                            dx * 1000f + dy
                        }
                    }
                    FocusDirection.Right -> {
                        val dx = (b.left - origin.right).coerceAtLeast(0f)
                        val dy = kotlin.math.abs(b.center.y - origin.center.y)
                        dx * 1000f + dy
                    }
                    else -> (b.center - origin.center).getDistanceSquared()
                }
            }
        }.any { spatialCandidate ->
            val candidate = if (!isSourceSidebar && spatialCandidate.role == RemoteNavigationRole.Sidebar) {
                sidebarEntry ?: spatialCandidate
            } else spatialCandidate
            val requested = if (restoreDestinationRow && candidate.rowKey != source?.rowKey) requestRowFocus(candidate)
                else candidate.requester.requestFocus()
            if (requested) {
                if (!isSourceSidebar && candidate.role != RemoteNavigationRole.Sidebar && direction == FocusDirection.Left) {
                    leftMovedDuringHold = true
                }
                if (isSourceStreamSource && candidate.role == RemoteNavigationRole.StreamSource) {
                    streamSourceMovedDuringHold = true
                }
            }
            requested
        } || (moved && focusedTarget != null && focusedTarget !== source)
    }
}

internal enum class RemoteNavigationRole { Default, Back, Sidebar, TopBar, SectionNavigation, StreamSource, PageSwitch;
    val isNavigation get() = this == Sidebar || this == TopBar || this == SectionNavigation
}

internal class RemoteFocusTarget(val route: Any, val identity: Int, val requester: FocusRequester, val initialFocus: Boolean, val role: RemoteNavigationRole, val manager: FocusManager, val sidebarEntry: Boolean = false) {
    var rowKey: Int? = null
    var verticalOnly: Boolean = false
    var verticalGroup: Any? = null
    var pageBoundary: RemoteNavigationPageBoundary? = null
    var shelfItem: PosterShelfItem? = null
    var poster: PosterNavigationItem? = null
    var controlRow: RemoteControlRow? = null
    var bounds by mutableStateOf<Rect?>(null)
    var visibleBounds: Rect? = null
    var focused by mutableStateOf(false)
    var reveal: suspend () -> Unit = {}
    var openContextMenu: (() -> Unit)? = null
}

internal val LocalRemoteNavigationRole = staticCompositionLocalOf { RemoteNavigationRole.Default }
internal val LocalRemoteVerticalNavigationGroup = staticCompositionLocalOf<Any?> { null }
internal val LocalRemoteFocusOutlineColor = staticCompositionLocalOf<Color?> { null }
internal val LocalRemoteNavigation = staticCompositionLocalOf<RemoteNavigationSession?> { null }
internal val LocalRemoteRoute = staticCompositionLocalOf<Any> { Unit }
internal val LocalRemotePlatformFocus = staticCompositionLocalOf<() -> Unit> { {} }
internal val LocalRemoteHiddenPointerIcon = staticCompositionLocalOf<PointerIcon?> { null }
internal val LocalRemoteCursorHidden = staticCompositionLocalOf<State<Boolean>?> { null }

internal val isRemoteKeyboardNavigationActive: Boolean
    @Composable get() = LocalRemoteNavigation.current?.keyboard == true

/** Hover styling stays inactive until real mouse motion restores mouse mode. */
@Composable
internal fun InteractionSource.collectIsRemoteHoveredAsState(): State<Boolean> {
    val hovered = collectIsHoveredAsState()
    return hovered.remotePointerHover()
}

/** Raw pointer hover masked the same way as [collectIsRemoteHoveredAsState]. */
@Composable
internal fun State<Boolean>.remotePointerHover(): State<Boolean> {
    val session = LocalRemoteNavigation.current
    val remoteCursorHidden = LocalRemoteCursorHidden.current
    return remember(this, session, remoteCursorHidden) {
        derivedStateOf { value && session?.keyboard != true && remoteCursorHidden?.value != true }
    }
}

internal fun Modifier.remoteNavigationPointerIcon(): Modifier = composed {
    val icon = LocalRemoteHiddenPointerIcon.current
    val session = LocalRemoteNavigation.current
    val remoteCursorHidden = LocalRemoteCursorHidden.current
    if (icon != null && (session != null || remoteCursorHidden != null)) {
        val hidden = session?.keyboard == true || remoteCursorHidden?.value == true
        // Keep the hover node attached so a stationary cursor updates immediately on key input.
        this.pointerHoverIcon(if (hidden) icon else PointerIcon.Default, overrideDescendants = hidden)
    } else this
}

internal fun Modifier.excludeFromRemoteNavigation(): Modifier = composed {
    if (LocalRemoteNavigation.current == null) this else this.focusProperties { canFocus = false }
}

/** The desktop key entry point can recover even when no Compose target owns focus. */
internal object RemoteNavigationDispatcher {
    private data class Registration(
        val recover: (Boolean) -> Boolean,
        val exitKeyboardNavigation: (Boolean) -> Unit,
        val cancelHeld: () -> Unit,
        val openContextMenu: () -> Unit,
    )
    private val handlers = mutableListOf<Registration>()
    fun register(handler: (Boolean) -> Boolean, exitKeyboardNavigation: (Boolean) -> Unit, cancelHeld: () -> Unit, openContextMenu: () -> Unit) {
        handlers += Registration(handler, exitKeyboardNavigation, cancelHeld, openContextMenu)
    }
    fun unregister(handler: (Boolean) -> Boolean) { handlers.removeAll { it.recover === handler } }
    fun recoverFocus(force: Boolean = false): Boolean = handlers.lastOrNull()?.recover?.invoke(force) ?: false
    fun exitKeyboardNavigation(discardPosterOrigins: Boolean = false) {
        handlers.lastOrNull()?.exitKeyboardNavigation?.invoke(discardPosterOrigins)
    }
    fun openContextMenu() { handlers.lastOrNull()?.openContextMenu?.invoke() }
    fun focusLost() { handlers.lastOrNull()?.cancelHeld?.invoke() }
    val isEnabled: Boolean get() = handlers.isNotEmpty()
}

/** Retained outgoing entries must neither claim focus nor write focus memory for the incoming route. */
@Composable
internal fun RemoteNavigationEntry(routeKey: Any, active: Boolean, content: @Composable () -> Unit) {
    if (!isDesktop) { content(); return }
    CompositionLocalProvider(
        LocalRemoteRoute provides routeKey,
        LocalScreenActive provides (active && LocalScreenActive.current),
    ) {
        Box(Modifier.fillMaxSize().then(if (active) Modifier else Modifier.focusProperties { canFocus = false })) {
            content()
        }
    }
}

/** Internal pages share the shell, but must keep independent content bookmarks. */
@Composable
internal fun RemoteNavigationContentScope(page: Any, content: @Composable () -> Unit) {
    val session = LocalRemoteNavigation.current
    val parent = LocalRemoteRoute.current
    val route = remember(parent, page) { parent to page }
    val active = LocalScreenActive.current
    DisposableEffect(session, parent, route, active) {
        if (active) session?.contentRoutes?.set(parent, route)
        onDispose {
            if (session?.contentRoutes?.get(parent) == route) {
                session.contentRoutes.remove(parent)
                session.contentFocusJob?.cancel()
            }
        }
    }
    LaunchedEffect(session, route, active) {
        if (session == null || !active || !session.keyboard) return@LaunchedEffect
        withFrameNanos { }
        // Selecting Settings from the sidebar keeps shell focus. Changing a section
        // from content leaves no focused target and restores that section instead.
        snapshotFlow { session.modalDepth }.first { it == 0 }
        if (session.focusedTarget?.focused == true) return@LaunchedEffect
        withTimeoutOrNull(750) {
            snapshotFlow { session.targets.any { it.route == route && it.bounds != null } }.first { it }
        }
        session.focusContent(route)
    }
    CompositionLocalProvider(LocalRemoteRoute provides route, content = content)
}

/** Native menus own their scene; background recovery must wait for their exact opener. */
@Composable
internal fun RemoteNavigationPopupFocus(expanded: Boolean, requester: FocusRequester) {
    val session = LocalRemoteNavigation.current ?: return
    val route = LocalRemoteRoute.current
    val active = LocalScreenActive.current
    var opener by remember { mutableStateOf<RemoteFocusTarget?>(null) }
    var ownerRoute by remember { mutableStateOf<Any?>(null) }
    var generation by remember { mutableStateOf(0) }
    var ownerDepth by remember { mutableStateOf(0) }
    var releaseJob by remember { mutableStateOf<Job?>(null) }
    DisposableEffect(expanded, session) {
        if (expanded) {
            opener = session.focusedTarget
            ownerRoute = session.activeRoute
            generation = session.inputGeneration
            ownerDepth = session.modalDepth
            session.modalDepth++
            session.contentFocusJob?.cancel()
        }
        onDispose {
            if (expanded) {
                val scope = session.navigationScope
                if (scope == null) session.modalDepth-- else releaseJob = scope.launch {
                    // A native popup layer is removed after composition disposal.
                    withFrameNanos { }
                    session.modalDepth--
                }
            }
        }
    }
    LaunchedEffect(expanded, active, route) {
        if (expanded || !active || opener == null) return@LaunchedEffect
        withFrameNanos { }
        releaseJob?.join()
        if (session.keyboard && session.modalDepth == ownerDepth && session.activeRoute == ownerRoute &&
            session.inputGeneration == generation && opener in session.targets) {
            requester.requestFocus()
        }
        opener = null
    }
}

@Composable
internal fun RemoteNavigationDisabled(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalRemoteNavigation provides null, content = content)
}

/** Editing gets first refusal before the desktop AWT back dispatcher pops a route. */
internal object RemoteTextEditing {
    private val editors = mutableListOf<() -> Unit>()
    private val focusedFields = mutableMapOf<Any, () -> Boolean>()
    val isEditing: Boolean get() = editors.isNotEmpty()
    val isTextInputFocused: Boolean get() = focusedFields.values.any { it() }
    fun focusField(owner: Any, isActive: () -> Boolean = { true }) { focusedFields[owner] = isActive }
    fun blurField(owner: Any) { focusedFields.remove(owner) }
    fun register(exit: () -> Unit) { editors += exit }
    fun unregister(exit: () -> Unit) { editors -= exit }
    fun dispatchBack(): Boolean {
        val exit = editors.lastOrNull() ?: return false
        exit()
        return true
    }
}

/** Also used by custom PIN inputs, whose Backspace handling must take precedence over navigation. */
internal fun Modifier.remoteTextInputGuard(): Modifier = composed {
    val owner = remember { Any() }
    val active by rememberUpdatedState(LocalScreenActive.current)
    val inputLayer by rememberUpdatedState(LocalAppOverlayInputLayer.current)
    val windowInfo = androidx.compose.ui.platform.LocalWindowInfo.current
    // Check native window focus at key-dispatch time, without waiting for recomposition.
    val acceptsInput = remember(windowInfo) {
        { active && windowInfo.isWindowFocused && inputLayer === AppOverlayInputLayers.current }
    }
    DisposableEffect(Unit) { onDispose { RemoteTextEditing.blurField(owner) } }
    this.onFocusChanged {
        if (it.isFocused) RemoteTextEditing.focusField(owner, acceptsInput) else RemoteTextEditing.blurField(owner)
    }
}

internal fun remoteDirection(key: Key): FocusDirection? = when (key) {
    Key.DirectionLeft -> FocusDirection.Left
    Key.DirectionRight -> FocusDirection.Right
    Key.DirectionUp -> FocusDirection.Up
    Key.DirectionDown -> FocusDirection.Down
    else -> null
}

/** A desktop-only boundary; excluded screens inherit a null session. */
@Composable
internal fun RemoteNavigationHost(
    enabled: Boolean,
    restorationKey: Any = Unit,
    modifier: Modifier = Modifier,
    backspaceEnabled: Boolean = enabled,
    preferContentEntry: Boolean = false,
    requireInitialContentFocus: Boolean = false,
    preserveNavigationFocus: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    if (isDesktop) {
        BindPlatformBackInput()
        BindAppBackspaceNavigation(backspaceEnabled)
    }
    val keyboardNavigationEnabled by com.nuvio.app.features.settings.KeyboardNavigationSettings.enabled.collectAsState()
    val navigationEnabled = enabled && isDesktop && keyboardNavigationEnabled
    val session = remember { RemoteNavigationSession() }
    val retainedNavigationFocus = remember(navigationEnabled, restorationKey, preserveNavigationFocus) {
        session.focusedTarget?.takeIf {
            preserveNavigationFocus && it.focused &&
                (it.role == RemoteNavigationRole.Sidebar || it.role == RemoteNavigationRole.TopBar)
        }?.requester
    }
    SideEffect {
        if (session.activeRoute != restorationKey) {
            session.contentFocusJob?.cancel()
            session.activeRoute = restorationKey
        }
    }
    SideEffect { session.preferContentEntry = preferContentEntry }
    val navigationScope = rememberCoroutineScope()
    SideEffect { session.navigationScope = navigationScope }
    val focusManager = LocalFocusManager.current
    val rootFocus = remember { FocusRequester() }
    var rootFocused by remember { mutableStateOf(false) }
    var hostHasFocus by remember { mutableStateOf(false) }
    val platformFocus = LocalRemotePlatformFocus.current
    val recoverFocus by rememberUpdatedState<(Boolean) -> Boolean> { force ->
        if (session.modalDepth > 0 || RemoteTextEditing.isTextInputFocused) false
        else if (session.contentEntryPending) true
        else if (session.interruptPosterRestoration(restorationKey, focusManager)) true
        else if (session.enterVisibleViewport(restorationKey, focusManager)) true
        else if (hostHasFocus && !force && session.focusedTarget != null) false else {
            session.keyboard = true
            rootFocus.requestFocus()
            if (session.restoreFocus(restorationKey, focusManager) == RemoteFocusRestoration.Unavailable && !preferContentEntry) focusManager.moveFocus(FocusDirection.Next)
            true
        }
    }
    DisposableEffect(navigationEnabled) {
        // Preserve input mode while playback temporarily disables this host. Mouse motion
        // resets it below; returning from keyboard-launched playback restores selection.
        session.resetHoldState()
        session.enterHeld = false
        val handler: (Boolean) -> Boolean = { recoverFocus(it) }
        if (navigationEnabled) RemoteNavigationDispatcher.register(
            handler,
            exitKeyboardNavigation = session::exitKeyboardNavigation,
            cancelHeld = session::resetHoldState,
            openContextMenu = {
                session.focusedTarget?.takeIf { it.focused }?.openContextMenu?.let { open ->
                    session.keyboard = true
                    session.resetHoldState()
                    open()
                }
            },
        )
        onDispose { session.cancelPosterNavigation(); RemoteNavigationDispatcher.unregister(handler) }
    }
    LaunchedEffect(navigationEnabled, restorationKey) {
        if (navigationEnabled) {
            session.contentEntryPending = preferContentEntry
            // Tab disposal and native player teardown can clear focus after composition.
            withFrameNanos { }
            if (preserveNavigationFocus && session.focusedTarget?.let {
                    it.focused && (it.route == restorationKey || it.route == session.contentRoutes[restorationKey])
                } == true) return@LaunchedEffect
            if (retainedNavigationFocus?.requestFocus() == true) return@LaunchedEffect
            if (session.focusedTarget?.let {
                    !preferContentEntry && !session.sidebarFocusBlocked(restorationKey) &&
                        it.route == restorationKey && it.role == RemoteNavigationRole.Sidebar && it.focused
                } == true) return@LaunchedEffect
            platformFocus()
            rootFocus.requestFocus()
            if (session.keyboard) {
                if (preferContentEntry) {
                    snapshotFlow {
                        session.targets.any {
                            (it.route == restorationKey || it.route == session.contentRoutes[restorationKey]) && !it.role.isNavigation &&
                                it.role != RemoteNavigationRole.Back && it.bounds != null &&
                                (!requireInitialContentFocus || it.initialFocus)
                        }
                    }.first { it }
                }
                if (session.keyboard) session.restoreFocus(restorationKey, focusManager)
            }
            session.contentEntryPending = false
        }
    }
    CompositionLocalProvider(
        LocalRemoteNavigation provides session.takeIf { navigationEnabled },
        LocalRemoteRoute provides restorationKey,
    ) {
        RemoteNavigationHoverPolicy {
        RemoteNavigationRevealPolicy {
            Box(
                modifier = modifier.fillMaxSize().then(
                    if (navigationEnabled) Modifier
                        .onGloballyPositioned { session.hostBounds = it.boundsInRoot() }
                        .remoteNavigationPointerIcon()
                        .pointerInput(session, restorationKey) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    if (event.type == PointerEventType.Press || event.type == PointerEventType.Scroll) {
                                        session.inputGeneration++
                                        session.keyboard = false
                                        session.resetHoldState()
                                        if (event.type == PointerEventType.Scroll && session.modalDepth == 0) session.manualScroll(restorationKey)
                                        if (event.type == PointerEventType.Press && session.modalDepth == 0) {
                                            session.focusTransferReason = RemoteFocusTransferReason.Navigation
                                            session.posterPages.values.filter { it.route == restorationKey && it.active }
                                                .forEach { it.cancelRestoration(discardBookmark = true) }
                                        }
                                    }
                                }
                            }
                        }
                        .onPreviewKeyEvent {
                            if (it.type == KeyEventType.KeyDown) session.inputGeneration++
                            if (session.contentEntryPending && session.modalDepth == 0 &&
                                (remoteDirection(it.key) != null || it.key == Key.Enter || it.key == Key.NumPadEnter || it.key == Key.Tab)) {
                                if (it.type == KeyEventType.KeyDown) session.keyboard = true
                                session.onPreviewKeyEvent(it)
                                return@onPreviewKeyEvent true
                            }
                            if (it.type == KeyEventType.KeyDown &&
                                (remoteDirection(it.key) != null || it.key == Key.Enter || it.key == Key.NumPadEnter || it.key == Key.Tab) &&
                                session.modalDepth == 0 && !RemoteTextEditing.isTextInputFocused) {
                                if (remoteDirection(it.key) != null &&
                                    (session.interruptPosterRestoration(restorationKey, focusManager) ||
                                        session.enterVisibleViewport(restorationKey, focusManager))) return@onPreviewKeyEvent true
                                session.focusTransferReason = RemoteFocusTransferReason.Navigation
                            }
                            if (session.onPreviewKeyEvent(it)) return@onPreviewKeyEvent true
                            if (it.type == KeyEventType.KeyDown && !RemoteTextEditing.isEditing &&
                                (remoteDirection(it.key) != null || it.key == Key.Enter || it.key == Key.NumPadEnter || it.key == Key.Tab)) session.keyboard = true
                            false
                        }
                        .onKeyEvent {
                            val direction = remoteDirection(it.key)
                            if (direction != null) {
                                if (it.type == KeyEventType.KeyDown) {
                                    session.keyboard = true
                                    if (!session.contentEntryPending && (!rootFocused || session.restoreFocus(restorationKey, focusManager) == RemoteFocusRestoration.Unavailable)) {
                                        if (preferContentEntry && rootFocused) return@onKeyEvent true
                                        focusManager.moveFocus(if (rootFocused) FocusDirection.Next else direction)
                                    }
                                }
                                true
                            } else false
                        }
                        .focusRequester(rootFocus)
                        .onFocusChanged { rootFocused = it.isFocused; hostHasFocus = it.hasFocus }
                        .focusable()
                    else Modifier,
                ),
            ) { content() }
        }
        }
    }
}

/** Attach before an existing clickable/focusable modifier; never adds a duplicate focus stop. */
internal fun Modifier.remoteNavigationTarget(
    textField: Boolean = false,
    adjustable: Boolean = false,
    shape: Shape = RoundedCornerShape(NuvioTokens.Radius.md),
    initialFocus: Boolean = false,
    sidebarEntry: Boolean = false,
    role: RemoteNavigationRole? = null,
    focusOutlineColor: Color? = null,
    onEditingChange: ((Boolean) -> Unit)? = null,
    onSelect: (() -> Unit)? = null,
    onContext: (() -> Unit)? = null,
    insetFocusOutline: Boolean = false,
    verticalOnly: Boolean = false,
    focusOutlineWidth: Dp = 2.dp,
    typeToEdit: Boolean = false,
    // Draws the ring this far outside the bounds so it reads on light fills; the caller must sit outside any clip.
    focusOutlineOutset: Dp = 0.dp,
): Modifier = composed {
    val guardedModifier = if (textField) this.remoteTextInputGuard() else this
    val session = LocalRemoteNavigation.current ?: return@composed guardedModifier
    if (!LocalScreenActive.current) return@composed this.focusProperties { canFocus = false }
    val route = LocalRemoteRoute.current
    val identity = currentCompositeKeyHash
    val focusManager = LocalFocusManager.current
    val requester = remember { FocusRequester() }
    val effectiveRole = role ?: LocalRemoteNavigationRole.current
    val target = remember(route, identity, initialFocus, effectiveRole, focusManager, sidebarEntry) { RemoteFocusTarget(route, identity, requester, initialFocus, effectiveRole, focusManager, sidebarEntry) }
    val shelfItem = LocalPosterShelfItem.current
    val poster = LocalPosterNavigationItem.current
    val pageBoundary = LocalRemoteNavigationPageBoundary.current
    val controlRow = LocalRemoteControlRow.current
    val verticalGroup = LocalRemoteVerticalNavigationGroup.current
    SideEffect { target.poster = poster; target.pageBoundary = pageBoundary; target.shelfItem = shelfItem; target.controlRow = controlRow }
    SideEffect { target.verticalOnly = verticalOnly }
    SideEffect { target.verticalGroup = verticalGroup }
    val bringIntoView = remember { BringIntoViewRequester() }
    SideEffect { target.reveal = { bringIntoView.bringIntoView() } }
    val scope = rememberCoroutineScope()
    val margin = with(LocalDensity.current) { NuvioTokens.Space.s64.toPx() }
    val longPressTimeout = LocalViewConfiguration.current.longPressTimeoutMillis
    val select by rememberUpdatedState(onSelect)
    val context by rememberUpdatedState(onContext)
    SideEffect { target.openContextMenu = onContext }
    val editingCallback by rememberUpdatedState(onEditingChange)
    var enterJob by remember { mutableStateOf<Job?>(null) }
    var held by remember { mutableStateOf(false) }
    var longSelected by remember { mutableStateOf(false) }
    DisposableEffect(Unit) { onDispose { enterJob?.cancel() } }
    var focused by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    var enteringEdit by remember { mutableStateOf(false) }
    val accent = MaterialTheme.nuvio.colors.accent
    val outlineColor = focusOutlineColor ?: LocalRemoteFocusOutlineColor.current ?: accent
    // Focus and key handling change immediately; only the contour eases in drawing.
    val motionProfile = rememberNavigationMotionProfile()
    val focusOutlineAlpha = animateFloatAsState(
        targetValue = if (focused && session.keyboard) 1f else 0f,
        animationSpec = tween(
            durationMillis = motionProfile.duration(if (focused && session.keyboard) NuvioTokens.Motion.fastMillis else NuvioTokens.Motion.fastMillis / 2),
            easing = NuvioTokens.Motion.standard,
        ),
        label = "remote_focus_outline",
    )
    val exitEditing = remember {
        {
            requester.freeFocus()
            editing = false
            editingCallback?.invoke(false)
            session.keyboard = true
        }
    }
    DisposableEffect(focused && editing) {
        if (focused && editing) RemoteTextEditing.register(exitEditing)
        onDispose { RemoteTextEditing.unregister(exitEditing) }
    }
    if (textField) PlatformBackHandler(enabled = focused && editing, onBack = exitEditing)
    DisposableEffect(target) {
        session.targets += target
        // Tab changes replace the route target while its sidebar focus node survives.
        // Rebind that focus before route restoration can select an older sidebar item.
        if (focused && effectiveRole.isNavigation && !session.preferContentEntry &&
            !session.sidebarFocusBlocked(route)) {
            target.focused = true
            session.focusedTarget = target
            session.rememberedFocus[route] = identity
            session.rememberedBounds.remove(route)
        }
        onDispose {
            session.targets -= target
            if (session.focusedTarget === target) session.focusedTarget = null
        }
    }
    LaunchedEffect(route) {
        // The host preserves the actual navigation node. A remembered sidebar
        // identity can belong to the item used to leave this page last time.
        if (effectiveRole.isNavigation) return@LaunchedEffect
        val navigationRoute = session.contentRoutes.entries.firstOrNull { it.value == route }?.key ?: route
        if (session.focusedTarget?.let {
                it.focused && it.route == navigationRoute &&
                    it.role.isNavigation
            } == true) return@LaunchedEffect
        if (session.keyboard && !session.explicitFocusTransfer && !session.posterRestorationPending(route) &&
            session.rememberedFocus[route] == identity) requester.requestFocus()
    }
    LaunchedEffect(focused, session.keyboard, session.focusTransferReason) {
        if (focused && session.keyboard && session.focusTransferReason != RemoteFocusTransferReason.ViewportEntry &&
            !session.explicitFocusTransfer && !initialFocus && effectiveRole != RemoteNavigationRole.Back && effectiveRole != RemoteNavigationRole.Sidebar) {
            if (shelfItem != null) {
                // Horizontal reveal belongs to the shelf; retain page-level vertical reveal.
                if (poster == null) {
                    bringIntoView.bringIntoView(target.bounds?.let { Rect(0f, -margin, it.width, it.height + margin) })
                }
                session.posterPages[poster?.page]?.let { page ->
                    page.rows.firstOrNull { it.key == poster?.row }?.let { session.revealPosterRow(poster!!.page, it) }
                }
            } else if (poster?.role == PosterTargetRole.Poster && (poster.page == "home" || poster.page == "collection")) {
                // Let native focus scrolling retain its velocity across key repeats.
                // Correct the padded edge only after that reveal completes.
                bringIntoView.bringIntoView()
                session.revealHorizontallyFocusedPoster(poster)
            } else if (poster?.role == PosterTargetRole.Poster) {
                session.posterPages[poster.page]?.let { page ->
                    page.rows.firstOrNull { it.key == poster.row }?.let { session.revealPosterRow(poster.page, it) }
                }
            } else {
                bringIntoView.bringIntoView(target.bounds?.let { Rect(0f, -margin, it.width, it.height + margin) })
            }
        }
    }
    guardedModifier
        .modifierLocalConsumer { target.rowKey = LocalRemoteRow.current }
        .focusProperties {
            if (effectiveRole == RemoteNavigationRole.Sidebar && session.sidebarFocusBlocked(route)) canFocus = false
        }
        .remoteNavigationPointerIcon()
        .focusRequester(requester)
        .bringIntoViewRequester(bringIntoView)
        .onGloballyPositioned { coordinates ->
            val position = coordinates.positionInRoot()
            target.bounds = Rect(position.x, position.y, position.x + coordinates.size.width, position.y + coordinates.size.height)
            target.visibleBounds = coordinates.boundsInRoot()
            if (focused) session.rememberedBounds[route] = target.bounds!!
        }
        .onFocusChanged {
            val hasChildTargetFocused = it.hasFocus && session.targets.any { other ->
                other !== target && other.route == route && (other.focused || other.requester === session.lastFocused)
            }
            val isTargetFocused = it.isFocused || (it.hasFocus && !hasChildTargetFocused)
            focused = isTargetFocused
            target.focused = isTargetFocused
            if (isTargetFocused) {
                session.targets.filter { other ->
                    other !== target && other.route == route && other.focused &&
                        other.bounds?.let { ob -> target.bounds?.let { tb -> ob.contains(tb.center) } } == true
                }.forEach { parent ->
                    parent.focused = false
                }
                session.focusedTarget = target
                session.rememberedFocus[route] = identity
                // The shell restores the last actual owner (content or navigation),
                // while each section retains its own content destination separately.
                session.contentRoutes.entries.firstOrNull { it.value == route }?.key?.let { parent ->
                    session.rememberedFocus[parent] = identity
                }
                if (!effectiveRole.isNavigation) {
                    session.rememberedContentFocus[route] = identity
                    val posterItem = target.poster
                    if (posterItem != null && posterItem.role == PosterTargetRole.Poster) {
                        session.rememberedPosterFocus[route] = posterItem
                    } else {
                        session.rememberedPosterFocus.remove(route)
                    }
                }
                session.lastFocused = requester
                if (!session.explicitFocusTransfer) session.rememberRow(target)
                target.bounds?.let { session.rememberedBounds[route] = it }
            }
            else {
                if (session.focusedTarget === target) session.focusedTarget = null
                enterJob?.cancel()
                held = false
                if (editing) {
                    editing = false
                    editingCallback?.invoke(false)
                }
                enteringEdit = false
            }
        }
        .pointerInput(textField) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    if (event.type == PointerEventType.Press || event.type == PointerEventType.Scroll) {
                        session.keyboard = false
                        session.resetHoldState()
                    }
                    if (textField && event.type == PointerEventType.Press) {
                        editing = true
                        editingCallback?.invoke(true)
                    }
                }
            }
        }
        .onPreviewKeyEvent { event ->
            session.onPreviewKeyEvent(event)
            val direction = remoteDirection(event.key)
            if (poster != null && event.type == KeyEventType.KeyDown && (event.key == Key.Enter || event.key == Key.NumPadEnter)) {
                session.cancelPosterNavigation(poster.page)
            }
            if (!editing && event.type == KeyEventType.KeyDown &&
                (direction != null || event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Tab)) session.keyboard = true
            if (textField && focused && session.focusedTarget === target && editing &&
                event.type == KeyEventType.KeyDown && (direction == FocusDirection.Up || direction == FocusDirection.Down)) {
                exitEditing()
            }
            when {
                !textField && onSelect != null && (event.key == Key.Enter || event.key == Key.NumPadEnter) -> {
                    if (event.type == KeyEventType.KeyDown && !held) {
                        held = true
                        longSelected = false
                        enterJob = scope.launch {
                            delay(longPressTimeout)
                            longSelected = true
                            context?.invoke()
                        }
                    } else if (event.type == KeyEventType.KeyUp && held) {
                        held = false
                        enterJob?.cancel()
                        if (!longSelected) select?.invoke()
                    }
                    true
                }
                textField && (!focused || session.focusedTarget !== target) -> false
                textField && event.key == Key.Escape && editing -> {
                    if (event.type == KeyEventType.KeyDown) exitEditing()
                    true
                }
                pageBoundary != null && event.key == Key.Tab && !editing -> {
                    if (event.type == KeyEventType.KeyDown) {
                        if (!session.movePageTabFocus(target, event.isShiftPressed)) {
                            session.revealPageFocus(target, if (event.isShiftPressed) FocusDirection.Up else FocusDirection.Down)
                        }
                    }
                    true
                }
                textField && event.key == Key.Tab -> {
                    if (editing) {
                        editing = false
                        editingCallback?.invoke(false)
                    }
                    false
                }
                textField && (event.key == Key.Enter || event.key == Key.NumPadEnter) -> {
                    if (event.type == KeyEventType.KeyDown && !enteringEdit) {
                        if (editing) exitEditing() else {
                            editing = true
                            editingCallback?.invoke(true)
                        }
                        session.enterHeld = true
                        enteringEdit = true
                    }
                    else if (event.type == KeyEventType.KeyUp) enteringEdit = false
                    true
                }
                // A printable key starts editing and still reaches the field, so no Enter is needed first.
                textField && typeToEdit && !editing && event.type == KeyEventType.KeyDown &&
                    !event.isCtrlPressed && !event.isAltPressed && !event.isMetaPressed &&
                    event.utf16CodePoint.let { it >= 0x20 && it != 0x7F && it != 0xFFFF } -> {
                    editing = true
                    editingCallback?.invoke(true)
                    false
                }
                textField && editing -> false
                textField && direction == FocusDirection.Right && session.targets.any {
                    it !== target && it.route == route && it.manager === focusManager &&
                        it.bounds?.let { child -> target.bounds?.contains(child.center) } == true
                } -> {
                    if (event.type == KeyEventType.KeyDown) session.targets.firstOrNull {
                        it !== target && it.route == route && it.manager === focusManager &&
                            it.bounds?.let { child -> target.bounds?.contains(child.center) } == true
                    }?.requester?.requestFocus()
                    true
                }
                adjustable && (event.key == Key.DirectionLeft || event.key == Key.DirectionRight) -> false
                shelfItem != null && (direction == FocusDirection.Left || direction == FocusDirection.Right) -> {
                    if (event.type == KeyEventType.KeyDown) shelfItem.controller.press(target, direction)
                    true
                }
                (direction == FocusDirection.Left || direction == FocusDirection.Right) &&
                    poster != null -> {
                    if (event.type == KeyEventType.KeyDown) session.movePosterHorizontally(target, direction)
                    true
                }
                direction != null && (session.handlesPosterDirection(target.poster, direction) ||
                    (poster != null && session.posterMovePage == poster.page && session.posterMoveJob?.isActive == true)) -> {
                    if (event.type == KeyEventType.KeyDown) session.enqueuePosterMove(target, direction)
                    true
                }
                direction != null -> {
                    session.keyboard = true
                    if (event.type == KeyEventType.KeyDown && !session.moveFocus(route, direction, focusManager) &&
                        (direction == FocusDirection.Down || direction == FocusDirection.Up)) {
                        if (pageBoundary != null) session.revealPageFocus(target, direction)
                        else scope.launch {
                            val bounds = target.bounds ?: return@launch
                            val extra = margin * 3
                            bringIntoView.bringIntoView(Rect(0f, if (direction == FocusDirection.Up) -extra else 0f,
                                bounds.width, bounds.height + if (direction == FocusDirection.Down) extra else 0f))
                            withFrameNanos { }
                            session.moveFocus(route, direction, focusManager)
                        }
                    }
                    true
                }
                textField -> event.key != Key.Escape
                else -> false
            }
        }
        .drawWithCache {
            // Clipped panels need the entire stroke inside their bounds; posters
            // retain a contour-centered stroke to cover the artwork edge.
            val strokeWidth = focusOutlineWidth.toPx()
            val outset = focusOutlineOutset.toPx()
            val padding = when {
                outset > 0f -> -(outset + strokeWidth / 2)
                insetFocusOutline -> strokeWidth / 2
                else -> 0f
            }
            val outlineSize = Size((size.width - padding * 2).coerceAtLeast(0f),
                (size.height - padding * 2).coerceAtLeast(0f))
            val outline = shape.createOutline(outlineSize, layoutDirection, this)
            onDrawWithContent {
                drawContent()
                val alpha = if (session.keyboard) focusOutlineAlpha.value else 0f
                if (alpha > 0f) {
                    if (outlineSize.width > 0f && outlineSize.height > 0f) {
                        inset(padding) { drawOutline(outline, outlineColor.copy(alpha = outlineColor.alpha * alpha), style = Stroke(strokeWidth)) }
                    }
                }
            }
        }
}

private val LocalRemoteRow = modifierLocalOf<Int?> { null }
internal data class RemoteRowBookmark(
    val identity: Int,
    val shelfKey: Any?,
    val requester: FocusRequester,
    val occurrence: Int,
)

internal fun RemoteNavigationSession.rememberRow(target: RemoteFocusTarget) {
    if (target.route !in rowMemoryRoutes) return
    val row = target.rowKey ?: return
    val matching = targets.filter { it.route == target.route && it.rowKey == row && it.identity == target.identity }
    rowMemories[target.route to row] = RemoteRowBookmark(target.identity, target.shelfItem?.key, target.requester, matching.indexOf(target))
}

internal suspend fun RemoteNavigationSession.restoreRow(target: RemoteFocusTarget): Boolean {
    val row = target.rowKey ?: return false
    val bookmark = rowMemories[target.route to row] ?: return false
    val shelf = target.shelfItem?.controller
    val remembered = if (shelf != null && bookmark.shelfKey != null) {
        shelf.revealItem(bookmark.shelfKey)
    } else targets.filter {
        it.route == target.route && it.rowKey == row && it.identity == bookmark.identity
    }.let { matching ->
        // Repeated buttons can share a composition hash; retain the exact child while
        // attached and its occurrence when a lazy section is composed again.
        matching.firstOrNull { it.requester === bookmark.requester } ?: matching.getOrNull(bookmark.occurrence)
    }
    if (remembered == null) return false
    remembered.reveal()
    return remembered.requester.requestFocus().also { if (it) rememberRow(remembered) }
}

internal fun RemoteNavigationSession.requestRowFocus(target: RemoteFocusTarget): Boolean {
    if (target.route !in rowMemoryRoutes || target.rowKey?.let { rowMemories[target.route to it] } == null) {
        return target.requester.requestFocus().also { if (it) rememberRow(target) }
    }
    if (rowMoveJob?.isActive == true) return true
    rowMoveJob = navigationScope?.launch {
        explicitFocusTransfers++
        try {
            if (!restoreRow(target) && target.requester.requestFocus()) rememberRow(target)
        } finally { explicitFocusTransfers-- }
    }
    return rowMoveJob != null
}

internal fun Modifier.remoteNavigationGroup(rememberRow: Boolean = false): Modifier = composed {
    val row = currentCompositeKeyHash
    if (LocalRemoteNavigation.current == null) this
    else this.then(if (rememberRow) Modifier.modifierLocalProvider(LocalRemoteRow) { row } else Modifier)
        .focusRestorer().focusGroup()
}

/** An explicit destination can reveal lazy content before requesting its focus. */
class RemoteNavigationFocusDestination internal constructor() {
    internal val requester = FocusRequester()
    internal var reveal: (suspend () -> Unit)? = null
    internal var revealAttached: (suspend () -> Unit)? = null
    internal var attached by mutableStateOf(false)
    internal var session: RemoteNavigationSession? = null
    internal var attachmentOwner: Any? = null

    internal suspend fun requestFocus(restoreRememberedRow: Boolean = true): Boolean {
        val owner = session
        if (owner != null) owner.explicitFocusTransfers++
        return try {
            reveal?.invoke()
            if (withTimeoutOrNull(750) { snapshotFlow { attached }.first { it } } != true) return false
            revealAttached?.invoke()
            withFrameNanos { }
            runCatching { requester.requestFocus() }.getOrDefault(false).also {
                if (it && owner != null) {
                    owner.focusedTarget?.let { target ->
                        if (!restoreRememberedRow || !owner.restoreRow(target)) owner.rememberRow(target)
                    }
                }
                withFrameNanos { }
                withFrameNanos { }
            }
        } finally {
            if (owner != null) owner.explicitFocusTransfers--
        }
    }
}

@Composable
internal fun BindRemoteNavigationFocusDestination(
    destination: RemoteNavigationFocusDestination?,
    reveal: suspend () -> Unit,
) {
    val currentReveal by rememberUpdatedState(reveal)
    val session = LocalRemoteNavigation.current
    DisposableEffect(destination) {
        val boundReveal: suspend () -> Unit = { currentReveal() }
        destination?.reveal = boundReveal
        destination?.session = session
        onDispose { if (destination != null && destination.reveal === boundReveal) destination.reveal = null }
    }
}

internal fun Modifier.remoteNavigationFocusDestination(destination: RemoteNavigationFocusDestination?): Modifier = composed {
    if (destination == null) return@composed this
    val session = LocalRemoteNavigation.current
    val bring = remember { BringIntoViewRequester() }
    val owner = remember { Any() }
    DisposableEffect(destination) {
        destination.attachmentOwner = owner
        destination.session = session
        destination.revealAttached = { bring.bringIntoView() }
        onDispose {
            if (destination.attachmentOwner === owner) {
                destination.attached = false
                destination.revealAttached = null
                destination.attachmentOwner = null
            }
        }
    }
    this.focusRequester(destination.requester).bringIntoViewRequester(bring).onGloballyPositioned {
        if (destination.attachmentOwner === owner)
            destination.attached = it.isAttached && it.size.width > 0 && it.size.height > 0
    }
}

/** Reveal only the obscured part; visible destinations must not jump to the top. */
internal suspend fun LazyListState.revealNavigationItem(key: Any, keys: List<Any>, stickyHeader: Boolean = false) {
    val index = keys.indexOf(key)
    if (index < 0) return
    val info = layoutInfo
    val headerBottom = if (stickyHeader) info.visibleItemsInfo.firstOrNull { it.index == 0 }
        ?.let { it.offset + it.size } ?: info.viewportStartOffset else info.viewportStartOffset
    val item = info.visibleItemsInfo.firstOrNull { it.key == key }
    if (item == null) {
        softScrollToItem(index, -headerBottom.coerceAtLeast(0))
    } else {
        val delta = when {
            item.offset < headerBottom -> item.offset - headerBottom
            item.offset + item.size > info.viewportEndOffset ->
                minOf(item.offset - headerBottom, item.offset + item.size - info.viewportEndOffset)
            else -> 0
        }
        if (delta != 0) softScrollBy(delta.toFloat())
    }
}

/** Initial focus runs once per page visit, including controls composed after loading. */
internal fun Modifier.remoteNavigationPageEntry(): Modifier = composed {
    val session = LocalRemoteNavigation.current ?: return@composed this
    val route = LocalRemoteRoute.current
    val active = LocalScreenActive.current
    var initialized by remember { mutableStateOf(false) }
    LaunchedEffect(active, session.keyboard) {
        if (active && session.keyboard && !initialized) {
            val target = snapshotFlow {
                session.targets.firstOrNull { it.route == route && it.initialFocus && it.bounds != null }
            }.first { it != null } ?: return@LaunchedEffect
            target.requester.requestFocus()
            initialized = true
        }
    }
    this
}

/** Scoped to a Details visit: late-loaded Play gets the initial focus exactly once. */
internal fun Modifier.remoteNavigationDetailsEntry(rememberRows: Boolean = false): Modifier = composed {
    var initialized by rememberSaveable { mutableStateOf(false) }
    val session = LocalRemoteNavigation.current ?: return@composed this
    val route = LocalRemoteRoute.current
    DisposableEffect(session, route, rememberRows) {
        if (rememberRows) session.rowMemoryRoutes += route
        onDispose {
            session.rowMemoryRoutes -= route
            session.rowMemories.keys.removeAll { it.first == route }
        }
    }
    val active = LocalScreenActive.current
    val manager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    LaunchedEffect(active, session.keyboard) {
        if (active && session.keyboard && !initialized) {
            snapshotFlow {
                session.primaryRevealers[route] != null ||
                    session.targets.any { it.route == route && it.initialFocus && it.bounds != null }
            }.first { it }
            if (!session.requestPrimaryFocus(route)) session.restoreFocus(route, manager)
            initialized = true
        }
    }
    this.onPreviewKeyEvent { event ->
        if (active && event.key == Key.DirectionDown && session.focusedTarget?.role == RemoteNavigationRole.Back) {
            if (event.type == KeyEventType.KeyDown) {
                scope.launch {
                    if (!session.requestPrimaryFocus(route)) session.moveFocus(route, FocusDirection.Down, manager)
                }
            }
            return@onPreviewKeyEvent true
        }
        false
    }
}

@Composable
internal fun rememberRemotePrimaryFocus(): suspend () -> Unit {
    val session = LocalRemoteNavigation.current
    val route = LocalRemoteRoute.current
    return {
        // A page replacement can dispose the initiating target's coroutine scope.
        // Finish the transfer in the host scope that owns both pages.
        val owner = session
        if (owner?.navigationScope != null) {
            owner.navigationScope?.launch { owner.requestPrimaryFocus(route, restoreRow = true) }?.join()
        } else {
            owner?.requestPrimaryFocus(route, restoreRow = true)
        }
        Unit
    }
}

private suspend fun RemoteNavigationSession.requestPrimaryFocus(route: Any, restoreRow: Boolean = false): Boolean {
    primaryRevealers[route]?.invoke()
    val play = withTimeoutOrNull(750) {
        snapshotFlow { targets.firstOrNull { it.route == route && it.initialFocus && it.bounds != null } }
            .first { it != null }
    } ?: return false
    play.reveal()
    if (restoreRow && restoreRow(play)) return true
    return play.requester.requestFocus()
}

/** The owning list can compose Play even when user-configured sections precede it. */
@Composable
internal fun BindRemotePrimaryFocusReveal(
    state: LazyListState,
    hasPlayAction: Boolean,
    beforeReveal: suspend () -> Unit = {},
) {
    val prepareReveal by rememberUpdatedState(beforeReveal)
    val session = LocalRemoteNavigation.current ?: return
    val route = LocalRemoteRoute.current
    val active = LocalScreenActive.current
    DisposableEffect(session, route, state, active, hasPlayAction) {
        val reveal: suspend () -> Unit = {
            prepareReveal()
            snapshotFlow { state.layoutInfo.totalItemsCount }.first { it > 0 }
            if (session.targets.none { it.route == route && it.initialFocus && it.bounds != null }) {
                for (index in 0 until state.layoutInfo.totalItemsCount) {
                    state.scrollToItem(index)
                    withFrameNanos { }
                    if (session.targets.any { it.route == route && it.initialFocus && it.bounds != null }) break
                }
            }
        }
        if (active && hasPlayAction) session.primaryRevealers[route] = reveal
        onDispose { if (session.primaryRevealers[route] === reveal) session.primaryRevealers.remove(route) }
    }
}

/** Enter the first available control below the enhanced hero, skipping text-only sections. */
@Composable
internal fun rememberRemoteNextSectionFocus(state: LazyListState, firstItemIndex: Int = 1, fromEnd: Boolean = false): suspend () -> Unit {
    val session = LocalRemoteNavigation.current
    val route = LocalRemoteRoute.current
    return action@{
        if (session == null) return@action
        val source = session.focusedTarget
        val originalIndex = state.firstVisibleItemIndex
        val originalOffset = state.firstVisibleItemScrollOffset
        val indices = (firstItemIndex until state.layoutInfo.totalItemsCount).let { if (fromEnd) it.reversed() else it }
        for (index in indices) {
            state.softScrollToItem(index)
            withFrameNanos { }
            val candidates = session.targets.filter {
                val viewport = it.pageBoundary?.viewportBounds
                it.route == route && it !== source && !it.initialFocus &&
                    it.role == RemoteNavigationRole.Default &&
                    (source?.pageBoundary == null || it.pageBoundary === source.pageBoundary) &&
                    it.bounds?.let { bounds ->
                        if (viewport != null) bounds.bottom > viewport.top && bounds.top < viewport.bottom
                        else bounds.top >= 0 && bounds.bottom <= state.layoutInfo.viewportEndOffset
                    } == true
            }
            val candidate = if (fromEnd) candidates.maxByOrNull { it.bounds!!.bottom }
                else candidates.minByOrNull { it.bounds!!.top }
            if (candidate != null && session.requestRowFocus(candidate)) return@action
        }
        // A text-only secondary page should stay at its opening position.
        if (firstItemIndex == 0) state.softScrollToItem(originalIndex, originalOffset)
    }
}

/** Consume both key phases so a missing destination cannot fall through to spatial navigation. */
internal fun Modifier.remoteNavigationDown(onDown: (suspend () -> Unit)?): Modifier = composed {
    this.remoteNavigationDirection(Key.DirectionDown, onDown)
}

internal fun Modifier.remoteNavigationUp(onUp: (suspend () -> Unit)?): Modifier =
    remoteNavigationDirection(Key.DirectionUp, onUp)

private fun Modifier.remoteNavigationDirection(key: Key, onDown: (suspend () -> Unit)?): Modifier = composed {
    val session = LocalRemoteNavigation.current
    val active = LocalScreenActive.current
    val scope = rememberCoroutineScope()
    val handler by rememberUpdatedState(onDown)
    var moveJob by remember { mutableStateOf<Job?>(null) }
    DisposableEffect(active, onDown != null) { onDispose { moveJob?.cancel() } }
    if (session == null || !active || onDown == null) this else onPreviewKeyEvent { event ->
        if (event.key != key) false
        else {
            if (event.type == KeyEventType.KeyDown && RemoteTextEditing.isEditing) RemoteTextEditing.dispatchBack()
            session.keyboard = true
            session.onPreviewKeyEvent(event)
            if (event.type == KeyEventType.KeyDown && moveJob?.isActive != true) {
                moveJob = scope.launch { handler?.invoke() }
            }
            true
        }
    }
}

/** Restore artwork above the hero's focused controls. */
internal fun Modifier.remoteNavigationScrollToTop(state: LazyListState): Modifier = composed {
    val session = LocalRemoteNavigation.current ?: return@composed this
    var hasFocus by remember { mutableStateOf(false) }
    LaunchedEffect(hasFocus, session.keyboard, session.focusedTarget, session.focusTransferReason) {
        if (hasFocus && session.keyboard && session.focusTransferReason != RemoteFocusTransferReason.ViewportEntry) {
            // Let child focus reveal finish before aligning the complete hero.
            delay(300)
            state.softScrollToItem(0)
        }
    }
    this.onFocusChanged { hasFocus = it.hasFocus }.focusGroup()
}

/** Keep directional movement inside an overlay and return to its opener on dismissal. */
internal fun Modifier.remoteNavigationModal(trapFocus: Boolean = true): Modifier = composed {
    val session = LocalRemoteNavigation.current ?: return@composed this
    val requester = remember { FocusRequester() }
    val opener = remember { session.lastFocused }
    var consumeOpeningEnter by remember { mutableStateOf(session.enterHeld) }
    LaunchedEffect(Unit) { requester.requestFocus() }
    DisposableEffect(Unit) {
        session.inputGeneration++
        session.modalDepth++
        session.contentFocusJob?.cancel()
        session.posterPages.values.filter { it.active }.forEach { it.cancelRestoration(discardBookmark = true) }
        onDispose {
            session.modalDepth--
            if (session.keyboard) runCatching { opener?.requestFocus() }
        }
    }
    this.remoteNavigationPointerIcon().focusRequester(requester)
        .onPreviewKeyEvent { event ->
            // A modal can receive repeats in a separate window after its opener loses focus.
            // Keep the opening press out of its actions, including the final key-up.
            if (consumeOpeningEnter && (event.key == Key.Enter || event.key == Key.NumPadEnter)) {
                if (event.type == KeyEventType.KeyUp) {
                    consumeOpeningEnter = false
                    session.enterHeld = false
                }
                true
            } else false
        }
        .focusProperties { if (trapFocus) onExit = { cancelFocusChange() } }
        .focusGroup()
}
