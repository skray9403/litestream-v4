package com.litestream.app.state

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Rect
import androidx.lifecycle.ViewModel
import com.litestream.app.model.AppSettingsState
import com.litestream.app.model.ContextMenuRequest
import com.litestream.app.model.FeedLoadState
import com.litestream.app.model.LibrarySegment
import com.litestream.app.model.LiteStreamCatalog
import com.litestream.app.model.MediaItem
import com.litestream.app.model.PlayerUiState
import com.litestream.app.model.ScreenRoute
import com.litestream.app.model.SettingsSubpage
import com.litestream.app.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Immutable
data class UndoRemovalSnapshot(
    val itemId: String,
    val previousWatchlist: Boolean,
    val previousProgress: Float,
    val previousDownloaded: Boolean
)

@Immutable
data class LiteStreamUiState(
    val backStack: List<ScreenRoute> = listOf(ScreenRoute.Home),
    val lastRootTab: ScreenRoute = ScreenRoute.Home,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val feedLoadState: FeedLoadState = FeedLoadState.POPULATED,
    val dockCompacted: Boolean = false,
    val heroIndex: Int = 0,
    val selectedFilterChip: String = "All",
    val librarySegment: LibrarySegment = LibrarySegment.UP_NEXT,
    val searchQuery: String = "",
    val recentSearches: List<String> = listOf("Silo 4K", "The Morning Show", "Widow's Bay", "Dolby Atmos"),
    val items: List<MediaItem> = LiteStreamCatalog.initialItems,
    val player: PlayerUiState = PlayerUiState(),
    val settings: AppSettingsState = AppSettingsState(),
    val showCastSheet: Boolean = false,
    val contextMenu: ContextMenuRequest? = null,
    val playerOriginBounds: Rect? = null,
    val toastMessage: String? = null,
    val pendingUndo: UndoRemovalSnapshot? = null
) {
    val currentRoute: ScreenRoute get() = backStack.last()
    val previousRoute: ScreenRoute? get() = backStack.getOrNull(backStack.size - 2)
    val canGoBack: Boolean get() = backStack.size > 1
    val isDarkTheme: Boolean get() = themeMode == ThemeMode.DARK
    val hasActiveOverlay: Boolean
        get() = contextMenu != null ||
            showCastSheet ||
            player.showAudioSheet ||
            player.showMoreDrawer ||
            player.isLandscapeFullscreen

    fun itemById(id: String): MediaItem =
        items.firstOrNull { it.id == id } ?: items.first()
}

class LiteStreamViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LiteStreamUiState())
    val uiState: StateFlow<LiteStreamUiState> = _uiState.asStateFlow()

    private var prefs: SharedPreferences? = null

    /**
     * Hydrates persisted theme, watchlist, downloads, and recent searches (UX-02).
     */
    fun attachPersistence(context: Context) {
        if (prefs != null) return
        val store = context.getSharedPreferences("litestream_prefs_v1", Context.MODE_PRIVATE)
        prefs = store

        val savedTheme = store.getString("theme_mode", ThemeMode.SYSTEM.name)
            ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: ThemeMode.SYSTEM
        val savedWatchlist = store.getStringSet("watchlist_ids", null)
        val savedDownloads = store.getStringSet("download_ids", null)
        val savedRecents = store.getString("recent_searches", null)
            ?.split("|")
            ?.filter { it.isNotBlank() }

        _uiState.update { state ->
            state.copy(
                themeMode = savedTheme,
                recentSearches = savedRecents?.takeIf { it.isNotEmpty() } ?: state.recentSearches,
                items = state.items.map { item ->
                    item.copy(
                        inWatchlist = savedWatchlist?.contains(item.id) ?: item.inWatchlist,
                        isDownloaded = savedDownloads?.contains(item.id) ?: item.isDownloaded
                    )
                }
            )
        }
    }

    private fun persistLibraryAndTheme(state: LiteStreamUiState) {
        val store = prefs ?: return
        if (state.settings.incognitoMode) return
        store.edit()
            .putString("theme_mode", state.themeMode.name)
            .putStringSet("watchlist_ids", state.items.filter { it.inWatchlist }.map { it.id }.toSet())
            .putStringSet("download_ids", state.items.filter { it.isDownloaded }.map { it.id }.toSet())
            .putString("recent_searches", state.recentSearches.joinToString("|"))
            .apply()
    }

    // --- Navigation ---

    fun selectRootTab(tab: ScreenRoute) {
        require(tab.isRootTab)
        _uiState.update { state ->
            state.copy(
                backStack = listOf(tab),
                lastRootTab = tab,
                dockCompacted = false,
                contextMenu = null,
                showCastSheet = false,
                player = state.player.copy(isLandscapeFullscreen = false, isLocked = false)
            )
        }
    }

    fun navigateTo(
        route: ScreenRoute,
        originBounds: Rect? = null,
        startFromBeginning: Boolean = false,
        preferredSourceIndex: Int? = null
    ) {
        _uiState.update { state ->
            if (state.currentRoute == route && !startFromBeginning && preferredSourceIndex == null) {
                return@update state
            }
            val updatedStack = when {
                route.isRootTab -> listOf(route)
                // UX-11 fix: replace top Player route in place when switching episodes
                route is ScreenRoute.Player && state.currentRoute is ScreenRoute.Player -> {
                    state.backStack.dropLast(1) + route
                }
                else -> state.backStack + route
            }
            state.copy(
                backStack = updatedStack,
                lastRootTab = if (route.isRootTab) route else state.lastRootTab,
                dockCompacted = false,
                contextMenu = null,
                playerOriginBounds = if (route is ScreenRoute.Player) originBounds else null,
                player = if (route is ScreenRoute.Player) {
                    state.player.copy(
                        isPlaying = true,
                        currentSeconds = if (startFromBeginning) 0 else state.player.currentSeconds,
                        activeSourceIndex = preferredSourceIndex ?: state.player.activeSourceIndex,
                        isLandscapeFullscreen = false,
                        isLocked = false,
                        showAudioSheet = false,
                        showMoreDrawer = false,
                        streamError = null
                    )
                } else {
                    state.player.copy(isLandscapeFullscreen = false, isLocked = false)
                }
            )
        }
    }

    fun dismissActiveOverlayOrFullscreen(): Boolean {
        val current = _uiState.value
        if (current.contextMenu != null) {
            dismissContextMenu()
            return true
        }
        if (current.showCastSheet) {
            closeCastSheet()
            return true
        }
        if (current.player.showAudioSheet || current.player.showMoreDrawer) {
            closePlayerSheets()
            return true
        }
        if (current.player.isLocked) {
            showToast("Tap to unlock controls")
            return true
        }
        if (current.player.isLandscapeFullscreen) {
            setLandscapeFullscreen(false)
            return true
        }
        return false
    }

    fun popBack(): Boolean {
        if (dismissActiveOverlayOrFullscreen()) return true
        val current = _uiState.value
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

    // --- Dock, Theme & Feed State ---

    fun setDockCompacted(compacted: Boolean) {
        _uiState.update { state ->
            if (!state.currentRoute.isRootTab || state.dockCompacted == compacted) state
            else state.copy(dockCompacted = compacted)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        _uiState.update { it.copy(themeMode = mode) }
        persistLibraryAndTheme(_uiState.value)
    }

    fun toggleDarkTheme() {
        val next = if (_uiState.value.themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
        setThemeMode(next)
    }

    fun setFeedLoadState(loadState: FeedLoadState) {
        _uiState.update { it.copy(feedLoadState = loadState) }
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

    fun submitSearchQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        _uiState.update { state ->
            val updatedRecents = (listOf(trimmed) + state.recentSearches.filterNot { it.equals(trimmed, ignoreCase = true) }).take(8)
            state.copy(searchQuery = trimmed, recentSearches = updatedRecents)
        }
        persistLibraryAndTheme(_uiState.value)
    }

    fun toggleWatchlist(itemId: String) {
        _uiState.update { state ->
            val updated = state.items.map { item ->
                if (item.id == itemId) item.copy(inWatchlist = !item.inWatchlist) else item
            }
            val nowSaved = updated.firstOrNull { it.id == itemId }?.inWatchlist == true
            state.copy(
                items = updated,
                toastMessage = if (nowSaved) "Saved to Watchlist" else "Removed from Watchlist",
                pendingUndo = null
            )
        }
        persistLibraryAndTheme(_uiState.value)
    }

    fun queueDownload(itemId: String, qualityLabel: String) {
        _uiState.update { state ->
            val updated = state.items.map { item ->
                if (item.id == itemId) item.copy(isDownloaded = true) else item
            }
            state.copy(
                items = updated,
                toastMessage = "Downloading $qualityLabel via ${state.settings.downloadWith}",
                pendingUndo = null
            )
        }
        persistLibraryAndTheme(_uiState.value)
    }

    /**
     * UX-09 fix: real removal with Undo snapshot.
     */
    fun removeFromLibrary(itemId: String) {
        _uiState.update { state ->
            val target = state.items.firstOrNull { it.id == itemId } ?: return@update state
            val snapshot = UndoRemovalSnapshot(
                itemId = target.id,
                previousWatchlist = target.inWatchlist,
                previousProgress = target.progress,
                previousDownloaded = target.isDownloaded
            )
            val updated = state.items.map { item ->
                if (item.id == itemId) item.copy(inWatchlist = false, progress = 0f, isDownloaded = false)
                else item
            }
            state.copy(
                items = updated,
                toastMessage = "Removed ${target.title}",
                pendingUndo = snapshot
            )
        }
        persistLibraryAndTheme(_uiState.value)
    }

    fun undoLastRemoval() {
        val snap = _uiState.value.pendingUndo ?: return
        _uiState.update { state ->
            state.copy(
                items = state.items.map { item ->
                    if (item.id == snap.itemId) {
                        item.copy(
                            inWatchlist = snap.previousWatchlist,
                            progress = snap.previousProgress,
                            isDownloaded = snap.previousDownloaded
                        )
                    } else item
                },
                pendingUndo = null,
                toastMessage = null
            )
        }
        persistLibraryAndTheme(_uiState.value)
    }

    // --- Context Menu & Root Cast Sheet (UX-10) ---

    fun openContextMenu(itemId: String, anchorBoundsInRoot: Rect, episodeIndex: Int? = null) {
        _uiState.update { it.copy(contextMenu = ContextMenuRequest(itemId, anchorBoundsInRoot, episodeIndex)) }
    }

    fun dismissContextMenu() {
        _uiState.update { it.copy(contextMenu = null) }
    }

    fun openCastSheet() {
        _uiState.update {
            it.copy(
                showCastSheet = true,
                contextMenu = null,
                player = it.player.copy(showAudioSheet = false, showMoreDrawer = false)
            )
        }
    }

    fun closeCastSheet() {
        _uiState.update { it.copy(showCastSheet = false) }
    }

    // --- Video Player Controls ---

    fun setInPictureInPictureMode(inPip: Boolean) {
        _uiState.update { it.copy(player = it.player.copy(isInPipMode = inPip)) }
    }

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
                player = state.player.copy(activeSourceIndex = index, streamError = null),
                toastMessage = "Switched to Source ${index + 1}/${LiteStreamCatalog.defaultSources.size}"
            )
        }
    }

    fun reportStreamError(reason: String) {
        _uiState.update { it.copy(player = it.player.copy(streamError = reason)) }
    }

    fun failoverToNextSource() {
        _uiState.update { state ->
            val count = LiteStreamCatalog.defaultSources.size
            val nextIdx = (state.player.activeSourceIndex + 1) % count
            state.copy(
                player = state.player.copy(activeSourceIndex = nextIdx, streamError = null, isPlaying = true),
                toastMessage = "Switched to Source ${nextIdx + 1}/$count"
            )
        }
    }

    fun retryCurrentSource() {
        _uiState.update { it.copy(player = it.player.copy(streamError = null, isPlaying = true)) }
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
        _uiState.update {
            it.copy(
                showCastSheet = false,
                player = it.player.copy(showAudioSheet = true, showMoreDrawer = false)
            )
        }
    }

    fun toggleMoreDrawer() {
        _uiState.update {
            it.copy(
                showCastSheet = false,
                player = it.player.copy(showMoreDrawer = !it.player.showMoreDrawer, showAudioSheet = false)
            )
        }
    }

    fun closePlayerSheets() {
        _uiState.update {
            it.copy(
                showCastSheet = false,
                player = it.player.copy(showAudioSheet = false, showMoreDrawer = false)
            )
        }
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
                showCastSheet = false,
                contextMenu = null,
                player = state.player.copy(connectedCastDeviceId = deviceId),
                toastMessage = if (dev != null) "Casting to ${dev.name}" else "Disconnected Cast"
            )
        }
    }

    // --- Settings Mutations ---

    fun updateSettings(transform: (AppSettingsState) -> AppSettingsState) {
        _uiState.update { it.copy(settings = transform(it.settings)) }
    }

    fun openSettingsSubpage(page: SettingsSubpage) {
        navigateTo(ScreenRoute.SettingsSub(page))
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message, pendingUndo = null) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }
}
