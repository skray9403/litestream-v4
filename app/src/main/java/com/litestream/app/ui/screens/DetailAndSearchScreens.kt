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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.DropdownMenu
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.litestream.app.model.MediaItem
import com.litestream.app.ui.components.CompactM3Chip
import com.litestream.app.ui.components.TopFeatherScrim
import com.litestream.app.ui.theme.LiteStreamTokens
import com.litestream.app.ui.theme.LocalLiteStreamColors

/**
 * Show Detail Screen — Feathered backdrop, compact 32dp M3 Expressive Split Button,
 * synopsis, and numbered episode list with runtime & `⋮` trigger.
 */
@Composable
fun ShowDetailScreen(
    item: MediaItem,
    onPlayEpisode: (Int, Rect?) -> Unit,
    onToggleWatchlist: () -> Unit,
    onDownload: (String) -> Unit,
    onOpenContextMenu: (Rect) -> Unit
) {
    val ext = LocalLiteStreamColors.current
    var splitMenuOpen by remember { mutableStateOf(false) }
    var splitOrigin by remember { mutableStateOf<Rect?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 104.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // Feathered Top Artwork Header
        item(key = "detail_hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            ) {
                MediaArtworkPlaceholder(itemId = item.id, modifier = Modifier.fillMaxSize())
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
                        .padding(horizontal = 14.dp, vertical = 10.dp),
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

        // Compact 32dp M3 Expressive Split Button + Watchlist + Download
        item(key = "detail_actions") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Split Button (Primary Play pill + trailing dropdown pill with 2dp gap)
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
                        shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp, topEnd = 5.dp, bottomEnd = 5.dp),
                        color = MaterialTheme.colorScheme.primary,
                        onClick = { onPlayEpisode(0, splitOrigin) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally)
                        ) {
                            Icon(Icons.Outlined.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                            Text(
                                text = item.resumeLabel,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Box {
                        Surface(
                            modifier = Modifier.size(width = 34.dp, height = LiteStreamTokens.DetailSplitButtonHeight),
                            shape = RoundedCornerShape(topStart = 5.dp, bottomStart = 5.dp, topEnd = 16.dp, bottomEnd = 16.dp),
                            color = MaterialTheme.colorScheme.primary,
                            onClick = { splitMenuOpen = true }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = "Playback options", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(17.dp))
                            }
                        }
                        DropdownMenu(expanded = splitMenuOpen, onDismissRequest = { splitMenuOpen = false }) {
                            DropdownMenuItem(text = { Text("Play from beginning", fontSize = 12.sp) }, onClick = { splitMenuOpen = false; onPlayEpisode(0, splitOrigin) })
                            DropdownMenuItem(text = { Text("Play 4K HDR Direct CDN", fontSize = 12.sp) }, onClick = { splitMenuOpen = false; onPlayEpisode(0, splitOrigin) })
                            DropdownMenuItem(text = { Text("Download Season (${item.downloadSize})", fontSize = 12.sp) }, onClick = { splitMenuOpen = false; onDownload("Season 4K") })
                        }
                    }
                }

                // Compact Watchlist button
                Surface(
                    modifier = Modifier.size(LiteStreamTokens.DetailSplitButtonHeight),
                    shape = RoundedCornerShape(10.dp),
                    color = if (item.inWatchlist) ext.accentSoft else ext.surfaceContainerHigh,
                    onClick = onToggleWatchlist
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (item.inWatchlist) Icons.Outlined.Check else Icons.Outlined.Add,
                            contentDescription = "Watchlist",
                            tint = if (item.inWatchlist) ext.accent else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Compact Download button
                Surface(
                    modifier = Modifier.size(LiteStreamTokens.DetailSplitButtonHeight),
                    shape = RoundedCornerShape(10.dp),
                    color = ext.surfaceContainerHigh,
                    onClick = { onDownload("4K HDR") }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Download, contentDescription = "Download", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Synopsis
        item(key = "detail_synopsis") {
            Text(
                text = item.synopsis,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
            Text(
                text = "Episodes (${item.episodes.size})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        // Numbered Episode List
        itemsIndexed(item.episodes, key = { _, ep -> ep.number }) { index, ep ->
            var rowRect by remember { mutableStateOf<Rect?>(null) }
            var moreRect by remember { mutableStateOf(Rect.Zero) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { rowRect = it.boundsInRoot() }
                    .clickable { onPlayEpisode(index, rowRect) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.size(26.dp),
                    shape = CircleShape,
                    color = ext.surfaceContainerHigh
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = ep.number.toString(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${ep.code} · ${ep.title}",
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.5.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${ep.duration} · ${ep.synopsis}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .onGloballyPositioned { moreRect = it.boundsInRoot() }
                        .clickable { onOpenContextMenu(moreRect) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.MoreVert, contentDescription = "Episode options", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                }
            }
        }
    }
}

/**
 * Search Screen — Query is typed directly into the morphed bottom-bar search capsule.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    query: String,
    recentSearches: List<String>,
    items: List<MediaItem>,
    onSelectRecent: (String) -> Unit,
    onOpenDetail: (String) -> Unit,
    onOpenContextMenu: (String, Rect) -> Unit
) {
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
            contentPadding = PaddingValues(top = 12.dp, bottom = 104.dp),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            item(key = "search_header") {
                Text(
                    text = if (query.isBlank()) "Recent & Trending" else "Results for \"$query\"",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            if (query.isBlank()) {
                item(key = "recent_chips") {
                    FlowRow(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        recentSearches.forEach { term ->
                            CompactM3Chip(label = term, selected = false, onClick = { onSelectRecent(term) })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            itemsIndexed(results, key = { _, m -> "sr_${m.id}" }) { _, media ->
                var moreRect by remember { mutableStateOf(Rect.Zero) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenDetail(media.id) }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 78.dp, height = 46.dp)
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        MediaArtworkPlaceholder(itemId = media.id, modifier = Modifier.fillMaxSize())
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = media.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = "${media.year} · ${media.category} · ${media.qualityBadge}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .onGloballyPositioned { moreRect = it.boundsInRoot() }
                            .clickable { onOpenContextMenu(media.id, moreRect) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.MoreVert, contentDescription = "Options", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                    }
                }
            }
        }
        TopFeatherScrim(modifier = Modifier.align(Alignment.TopCenter))
    }
}
