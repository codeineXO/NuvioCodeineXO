package com.nuvio.app.features.randompicker

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.key.*
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.Extras
import coil3.request.ImageRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.nuvio.app.core.ui.rememberTitleLogosEnabled
import com.nuvio.app.core.ui.*
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.home.components.PersistentHeroBackdropFrame
import com.nuvio.app.features.details.MetaScreenSettingsRepository
import com.nuvio.app.features.details.LocalPersistentHeroDetailsSource
import com.nuvio.app.features.details.PersistentHeroDetails
import com.nuvio.app.features.details.toMetaPreview
import com.nuvio.app.features.details.components.ClickableRatingBadge
import com.nuvio.app.features.details.components.DetailHeroCircleAction
import com.nuvio.app.features.details.components.DetailHeroMetaBadge
import com.nuvio.app.features.details.components.DetailSecondaryAction
import com.nuvio.app.features.details.components.ImdbRatingSourceLabel
import com.nuvio.app.features.details.components.ImdbYellow
import com.nuvio.app.features.details.components.RatingsRow
import com.nuvio.app.features.details.components.desktopYearLabel
import com.nuvio.app.features.details.components.desktopSeasonCountLabel
import com.nuvio.app.features.details.components.formatImdbTitleUrl
import com.nuvio.app.features.details.components.formatOneDecimal
import com.nuvio.app.features.details.formatRuntimeForDisplay
import com.nuvio.app.features.library.LibraryRepository
import com.nuvio.app.features.library.PendingTrackingMembershipRemoval
import com.nuvio.app.features.library.TrackingMembershipRemovalConfirmationHost
import com.nuvio.app.features.library.executeTrackingMembershipOperation
import com.nuvio.app.features.library.rememberIsInLibrary
import com.nuvio.app.features.library.showTrackingMembershipRewriteFeedback
import com.nuvio.app.features.library.toLibraryItem
import com.nuvio.app.features.mdblist.MdbListSettingsRepository
import com.nuvio.app.core.i18n.localizedMediaStatusLabel
import com.nuvio.app.features.player.MediaClassifier
import com.nuvio.app.features.settings.SurfaceStyle
import com.nuvio.app.features.tracking.TrackingMembershipApplyResult
import com.nuvio.app.features.tracking.TrackingProviderId
import com.nuvio.app.features.watchprogress.CurrentDateProvider
import nuvio.composeapp.generated.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun RandomPickerScreen(active: Boolean, onDetails: (MetaPreview) -> Unit, onBack: () -> Unit, model: RandomPickerViewModel) {
    val state by model.uiState.collectAsStateWithLifecycle()
    val ratingSettings by remember {
        MdbListSettingsRepository.ensureLoaded()
        MdbListSettingsRepository.uiState
    }.collectAsStateWithLifecycle()
    LaunchedEffect(model, active, state.resultPopupOpen, state.result?.presentationId, ratingSettings) {
        if (active) model.loadResultRatings(ratingSettings)
    }
    DisposableEffect(model, active) {
        model.setActive(active)
        // The phone remote shows Shuffle while it is on screen here, and drives this same model.
        if (active) com.nuvio.app.features.remote.RemoteShuffle.publish(model)
        onDispose {
            model.setActive(false)
            com.nuvio.app.features.remote.RemoteShuffle.clear(model)
        }
    }
    RandomPickerContent(state, model::update, model::pick, model::reset, onDetails, onBack, model::dismissResult, model::stopSearch, active)
}

private val LocalPickerLabels = staticCompositionLocalOf<Map<StringResource, String>> { emptyMap() }
private val pickerStringResources = listOf(
    Res.string.picker_title,
    Res.string.picker_types,
    Res.string.picker_style,
    Res.string.picker_format,
    Res.string.picker_live_action,
    Res.string.picker_exclude_watched,
    Res.string.picker_all,
    Res.string.picker_movies,
    Res.string.picker_series,
    Res.string.picker_anime,
    Res.string.picker_addon,
    Res.string.picker_catalog,
    Res.string.picker_all_sources,
    Res.string.picker_all_catalogs,
    Res.string.picker_no_sources,
    Res.string.picker_genres,
    Res.string.picker_any_genre,
    Res.string.picker_rating,
    Res.string.picker_any_rating,
    Res.string.picker_year,
    Res.string.picker_any_year,
    Res.string.picker_before_1900,
    Res.string.picker_status,
    Res.string.picker_ongoing,
    Res.string.picker_completed,
    Res.string.picker_exclude,
    Res.string.picker_exclude_hint,
    Res.string.picker_pick,
    Res.string.picker_again,
    Res.string.picker_reset,
    Res.string.picker_details,
    Res.string.picker_back,
    Res.string.picker_edit_filters,
    Res.string.picker_loading,
    Res.string.picker_sampling,
    Res.string.picker_enriching,
    Res.string.picker_timeout,
    Res.string.picker_empty,
    Res.string.picker_no_new_titles,
    Res.string.picker_failed,
    Res.string.picker_partial,
    Res.string.picker_metadata_missing,
    Res.string.picker_persistence_failed,
    Res.string.picker_sampling_hint,
    Res.string.picker_no_description,
    Res.string.picker_source,
    Res.string.picker_retrying,
    Res.string.picker_cancel,
)

