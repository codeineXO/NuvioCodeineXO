package com.nuvio.app.features.downloads

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupPositionProvider
import com.nuvio.app.core.ui.LocalDesktopSidebarContentInset
import com.nuvio.app.core.ui.navigationGlass
import com.nuvio.app.core.ui.navigationGlassSource
import com.nuvio.app.core.ui.remoteNavigationTarget
import com.nuvio.app.features.home.components.HomeInteractiveGradientBackground
import com.nuvio.app.features.settings.ThemeSettingsRepository
import com.nuvio.app.isDesktop
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.core.ui.NuvioActionLabel
import com.nuvio.app.core.ui.NuvioScreen
import com.nuvio.app.core.ui.NuvioScreenHeader
import com.nuvio.app.core.ui.NuvioSectionLabel
import com.nuvio.app.core.ui.NuvioStatusModal
import com.nuvio.app.core.ui.NuvioToastController
import com.nuvio.app.core.ui.NuvioTokens
import com.nuvio.app.core.ui.PlatformBackHandler
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.core.ui.nuvioTypeScale
import com.nuvio.app.features.watched.WatchedRepository
import com.nuvio.app.features.watchprogress.WatchProgressRepository
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.action_cancel
import nuvio.composeapp.generated.resources.action_delete
import nuvio.composeapp.generated.resources.action_delete_confirm_message
import nuvio.composeapp.generated.resources.compose_settings_root_downloads_title
import nuvio.composeapp.generated.resources.downloads_choose_directory
import nuvio.composeapp.generated.resources.downloads_location_moving
import nuvio.composeapp.generated.resources.downloads_open_folder_tooltip
import nuvio.composeapp.generated.resources.downloads_delete_message
import nuvio.composeapp.generated.resources.downloads_delete_title
import nuvio.composeapp.generated.resources.downloads_empty_message
import nuvio.composeapp.generated.resources.downloads_empty_title
import nuvio.composeapp.generated.resources.downloads_episodes
import nuvio.composeapp.generated.resources.downloads_open_directory
import nuvio.composeapp.generated.resources.downloads_open_directory_failed
import nuvio.composeapp.generated.resources.downloads_pause_all
import nuvio.composeapp.generated.resources.downloads_resume_all
import nuvio.composeapp.generated.resources.downloads_section_active
import nuvio.composeapp.generated.resources.action_clear
import nuvio.composeapp.generated.resources.downloads_no_results
import nuvio.composeapp.generated.resources.downloads_delete_series_message
import nuvio.composeapp.generated.resources.downloads_search_placeholder
import nuvio.composeapp.generated.resources.library_type_all
import nuvio.composeapp.generated.resources.media_movies
import nuvio.composeapp.generated.resources.media_series
import com.nuvio.app.core.ui.NuvioInputField
import com.nuvio.app.core.ui.NuvioDropdownChip
import com.nuvio.app.core.ui.NuvioDropdownOption
import androidx.compose.material.icons.rounded.Close
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import nuvio.composeapp.generated.resources.library_filter_type
import nuvio.composeapp.generated.resources.downloads_section_downloaded
import nuvio.composeapp.generated.resources.downloads_show_downloads
import nuvio.composeapp.generated.resources.downloads_titles
import nuvio.composeapp.generated.resources.downloads_watched_count
import nuvio.composeapp.generated.resources.episodes_season
import nuvio.composeapp.generated.resources.episodes_specials
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun DownloadsScreen(
    /** Null when hosted as a root tab: the header then has no back arrow at the root level. */
    onBack: (() -> Unit)?,
    onOpenDownload: (DownloadItem) -> Unit,
    onOpenDetails: (DownloadItem) -> Unit,
    initialShowId: String? = null,
    onNavigateToShow: ((showId: String, title: String) -> Unit)? = null,
    onBackFromShow: (() -> Unit)? = null,
    /** Hosted as a root tab: the tab pane draws the background and applies the sidebar inset. */
    asTab: Boolean = false,
    topChromePadding: Dp? = null,
    /** False while hosted as a tab that is not selected, so it doesn't mark downloads seen or take Back. */
    isActive: Boolean = true,
) {
    val uiState by remember {
        DownloadsRepository.ensureLoaded()
        DownloadsRepository.uiState
    }.collectAsStateWithLifecycle()
    val watchProgressState by remember {
        WatchProgressRepository.ensureLoaded()
        WatchProgressRepository.uiState
    }.collectAsStateWithLifecycle()
    val watchedState by remember {
        WatchedRepository.ensureLoaded()
        WatchedRepository.uiState
    }.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.completedItems.size, isActive) {
        if (isActive) DownloadsRepository.markCompletedSeen()
    }

    var selectedShowId by rememberSaveable(initialShowId) { mutableStateOf(initialShowId) }
    var actionsItemId by rememberSaveable { mutableStateOf<String?>(null) }
    var deleteItemId by rememberSaveable { mutableStateOf<String?>(null) }
    var showActionsId by rememberSaveable { mutableStateOf<String?>(null) }
    var deleteShowId by rememberSaveable { mutableStateOf<String?>(null) }
    var filter by rememberSaveable { mutableStateOf(DownloadsFilter.All) }
    var query by rememberSaveable { mutableStateOf("") }
    val speeds = rememberDownloadSpeeds(uiState.items)
    val watchStatusOf = remember(watchProgressState, watchedState) {
        { item: DownloadItem -> item.watchStatus(watchProgressState) }
    }
    val openDownloadsDirectoryFailedText = stringResource(Res.string.downloads_open_directory_failed)
    val selectedShowTitle = remember(selectedShowId, uiState.items) {
        selectedShowId?.let { showId ->
            uiState.items.firstOrNull { it.isEpisode && it.parentMetaId == showId }?.title
        }
    }
    val onOpenActions: (DownloadItem) -> Unit = { actionsItemId = it.id }

    PlatformBackHandler(enabled = isActive && selectedShowId != null && onBackFromShow == null) {
        selectedShowId = null
    }

    val auraEnabled by ThemeSettingsRepository.auraBackgroundEnabled.collectAsStateWithLifecycle()
    val locationBusy by DownloadLocation.busy.collectAsStateWithLifecycle()
    val sidebarInset = if (asTab) 0.dp else LocalDesktopSidebarContentInset.current
    Box(Modifier.fillMaxSize()) {
        if (asTab) {
            // Shared tab pane background.
        } else if (auraEnabled) {
            HomeInteractiveGradientBackground(Modifier.fillMaxSize())
        } else {
            Box(Modifier.fillMaxSize().navigationGlassSource(zIndex = -1f).background(MaterialTheme.nuvio.colors.background))
        }
        Box(Modifier.fillMaxSize().padding(start = sidebarInset)) {
            NuvioScreen(backgroundColor = Color.Transparent) {
                stickyHeader {
                    NuvioScreenHeader(
                        title = if (selectedShowId == null) {
                            stringResource(Res.string.compose_settings_root_downloads_title)
                        } else {
                            selectedShowTitle ?: stringResource(Res.string.downloads_show_downloads)
                        },
                        topPadding = topChromePadding,
                        onBack = if (selectedShowId != null) {
                            { onBackFromShow?.invoke() ?: run { selectedShowId = null } }
                        } else {
                            onBack
                        },
                        showFullscreenAction = false,
                        backgroundColor = Color.Transparent,
                        backButtonBackgroundOnly = true,
                        actions = {
                            if (locationBusy) {
                                Text(stringResource(Res.string.downloads_location_moving), color = MaterialTheme.nuvio.colors.textSecondary)
                            }
                            if (isDesktop) {
                                DownloadFolderButton(
                                    label = stringResource(Res.string.downloads_choose_directory),
                                    icon = Icons.Rounded.FolderOpen,
                                    enabled = !locationBusy,
                                    showLabel = true,
                                ) { DownloadLocation.chooseFolder() }
                            }
                            DownloadFolderButton(
                                label = stringResource(Res.string.downloads_open_folder_tooltip),
                                contentDescription = stringResource(Res.string.downloads_open_directory),
                                icon = Icons.Rounded.Folder,
                                enabled = !locationBusy,
                            ) {
                                if (!DownloadsPlatformDownloader.openDownloadsDirectory()) {
                                    NuvioToastController.show(openDownloadsDirectoryFailedText)
                                }
                            }
                        },
                    )
                }

                val showId = selectedShowId
                if (showId == null) {
                    downloadsRootContent(
                        items = uiState.items,
                        filter = filter,
                        query = query,
                        onFilterChange = { filter = it },
                        onQueryChange = { query = it },
                        onOpenShowActions = { showActionsId = it.parentMetaId },
                        speeds = speeds,
                        watchStatusOf = watchStatusOf,
                        onPlay = onOpenDownload,
                        onOpenShow = { item ->
                            onNavigateToShow?.invoke(item.parentMetaId, item.title) ?: run { selectedShowId = item.parentMetaId }
                        },
                        onOpenActions = onOpenActions,
                    )
                } else {
                    downloadsShowContent(
                        episodes = uiState.items
                            .filter { it.isEpisode && it.parentMetaId == showId }
                            .sortedForSeriesDownloads(),
                        speeds = speeds,
                        watchStatusOf = watchStatusOf,
                        onPlay = onOpenDownload,
                        onOpenActions = onOpenActions,
                    )
                }
            }
        }
    }

    val actionsItem = actionsItemId?.let { id -> uiState.items.firstOrNull { it.id == id } }
    DownloadActionSheet(
        item = actionsItem,
        watchStatus = actionsItem?.let(watchStatusOf) ?: DownloadWatchStatus(),
        onDismiss = { actionsItemId = null },
        onPlay = { actionsItem?.let(onOpenDownload) },
        onToggleTransfer = { actionsItem?.toggleTransfer() },
        onOpenDetails = { actionsItem?.let(onOpenDetails) },
        onDelete = { deleteItemId = actionsItem?.id },
    )

    val deleteItem = deleteItemId?.let { id -> uiState.items.firstOrNull { it.id == id } }
    if (deleteItem != null) {
        DeleteDownloadDialog(
            name = listOfNotNull(deleteItem.title, deleteItem.episodeCode()).joinToString(" "),
            sizeBytes = deleteItem.sizeOnDiskBytes,
            onConfirm = {
                DownloadsRepository.cancelDownload(deleteItem.id)
                deleteItemId = null
            },
            onDismiss = { deleteItemId = null },
        )
    }

    val showActionsEpisodes = showActionsId?.let { id -> uiState.items.showEpisodes(id) }.orEmpty()
    val deleteShowEpisodes = deleteShowId?.let { id -> uiState.items.showEpisodes(id) }.orEmpty()
    // Clear series menu/dialog state once the series has no episodes left, so it can't reopen later.
    LaunchedEffect(showActionsEpisodes.isEmpty(), deleteShowEpisodes.isEmpty()) {
        if (showActionsEpisodes.isEmpty()) showActionsId = null
        if (deleteShowEpisodes.isEmpty()) deleteShowId = null
    }
    DownloadShowActionSheet(
        episodes = showActionsEpisodes,
        onDismiss = { showActionsId = null },
        onOpen = {
            showActionsEpisodes.firstOrNull()?.let { item ->
                onNavigateToShow?.invoke(item.parentMetaId, item.title) ?: run { selectedShowId = item.parentMetaId }
            }
        },
        onOpenDetails = { showActionsEpisodes.firstOrNull()?.let(onOpenDetails) },
        onDeleteAll = { deleteShowId = showActionsId },
    )

    if (deleteShowEpisodes.isNotEmpty()) {
        DeleteDownloadDialog(
            name = deleteShowEpisodes.first().title,
            sizeBytes = deleteShowEpisodes.sumOf { it.sizeOnDiskBytes },
            message = pluralStringResource(
                Res.plurals.downloads_delete_series_message,
                deleteShowEpisodes.size,
                deleteShowEpisodes.size,
                formatBytes(deleteShowEpisodes.sumOf { it.sizeOnDiskBytes }),
            ),
            onConfirm = {
                DownloadsRepository.cancelDownloads(deleteShowEpisodes.map { it.id })
                deleteShowId = null
            },
            onDismiss = { deleteShowId = null },
        )
    }
}

