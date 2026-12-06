package com.nuvio.app.features.player.desktop

import co.touchlab.kermit.Logger
import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import okhttp3.Call
import okhttp3.ConnectionPool
import okhttp3.Headers
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import java.io.IOException
import java.io.OutputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.URI
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.ThreadFactory
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

/** An inclusive byte span of a remote file. */
internal data class ByteSpan(val start: Long, val endInclusive: Long) {
    val length: Long get() = endInclusive - start + 1
}

internal sealed interface ProxyRange {
    /** No usable Range header: serve the whole file with 200. */
    data object Full : ProxyRange
    data class Partial(val span: ByteSpan) : ProxyRange
    data object Unsatisfiable : ProxyRange
}

/** Parses an HTTP Range header against a file of [totalSize] bytes; only the first range of a list is served. */
internal fun parseProxyRange(header: String?, totalSize: Long): ProxyRange {
    val value = header?.trim().orEmpty()
    if (value.isEmpty() || totalSize <= 0) return ProxyRange.Full
    if (!value.startsWith("bytes=", ignoreCase = true)) return ProxyRange.Full
    val first = value.substring(6).substringBefore(',').trim()
    val dash = first.indexOf('-')
    if (dash < 0) return ProxyRange.Full
    val startText = first.substring(0, dash).trim()
    val endText = first.substring(dash + 1).trim()
    if (startText.isEmpty()) {
        val suffix = endText.toLongOrNull() ?: return ProxyRange.Full
        if (suffix <= 0) return ProxyRange.Unsatisfiable
        return ProxyRange.Partial(ByteSpan((totalSize - suffix).coerceAtLeast(0), totalSize - 1))
    }
    val start = startText.toLongOrNull() ?: return ProxyRange.Full
    if (start < 0) return ProxyRange.Full
    if (start >= totalSize) return ProxyRange.Unsatisfiable
    val end = if (endText.isEmpty()) totalSize - 1 else (endText.toLongOrNull() ?: return ProxyRange.Full)
    if (end < start) return ProxyRange.Full
    return ProxyRange.Partial(ByteSpan(start, minOf(end, totalSize - 1)))
}

/** The [index]th piece of [span] cut into [pieceSize] pieces, or null past its end. */
internal fun proxyPiece(span: ByteSpan, index: Int, pieceSize: Long): ByteSpan? {
    val start = span.start + index.toLong() * pieceSize
    if (index < 0 || start > span.endInclusive) return null
    return ByteSpan(start, minOf(start + pieceSize - 1, span.endInclusive))
}

internal fun proxyPieceCount(span: ByteSpan, pieceSize: Long): Int =
    ((span.length + pieceSize - 1) / pieceSize).toInt()

/** Total size from a `Content-Range: bytes a-b/total` header, or null when unknown. */
internal fun contentRangeTotal(header: String?): Long? =
    header?.substringAfterLast('/', "")?.trim()?.toLongOrNull()?.takeIf { it > 0 }

internal fun contentRangeStart(header: String?): Long? =
    header?.trim()?.removePrefix("bytes")?.trim()?.substringBefore('-')?.trim()?.toLongOrNull()

/**
 * How many connections a stream may use. A refused connection steps the limit down to the
 * connections that were still working (at least one less). After a quiet period [raiseIfDue]
 * tries one more again; each raise the host refuses doubles that wait.
 */
