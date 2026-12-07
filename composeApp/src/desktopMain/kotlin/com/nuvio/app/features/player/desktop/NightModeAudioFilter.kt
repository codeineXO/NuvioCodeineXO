package com.nuvio.app.features.player.desktop

import com.nuvio.app.features.player.NightMode
import java.util.Locale
import kotlin.math.pow

/**
 * mpv audio filter for [NightMode], built from FFmpeg filters to follow the Android
 * `NightModeAudioProcessor` curve: quiet sounds are lifted by up to the preset's makeup gain,
 * louder ones by less, full scale not at all, and the lift fades out near silence.
 *
 * - `agate` takes the lift back off below [FADE_START_DB], reaching none at [FADE_END_DB],
 *   so hiss and room noise stay where they are.
 * - `acompressor` with makeup gain is the upward compression: makeup lifts everything, the
 *   compression above the threshold brings the gain back to unity at 0 dBFS.
 * - `alimiter` catches overs at -1 dBFS, with its auto level turned off.
 *
 * All three use one peak detector across channels, so balance and the stereo image are kept.
 * Returns an empty string for [NightMode.OFF].
 */
internal fun nightModeAudioFilter(mode: NightMode): String {
    val preset = when (mode) {
        NightMode.OFF -> return ""
        NightMode.LIGHT -> NightPreset(makeupDb = 6.0, ratio = 2.0)
        NightMode.MEDIUM -> NightPreset(makeupDb = 10.0, ratio = 3.0)
        NightMode.STRONG -> NightPreset(makeupDb = 15.0, ratio = 4.0)
    }
    // Below the fade start, expanding by this ratio removes the whole makeup at the fade end.
    val gateRatio = 1.0 + preset.makeupDb / (FADE_START_DB - FADE_END_DB)
    val gate = "agate=" + listOf(
        "threshold=${linear(FADE_START_DB)}",
        "ratio=${number(gateRatio)}",
        "range=${linear(-preset.makeupDb)}",
        "knee=1",
        "attack=$ATTACK_MS",
        "release=$RELEASE_MS",
        "detection=peak",
        "link=maximum",
    ).joinToString(":")
    val compressor = "acompressor=" + listOf(
        "threshold=${linear(preset.thresholdDb)}",
        "ratio=${number(preset.ratio)}",
        "makeup=${linear(preset.makeupDb)}",
        "knee=${linear(KNEE_DB)}",
        "attack=$ATTACK_MS",
        "release=$RELEASE_MS",
        "detection=peak",
        "link=maximum",
    ).joinToString(":")
    val limiter = "alimiter=" + listOf(
        "limit=${linear(LIMIT_DB)}",
        "attack=$LIMITER_ATTACK_MS",
        "release=$LIMITER_RELEASE_MS",
        "level=0",
    ).joinToString(":")
    return "lavfi=[$gate,$compressor,$limiter]"
}

private class NightPreset(val makeupDb: Double, val ratio: Double) {
    // Gain is back to unity at 0 dBFS: makeup + (1/ratio - 1) * (0 - threshold) = 0.
    val thresholdDb = -makeupDb * ratio / (ratio - 1.0)
}

private const val FADE_START_DB = -50.0
private const val FADE_END_DB = -65.0
private const val KNEE_DB = 6.0
private const val LIMIT_DB = -1.0
private const val ATTACK_MS = 5
private const val RELEASE_MS = 300
private const val LIMITER_ATTACK_MS = 1
private const val LIMITER_RELEASE_MS = 100

private fun linear(db: Double): String = number(10.0.pow(db / 20.0))

private fun number(value: Double): String = String.format(Locale.ROOT, "%.6f", value)