@Composable
private fun pickerText(resource: StringResource): String = LocalPickerLabels.current.getValue(resource)

@Composable
internal fun RandomPickerContent(
    state: PickerState,
    update: (PickerFilters) -> Unit,
    pick: () -> Unit,
    reset: () -> Unit,
    onDetails: (MetaPreview) -> Unit,
    onBack: () -> Unit,
    onDismissResult: () -> Unit,
    onCancelSearch: () -> Unit = {},
    active: Boolean = true,
) {
    // Resolve every label before lazy layout and popup subcomposition to avoid blocking resource loads during measurement.
    val labels = pickerStringResources.associateWith { stringResource(it) }
    CompositionLocalProvider(LocalPickerLabels provides labels) {
        SettingsSurfaceStyle {
            RandomPickerBody(state, update, pick, reset, onDetails, onBack, onDismissResult, onCancelSearch, active)
        }
    }
}

@Composable
private fun RandomPickerBody(
    state: PickerState, update: (PickerFilters) -> Unit, pick: () -> Unit, reset: () -> Unit,
    onDetails: (MetaPreview) -> Unit, onBack: () -> Unit, onDismissResult: () -> Unit,
    onCancelSearch: () -> Unit,
    active: Boolean,
) {
    // Shuffle is a root destination. Child overlays register later and can still
    // consume Back/Escape to dismiss themselves (desktop Backspace maps to Escape).
    PlatformBackHandler(enabled = active, onBack = {})
    val result = state.result
    val resultOpen = state.resultPopupOpen && result != null
    val setupAlpha by animateFloatAsState(if (resultOpen) 0f else 1f, tween(220), label = "shuffle_setup_alpha")
    val setupScroll = rememberScrollState()
    val layoutDirection = LocalLayoutDirection.current
    val verticalBar = LocalVerticalBarPadding.current
    // The backdrop runs under the sidebar; only the content is inset past it.
    val sidebarInset = LocalDesktopSidebarContentInset.current
    val handoff = remember { ShuffleHandoff() }
    val detailsSource = LocalPersistentHeroDetailsSource.current
    val latestResult by rememberUpdatedState(result)
    // Details captures this on navigation, the same way Home's persistent hero hands over its artwork.
    DisposableEffect(active, resultOpen, detailsSource) {
        val capture: (String, String) -> PersistentHeroDetails? = { type, id ->
            latestResult?.takeIf { it.preview.type == type && it.preview.id == id }?.let { shown ->
                PersistentHeroDetails(
                    preview = shown.meta.toMetaPreview().copy(
                        id = shown.preview.id, type = shown.preview.type, imdbId = shown.meta.imdbId,
                        runtime = shown.meta.runtime, status = shown.meta.status, ageRating = shown.meta.ageRating,
                        language = shown.meta.language, externalRatings = shown.meta.externalRatings,
                    ),
                    backdrop = handoff.backdrop[shown.presentationId],
                    logo = handoff.logo[shown.presentationId],
                    showMetadataBadge = true,
                )
            }
        }
        if (active && resultOpen) detailsSource?.capture = capture
        onDispose { if (detailsSource?.capture === capture) detailsSource.capture = null }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val contentWidth = maxWidth - sidebarInset
        val sidePadding = (contentWidth * 0.05f).coerceIn(24.dp, 96.dp)
        val wide = contentWidth >= 900.dp
        val insets = PickerInsets(
            start = sidebarInset + verticalBar.calculateStartPadding(layoutDirection) + sidePadding,
            end = verticalBar.calculateEndPadding(layoutDirection),
            sidePadding = sidePadding,
            // Title, hero and actions hug the left edge rather than the centred page margin.
            edgeStart = sidebarInset + verticalBar.calculateStartPadding(layoutDirection) + 28.dp,
            // Without the top navigation bar there is nothing to clear at the top.
            top = if (sidebarInset > 0.dp) 20.dp else 90.dp,
        )
        PickerBackdrop(result, resultOpen, handoff)
        // The filters stay composed under the result so focus returns to the Shuffle button on dismiss.
        CompositionLocalProvider(LocalScreenActive provides (active && !resultOpen)) {
            PickerSetup(state, update, pick, reset, onCancelSearch, insets, setupScroll,
                Modifier.fillMaxSize().graphicsLayer { alpha = setupAlpha }
                    .focusProperties { canFocus = !resultOpen }
                    .testTag("random_picker_list"))
        }
        // Stays drawn while Shuffle fades out; only input and focus follow `active`.
        if (resultOpen && result != null) {
            PickerResultScreen(state, result, active, insets, wide, handoff, pick, { onDetails(result.preview) }, onDismissResult)
        }
    }
}