internal class ParallelConnectionPolicy(
    configured: Int,
    private val nanoTime: () -> Long = System::nanoTime,
) {
    val configured: Int = configured.coerceAtLeast(1)
    private var lastChangeAt = nanoTime()
    private var lastDropAt: Long? = null
    private var retryAfterNanos = RetryAfterNanos
    private var raisedSinceDrop = false

    @Volatile
    var limit: Int = this.configured
        private set

    val degraded: Boolean get() = limit < configured

    /** Raises the limit by one when it is below the setting and the wait has passed; returns the limit. */
    @Synchronized
    fun raiseIfDue(): Int {
        val now = nanoTime()
        if (limit < configured && now - lastChangeAt >= retryAfterNanos) {
            limit++
            lastChangeAt = now
            raisedSinceDrop = true
        }
        return limit
    }

    /**
     * Records a refused connection while [othersActive] other connections were working.
     * Returns the new limit when it dropped, or null when it stayed.
     */
    @Synchronized
    fun onThrottled(othersActive: Int): Int? {
        val now = nanoTime()
        // Refusals from one burst arrive together; count them as one.
        if (lastDropAt?.let { now - it < SettleNanos } == true) return null
        if (limit == 1) return null
        val next = minOf(limit - 1, othersActive).coerceAtLeast(1)
        if (raisedSinceDrop) retryAfterNanos = minOf(retryAfterNanos * 2, MaxRetryAfterNanos)
        raisedSinceDrop = false
        limit = next
        lastChangeAt = now
        lastDropAt = now
        return next
    }

    companion object {
        const val SettleNanos = 3_000_000_000L
        const val RetryAfterNanos = 60_000_000_000L
        const val MaxRetryAfterNanos = 8 * 60_000_000_000L
    }
}

internal data class ParallelStreamStats(
    val activeConnections: Int,
    val connectionLimit: Int,
    val bytesPerSecond: Long,
    val degraded: Boolean,
)

/**
 * Loopback proxy that serves a direct HTTP file to mpv while fetching it from the origin as
 * several byte ranges at once. Speeds up hosts that cap each connection (debrid, file hosts).
 *
 * mpv's request for a range is answered in order from pieces; up to the policy's connection
 * limit are downloaded at the same time, a few pieces ahead of what mpv has read. A seek closes
 * mpv's connection, which cancels the pending pieces.
 */
internal object ParallelStreamProxy {
    private val log = Logger.withTag("ParallelStreamProxy")

    const val PieceSize: Long = 8L * 1024 * 1024
    /** Smaller pieces above [SmallPieceAbove] connections keep the read-ahead's memory in check. */
    const val SmallPieceSize: Long = 4L * 1024 * 1024
    const val SmallPieceAbove = 8
    /** Pieces kept ahead of mpv beyond the ones downloading. */
    const val ExtraReadAheadPieces = 2
    /** Only one connection until mpv has read this much of a response: its open and index reads are short. */
    const val RampUpBytes: Long = 2L * 1024 * 1024
    /** Files smaller than this play directly; splitting gains nothing. */
    const val MinProxiedSize: Long = 16L * 1024 * 1024
    const val MaxPieceRetries = 2
    /** A 403 within this long of the last link refresh is not refreshed again. */
    private const val RefreshCooldownNanos = 5_000_000_000L
    private const val MaxSessions = 8
    private const val ReadBufferSize = 64 * 1024
    private const val ProbeTimeoutSeconds = 3L

