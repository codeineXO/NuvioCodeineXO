package com.nuvio.app.features.discordrpc

import co.touchlab.kermit.Logger
import com.nuvio.app.core.ui.AppPresenceState
import com.nuvio.app.core.ui.PresenceSnapshot
import com.nuvio.app.features.settings.DiscordActivityMode
import com.nuvio.app.features.settings.DiscordActivityType
import com.nuvio.app.features.settings.DiscordRichPresenceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

private class DiscordDisconnected : Exception()

private const val ReconnectDelayMs = 15_000L
// After a dropped connection to a running Discord, try once more right away before backing off.
private const val QuickReconnectDelayMs = 1_000L
// A pause/seek flips several player flags over a few polls; send only the state they settle on.
private const val CoalesceDelayMs = 300L
// Discord accepts 5 SET_ACTIVITY calls per 20 s per client and holds back the rest, so stay under it.
private const val RateLimitCount = 5
private const val RateLimitWindowMs = 20_000L
// Playback start times are recomputed from the clock on every update; drift below this is not a change.
private const val TimestampToleranceSecs = 2L
// How long turning presence off (or closing the app) waits for Discord to confirm the clear.
private const val StopTimeoutMs = 1_500L

/** Same presence apart from clock jitter in the timestamps. */
internal fun DiscordActivity?.isEquivalentTo(other: DiscordActivity?): Boolean {
    if (this == null || other == null) return this == other
    if (copy(timestamps = null) != other.copy(timestamps = null)) return false
    val a = timestamps
    val b = other.timestamps
    if (a == null || b == null) return a == b
    return a.start.isNear(b.start) && a.end.isNear(b.end)
}

private fun Long?.isNear(other: Long?): Boolean =
    if (this == null || other == null) this == other else kotlin.math.abs(this - other) <= TimestampToleranceSecs

private data class SyncConfig(
    val snapshot: PresenceSnapshot?,
    val mode: DiscordActivityMode,
    val activityType: DiscordActivityType,
    val fullPoster: Boolean,
    val episodeSmallImage: Boolean,
    val episodeName: Boolean = true,
)

// Discord activity type: 0 = Playing, 2 = Listening, 3 = Watching, 5 = Competing.
// Using 0 (Playing/Game) enables Discord to render the full rich presence game card
// in menus and tabs. Activity type 3 (Watching) renders media playback as a watching
// presence with the TV/watch badge and media title.
private const val ActivityTypeGame = 0
private const val ActivityTypeWatching = 3

internal object DiscordPresenceManager {
    private val log = Logger.withTag("DiscordPresenceManager")
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val client = DiscordIpcClient(DiscordConfig.CLIENT_ID)
    private var syncJob: Job? = null
    private var cleanupJob: Job? = null
    @Volatile
    private var lastActivity: DiscordActivity? = null
    private val sendTimes = ArrayDeque<Long>()

    fun start() {
        if (DiscordConfig.CLIENT_ID.isBlank()) return
        DiscordRichPresenceRepository.ensureLoaded()
        scope.launch {
            DiscordRichPresenceRepository.enabled.collectLatest { enabled ->
                if (enabled) startSync() else stopSync()
            }
        }
    }

    fun shutdown() {
        runBlocking { stopSync() }
    }