@Composable
private fun PickerBackdrop(result: PickerResult?, open: Boolean, handoff: ShuffleHandoff) {
    val dim by animateFloatAsState(if (open) 0f else .78f, tween(300), label = "shuffle_backdrop_dim")
    AnimatedContent(result, Modifier.fillMaxSize(), label = "shuffle_backdrop", contentKey = { it?.presentationId },
        transitionSpec = { fadeIn(tween(450)) togetherWith fadeOut(tween(450)) }) { shown ->
        if (shown == null) return@AnimatedContent
        // Same frame and scrims as the persistent hero, so Details (which reuses them) takes over seamlessly.
        Box(Modifier.fillMaxSize().testTag("shuffle_backdrop")) {
            PersistentHeroBackdropFrame(Modifier.matchParentSize()) {
            val backdropUrl = shown.meta.background?.takeIf { it.isNotBlank() }
            var backdropFailed by remember(backdropUrl) { mutableStateOf(false) }
            ShuffleArtworkImage(
                if (backdropUrl == null || backdropFailed) shown.meta.poster else backdropUrl,
                null,
                Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
                alignment = BiasAlignment(0f, DesktopBackdropVerticalBias),
                onFailed = { if (backdropUrl != null) backdropFailed = true },
                onLoaded = { painter -> if (backdropUrl != null && !backdropFailed) handoff.backdrop[shown.presentationId] = painter },
            )
            }
            Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = dim)))
        }
    }
}

