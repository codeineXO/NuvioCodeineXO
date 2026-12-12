package com.nuvio.app.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.touchlab.kermit.Logger
import com.nuvio.app.controller.ControllerManager
import com.nuvio.app.controller.ControllerScreenType
import com.nuvio.app.core.diagnostics.DebugLogSettings
import com.nuvio.app.features.player.DesktopMainPlayerActivity
import com.nuvio.app.features.settings.DesktopRendererSettings
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.awt.AWTEvent
import java.awt.Toolkit
import java.awt.Window
import java.awt.event.AWTEventListener
import java.awt.event.WindowEvent
import java.awt.event.WindowFocusListener
import java.lang.management.ManagementFactory

private val log = Logger.withTag("SteadyFramePacing")

/** Long enough that browsing never trips it; short enough that an abandoned window stops drawing. */
private const val IDLE_STOP_MS = 5 * 60_000L

/** How often a paused loop looks again at the player / idle state. */
private const val PAUSED_RECHECK_MS = 500L

private const val INPUT_EVENT_MASK: Long =
    AWTEvent.MOUSE_MOTION_EVENT_MASK or AWTEvent.MOUSE_EVENT_MASK or
        AWTEvent.MOUSE_WHEEL_EVENT_MASK or AWTEvent.KEY_EVENT_MASK

@Volatile
private var lastInputAtMs = System.currentTimeMillis()

private var loggedState: String? = null

private fun logState(state: String) {
    if (state == loggedState) return
    loggedState = state
    log.i { state }
}

/**
 * Logs frame gaps over [StallNanos] along with GC collections that ran inside the gap
 * when debug logging is enabled.
 */
private object FrameStallLog {
    private const val StallNanos = 34_000_000L
    private val log = Logger.withTag("FrameStall")
    private val collectors = runCatching { ManagementFactory.getGarbageCollectorMXBeans() }
        .getOrDefault(emptyList())
    private val counts = LongArray(collectors.size)
    private val times = LongArray(collectors.size)

    fun onFrame(gapNanos: Long) {
        if (!DebugLogSettings.enabled.value) return
        val stalled = gapNanos > StallNanos
        val gc = if (stalled) StringBuilder() else null
        collectors.forEachIndexed { index, bean ->
            val count = bean.collectionCount
            val time = bean.collectionTime
            if (gc != null && count > counts[index] && counts[index] > 0) {
                gc.append(" ${bean.name} +${count - counts[index]} (${time - times[index]}ms)")
            }
            counts[index] = count
            times[index] = time
        }
        if (gc == null) return
        val heapMb = Runtime.getRuntime().let { (it.totalMemory() - it.freeMemory()) / (1024 * 1024) }
        log.i {
            "${gapNanos / 1_000_000}ms gap; gc:" + gc.ifEmpty { " none" } + "; heap ${heapMb}MB"
        }
    }
}

/**
 * Opt-in VRR (G-SYNC / FreeSync) steady frame pacing for Direct3D 11 on Windows.
 *
 * Keeps one frame-clock awaiter alive while actively browsing so the window renders every vsync
 * and the panel holds its max refresh rate instead of dropping to the VRR floor between events.
 * Automatically pauses when OpenGL is active, the window loses focus, the main player is active,
 * or after [IDLE_STOP_MS] without input.
 */
@Composable
internal fun SteadyFramePacingEffect(window: Window) {
    val settingEnabled by DesktopRendererSettings.steadyFramePacingEnabled.collectAsStateWithLifecycle()
    val enabled = DesktopRendererSettings.isSupported &&
        !DesktopRendererSettings.isOpenGlActive &&
        settingEnabled
    var focused by remember(window) { mutableStateOf(window.isFocused) }

    DisposableEffect(window, enabled) {
        if (!enabled) return@DisposableEffect onDispose { }
        val focusListener = object : WindowFocusListener {
            override fun windowGainedFocus(event: WindowEvent) {
                focused = true
            }

            override fun windowLostFocus(event: WindowEvent) {
                log.i { "focus lost to ${event.oppositeWindow?.javaClass?.name ?: "another application"}" }
                focused = false
            }
        }
        val inputListener = AWTEventListener { lastInputAtMs = System.currentTimeMillis() }
        window.addWindowFocusListener(focusListener)
        Toolkit.getDefaultToolkit().addAWTEventListener(inputListener, INPUT_EVENT_MASK)
        focused = window.isFocused
        lastInputAtMs = System.currentTimeMillis()
        onDispose {
            window.removeWindowFocusListener(focusListener)
            Toolkit.getDefaultToolkit().removeAWTEventListener(inputListener)
        }
    }

    LaunchedEffect(enabled, focused) {
        if (!enabled) {
            if (loggedState != null) logState("off")
            return@LaunchedEffect
        }
        if (!focused) {
            logState("paused: window not focused")
            return@LaunchedEffect
        }
        var lastFrameNanos = 0L
        while (isActive) {
            val idle = System.currentTimeMillis() - lastInputAtMs >= IDLE_STOP_MS
            val inPlayer = DesktopMainPlayerActivity.isActive ||
                ControllerManager.screenContext.value.screenType == ControllerScreenType.Player
            val running = !idle && !inPlayer
            logState(
                when {
                    running -> "running: rendering every refresh"
                    inPlayer -> "paused: player active"
                    else -> "paused: no input for ${IDLE_STOP_MS / 60_000} min"
                },
            )
            if (running) {
                val frameNanos = withFrameNanos { it }
                if (lastFrameNanos != 0L) FrameStallLog.onFrame(frameNanos - lastFrameNanos)
                lastFrameNanos = frameNanos
            } else {
                lastFrameNanos = 0L
                delay(PAUSED_RECHECK_MS)
            }
        }
    }
}
