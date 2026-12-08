package com.nuvio.app.features.details.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nuvio.app.core.ui.AppIconResource
import com.nuvio.app.core.ui.NuvioAsyncImage as AsyncImage
import com.nuvio.app.core.ui.NuvioTokens
import com.nuvio.app.core.ui.appIconPainter
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.core.ui.remoteNavigationTarget
import com.nuvio.app.features.details.MetaPerson
import com.nuvio.app.features.details.MetaTrailer
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.home.components.HomePosterCard
import com.nuvio.app.features.trakt.TraktCommentReview
import com.nuvio.app.features.watching.application.WatchingState
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.action_retry
import nuvio.composeapp.generated.resources.detail_comments_badge_rating
import nuvio.composeapp.generated.resources.detail_comments_likes
import nuvio.composeapp.generated.resources.person_role_creator
import nuvio.composeapp.generated.resources.person_role_director
import nuvio.composeapp.generated.resources.person_role_writer
import nuvio.composeapp.generated.resources.settings_meta_cast
import nuvio.composeapp.generated.resources.xo_details_crew
import nuvio.composeapp.generated.resources.xo_details_load_more
import nuvio.composeapp.generated.resources.xo_details_reveal_spoiler
import nuvio.composeapp.generated.resources.details_show_less
import nuvio.composeapp.generated.resources.details_show_more
import org.jetbrains.compose.resources.stringResource

/** Small uppercase card label, as the lens cards title themselves. */
@Composable
internal fun EnhancedLensLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        modifier = modifier,
        style = MaterialTheme.typography.labelMedium.copy(
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.96.sp,
        ),
        color = MaterialTheme.nuvio.colors.textMuted,
        maxLines = 1,
    )
}

