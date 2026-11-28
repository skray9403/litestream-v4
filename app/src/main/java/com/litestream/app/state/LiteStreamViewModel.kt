package com.litestream.app.state

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Rect
import androidx.lifecycle.ViewModel
import com.litestream.app.model.AppSettingsState
import com.litestream.app.model.ContextMenuRequest
import com.litestream.app.model.LibrarySegment
import com.litestream.app.model.LiteStreamCatalog
import com.litestream.app.model.MediaItem
import com.litestream.app.model.PlayerUiState
import com.litestream.app.model.ScreenRoute
import com.litestream.app.model.SettingsSubpage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Immutable
data class LiteStreamUiState(
    val backStack: List<ScreenRoute> = listOf(ScreenRoute.Home),
    val lastRootTab: ScreenRoute = ScreenRoute.Home,
    val isDarkTheme: Boolean = false,
    val dockCompacted: Boolean = false,
    val heroIndex: Int = 0,
    val selectedFilterChip: String = "All",
    val librarySegment: LibrarySegment = LibrarySegment.UP_NEXT,
    val searchQuery: String = "",
    val recentSearches: List<String> = listOf("Silo 4K", "The Morning Show", "Widow's Bay", "Dolby Atmos"),
    val items: List<MediaItem> = LiteStreamCatalog.initialItems,
    val player: PlayerUiState = PlayerUiState(),
    val settings: AppSettingsState = AppSettingsState(),
    val contextMenu: ContextMenuRequest? = null,
    val playerOriginBounds: Rect? = null,
    val toastMessage: String? = null
) {
    val currentRoute: ScreenRoute get() = backStack.last()
    val previousRoute: ScreenRoute? get() = backStack.getOrNull(backStack.size - 2)
    val canGoBack: Boolean get() = backStack.size > 1

    fun itemById(id: String): MediaItem =
        items.firstOrNull { it.id == id } ?: items.first()
}

class LiteStreamViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LiteStreamUiState())
    val uiState: StateFlow<LiteStreamUiState> = _uiState.asStateFlow()

    // --- Navigation ---

    fun selectRootTab(tab: ScreenRoute) {
        require(tab.isRootTab)
        _uiState.update { state ->
            state.copy(
                backStack = listOf(tab),
                lastRootTab = tab,
                dockCompacted = false,
                contextMenu = null,
                player = state.player.copy(isLandscapeFullscreen = false, isLocked = false)
            )
        }
    }

    fun navigateTo(route: ScreenRoute, originBounds: Rect? = null) {
        _uiState.update { state ->
            if (state.currentRoute == route) return@update state
            val updatedStack = if (route.isRootTab) listOf(route) else state.backStack + route
            state.copy(
                backStack = updatedStack,
                lastRootTab = if (route.isRootTab) route else state.lastRootTab,
                dockCompacted = false,
                contextMenu = null,
                playerOriginBounds = if (route is ScreenRoute.Player) originBounds else null,
                player = if (route is ScreenRoute.Player) {
                    state.player.copy(
                        isPlaying = true,
                        isLandscapeFullscreen = false,
                        isLocked = false,
                        showAudioSheet = false,
                        showCastSheet = false,
                        showMoreDrawer = false
                    )
                } else {
                    state.player.copy(isLandscapeFullscreen = false, isLocked = false)
                }
            )
        }
    }

    fun popBack(): Boolean {
        val current = _uiState.value
        if (current.contextMenu != null) {
            dismissContextMenu()
            return true
        }
        if (current.player.showAudioSheet || current.player.showCastSheet || current.player.showMoreDrawer) {
            closePlayerSheets()
            return true
        }
        if (current.player.isLandscapeFullscreen) {
            setLandscapeFullscreen(false)
            return true
        }
        if (current.backStack.size <= 1) return false
        _uiState.update { state ->
            state.copy(
                backStack = state.backStack.dropLast(1),
                dockCompacted = false,
                contextMenu = null,
                player = state.player.copy(isLandscapeFullscreen = false, isLocked = false)
            )
        }
        return true
    }

    // --- Dock & Theme ---

    fun setDockCompacted(compacted: Boolean) {
        _uiState.update { state ->
            if (!state.currentRoute.isRootTab || state.dockCompacted == compacted) state
            else state.copy(dockCompacted = compacted)
        }
    }

    fun toggleDarkTheme() {
        _uiState.update { it.copy(isDarkTheme = !it.isDarkTheme) }
    }

    // --- Home / Library / Search ---

    fun setHeroIndex(index: Int) {
        _uiState.update { it.copy(heroIndex = index.coerceIn(0, 2)) }
    }

    fun selectFilterChip(chip: String) {
        _uiState.update { it.copy(selectedFilterChip = chip) }
    }

    fun selectLibrarySegment(segment: LibrarySegment) {
        _uiState.update { it.copy(librarySegment = segment) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleWatchlist(itemId: String) {
        _uiState.update { state ->
            val updated = state.items.map { item ->
                if (item.id == itemId) item.copy(inWatchlist = !item.inWatchlist) else item
            }
            val nowSaved = updated.firstOrNull { it.id == itemId }?.inWatchlist == true
            state.copy(
                items = updated,
                toastMessage = if (nowSaved) "Saved to Watchlist" else "Removed from Watchlist"
            )
        }
    }

    fun queueDownload(itemId: String, qualityLabel: String) {
        _uiState.update { state ->
            val updated = state.items.map { item ->
                if (item.id == itemId) item.copy(isDownloaded = true) else item
            }
            state.copy(
                items = updated,
                toastMessage = "Downloading $qualityLabel via ${state.settings.downloadWith}"
            )
        }
    }

    // --- Context Menu ---

    fun openContextMenu(itemId: String, anchorBoundsInRoot: Rect) {
        _uiState.update { it.copy(contextMenu = ContextMenuRequest(itemId, anchorBoundsInRoot)) }
    }

    fun dismissContextMenu() {
        _uiState.update { it.copy(contextMenu = null) }
    }

    // --- Video Player Controls ---

    fun togglePlayPause() {
        _uiState.update { it.copy(player = it.player.copy(isPlaying = !it.player.isPlaying)) }
    }

    fun seekBy(deltaSeconds: Int) {
        _uiState.update { state ->
            val next = (state.player.currentSeconds + deltaSeconds).coerceIn(0, state.player.totalSeconds)
            state.copy(player = state.player.copy(currentSeconds = next))
        }
    }

    fun seekTo(seconds: Int) {
        _uiState.update { state ->
            state.copy(player = state.player.copy(currentSeconds = seconds.coerceIn(0, state.player.totalSeconds)))
        }
    }

    fun selectPlayerSource(index: Int) {
        _uiState.update { state ->
            state.copy(
                player = state.player.copy(activeSourceIndex = index),
                toastMessage = "Switched to Source ${index + 1}/${LiteStreamCatalog.defaultSources.size}"
            )
        }
    }

    fun setPlayerTab(tabIndex: Int) {
        _uiState.update { it.copy(player = it.player.copy(activeTabIndex = tabIndex)) }
    }

    fun setLandscapeFullscreen(fullscreen: Boolean) {
        _uiState.update {
            it.copy(
                player = it.player.copy(
                    isLandscapeFullscreen = fullscreen,
                    isLocked = if (!fullscreen) false else it.player.isLocked
                )
            )
        }
    }

    fun setPlayerLocked(locked: Boolean) {
        _uiState.update { it.copy(player = it.player.copy(isLocked = locked, showMoreDrawer = false)) }
    }

    fun openAudioSheet() {
        _uiState.update { it.copy(player = it.player.copy(showAudioSheet = true, showCastSheet = false, showMoreDrawer = false)) }
    }

    fun openCastSheet() {
        _uiState.update { it.copy(player = it.player.copy(showCastSheet = true, showAudioSheet = false, showMoreDrawer = false)) }
    }

    fun toggleMoreDrawer() {
        _uiState.update { it.copy(player = it.player.copy(showMoreDrawer = !it.player.showMoreDrawer, showAudioSheet = false, showCastSheet = false)) }
    }

    fun closePlayerSheets() {
        _uiState.update { it.copy(player = it.player.copy(showAudioSheet = false, showCastSheet = false, showMoreDrawer = false)) }
    }

    fun selectAudioTrack(track: String) {
        _uiState.update { it.copy(player = it.player.copy(activeAudioTrack = track)) }
    }

    fun selectSubtitleTrack(track: String) {
        _uiState.update { it.copy(player = it.player.copy(activeSubtitleTrack = track)) }
    }

    fun cyclePlaybackSpeed() {
        _uiState.update { state ->
            val list = LiteStreamCatalog.speeds
            val next = list[(list.indexOf(state.player.playbackSpeed) + 1) % list.size]
            state.copy(player = state.player.copy(playbackSpeed = next), toastMessage = "Speed: $next")
        }
    }

    fun cycleAspectRatio() {
        _uiState.update { state ->
            val list = LiteStreamCatalog.aspectRatios
            val next = list[(list.indexOf(state.player.aspectRatio) + 1) % list.size]
            state.copy(player = state.player.copy(aspectRatio = next), toastMessage = "Aspect ratio: $next")
        }
    }

    fun cycleSleepTimer() {
        _uiState.update { state ->
            val list = LiteStreamCatalog.sleepTimers
            val next = list[(list.indexOf(state.player.sleepTimer) + 1) % list.size]
            state.copy(player = state.player.copy(sleepTimer = next), toastMessage = "Sleep timer: $next")
        }
    }

    fun toggleAnime4k() {
        _uiState.update { state ->
            val next = !state.player.anime4kEnabled
            state.copy(
                player = state.player.copy(anime4kEnabled = next),
                toastMessage = if (next) "Anime4K shader enabled" else "Anime4K shader off"
            )
        }
    }

    fun selectCastDevice(deviceId: String?) {
        _uiState.update { state ->
            val dev = LiteStreamCatalog.castDevices.firstOrNull { it.id == deviceId }
            state.copy(
                player = state.player.copy(connectedCastDeviceId = deviceId, showCastSheet = false),
                toastMessage = if (dev != null) "Casting to ${dev.name}" else "Disconnected Cast"
            )
        }
    }

    // --- Settings Mutations (all 13 Yumeiro sub-pages) ---

    fun updateSettings(transform: (AppSettingsState) -> AppSettingsState) {
        _uiState.update { it.copy(settings = transform(it.settings)) }
    }

    fun openSettingsSubpage(page: SettingsSubpage) {
        navigateTo(ScreenRoute.SettingsSub(page))
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }
}