    private val sessions = object : LinkedHashMap<String, Session>() {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Session>?): Boolean {
            val evict = size > MaxSessions
            if (evict) eldest?.value?.close()
            return evict
        }
    }

    private val workers: ExecutorService by lazy { Executors.newCachedThreadPool(daemonThreads("nuvio-parallel-fetch")) }

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            // HTTP/2 would multiplex every piece onto one connection, which is what the host caps.
            .protocols(listOf(Protocol.HTTP_1_1))
            .connectionPool(ConnectionPool(32, 30, TimeUnit.SECONDS))
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .retryOnConnectionFailure(true)
            .build()
    }

    private val server: HttpServer? by lazy {
        var created: HttpServer? = null
        // HttpServer's dispatcher inherits daemon status from the thread that starts it.
        val starter = Thread({
            created = runCatching {
                HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0).apply {
                    // mpv may hold several requests open (playback plus an index read).
                    executor = Executors.newCachedThreadPool(daemonThreads("nuvio-parallel-serve"))
                    createContext("/ps/") { exchange -> handle(exchange) }
                    start()
                }
            }.onFailure { error -> log.w(error) { "parallel stream proxy failed to start" } }.getOrNull()
        }, "nuvio-parallel-proxy-start").apply { isDaemon = true }
        starter.start()
        starter.join()
        created
    }

    class Registration(val token: String, val localUrl: String)

    /**
     * What the probe found. [registration] is set when mpv should open the proxy; otherwise
     * [directUrl] is the source after redirects (the probe already followed them), or null when
     * the probe failed and the original URL should be played.
     */
    class Decision(val registration: Registration?, val directUrl: String?)

    /**
     * Probes [sourceUrl] once. Returns null without any request when the source can never be
     * proxied (not HTTP, HLS/DASH, loopback), so the caller's own redirect handling applies.
     * Blocks for the probe (a few seconds at most); call it off the UI thread.
     */
    fun register(
        sourceUrl: String,
        headerLines: List<String>,
        connections: Int,
        allowLoopbackOrigin: Boolean = false,
    ): Decision? {
        val uri = runCatching { URI.create(sourceUrl) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase(Locale.ROOT)
        val host = uri.host?.lowercase(Locale.ROOT) ?: return null
        if (scheme != "http" && scheme != "https") return null
        if (!allowLoopbackOrigin && isLoopbackHost(host)) return null
        if (HlsStartupTrim.looksLikeHls(sourceUrl) || looksLikeDash(sourceUrl)) return null
        val probe = runCatching { probe(sourceUrl, headerLines) }
            .onFailure { error -> log.d { "probe failed for $host (${error.javaClass.simpleName}); playing directly" } }
            .getOrNull() ?: return Decision(null, null)
        val total = probe.totalSize
        when {
            total == null -> log.d { "no range support from $host (status ${probe.status}); playing directly" }
            total < MinProxiedSize -> log.d { "not proxying $host: $total bytes" }
            probe.isPlaylist -> log.d { "not proxying $host: playlist content" }
            else -> {
                val active = server ?: return Decision(null, probe.finalUrl)
                val token = UUID.randomUUID().toString()
                val session = Session(sourceUrl, probe.finalUrl, headerLines, total, probe.contentType, connections)
                synchronized(sessions) { sessions[token] = session }
                log.d { "proxying $host over up to $connections connections ($total bytes)" }
                val localUrl = "http://127.0.0.1:${active.address.port}/ps/$token/${fileName(uri)}"
                return Decision(Registration(token, localUrl), probe.finalUrl)
            }
        }
        return Decision(null, probe.finalUrl)
    }

    fun unregister(token: String?) {
        if (token == null) return
        synchronized(sessions) { sessions.remove(token) }?.close()
    }

    fun stats(token: String?): ParallelStreamStats? {
        if (token == null) return null
        val session = synchronized(sessions) { sessions[token] } ?: return null
        return session.stats()
    }

    private class ProbeResult(
        val finalUrl: String,
        val status: Int,
        /** Known only for a 206 with a numeric total. */
        val totalSize: Long?,
        val contentType: String,
    ) {
        val isPlaylist: Boolean
            get() = contentType.contains("mpegurl", ignoreCase = true) || contentType.contains("dash+xml", ignoreCase = true)
    }

    // Follows redirects, so it also stands in for DirectSourceRedirect's check.
    private fun probe(sourceUrl: String, headerLines: List<String>): ProbeResult {
        val request = Request.Builder().url(sourceUrl)
            .headers(sourceHeaders(headerLines))
            .header("Range", "bytes=0-0")
            .build()
        val call = client.newCall(request)
        call.timeout().timeout(ProbeTimeoutSeconds, TimeUnit.SECONDS)
        // Only the headers are read; closing drops a 200 body from a host that ignores Range.
        call.execute().use { response ->
            val total = if (response.code == 206) contentRangeTotal(response.header("Content-Range")) else null
            return ProbeResult(
                finalUrl = response.request.url.toString(),
                status = response.code,
                totalSize = total,
                contentType = response.header("Content-Type").orEmpty().ifBlank { "application/octet-stream" },
            )
        }
    }

    private fun handle(exchange: HttpExchange) {
        try {
            val token = exchange.requestURI.path.removePrefix("/ps/").substringBefore('/')
            val session = synchronized(sessions) { sessions[token] }
            val method = exchange.requestMethod.uppercase(Locale.ROOT)
            if (session == null || session.closed) {
                exchange.sendResponseHeaders(404, -1)
                return
            }
            if (method != "GET" && method != "HEAD") {
                exchange.sendResponseHeaders(405, -1)
                return
            }
            val total = session.totalSize
            val headers = exchange.responseHeaders
            headers.add("Accept-Ranges", "bytes")
            headers.add("Content-Type", session.contentType)
            val (status, span) = when (val range = parseProxyRange(exchange.requestHeaders.getFirst("Range"), total)) {
                ProxyRange.Unsatisfiable -> {
                    headers.add("Content-Range", "bytes */$total")
                    exchange.sendResponseHeaders(416, -1)
                    return
                }
                ProxyRange.Full -> 200 to ByteSpan(0, total - 1)
                is ProxyRange.Partial -> {
                    headers.add("Content-Range", "bytes ${range.span.start}-${range.span.endInclusive}/$total")
                    206 to range.span
                }
            }
            if (method == "HEAD") {
                headers.add("Content-Length", span.length.toString())
                exchange.sendResponseHeaders(status, -1)
                return
            }
            exchange.sendResponseHeaders(status, span.length)
            val transfer = RangeTransfer(session, span)
            session.track(transfer)
            try {
                transfer.writeTo(exchange.responseBody)
            } finally {
                transfer.cancel()
                session.untrack(transfer)
            }
        } catch (_: IOException) {
            // mpv closed the connection (seek or stop), or a piece failed for good: mpv reopens.
        } catch (error: Throwable) {
            log.w(error) { "parallel proxy request failed" }
        } finally {
            exchange.close()
        }
    }

    internal class Session(
        /** The source as given; requested again to get a fresh link when the current one is refused. */
        private val originalUrl: String,
        initialUrl: String,
        val headerLines: List<String>,
        val totalSize: Long,
        val contentType: String,
        connections: Int,
    ) {
        val policy = ParallelConnectionPolicy(connections)
        val pieceSize: Long = if (policy.configured > SmallPieceAbove) SmallPieceSize else PieceSize
        val activeConnections = AtomicInteger()
        val bytesDownloaded = AtomicLong()
        private val transfers = ConcurrentHashMap.newKeySet<RangeTransfer>()
        private var sampleAtNanos = System.nanoTime()
        private var sampleBytes = 0L
        private var lastRate = 0L

        /** The link pieces are fetched from: the source after redirects, refreshed when it expires. */
        @Volatile
        var url: String = initialUrl
            private set
        private val refreshLock = Object()
        private var lastRefreshAt = 0L

        @Volatile
        var closed = false
            private set

        fun track(transfer: RangeTransfer) {
            transfers += transfer
            if (closed) transfer.cancel()
        }

        fun untrack(transfer: RangeTransfer) {
            transfers -= transfer
        }

        fun close() {
            closed = true
            transfers.forEach { it.cancel() }
            wakeSlotWaiters()
        }

        /**
         * Gets a fresh link by requesting the original source again (signed redirect targets
         * expire). Returns true when pieces should retry: the link was refreshed now or moments
         * ago by another piece.
         */
        fun refreshUrl(refusedUrl: String): Boolean = synchronized(refreshLock) {
            if (url != refusedUrl) return true
            val now = System.nanoTime()
            if (lastRefreshAt != 0L && now - lastRefreshAt < RefreshCooldownNanos) return false
            lastRefreshAt = now
            val fresh = runCatching { probe(originalUrl, headerLines) }.getOrNull() ?: return false
            if (fresh.totalSize != totalSize) return false
            url = fresh.finalUrl
            log.d { "refreshed the stream link after a 403" }
            true
        }

        // Connection slots are shared by every request mpv has open on this stream, so the
        // host never sees more than the policy's limit at once.
        private val slotLock = Object()
        private val slotWaiters = mutableListOf<Pair<RangeTransfer, Piece>>()

        @Volatile
        private var slotsHeld = 0

        val isOverLimit: Boolean get() = slotsHeld > policy.limit

        /**
         * Blocks until [piece] may open a connection. A transfer's head piece (the one mpv is
         * waiting on) goes first, then the lowest offset. Returns false once the transfer is cancelled.
         */
        fun acquireSlot(transfer: RangeTransfer, piece: Piece): Boolean {
            synchronized(slotLock) {
                val waiter = transfer to piece
                slotWaiters += waiter
                try {
                    while (true) {
                        if (transfer.isCancelled || closed) return false
                        if (slotsHeld < policy.raiseIfDue() && bestWaiterLocked() === waiter) {
                            slotsHeld++
                            return true
                        }
                        // Timed: head changes and limit raises do not notify, so look again shortly.
                        slotLock.wait(250)
                    }
                } finally {
                    slotWaiters -= waiter
                    slotLock.notifyAll()
                }
            }
        }

        fun releaseSlot() = synchronized(slotLock) {
            slotsHeld--
            slotLock.notifyAll()
        }

        /** Gives up a slot when more are held than the limit allows; true if the caller must stop. */
        fun yieldSlotIfOverLimit(): Boolean = synchronized(slotLock) {
            if (slotsHeld <= policy.limit) return false
            slotsHeld--
            slotLock.notifyAll()
            true
        }

        fun wakeSlotWaiters() = synchronized(slotLock) { slotLock.notifyAll() }

        private fun bestWaiterLocked(): Pair<RangeTransfer, Piece>? =
            slotWaiters.minWithOrNull(
                compareBy<Pair<RangeTransfer, Piece>>({ if (it.first.isHead(it.second)) 0 else 1 }, { it.second.span.start }),
            )

        @Synchronized
        fun stats(): ParallelStreamStats {
            val now = System.nanoTime()
            val elapsed = now - sampleAtNanos
            if (elapsed >= 1_000_000_000L) {
                val bytes = bytesDownloaded.get()
                lastRate = (bytes - sampleBytes) * 1_000_000_000L / elapsed
                sampleBytes = bytes
                sampleAtNanos = now
            }
            return ParallelStreamStats(activeConnections.get(), policy.limit, lastRate, policy.degraded)
        }
    }

    /**
     * One piece of a transfer. Its bytes are kept in [ChunkSize] chunks allocated as they
     * arrive, so a piece waiting for a connection holds no memory.
     */
    internal class Piece(val span: ByteSpan) {
        private val lock = Object()
        private val chunks = ArrayList<ByteArray>()
        private var filled = 0
        private var failure: Throwable? = null
        private var finished = false

        val size: Int = span.length.toInt()
        val filledBytes: Int get() = synchronized(lock) { filled }
        val isFinished: Boolean get() = synchronized(lock) { finished }

        fun append(buffer: ByteArray, count: Int) {
            synchronized(lock) {
                var copied = 0
                while (copied < count) {
                    val within = filled % ChunkSize
                    if (within == 0) chunks += ByteArray(minOf(ChunkSize, size - filled))
                    val chunk = chunks.last()
                    val n = minOf(count - copied, chunk.size - within)
                    System.arraycopy(buffer, copied, chunk, within, n)
                    copied += n
                    filled += n
                }
                lock.notifyAll()
            }
        }

        fun complete() = synchronized(lock) {
            finished = true
            lock.notifyAll()
        }

        fun fail(error: Throwable) = synchronized(lock) {
            if (finished) return@synchronized
            failure = error
            finished = true
            lock.notifyAll()
        }

        /** Waits until more than [offset] bytes are in; returns the filled count. Throws if the piece failed first. */
        fun awaitBeyond(offset: Int): Int = synchronized(lock) {
            while (filled <= offset) {
                failure?.let { throw IOException("piece ${span.start}-${span.endInclusive} failed", it) }
                if (finished) throw IOException("piece ended early")
                lock.wait()
            }
            filled
        }

        /** Writes bytes [from, to) that have already arrived; the write happens outside the lock. */
        fun writeTo(out: OutputStream, from: Int, to: Int) {
            // Bytes below [filled] never change, so the chunk references can be used unlocked.
            val snapshot = synchronized(lock) { ArrayList(chunks) }
            var position = from
            while (position < to) {
                val chunk = snapshot[position / ChunkSize]
                val within = position % ChunkSize
                val n = minOf(to - position, chunk.size - within)
                out.write(chunk, within, n)
                position += n
            }
        }

        companion object {
            const val ChunkSize = 1024 * 1024
        }
    }

    private class Refused(val code: Int) : IOException("origin answered $code")

    /** One mpv request: serves [span] in order while fetching its pieces in parallel. */
    internal class RangeTransfer(private val session: Session, private val span: ByteSpan) {
        private val pieceSize = session.pieceSize
        private val pieceCount = proxyPieceCount(span, pieceSize)
        private val window = ArrayDeque<Piece>()
        private val calls = ConcurrentHashMap.newKeySet<Call>()
        private var nextPieceIndex = 0
        private var sentBytes = 0L

        @Volatile
        private var cancelled = false

        val isCancelled: Boolean get() = cancelled

        fun writeTo(out: OutputStream) {
            for (index in 0 until pieceCount) {
                fillWindow()
                val head = synchronized(this) { window.first() }
                var offset = 0
                while (offset < head.size) {
                    if (cancelled || session.closed) throw IOException("cancelled")
                    val available = head.awaitBeyond(offset)
                    head.writeTo(out, offset, available)
                    synchronized(this) { sentBytes += available - offset }
                    offset = available
                    fillWindow()
                }
                synchronized(this) { window.removeFirst() }
            }
            out.flush()
        }

        /** True while [piece] is the one mpv is waiting on. */
        @Synchronized
        fun isHead(piece: Piece): Boolean = window.firstOrNull() === piece

        fun cancel() {
            cancelled = true
            calls.forEach { runCatching { it.cancel() } }
            synchronized(this) { window.forEach { it.fail(IOException("cancelled")) } }
            session.wakeSlotWaiters()
        }

        /** Starts piece workers while the read-ahead window allows; each waits for a shared connection slot. */
        @Synchronized
        private fun fillWindow() {
            if (cancelled) return
            val concurrency = if (sentBytes < RampUpBytes) 1 else session.policy.raiseIfDue()
            // The read-ahead grows with the connections in use instead of staying fixed.
            val windowPieces = concurrency + ExtraReadAheadPieces
            var running = window.count { !it.isFinished }
            while (nextPieceIndex < pieceCount && running < concurrency && window.size < windowPieces) {
                val piece = Piece(proxyPiece(span, nextPieceIndex, pieceSize)!!)
                nextPieceIndex++
                window.addLast(piece)
                running++
                workers.execute {
                    try {
                        fetch(piece)
                    } finally {
                        fillWindow()
                    }
                }
            }
        }

        private fun fetch(piece: Piece) {
            var attempt = 0
            var refreshed = false
            val buffer = ByteArray(ReadBufferSize)
            while (true) {
                if (cancelled) return piece.fail(IOException("cancelled"))
                val from = piece.span.start + piece.filledBytes
                if (from > piece.span.endInclusive) return piece.complete()
                if (!session.acquireSlot(this, piece)) return piece.fail(IOException("cancelled"))
                val url = session.url
                var yielded = false
                var failure: IOException? = null
                session.activeConnections.incrementAndGet()
                try {
                    val request = Request.Builder().url(url)
                        .headers(sourceHeaders(session.headerLines))
                        .header("Range", "bytes=$from-${piece.span.endInclusive}")
                        .build()
                    val call = client.newCall(request)
                    calls += call
                    try {
                        call.execute().use { response ->
                            if (response.code == 403 || response.code == 429) throw Refused(response.code)
                            if (response.code != 206) throw IOException("origin answered ${response.code}")
                            if (contentRangeStart(response.header("Content-Range")) != from) {
                                throw IOException("origin returned a different range")
                            }
                            val body = response.body.byteStream()
                            var remaining = piece.span.endInclusive - from + 1
                            while (remaining > 0 && !yielded) {
                                val read = body.read(buffer, 0, minOf(buffer.size.toLong(), remaining).toInt())
                                if (read < 0) throw IOException("origin closed early")
                                piece.append(buffer, read)
                                session.bytesDownloaded.addAndGet(read.toLong())
                                remaining -= read
                                // Over the limit (it just dropped): read-ahead pieces close their
                                // connection and resume from here once a slot frees up.
                                if (remaining > 0 && session.isOverLimit && !isHead(piece)) {
                                    yielded = session.yieldSlotIfOverLimit()
                                }
                            }
                        }
                    } finally {
                        calls -= call
                    }
                } catch (error: IOException) {
                    failure = error
                } finally {
                    session.activeConnections.decrementAndGet()
                    if (!yielded) session.releaseSlot()
                }
                if (yielded) continue
                val error = failure ?: return piece.complete()
                if (cancelled) return piece.fail(error)
                // A 403 is often an expired signed link, not a refused connection: get a fresh
                // link once per piece before counting it.
                if (error is Refused && error.code == 403 && !refreshed) {
                    refreshed = true
                    if (session.refreshUrl(url)) continue
                }
                if (error is Refused) {
                    session.policy.onThrottled(othersActive = session.activeConnections.get())?.let { next ->
                        log.w { "origin refused a connection (${error.code}); limit now $next" }
                    }
                }
                attempt++
                if (attempt > MaxPieceRetries) {
                    log.w { "piece ${piece.span.start} failed after $attempt attempts: ${error.message}" }
                    return piece.fail(error)
                }
                try {
                    Thread.sleep(500L * attempt)
                } catch (_: InterruptedException) {
                    return piece.fail(IOException("interrupted"))
                }
            }
        }
    }

    private val restrictedHeaders = setOf("connection", "content-length", "expect", "host", "upgrade", "range", "accept-encoding")

    internal fun sourceHeaders(headerLines: List<String>): Headers {
        val builder = Headers.Builder()
        var hasUserAgent = false
        for (line in headerLines) {
            val name = line.substringBefore(':').trim()
            val value = line.substringAfter(':', "").trim()
            if (name.isEmpty() || name.lowercase(Locale.ROOT) in restrictedHeaders) continue
            if (name.equals("User-Agent", ignoreCase = true)) hasUserAgent = true
            runCatching { builder.add(name, value) }
        }
        if (!hasUserAgent) builder.add("User-Agent", ProxyUserAgent)
        return builder.build()
    }

    private const val ProxyUserAgent =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"

    // Keep the file name so mpv's extension sniffing and titles still see it.
    private fun fileName(uri: URI): String =
        uri.rawPath?.substringAfterLast('/')?.takeIf { it.isNotBlank() && it.length <= 200 } ?: "stream"

    private fun looksLikeDash(url: String): Boolean =
        url.substringBefore('?').lowercase(Locale.ROOT).endsWith(".mpd")

    private fun isLoopbackHost(host: String): Boolean =
        host == "localhost" || host.endsWith(".localhost") || host.startsWith("127.") ||
            host == "::1" || host == "[::1]"

    private fun daemonThreads(name: String) = ThreadFactory { runnable ->
        Thread(runnable, name).apply { isDaemon = true }
    }
}

/** Stats-overlay entries for the parallel proxy; empty when the source is not proxied. */
internal fun ParallelStreamStats?.toStatsEntries(): Map<String, JsonElement> {
    if (this == null) return emptyMap()
    return mapOf(
        "parallelActiveConnections" to JsonPrimitive(activeConnections),
        "parallelConnectionLimit" to JsonPrimitive(connectionLimit),
        "parallelBytesPerSecond" to JsonPrimitive(bytesPerSecond),
        "parallelDegraded" to JsonPrimitive(degraded),
    )
}
