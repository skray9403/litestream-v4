package com.litestream.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Cast
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.FullscreenExit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PictureInPictureAlt
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.ScreenRotation
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.litestream.app.model.LiteStreamCatalog
import com.litestream.app.model.MediaItem
import com.litestream.app.model.PlayerUiState
import com.litestream.app.ui.components.ConnectedSegmentedBar
import com.litestream.app.ui.theme.LocalLiteStreamColors

/**
 * Video Player Screen:
 * - Portrait mode: Clean 16:9 video frame with ZERO duplicate Play/Pause or top overlay icons
 *   (Play/Pause, Rewind/Forward, Cast, CC, and ⚙ Settings live in the persistent MorphingBottomBar).
 *   Below the video: compact title/metadata + 28dp Connected Segmented Bar (`Sources (6)` / `Episodes`).
 * - 20:9 Landscape Fullscreen mode: Persistent bottom bar hides, and the full YouTube-inspired
 *   top + center overlay becomes active, along with the Yumeiro slide-in More drawer & Lock controls.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoPlayerScreen(
    item: MediaItem,
    episodeIndex: Int,
    playerState: PlayerUiState,
    onTogglePlayPause: () -> Unit,
    onSeekBy: (Int) -> Unit,
    onSeekTo: (Int) -> Unit,
    onSelectSource: (Int) -> Unit,
    onSelectEpisode: (Int) -> Unit,
    onSetTab: (Int) -> Unit,
    onSetLandscape: (Boolean) -> Unit,
    onSetLocked: (Boolean) -> Unit,
    onOpenAudioSheet: () -> Unit,
    onOpenCastSheet: () -> Unit,
    onToggleMoreDrawer: () -> Unit,
    onCloseSheets: () -> Unit,
    onSelectAudioTrack: (String) -> Unit,
    onSelectSubtitleTrack: (String) -> Unit,
    onSelectCastDevice: (String?) -> Unit,
    onCycleSpeed: () -> Unit,
    onCycleAspect: () -> Unit,
    onCycleSleepTimer: () -> Unit,
    onToggleAnime4k: () -> Unit,
    onEnterPip: () -> Unit,
    onShowVideoDetails: () -> Unit
) {
    val ext = LocalLiteStreamColors.current
    val activeSource = item.sources.getOrElse(playerState.activeSourceIndex) { item.sources.first() }
    val activeEpisode = item.episodes.getOrNull(episodeIndex)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (playerState.isLandscapeFullscreen) Color.Black else MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Video Surface (16:9 in Portrait, full 20:9 in Landscape)
            Box(
                modifier = if (playerState.isLandscapeFullscreen) {
                    Modifier.fillMaxSize()
                } else {
                    Modifier
                        .fillMaxWidth()
                        .background(Color.Black)
                        .statusBarsPadding()
                        .aspectRatio(16f / 9f)
                }
            ) {
                // Pure Compose Media3 1.11.1: swap with PlayerSurface(player = exoPlayer, modifier = Modifier.fillMaxSize())
                MediaArtworkPlaceholder(itemId = item.id, modifier = Modifier.fillMaxSize())
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = if (playerState.isLandscapeFullscreen) 0.55f else 0.12f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.72f)
                                )
                            )
                        )
                )

                // Landscape-ONLY Top & Center YouTube Controls (hidden in Portrait to prevent duplication!)
                if (playerState.isLandscapeFullscreen && !playerState.isLocked) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(modifier = Modifier.size(30.dp), shape = CircleShape, color = Color.Black.copy(alpha = 0.45f), onClick = { onSetLandscape(false) }) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = "Exit fullscreen", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                            Column {
                                Text(item.title, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                Text("${activeSource.provider} · Source ${playerState.activeSourceIndex + 1}/${item.sources.size} · ${activeSource.quality}", color = Color.White.copy(alpha = 0.8f), fontSize = 10.5.sp)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(modifier = Modifier.size(30.dp), shape = CircleShape, color = Color.Black.copy(alpha = 0.45f), onClick = onOpenCastSheet) {
                                Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Cast, contentDescription = "Cast", tint = Color.White, modifier = Modifier.size(16.dp)) }
                            }
                            Surface(modifier = Modifier.size(30.dp), shape = CircleShape, color = Color.Black.copy(alpha = 0.45f), onClick = onOpenAudioSheet) {
                                Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.ClosedCaption, contentDescription = "CC", tint = Color.White, modifier = Modifier.size(17.dp)) }
                            }
                            Surface(modifier = Modifier.size(30.dp), shape = CircleShape, color = Color.Black.copy(alpha = 0.45f), onClick = onToggleMoreDrawer) {
                                Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Settings, contentDescription = "More", tint = Color.White, modifier = Modifier.size(16.dp)) }
                            }
                        }
                    }

                    // Landscape Center Transport
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        Surface(modifier = Modifier.size(38.dp), shape = CircleShape, color = Color.Black.copy(alpha = 0.45f), onClick = { onSeekBy(-10) }) {
                            Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.SkipPrevious, contentDescription = "Back 10s", tint = Color.White, modifier = Modifier.size(20.dp)) }
                        }
                        Surface(modifier = Modifier.size(50.dp), shape = CircleShape, color = Color.White, onClick = onTogglePlayPause) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (playerState.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                    contentDescription = if (playerState.isPlaying) "Pause" else "Play",
                                    tint = Color(0xFF14171F),
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                        Surface(modifier = Modifier.size(38.dp), shape = CircleShape, color = Color.Black.copy(alpha = 0.45f), onClick = { onSeekBy(10) }) {
                            Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.SkipNext, contentDescription = "Forward 10s", tint = Color.White, modifier = Modifier.size(20.dp)) }
                        }
                    }
                }

                // Locked Controls Pill
                if (playerState.isLocked) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 18.dp),
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.72f),
                        onClick = { onSetLocked(false) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Outlined.LockOpen, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Text("Tap to unlock controls", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                } else {
                    // Clean Subtitle Caption (sits comfortably above seekbar with zero button collision!)
                    if (playerState.activeSubtitleTrack != "Off") {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 44.dp, start = 16.dp, end = 16.dp),
                            shape = RoundedCornerShape(6.dp),
                            color = Color.Black.copy(alpha = 0.68f)
                        ) {
                            Text(
                                text = "\"If we pull this segment now, the board wins before sunrise.\"",
                                color = Color.White,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Bottom Scrubber Bar + Timecode + Chapter + Fullscreen Toggle
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${formatTime(playerState.currentSeconds)} / ${formatTime(playerState.totalSeconds)}",
                                    color = Color.White,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.18f)) {
                                    Text("Act II ›", color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp))
                                }
                            }
                            Surface(
                                modifier = Modifier.size(26.dp),
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.35f),
                                onClick = { onSetLandscape(!playerState.isLandscapeFullscreen) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (playerState.isLandscapeFullscreen) Icons.Outlined.FullscreenExit else Icons.Outlined.Fullscreen,
                                        contentDescription = "Fullscreen",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                        Slider(
                            value = playerState.currentSeconds.toFloat(),
                            onValueChange = { onSeekTo(it.toInt()) },
                            valueRange = 0f..playerState.totalSeconds.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFFF3B5C),
                                activeTrackColor = Color(0xFFFF3B5C),
                                inactiveTrackColor = Color.White.copy(alpha = 0.28f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(22.dp)
                        )
                    }
                }
            }

            // 2. Portrait Lower Panel (Title + Compact Segmented Switcher + Sources/Episodes)
            if (!playerState.isLandscapeFullscreen) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column {
                        Text(item.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            text = "${activeEpisode?.code ?: item.timeLeft} · ${activeSource.provider} · ${activeSource.quality} · ${playerState.playbackSpeed}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    ConnectedSegmentedBar(
                        options = listOf("Sources (${item.sources.size})", "Episodes (${item.episodes.size})"),
                        selectedIndex = playerState.activeTabIndex,
                        onSelect = onSetTab
                    )
                }

                LazyColumn(
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (playerState.activeTabIndex == 0) {
                        itemsIndexed(item.sources, key = { _, s -> s.id }) { idx, src ->
                            val selected = idx == playerState.activeSourceIndex
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else ext.surfaceContainer,
                                border = if (selected) BorderStroke(1.dp, ext.accent.copy(alpha = 0.45f)) else null,
                                onClick = { onSelectSource(idx) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.PlayArrow,
                                        contentDescription = null,
                                        tint = if (selected) ext.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = src.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.5.sp),
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${src.quality} · ${src.codec} · ${src.size} · ${src.audio}",
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        itemsIndexed(item.episodes, key = { _, e -> e.number }) { idx, ep ->
                            val selected = idx == episodeIndex
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else ext.surfaceContainer,
                                onClick = { onSelectEpisode(idx) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text("${ep.number}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ext.accent)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${ep.code} · ${ep.title}", style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.5.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${ep.duration} · ${ep.synopsis}", style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp), color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Yumeiro-Style Slide-In More Drawer (triggered by ⚙ in bottom bar or landscape top bar)
        AnimatedVisibility(
            visible = playerState.showMoreDrawer,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(onClick = onCloseSheets)
            )
        }
        AnimatedVisibility(
            visible = playerState.showMoreDrawer,
            enter = slideInHorizontally { it },
            exit = slideOutHorizontally { it },
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            Surface(
                modifier = Modifier
                    .width(214.dp)
                    .fillMaxHeight()
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF14161D),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    MoreDrawerItem(Icons.Outlined.Speed, "Speed", playerState.playbackSpeed, onCycleSpeed)
                    MoreDrawerItem(Icons.Outlined.AspectRatio, "Aspect ratio", playerState.aspectRatio, onCycleAspect)
                    MoreDrawerItem(Icons.Outlined.PictureInPictureAlt, "Picture-in-picture", null) { onCloseSheets(); onEnterPip() }
                    MoreDrawerItem(Icons.Outlined.Lock, "Lock controls", null) { onSetLocked(true) }
                    MoreDrawerItem(Icons.Outlined.Info, "Video details", null) { onCloseSheets(); onShowVideoDetails() }
                    MoreDrawerItem(Icons.Outlined.ScreenRotation, "Rotate video", null) { onCloseSheets(); onSetLandscape(!playerState.isLandscapeFullscreen) }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 4.dp, horizontal = 12.dp))
                    MoreDrawerItem(Icons.Outlined.Bedtime, "Sleep timer", playerState.sleepTimer, onCycleSleepTimer)
                    MoreDrawerItem(Icons.Outlined.AutoAwesome, "Anime4K", if (playerState.anime4kEnabled) "On" else "Off", onToggleAnime4k)
                }
            }
        }
    }

    // 4. Compact Audio & Subtitles Modal Bottom Sheet (triggered by CC in bottom bar)
    if (playerState.showAudioSheet) {
        ModalBottomSheet(onDismissRequest = onCloseSheets) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Audio & Subtitles", style = MaterialTheme.typography.titleMedium)
                Text("Audio Track", style = MaterialTheme.typography.labelSmall, color = ext.accent, modifier = Modifier.padding(top = 4.dp))
                LiteStreamCatalog.audioTracks.forEach { track ->
                    CompactSheetOptionRow(
                        label = track,
                        selected = track == playerState.activeAudioTrack,
                        onClick = { onSelectAudioTrack(track) }
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text("Subtitles", style = MaterialTheme.typography.labelSmall, color = ext.accent)
                LiteStreamCatalog.subtitleTracks.forEach { sub ->
                    CompactSheetOptionRow(
                        label = sub,
                        selected = sub == playerState.activeSubtitleTrack,
                        onClick = { onSelectSubtitleTrack(sub) }
                    )
                }
            }
        }
    }

    // 5. Compact Cast Device Modal Bottom Sheet
    if (playerState.showCastSheet) {
        ModalBottomSheet(onDismissRequest = onCloseSheets) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Cast to Device", style = MaterialTheme.typography.titleMedium)
                LiteStreamCatalog.castDevices.forEach { device ->
                    CompactSheetOptionRow(
                        label = "${device.name} · ${device.subtitle}",
                        selected = playerState.connectedCastDeviceId == device.id,
                        onClick = {
                            onSelectCastDevice(if (playerState.connectedCastDeviceId == device.id) null else device.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MoreDrawerItem(icon: ImageVector, label: String, trailing: String?, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
        if (trailing != null) {
            Text(trailing, color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun CompactSheetOptionRow(label: String, selected: Boolean, onClick: () -> Unit) {
    val ext = LocalLiteStreamColors.current
    Surface(
        shape = RoundedCornerShape(11.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else ext.surfaceContainer,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                fontSize = 12.5.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
            )
            if (selected) {
                Icon(Icons.Outlined.Check, contentDescription = null, tint = ext.accent, modifier = Modifier.size(16.dp))
            }
        }
    }
}

private fun formatTime(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%02d:%02d".format(m, s)
}