private fun List<DownloadItem>.showEpisodes(showId: String): List<DownloadItem> =
    filter { it.isEpisode && it.parentMetaId == showId }.sortedForSeriesDownloads()

internal enum class DownloadsFilter { All, Movies, Series }

private fun DownloadItem.matches(filter: DownloadsFilter, query: String): Boolean {
    val typeMatches = when (filter) {
        DownloadsFilter.All -> true
        DownloadsFilter.Movies -> !isEpisode
        DownloadsFilter.Series -> isEpisode
    }
    return typeMatches && (query.isBlank() || title.contains(query.trim(), ignoreCase = true))
}

@Composable
private fun DownloadsControls(
    filter: DownloadsFilter,
    query: String,
    onFilterChange: (DownloadsFilter) -> Unit,
    onQueryChange: (String) -> Unit,
) {
    val options = DownloadsFilter.entries.map { option ->
        NuvioDropdownOption(key = option.name, label = option.label())
    }
    Column(verticalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s8)) {
        NuvioInputField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = stringResource(Res.string.downloads_search_placeholder),
            useGlass = isDesktop,
            trailingContent = if (query.isNotEmpty()) {
                {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.pointerHoverIcon(PointerIcon.Hand),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(Res.string.action_clear))
                    }
                }
            } else {
                null
            },
        )
        NuvioDropdownChip(
            useGlass = isDesktop,
            title = stringResource(Res.string.library_filter_type),
            label = filter.label(),
            selectedKey = filter.name,
            options = options,
            onSelected = { option -> onFilterChange(DownloadsFilter.valueOf(option.key)) },
        )
    }
}

