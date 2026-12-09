package com.nuvio.app.core.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

/** App-wide "the user did something" signal: a key press, mouse click or wheel turn anywhere in the window. */
internal object UserActivity {
    private val signals = MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    val events: SharedFlow<Unit> = signals

    /**
     * Set by a screen whose UI has stepped aside (and cleared by it). While set, the key that
     * wakes the UI is swallowed, press and release, so it only wakes it and moves no focus.
     */
    var dormantOwner: Any? = null

    internal var swallowedKey: Key? = null

    /**
     * True while a platform hook reports (and swallows) keys ahead of Compose: the desktop AWT dispatcher,
     * which also sees keys when no Compose node holds focus. The Compose key path then stands down.
     */
    var platformKeysReported = false

    fun signal() {
        signals.tryEmit(Unit)
    }
}

/**
 * Reports the input that leaves the details page's cinema mode: any key, a mouse click or the wheel.
 * Pointer input is never consumed here; a key is consumed only when it wakes a dormant UI.
 * Moves are ignored on purpose: desktop also sends synthetic ones whenever the screen changes under a still cursor.
 */
internal fun Modifier.reportUserActivity(): Modifier =
    pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                if (event.type == PointerEventType.Press || event.type == PointerEventType.Scroll) UserActivity.signal()
            }
        }
    }.onPreviewKeyEvent {
        // Only sees keys headed for a focused node; a platform hook, where installed, covers every key.
        if (UserActivity.platformKeysReported) return@onPreviewKeyEvent false
        when (it.type) {
            KeyEventType.KeyDown -> {
                val waking = UserActivity.dormantOwner != null
                UserActivity.signal()
                if (waking) {
                    UserActivity.dormantOwner = null
                    UserActivity.swallowedKey = it.key
                }
                waking || UserActivity.swallowedKey == it.key
            }
            KeyEventType.KeyUp -> {
                val swallow = UserActivity.swallowedKey == it.key
                if (swallow) UserActivity.swallowedKey = null
                swallow
            }
            else -> false
        }
    }