    private suspend fun startSync() {
        syncJob?.cancelAndJoin()
        // A stop that timed out may still be closing the old connection; don't let it close the new one.
        cleanupJob?.join()
        syncJob = scope.launch {
            var failedReconnects = 0
            while (isActive) {
                val connected = client.connect()
                if (connected) {
                    lastActivity = null
                    try {
                        combine(
                            AppPresenceState.current,
                            DiscordRichPresenceRepository.activityMode,
                            DiscordRichPresenceRepository.activityType,
                            DiscordRichPresenceRepository.fullPosterEnabled,
                            DiscordRichPresenceRepository.episodeSmallImageEnabled,
                        ) { snapshot, mode, type, fullPoster, episodeSmallImage ->
                            SyncConfig(snapshot, mode, type, fullPoster, episodeSmallImage)
                        }.combine(DiscordRichPresenceRepository.episodeNameEnabled) { config, episodeName ->
                            config.copy(episodeName = episodeName)
                        }.collectLatest { config ->
                            val activity = resolveDiscordActivity(
                                config.snapshot,
                                config.mode,
                                config.activityType,
                                config.fullPoster,
                                config.episodeSmallImage,
                                config.episodeName,
                            )
                            if (activity.isEquivalentTo(lastActivity)) return@collectLatest
                            // A newer state cancels this one while it waits, so only the latest is sent.
                            delay(CoalesceDelayMs)
                            awaitRateLimitSlot()
                            // Once written, let the reply be read so the pipe stays in step.
                            val result = withContext(NonCancellable) {
                                sendTimes.addLast(System.currentTimeMillis())
                                client.setActivity(activity)
                            }
                            when (result) {
                                SetActivityResult.Sent -> {
                                    lastActivity = activity
                                    failedReconnects = 0
                                }
                                // Discord refused this one; the next change is sent as usual.
                                SetActivityResult.Rejected -> lastActivity = null
                                SetActivityResult.Disconnected -> throw DiscordDisconnected()
                            }
                        }
                    } catch (e: DiscordDisconnected) {
                        log.d { "Discord IPC disconnected, retrying" }
                    }
                }
                val retryDelay = if (connected && failedReconnects == 0) QuickReconnectDelayMs else ReconnectDelayMs
                if (connected) failedReconnects++
                delay(retryDelay)
            }
        }
    }

    private suspend fun awaitRateLimitSlot() {
        while (true) {
            val now = System.currentTimeMillis()
            while (sendTimes.isNotEmpty() && now - sendTimes.first() >= RateLimitWindowMs) sendTimes.removeFirst()
            if (sendTimes.size < RateLimitCount) return
            delay(sendTimes.first() + RateLimitWindowMs - now)
        }
    }

    private suspend fun stopSync() {
        val job = syncJob
        syncJob = null
        job?.cancel()
        // Reads from Discord's pipe block and can't be interrupted, so do the goodbye in its own job
        // and stop waiting for it after a while: a hung Discord must not hold up closing the app.
        val cleanup = scope.launch {
            job?.join()
            if (lastActivity != null) client.setActivity(null)
            lastActivity = null
            client.disconnect()
        }
        cleanupJob = cleanup
        if (withTimeoutOrNull(StopTimeoutMs) { cleanup.join() } == null) {
            log.w { "Discord did not answer while clearing the presence; not waiting for it" }
        }
    }
}

private const val AppActivityName = "NuvioCodeineXO"
private const val StatusDisplayTypeDetails = 2
private const val ForkDownloadUrl = "https://github.com/codeineXO/NuvioCodeineXO"
private const val DefaultAppIconUrl =
    "https://raw.githubusercontent.com/codeineXO/NuvioCodeineXO/main/composeApp/src/commonMain/composeResources/drawable/app_icon_original_transparent.png?v=2"
// Discord refuses the whole activity when large_image or small_image is longer than this.
private const val MaxImageUrlLength = 256
private const val ProxyContainWidth = 512
private const val ProxyContainHeight = 512

internal fun buildImdbUrl(imdbId: String?, title: String? = null): String? {
    if (!imdbId.isNullOrBlank()) {
        val cleanId = Regex("tt\\d+").find(imdbId)?.value ?: imdbId.trim()
        if (cleanId.startsWith("tt", ignoreCase = true)) {
            return "https://www.imdb.com/title/$cleanId/"
        }
    }
    if (!title.isNullOrBlank()) {
        val encoded = runCatching { java.net.URLEncoder.encode(title.trim(), "UTF-8") }.getOrNull()
        if (!encoded.isNullOrBlank()) {
            return "https://www.imdb.com/find/?q=$encoded"
        }
    }
    return null
}

