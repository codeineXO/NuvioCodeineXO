package com.nuvio.app.features.settings

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal actual object DesktopRendererSettings {
    actual val isSupported: Boolean = false
    actual val useOpenGl: Boolean = false
    actual val isExternallyControlled: Boolean = false
    actual val steadyFramePacingEnabled: StateFlow<Boolean> = MutableStateFlow(false)

    actual fun setUseOpenGl(enabled: Boolean) = Unit
    actual fun setSteadyFramePacingEnabled(enabled: Boolean) = Unit
}
