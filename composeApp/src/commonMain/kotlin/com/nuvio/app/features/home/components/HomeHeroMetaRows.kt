package com.nuvio.app.features.home.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.format.formatReleaseDateForDisplay
import com.nuvio.app.core.i18n.localizedMediaStatusLabel
import com.nuvio.app.core.i18n.mediaStatusLabel
import com.nuvio.app.features.details.components.ClickableRatingBadge
import com.nuvio.app.features.details.components.RatingBadge
import com.nuvio.app.features.details.components.DetailHeroMetaBadge
import com.nuvio.app.features.details.components.ImdbRatingSourceLabel
import com.nuvio.app.features.details.components.ImdbYellow
import com.nuvio.app.features.details.components.RatingsRow
import com.nuvio.app.features.details.components.formatImdbTitleUrl
import com.nuvio.app.features.details.components.formatOneDecimal
import com.nuvio.app.features.details.components.imdbRatingBadge
import com.nuvio.app.features.details.components.ratingBadges
import com.nuvio.app.features.details.components.metaBadgeHeight
import com.nuvio.app.features.details.formatRuntimeForDisplay
import com.nuvio.app.features.details.MetaExternalRating
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.home.heroRatings
import com.nuvio.app.features.mdblist.MdbListMetadataService.extractImdbId
import com.nuvio.app.features.mdblist.MdbListMetadataService.PROVIDER_IMDB
import com.nuvio.app.isDesktop
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.media_movie
import nuvio.composeapp.generated.resources.media_series
import nuvio.composeapp.generated.resources.media_tv
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

private const val HERO_RATINGS_LIMIT = 3

/**
 * What [HomeHeroMetaRows] shows, as text for the phone remote: the facts (type, genre, runtime, release), the
 * age rating and status badge, the language and the ratings.
 */
internal data class HeroInfo(
    val facts: List<String>,
    val badges: List<String>,
    val language: String?,
    val ratings: List<RatingBadge>,
)

internal suspend fun MetaPreview.heroInfo(showImdbRating: Boolean, showMdbListRatings: Boolean): HeroInfo {
    val type = type.trim().lowercase()
    val isSeries = type == "series" || type == "tv"
    val typeLabel = when (type) {
        "movie" -> getString(Res.string.media_movie)
        "series" -> getString(Res.string.media_series)
        else -> this.type.replaceFirstChar(Char::uppercase)
    }
    val status = status?.trim()?.takeIf { it.isNotBlank() }?.let { mediaStatusLabel(it, isSeries).uppercase() }
    val heroRatings = heroRatings(showImdbRating, showMdbListRatings)
    return HeroInfo(
        facts = listOfNotNull(
            typeLabel.takeIf { it.isNotBlank() },
            genres.firstOrNull()?.takeIf { it.isNotBlank() },
            formatRuntimeForDisplay(runtime)?.takeIf { it.isNotBlank() },
            releaseInfo?.takeIf { it.isNotBlank() }?.let(::formatReleaseDateForDisplay),
        ),
        badges = listOfNotNull(ageRating?.trim()?.takeIf { it.isNotBlank() }, status),
        language = language?.trim()?.takeIf { it.isNotBlank() }?.uppercase(),
        ratings = ratingBadges(heroRatings.external).ifEmpty {
            listOfNotNull(heroRatings.imdb?.toDoubleOrNull()?.let(::imdbRatingBadge))
        },
    )
}

