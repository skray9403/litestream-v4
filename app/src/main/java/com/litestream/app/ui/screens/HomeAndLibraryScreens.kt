package com.litestream.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Cast
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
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
import com.litestream.app.model.LibrarySegment
import com.litestream.app.model.LiteStreamCatalog
import com.litestream.app.model.MediaItem
import com.litestream.app.ui.components.CompactM3Chip
import com.litestream.app.ui.components.ConnectedSegmentedBar
import com.litestream.app.ui.components.TopFeatherScrim
import com.litestream.app.ui.theme.LiteStreamTokens
import com.litestream.app.ui.theme.LocalLiteStreamColors

/**
 * Home Screen — Apple TV feathered hero + Google TV compact cards + Pixel 8a native scale.
 * Scrolls smoothly and drives Safari-style 0.84x proportional shrink on the persistent bottom dock.
 */
@Composable
fun HomeScreen(
    items: List<MediaItem>,
    heroIndex: Int,
    selectedFilterChip: String,
    onHeroIndexChange: (Int) -> Unit,
    onSelectFilterChip: (String) -> Unit,
    onOpenDetail: (String) -> Unit,
    onPlayItem: (String, Rect?) -> Unit,
    onToggleWatchlist: (String) -> Unit,
    onOpenContextMenu: (String, Rect) -> Unit,
    onOpenCast: () -> Unit,
    onOpenSettings: () -> Unit,
    onScrollCompactChanged: (Boolean) -> Unit
) {
    val ext = LocalLiteStreamColors.current
    val listState = rememberLazyListState()
    val compacted by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 70 }
    }
    LaunchedEffect(compacted) { onScrollCompactChanged(compacted) }

    val heroPool = remember(items) {
        listOf("morning-show", "silo", "sugar").mapNotNull { id -> items.firstOrNull { it.id == id } }
    }
    val heroItem = heroPool.getOrElse(heroIndex) { items.first() }
    val filteredItems = remember(items, selectedFilterChip) {
        if (selectedFilterChip == "All") items
        else items.filter { it.category.equals(selectedFilterChip, ignoreCase = true) }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = 104.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // 1. Feathered Hero Banner
            item(key = "hero") {
                HeroBanner(
                    item = heroItem,
                    heroIndex = heroIndex,
                    heroCount = heroPool.size,
                    onSelectHero = onHeroIndexChange,
                    onPlay = { rect -> onPlayItem(heroItem.id, rect) },
                    onToggleWatchlist = { onToggleWatchlist(heroItem.id) },
                    onOpenCast = onOpenCast,
                    onOpenSettings = onOpenSettings
                )
            }

            // 2. Compact 24dp M3 Filter Chips
            item(key = "chips") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(LiteStreamCatalog.filterChips) { chip ->
                        CompactM3Chip(
                            label = chip,
                            selected = chip == selectedFilterChip,
                            onClick = { onSelectFilterChip(chip) }
                        )
                    }
                }
            }

            // 3. Continue Watching Horizontal Rail
            item(key = "cw_header") {
                SectionRowHeader(title = "Continue Watching", onClick = {})
            }
            item(key = "cw_rail") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredItems.filter { it.progress > 0f }.ifEmpty { filteredItems }, key = { "cw_${it.id}" }) { media ->
                        ContinueWatchingCard(
                            item = media,
                            onClick = { onOpenDetail(media.id) },
                            onMoreClick = { rect -> onOpenContextMenu(media.id, rect) }
                        )
                    }
                }
            }

            // 4. All Movies / Series Poster Rail
            item(key = "movies_header") {
                Spacer(Modifier.height(10.dp))
                SectionRowHeader(title = "All Movies", onClick = {})
            }
            item(key = "movies_rail") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredItems, key = { "poster_${it.id}" }) { media ->
                        PosterCard(
                            item = media,
                            onClick = { onOpenDetail(media.id) },
                            onMoreClick = { rect -> onOpenContextMenu(media.id, rect) }
                        )
                    }
                }
            }

            // 5. Top Picks For You Rail
            item(key = "picks_header") {
                Spacer(Modifier.height(10.dp))
                SectionRowHeader(
                    title = "Top picks for you",
                    subtitle = "Based on your watchlist & sources",
                    onClick = {}
                )
            }
            item(key = "picks_rail") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(items.reversed(), key = { "pick_${it.id}" }) { media ->
                        PosterCard(
                            item = media,
                            showStarRating = true,
                            onClick = { onOpenDetail(media.id) },
                            onMoreClick = { rect -> onOpenContextMenu(media.id, rect) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBanner(
    item: MediaItem,
    heroIndex: Int,
    heroCount: Int,
    onSelectHero: (Int) -> Unit,
    onPlay: (Rect?) -> Unit,
    onToggleWatchlist: () -> Unit,
    onOpenCast: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val ext = LocalLiteStreamColors.current
    var ctaBounds by remember { mutableStateOf<Rect?>(null) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(328.dp)
    ) {
        // Artwork backdrop (replace gradient box with AsyncImage(model = ...) using Coil)
        MediaArtworkPlaceholder(
            itemId = item.id,
            modifier = Modifier.fillMaxSize()
        )
        // Top & bottom feathered gradients (zero hard cutoffs)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.45f),
                        0.32f to Color.Transparent,
                        0.68f to Color.Black.copy(alpha = 0.52f),
                        0.92f to ext.heroFadeTarget.copy(alpha = 0.90f),
                        1.0f to ext.heroFadeTarget
                    )
                )
        )

        // Top Bar: LiteStream wordmark + Cast + SR Avatar (Settings lives under SR, never bottom dock)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "LiteStream",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.4).sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(30.dp),
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.36f),
                    onClick = onOpenCast
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Cast, contentDescription = "Cast", tint = Color.White, modifier = Modifier.size(15.dp))
                    }
                }
                Surface(
                    modifier = Modifier.size(30.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.24f),
                    onClick = onOpenSettings
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("SR", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Bottom Hero Content + Compact 31dp CTA Row
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = item.title,
                color = Color.White,
                fontSize = 23.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("★ ${item.rating}", color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                Text("🍅 ${item.rottenTomatoes}", color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                Text("${item.category} · ${item.qualityBadge}", color = Color.White.copy(alpha = 0.9f), fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
            }
            Text(
                text = item.tagline,
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 11.5.sp,
                lineHeight = 15.sp,
                maxLines = 2
            )
            Spacer(Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                    // Compact 31dp Hero Primary CTA
                    Surface(
                        modifier = Modifier
                            .height(LiteStreamTokens.HeroCtaHeight)
                            .onGloballyPositioned { ctaBounds = it.boundsInRoot() },
                        shape = CircleShape,
                        color = Color.White,
                        onClick = { onPlay(ctaBounds) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Outlined.PlayArrow, contentDescription = null, tint = Color(0xFF14171F), modifier = Modifier.size(15.dp))
                            Text(
                                text = item.resumeLabel,
                                color = Color(0xFF14171F),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    // Compact 31dp Squircle Watchlist Button
                    Surface(
                        modifier = Modifier.size(LiteStreamTokens.HeroCtaHeight),
                        shape = RoundedCornerShape(10.dp),
                        color = if (item.inWatchlist) ext.accent else Color.Black.copy(alpha = 0.42f),
                        onClick = onToggleWatchlist
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (item.inWatchlist) Icons.Outlined.Check else Icons.Outlined.Add,
                                contentDescription = "Watchlist",
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
                // Hero Carousel Dots
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(heroCount) { idx ->
                        val active = idx == heroIndex
                        Box(
                            modifier = Modifier
                                .size(width = if (active) 14.dp else 5.dp, height = 5.dp)
                                .clip(CircleShape)
                                .background(if (active) Color.White else Color.White.copy(alpha = 0.45f))
                                .clickable { onSelectHero(idx) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionRowHeader(
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    val ext = LocalLiteStreamColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            if (subtitle != null) {
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Surface(shape = CircleShape, color = ext.surfaceContainer, modifier = Modifier.size(22.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
private fun ContinueWatchingCard(
    item: MediaItem,
    onClick: () -> Unit,
    onMoreClick: (Rect) -> Unit
) {
    var moreRect by remember { mutableStateOf(Rect.Zero) }

    Column(
        modifier = Modifier
            .width(164.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9.5f)
                .clip(RoundedCornerShape(12.dp))
        ) {
            MediaArtworkPlaceholder(itemId = item.id, modifier = Modifier.fillMaxSize())
            // Trigger button anchored for SplitContextMenu
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(24.dp)
                    .onGloballyPositioned { moreRect = it.boundsInRoot() },
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.45f),
                onClick = { onMoreClick(moreRect) }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.MoreVert, contentDescription = "Options", tint = Color.White, modifier = Modifier.size(13.dp))
                }
            }
            // Progress bar
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.35f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(item.progress.coerceIn(0.05f, 1f))
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(text = item.title, style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(text = item.timeLeft, style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp), color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}

@Composable
private fun PosterCard(
    item: MediaItem,
    showStarRating: Boolean = false,
    onClick: () -> Unit,
    onMoreClick: (Rect) -> Unit
) {
    var moreRect by remember { mutableStateOf(Rect.Zero) }

    Column(
        modifier = Modifier
            .width(108.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(12.dp))
        ) {
            MediaArtworkPlaceholder(itemId = item.id, modifier = Modifier.fillMaxSize())
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.78f))))
            )
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
                    .size(22.dp)
                    .onGloballyPositioned { moreRect = it.boundsInRoot() },
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.45f),
                onClick = { onMoreClick(moreRect) }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.MoreVert, contentDescription = "Options", tint = Color.White, modifier = Modifier.size(12.dp))
                }
            }
            Text(
                text = item.title,
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 13.sp,
                maxLines = 2,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(7.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (showStarRating) "★ ${item.rating} · ${item.qualityBadge}" else "🍅 ${item.rottenTomatoes} · ${item.category}",
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Library Screen — Compact 28dp Connected Segmented Bar (Up Next / Watchlist / Downloads).
 */
@Composable
fun LibraryScreen(
    items: List<MediaItem>,
    selectedSegment: LibrarySegment,
    onSelectSegment: (LibrarySegment) -> Unit,
    onOpenDetail: (String) -> Unit,
    onOpenContextMenu: (String, Rect) -> Unit,
    onOpenCast: () -> Unit,
    onOpenSettings: () -> Unit,
    onScrollCompactChanged: (Boolean) -> Unit
) {
    val ext = LocalLiteStreamColors.current
    val listState = rememberLazyListState()
    val compacted by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 50 }
    }
    LaunchedEffect(compacted) { onScrollCompactChanged(compacted) }

    val visibleItems = remember(items, selectedSegment) {
        when (selectedSegment) {
            LibrarySegment.UP_NEXT -> items.filter { it.progress > 0f }
            LibrarySegment.WATCHLIST -> items.filter { it.inWatchlist }
            LibrarySegment.DOWNLOADS -> items.filter { it.isDownloaded }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(top = 8.dp, bottom = 104.dp),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            item(key = "lib_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Library",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(modifier = Modifier.size(30.dp), shape = CircleShape, color = ext.surfaceContainer, onClick = onOpenCast) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.Cast, contentDescription = "Cast", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(15.dp))
                            }
                        }
                        Surface(modifier = Modifier.size(30.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, onClick = onOpenSettings) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("SR", color = MaterialTheme.colorScheme.onPrimaryContainer, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item(key = "lib_seg") {
                ConnectedSegmentedBar(
                    options = LibrarySegment.entries.map { it.label },
                    selectedIndex = LibrarySegment.entries.indexOf(selectedSegment),
                    onSelect = { idx -> onSelectSegment(LibrarySegment.entries[idx]) },
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }

            items(visibleItems, key = { it.id }) { media ->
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
                            .size(width = 88.dp, height = 52.dp)
                            .clip(RoundedCornerShape(9.dp))
                    ) {
                        MediaArtworkPlaceholder(itemId = media.id, modifier = Modifier.fillMaxSize())
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = media.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = if (selectedSegment == LibrarySegment.DOWNLOADS) "${media.downloadSize} · ${media.qualityBadge}" else media.timeLeft,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .onGloballyPositioned { moreRect = it.boundsInRoot() }
                            .clickable { onOpenContextMenu(media.id, moreRect) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.MoreVert, contentDescription = "Options", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
        TopFeatherScrim(modifier = Modifier.align(Alignment.TopCenter))
    }
}

/**
 * Clean cinematic gradient artwork placeholder keyed by item ID.
 * Swap with Coil `AsyncImage(model = artworkUrl, contentScale = ContentScale.Crop, ...)` when wiring real TMDB/Stremio URLs.
 */
@Composable
fun MediaArtworkPlaceholder(itemId: String, modifier: Modifier = Modifier) {
    val palette = remember(itemId) {
        when (itemId) {
            "morning-show" -> listOf(Color(0xFF283A52), Color(0xFF141C2B), Color(0xFF0A0D14))
            "widows-bay" -> listOf(Color(0xFF1E2D3B), Color(0xFF101923), Color(0xFF090C11))
            "stick" -> listOf(Color(0xFF3E6A52), Color(0xFF1F3829), Color(0xFF122118))
            "silo" -> listOf(Color(0xFF423E37), Color(0xFF23201B), Color(0xFF12100E))
            "sugar" -> listOf(Color(0xFF4A2C4A), Color(0xFF23152A), Color(0xFF100A14))
            else -> listOf(Color(0xFF6B482B), Color(0xFF362214), Color(0xFF180F09))
        }
    }
    Box(modifier = modifier.background(Brush.linearGradient(palette)))
}