internal fun buildEpisodeImdbUrl(
    episodeImdbId: String?,
    seriesImdbId: String?,
    seasonNumber: Int? = null,
    episodeLabel: String? = null,
    title: String? = null,
): String? {
    if (!episodeImdbId.isNullOrBlank()) {
        val cleanEpisodeId = Regex("tt\\d+").find(episodeImdbId)?.value ?: episodeImdbId.trim()
        if (cleanEpisodeId.startsWith("tt", ignoreCase = true)) {
            return "https://www.imdb.com/title/$cleanEpisodeId/"
        }
    }
    val resolvedSeason = seasonNumber ?: episodeLabel?.let { label ->
        Regex("""S(\d+)E\d+""").find(label.trim())?.groupValues?.getOrNull(1)?.toIntOrNull()
    }
    if (!seriesImdbId.isNullOrBlank() && resolvedSeason != null && resolvedSeason > 0) {
        val cleanSeriesId = Regex("tt\\d+").find(seriesImdbId)?.value ?: seriesImdbId.trim()
        if (cleanSeriesId.startsWith("tt", ignoreCase = true)) {
            return "https://www.imdb.com/title/$cleanSeriesId/episodes/?season=$resolvedSeason"
        }
    }
    return buildImdbUrl(seriesImdbId, title)
}

private val DownloadButton = DiscordActivityButton(
    label = "Download NuvioCodeineXO",
    url = ForkDownloadUrl,
)

internal fun formatDiscordPosterAsset(url: String?, fullPosterEnabled: Boolean): String =
    discordPosterImage(url, fullPosterEnabled) ?: DefaultAppIconUrl

/**
 * The poster link to send, or null when none fits Discord's image limit (a longer one makes Discord
 * refuse the whole presence). Full poster wraps it in the proxy that pads it to a square; when that
 * gets too long the plain poster is used, which Discord crops but still shows.
 */
internal fun discordPosterImage(url: String?, fullPosterEnabled: Boolean): String? {
    val trimmed = url?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    if (fullPosterEnabled && trimmed.startsWith("http", ignoreCase = true)) {
        squarePosterProxyUrl(trimmed).fitsDiscordImage()?.let { return it }
    }
    return trimmed.fitsDiscordImage()
}

/** An image link Discord accepts, or null. */
internal fun String?.fitsDiscordImage(): String? = this?.trim()?.takeIf { it.isNotEmpty() && it.length <= MaxImageUrlLength }

// Only what would break the proxy's query is escaped: ':' '/' '?' '=' are legal inside a query value,
// and escaping them (as URLEncoder does) made the link about a third longer.
private fun squarePosterProxyUrl(posterUrl: String): String {
    val escaped = buildString {
        for (char in posterUrl) {
            when {
                char == '%' -> append("%25")
                char == '&' -> append("%26")
                char == '#' -> append("%23")
                char == '+' -> append("%2B")
                char == ' ' -> append("%20")
                char.code > 0x7E || char.code < 0x21 ->
                    char.toString().toByteArray(Charsets.UTF_8).forEach { append("%%%02X".format(it.toInt() and 0xFF)) }
                else -> append(char)
            }
        }
    }
    return "https://wsrv.nl/?url=$escaped&w=$ProxyContainWidth&h=$ProxyContainHeight&fit=contain&cbg=transparent&output=png"
}

internal val sessionStartSecs = System.currentTimeMillis() / 1_000L

// Discord refuses the whole activity when a text field is shorter than 2 or longer than 128 characters.
private const val MinTextLength = 2
private const val MaxTextLength = 128
private const val TextPadding = '​'
private val WhitespaceRun = Regex("\\s+")

/** Fits text into Discord's limits: blank becomes null, long text ends in "…", 1-char text is padded. */
internal fun String?.toDiscordText(): String? {
    val text = this?.replace(WhitespaceRun, " ")?.trim()
    if (text.isNullOrEmpty()) return null
    val clipped = if (text.length <= MaxTextLength) {
        text
    } else {
        var cut = MaxTextLength - 1
        if (text[cut - 1].isHighSurrogate()) cut--
        text.take(cut).trimEnd() + "…"
    }
    return clipped.padEnd(MinTextLength, TextPadding)
}

