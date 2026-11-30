package com.litestream.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.litestream.app.R
import com.litestream.app.model.FeedLoadState
import com.litestream.app.model.LiteStreamCatalog
import com.litestream.app.model.ScreenRoute
import com.litestream.app.model.SettingsSubpage
import com.litestream.app.state.LiteStreamViewModel
import com.litestream.app.ui.components.BottomFeatherScrim
import com.litestream.app.ui.components.MorphingBottomBar
import com.litestream.app.ui.components.PredictiveBackContainer
import com.litestream.app.ui.components.SplitContextMenuOverlay
import com.litestream.app.ui.screens.HomeScreen
import com.litestream.app.ui.screens.LibraryScreen
import com.litestream.app.ui.screens.SearchScreen
import com.litestream.app.ui.screens.SettingsHubScreen
import com.litestream.app.ui.screens.SettingsSubpageScreen
import com.litestream.app.ui.screens.ShowDetailScreen
import com.litestream.app.ui.screens.VideoPlayerScreen
import com.litestream.app.ui.theme.LiteStreamTheme
import com.litestream.app.ui.theme.LocalLiteStreamColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiteStreamApp(
    viewModel: LiteStreamViewModel,
    onEnterPictureInPicture: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var predictiveBackProgress by remember { mutableFloatStateOf(0f) }
    val snackbarHostState = remember { SnackbarHostState() }
    val undoLabel = stringResource(R.string.action_undo)

    LaunchedEffect(state.toastMessage, state.pendingUndo) {
        val msg = state.toastMessage ?: return@LaunchedEffect
        val action = if (state.pendingUndo != null) undoLabel else null
        val result = snackbarHostState.showSnackbar(
            message = msg,
            actionLabel = action,
            duration = SnackbarDuration.Short
        )
        if (result == SnackbarResult.ActionPerformed) {
            viewModel.undoLastRemoval()
        } else {
            viewModel.clearToast()
        }
    }

    LiteStreamTheme(
        themeMode = state.themeMode,
        dynamicColor = state.settings.dynamicColor
    ) {
        val ext = LocalLiteStreamColors.current
        val currentRoute = state.currentRoute
        val hideDock = (currentRoute is ScreenRoute.Player) &&
            (state.player.isLandscapeFullscreen || state.player.isLocked || state.player.isInPipMode)

        val settingsTitle = stringResource(R.string.nav_settings_title)
        val dockTitle = when (currentRoute) {
            is ScreenRoute.Detail -> state.itemById(currentRoute.itemId).title
            ScreenRoute.SettingsHub -> settingsTitle
            is ScreenRoute.SettingsSub -> currentRoute.page.title
            else -> ""
        }

        val featherColor = when (currentRoute) {
            ScreenRoute.SettingsHub, is ScreenRoute.SettingsSub -> ext.settingsCanvas
            else -> MaterialTheme.colorScheme.surface
        }

        Box(modifier = Modifier.fillMaxSize()) {
            PredictiveBackContainer(
                currentRoute = currentRoute,
                previousRoute = state.previousRoute,
                canPopRoute = state.canGoBack,
                hasActiveOverlayOrFullscreen = state.hasActiveOverlay,
                playerOriginBounds = state.playerOriginBounds,
                onBackProgressChange = { predictiveBackProgress = it },
                onDismissOverlayOrFullscreen = { viewModel.dismissActiveOverlayOrFullscreen() },
                onCommitRouteBack = { viewModel.popBack() }
            ) { route ->
                when (route) {
                    ScreenRoute.Home -> HomeScreen(
                        items = state.items,
                        feedLoadState = state.feedLoadState,
                        heroIndex = state.heroIndex,
                        selectedFilterChip = state.selectedFilterChip,
                        onHeroIndexChange = viewModel::setHeroIndex,
                        onSelectFilterChip = viewModel::selectFilterChip,
                        onOpenDetail = { id -> viewModel.navigateTo(ScreenRoute.Detail(id)) },
                        onPlayItem = { id, origin -> viewModel.navigateTo(ScreenRoute.Player(id, 0), origin) },
                        onToggleWatchlist = viewModel::toggleWatchlist,
                        onOpenContextMenu = { id, rect -> viewModel.openContextMenu(id, rect) },
                        onOpenCast = viewModel::openCastSheet,
                        onOpenSettings = { viewModel.navigateTo(ScreenRoute.SettingsHub) },
                        onOpenSourcesSettings = { viewModel.navigateTo(ScreenRoute.SettingsSub(SettingsSubpage.SOURCES)) },
                        onRetryLoad = { viewModel.setFeedLoadState(FeedLoadState.POPULATED) },
                        onScrollCompactChanged = viewModel::setDockCompacted
                    )

                    ScreenRoute.Library -> LibraryScreen(
                        items = state.items,
                        feedLoadState = state.feedLoadState,
                        selectedSegment = state.librarySegment,
                        onSelectSegment = viewModel::selectLibrarySegment,
                        onOpenDetail = { id -> viewModel.navigateTo(ScreenRoute.Detail(id)) },
                        onOpenContextMenu = { id, rect -> viewModel.openContextMenu(id, rect) },
                        onOpenCast = viewModel::openCastSheet,
                        onOpenSettings = { viewModel.navigateTo(ScreenRoute.SettingsHub) },
                        onBrowseHome = { viewModel.selectRootTab(ScreenRoute.Home) },
                        onRetryLoad = { viewModel.setFeedLoadState(FeedLoadState.POPULATED) },
                        onScrollCompactChanged = viewModel::setDockCompacted
                    )

                    is ScreenRoute.Detail -> {
                        val item = state.itemById(route.itemId)
                        ShowDetailScreen(
                            item = item,
                            onPlayEpisode = { epIdx, origin -> viewModel.navigateTo(ScreenRoute.Player(item.id, epIdx), origin) },
                            onPlayFromBeginning = { origin -> viewModel.navigateTo(ScreenRoute.Player(item.id, 0), origin, startFromBeginning = true) },
                            onPlayBestSource = { origin -> viewModel.navigateTo(ScreenRoute.Player(item.id, 0), origin, preferredSourceIndex = 2) },
                            onToggleWatchlist = { viewModel.toggleWatchlist(item.id) },
                            onDownload = { q -> viewModel.queueDownload(item.id, q) },
                            onOpenEpisodeContextMenu = { epIdx, rect -> viewModel.openContextMenu(item.id, rect, episodeIndex = epIdx) }
                        )
                    }

                    is ScreenRoute.Player -> {
                        val item = state.itemById(route.itemId)
                        VideoPlayerScreen(
                            item = item,
                            episodeIndex = route.episodeIndex,
                            playerState = state.player,
                            onTogglePlayPause = viewModel::togglePlayPause,
                            onSeekBy = viewModel::seekBy,
                            onSeekTo = viewModel::seekTo,
                            onSelectSource = viewModel::selectPlayerSource,
                            onSelectEpisode = { epIdx -> viewModel.navigateTo(ScreenRoute.Player(item.id, epIdx)) },
                            onSetTab = viewModel::setPlayerTab,
                            onSetLandscape = viewModel::setLandscapeFullscreen,
                            onSetLocked = viewModel::setPlayerLocked,
                            onOpenAudioSheet = viewModel::openAudioSheet,
                            onOpenCastSheet = viewModel::openCastSheet,
                            onToggleMoreDrawer = viewModel::toggleMoreDrawer,
                            onCloseSheets = viewModel::closePlayerSheets,
                            onSelectAudioTrack = viewModel::selectAudioTrack,
                            onSelectSubtitleTrack = viewModel::selectSubtitleTrack,
                            onCycleSpeed = viewModel::cyclePlaybackSpeed,
                            onCycleAspect = viewModel::cycleAspectRatio,
                            onCycleSleepTimer = viewModel::cycleSleepTimer,
                            onToggleAnime4k = viewModel::toggleAnime4k,
                            onEnterPip = onEnterPictureInPicture,
                            onShowVideoDetails = { viewModel.showToast("${item.title} · ${item.qualityBadge} · ${state.player.activeAudioTrack}") },
                            onStreamError = viewModel::reportStreamError,
                            onFailoverNextSource = viewModel::failoverToNextSource,
                            onRetrySource = viewModel::retryCurrentSource,
                            onConfigureSources = { viewModel.navigateTo(ScreenRoute.SettingsSub(SettingsSubpage.SOURCES)) }
                        )
                    }

                    ScreenRoute.Search -> SearchScreen(
                        query = state.searchQuery,
                        feedLoadState = state.feedLoadState,
                        recentSearches = state.recentSearches,
                        items = state.items,
                        onSelectRecent = viewModel::submitSearchQuery,
                        onClearQuery = { viewModel.updateSearchQuery("") },
                        onOpenDetail = { id -> viewModel.navigateTo(ScreenRoute.Detail(id)) },
                        onOpenContextMenu = { id, rect -> viewModel.openContextMenu(id, rect) }
                    )

                    ScreenRoute.SettingsHub -> SettingsHubScreen(
                        settings = state.settings,
                        themeMode = state.themeMode,
                        onSelectThemeMode = viewModel::setThemeMode,
                        onUpdateSettings = viewModel::updateSettings,
                        onOpenSubpage = viewModel::openSettingsSubpage,
                        onActionToast = viewModel::showToast
                    )

                    is ScreenRoute.SettingsSub -> SettingsSubpageScreen(
                        page = route.page,
                        settings = state.settings,
                        onUpdateSettings = viewModel::updateSettings,
                        onActionToast = viewModel::showToast
                    )
                }
            }

            if (!hideDock) {
                BottomFeatherScrim(
                    color = featherColor,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }

            MorphingBottomBar(
                currentRoute = currentRoute,
                previousRoute = state.previousRoute,
                predictiveBackProgress = predictiveBackProgress,
                isCompacted = state.dockCompacted,
                isHidden = hideDock,
                centerTitle = dockTitle,
                searchQuery = state.searchQuery,
                isPlaying = state.player.isPlaying,
                onSelectTab = viewModel::selectRootTab,
                onBackClick = { viewModel.popBack() },
                onSearchClick = { viewModel.navigateTo(ScreenRoute.Search) },
                onSearchQueryChange = viewModel::updateSearchQuery,
                onRewindClick = { viewModel.seekBy(-10) },
                onPlayPauseClick = viewModel::togglePlayPause,
                onForwardClick = { viewModel.seekBy(10) },
                onMoreClick = {
                    // UX-06 fix: Detail MoreVert opens show context menu (never toggles dark theme)
                    if (currentRoute is ScreenRoute.Detail) {
                        viewModel.openContextMenu(currentRoute.itemId, Rect(240f, 1200f, 380f, 1260f))
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            SplitContextMenuOverlay(
                request = state.contextMenu,
                item = state.contextMenu?.let { state.itemById(it.itemId) },
                onDismiss = viewModel::dismissContextMenu,
                onPlay = {
                    state.contextMenu?.let { req ->
                        viewModel.navigateTo(ScreenRoute.Player(req.itemId, req.episodeIndex ?: 0))
                    }
                },
                onToggleWatchlist = { state.contextMenu?.let { viewModel.toggleWatchlist(it.itemId) } },
                onDownloadQuality = { q -> state.contextMenu?.let { viewModel.queueDownload(it.itemId, q) } },
                onCastDevice = viewModel::selectCastDevice,
                onRemove = { state.contextMenu?.let { viewModel.removeFromLibrary(it.itemId) } }
            )

            // UX-10 fix: Root-hosted Cast ModalBottomSheet accessible from any screen without hijacking nav
            if (state.showCastSheet) {
                ModalBottomSheet(onDismissRequest = viewModel::closeCastSheet) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Cast to Device", style = MaterialTheme.typography.titleMedium)
                        LiteStreamCatalog.castDevices.forEach { device ->
                            val selected = state.player.connectedCastDeviceId == device.id
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else ext.surfaceContainer,
                                onClick = { viewModel.selectCastDevice(if (selected) null else device.id) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${device.name} · ${device.subtitle}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (selected) {
                                        Icon(Icons.Outlined.Check, contentDescription = null, tint = ext.accent)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // UX-19 fix: adaptive Snackbar padding (80dp above dock, 16dp when dock hidden in landscape)
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (hideDock) 16.dp else 80.dp)
            )
        }
    }
}
