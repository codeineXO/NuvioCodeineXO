package com.nuvio.app.core.storage

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import co.touchlab.kermit.Logger
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.util.Comparator
import java.util.Locale
import java.util.Properties
import javax.swing.SwingUtilities
import kotlin.io.path.exists

internal object DesktopStorage {
    private val json = Json { ignoreUnknownKeys = true }
    private val log = Logger.withTag("DesktopStorage")
    private val stores = mutableMapOf<String, Store>()
    private val persistScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        Runtime.getRuntime().addShutdownHook(Thread {
            flushAll()
        })
    }

    val rootDir: Path by lazy {
        resolveAppDataDir().also { Files.createDirectories(it) }
    }

    val cacheDir: Path by lazy {
        runCatching { resolveCacheDir().also { Files.createDirectories(it) } }
            .getOrElse {
                Paths.get(System.getProperty("java.io.tmpdir")).resolve("nuvio-cache")
                    .also { Files.createDirectories(it) }
            }
    }

    fun store(name: String): Store = synchronized(stores) {
        stores.getOrPut(name) { Store(rootDir.resolve("$name.properties")) }
    }

    fun flushAll() {
        synchronized(stores) {
            stores.values.forEach(Store::flushSync)
        }
    }

    fun wipe() {
        synchronized(stores) {
            stores.values.forEach(Store::clearInMemory)
            stores.clear()
        }
        if (!rootDir.exists()) return
        Files.walk(rootDir).use { stream ->
            stream
                .sorted(Comparator.reverseOrder())
                .filter { it != rootDir }
                .forEach { path -> runCatching { Files.deleteIfExists(path) } }
        }
    }

    private const val APP_DIR_NAME = "NuvioCodeineXO"

    private fun resolveAppDataDir(): Path {
        val osName = System.getProperty("os.name").orEmpty().lowercase(Locale.ROOT)
        val userHome = Paths.get(System.getProperty("user.home").orEmpty())
        return when {
            osName.contains("mac") -> userHome.resolve("Library/Application Support/$APP_DIR_NAME")
            osName.contains("win") -> {
                val appData = System.getenv("APPDATA")?.takeIf { it.isNotBlank() }
                (appData?.let(Paths::get) ?: userHome.resolve("AppData/Roaming")).resolve(APP_DIR_NAME)
            }
            else -> {
                val xdgConfig = System.getenv("XDG_CONFIG_HOME")?.takeIf { it.isNotBlank() }
                (xdgConfig?.let(Paths::get) ?: userHome.resolve(".config")).resolve(APP_DIR_NAME.lowercase(Locale.ROOT))
            }
        }
    }

    private fun resolveCacheDir(): Path {
        val osName = System.getProperty("os.name").orEmpty().lowercase(Locale.ROOT)
        val userHome = Paths.get(System.getProperty("user.home").orEmpty())
        return when {
            osName.contains("mac") -> userHome.resolve("Library/Caches/$APP_DIR_NAME")
            osName.contains("win") -> {
                val localAppData = System.getenv("LOCALAPPDATA")?.takeIf { it.isNotBlank() }
                (localAppData?.let(Paths::get) ?: userHome.resolve("AppData/Local")).resolve("$APP_DIR_NAME/Cache")
            }
            else -> {
                val xdgCache = System.getenv("XDG_CACHE_HOME")?.takeIf { it.isNotBlank() }
                (xdgCache?.let(Paths::get) ?: userHome.resolve(".cache")).resolve(APP_DIR_NAME.lowercase(Locale.ROOT))
            }
        }
    }

    // Debug-log masking works on whole words of a key name (split on _ . - and camelCase), so
    // `trakt_access_token` and `debrid_torbox_api_key` are hidden but `auto_skip_post_credits`,
    // `pinned_rows` and `selected_icon_key` stay readable.
    private val keyWordSplit = Regex("[_.\\-]+|(?<=[a-z0-9])(?=[A-Z])")
    private val secretWords = setOf(
        "token", "secret", "password", "passwd", "cookie", "session", "verifier", "pin", "credentials",
    )
    private val keyQualifiers = setOf("api", "apikey", "publishable", "private", "access", "auth")
    private val plainValue = Regex("true|false|-?\\d+(\\.\\d+)?")

    private fun nameWords(name: String): List<String> =
        name.split(keyWordSplit).filter { it.isNotEmpty() }.map { it.lowercase() }

    internal fun isSensitiveSettingKey(key: String): Boolean {
        val words = nameWords(key)
        if (words.any { it in secretWords || it == "apikey" }) return true
        // "key" alone is too common (icon_key, sort_key); only api/access/auth keys are secrets.
        return words.zipWithNext().any { (before, word) -> word == "key" && before in keyQualifiers }
    }

    /** Stores that hold only credentials or identities; every value in them is hidden. */
    internal fun isCredentialStore(storeName: String): Boolean {
        val words = nameWords(storeName)
        return words.any { it == "auth" || it == "credentials" || it == "identity" } ||
            storeName.contains("member_access")
    }

    /** Booleans and numbers carry no secrets and are the most useful breadcrumbs. */
    internal fun maskSettingValue(storeName: String, key: String, value: String?): String? = when {
        value == null || plainValue.matches(value) -> value
        isCredentialStore(storeName) || isSensitiveSettingKey(key) -> "<hidden>"
        else -> value
    }

    internal class Store(
        private val file: Path,
    ) {
        private val lock = Any()
        private val properties = Properties()
        private var loaded = false
        private var isDirty = false
        private var persistJob: Job? = null

        fun contains(key: String): Boolean = synchronized(lock) {
            ensureLoaded()
            properties.containsKey(key)
        }

        fun getString(key: String): String? = synchronized(lock) {
            ensureLoaded()
            properties.getProperty(key)
        }

        fun putString(key: String, value: String?) = synchronized(lock) {
            ensureLoaded()
            val changed = if (value == null) {
                properties.remove(key) != null
            } else {
                properties.setProperty(key, value) != value
            }
            if (changed) {
                schedulePersist()
                logSettingChange(key, value)
            }
        }

        // Settings breadcrumbs for the debug log; high-churn stores (progress, caches) are skipped.
        private val storeName = file.fileName.toString().removeSuffix(".properties")
        private val logsChanges = listOf("progress", "cache", "enrichment").none { storeName.contains(it) }

        // Credentials, addon/server URLs and identities: log that the key changed, never the value.

        private fun logSettingChange(key: String, value: String?) {
            if (!logsChanges) return
            com.nuvio.app.core.diagnostics.DebugLog.settingChanged(storeName, key, maskSettingValue(storeName, key, value))
        }

        fun getBoolean(key: String): Boolean? =
            getString(key)?.toBooleanStrictOrNull()

        fun putBoolean(key: String, value: Boolean) {
            putString(key, value.toString())
        }

        fun getInt(key: String): Int? =
            getString(key)?.toIntOrNull()

        fun putInt(key: String, value: Int) {
            putString(key, value.toString())
        }

        fun getFloat(key: String): Float? =
            getString(key)?.toFloatOrNull()

        fun putFloat(key: String, value: Float) {
            putString(key, value.toString())
        }

        fun getStringSet(key: String): Set<String>? =
            getString(key)?.let { payload ->
                runCatching { json.decodeFromString<List<String>>(payload).toSet() }.getOrNull()
            }

        fun putStringSet(key: String, values: Set<String>) {
            putString(key, json.encodeToString(values.toList()))
        }

        fun remove(key: String) = synchronized(lock) {
            ensureLoaded()
            if (properties.remove(key) != null) schedulePersist()
        }

        fun keysWithPrefix(prefix: String): List<String> = synchronized(lock) {
            ensureLoaded()
            properties.stringPropertyNames().filter { it.startsWith(prefix) }
        }

        fun removeAll(keys: Iterable<String>) = synchronized(lock) {
            ensureLoaded()
            var changed = false
            keys.forEach { key ->
                if (properties.remove(key) != null) changed = true
            }
            if (changed) schedulePersist()
        }

        fun clearInMemory() = synchronized(lock) {
            persistJob?.cancel()
            persistJob = null
            isDirty = false
            properties.clear()
            loaded = false
        }

        /** Required by file migrations before originals can safely be removed. */
        fun flushChecked() = synchronized(lock) {
            ensureLoaded()
            persistJob?.cancel()
            persistJob = null
            writeSnapshotToDisk(Properties().apply { putAll(properties) })
            isDirty = false
        }

        fun flushSync() {
            synchronized(lock) {
                persistJob?.cancel()
                persistJob = null
                if (!isDirty) return
                isDirty = false
                val snapshot = Properties().apply { putAll(properties) }
                runCatching {
                    writeSnapshotToDisk(snapshot)
                }
            }
        }

        private fun schedulePersist() {
            if (SwingUtilities.isEventDispatchThread()) {
                isDirty = true
                if (persistJob?.isActive == true) return
                persistJob = persistScope.launch {
                    while (true) {
                        delay(50)
                        val snapshot = synchronized(lock) {
                            if (!isDirty) {
                                persistJob = null
                                return@launch
                            }
                            isDirty = false
                            Properties().apply { putAll(properties) }
                        }
                        runCatching {
                            writeSnapshotToDisk(snapshot)
                        }
                    }
                }
            } else {
                persistJob?.cancel()
                persistJob = null
                isDirty = false
                val snapshot = Properties().apply { putAll(properties) }
                runCatching {
                    writeSnapshotToDisk(snapshot)
                }
            }
        }

        // Atomic: a crash or full disk mid-write must never leave a truncated preferences file.
        private fun writeSnapshotToDisk(snapshot: Properties) {
            runCatching {
                DesktopCache.writeAtomically(file) { pending ->
                    Files.newOutputStream(pending).use { output ->
                        snapshot.store(output, "Nuvio desktop preferences")
                    }
                }
            }.onFailure { error -> log.w(error) { "could not save ${file.fileName}" } }
        }

        private fun ensureLoaded() {
            if (loaded) return
            loaded = true
            properties.clear()
            if (!file.exists()) return
            runCatching {
                Files.newInputStream(file).use { input ->
                    properties.load(input)
                }
            }
        }
    }
}