private class PickerField(val weight: Float, val content: @Composable (Modifier?) -> Unit)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PickerFieldRow(wide: Boolean, vararg fields: PickerField) {
    if (wide) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.Top) {
            fields.forEach { it.content(Modifier.weight(it.weight)) }
        }
    } else {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            fields.forEach { it.content(null) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PickerSetup(
    state: PickerState, update: (PickerFilters) -> Unit, pick: () -> Unit, reset: () -> Unit,
    onCancelSearch: () -> Unit, insets: PickerInsets, scrollState: ScrollState, modifier: Modifier,
) {
    val filters = state.filters
    val canPick = !state.picking && state.phase != PickerPhase.LoadingSources &&
        state.sources.any { it.selectedBy(filters) } && filters.isValid()
    val tokens = MaterialTheme.nuvio
    val compatible = state.sources.filter { it.compatible(filters) && it.unsupportedRequired.isEmpty() }
    val scoped = compatible.filter { filters.addonUrl == null || it.manifestUrl == filters.addonUrl }
    val currentYear = remember { CurrentDateProvider.todayIsoDate().take(4).toInt() }
    Column(modifier.padding(top = insets.top, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth().padding(start = insets.edgeStart, end = insets.end + insets.sidePadding).testTag("shuffle_header"),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Default.Casino, null, Modifier.size(26.dp), tint = tokens.colors.textPrimary)
            Text(pickerText(Res.string.picker_title), style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold, color = tokens.colors.textPrimary)
        }
        SettingsAwareSurface(Modifier.weight(1f, fill = false).padding(start = insets.start, end = insets.end + insets.sidePadding)
            .widthIn(max = PickerMaxWidth).fillMaxWidth()
            .testTag("shuffle_filter_panel"), shape = tokens.shapes.card,
            color = tokens.colors.surface, contentColor = tokens.colors.textPrimary, panel = true) {
            RemoteNavigationControls(page = "shuffle_filters", row = 0, rememberPosition = true, allowUpToNavigation = true) {
            BoxWithConstraints {
            val wide = maxWidth >= 840.dp
            Column {
                Column(Modifier.weight(1f, fill = false).verticalScroll(scrollState)
                    .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    Text(pickerText(Res.string.picker_types), style = MaterialTheme.typography.titleMedium)
                    PickerFieldRow(wide,
                        PickerField(1f) { m ->
                            PickerDropdown(pickerText(Res.string.picker_style), filters.contentStyle,
                                listOf("" to Res.string.picker_all, "live_action" to Res.string.picker_live_action, "anime" to Res.string.picker_anime)
                                    .map { NuvioDropdownOption(it.first, pickerText(it.second)) }, "shuffle_style", modifier = m) {
                                update(filters.copy(contentStyle = it.orEmpty()))
                            }
                        },
                        PickerField(1f) { m ->
                            PickerDropdown(pickerText(Res.string.picker_format), filters.format,
                                listOf("" to Res.string.picker_all, "movie" to Res.string.picker_movies, "series" to Res.string.picker_series)
                                    .map { NuvioDropdownOption(it.first, pickerText(it.second)) }, "shuffle_format", modifier = m) {
                                update(filters.copy(format = it.orEmpty(), status = if (it == "movie") "" else filters.status))
                            }
                        },
                        PickerField(1f) { m ->
                            Column(m ?: Modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(pickerText(Res.string.picker_status), style = MaterialTheme.typography.labelLarge)
                                PickerStatusChips(filters, update)
                            }
                        },
                    )
                    PickerFieldRow(wide,
                        PickerField(1f) { m ->
                            PickerDropdown(pickerText(Res.string.picker_addon), filters.addonUrl,
                                listOf(NuvioDropdownOption("", pickerText(Res.string.picker_all_sources))) +
                                    compatible.distinctBy { it.manifestUrl }.map { NuvioDropdownOption(it.manifestUrl, it.addonName) },
                                "shuffle_addon", modifier = m) {
                                update(filters.copy(addonUrl = it))
                            }
                        },
                        PickerField(2f) { m ->
                            PickerDropdown(pickerText(Res.string.picker_catalog), filters.catalogKey,
                                listOf(NuvioDropdownOption("", pickerText(Res.string.picker_all_catalogs))) + scoped.map { source ->
                                    val duplicate = scoped.count { it.catalog.name.equals(source.catalog.name, true) } > 1
                                    NuvioDropdownOption(source.key, if (duplicate) "${source.catalog.name} · ${source.addonName} · ${source.catalog.type}" else source.catalog.name)
                                }, "shuffle_catalog", expandLabel = true, modifier = m) { update(filters.copy(catalogKey = it)) }
                        },
                    )
                    PickerFieldRow(wide,
                        PickerField(1f) { m ->
                            PickerDropdown(pickerText(Res.string.picker_genres), filters.genre,
                                listOf(NuvioDropdownOption("", pickerText(Res.string.picker_any_genre))) + state.genres.map { NuvioDropdownOption(it, it) },
                                "shuffle_genre", modifier = m) { update(filters.copy(genre = it)) }
                        },
                        PickerField(1f) { m ->
                            PickerDropdown(pickerText(Res.string.picker_rating), filters.minimumRating?.toString(),
                                listOf(NuvioDropdownOption("", pickerText(Res.string.picker_any_rating))) + (1..9).map { NuvioDropdownOption("$it", "$it+") },
                                "shuffle_rating", modifier = m) { update(filters.copy(minimumRating = it?.toInt())) }
                        },
                        PickerField(1f) { m ->
                            PickerDropdown(pickerText(Res.string.picker_year), filters.decade?.toString(),
                                listOf(NuvioDropdownOption("", pickerText(Res.string.picker_any_year))) + pickerDecades(currentYear).map {
                                    NuvioDropdownOption("$it", if (it == -1) pickerText(Res.string.picker_before_1900) else "${it}s")
                                }, "shuffle_year", modifier = m) { update(filters.copy(decade = it?.toInt())) }
                        },
                    )
                    if (compatible.isEmpty()) Text(pickerText(Res.string.picker_no_sources), color = tokens.colors.textSecondary)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        PickerFieldRow(wide,
                            PickerField(1f) { m ->
                                Row((m ?: Modifier).remoteNavigationTarget().testTag("shuffle_exclude_watched")
                                    .toggleable(filters.excludeWatched, role = Role.Checkbox, onValueChange = { update(filters.copy(excludeWatched = it)) }),
                                    verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(filters.excludeWatched, null)
                                    Text(pickerText(Res.string.picker_exclude_watched), style = MaterialTheme.typography.bodyMedium)
                                }
                            },
                            PickerField(2f) { m ->
                                Row((m ?: Modifier).remoteNavigationTarget().toggleable(filters.excludePrevious, role = Role.Checkbox,
                                    onValueChange = { update(filters.copy(excludePrevious = it)) }), verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(filters.excludePrevious, null)
                                    Text(pickerText(Res.string.picker_exclude), style = MaterialTheme.typography.bodyMedium)
                                }
                            },
                        )
                        Text(pickerText(Res.string.picker_exclude_hint), style = MaterialTheme.typography.bodySmall, color = tokens.colors.textSecondary)
                    }
                }
                HorizontalDivider(color = tokens.colors.borderDefault)
                Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.remoteNavigationTarget(onSelect = { if (canPick) pick() })
                            .then(if (LocalRemoteNavigation.current != null) Modifier.focusable() else Modifier)
                            .semantics { if (!canPick) disabled() }
                            .testTag("shuffle_pick")) {
                            Button(onClick = { if (canPick) pick() }, modifier = Modifier.excludeFromRemoteNavigation(),
                                enabled = canPick) {
                                Icon(Icons.Default.Casino, null, Modifier.size(20.dp)); Spacer(Modifier.width(8.dp))
                                Text(pickerText(if (state.result == null) Res.string.picker_pick else Res.string.picker_again))
                            }
                        }
                        OutlinedButton(reset, modifier = Modifier.remoteNavigationTarget()) { Text(pickerText(Res.string.picker_reset)) }
                        if (state.picking) OutlinedButton(onCancelSearch, modifier = Modifier.remoteNavigationTarget().testTag("shuffle_cancel")) {
                            Text(pickerText(Res.string.picker_cancel))
                        }
                        PickerFeedback(state, Modifier.weight(1f), inline = true, maxLines = 2)
                    }
                    Text(pickerText(Res.string.picker_sampling_hint), style = MaterialTheme.typography.bodySmall, color = tokens.colors.textSecondary)
                }
            }
            }
            }
        }
    }
}

private val PickerMaxWidth = 1400.dp

/** The newest painter loaded for one pick; older picks are dropped. */
private class LatestPainter {
    private var id = -1L
    private var painter: Painter? = null
    operator fun set(presentationId: Long, value: Painter) { id = presentationId; painter = value }
    operator fun get(presentationId: Long): Painter? = painter.takeIf { id == presentationId }
}