private fun DiscordActivity.sanitized(): DiscordActivity = copy(
    name = name.toDiscordText() ?: AppActivityName,
    details = details.toDiscordText(),
    state = state.toDiscordText(),
    assets = assets?.copy(
        largeText = assets.largeText.toDiscordText(),
        smallText = assets.smallText.toDiscordText(),
    ),
)

/** Everything every presence shares; [mediaTitle] is shown as the activity name in Watching mode. */
private fun buildActivity(
    activityType: DiscordActivityType,
    mediaTitle: String?,
    details: String,
    state: String?,
    assets: DiscordActivityAssets,
    detailsUrl: String? = null,
    stateUrl: String? = null,
    timestamps: DiscordActivityTimestamps? = DiscordActivityTimestamps(start = sessionStartSecs),
): DiscordActivity {
    val isWatching = activityType == DiscordActivityType.WATCHING
    return DiscordActivity(
        type = if (isWatching) ActivityTypeWatching else ActivityTypeGame,
        name = if (isWatching) mediaTitle?.takeIf { it.isNotBlank() } ?: AppActivityName else AppActivityName,
        details = details,
        detailsUrl = detailsUrl,
        state = state,
        stateUrl = stateUrl,
        statusDisplayType = StatusDisplayTypeDetails,
        timestamps = timestamps,
        assets = assets,
        buttons = listOf(DownloadButton),
    ).sanitized()
}

private fun appIconAssets(text: String = AppActivityName, url: String? = null) =
    DiscordActivityAssets(largeImage = DefaultAppIconUrl, largeText = text, largeUrl = url)

private fun posterAssets(posterUrl: String?, title: String, imdbUrl: String?, fullPosterEnabled: Boolean) =
    DiscordActivityAssets(
        largeImage = formatDiscordPosterAsset(posterUrl, fullPosterEnabled),
        largeText = title,
        largeUrl = imdbUrl,
    )

// Shown when nothing has been published yet.
internal fun createIdleActivity(activityType: DiscordActivityType = DiscordActivityType.WATCHING): DiscordActivity =
    buildActivity(
        activityType = activityType,
        mediaTitle = null,
        details = "Exploring NuvioCodeineXO",
        state = "In Menus",
        assets = appIconAssets(),
    )

internal fun resolveDiscordActivity(
    snapshot: PresenceSnapshot?,
    mode: DiscordActivityMode,
    activityType: DiscordActivityType = DiscordActivityType.WATCHING,
    fullPosterEnabled: Boolean = false,
    episodeSmallImageEnabled: Boolean = true,
    episodeNameEnabled: Boolean = true,
): DiscordActivity? {
    return when {
        mode == DiscordActivityMode.ONLY_WATCHING -> {
            if (snapshot is PresenceSnapshot.Player) {
                snapshot.toDiscordActivity(activityType, fullPosterEnabled, episodeSmallImageEnabled, episodeNameEnabled)
            } else {
                null
            }
        }
        else -> snapshot?.toDiscordActivity(activityType, fullPosterEnabled, episodeSmallImageEnabled, episodeNameEnabled) ?: createIdleActivity(activityType)
    }
}

internal fun String.toDiscordEpisodeLabel(): String {
    val match = Regex("""S(\d+)E(\d+)(?:\s*-\s*(.*))?""").matchEntire(trim())
        ?: return this
    val season = match.groupValues[1]
    val episode = match.groupValues[2]
    val title = match.groupValues.getOrNull(3).orEmpty().trim()
    return if (title.isBlank()) "S$season, E$episode" else "S$season, E$episode: $title"
}