@Composable
internal fun HomeHeroMetaRows(
    item: MetaPreview,
    isTablet: Boolean,
    showImdbRating: Boolean,
    showMdbListRatings: Boolean,
    ratingsRowHeight: Dp? = null,
    modifier: Modifier = Modifier,
    showMetadataBadge: Boolean = true,
    ratingsBelow: Boolean = false,
    /** Facts that arrive late fade in one by one while the rest slide aside (the persistent home hero). */
    animateChanges: Boolean = false,
) {
    if (ratingsBelow) {
        HomeHeroFactsLine(item = item, showMetadataBadge = showMetadataBadge, animate = animateChanges, modifier = modifier)
        return
    }
    val type = item.type.trim().lowercase()
    val isSeries = type == "series" || type == "tv"
    val typeLabel = when (type) {
        "movie" -> stringResource(Res.string.media_movie)
        "series" -> stringResource(Res.string.media_series)
        else -> item.type.replaceFirstChar(Char::uppercase)
    }
    val genre = item.genres.firstOrNull()?.takeIf { it.isNotBlank() }
    val runtime = formatRuntimeForDisplay(item.runtime)?.takeIf { it.isNotBlank() }
    val release = item.releaseInfo?.takeIf { it.isNotBlank() }?.let(::formatReleaseDateForDisplay)
    val status = item.status?.trim()?.takeIf { it.isNotBlank() }
        ?.let { localizedMediaStatusLabel(it, isSeries).uppercase() }
    val ageRating = item.ageRating?.trim()?.takeIf { it.isNotBlank() }
    val badges = if (showMetadataBadge) listOfNotNull(ageRating, status) else emptyList()
    val language = item.language?.trim()?.takeIf { it.isNotBlank() }?.uppercase()
    val heroRatings = item.heroRatings(showImdbRating, showMdbListRatings)
    val ratings = heroRatings.external
    val imdbId = item.imdbId ?: extractImdbId(item.id)
    val imdbRating = heroRatings.imdb?.toDoubleOrNull()
    val standaloneImdb = imdbRating?.takeIf { ratingsRowHeight == null }?.let(::formatOneDecimal)
    val inlineRatings = if (ratingsRowHeight == null) emptyList() else ratings.ifEmpty {
        listOfNotNull(imdbRating?.let { MetaExternalRating(PROVIDER_IMDB, it) })
    }
    val ratingsFollowFacts = !isSeries && ageRating == null && status == null
    val showInlineRatings = inlineRatings.isNotEmpty()
    val primaryImdbRating = standaloneImdb?.takeIf { ratingsFollowFacts }
    val secondaryImdbRating = standaloneImdb?.takeUnless { ratingsFollowFacts }
    val horizontalAlignment = if (isTablet) Alignment.Start else Alignment.CenterHorizontally
    val rowArrangement = Arrangement.spacedBy(8.dp, horizontalAlignment)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = horizontalAlignment,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(
                min = if (ratingsFollowFacts && showInlineRatings) ratingsRowHeight ?: 0.dp else 0.dp,
            ),
            horizontalArrangement = rowArrangement,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HeroMetaText(text = typeLabel)
            genre?.let {
                HeroMetaDot()
                val genreWidth = if (ratingsFollowFacts && showInlineRatings) Modifier.widthIn(max = 112.dp)
                    else Modifier.weight(1f, fill = false)
                HeroMetaText(text = it, modifier = genreWidth)
            }
            runtime?.let {
                HeroMetaDot()
                HeroMetaText(text = it)
            }
            release?.let {
                HeroMetaDot()
                HeroMetaText(text = it)
            }
            primaryImdbRating?.let {
                HeroMetaDot()
                HeroImdbRating(rating = it, imdbId = imdbId)
            }
            if (ratingsFollowFacts && inlineRatings.isNotEmpty()) {
                HeroMetaDot()
                HeroInlineRatings(inlineRatings, imdbId, Modifier.weight(1f, fill = false))
            }
        }

        val inlineOnSecondaryRow = !ratingsFollowFacts && showInlineRatings
        if (badges.isNotEmpty() || secondaryImdbRating != null || language != null || inlineOnSecondaryRow) {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(
                    min = if (inlineOnSecondaryRow) ratingsRowHeight ?: 0.dp else 0.dp,
                ),
                horizontalArrangement = rowArrangement,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (badges.isNotEmpty()) {
                    DetailHeroMetaBadge(
                        text = badges.first(),
                        secondaryText = badges.getOrNull(1),
                        contentColor = MaterialTheme.colorScheme.onBackground,
                    )
                }
                secondaryImdbRating?.let {
                    if (badges.isNotEmpty()) HeroMetaDot()
                    HeroImdbRating(rating = it, imdbId = imdbId)
                }
                if (inlineOnSecondaryRow && inlineRatings.isNotEmpty()) {
                    if (badges.isNotEmpty()) HeroMetaDot()
                    HeroInlineRatings(inlineRatings, imdbId, Modifier.weight(1f, fill = false))
                }
                language?.let {
                    if (badges.isNotEmpty() || secondaryImdbRating != null || (inlineOnSecondaryRow && inlineRatings.isNotEmpty())) {
                        HeroMetaDot()
                    }
                    HeroMetaText(text = it)
                }
            }
        }

        if (ratingsRowHeight == null && ratings.isNotEmpty()) {
            RatingsRow(
                ratings = ratings,
                imdbId = imdbId,
                maxItems = if (isDesktop) Int.MAX_VALUE else HERO_RATINGS_LIMIT,
            )
        }
    }
}