/** Artwork Shuffle already decoded, handed to Details so it opens without reloading it. */
private class ShuffleHandoff {
    val backdrop = LatestPainter()
    val logo = LatestPainter()
}

private class PickerInsets(val start: Dp, val end: Dp, val sidePadding: Dp, val top: Dp, val edgeStart: Dp)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PickerStatusChips(filters: PickerFilters, update: (PickerFilters) -> Unit) {
    val tokens = MaterialTheme.nuvio
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("" to Res.string.picker_all, "ongoing" to Res.string.picker_ongoing, "completed" to Res.string.picker_completed).forEach { (value, label) ->
            val enabled = filters.format != "movie"
            val selected = filters.status == value
            val shape = tokens.shapes.compactCard
            Row(Modifier.heightIn(min = 40.dp)
                .navigationGlass(shape = shape, backgroundOnly = true)
                .background(when {
                    selected && enabled -> tokens.colors.accent.copy(alpha = tokens.opacity.selected)
                    LocalSurfaceStyle.current == SurfaceStyle.Flat -> tokens.colors.surface
                    else -> Color.Transparent
                })
                .border(tokens.borders.thin, if (selected && enabled) tokens.colors.accent else tokens.colors.borderDefault, shape)
                .then(if (enabled) Modifier.remoteNavigationTarget(shape = shape) else Modifier)
                .testTag("shuffle_status_$value")
                .selectable(selected = selected, enabled = enabled, role = Role.RadioButton,
                    onClick = { update(filters.copy(status = value)) })
                .padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(pickerText(label), style = MaterialTheme.typography.labelLarge,
                    color = when {
                        !enabled -> tokens.colors.textDisabled
                        selected -> tokens.colors.accent
                        else -> tokens.colors.textPrimary
                    })
            }
        }
    }
}

@Composable
private fun PickerDropdown(title: String, selected: String?, options: List<NuvioDropdownOption>, tag: String,
    expandLabel: Boolean = false, modifier: Modifier? = null, onSelected: (String?) -> Unit) {
    val width = modifier ?: if (expandLabel) Modifier.widthIn(min = 240.dp).width(IntrinsicSize.Max) else Modifier.width(240.dp)
    Column(width.testTag(tag), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge)
        NuvioDropdownChip(title, options.firstOrNull { it.key == selected.orEmpty() }?.label ?: options.first().label,
            selected.orEmpty(), options, onSelected = { onSelected(it.key.takeIf(String::isNotEmpty)) },
            modifier = Modifier.fillMaxWidth(), wrapFilterLabels = true, wrapSelectedLabel = !expandLabel,
            rememberKeyboardSelection = true,
            useGlass = LocalSurfaceStyle.current != SurfaceStyle.Flat)
    }
}

@Composable
private fun PickerFeedback(state: PickerState, modifier: Modifier = Modifier, inline: Boolean = false,
    maxLines: Int = 1, contentColor: Color = MaterialTheme.nuvio.colors.textPrimary) {
    val message = when (state.phase) {
        PickerPhase.LoadingSources -> Res.string.picker_loading
        PickerPhase.Sampling -> Res.string.picker_sampling
        PickerPhase.Enriching -> Res.string.picker_enriching
        PickerPhase.Empty -> Res.string.picker_empty
        PickerPhase.NoNewTitles -> Res.string.picker_no_new_titles
        PickerPhase.Retrying -> Res.string.picker_retrying
        PickerPhase.Failed -> if (state.timedOut) Res.string.picker_timeout else Res.string.picker_failed
        else -> null
    }
    if (inline) {
        val messages = listOfNotNull(message,
            Res.string.picker_partial.takeIf { state.failedSources > 0 },
            Res.string.picker_metadata_missing.takeIf { state.metadataFailures > 0 },
            Res.string.picker_persistence_failed.takeIf { state.persistenceFailed })
            .map { pickerText(it) }.joinToString(" · ")
        // Reserve the feedback slot even when idle so loading never shifts the actions.
        Row(modifier.heightIn(min = 40.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) {
                if (state.picking || state.phase == PickerPhase.LoadingSources) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                }
            }
            Text(messages, modifier = Modifier.weight(1f), maxLines = maxLines, overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall,
                color = if (state.persistenceFailed) MaterialTheme.colorScheme.error else contentColor)
        }
        return
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (state.picking || state.phase == PickerPhase.LoadingSources) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (message != null) Text(pickerText(message), color = contentColor)
        if (state.failedSources > 0) Text(pickerText(Res.string.picker_partial))
        if (state.metadataFailures > 0) Text(pickerText(Res.string.picker_metadata_missing))
        if (state.persistenceFailed) Text(pickerText(Res.string.picker_persistence_failed), color = MaterialTheme.colorScheme.error)
    }
}

