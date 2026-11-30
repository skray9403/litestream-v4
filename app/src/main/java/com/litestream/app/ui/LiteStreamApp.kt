package com.litestream.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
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
import androidx.compose.ui.platform.LocalConfiguration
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

/**
 * LiteStreamApp (Material 3 Expressive + CR-001 through CR-007):
 * - Deterministic adaptive root navigation:
 *   - 320–599dp (Compact): responsive borderless MorphingBottomBar
 *   - 600–839dp (Medium): Material 3 NavigationRail
 *   - >=840dp (Expanded): PermanentNavigationDrawer on top-level routes (collapsing on VideoPlayerScreen)
 * - Back stack is the single source of truth; DockMode is strictly derived.
 */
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
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val isCompact = screenWidthDp < 600
    val isMedium = screenWidthDp in 600..839
    val isExpanded = screenWidthDp >= 840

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
        val currentRoute = state.currentRoute
        val hideCompactDock = !isCompact ||
            ((currentRoute is ScreenRoute.Player) &&
                (state.player.isLandscapeFullscreen || state.player.isLocked || state.player.isInPipMode))

        val settingsTitle = stringResource(R.string.nav_settings_title)
        val detailItem = (currentRoute as? ScreenRoute.Detail)?.let { state.itemById(it.itemId) }
        val dockTitle = when (currentRoute) {
            is ScreenRoute.Detail -> detailItem?.title ?: ""
            ScreenRoute.SettingsHub -> settingsTitle
            is ScreenRoute.SettingsSub -> currentRoute.page.title
            else -> ""
        }

        val mainContent: @Composable () -> Unit = {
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
                            isCastAvailable = state.player.isCastAvailable,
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
                            isCastAvailable = state.player.isCastAvailable,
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
                                onChooseSources = { origin -> viewModel.navigateTo(ScreenRoute.Player(item.id, 0), origin, openSourcesTab = true) },
                                onToggleWatchlist = { viewModel.toggleWatchlist(item.id) },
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
                                onEnterPip = onEnterPictureInPicture,
                                onShowVideoDetails = {
                                    val stats = state.player.decoderStats ?: item.qualityBadge
                                    viewModel.showToast("${item.title} · $stats · ${state.player.activeAudioTrack}")
                                },
                                onPlaybackStarted = viewModel::recordPlaybackStarted,
                                onDecoderStatsChanged = viewModel::updateDecoderStats,
                                onStreamError = viewModel::reportStreamError,
                                onFailoverNextSource = { viewModel.failoverToNextSource() },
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

                if (!hideCompactDock) {
                    BottomFeatherScrim(
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }

                if (isCompact) {
                    MorphingBottomBar(
                        currentRoute = currentRoute,
                        previousRoute = state.previousRoute,
                        predictiveBackProgress = predictiveBackProgress,
                        isCompacted = state.dockCompacted,
                        isHidden = hideCompactDock,
                        centerTitle = dockTitle,
                        searchQuery = state.searchQuery,
                        isPlaying = state.player.isPlaying,
                        isDetailInWatchlist = detailItem?.inWatchlist == true,
                        onSelectTab = viewModel::selectRootTab,
                        onBackClick = { viewModel.popBack() },
                        onOpenSettings = { viewModel.navigateTo(ScreenRoute.SettingsHub) },
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onRewindClick = { viewModel.seekBy(-10) },
                        onPlayPauseClick = viewModel::togglePlayPause,
                        onForwardClick = { viewModel.seekBy(10) },
                        onToggleDetailWatchlist = {
                            if (currentRoute is ScreenRoute.Detail) {
                                viewModel.toggleWatchlist(currentRoute.itemId)
                            }
                        },
                        onMoreClick = {
                            if (currentRoute is ScreenRoute.Detail) {
                                viewModel.openContextMenu(currentRoute.itemId, Rect(240f, 1200f, 380f, 1260f))
                            }
                        },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }

                SplitContextMenuOverlay(
                    request = state.contextMenu,
                    item = state.contextMenu?.let { state.itemById(it.itemId) },
                    isCastAvailable = state.player.isCastAvailable,
                    onDismiss = viewModel::dismissContextMenu,
                    onPlay = {
                        state.contextMenu?.let { req ->
                            viewModel.navigateTo(ScreenRoute.Player(req.itemId, req.episodeIndex ?: 0))
                        }
                    },
                    onToggleWatchlist = { state.contextMenu?.let { viewModel.toggleWatchlist(it.itemId) } },
                    onCastDevice = viewModel::selectCastDevice,
                    onRemove = { state.contextMenu?.let { viewModel.removeFromLibrary(it.itemId) } }
                )

                if (state.showCastSheet && state.player.isCastAvailable) {
                    ModalBottomSheet(onDismissRequest = viewModel::closeCastSheet) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, bottom = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Cast to Device", style = MaterialTheme.typography.titleLarge)
                            LiteStreamCatalog.castDevices.forEach { device ->
                                val selected = state.player.connectedCastDeviceId == device.id
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                                    onClick = { viewModel.selectCastDevice(if (selected) null else device.id) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${device.name} · ${device.subtitle}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (selected) {
                                            Icon(Icons.Outlined.Check, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = if (hideCompactDock) 16.dp else 80.dp)
                )
            }
        }

        when {
            isExpanded && currentRoute !is ScreenRoute.Player -> {
                PermanentNavigationDrawer(
                    drawerContent = {
                        PermanentDrawerSheet(modifier = Modifier.width(240.dp)) {
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                            )
                            NavigationDrawerItem(
                                label = { Text(stringResource(R.string.nav_home)) },
                                icon = { Icon(Icons.Outlined.Home, contentDescription = null) },
                                selected = currentRoute is ScreenRoute.Home,
                                onClick = { viewModel.selectRootTab(ScreenRoute.Home) },
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            NavigationDrawerItem(
                                label = { Text(stringResource(R.string.nav_library)) },
                                icon = { Icon(Icons.Outlined.VideoLibrary, contentDescription = null) },
                                selected = currentRoute is ScreenRoute.Library,
                                onClick = { viewModel.selectRootTab(ScreenRoute.Library) },
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            NavigationDrawerItem(
                                label = { Text(stringResource(R.string.nav_search)) },
                                icon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                                selected = currentRoute is ScreenRoute.Search,
                                onClick = { viewModel.selectRootTab(ScreenRoute.Search) },
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            NavigationDrawerItem(
                                label = { Text(stringResource(R.string.nav_settings_title)) },
                                icon = { Icon(Icons.Outlined.Settings, contentDescription = null) },
                                selected = currentRoute is ScreenRoute.SettingsHub || currentRoute is ScreenRoute.SettingsSub,
                                onClick = { viewModel.navigateTo(ScreenRoute.SettingsHub) },
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                        }
                    }
                ) {
                    mainContent()
                }
            }

            isMedium && !(currentRoute is ScreenRoute.Player && state.player.isLandscapeFullscreen) -> {
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        Spacer(Modifier.height(12.dp))
                        NavigationRailItem(
                            selected = currentRoute is ScreenRoute.Home,
                            onClick = { viewModel.selectRootTab(ScreenRoute.Home) },
                            icon = { Icon(Icons.Outlined.Home, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_home)) }
                        )
                        NavigationRailItem(
                            selected = currentRoute is ScreenRoute.Library,
                            onClick = { viewModel.selectRootTab(ScreenRoute.Library) },
                            icon = { Icon(Icons.Outlined.VideoLibrary, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_library)) }
                        )
                        NavigationRailItem(
                            selected = currentRoute is ScreenRoute.Search,
                            onClick = { viewModel.selectRootTab(ScreenRoute.Search) },
                            icon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_search)) }
                        )
                        NavigationRailItem(
                            selected = currentRoute is ScreenRoute.SettingsHub || currentRoute is ScreenRoute.SettingsSub,
                            onClick = { viewModel.navigateTo(ScreenRoute.SettingsHub) },
                            icon = { Icon(Icons.Outlined.Settings, contentDescription = null) },
                            label = { Text("Settings") }
                        )
                    }
                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        mainContent()
                    }
                }
            }

            else -> mainContent()
        }
    }
}