/** Year · runtime (movies) · type, then the age/status badge and the language; every genre on the next line. */
@Composable
private fun HomeHeroFactsLine(item: MetaPreview, showMetadataBadge: Boolean, animate: Boolean, modifier: Modifier) {
    if (animate) {
        AnimatedHomeHeroFactsLine(item, showMetadataBadge, modifier)
        return
    }
    val type = item.type.trim().lowercase()
    val isSeries = type == "series" || type == "tv"
    val typeLabel = when (type) {
        "movie" -> stringResource(Res.string.media_movie)
        "series" -> stringResource(Res.string.media_series)
        "tv" -> stringResource(Res.string.media_tv)
        else -> item.type.replaceFirstChar(Char::uppercase)
    }.takeIf { it.isNotBlank() }
    val facts = listOfNotNull(
        item.releaseInfo?.takeIf { it.isNotBlank() }?.let(::formatReleaseDateForDisplay),
        formatRuntimeForDisplay(item.runtime)?.takeIf { it.isNotBlank() && !isSeries },
        typeLabel,
    )
    val genres = item.genres.filter { it.isNotBlank() }.joinToString(" • ")
    val status = item.status?.trim()?.takeIf { it.isNotBlank() }
        ?.let { localizedMediaStatusLabel(it, isSeries).uppercase() }
    val badges = if (showMetadataBadge) {
        listOfNotNull(item.ageRating?.trim()?.takeIf { it.isNotBlank() }, status)
    } else {
        emptyList()
    }
    val language = item.language?.trim()?.takeIf { it.isNotBlank() }?.uppercase()
    val contentColor = MaterialTheme.colorScheme.onBackground

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Always one badge tall, so a late age/status badge can't push the synopsis down.
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = metaBadgeHeight()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            facts.forEachIndexed { index, fact ->
                if (index > 0) HeroMetaDot()
                HeroMetaText(text = fact)
            }
            if (badges.isNotEmpty()) {
                DetailHeroMetaBadge(
                    text = badges.first(),
                    secondaryText = badges.getOrNull(1),
                    contentColor = contentColor,
                )
            }
            language?.let {
                if (facts.isNotEmpty() || badges.isNotEmpty()) HeroMetaDot()
                HeroMetaText(text = it)
            }
        }
        // Held open even while empty, so genres that land late can't push the synopsis down either.
        val genreStyle = MaterialTheme.typography.bodyMedium
        val genreLineHeight = with(LocalDensity.current) { genreStyle.lineHeight.toDp() }
        Box(Modifier.heightIn(min = genreLineHeight), contentAlignment = Alignment.CenterStart) {
            if (genres.isNotBlank()) {
                Text(
                    text = genres,
                    style = genreStyle,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f),
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * [HomeHeroFactsLine] for the persistent home hero, where facts can land after the title shows. Each fact,
 * dot, badge and the language is its own keyed item: one that arrives fades in, those after it slide aside,
 * and what was already there stays fully shown. The genre line fades in place.
 */
@Composable
private fun AnimatedHomeHeroFactsLine(item: MetaPreview, showMetadataBadge: Boolean, modifier: Modifier) {
    val type = item.type.trim().lowercase()
    val isSeries = type == "series" || type == "tv"
    val typeLabel = when (type) {
        "movie" -> stringResource(Res.string.media_movie)
        "series" -> stringResource(Res.string.media_series)
        "tv" -> stringResource(Res.string.media_tv)
        else -> item.type.replaceFirstChar(Char::uppercase)
    }.takeIf { it.isNotBlank() }
    val facts = listOfNotNull(
        item.releaseInfo?.takeIf { it.isNotBlank() }?.let { "release" to formatReleaseDateForDisplay(it) },
        formatRuntimeForDisplay(item.runtime)?.takeIf { it.isNotBlank() && !isSeries }?.let { "runtime" to it },
        typeLabel?.let { "type" to it },
    )
    val genres = item.genres.filter { it.isNotBlank() }.joinToString(" • ")
    val status = item.status?.trim()?.takeIf { it.isNotBlank() }
        ?.let { localizedMediaStatusLabel(it, isSeries).uppercase() }
    val badges = if (showMetadataBadge) {
        listOfNotNull(item.ageRating?.trim()?.takeIf { it.isNotBlank() }, status)
    } else {
        emptyList()
    }
    val language = item.language?.trim()?.takeIf { it.isNotBlank() }?.uppercase()
    val contentColor = MaterialTheme.colorScheme.onBackground

    // Keyed by role, so a fact keeps its slot as others arrive; the dot belongs to the item after it.
    val entries = buildList {
        facts.forEachIndexed { index, (key, text) ->
            if (index > 0) add(HeroFactItem("dot:$key", HeroFactKind.Dot))
            add(HeroFactItem(key, HeroFactKind.Text, text))
        }
        if (badges.isNotEmpty()) add(HeroFactItem("badge", HeroFactKind.Badge, badges.first(), badges.getOrNull(1)))
        language?.let {
            if (facts.isNotEmpty() || badges.isNotEmpty()) add(HeroFactItem("dot:language", HeroFactKind.Dot))
            add(HeroFactItem("language", HeroFactKind.Text, it))
        }
    }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Always one badge tall, so a late age/status badge can't push the synopsis down.
        LazyRow(
            modifier = Modifier.fillMaxWidth().heightIn(min = metaBadgeHeight()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            userScrollEnabled = false,
        ) {
            items(entries, key = { it.key }) { entry ->
                Box(
                    Modifier.animateItem(
                        fadeInSpec = tween(HeroFactFadeMs),
                        placementSpec = tween(HeroFactFadeMs),
                        fadeOutSpec = tween(HeroFactFadeMs / 2),
                    ),
                    contentAlignment = Alignment.Center,
                ) {
                    when (entry.kind) {
                        HeroFactKind.Dot -> HeroMetaDot()
                        HeroFactKind.Text -> HeroMetaText(text = entry.text)
                        // A status landing after the age rating widens the badge smoothly, revealing it.
                        HeroFactKind.Badge -> Box(Modifier.animateContentSize(tween(HeroFactFadeMs))) {
                            DetailHeroMetaBadge(
                                text = entry.text,
                                secondaryText = entry.secondary,
                                contentColor = contentColor,
                            )
                        }
                    }
                }
            }
        }
        // Held open even while empty, so genres that land late can't push the synopsis down either.
        val genreStyle = MaterialTheme.typography.bodyMedium
        val genreLineHeight = with(LocalDensity.current) { genreStyle.lineHeight.toDp() }
        AnimatedContent(
            targetState = genres,
            modifier = Modifier.heightIn(min = genreLineHeight),
            contentAlignment = Alignment.CenterStart,
            transitionSpec = {
                (fadeIn(tween(HeroFactFadeMs)) togetherWith ExitTransition.KeepUntilTransitionsFinished)
                    .apply { targetContentZIndex = 1f }
            },
            label = "Hero genres",
        ) { shown ->
            if (shown.isNotBlank()) {
                Text(
                    text = shown,
                    style = genreStyle,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f),
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private enum class HeroFactKind { Dot, Text, Badge }

private data class HeroFactItem(
    val key: String,
    val kind: HeroFactKind,
    val text: String = "",
    val secondary: String? = null,
)

private const val HeroFactFadeMs = 220

/** The hero's ratings, on their own line under a hairline below the synopsis. */
@Composable
internal fun HomeHeroRatingsStrip(
    item: MetaPreview,
    showImdbRating: Boolean,
    showMdbListRatings: Boolean,
    rowHeight: Dp,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val heroRatings = item.heroRatings(showImdbRating, showMdbListRatings)
    val ratings = heroRatings.external.ifEmpty {
        listOfNotNull(heroRatings.imdb?.toDoubleOrNull()?.let { MetaExternalRating(PROVIDER_IMDB, it) })
    }
    if (ratings.isEmpty()) return
    Column(modifier = modifier.fillMaxWidth()) {
        Spacer(Modifier.height(if (compact) 6.dp else 16.dp))
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(HeroSynopsisWidthFraction).widthIn(max = HeroSynopsisMaxWidth),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.14f),
        )
        Spacer(Modifier.height(if (compact) 6.dp else 12.dp))
        Box(Modifier.heightIn(min = rowHeight), contentAlignment = Alignment.CenterStart) {
            HeroInlineRatings(ratings, item.imdbId ?: extractImdbId(item.id), Modifier)
        }
    }
}

@Composable
private fun HeroInlineRatings(ratings: List<MetaExternalRating>, imdbId: String?, modifier: Modifier) {
    Box(modifier.horizontalScroll(rememberScrollState())) {
        RatingsRow(
            ratings = ratings,
            imdbId = imdbId,
            maxItems = if (isDesktop) Int.MAX_VALUE else HERO_RATINGS_LIMIT,
        )
    }
}

@Composable
private fun HeroImdbRating(rating: String, imdbId: String?) {
    val textStyle = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
    ClickableRatingBadge(url = formatImdbTitleUrl(imdbId)) {
        ImdbRatingSourceLabel(storeTextStyle = textStyle)
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = rating,
            style = textStyle,
            color = ImdbYellow,
            maxLines = 1,
        )
    }
}

@Composable
private fun HeroMetaText(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onBackground,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun HeroMetaDot() {
    Box(
        modifier = Modifier
            .size(4.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)),
    )
}
