package com.litestream.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.litestream.app.R
import com.litestream.app.model.Episode
import com.litestream.app.model.FeedLoadState
import com.litestream.app.model.MediaItem
import com.litestream.app.ui.components.CompactM3Chip
import com.litestream.app.ui.components.TopFeatherScrim
import com.litestream.app.ui.theme.LiteStreamTokens
import com.litestream.app.ui.theme.LocalLiteStreamColors
import kotlin.math.roundToInt

/**
 * Material 3 Expressive ShowDetailScreen:
 * - Strong artwork-led backdrop with clean tonal scrim (no opaque overlay panels)
 * - Clear Movie vs. Series distinction (Movies show feature metadata without a fake 1-item episode list)
 * - Dominant Play/Resume FilledButton + explicit "Sources" FilledTonalButton + Watchlist (CR-005)
 * - Grouped tonal episode list (zero decorative 1dp borders, active episode highlight, cinemaAccent progress)
 */
@Composable
fun ShowDetailScreen(
    item: MediaItem,
    onPlayEpisode: (Int, Rect?) -> Unit,
    onChooseSources: (Rect?) -> Unit,
    onToggleWatchlist: () -> Unit,
    onOpenEpisodeContextMenu: (Int, Rect) -> Unit
) {
    val isTwoPane = LocalConfiguration.current.screenWidthDp >= 600
    val activeEpIndex = remember(item.episodes) {
        item.episodes.indexOfFirst { it.progress in 0.01f..0.98f }.takeIf { it >= 0 }
            ?: item.episodes.indexOfFirst { it.progress < 0.99f }.takeIf { it >= 0 }
            ?: 0
    }

    if (isTwoPane) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(0.44f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                DetailBackdropHeader(item = item, rounded = true)
                DetailActionRow(
                    item = item,
                    onPlayPrimary = { origin -> onPlayEpisode(activeEpIndex, origin) },
                    onChooseSources = onChooseSources,
                    onToggleWatchlist = onToggleWatchlist
                )
                Text(
                    text = item.synopsis,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(LiteStreamTokens.GroupRowGap),
                modifier = Modifier
                    .weight(0.56f)
                    .fillMaxHeight()
            ) {
                if (item.isMovie) {
                    item(key = "movie_info", contentType = "movie_info") {
                        MovieDetailsCard(item = item)
                    }
                } else {
                    item(key = "ep_hdr", contentType = "header") {
                        Text(
                            text = "Episodes (${item.episodes.size})",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    }
                    if (item.episodes.isEmpty()) {
                        item(key = "ep_empty", contentType = "empty") { DetailEmptyEpisodesCard() }
                    } else {
                        itemsIndexed(item.episodes, key = { _, ep -> ep.number }, contentType = { _, _ -> "episode" }) { index, ep ->
                            DetailEpisodeRow(
                                episode = ep,
                                isRelevant = index == activeEpIndex,
                                shape = LiteStreamTokens.groupedRowShape(index, item.episodes.size),
                                onPlay = { rect -> onPlayEpisode(index, rect) },
                                onMoreClick = { rect -> onOpenEpisodeContextMenu(index, rect) }
                            )
                        }
                    }
                }
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 136.dp),
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
        ) {
            item(key = "detail_hero", contentType = "hero") {
                DetailBackdropHeader(item = item, rounded = false)
            }
            item(key = "detail_actions", contentType = "actions") {
                DetailActionRow(
                    item = item,
                    onPlayPrimary = { origin -> onPlayEpisode(activeEpIndex, origin) },
                    onChooseSources = onChooseSources,
                    onToggleWatchlist = onToggleWatchlist,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
            item(key = "detail_synopsis", contentType = "synopsis") {
                Text(
                    text = item.synopsis,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            if (item.isMovie) {
                item(key = "movie_info", contentType = "movie_info") {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        MovieDetailsCard(item = item)
                    }
                }
            } else {
                item(key = "ep_hdr", contentType = "header") {
                    Text(
                        text = "Episodes (${item.episodes.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
                if (item.episodes.isEmpty()) {
                    item(key = "ep_empty", contentType = "empty") {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) { DetailEmptyEpisodesCard() }
                    }
                } else {
                    itemsIndexed(item.episodes, key = { _, ep -> ep.number }, contentType = { _, _ -> "episode" }) { index, ep ->
                        DetailEpisodeRow(
                            episode = ep,
                            isRelevant = index == activeEpIndex,
                            shape = LiteStreamTokens.groupedRowShape(index, item.episodes.size),
                            onPlay = { rect -> onPlayEpisode(index, rect) },
                            onMoreClick = { rect -> onOpenEpisodeContextMenu(index, rect) },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MovieDetailsCard(item: MediaItem) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "Feature details", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(
                text = "Runtime: ${item.timeLeft} · Format: ${item.qualityBadge} · Rated ${item.maturity}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${item.sources.size} available streaming sources ready for automatic or manual selection.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DetailBackdropHeader(item: MediaItem, rounded: Boolean) {
    val ext = LocalLiteStreamColors.current
    val shape = if (rounded) RoundedCornerShape(LiteStreamTokens.HeroCorner) else RoundedCornerShape(0.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (rounded) 232.dp else 260.dp)
            .clip(shape)
    ) {
        MediaArtwork(item = item, modifier = Modifier.fillMaxSize())
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.36f),
                        0.50f to Color.Transparent,
                        0.86f to ext.heroFadeTarget.copy(alpha = 0.92f),
                        1.0f to ext.heroFadeTarget
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            val typeLabel = if (item.isMovie) "Movie · ${item.timeLeft}" else "Series · ${item.episodes.size} episodes"
            Text(
                text = "$typeLabel · ${item.year} · ${item.category} · ${item.maturity} · ★ ${item.rating}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DetailActionRow(
    item: MediaItem,
    onPlayPrimary: (Rect?) -> Unit,
    onChooseSources: (Rect?) -> Unit,
    onToggleWatchlist: () -> Unit,
    modifier: Modifier = Modifier
) {
    var playOrigin by remember { mutableStateOf<Rect?>(null) }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = { onPlayPrimary(playOrigin) },
            shape = CircleShape,
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = LiteStreamTokens.DetailButtonHeight)
                .onGloballyPositioned { playOrigin = it.boundsInRoot() }
        ) {
            Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.size(6.dp))
            Text(
                text = item.resumeLabel,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        FilledTonalButton(
            onClick = { onChooseSources(playOrigin) },
            shape = CircleShape,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            modifier = Modifier.defaultMinSize(minHeight = LiteStreamTokens.DetailButtonHeight)
        ) {
            Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(6.dp))
            Text(
                text = stringResource(R.string.action_choose_sources),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1
            )
        }

        Surface(
            modifier = Modifier.size(LiteStreamTokens.DetailButtonHeight),
            shape = CircleShape,
            color = if (item.inWatchlist) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
            onClick = onToggleWatchlist
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (item.inWatchlist) Icons.Outlined.Check else Icons.Outlined.Add,
                    contentDescription = stringResource(if (item.inWatchlist) R.string.cd_watchlist_saved else R.string.cd_watchlist_add),
                    tint = if (item.inWatchlist) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun DetailEpisodeRow(
    episode: Episode,
    isRelevant: Boolean,
    shape: RoundedCornerShape,
    onPlay: (Rect?) -> Unit,
    onMoreClick: (Rect) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalLiteStreamColors.current
    var rowRect by remember { mutableStateOf<Rect?>(null) }
    var moreRect by remember { mutableStateOf(Rect.Zero) }
    val statusSuffix = when {
        episode.progress >= 0.99f -> " · Watched"
        episode.progress > 0f -> " · ${(episode.progress * 100).roundToInt()}%"
        else -> ""
    }

    Surface(
        shape = shape,
        color = if (isRelevant) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { rowRect = it.boundsInRoot() },
        onClick = { onPlay(rowRect) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(34.dp),
                shape = CircleShape,
                color = if (isRelevant) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = episode.number.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isRelevant) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "${episode.code} · ${episode.title}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${episode.duration}$statusSuffix · ${episode.synopsis}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (episode.progress > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 3.dp)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(episode.progress.coerceIn(0.05f, 1f))
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(ext.cinemaAccent)
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .size(LiteStreamTokens.MinTouchTarget)
                    .clip(CircleShape)
                    .onGloballyPositioned { moreRect = it.boundsInRoot() }
                    .clickable { onMoreClick(moreRect) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.MoreVert, contentDescription = "Episode options", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun DetailEmptyEpisodesCard() {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "No episodes available yet.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(20.dp)
        )
    }
}

/**
 * Material 3 Expressive SearchScreen:
 * - Quiet borderless tonal chips for Recent & Trending
 * - Grouped artwork-led tonal result rows (zero thick borders or floating card stacks)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    query: String,
    feedLoadState: FeedLoadState,
    recentSearches: List<String>,
    items: List<MediaItem>,
    onSelectRecent: (String) -> Unit,
    onClearQuery: () -> Unit,
    onOpenDetail: (String) -> Unit,
    onOpenContextMenu: (String, Rect) -> Unit
) {
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val columns = when {
        screenWidthDp >= 840 -> 3
        screenWidthDp >= 600 -> 2
        else -> 1
    }

    val results = remember(query, items) {
        if (query.isBlank()) items
        else items.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true) ||
                it.tagline.contains(query, ignoreCase = true)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        LazyColumn(
            contentPadding = PaddingValues(top = 12.dp, bottom = if (columns == 1) 136.dp else 24.dp),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
        ) {
            if (feedLoadState == FeedLoadState.OFFLINE) {
                item(key = "search_offline", contentType = "banner") {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Offline — searching saved items only",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            item(key = "search_header", contentType = "header") {
                Text(
                    text = if (query.isBlank()) "Recent & Trending" else "Results for \"$query\"",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            if (query.isBlank()) {
                item(key = "recent_chips", contentType = "chips") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(recentSearches, key = { it }) { term ->
                            CompactM3Chip(label = term, selected = false, onClick = { onSelectRecent(term) })
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            if (results.isEmpty()) {
                item(key = "search_empty", contentType = "empty") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth().padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("No results for \"$query\"", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text("Try another title, genre, or clear your search.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(4.dp))
                            Button(onClick = onClearQuery) {
                                Text(stringResource(R.string.cd_clear_search))
                            }
                        }
                    }
                }
                return@LazyColumn
            }

            val rows = results.chunked(columns)
            itemsIndexed(rows, key = { idx, _ -> "sr_row_$idx" }, contentType = { _, _ -> "result_row" }) { rowIdx, chunk ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 16.dp,
                            vertical = if (columns == 1) 1.dp else 5.dp
                        ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    chunk.forEach { media ->
                        var moreRect by remember { mutableStateOf(Rect.Zero) }
                        val shape = if (columns == 1) {
                            LiteStreamTokens.groupedRowShape(rowIdx, rows.size)
                        } else {
                            RoundedCornerShape(16.dp)
                        }
                        Surface(
                            shape = shape,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            onClick = { onOpenDetail(media.id) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 84.dp, height = 50.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                ) {
                                    MediaArtwork(item = media, modifier = Modifier.fillMaxSize())
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(text = media.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = "${if (media.isMovie) "Movie" else "Series"} · ${media.year} · ${media.category} · ${media.qualityBadge}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(LiteStreamTokens.MinTouchTarget)
                                        .clip(CircleShape)
                                        .onGloballyPositioned { moreRect = it.boundsInRoot() }
                                        .clickable { onOpenContextMenu(media.id, moreRect) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Outlined.MoreVert, contentDescription = stringResource(R.string.cd_more_options), tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                    repeat(columns - chunk.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        TopFeatherScrim(modifier = Modifier.align(Alignment.TopCenter))
    }
}