@Composable
private fun pickerFilterSummary(state: PickerState): String {
    val f = state.filters
    val parts = buildList {
        when (f.contentStyle) {
            "live_action" -> add(pickerText(Res.string.picker_live_action))
            "anime" -> add(pickerText(Res.string.picker_anime))
        }
        when (f.format) {
            "movie" -> add(pickerText(Res.string.picker_movies))
            "series" -> add(pickerText(Res.string.picker_series))
        }
        if (f.format != "movie") when (f.status) {
            "ongoing" -> add(pickerText(Res.string.picker_ongoing))
            "completed" -> add(pickerText(Res.string.picker_completed))
        }
        f.addonUrl?.let { url -> state.sources.firstOrNull { it.manifestUrl == url }?.addonName }?.let(::add)
        f.catalogKey?.let { key -> state.sources.firstOrNull { it.key == key }?.catalog?.name }?.let(::add)
        f.genre?.let(::add)
        f.minimumRating?.let { add("$it+") }
        f.decade?.let { add(if (it == -1) pickerText(Res.string.picker_before_1900) else "${it}s") }
        if (f.excludeWatched) add(pickerText(Res.string.picker_exclude_watched))
    }
    return parts.ifEmpty { listOf(pickerText(Res.string.picker_all)) }.joinToString(" · ")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PickerResultScreen(
    state: PickerState, result: PickerResult, active: Boolean, insets: PickerInsets, wide: Boolean, handoff: ShuffleHandoff,
    pick: () -> Unit, details: () -> Unit, dismiss: () -> Unit,
) {
    val modalFocus = remember { FocusRequester() }
    val againFocus = remember { FocusRequester() }
    val summary = pickerFilterSummary(state)
    PlatformBackHandler(enabled = active, onBack = dismiss)
    AppOverlayInput {
    SettingsOverlaySurfaceLayer {
        LaunchedEffect(state.picking, active) {
            if (active && state.picking) {
                withFrameNanos { }
                againFocus.requestFocus()
            }
        }
        LaunchedEffect(active) {
            if (!active) return@LaunchedEffect
            withFrameNanos { }
            if (state.picking) againFocus.requestFocus() else modalFocus.requestFocus()
        }
        RemoteNavigationControls(page = "shuffle_result", row = 0, rememberPosition = true, allowUpToNavigation = true) {
        Box(Modifier.fillMaxSize()
            // Swallow pointer input so the hidden filters underneath never react.
            .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent() } }
            .remoteNavigationModal(trapFocus = false)
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && (event.key == Key.Escape || event.key == Key.Back)) {
                    dismiss(); true
                } else false
            }.testTag("shuffle_result")) {
            Column(Modifier.fillMaxSize().padding(top = insets.top)) {
                // The top strip hugs the window edge; the hero keeps the page margin.
                Row(Modifier.fillMaxWidth().padding(start = insets.edgeStart, end = insets.end + 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                    Row(Modifier.clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = .40f)).padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("shuffle_filter_summary"),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Casino, null, Modifier.size(18.dp), tint = Color.White.copy(alpha = .85f))
                        Text(summary, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = .90f),
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    }
                    OutlinedButton(dismiss, modifier = Modifier.remoteNavigationTarget().testTag("shuffle_edit_filters"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = .45f))) {
                        Icon(Icons.Default.Tune, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp))
                        Text(pickerText(Res.string.picker_edit_filters))
                    }
                }
                Spacer(Modifier.weight(1f))
                Column(Modifier.fillMaxWidth().padding(start = insets.edgeStart, end = insets.end + insets.sidePadding)) {
                AnimatedContent(result, label = "shuffle_result_info", contentKey = { it.presentationId },
                    transitionSpec = { fadeIn(tween(380, delayMillis = 80)) togetherWith fadeOut(tween(200)) }) { shown ->
                    // Same pick may refresh (ratings, logo); always draw the latest copy of it.
                    val current = if (shown.presentationId == result.presentationId) result else shown
                    val heroModifier = Modifier.excludeFromRemoteNavigation()
                        .clickable(remember { MutableInteractionSource() }, indication = null, enabled = !state.picking,
                            onClickLabel = pickerText(Res.string.picker_details), onClick = details)
                        .testTag("shuffle_artwork")
                    Box(Modifier.fillMaxWidth()) {
                        Box(heroModifier.widthIn(max = 1040.dp).fillMaxWidth(if (wide) .60f else 1f)) { PickerHeroInfo(current, handoff) }
                    }
                }
                Spacer(Modifier.height(24.dp))
                Row(Modifier.widthIn(max = 1000.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    // The focus stop survives while the actual button is disabled.
                    Box(Modifier.focusRequester(modalFocus)
                        .remoteNavigationTarget(initialFocus = true, onSelect = { if (!state.picking) details() })
                        .then(if (LocalRemoteNavigation.current != null) Modifier.focusable() else Modifier)
                        .semantics { if (state.picking) disabled() }
                        .testTag("shuffle_details")) {
                        Button(onClick = { if (!state.picking) details() }, enabled = !state.picking,
                            modifier = Modifier.excludeFromRemoteNavigation()) {
                            Text(pickerText(Res.string.picker_details))
                        }
                    }
                    // The focus stop survives while the actual button is disabled.
                    Box(Modifier.focusRequester(againFocus)
                        .remoteNavigationTarget(onSelect = { if (!state.picking) pick() })
                        .then(if (LocalRemoteNavigation.current != null) Modifier.focusable() else Modifier)
                        .semantics { if (state.picking) disabled() }
                        .testTag("shuffle_again")) {
                        OutlinedButton(onClick = { if (!state.picking) pick() }, enabled = !state.picking,
                            modifier = Modifier.excludeFromRemoteNavigation(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = .45f))) {
                            Icon(Icons.Default.Casino, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp))
                            Text(pickerText(Res.string.picker_again))
                        }
                    }
                    PickerWatchedButton(result, enabled = !state.picking)
                    PickerLibraryButton(result, enabled = !state.picking)
                    PickerFeedback(state, modifier = Modifier.weight(1f), inline = true, contentColor = Color.White)
                }
                }
                // Lifts the hero off the bottom edge.
                Spacer(Modifier.weight(.45f))
            }
        }
        }
    }
    }
}

