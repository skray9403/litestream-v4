package com.litestream.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.unit.sp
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
 * Stage 11 Slice 3 — ShowDetailScreen (frozen DESIGN_SPEC.md §2.4):
 * - Adaptive 1-pane Compact (<600dp) and 2-pane Medium/Expanded (>=600dp, 42%/58%)
 * - Stable 48dp Split Play button with distinct dropdown actions (UX-03, UX-09)
 * - Per-episode progress bar & watched indicator (UX-17)
 * - 48dp episode-scoped context menu trigger (UX-03, UX-09)
 * - Explicit empty-episodes state (UX-07)
 */
@Composable
fun ShowDetailScreen(
    item: MediaItem,
    onPlayEpisode: (Int, Rect?) -> Unit,
    onPlayFromBeginning: (Rect?) -> Unit,
    onPlayBestSource: (Rect?) -> Unit,
    onToggleWatchlist: () -> Unit,
    onDownload: (String) -> Unit,
    onOpenEpisodeContextMenu: (Int, Rect) -> Unit
) {
    val isTwoPane = LocalConfiguration.current.screenWidthDp >= 600

    if (isTwoPane) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(0.42f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DetailBackdropHeader(item = item, rounded = true)
                DetailActionRow(
                    item = item,
                    onPlayPrimary = { origin -> onPlayEpisode(0, origin) },
                    onPlayFromBeginning = onPlayFromBeginning,
                    onPlayBestSource = onPlayBestSource,
                    onToggleWatchlist = onToggleWatchlist,
                    onDownload = onDownload
                )
                Text(
                    text = item.synopsis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .weight(0.58f)
                    .fillMaxHeight()
            ) {
                item(key = "ep_hdr", contentType = "header") {
                    Text(
                        text = "Episodes (${item.episodes.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                if (item.episodes.isEmpty()) {
                    item(key = "ep_empty", contentType = "empty") { DetailEmptyEpisodesCard() }
                } else {
                    itemsIndexed(item.episodes, key = { _, ep -> ep.number }, contentType = { _, _ -> "episode" }) { index, ep ->
                        DetailEpisodeRow(
                            episode = ep,
                            onPlay = { rect -> onPlayEpisode(index, rect) },
                            onMoreClick = { rect -> onOpenEpisodeContextMenu(index, rect) }
                        )
                    }
                }
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 104.dp),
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
                    onPlayPrimary = { origin -> onPlayEpisode(0, origin) },
                    onPlayFromBeginning = onPlayFromBeginning,
                    onPlayBestSource = onPlayBestSource,
                    onToggleWatchlist = onToggleWatchlist,
                    onDownload = onDownload,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            item(key = "detail_synopsis", contentType = "synopsis") {
                Text(
                    text = item.synopsis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                Text(
                    text = "Episodes (${item.episodes.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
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
                        onPlay = { rect -> onPlayEpisode(index, rect) },
                        onMoreClick = { rect -> onOpenEpisodeContextMenu(index, rect) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailBackdropHeader(item: MediaItem, rounded: Boolean) {
    val ext = LocalLiteStreamColors.current
    val shape = if (rounded) RoundedCornerShape(18.dp) else RoundedCornerShape(0.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (rounded) 220.dp else 250.dp)
            .clip(shape)
    ) {
        MediaArtwork(item = item, modifier = Modifier.fillMaxSize())
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.35f),
                        0.55f to Color.Transparent,
                        0.88f to ext.heroFadeTarget.copy(alpha = 0.92f),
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
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${item.year} · ${item.category} · ${item.maturity} · ${item.qualityBadge} · ★ ${item.rating}",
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
    onPlayFromBeginning: (Rect?) -> Unit,
    onPlayBestSource: (Rect?) -> Unit,
    onToggleWatchlist: () -> Unit,
    onDownload: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalLiteStreamColors.current
    var splitMenuOpen by remember { mutableStateOf(false) }
    var splitOrigin by remember { mutableStateOf<Rect?>(null) }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .onGloballyPositioned { splitOrigin = it.boundsInRoot() },
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(LiteStreamTokens.DetailSplitButtonHeight),
                shape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp, topEnd = 4.dp, bottomEnd = 4.dp),
                color = MaterialTheme.colorScheme.primary,
                onClick = { onPlayPrimary(splitOrigin) }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                ) {
                    Icon(Icons.Outlined.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                    Text(
                        text = item.resumeLabel,
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Box {
                Surface(
                    modifier = Modifier.size(LiteStreamTokens.DetailSplitButtonHeight),
                    shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 24.dp, bottomEnd = 24.dp),
                    color = MaterialTheme.colorScheme.primary,
                    onClick = { splitMenuOpen = true }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = "Playback options", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
                    }
                }
                DropdownMenu(expanded = splitMenuOpen, onDismissRequest = { splitMenuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Play from beginning (00:00)", style = MaterialTheme.typography.bodyMedium) },
                        onClick = { splitMenuOpen = false; onPlayFromBeginning(splitOrigin) }
                    )
                    DropdownMenuItem(
                        text = { Text("Play 4K HDR Direct CDN", style = MaterialTheme.typography.bodyMedium) },
                        onClick = { splitMenuOpen = false; onPlayBestSource(splitOrigin) }
                    )
                    DropdownMenuItem(
                        text = { Text("Download Season (${item.downloadSize})", style = MaterialTheme.typography.bodyMedium) },
                        onClick = { splitMenuOpen = false; onDownload("Season 4K") }
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.size(LiteStreamTokens.DetailSplitButtonHeight),
            shape = RoundedCornerShape(12.dp),
            color = if (item.inWatchlist) MaterialTheme.colorScheme.primaryContainer else ext.surfaceContainerHigh,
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

        Surface(
            modifier = Modifier.size(LiteStreamTokens.DetailSplitButtonHeight),
            shape = RoundedCornerShape(12.dp),
            color = ext.surfaceContainerHigh,
            onClick = { onDownload("4K HDR") }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Download, contentDescription = "Download", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun DetailEpisodeRow(
    episode: Episode,
    onPlay: (Rect?) -> Unit,
    onMoreClick: (Rect) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalLiteStreamColors.current
    var rowRect by remember { mutableStateOf<Rect?>(null) }
    var moreRect by remember { mutableStateOf(Rect.Zero) }
    val statusSuffix = when {
        episode.progress >= 0.99f -> " · Watched ✓"
        episode.progress > 0f -> " · ${(episode.progress * 100).roundToInt()}% watched"
        else -> ""
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ext.surfaceContainer,
        border = BorderStroke(1.dp, ext.outlineSubtle),
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { rowRect = it.boundsInRoot() },
        onClick = { onPlay(rowRect) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(32.dp),
                shape = CircleShape,
                color = ext.surfaceContainerHigh
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = episode.number.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "${episode.code} · ${episode.title}",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${episode.duration}$statusSuffix · ${episode.synopsis}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (episode.progress > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(ext.surfaceContainerHigh)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(episode.progress.coerceIn(0.05f, 1f))
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(ext.accent)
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
    val ext = LocalLiteStreamColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ext.surfaceContainer,
        border = BorderStroke(1.dp, ext.outlineSubtle),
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
 * Stage 11 Slice 5 — SearchScreen (frozen DESIGN_SPEC.md §2.6):
 * - Adaptive 1-column Compact / 2-column Medium / 3-column Expanded results
 * - Explicit zero-results Empty State with Clear Search CTA (UX-07)
 * - Offline banner when searching local cached items only
 * - 48dp touch targets on result overflow triggers (UX-03) and Coil 3 MediaArtwork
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
    val ext = LocalLiteStreamColors.current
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
            contentPadding = PaddingValues(top = 12.dp, bottom = if (columns == 1) 104.dp else 24.dp),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            if (feedLoadState == FeedLoadState.OFFLINE) {
                item(key = "search_offline", contentType = "banner") {
                    Surface(
                        color = ext.surfaceContainerHigh,
                        shape = RoundedCornerShape(12.dp),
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
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            if (query.isBlank()) {
                item(key = "recent_chips", contentType = "chips") {
                    FlowRow(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        recentSearches.forEach { term ->
                            CompactM3Chip(label = term, selected = false, onClick = { onSelectRecent(term) })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            if (results.isEmpty()) {
                item(key = "search_empty", contentType = "empty") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ext.surfaceContainer,
                        border = BorderStroke(1.dp, ext.outlineSubtle),
                        modifier = Modifier.fillMaxWidth().padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("No results for \"$query\"", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text("Try another title, genre, or clear your search.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Button(onClick = onClearQuery) {
                                Text(stringResource(R.string.cd_clear_search))
                            }
                        }
                    }
                }
                return@LazyColumn
            }

            val rows = results.chunked(columns)
            itemsIndexed(rows, key = { idx, _ -> "sr_row_$idx" }, contentType = { _, _ -> "result_row" }) { _, chunk ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    chunk.forEach { media ->
                        var moreRect by remember { mutableStateOf(Rect.Zero) }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ext.surfaceContainer,
                            border = BorderStroke(1.dp, ext.outlineSubtle),
                            onClick = { onOpenDetail(media.id) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 78.dp, height = 46.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                ) {
                                    MediaArtwork(item = media, modifier = Modifier.fillMaxSize())
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = media.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = "${media.year} · ${media.category} · ${media.qualityBadge}",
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
