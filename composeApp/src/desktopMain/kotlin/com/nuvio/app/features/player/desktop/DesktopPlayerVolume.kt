package com.nuvio.app.features.player.desktop

internal const val DESKTOP_PLAYER_MAX_VOLUME_LEVEL = 2f

internal fun Float.coerceDesktopPlayerVolumeLevel(
    maxLevel: Float = DESKTOP_PLAYER_MAX_VOLUME_LEVEL,
): Float = coerceIn(0f, maxLevel.coerceIn(0f, DESKTOP_PLAYER_MAX_VOLUME_LEVEL))

/** Converts the user's max-volume setting (percent) to a player volume level. */
internal fun desktopPlayerVolumeLimit(maxVolumePercent: Int): Float =
    (maxVolumePercent / 100f).coerceIn(0f, DESKTOP_PLAYER_MAX_VOLUME_LEVEL)

internal fun resolveDesktopPlayerVolumeLevel(
    requestedLevel: Float?,
    currentLevel: Float?,
    rememberedLevel: Float,
    maxLevel: Float = DESKTOP_PLAYER_MAX_VOLUME_LEVEL,
): Float =
    (requestedLevel ?: currentLevel ?: rememberedLevel).coerceDesktopPlayerVolumeLevel(maxLevel)