/** Rows of equal cells: as many columns of at least [minCellWidth] as fit, capped at [maxColumns]. */
@Composable
internal fun <T> EnhancedLensGrid(
    items: List<T>,
    minCellWidth: Dp,
    modifier: Modifier = Modifier,
    horizontalGap: Dp = NuvioTokens.Space.s16,
    verticalGap: Dp = NuvioTokens.Space.s16,
    maxColumns: Int = Int.MAX_VALUE,
    cell: @Composable (T) -> Unit,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val columns = ((maxWidth + horizontalGap) / (minCellWidth + horizontalGap)).toInt()
            .coerceIn(1, maxColumns.coerceAtLeast(1))
        Column(verticalArrangement = Arrangement.spacedBy(verticalGap)) {
            items.chunked(columns).forEach { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(horizontalGap)) {
                    rowItems.forEach { item ->
                        Box(modifier = Modifier.weight(1f)) { cell(item) }
                    }
                    repeat(columns - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
internal fun EnhancedPersonAvatar(person: MetaPerson, size: Dp) {
    val colors = MaterialTheme.nuvio.colors
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(colors.textPrimary.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = person.name.split(' ').filter { it.isNotBlank() }.take(2).joinToString("") { it.take(1) }.uppercase(),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = colors.textPrimary,
        )
        person.photo?.takeIf { it.isNotBlank() }?.let { photo ->
            AsyncImage(
                model = photo,
                contentDescription = person.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
    }
}

internal fun personClick(person: MetaPerson, onCastClick: ((MetaPerson, String?) -> Unit)?): (() -> Unit)? =
    if (onCastClick != null && person.tmdbId != null && person.tmdbId > 0) ({ onCastClick(person, null) }) else null

/** Cast lens: a Crew group (directors, creators, writers) above the actor grid. */
@Composable
internal fun EnhancedCastGrid(
    cast: List<MetaPerson>,
    directors: List<String>,
    writers: List<String>,
    onCastClick: ((MetaPerson, String?) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val directorRole = stringResource(Res.string.person_role_director)
    val writerRole = stringResource(Res.string.person_role_writer)
    val creatorRole = stringResource(Res.string.person_role_creator)
    val (crew, actors) = remember(cast, directors, writers, directorRole, writerRole, creatorRole) {
        splitCrew(cast, directors, writers, directorRole, writerRole, creatorRole)
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(28.dp)) {
        if (crew.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                EnhancedLensLabel(stringResource(Res.string.xo_details_crew))
                EnhancedPersonGrid(crew, onCastClick)
            }
        }
        if (actors.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (crew.isNotEmpty()) EnhancedLensLabel(stringResource(Res.string.settings_meta_cast))
                EnhancedPersonGrid(actors, onCastClick)
            }
        }
    }
}

/**
 * Moves people whose role is Director, Creator or Writer out of [cast] and adds the addon's
 * plain-name crew that are missing; an addon name already in Crew is dropped.
 */
private fun splitCrew(
    cast: List<MetaPerson>,
    directors: List<String>,
    writers: List<String>,
    directorRole: String,
    writerRole: String,
    creatorRole: String,
): Pair<List<MetaPerson>, List<MetaPerson>> {
    fun roleRank(role: String?): Int? = when (role?.trim()?.lowercase()) {
        directorRole.lowercase(), creatorRole.lowercase() -> 0
        writerRole.lowercase() -> 1
        else -> null
    }
    val (crew, actors) = cast.partition { roleRank(it.role) != null }
    // An addon name already in Crew is a duplicate; one that only acts here also gets a Crew card,
    // borrowing the actor's photo and link.
    val seen = crew.mapTo(HashSet()) { personNameKey(it.name) }
    val actorsByName = actors.associateBy { personNameKey(it.name) }
    fun addonPerson(name: String, role: String): MetaPerson? {
        val key = personNameKey(name)
        if (name.isBlank() || !seen.add(key)) return null
        return actorsByName[key]?.copy(role = role) ?: MetaPerson(name.trim(), role)
    }
    val addon = directors.mapNotNull { addonPerson(it, directorRole) } + writers.mapNotNull { addonPerson(it, writerRole) }
    return (crew + addon).sortedBy { roleRank(it.role) ?: 2 } to actors
}

private fun personNameKey(name: String): String =
    stripAccents(name).lowercase().split(' ', '\t', '\n').filter { it.isNotEmpty() }.joinToString(" ")

private fun stripAccents(text: String): String = buildString(text.length) {
    text.forEach { c ->
        append(
            when (c) {
                in "àáâãäåāăą" -> 'a'; in "ÀÁÂÃÄÅĀĂĄ" -> 'A'
                in "çćĉċč" -> 'c'; in "ÇĆĈĊČ" -> 'C'
                in "èéêëēĕėęě" -> 'e'; in "ÈÉÊËĒĔĖĘĚ" -> 'E'
                in "ìíîïĩīĭįı" -> 'i'; in "ÌÍÎÏĨĪĬĮİ" -> 'I'
                in "ñńņňŉ" -> 'n'; in "ÑŃŅŇ" -> 'N'
                in "òóôõöøōŏő" -> 'o'; in "ÒÓÔÕÖØŌŎŐ" -> 'O'
                in "ùúûüũūŭůűų" -> 'u'; in "ÙÚÛÜŨŪŬŮŰŲ" -> 'U'
                in "ýÿŷ" -> 'y'; in "ÝŸŶ" -> 'Y'
                in "śŝşšș" -> 's'; in "ŚŜŞŠȘ" -> 'S'
                in "źżž" -> 'z'; in "ŹŻŽ" -> 'Z'
                in "ţťț" -> 't'; in "ŢŤȚ" -> 'T'
                in "ďđ" -> 'd'; in "ĎĐ" -> 'D'
                in "ĺļľŀł" -> 'l'; in "ĹĻĽĿŁ" -> 'L'
                in "ŕřŗ" -> 'r'; in "ŔŘŖ" -> 'R'
                in "ğĝġģ" -> 'g'; in "ĞĜĠĢ" -> 'G'
                else -> c
            },
        )
    }
}.filterNot { it.category == CharCategory.NON_SPACING_MARK }

@Composable
private fun EnhancedPersonGrid(
    people: List<MetaPerson>,
    onCastClick: ((MetaPerson, String?) -> Unit)?,
) {
    val colors = MaterialTheme.nuvio.colors
    val shape = RoundedCornerShape(NuvioTokens.Radius.xl)
    EnhancedLensGrid(items = people, minCellWidth = 260.dp) { person ->
        val onClick = personClick(person, onCastClick)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .remoteNavigationTarget(shape = shape, onSelect = onClick)
                .clip(shape)
                .clickable(enabled = onClick != null) { onClick?.invoke() }
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EnhancedPersonAvatar(person, 88.dp)
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = person.name,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                person.role?.takeIf { it.isNotBlank() }?.let { role ->
                    Text(
                        text = role,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

internal fun trailerThumbnailUrl(trailer: MetaTrailer): String = "https://img.youtube.com/vi/${trailer.key}/hqdefault.jpg"

/** Thumbnail with a play disc; fills whatever size its modifier gives it. */
@Composable
internal fun EnhancedTrailerThumbnail(
    trailer: MetaTrailer,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    caption: String? = null,
    showPlay: Boolean = true,
) {
    val shape = RoundedCornerShape(NuvioTokens.Radius.lg)
    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .remoteNavigationTarget(shape = shape, onSelect = onClick)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = trailerThumbnailUrl(trailer),
            contentDescription = trailer.displayName ?: trailer.name,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.22f)))
        if (showPlay) {
            Box(
                modifier = Modifier.size(44.dp).background(Color.Black.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = appIconPainter(AppIconResource.PlayerPlay),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        caption?.let {
            Text(
                text = it,
                modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 10.dp, vertical = 8.dp),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Extras lens: trailers and clips as a grid of 16:9 tiles. */
@Composable
internal fun EnhancedTrailerGrid(
    trailers: List<MetaTrailer>,
    onTrailerClick: (MetaTrailer) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.nuvio.colors
    EnhancedLensGrid(
        items = trailers,
        minCellWidth = 280.dp,
        modifier = modifier,
        verticalGap = NuvioTokens.Space.s20,
        maxColumns = 4,
    ) { trailer ->
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            EnhancedTrailerThumbnail(
                trailer = trailer,
                onClick = { onTrailerClick(trailer) },
                modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
            )
            Text(
                text = trailer.displayName ?: trailer.name,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val sub = listOfNotNull(
                trailer.type.takeIf { it.isNotBlank() },
                trailer.publishedAt?.take(4)?.takeIf { it.isNotBlank() },
            ).joinToString(" · ")
            if (sub.isNotEmpty()) {
                Text(text = sub, style = MaterialTheme.typography.bodySmall, color = colors.textMuted, maxLines = 1)
            }
        }
    }
}

/** Related lens: posters at the home screen size, wrapping in rows, with an optional label above. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun EnhancedPosterGrid(
    title: String?,
    items: List<MetaPreview>,
    watchedKeys: Set<String>,
    fullyWatchedSeriesKeys: Set<String>,
    onPosterClick: ((MetaPreview) -> Unit)?,
    modifier: Modifier = Modifier,
    footer: String? = null,
) {
    if (items.isEmpty()) return
    // The block is as wide as its widest row and sits centred on the page; rows stay left-aligned
    // inside it, so a short last row lines up under the ones above.
    Column(
        modifier = modifier.fillMaxWidth().wrapContentWidth(Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        title?.takeIf { it.isNotBlank() }?.let { EnhancedLensLabel(it) }
        // Cards keep the poster size chosen for the home screen; rows wrap to the page width.
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s16),
            verticalArrangement = Arrangement.spacedBy(NuvioTokens.Space.s20),
        ) {
          items.forEach { item ->
            HomePosterCard(
                item = item,
                isWatched = WatchingState.isPosterWatched(
                    watchedKeys = watchedKeys,
                    item = item,
                    fullyWatchedSeriesKeys = fullyWatchedSeriesKeys,
                ),
                onClick = onPosterClick?.let { { it(item) } },
            )
        }
        }
        footer?.takeIf { it.isNotBlank() }?.let {
            Text(
                text = it,
                modifier = Modifier.align(Alignment.End),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.nuvio.colors.textMuted,
            )
        }
    }
}

/**
 * Reviews lens: one readable column of reviews split by hairlines, no cards. Select or click
 * expands a review in place; a spoiler is blurred until the first select reveals it.
 */
@Composable
internal fun EnhancedReviewList(
    comments: List<TraktCommentReview>,
    isLoading: Boolean,
    isLoadingMore: Boolean,
    canLoadMore: Boolean,
    error: String?,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.nuvio.colors
    Column(modifier = modifier.widthIn(max = 880.dp).fillMaxWidth()) {
        when {
            comments.isEmpty() && isLoading -> Box(Modifier.fillMaxWidth().padding(vertical = 32.dp), Alignment.Center) {
                CircularProgressIndicator(color = colors.accent, strokeWidth = 3.dp, modifier = Modifier.size(32.dp))
            }
            comments.isEmpty() && !error.isNullOrBlank() -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = error, style = MaterialTheme.typography.bodyMedium, color = colors.textMuted)
                EnhancedLensPillButton(text = stringResource(Res.string.action_retry), onClick = onRetry)
            }
            else -> comments.forEachIndexed { index, review ->
                if (index > 0) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(colors.textPrimary.copy(alpha = 0.08f)))
                }
                EnhancedReviewItem(review)
            }
        }
        if (comments.isNotEmpty() && canLoadMore) {
            Spacer(Modifier.height(NuvioTokens.Space.s16))
            if (isLoadingMore) {
                CircularProgressIndicator(color = colors.accent, strokeWidth = 3.dp, modifier = Modifier.size(28.dp))
            } else {
                EnhancedLensPillButton(text = stringResource(Res.string.xo_details_load_more), onClick = onLoadMore)
            }
        }
    }
}

@Composable
private fun EnhancedReviewItem(review: TraktCommentReview) {
    val colors = MaterialTheme.nuvio.colors
    val shape = RoundedCornerShape(NuvioTokens.Radius.lg)
    var revealed by remember(review.id) { mutableStateOf(false) }
    var expanded by remember(review.id) { mutableStateOf(false) }
    var overflows by remember(review.id) { mutableStateOf(false) }
    val hidden = review.hasSpoilerContent && !revealed
    val onSelect = {
        if (hidden) revealed = true
        else if (overflows || expanded) expanded = !expanded
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .remoteNavigationTarget(shape = shape, onSelect = onSelect)
            .clip(shape)
            .clickable(onClick = onSelect)
            .padding(vertical = NuvioTokens.Space.s16, horizontal = NuvioTokens.Space.s8),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier.size(28.dp).background(colors.textPrimary.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = review.authorDisplayName.take(1).uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary,
                )
            }
            Text(
                text = review.authorDisplayName,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            review.rating?.let { rating ->
                Text(
                    text = stringResource(Res.string.detail_comments_badge_rating, rating),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.accent,
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = stringResource(Res.string.detail_comments_likes, review.likes),
                style = MaterialTheme.typography.labelMedium,
                color = colors.textMuted,
            )
        }
        Text(
            text = review.comment,
            modifier = if (hidden) Modifier.blur(8.dp) else Modifier,
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
            color = colors.textPrimary.copy(alpha = 0.88f),
            maxLines = if (expanded && !hidden) Int.MAX_VALUE else 4,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { if (!expanded) overflows = it.hasVisualOverflow },
        )
        when {
            hidden -> EnhancedLensPillButton(
                text = stringResource(Res.string.xo_details_reveal_spoiler),
                onClick = { revealed = true },
                keyboardTarget = false,
            )
            overflows || expanded -> Text(
                text = stringResource(if (expanded) Res.string.details_show_less else Res.string.details_show_more),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textMuted,
            )
        }
    }
}

/** Outlined pill for small lens actions (reveal, retry, load more). */
@Composable
internal fun EnhancedLensPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    keyboardTarget: Boolean = true,
) {
    val shape = RoundedCornerShape(NuvioTokens.Radius.full)
    Box(
        modifier = modifier
            .height(32.dp)
            .border(1.dp, Color.White.copy(alpha = 0.2f), shape)
            .then(if (keyboardTarget) Modifier.remoteNavigationTarget(shape = shape, onSelect = onClick) else Modifier)
            .clip(shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.nuvio.colors.textPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}
