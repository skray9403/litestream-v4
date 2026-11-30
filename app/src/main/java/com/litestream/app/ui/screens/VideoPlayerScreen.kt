package com.litestream.app.ui.screens

import android.os.Build
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem as Media3Item
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.PlayerSurface
import androidx.media3.ui.compose.SURFACE_TYPE_SURFACE_VIEW
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW
import com.litestream.app.R
import com.litestream.app.model.LiteStreamCatalog
import com.litestream.app.model.MediaItem
import com.litestream.app.model.PlayerUiState
import com.litestream.app.ui.components.ConnectedSegmentedBar
import com.litestream.app.ui.theme.LiteStreamTokens
import com.litestream.app.ui.theme.LocalLiteStreamColors
import kotlinx.coroutines.delay

/**
 * Stage 11 Slice 4 — VideoPlayerScreen (frozen DESIGN_SPEC.md §2.5 & DEC-003):
 * - Real Media3 ExoPlayer + pure-Compose PlayerSurface (SURFACE_TYPE_TEXTURE_VIEW guard on API <= 30)
 * - Portrait Action Pill Strip (Cast, Audio & CC, Settings — 48dp tall) below title (DEC-003)
 * - Auto-hiding 20:9 Landscape overlay (3.5s) with decoupled Skip Intro pill (UX-14, Findroid #833)
 * - Inline stream error & 1-tap source failover (UX-01, EC-05)
 * - Vertically scrollable MoreDrawer with portrait bottom dock clearance (UX-14)
 * - Clean PiP overlay suppression (PRD F6) and Expanded 2-pane layout (>=840dp)
 */
@OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalMaterial3Api::class)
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
    onCycleSpeed: () -> Unit,
    onCycleAspect: () -> Unit,
    onCycleSleepTimer: () -> Unit,
    onToggleAnime4k: () -> Unit,
    onEnterPip: () -> Unit,
    onShowVideoDetails: () -> Unit,
    onStreamError: (String) -> Unit,
    onFailoverNextSource: () -> Unit,
    onRetrySource: () -> Unit,
    onConfigureSources: () -> Unit
) {
    val ext = LocalLiteStreamColors.current
    val context = LocalContext.current
    val isExpanded = LocalConfiguration.current.screenWidthDp >= 840 && !playerState.isLandscapeFullscreen
    val activeSource = item.sources.getOrNull(playerState.activeSourceIndex) ?: item.sources.firstOrNull()
    val activeEpisode = item.episodes.getOrNull(episodeIndex)

    var isBuffering by remember { mutableStateOf(false) }
    var landscapeControlsVisible by remember { mutableStateOf(true) }

    // Real Media3 ExoPlayer with automatic audio focus handling (EC-03)
    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .build(),
                /* handleAudioFocus = */ true
            )
            .build()
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
            }
            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                onStreamError(error.errorCodeName)
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    // Bind active stream URL when source changes (preserving position)
    LaunchedEffect(activeSource?.streamUrl) {
        val url = activeSource?.streamUrl ?: return@LaunchedEffect
        val resumeMs = playerState.currentSeconds * 1000L
        exoPlayer.setMediaItem(Media3Item.fromUri(url))
        exoPlayer.prepare()
        if (resumeMs > 0L) exoPlayer.seekTo(resumeMs)
        exoPlayer.playWhenReady = playerState.isPlaying
    }

    LaunchedEffect(playerState.isPlaying) {
        exoPlayer.playWhenReady = playerState.isPlaying
    }

    LaunchedEffect(playerState.playbackSpeed) {
        val speedVal = playerState.playbackSpeed.removeSuffix("×").toFloatOrNull() ?: 1.0f
        exoPlayer.playbackParameters = PlaybackParameters(speedVal)
    }

    // Auto-hide 20:9 landscape controls after 3.5s while playing (UX-14)
    LaunchedEffect(playerState.isLandscapeFullscreen, landscapeControlsVisible, playerState.isPlaying, playerState.isLocked) {
        if (playerState.isLandscapeFullscreen && landscapeControlsVisible && playerState.isPlaying && !playerState.isLocked) {
            delay(3500L)
            landscapeControlsVisible = false
        }
    }

    val surfaceType = if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.R) {
        SURFACE_TYPE_TEXTURE_VIEW
    } else {
        SURFACE_TYPE_SURFACE_VIEW
    }

    // PiP mode: 100% clean PlayerSurface with zero Compose overlays (PRD F6)
    if (playerState.isInPipMode) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            MediaArtwork(item = item, modifier = Modifier.fillMaxSize())
            PlayerSurface(player = exoPlayer, surfaceType = surfaceType, modifier = Modifier.fillMaxSize())
        }
        return
    }

    val videoSurfaceBlock: @Composable (Modifier) -> Unit = { boxMod ->
        Box(
            modifier = boxMod
                .background(Color.Black)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = playerState.isLandscapeFullscreen && !playerState.isLocked
                ) { landscapeControlsVisible = !landscapeControlsVisible }
        ) {
            MediaArtwork(item = item, modifier = Modifier.fillMaxSize())
            PlayerSurface(player = exoPlayer, surfaceType = surfaceType, modifier = Modifier.fillMaxSize())
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = if (playerState.isLandscapeFullscreen && landscapeControlsVisible) 0.55f else 0.14f),
                                Color.Transparent,
                                Color.Black.copy(alpha = if (!playerState.isLandscapeFullscreen || landscapeControlsVisible) 0.72f else 0.1f)
                            )
                        )
                    )
            )

            // Buffering indicator
            if (isBuffering && playerState.streamError == null) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center).size(40.dp)
                )
            }

            // Inline Stream Error & 1-Tap Source Failover (UX-01, EC-05)
            if (playerState.streamError != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xEB14161D),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    modifier = Modifier.align(Alignment.Center).padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Stream unavailable (${playerState.streamError})",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = onFailoverNextSource) {
                                Text("Try Next Source")
                            }
                            OutlinedButton(onClick = onRetrySource) {
                                Text(stringResource(R.string.action_retry), color = Color.White)
                            }
                        }
                    }
                }
            }

            // Decoupled Skip Intro pill — independent of landscape control auto-hide (Findroid #833)
            if (!playerState.isLocked && playerState.streamError == null) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.56f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    onClick = { onSeekBy(85) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = if (playerState.isLandscapeFullscreen && landscapeControlsVisible) 64.dp else 12.dp, end = 12.dp)
                ) {
                    Text(
                        text = "${stringResource(R.string.player_skip_intro)} ›",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            // Landscape-ONLY Auto-Hiding Top & Center Transport Controls (all >= 48dp targets)
            if (playerState.isLandscapeFullscreen && !playerState.isLocked && landscapeControlsVisible) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier.size(LiteStreamTokens.MinTouchTarget).clip(CircleShape).clickable { onSetLandscape(false) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = stringResource(R.string.cd_exit_fullscreen), tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                        Column {
                            Text(item.title, color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            if (activeSource != null) {
                                Text(
                                    "${activeSource.provider} · Source ${playerState.activeSourceIndex + 1}/${item.sources.size} · ${activeSource.quality}",
                                    color = Color.White.copy(alpha = 0.8f),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(LiteStreamTokens.MinTouchTarget).clip(CircleShape).clickable(onClick = onOpenCastSheet), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Cast, contentDescription = stringResource(R.string.cd_cast), tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                        Box(modifier = Modifier.size(LiteStreamTokens.MinTouchTarget).clip(CircleShape).clickable(onClick = onOpenAudioSheet), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.ClosedCaption, contentDescription = stringResource(R.string.cd_audio_subtitles), tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                        Box(modifier = Modifier.size(LiteStreamTokens.MinTouchTarget).clip(CircleShape).clickable(onClick = onToggleMoreDrawer), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Settings, contentDescription = stringResource(R.string.cd_player_settings), tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    }
                }

                Row(
                    modifier = Modifier.align(Alignment.Center),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Surface(modifier = Modifier.size(LiteStreamTokens.MinTouchTarget), shape = CircleShape, color = Color.Black.copy(alpha = 0.45f), onClick = { onSeekBy(-10) }) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.SkipPrevious, contentDescription = stringResource(R.string.cd_rewind_10), tint = Color.White, modifier = Modifier.size(24.dp)) }
                    }
                    Surface(modifier = Modifier.size(56.dp), shape = CircleShape, color = Color.White, onClick = onTogglePlayPause) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (playerState.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                contentDescription = stringResource(if (playerState.isPlaying) R.string.cd_pause else R.string.cd_play),
                                tint = Color(0xFF14171F),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Surface(modifier = Modifier.size(LiteStreamTokens.MinTouchTarget), shape = CircleShape, color = Color.Black.copy(alpha = 0.45f), onClick = { onSeekBy(10) }) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.SkipNext, contentDescription = stringResource(R.string.cd_forward_10), tint = Color.White, modifier = Modifier.size(24.dp)) }
                    }
                }
            }

            // Locked Controls Pill (48dp height)
            if (playerState.isLocked) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 18.dp)
                        .height(LiteStreamTokens.MinTouchTarget),
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.74f),
                    onClick = { onSetLocked(false) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.LockOpen, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Text(stringResource(R.string.player_unlock_controls), color = Color.White, style = MaterialTheme.typography.labelMedium)
                    }
                }
            } else if (!playerState.isLandscapeFullscreen || landscapeControlsVisible) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${formatTime(playerState.currentSeconds)} / ${formatTime(playerState.totalSeconds)}",
                            color = Color.White,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Box(
                            modifier = Modifier
                                .size(LiteStreamTokens.MinTouchTarget)
                                .clip(CircleShape)
                                .clickable {
                                    landscapeControlsVisible = true
                                    onSetLandscape(!playerState.isLandscapeFullscreen)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (playerState.isLandscapeFullscreen) Icons.Outlined.FullscreenExit else Icons.Outlined.Fullscreen,
                                contentDescription = stringResource(R.string.cd_fullscreen),
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Slider(
                        value = playerState.currentSeconds.toFloat(),
                        onValueChange = {
                            onSeekTo(it.toInt())
                            exoPlayer.seekTo(it.toLong() * 1000L)
                        },
                        valueRange = 0f..playerState.totalSeconds.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = ext.scrubberAccent,
                            activeTrackColor = ext.scrubberAccent,
                            inactiveTrackColor = Color.White.copy(alpha = 0.28f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    val lowerPanelBlock: @Composable (Modifier) -> Unit = { panelMod ->
        Column(modifier = panelMod) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column {
                    Text(item.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        text = "${activeEpisode?.code ?: item.timeLeft} · ${activeSource?.provider ?: "No source"} · ${activeSource?.quality ?: "—"} · ${playerState.playbackSpeed}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // DEC-003: Approved 48dp Portrait Action Pill Strip (Cast, Audio & CC, Settings)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlayerActionPill(
                        icon = Icons.Outlined.Cast,
                        label = stringResource(R.string.player_action_cast),
                        active = playerState.connectedCastDeviceId != null,
                        onClick = onOpenCastSheet,
                        modifier = Modifier.weight(1f)
                    )
                    PlayerActionPill(
                        icon = Icons.Outlined.ClosedCaption,
                        label = stringResource(R.string.player_action_audio_cc),
                        active = playerState.activeSubtitleTrack != "Off",
                        onClick = onOpenAudioSheet,
                        modifier = Modifier.weight(1f)
                    )
                    PlayerActionPill(
                        icon = Icons.Outlined.Settings,
                        label = stringResource(R.string.player_action_settings),
                        active = playerState.showMoreDrawer,
                        onClick = onToggleMoreDrawer,
                        modifier = Modifier.weight(1f)
                    )
                }

                ConnectedSegmentedBar(
                    options = listOf("Sources (${item.sources.size})", "Episodes (${item.episodes.size})"),
                    selectedIndex = playerState.activeTabIndex,
                    onSelect = onSetTab
                )
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = if (isExpanded) 24.dp else 104.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (playerState.activeTabIndex == 0) {
                    if (item.sources.isEmpty()) {
                        item(key = "empty_src", contentType = "empty") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ext.surfaceContainer,
                                border = BorderStroke(1.dp, ext.outlineSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("No playable sources found", style = MaterialTheme.typography.titleSmall)
                                    Button(onClick = onConfigureSources) {
                                        Text(stringResource(R.string.action_configure_sources))
                                    }
                                }
                            }
                        }
                    } else {
                        itemsIndexed(item.sources, key = { _, s -> s.id }, contentType = { _, _ -> "source" }) { idx, src ->
                            val selected = idx == playerState.activeSourceIndex
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else ext.surfaceContainer,
                                border = if (selected) BorderStroke(1.dp, ext.accent.copy(alpha = 0.55f)) else BorderStroke(1.dp, ext.outlineSubtle),
                                onClick = { onSelectSource(idx) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.PlayArrow,
                                        contentDescription = null,
                                        tint = if (selected) ext.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = src.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${src.quality} · ${src.codec} · ${src.size} · ${src.audio}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    itemsIndexed(item.episodes, key = { _, e -> e.number }, contentType = { _, _ -> "episode" }) { idx, ep ->
                        val selected = idx == episodeIndex
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else ext.surfaceContainer,
                            border = BorderStroke(1.dp, ext.outlineSubtle),
                            onClick = { onSelectEpisode(idx) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("${ep.number}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = ext.accent)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${ep.code} · ${ep.title}", style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${ep.duration} · ${ep.synopsis}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (playerState.isLandscapeFullscreen) Color.Black else MaterialTheme.colorScheme.surface)
    ) {
        if (isExpanded) {
            Row(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                videoSurfaceBlock(Modifier.weight(0.62f).fillMaxHeight().clip(RoundedCornerShape(16.dp)))
                lowerPanelBlock(Modifier.weight(0.38f).fillMaxHeight())
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                videoSurfaceBlock(
                    if (playerState.isLandscapeFullscreen) Modifier.fillMaxSize()
                    else Modifier.fillMaxWidth().statusBarsPadding().aspectRatio(16f / 9f)
                )
                if (!playerState.isLandscapeFullscreen) {
                    lowerPanelBlock(Modifier.weight(1f).fillMaxWidth())
                }
            }
        }

        // Scrollable More Drawer with portrait bottom dock clearance (UX-14)
        AnimatedVisibility(visible = playerState.showMoreDrawer, enter = fadeIn(), exit = fadeOut()) {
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
                    .width(224.dp)
                    .fillMaxHeight()
                    .padding(
                        top = 12.dp,
                        end = 8.dp,
                        bottom = if (playerState.isLandscapeFullscreen) 12.dp else 88.dp
                    ),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF14161D),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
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

    // Audio & Subtitles Modal Bottom Sheet (triggered by Audio & CC pill or Landscape CC)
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
}

@Composable
private fun PlayerActionPill(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalLiteStreamColors.current
    Surface(
        modifier = modifier.height(LiteStreamTokens.MinTouchTarget),
        shape = CircleShape,
        color = if (active) MaterialTheme.colorScheme.primaryContainer else ext.surfaceContainerHigh,
        border = BorderStroke(1.dp, if (active) ext.accent.copy(alpha = 0.45f) else ext.outlineSubtle),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MoreDrawerItem(icon: ImageVector, label: String, trailing: String?, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(LiteStreamTokens.MinTouchTarget)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Text(label, color = Color.White, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        }
        if (trailing != null) {
            Text(trailing, color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun CompactSheetOptionRow(label: String, selected: Boolean, onClick: () -> Unit) {
    val ext = LocalLiteStreamColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else ext.surfaceContainer,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
            )
            if (selected) {
                Icon(Icons.Outlined.Check, contentDescription = null, tint = ext.accent, modifier = Modifier.size(18.dp))
            }
        }
    }
}

private fun formatTime(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%02d:%02d".format(m, s)
}
