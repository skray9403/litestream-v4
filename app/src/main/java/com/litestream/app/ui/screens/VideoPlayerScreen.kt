package com.litestream.app.ui.screens

import android.os.Build
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Cast
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.FastForward
import androidx.compose.material.icons.outlined.FastRewind
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.FullscreenExit
import androidx.compose.material.icons.outlined.HighQuality
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PictureInPictureAlt
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.ScreenRotation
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
import com.litestream.app.model.MediaItem
import com.litestream.app.model.PlayerUiState
import com.litestream.app.model.StreamErrorType
import com.litestream.app.ui.components.ConnectedSegmentedBar
import com.litestream.app.ui.theme.LiteStreamTokens
import com.litestream.app.ui.theme.LocalLiteStreamColors
import kotlinx.coroutines.delay

/**
 * Material 3 Expressive VideoPlayerScreen:
 * - Zero artificial 1dp borders on source/episode lists, quick actions, or MoreDrawer
 * - Grouped tonal surfaces for Sources vs. Episodes
 * - cinemaAccent strictly confined to scrubber/active playback progress
 * - Preserves CR-002 wide transport, CR-005 error classification & playback start, and CR-007 1:1 control map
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
    onEnterPip: () -> Unit,
    onShowVideoDetails: () -> Unit,
    onPlaybackStarted: (String, String) -> Unit,
    onDecoderStatsChanged: (String?) -> Unit,
    onStreamError: (String, StreamErrorType) -> Unit,
    onFailoverNextSource: () -> Unit,
    onRetrySource: () -> Unit,
    onConfigureSources: () -> Unit
) {
    val ext = LocalLiteStreamColors.current
    val context = LocalContext.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val isWideWindow = screenWidthDp >= 600
    val isExpanded = screenWidthDp >= 840 && !playerState.isLandscapeFullscreen
    val activeSource = item.sources.getOrNull(playerState.activeSourceIndex) ?: item.sources.firstOrNull()
    val activeEpisode = item.episodes.getOrNull(episodeIndex)

    var isBuffering by remember { mutableStateOf(false) }
    var landscapeControlsVisible by remember { mutableStateOf(true) }

    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .build(),
                true
            )
            .build()
    }

    DisposableEffect(exoPlayer, item.id, activeSource?.id) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    val fmt = exoPlayer.videoFormat
                    if (fmt != null) {
                        val codec = fmt.sampleMimeType?.substringAfter("/")?.uppercase() ?: "VIDEO"
                        val fps = if (fmt.frameRate > 0f) " · ${fmt.frameRate.toInt()}fps" else ""
                        onDecoderStatsChanged("${fmt.width}×${fmt.height} · $codec$fps")
                    } else {
                        onDecoderStatsChanged(null)
                    }
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying && activeSource != null) {
                    onPlaybackStarted(item.id, activeSource.id)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                val errorType = when (error.errorCode) {
                    PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
                    PlaybackException.ERROR_CODE_DECODING_FAILED,
                    PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED,
                    PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED,
                    PlaybackException.ERROR_CODE_PARSING_MANIFEST_UNSUPPORTED -> StreamErrorType.PERMANENT
                    else -> StreamErrorType.RECOVERABLE
                }
                onStreamError(error.errorCodeName, errorType)
            }
        }
        exoPlayer.addListener(listener)
        onDispose { exoPlayer.removeListener(listener) }
    }

    DisposableEffect(exoPlayer) {
        onDispose { exoPlayer.release() }
    }

    LaunchedEffect(activeSource?.streamUrl) {
        val url = activeSource?.streamUrl ?: return@LaunchedEffect
        val resumeMs = playerState.currentSeconds * 1000L
        exoPlayer.setMediaItem(Media3Item.fromUri(url))
        exoPlayer.prepare()
        if (playerState.seekable && resumeMs > 0L) exoPlayer.seekTo(resumeMs)
        exoPlayer.playWhenReady = playerState.isPlaying
    }

    LaunchedEffect(playerState.isPlaying) {
        exoPlayer.playWhenReady = playerState.isPlaying
    }

    LaunchedEffect(playerState.playbackSpeed) {
        val speedVal = playerState.playbackSpeed.removeSuffix("×").toFloatOrNull() ?: 1.0f
        exoPlayer.playbackParameters = PlaybackParameters(speedVal)
    }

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

    if (playerState.isInPipMode) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            MediaArtwork(item = item, modifier = Modifier.fillMaxSize())
            PlayerSurface(player = exoPlayer, surfaceType = surfaceType, modifier = Modifier.fillMaxSize())
        }
        return
    }

    val moreOptionsCd = stringResource(R.string.cd_more_playback_options)
    val audioUnavailableCd = stringResource(R.string.cd_audio_subtitles_unavailable)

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

            if (isBuffering && playerState.streamError == null) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center).size(40.dp)
                )
            }

            if (playerState.streamError != null) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xEB161921),
                    tonalElevation = 6.dp,
                    modifier = Modifier.align(Alignment.Center).padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (playerState.sourcesExhausted) "All sources unavailable" else "Stream unavailable (${playerState.streamError})",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!playerState.sourcesExhausted) {
                                Button(onClick = onFailoverNextSource) {
                                    Text("Try Next Source")
                                }
                            }
                            OutlinedButton(onClick = onRetrySource) {
                                Text(stringResource(R.string.action_retry), color = Color.White)
                            }
                        }
                    }
                }
            }

            if (!playerState.isLocked && playerState.streamError == null) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.56f),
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
                            Text(item.title, color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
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
                        if (playerState.isCastAvailable) {
                            Box(modifier = Modifier.size(LiteStreamTokens.MinTouchTarget).clip(CircleShape).clickable(onClick = onOpenCastSheet), contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.Cast, contentDescription = stringResource(R.string.cd_cast), tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(LiteStreamTokens.MinTouchTarget)
                                .clip(CircleShape)
                                .alpha(if (playerState.hasAlternateTracks) 1f else 0.4f)
                                .clickable(enabled = playerState.hasAlternateTracks, onClick = onOpenAudioSheet),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.ClosedCaption,
                                contentDescription = if (playerState.hasAlternateTracks) stringResource(R.string.cd_audio_subtitles) else audioUnavailableCd,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Box(modifier = Modifier.size(LiteStreamTokens.MinTouchTarget).clip(CircleShape).clickable(onClick = onToggleMoreDrawer), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.MoreHoriz, contentDescription = moreOptionsCd, tint = Color.White, modifier = Modifier.size(22.dp))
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

            if (playerState.isLocked) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 18.dp)
                        .defaultMinSize(minHeight = LiteStreamTokens.MinTouchTarget),
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.74f),
                    onClick = { onSetLocked(false) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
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
                            fontWeight = FontWeight.Medium
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isWideWindow && !playerState.isLandscapeFullscreen) {
                                Box(modifier = Modifier.size(LiteStreamTokens.MinTouchTarget).clip(CircleShape).clickable { onSeekBy(-10) }, contentAlignment = Alignment.Center) {
                                    Icon(Icons.Outlined.FastRewind, contentDescription = stringResource(R.string.cd_rewind_10), tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                                Box(modifier = Modifier.size(LiteStreamTokens.MinTouchTarget).clip(CircleShape).clickable(onClick = onTogglePlayPause), contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (playerState.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                        contentDescription = stringResource(if (playerState.isPlaying) R.string.cd_pause else R.string.cd_play),
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Box(modifier = Modifier.size(LiteStreamTokens.MinTouchTarget).clip(CircleShape).clickable { onSeekBy(10) }, contentAlignment = Alignment.Center) {
                                    Icon(Icons.Outlined.FastForward, contentDescription = stringResource(R.string.cd_forward_10), tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }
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
                    }
                    Slider(
                        value = playerState.currentSeconds.toFloat(),
                        onValueChange = {
                            onSeekTo(it.toInt())
                            if (playerState.seekable) exoPlayer.seekTo(it.toLong() * 1000L)
                        },
                        valueRange = 0f..playerState.totalSeconds.toFloat().coerceAtLeast(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = ext.cinemaAccent,
                            activeTrackColor = ext.cinemaAccent,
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
                    Text(item.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        text = "${activeEpisode?.code ?: item.timeLeft} · ${activeSource?.provider ?: "No source"} · ${activeSource?.quality ?: "—"} · ${playerState.playbackSpeed}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Quick Action Strip (borderless tonal pills)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (playerState.isCastAvailable) {
                        PlayerActionPill(
                            icon = Icons.Outlined.Cast,
                            label = stringResource(R.string.player_action_cast),
                            contentDesc = stringResource(R.string.cd_cast),
                            active = playerState.connectedCastDeviceId != null,
                            enabled = true,
                            onClick = onOpenCastSheet,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    PlayerActionPill(
                        icon = Icons.Outlined.ClosedCaption,
                        label = stringResource(R.string.player_action_audio_cc),
                        contentDesc = if (playerState.hasAlternateTracks) stringResource(R.string.cd_audio_subtitles) else audioUnavailableCd,
                        active = playerState.hasAlternateTracks && playerState.activeSubtitleTrack != "Off",
                        enabled = playerState.hasAlternateTracks,
                        onClick = onOpenAudioSheet,
                        modifier = Modifier.weight(1f)
                    )
                    PlayerActionPill(
                        icon = Icons.Outlined.MoreHoriz,
                        label = stringResource(R.string.player_action_more),
                        contentDesc = moreOptionsCd,
                        active = playerState.showMoreDrawer,
                        enabled = true,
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
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = if (isWideWindow) 24.dp else 104.dp),
                verticalArrangement = Arrangement.spacedBy(LiteStreamTokens.GroupRowGap),
                modifier = Modifier.weight(1f)
            ) {
                if (playerState.activeTabIndex == 0) {
                    if (item.sources.isEmpty()) {
                        item(key = "empty_src", contentType = "empty") {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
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
                                shape = LiteStreamTokens.groupedRowShape(idx, item.sources.size),
                                color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                                onClick = { onSelectSource(idx) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = if (selected) Icons.Outlined.Check else Icons.Outlined.PlayArrow,
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = src.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${src.provider} · ${src.quality} · ${src.codec} · ${src.size} · ${src.audio}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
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
                            shape = LiteStreamTokens.groupedRowShape(idx, item.episodes.size),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            onClick = { onSelectEpisode(idx) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(32.dp),
                                    shape = CircleShape,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${ep.number}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${ep.code} · ${ep.title}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${ep.duration} · ${ep.synopsis}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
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
                videoSurfaceBlock(Modifier.weight(0.62f).fillMaxHeight().clip(RoundedCornerShape(20.dp)))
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

        // Borderless Material 3 Expressive MoreDrawer (sentence-case headings, zero Anime4K, zero duplicate Audio & CC)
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
                    .width(256.dp)
                    .fillMaxHeight()
                    .padding(
                        top = 12.dp,
                        end = 8.dp,
                        bottom = if (playerState.isLandscapeFullscreen || isWideWindow) 12.dp else 88.dp
                    ),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp,
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    MoreDrawerSectionHeader("Playback")
                    MoreDrawerItem(Icons.Outlined.Speed, "Playback speed", playerState.playbackSpeed, onCycleSpeed)
                    MoreDrawerItem(Icons.Outlined.Bedtime, "Sleep timer", playerState.sleepTimer, onCycleSleepTimer)

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp)
                    )
                    MoreDrawerSectionHeader("Video & display")
                    MoreDrawerItem(
                        icon = Icons.Outlined.HighQuality,
                        label = "Video quality",
                        trailing = activeSource?.quality ?: "Auto",
                        onClick = { onCloseSheets(); onSetTab(0) }
                    )
                    MoreDrawerItem(Icons.Outlined.AspectRatio, "Aspect ratio", playerState.aspectRatio, onCycleAspect)
                    MoreDrawerItem(Icons.Outlined.PictureInPictureAlt, "Picture-in-picture", null) { onCloseSheets(); onEnterPip() }
                    MoreDrawerItem(Icons.Outlined.ScreenRotation, "Rotate video", null) { onCloseSheets(); onSetLandscape(!playerState.isLandscapeFullscreen) }
                    MoreDrawerItem(Icons.Outlined.Lock, "Lock controls", null) { onSetLocked(true) }

                    if (playerState.decoderStats != null) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp)
                        )
                        MoreDrawerSectionHeader("Advanced")
                        MoreDrawerItem(Icons.Outlined.Info, "Video details", playerState.decoderStats) { onCloseSheets(); onShowVideoDetails() }
                    }
                }
            }
        }
    }

    if (playerState.showAudioSheet && playerState.hasAlternateTracks) {
        ModalBottomSheet(onDismissRequest = onCloseSheets) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Audio & Subtitles", style = MaterialTheme.typography.titleLarge)
                Text("Audio track", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 6.dp))
                playerState.availableAudioTracks.forEachIndexed { idx, track ->
                    CompactSheetOptionRow(
                        label = track,
                        selected = track == playerState.activeAudioTrack,
                        shape = LiteStreamTokens.groupedRowShape(idx, playerState.availableAudioTracks.size),
                        onClick = { onSelectAudioTrack(track) }
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text("Subtitles", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                playerState.availableSubtitleTracks.forEachIndexed { idx, sub ->
                    CompactSheetOptionRow(
                        label = sub,
                        selected = sub == playerState.activeSubtitleTrack,
                        shape = LiteStreamTokens.groupedRowShape(idx, playerState.availableSubtitleTracks.size),
                        onClick = { onSelectSubtitleTrack(sub) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MoreDrawerSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
    )
}

@Composable
private fun PlayerActionPill(
    icon: ImageVector,
    label: String,
    contentDesc: String,
    active: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = LiteStreamTokens.MinTouchTarget)
            .alpha(if (enabled) 1f else 0.45f)
            .semantics { contentDescription = contentDesc },
        shape = CircleShape,
        color = if (active) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        enabled = enabled,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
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
            .defaultMinSize(minHeight = LiteStreamTokens.MinTouchTarget)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            Text(label, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        if (trailing != null) {
            Text(trailing, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun CompactSheetOptionRow(label: String, selected: Boolean, shape: RoundedCornerShape, onClick: () -> Unit) {
    Surface(
        shape = shape,
        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
            )
            if (selected) {
                Icon(Icons.Outlined.Check, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(18.dp))
            }
        }
    }
}

private fun formatTime(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%02d:%02d".format(m, s)
}