@Composable
private fun DownloadsFilter.label(): String = stringResource(
    when (this) {
        DownloadsFilter.All -> Res.string.library_type_all
        DownloadsFilter.Movies -> Res.string.media_movies
        DownloadsFilter.Series -> Res.string.media_series
    },
)

private fun LazyListScope.downloadsRootContent(
    items: List<DownloadItem>,
    filter: DownloadsFilter,
    query: String,
    onFilterChange: (DownloadsFilter) -> Unit,
    onQueryChange: (String) -> Unit,
    onOpenShowActions: (DownloadItem) -> Unit,
    speeds: Map<String, Long>,
    watchStatusOf: (DownloadItem) -> DownloadWatchStatus,
    onPlay: (DownloadItem) -> Unit,
    onOpenShow: (DownloadItem) -> Unit,
    onOpenActions: (DownloadItem) -> Unit,
) {
    if (items.isEmpty()) {
        item(key = "empty") {
            DownloadsEmptyState(
                title = stringResource(Res.string.downloads_empty_title),
                message = stringResource(Res.string.downloads_empty_message),
            )
        }
        return
    }

    item(key = "controls") {
        DownloadsControls(
            filter = filter,
            query = query,
            onFilterChange = onFilterChange,
            onQueryChange = onQueryChange,
        )
    }

    @Suppress("NAME_SHADOWING")
    val items = items.filter { it.matches(filter, query) }
    if (items.isEmpty()) {
        item(key = "no_results") {
            DownloadsEmptyState(title = stringResource(Res.string.downloads_no_results))
        }
        return
    }

    val activeItems = items.filter { it.status != DownloadStatus.Completed }
    val entries = items.downloadedEntries()

    item(key = "summary") {
        val titleCount = items.distinctBy { it.parentMetaId }.size
        SummaryText(
            listOf(
                pluralStringResource(Res.plurals.downloads_titles, titleCount, titleCount),
                formatBytes(items.sumOf { it.sizeOnDiskBytes }),
            ),
        )
    }

    if (activeItems.isNotEmpty()) {
        item(key = "active_header") {
            val hasDownloading = activeItems.any { it.status == DownloadStatus.Downloading }
            val hasPaused = activeItems.any { it.status == DownloadStatus.Paused }
            SectionHeader(
                title = stringResource(Res.string.downloads_section_active),
                actionText = when {
                    activeItems.size < 2 -> null
                    hasDownloading -> stringResource(Res.string.downloads_pause_all)
                    hasPaused -> stringResource(Res.string.downloads_resume_all)
                    else -> null
                },
                onAction = {
                    if (hasDownloading) {
                        DownloadsRepository.pauseActiveDownloads()
                    } else {
                        DownloadsRepository.resumePausedDownloads()
                    }
                },
            )
        }
        items(items = activeItems, key = { it.id }) { item ->
            ActiveDownloadRow(
                item = item,
                speedBytesPerSecond = speeds[item.id],
                inShowPage = false,
                onToggle = item::toggleTransfer,
                onOpenActions = { onOpenActions(item) },
            )
        }
    }

    if (entries.isNotEmpty()) {
        item(key = "downloaded_header") {
            SectionHeader(
                title = if (filter == DownloadsFilter.All) {
                    stringResource(Res.string.downloads_section_downloaded)
                } else {
                    filter.label()
                },
            )
        }
        items(items = entries, key = { it.key }) { entry ->
            when (entry) {
                is DownloadedEntry.Movie -> DownloadedMovieRow(
                    item = entry.item,
                    watchStatus = watchStatusOf(entry.item),
                    onPlay = { onPlay(entry.item) },
                    onOpenActions = { onOpenActions(entry.item) },
                )
                is DownloadedEntry.Show -> {
                    val cover = entry.episodes.first()
                    DownloadedShowRow(
                        cover = cover,
                        episodeCount = entry.episodes.size,
                        sizeBytes = entry.episodes.sumOf { it.sizeOnDiskBytes },
                        downloadingCount = entry.downloadingCount,
                        onOpen = { onOpenShow(cover) },
                        onOpenActions = { onOpenShowActions(cover) },
                    )
                }
            }
        }
    }
}