internal fun PresenceSnapshot.toDiscordActivity(
    activityType: DiscordActivityType = DiscordActivityType.WATCHING,
    fullPosterEnabled: Boolean = false,
    episodeSmallImageEnabled: Boolean = true,
    episodeNameEnabled: Boolean = true,
): DiscordActivity = when (this) {
    is PresenceSnapshot.Tab -> {
        val (tabDetails, tabState) = when (tab) {
            com.nuvio.app.AppScreenTab.Settings -> "Tweaking NuvioCodeineXO" to "In Settings"
            else -> "Exploring NuvioCodeineXO" to "Exploring Content"
        }
        buildActivity(activityType, mediaTitle = null, details = tabDetails, state = tabState, assets = appIconAssets())
    }
    is PresenceSnapshot.Details -> {
        val imdbUrl = buildImdbUrl(imdbId, title)
        buildActivity(
            activityType = activityType,
            mediaTitle = title,
            details = title,
            detailsUrl = imdbUrl,
            state = "Overview",
            assets = posterAssets(posterUrl, title, imdbUrl, fullPosterEnabled),
        )
    }
    is PresenceSnapshot.StreamSelection -> {
        val episode = episodeLabel?.takeIf { episodeNameEnabled }?.toDiscordEpisodeLabel()
        val imdbUrl = buildImdbUrl(imdbId, title)
        buildActivity(
            activityType = activityType,
            mediaTitle = title,
            details = title,
            detailsUrl = imdbUrl,
            state = episode?.takeIf { it.isNotBlank() } ?: "Selecting Stream",
            assets = posterAssets(posterUrl, title, imdbUrl, fullPosterEnabled),
        )
    }
    is PresenceSnapshot.Player -> toPlayerActivity(activityType, fullPosterEnabled, episodeSmallImageEnabled, episodeNameEnabled)
}

private fun PresenceSnapshot.Player.toPlayerActivity(
    activityType: DiscordActivityType,
    fullPosterEnabled: Boolean,
    episodeSmallImageEnabled: Boolean,
    episodeNameEnabled: Boolean,
): DiscordActivity {
    val isSeriesContent = isSeries || !episodeLabel.isNullOrBlank()
    val episode = episodeLabel?.takeIf { episodeNameEnabled }?.toDiscordEpisodeLabel()
    val playerState = if (isLive) {
        if (isPlaying) "LIVE" else "LIVE • Paused"
    } else if (isSeriesContent && episodeNameEnabled) {
        val epName = episode ?: "Episode"
        if (isPlaying) epName else "$epName • Paused"
    } else {
        if (isPlaying) "Watching" else "Paused"
    }
    // A live channel has no IMDb page; the title-search fallback would only link to unrelated results.
    val imdbUrl = if (isLive) null else buildImdbUrl(imdbId, title)
    val episodeImdbUrl = if (isLive) {
        null
    } else if (isSeriesContent) {
        buildEpisodeImdbUrl(
            episodeImdbId = episodeImdbId,
            seriesImdbId = imdbId,
            seasonNumber = seasonNumber,
            episodeLabel = episodeLabel,
            title = title,
        )
    } else {
        imdbUrl
    }
    // Discord expects Unix timestamps in seconds. For live, positionMs is the time watched so far.
    val startSecs = (System.currentTimeMillis() - positionMs) / 1_000L
    // Links too long for Discord are dropped here (falling back to the app icon) instead of failing the update.
    val episodeThumb = episodeThumbnailUrl.fitsDiscordImage()
    val formattedPoster = discordPosterImage(posterUrl, fullPosterEnabled)
    val assets = if (formattedPoster != null || episodeThumb != null) {
        val hasSmallImage = episodeSmallImageEnabled && episodeThumb != null && formattedPoster != null
        DiscordActivityAssets(
            largeImage = formattedPoster ?: episodeThumb,
            largeText = title,
            largeUrl = imdbUrl,
            smallImage = if (hasSmallImage) episodeThumb else null,
            smallText = if (hasSmallImage) (episode ?: title) else null,
            smallUrl = if (hasSmallImage) episodeImdbUrl else null,
        )
    } else {
        appIconAssets(text = title, url = imdbUrl)
    }
    return buildActivity(
        activityType = activityType,
        mediaTitle = title,
        details = title,
        detailsUrl = imdbUrl,
        state = playerState,
        stateUrl = if (isSeriesContent && episodeNameEnabled) episodeImdbUrl else null,
        // start + end -> Discord renders a progress bar with time remaining; start alone counts up.
        timestamps = if (isPlaying) {
            DiscordActivityTimestamps(
                start = startSecs,
                end = if (!isLive && durationMs > 0L) startSecs + durationMs / 1_000L else null,
            )
        } else {
            null
        },
        assets = assets,
    )
}
