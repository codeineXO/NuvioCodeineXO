package com.nuvio.app.features.settings

import kotlinx.coroutines.flow.StateFlow

internal expect object DesktopRendererSettings {
    val isSupported: Boolean
    val useOpenGl: Boolean
    val isExternallyControlled: Boolean
    val steadyFramePacingEnabled: StateFlow<Boolean>

    fun setUseOpenGl(enabled: Boolean)
    fun setSteadyFramePacingEnabled(enabled: Boolean)
}