private fun LazyListScope.downloadsShowContent(
    episodes: List<DownloadItem>,
    speeds: Map<String, Long>,
    watchStatusOf: (DownloadItem) -> DownloadWatchStatus,
    onPlay: (DownloadItem) -> Unit,
    onOpenActions: (DownloadItem) -> Unit,
) {
    if (episodes.isEmpty()) {
        item(key = "empty") {
            DownloadsEmptyState(title = stringResource(Res.string.downloads_empty_title))
        }
        return
    }

    item(key = "summary") {
        val watchedCount = episodes.count { watchStatusOf(it).isWatched }
        SummaryText(
            listOfNotNull(
                pluralStringResource(Res.plurals.downloads_episodes, episodes.size, episodes.size),
                formatBytes(episodes.sumOf { it.sizeOnDiskBytes }),
                stringResource(Res.string.downloads_watched_count, watchedCount).takeIf { watchedCount > 0 },
            ),
        )
    }

    episodes
        .groupBy { it.seasonNumber ?: 0 }
        .toList()
        .sortedBy { (season, _) -> season }
        .forEach { (season, seasonEpisodes) ->
            item(key = "season_$season") {
                SectionHeader(
                    title = if (season == 0) {
                        stringResource(Res.string.episodes_specials)
                    } else {
                        stringResource(Res.string.episodes_season, season)
                    },
                    detail = listOf(
                        pluralStringResource(Res.plurals.downloads_episodes, seasonEpisodes.size, seasonEpisodes.size),
                        formatBytes(seasonEpisodes.sumOf { it.sizeOnDiskBytes }),
                    ).joinToString(DownloadTextSeparator),
                )
            }
            items(items = seasonEpisodes, key = { it.id }) { item ->
                if (item.status == DownloadStatus.Completed) {
                    DownloadedEpisodeRow(
                        item = item,
                        watchStatus = watchStatusOf(item),
                        onPlay = { onPlay(item) },
                        onOpenActions = { onOpenActions(item) },
                    )
                } else {
                    ActiveDownloadRow(
                        item = item,
                        speedBytesPerSecond = speeds[item.id],
                        inShowPage = true,
                        onToggle = item::toggleTransfer,
                        onOpenActions = { onOpenActions(item) },
                    )
                }
            }
        }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DownloadFolderButton(
    label: String,
    contentDescription: String = label,
    icon: ImageVector,
    enabled: Boolean,
    showLabel: Boolean = false,
    onClick: () -> Unit,
) {
    val tooltipState = rememberTooltipState()
    val scope = rememberCoroutineScope()
    val defaultPosition = TooltipDefaults.rememberPlainTooltipPositionProvider()
    val margin = with(LocalDensity.current) { 8.dp.roundToPx() }
    val positionProvider = remember(defaultPosition, margin) {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize,
            ): IntOffset {
                val preferred = defaultPosition.calculatePosition(anchorBounds, windowSize, layoutDirection, popupContentSize)
                val maxX = (windowSize.width - popupContentSize.width).coerceAtLeast(0)
                val maxY = (windowSize.height - popupContentSize.height).coerceAtLeast(0)
                val insetX = margin.coerceAtMost(maxX / 2)
                val insetY = margin.coerceAtMost(maxY / 2)
                return IntOffset(
                    preferred.x.coerceIn(insetX, maxX - insetX),
                    preferred.y.coerceIn(insetY, maxY - insetY),
                )
            }
        }
    }
    val shape = if (showLabel) MaterialTheme.shapes.medium else CircleShape
    val buttonModifier = Modifier.navigationGlass(shape = shape, backgroundOnly = true)
        .onFocusChanged { focus ->
            if (focus.isFocused) scope.launch { tooltipState.show() }
            else tooltipState.dismiss()
        }
        .remoteNavigationTarget(shape = shape)
    TooltipBox(
        positionProvider = positionProvider,
        tooltip = { PlainTooltip { Text(label) } },
        state = tooltipState,
        focusable = false,
    ) {
        if (showLabel) {
            TextButton(
                onClick = onClick,
                enabled = enabled,
                modifier = buttonModifier,
                shape = shape,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.nuvio.colors.textPrimary),
            ) {
                Text(label)
            }
        } else {
            IconButton(
                onClick = onClick,
                enabled = enabled,
                modifier = buttonModifier,
                colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.nuvio.colors.textPrimary),
            ) {
                Icon(icon, contentDescription = contentDescription)
            }
        }
    }
}

