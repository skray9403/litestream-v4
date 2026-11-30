package com.litestream.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.litestream.app.R
import com.litestream.app.model.FeedLoadState
import com.litestream.app.model.LibrarySegment
import com.litestream.app.model.LiteStreamCatalog
import com.litestream.app.model.MediaItem
import com.litestream.app.ui.components.CompactM3Chip
import com.litestream.app.ui.components.ConnectedSegmentedBar
import com.litestream.app.ui.components.TopFeatherScrim
import com.litestream.app.ui.theme.LiteStreamTokens
import com.litestream.app.ui.theme.LocalLiteStreamColors

/**
 * Stage 11 Slice 1 — HomeScreen (frozen DESIGN_SPEC.md §2.2):
 * - Coil 3 AsyncImage with tonal fallback brush
 * - All interactive targets >= 48dp (UX-03)
 * - Populated, Loading, EmptySources, EmptyFilter, Error, and Offline states (UX-07)
 * - Zero dead SectionRowHeader chevrons (UX-09)
 * - Fixed typography line heights >= fontSize + 4sp (UX-18)
 */
@Composable
fun HomeScreen(
    items: List<MediaItem>,
    feedLoadState: FeedLoadState,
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
    onOpenSourcesSettings: () -> Unit,
    onRetryLoad: () -> Unit,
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
            if (feedLoadState == FeedLoadState.OFFLINE || feedLoadState == FeedLoadState.ERROR) {
                item(key = "status_banner", contentType = "banner") {
                    Surface(
                        color = ext.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(
                                    if (feedLoadState == FeedLoadState.OFFLINE) R.string.offline_banner_home
                                    else R.string.error_banner_generic
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(onClick = onRetryLoad) {
                                Text(stringResource(R.string.action_retry))
                            }
                        }
                    }
                }
            }

            if (feedLoadState == FeedLoadState.LOADING) {
                item(key = "home_skeleton", contentType = "skeleton") {
                    HomeLoadingSkeleton()
                }
                return@LazyColumn
            }

            if (feedLoadState == FeedLoadState.EMPTY_SOURCES) {
                item(key = "empty_sources", contentType = "empty") {
                    HomeEmptyStateCard(
                        title = stringResource(R.string.empty_sources_title),
                        body = stringResource(R.string.empty_sources_body),
                        ctaLabel = stringResource(R.string.action_configure_sources),
                        onCtaClick = onOpenSourcesSettings,
                        modifier = Modifier.statusBarsPadding().padding(top = 24.dp)
                    )
                }
            }

            // 1. Feathered Hero Banner
            item(key = "hero", contentType = "hero") {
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

            // 2. M3 Filter Chips (with stable key + contentType)
            item(key = "chips", contentType = "chips") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = LiteStreamCatalog.filterChips,
                        key = { it },
                        contentType = { "filter_chip" }
                    ) { chip ->
                        CompactM3Chip(
                            label = chip,
                            selected = chip == selectedFilterChip,
                            onClick = { onSelectFilterChip(chip) }
                        )
                    }
                }
            }

            if (filteredItems.isEmpty()) {
                item(key = "empty_filter", contentType = "empty") {
                    HomeEmptyStateCard(
                        title = stringResource(R.string.empty_filter_title, selectedFilterChip),
                        body = stringResource(R.string.empty_library_body),
                        ctaLabel = stringResource(R.string.action_reset_filter),
                        onCtaClick = { onSelectFilterChip("All") }
                    )
                }
                return@LazyColumn
            }

            // 3. Continue Watching Horizontal Rail
            item(key = "cw_header", contentType = "header") {
                SectionRowHeader(title = stringResource(R.string.section_continue_watching))
            }
            item(key = "cw_rail", contentType = "cw_rail") {
                val cwItems = remember(filteredItems) {
                    filteredItems.filter { it.progress > 0f }.ifEmpty { filteredItems }
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(cwItems, key = { "cw_${it.id}" }, contentType = { "cw_card" }) { media ->
                        ContinueWatchingCard(
                            item = media,
                            onClick = { onOpenDetail(media.id) },
                            onMoreClick = { rect -> onOpenContextMenu(media.id, rect) }
                        )
                    }
                }
            }

            // 4. All Movies Poster Rail
            item(key = "movies_header", contentType = "header") {
                Spacer(Modifier.height(10.dp))
                SectionRowHeader(title = stringResource(R.string.section_all_movies))
            }
            item(key = "movies_rail", contentType = "poster_rail") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredItems, key = { "poster_${it.id}" }, contentType = { "poster_card" }) { media ->
                        PosterCard(
                            item = media,
                            onClick = { onOpenDetail(media.id) },
                            onMoreClick = { rect -> onOpenContextMenu(media.id, rect) }
                        )
                    }
                }
            }

            // 5. Top Picks For You Rail
            item(key = "picks_header", contentType = "header") {
                Spacer(Modifier.height(10.dp))
                SectionRowHeader(
                    title = stringResource(R.string.section_top_picks),
                    subtitle = stringResource(R.string.section_top_picks_sub)
                )
            }
            item(key = "picks_rail", contentType = "poster_rail") {
                val picks = remember(items) { items.reversed() }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(picks, key = { "pick_${it.id}" }, contentType = { "poster_card" }) { media ->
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
private fun HomeLoadingSkeleton() {
    val ext = LocalLiteStreamColors.current
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp).statusBarsPadding(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(modifier = Modifier.fillMaxWidth().height(300.dp).clip(RoundedCornerShape(16.dp)).background(ext.surfaceContainerHigh))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(4) {
                Box(modifier = Modifier.size(width = 72.dp, height = 34.dp).clip(CircleShape).background(ext.surfaceContainerHigh))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(2) {
                Box(modifier = Modifier.size(width = 180.dp, height = 110.dp).clip(RoundedCornerShape(12.dp)).background(ext.surfaceContainerHigh))
            }
        }
    }
}

@Composable
private fun HomeEmptyStateCard(
    title: String,
    body: String,
    ctaLabel: String,
    onCtaClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalLiteStreamColors.current
    Surface(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        shape = RoundedCornerShape(18.dp),
        color = ext.surfaceContainer,
        border = BorderStroke(1.dp, ext.outlineSubtle)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(text = body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Button(onClick = onCtaClick) {
                Text(ctaLabel)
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
            .height(388.dp)
    ) {
        MediaArtwork(item = item, modifier = Modifier.fillMaxSize())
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

        // Top Bar with 48dp hit targets (UX-03) and generic profile initials (UX-16)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.app_name),
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(LiteStreamTokens.MinTouchTarget).clip(CircleShape).clickable(onClick = onOpenCast),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = Color.Black.copy(alpha = 0.36f)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Cast, contentDescription = stringResource(R.string.cd_cast), tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(LiteStreamTokens.MinTouchTarget)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenSettings)
                        .semantics {
                            contentDescription = "Profile and settings"
                            role = Role.Button
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = Color.White.copy(alpha = 0.24f)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("LS", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Bottom Hero Content with 48dp CTA & Watchlist & Dot hit targets (UX-03, UX-18)
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = item.title,
                color = Color.White,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("★ ${item.rating}", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                Text("🍅 ${item.rottenTomatoes}", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                Text("${item.category} · ${item.qualityBadge}", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            }
            Text(
                text = item.tagline,
                color = Color.White.copy(alpha = 0.88f),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier
                            .height(LiteStreamTokens.HeroCtaHeight)
                            .onGloballyPositioned { ctaBounds = it.boundsInRoot() },
                        shape = CircleShape,
                        color = Color.White,
                        onClick = { onPlay(ctaBounds) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Outlined.PlayArrow, contentDescription = null, tint = Color(0xFF14171F), modifier = Modifier.size(20.dp))
                            Text(text = item.resumeLabel, color = Color(0xFF14171F), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        modifier = Modifier.size(LiteStreamTokens.HeroCtaHeight),
                        shape = RoundedCornerShape(14.dp),
                        color = if (item.inWatchlist) ext.accent else Color.Black.copy(alpha = 0.42f),
                        onClick = onToggleWatchlist
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (item.inWatchlist) Icons.Outlined.Check else Icons.Outlined.Add,
                                contentDescription = stringResource(if (item.inWatchlist) R.string.cd_watchlist_saved else R.string.cd_watchlist_add),
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                // Hero Carousel Dots wrapped in 48dp touch height (UX-03)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(heroCount) { idx ->
                        val active = idx == heroIndex
                        val cd = stringResource(R.string.cd_hero_slide, idx + 1, heroCount)
                        Box(
                            modifier = Modifier
                                .height(LiteStreamTokens.MinTouchTarget)
                                .padding(horizontal = 4.dp)
                                .clickable { onSelectHero(idx) }
                                .semantics { contentDescription = cd },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = if (active) 16.dp else 6.dp, height = 6.dp)
                                    .clip(CircleShape)
                                    .background(if (active) Color.White else Color.White.copy(alpha = 0.45f))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionRowHeader(
    title: String,
    subtitle: String? = null
) {
    // UX-09 fix: removed dead clickable chevron with empty onClick
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        if (subtitle != null) {
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
            .width(216.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9.5f)
                .clip(RoundedCornerShape(12.dp))
        ) {
            MediaArtwork(item = item, modifier = Modifier.fillMaxSize())
            // 48dp hit target wrapping compact 28dp visual pill (UX-03)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(LiteStreamTokens.MinTouchTarget)
                    .onGloballyPositioned { moreRect = it.boundsInRoot() }
                    .clickable { onMoreClick(moreRect) },
                contentAlignment = Alignment.Center
            ) {
                Surface(modifier = Modifier.size(28.dp), shape = CircleShape, color = Color.Black.copy(alpha = 0.48f)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.MoreVert, contentDescription = stringResource(R.string.cd_more_options), tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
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
        Spacer(Modifier.height(6.dp))
        Text(text = item.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(text = item.timeLeft, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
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
            .width(136.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(12.dp))
        ) {
            MediaArtwork(item = item, modifier = Modifier.fillMaxSize())
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.78f))))
            )
            // 48dp hit target wrapping 28dp visual pill (UX-03)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(LiteStreamTokens.MinTouchTarget)
                    .onGloballyPositioned { moreRect = it.boundsInRoot() }
                    .clickable { onMoreClick(moreRect) },
                contentAlignment = Alignment.Center
            ) {
                Surface(modifier = Modifier.size(28.dp), shape = CircleShape, color = Color.Black.copy(alpha = 0.48f)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.MoreVert, contentDescription = stringResource(R.string.cd_more_options), tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Text(
                text = item.title,
                color = Color.White,
                fontSize = 14.sp,
                lineHeight = 19.sp, // UX-18 fix (was 13.sp)
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (showStarRating) "★ ${item.rating} · ${item.qualityBadge}" else "🍅 ${item.rottenTomatoes} · ${item.category}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Stage 11 Slice 2 — LibraryScreen (frozen DESIGN_SPEC.md §2.3):
 * - Unified local-first Up Next / Watchlist / Downloads with segment-specific Empty states (UX-07)
 * - Adaptive 1-column Compact / 2-column Medium / 3-column Expanded layout
 * - 48dp touch targets & Role.Tab segmented control (UX-03, UX-05)
 * - Root-hosted Cast sheet (UX-10) & progress bar on Up Next items
 */
@Composable
fun LibraryScreen(
    items: List<MediaItem>,
    feedLoadState: FeedLoadState,
    selectedSegment: LibrarySegment,
    onSelectSegment: (LibrarySegment) -> Unit,
    onOpenDetail: (String) -> Unit,
    onOpenContextMenu: (String, Rect) -> Unit,
    onOpenCast: () -> Unit,
    onOpenSettings: () -> Unit,
    onBrowseHome: () -> Unit,
    onRetryLoad: () -> Unit,
    onScrollCompactChanged: (Boolean) -> Unit
) {
    val ext = LocalLiteStreamColors.current
    val listState = rememberLazyListState()
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val columns = when {
        screenWidthDp >= 840 -> 3
        screenWidthDp >= 600 -> 2
        else -> 1
    }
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
    val segmentLabels = listOf(
        stringResource(R.string.lib_up_next),
        stringResource(R.string.lib_watchlist),
        stringResource(R.string.lib_downloads)
    )
    val activeSegmentLabel = segmentLabels[LibrarySegment.entries.indexOf(selectedSegment)]
    val profileCd = stringResource(R.string.cd_profile_settings)

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(top = 8.dp, bottom = if (columns == 1) 104.dp else 24.dp),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            item(key = "lib_header", contentType = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (columns == 1) 16.dp else 24.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.nav_library),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (columns == 1) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                modifier = Modifier.size(LiteStreamTokens.MinTouchTarget),
                                shape = CircleShape,
                                color = ext.surfaceContainer,
                                onClick = onOpenCast
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Outlined.Cast, contentDescription = stringResource(R.string.cd_cast), tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                                }
                            }
                            Surface(
                                modifier = Modifier
                                    .size(LiteStreamTokens.MinTouchTarget)
                                    .semantics { contentDescription = profileCd },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                onClick = onOpenSettings
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("LS", color = MaterialTheme.colorScheme.onPrimaryContainer, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            if (feedLoadState == FeedLoadState.OFFLINE || feedLoadState == FeedLoadState.ERROR) {
                item(key = "lib_status", contentType = "banner") {
                    Surface(
                        color = ext.surfaceContainerHigh,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = if (columns == 1) 16.dp else 24.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(
                                    if (feedLoadState == FeedLoadState.OFFLINE) R.string.offline_banner_home
                                    else R.string.error_banner_generic
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(onClick = onRetryLoad) {
                                Text(stringResource(R.string.action_retry))
                            }
                        }
                    }
                }
            }

            item(key = "lib_seg", contentType = "segmented_bar") {
                ConnectedSegmentedBar(
                    options = segmentLabels,
                    selectedIndex = LibrarySegment.entries.indexOf(selectedSegment),
                    onSelect = { idx -> onSelectSegment(LibrarySegment.entries[idx]) },
                    modifier = Modifier.padding(horizontal = if (columns == 1) 16.dp else 24.dp, vertical = 8.dp)
                )
            }

            if (feedLoadState == FeedLoadState.LOADING) {
                items(5, key = { "lib_skel_$it" }, contentType = { "skeleton" }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(width = 108.dp, height = 64.dp).clip(RoundedCornerShape(10.dp)).background(ext.surfaceContainerHigh))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(modifier = Modifier.fillMaxWidth(0.6f).height(16.dp).clip(CircleShape).background(ext.surfaceContainerHigh))
                            Box(modifier = Modifier.fillMaxWidth(0.35f).height(12.dp).clip(CircleShape).background(ext.surfaceContainerHigh))
                        }
                    }
                }
                return@LazyColumn
            }

            if (visibleItems.isEmpty()) {
                item(key = "lib_empty", contentType = "empty") {
                    HomeEmptyStateCard(
                        title = stringResource(R.string.empty_library_title, activeSegmentLabel),
                        body = stringResource(R.string.empty_library_body),
                        ctaLabel = stringResource(R.string.action_browse_home),
                        onCtaClick = onBrowseHome,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
                return@LazyColumn
            }

            val rows = visibleItems.chunked(columns)
            items(rows, key = { chunk -> "lib_row_${chunk.joinToString("_") { it.id }}" }, contentType = { "lib_row" }) { chunk ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (columns == 1) 16.dp else 24.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    chunk.forEach { media ->
                        LibraryMediaRow(
                            item = media,
                            selectedSegment = selectedSegment,
                            onClick = { onOpenDetail(media.id) },
                            onMoreClick = { rect -> onOpenContextMenu(media.id, rect) },
                            modifier = Modifier.weight(1f)
                        )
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

@Composable
private fun LibraryMediaRow(
    item: MediaItem,
    selectedSegment: LibrarySegment,
    onClick: () -> Unit,
    onMoreClick: (Rect) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalLiteStreamColors.current
    var moreRect by remember { mutableStateOf(Rect.Zero) }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ext.surfaceContainer,
        border = BorderStroke(1.dp, ext.outlineSubtle),
        onClick = onClick,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 108.dp, height = 64.dp)
                    .clip(RoundedCornerShape(10.dp))
            ) {
                MediaArtwork(item = item, modifier = Modifier.fillMaxSize())
                if (selectedSegment == LibrarySegment.UP_NEXT && item.progress > 0f) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 5.dp)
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
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = item.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = if (selectedSegment == LibrarySegment.DOWNLOADS) "${item.downloadSize} · ${item.qualityBadge}" else item.timeLeft,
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
                    .clickable { onMoreClick(moreRect) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.MoreVert, contentDescription = stringResource(R.string.cd_more_options), tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            }
        }
    }
}

/**
 * Coil 3 AsyncImage with tonal gradient fallback when artworkUrl is null or loading.
 */
@Composable
fun MediaArtwork(item: MediaItem, modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        MediaArtworkPlaceholder(itemId = item.id, modifier = Modifier.fillMaxSize())
        if (!item.artworkUrl.isNullOrBlank()) {
            AsyncImage(
                model = item.artworkUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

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