@Composable
private fun PickerWatchedButton(result: PickerResult, enabled: Boolean) {
    val preview = result.preview
    val watchedUiState by remember {
        com.nuvio.app.features.watched.WatchedRepository.ensureLoaded()
        com.nuvio.app.features.watched.WatchedRepository.uiState
    }.collectAsStateWithLifecycle()
    val fullyWatchedSeriesKeys by com.nuvio.app.features.watched.WatchedRepository.fullyWatchedSeriesKeys.collectAsStateWithLifecycle()
    val isWatched = remember(watchedUiState.watchedKeys, fullyWatchedSeriesKeys, preview) {
        com.nuvio.app.features.watching.application.WatchingState.isPosterWatched(
            watchedKeys = watchedUiState.watchedKeys,
            item = preview,
            fullyWatchedSeriesKeys = fullyWatchedSeriesKeys,
        )
    }
    val scope = rememberCoroutineScope()
    var busy by remember(preview.id) { mutableStateOf(false) }
    val canClick = enabled && !busy
    // Same circle and order as the enhanced details hero: watched, then library.
    DetailHeroCircleAction(
        action = DetailSecondaryAction(
            label = stringResource(if (isWatched) Res.string.hero_mark_unwatched else Res.string.hero_mark_watched),
            icon = if (isWatched) Icons.Default.CheckCircle else Icons.Default.CheckCircleOutline,
            isActive = isWatched,
            onClick = {
                if (canClick) {
                    busy = true
                    scope.launch {
                        try { com.nuvio.app.features.watching.application.WatchingActions.togglePosterWatched(preview) } finally { busy = false }
                    }
                }
            },
        ),
        circleSize = 40.dp,
        modifier = Modifier.semantics { if (!canClick) disabled() }.testTag("shuffle_watched"),
        enabled = canClick,
    )
}