@Composable
private fun SummaryText(parts: List<String>) {
    Text(
        text = parts.joinToString(DownloadTextSeparator),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.nuvio.colors.textSecondary,
    )
}

@Composable
private fun SectionHeader(
    title: String,
    detail: String? = null,
    actionText: String? = null,
    onAction: () -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = NuvioTokens.Space.s8),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NuvioSectionLabel(text = title)
        when {
            actionText != null -> NuvioActionLabel(text = actionText, onClick = onAction)
            detail != null -> Text(
                text = detail,
                style = MaterialTheme.nuvioTypeScale.bodySm,
                color = MaterialTheme.nuvio.colors.textMuted,
            )
        }
    }
}

@Composable
private fun DownloadsEmptyState(
    title: String,
    message: String? = null,
) {
    val tokens = MaterialTheme.nuvio
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = NuvioTokens.Space.s24, vertical = NuvioTokens.Space.s64),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s8),
    ) {
        Box(
            modifier = Modifier
                .padding(bottom = NuvioTokens.Space.s8)
                .size(NuvioTokens.Space.s64)
                .clip(tokens.shapes.avatar)
                .background(tokens.colors.surfaceCard),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Download,
                contentDescription = null,
                tint = tokens.colors.textMuted,
                modifier = Modifier.size(NuvioTokens.Icon.xl),
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = tokens.colors.textPrimary,
            textAlign = TextAlign.Center,
        )
        if (message != null) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.colors.textMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun DeleteDownloadDialog(
    name: String,
    sizeBytes: Long,
    message: String? = null,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    NuvioStatusModal(
        title = stringResource(Res.string.downloads_delete_title, name),
        message = message ?: if (sizeBytes > 0L) {
            stringResource(Res.string.downloads_delete_message, formatBytes(sizeBytes))
        } else {
            stringResource(Res.string.action_delete_confirm_message)
        },
        isVisible = true,
        destructive = true,
        confirmText = stringResource(Res.string.action_delete),
        dismissText = stringResource(Res.string.action_cancel),
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    )
}

private sealed interface DownloadedEntry {
    val key: String
    val addedAtEpochMs: Long

    data class Movie(val item: DownloadItem) : DownloadedEntry {
        override val key: String get() = item.id
        override val addedAtEpochMs: Long get() = item.createdAtEpochMs
    }

    data class Show(
        val episodes: List<DownloadItem>,
        val downloadingCount: Int,
    ) : DownloadedEntry {
        override val key: String get() = "show:${episodes.first().parentMetaId}"
        override val addedAtEpochMs: Long get() = episodes.maxOf { it.createdAtEpochMs }
    }
}

private fun List<DownloadItem>.downloadedEntries(): List<DownloadedEntry> {
    val completed = filter { it.status == DownloadStatus.Completed }
    val downloadingByShow = filter { it.isEpisode && it.status != DownloadStatus.Completed }
        .groupingBy { it.parentMetaId }
        .eachCount()
    val movies = completed
        .filterNot { it.isEpisode }
        .map { DownloadedEntry.Movie(it) }
    val shows = completed
        .filter { it.isEpisode }
        .groupBy { it.parentMetaId }
        .map { (showId, episodes) ->
            DownloadedEntry.Show(
                episodes = episodes.sortedForSeriesDownloads(),
                downloadingCount = downloadingByShow[showId] ?: 0,
            )
        }
    return (movies + shows).sortedByDescending { it.addedAtEpochMs }
}

private fun DownloadItem.toggleTransfer() {
    when (status) {
        DownloadStatus.Downloading -> DownloadsRepository.pauseDownload(id)
        DownloadStatus.Paused -> DownloadsRepository.resumeDownload(id)
        DownloadStatus.Failed -> DownloadsRepository.retryDownload(id)
        DownloadStatus.Completed -> Unit
    }
}
