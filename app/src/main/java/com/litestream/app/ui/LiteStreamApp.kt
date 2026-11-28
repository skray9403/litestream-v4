package com.litestream.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.litestream.app.model.ScreenRoute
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

/**
 * Root LiteStream Composable wiring:
 * - LiteStreamTheme (Light & Dark M3 Expressive tokens)
 * - PredictiveBackContainer (1:1 Predictive Back + M3 Shared Axis X + Container Transform for Player)
 * - Persistent Root-Level MorphingBottomBar (never unmounted; hidden only in 20:9 Landscape or Locked Player)
 * - Trigger-Anchored SplitContextMenuOverlay
 */
@Composable
fun LiteStreamApp(
    viewModel: LiteStreamViewModel,
    onEnterPictureInPicture: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var predictiveBackProgress by remember { mutableFloatStateOf(0f) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearToast()
    }

    LiteStreamTheme(darkTheme = state.isDarkTheme) {
        val ext = LocalLiteStreamColors.current
        val currentRoute = state.currentRoute
        val hideDock = (currentRoute is ScreenRoute.Player) &&
            (state.player.isLandscapeFullscreen || state.player.isLocked)

        val dockTitle = when (currentRoute) {
            is ScreenRoute.Detail -> state.itemById(currentRoute.itemId).title
            ScreenRoute.SettingsHub -> "Settings & Sources"
            is ScreenRoute.SettingsSub -> currentRoute.page.title
            else -> ""
        }

        val featherColor = when (currentRoute) {
            ScreenRoute.SettingsHub, is ScreenRoute.SettingsSub -> ext.settingsCanvas
            else -> MaterialTheme.colorScheme.surface
        }

        Box(modifier = Modifier.fillMaxSize()) {
            // 1. Screen Stack with Locked 1:1 Predictive Back & M3 Forward Transitions
            PredictiveBackContainer(
                currentRoute = currentRoute,
                previousRoute = state.previousRoute,
                canGoBack = state.canGoBack || state.contextMenu != null || state.player.isLandscapeFullscreen,
                playerOriginBounds = state.playerOriginBounds,
                onBackProgressChange = { predictiveBackProgress = it },
                onCommitBack = { viewModel.popBack() }
            ) { route ->
                when (route) {
                    ScreenRoute.Home -> HomeScreen(
                        items = state.items,
                        heroIndex = state.heroIndex,
                        selectedFilterChip = state.selectedFilterChip,
                        onHeroIndexChange = viewModel::setHeroIndex,
                        onSelectFilterChip = viewModel::selectFilterChip,
                        onOpenDetail = { id -> viewModel.navigateTo(ScreenRoute.Detail(id)) },
                        onPlayItem = { id, origin -> viewModel.navigateTo(ScreenRoute.Player(id, 0), origin) },
                        onToggleWatchlist = viewModel::toggleWatchlist,
                        onOpenContextMenu = viewModel::openContextMenu,
                        onOpenCast = {
                            viewModel.navigateTo(ScreenRoute.Player(state.items.first().id, 0))
                            viewModel.openCastSheet()
                        },
                        onOpenSettings = { viewModel.navigateTo(ScreenRoute.SettingsHub) },
                        onScrollCompactChanged = viewModel::setDockCompacted
                    )

                    ScreenRoute.Library -> LibraryScreen(
                        items = state.items,
                        selectedSegment = state.librarySegment,
                        onSelectSegment = viewModel::selectLibrarySegment,
                        onOpenDetail = { id -> viewModel.navigateTo(ScreenRoute.Detail(id)) },
                        onOpenContextMenu = viewModel::openContextMenu,
                        onOpenCast = {
                            viewModel.navigateTo(ScreenRoute.Player(state.items.first().id, 0))
                            viewModel.openCastSheet()
                        },
                        onOpenSettings = { viewModel.navigateTo(ScreenRoute.SettingsHub) },
                        onScrollCompactChanged = viewModel::setDockCompacted
                    )

                    is ScreenRoute.Detail -> {
                        val item = state.itemById(route.itemId)
                        ShowDetailScreen(
                            item = item,
                            onPlayEpisode = { epIdx, origin -> viewModel.navigateTo(ScreenRoute.Player(item.id, epIdx), origin) },
                            onToggleWatchlist = { viewModel.toggleWatchlist(item.id) },
                            onDownload = { q -> viewModel.queueDownload(item.id, q) },
                            onOpenContextMenu = { rect -> viewModel.openContextMenu(item.id, rect) }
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
                            onSelectCastDevice = viewModel::selectCastDevice,
                            onCycleSpeed = viewModel::cyclePlaybackSpeed,
                            onCycleAspect = viewModel::cycleAspectRatio,
                            onCycleSleepTimer = viewModel::cycleSleepTimer,
                            onToggleAnime4k = viewModel::toggleAnime4k,
                            onEnterPip = onEnterPictureInPicture,
                            onShowVideoDetails = { viewModel.showToast("${item.title} · ${item.qualityBadge} · ${state.player.activeAudioTrack}") }
                        )
                    }

                    ScreenRoute.Search -> SearchScreen(
                        query = state.searchQuery,
                        recentSearches = state.recentSearches,
                        items = state.items,
                        onSelectRecent = viewModel::updateSearchQuery,
                        onOpenDetail = { id -> viewModel.navigateTo(ScreenRoute.Detail(id)) },
                        onOpenContextMenu = viewModel::openContextMenu
                    )

                    ScreenRoute.SettingsHub -> SettingsHubScreen(
                        settings = state.settings,
                        isDarkTheme = state.isDarkTheme,
                        onToggleDarkTheme = viewModel::toggleDarkTheme,
                        onOpenSubpage = viewModel::openSettingsSubpage
                    )

                    is ScreenRoute.SettingsSub -> SettingsSubpageScreen(
                        page = route.page,
                        settings = state.settings,
                        onUpdateSettings = viewModel::updateSettings,
                        onActionToast = viewModel::showToast
                    )
                }
            }

            // 2. Subtle Bottom Gradient Feather (zero hard cutoff behind dock)
            if (!hideDock) {
                BottomFeatherScrim(
                    color = featherColor,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }

            // 3. LOCKED Persistent Root-Level Morphing Bottom Bar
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
                onCastClick = viewModel::openCastSheet,
                onCcClick = viewModel::openAudioSheet,
                onMoreOrGearClick = {
                    if (currentRoute is ScreenRoute.Player) viewModel.toggleMoreDrawer()
                    else viewModel.toggleDarkTheme()
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            // 4. Compact Trigger-Anchored Split-Group Context Menu Overlay
            SplitContextMenuOverlay(
                request = state.contextMenu,
                item = state.contextMenu?.let { state.itemById(it.itemId) },
                onDismiss = viewModel::dismissContextMenu,
                onPlay = { state.contextMenu?.let { viewModel.navigateTo(ScreenRoute.Player(it.itemId, 0)) } },
                onToggleWatchlist = { state.contextMenu?.let { viewModel.toggleWatchlist(it.itemId) } },
                onDownloadQuality = { q -> state.contextMenu?.let { viewModel.queueDownload(it.itemId, q) } },
                onCast = {
                    state.contextMenu?.let {
                        viewModel.navigateTo(ScreenRoute.Player(it.itemId, 0))
                        viewModel.openCastSheet()
                    }
                }
            )

            // 5. Floating Snackbar above the persistent dock
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 80.dp)
            )
        }
    }
}