@Composable
private fun PickerLibraryButton(result: PickerResult, enabled: Boolean) {
    val meta = result.meta
    val isSaved = rememberIsInLibrary(meta.id, meta.type)
    val scope = rememberCoroutineScope()
    val failedMessage = stringResource(Res.string.tracking_lists_update_failed)
    var busy by remember(meta.id) { mutableStateOf(false) }
    var pendingRemoval by remember { mutableStateOf<PendingTrackingMembershipRemoval?>(null) }
    val canClick = enabled && !busy
    val toggle = {
        if (canClick) {
            busy = true
            val item = meta.toLibraryItem(savedAtEpochMs = 0L)
            scope.launch {
                val operation: suspend (Set<TrackingProviderId>) -> TrackingMembershipApplyResult = { confirmed ->
                    LibraryRepository.toggleSaved(item = item, confirmedRemovalProviders = confirmed)
                }
                val onFailure: suspend (Throwable) -> Unit = { error -> NuvioToastController.show(error.message ?: failedMessage) }
                executeTrackingMembershipOperation(
                    operation = { operation(emptySet()) },
                    onSuccess = { applied ->
                        if (applied.requiresRemovalConfirmation) {
                            pendingRemoval = PendingTrackingMembershipRemoval(
                                itemTitle = item.name,
                                confirmations = applied.requiredRemovalConfirmations,
                                retry = operation,
                                onApplied = ::showTrackingMembershipRewriteFeedback,
                                onFailure = onFailure,
                            )
                        } else {
                            showTrackingMembershipRewriteFeedback(applied)
                        }
                    },
                    onFailure = onFailure,
                )
                busy = false
            }
        }
    }
    // Same ringed circle as the enhanced details hero; dims while a pick or save is running.
    DetailHeroCircleAction(
        action = DetailSecondaryAction(
            label = stringResource(if (isSaved) Res.string.hero_remove_from_library else Res.string.hero_add_to_library),
            icon = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
            isActive = isSaved,
            onClick = { toggle() },
        ),
        circleSize = 40.dp,
        modifier = Modifier.semantics { if (!canClick) disabled() }.testTag("shuffle_library"),
        enabled = canClick,
    )
    TrackingMembershipRemovalConfirmationHost(pending = pendingRemoval, onPendingChange = { pendingRemoval = it })
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PickerHeroInfo(result: PickerResult, handoff: ShuffleHandoff? = null) {
    val meta = result.meta
    val ratingSettings by remember {
        MdbListSettingsRepository.ensureLoaded()
        MdbListSettingsRepository.uiState
    }.collectAsStateWithLifecycle()
    val metaSettings by remember {
        MetaScreenSettingsRepository.ensureLoaded()
        MetaScreenSettingsRepository.uiState
    }.collectAsStateWithLifecycle()
    val externalRatings = meta.externalRatings.takeIf { ratingSettings.isActive }.orEmpty()
    val titleLogosEnabled = rememberTitleLogosEnabled()
    val logoModel = meta.logo?.takeIf { titleLogosEnabled && it.isNotBlank() }
    var logoFailed by remember(logoModel) { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when {
            logoModel != null && !logoFailed -> ShuffleArtworkImage(
                logoModel, meta.name, Modifier.widthIn(max = 420.dp).fillMaxWidth().height(96.dp),
                contentScale = ContentScale.Fit, alignment = Alignment.CenterStart, onFailed = { logoFailed = true },
                onLoaded = { handoff?.logo?.set(result.presentationId, it) },
            )
            titleLogosEnabled && result.logoLookupPending -> Spacer(Modifier.height(96.dp))
            else -> Text(meta.name, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = Color.White)
        }
        val kind = when {
            MediaClassifier.classify(meta).isAnime -> Res.string.picker_anime
            meta.type.equals("movie", true) -> Res.string.picker_movies
            else -> Res.string.picker_series
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
            itemVerticalAlignment = Alignment.CenterVertically) {
            val summary = listOfNotNull(desktopYearLabel(meta),
                desktopSeasonCountLabel(meta).takeUnless { meta.type.equals("movie", true) },
                formatRuntimeForDisplay(meta.runtime), pickerText(kind),
                meta.language?.trim()?.takeIf { it.isNotEmpty() }?.uppercase())
            summary.forEach { Text(it, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = .85f)) }
            val status = meta.status?.takeIf { it.isNotBlank() }?.let {
                localizedMediaStatusLabel(it, !meta.type.equals("movie", true)).uppercase()
            }
            val badges = listOfNotNull(meta.ageRating?.takeIf { it.isNotBlank() }, status)
            if (badges.isNotEmpty()) DetailHeroMetaBadge(badges.first(), secondaryText = badges.getOrNull(1), contentColor = Color.White)
        }
        if (externalRatings.isNotEmpty()) {
            RatingsRow(externalRatings, wrap = true, compact = true)
        } else if (metaSettings.showOverallRatings) {
            meta.pickerRating()?.takeIf { it > 0 }?.let { rating ->
                val imdbUrl = formatImdbTitleUrl(meta.imdbId)
                    ?: formatImdbTitleUrl(meta.id)
                    ?: formatImdbTitleUrl(result.preview.id)
                ClickableRatingBadge(url = imdbUrl) {
                    ImdbRatingSourceLabel(storeTextStyle = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.width(5.dp))
                    Text(formatOneDecimal(rating), fontWeight = FontWeight.Bold, color = ImdbYellow)
                }
            }
        }
        if (meta.genres.isNotEmpty()) Text(meta.genres.joinToString(" · "), color = Color.White.copy(alpha = .80f))
        Text(meta.description ?: pickerText(Res.string.picker_no_description),
            // 520dp matches the details/streams/home synopsis cap.
            modifier = Modifier.widthIn(max = 520.dp),
            style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Justify,
            color = Color.White.copy(alpha = .90f), maxLines = 4, overflow = TextOverflow.Ellipsis)
        Text("${pickerText(Res.string.picker_source)}: ${result.source.addonName} · ${result.source.catalog.name}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = .70f))
    }
}

private val ShuffleArtworkAttempt = Extras.Key<Int>(0)

/** Keep recoverable URLs and restart failed visible loads without bypassing the normal image cache. */
@Composable
private fun ShuffleArtworkImage(
    model: Any?, description: String?, modifier: Modifier, contentScale: ContentScale,
    alignment: Alignment = Alignment.Center, onFailed: () -> Unit = {}, onLoaded: (Painter) -> Unit = {},
) {
    if (model == null) return
    val context = LocalPlatformContext.current
    var attempt by remember(model) { mutableIntStateOf(0) }
    var failure by remember(model) { mutableIntStateOf(0) }
    LaunchedEffect(failure) {
        if (failure > attempt && attempt < 3) {
            delay(750L * failure)
            attempt = failure
        }
    }
    val request = remember(context, model, attempt) {
        (if (model is ImageRequest) model.newBuilder() else ImageRequest.Builder(context).data(model))
            .apply { extras[ShuffleArtworkAttempt] = attempt }.build()
    }
    AsyncImage(request, description, modifier, contentScale = contentScale, alignment = alignment,
        onSuccess = { onLoaded(it.painter) },
        onError = { if (attempt < 3) failure = attempt + 1 else onFailed() })
}
