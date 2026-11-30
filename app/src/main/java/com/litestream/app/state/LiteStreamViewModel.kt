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
import com.litestream.app.model.SourceReliabilityRecord
import com.litestream.app.model.StreamErrorType
import com.litestream.app.model.StreamSource
import com.litestream.app.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Immutable
data class UndoRemovalSnapshot(
    val itemId: String,
    val previousWatchlist: Boolean,
    val previousProgress: Float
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
    val recentSearches: List<String> = listOf("Silo 4K", "The Morning Show", "Widow's Bay", "Finch"),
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

class LiteStreamViewModel(
    private val clockMs: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    companion object {
        const val COOLDOWN_MS = 5 * 60 * 1000L
    }

    private val _uiState = MutableStateFlow(LiteStreamUiState())
    val uiState: StateFlow<LiteStreamUiState> = _uiState.asStateFlow()

    private var prefs: SharedPreferences? = null

    // CR-005: Per-(contentId, sourceId) in-session reliability history & bounded failover cycle state
    private val reliabilityByKey = mutableMapOf<Pair<String, String>, SourceReliabilityRecord>()
    private val triedSourceIdsInCycle = mutableSetOf<String>()
    private var failoverGeneration: Long = 0L

    fun attachPersistence(context: Context) {
        if (prefs != null) return
        val store = context.getSharedPreferences("litestream_prefs_v1", Context.MODE_PRIVATE)
        prefs = store

        val savedTheme = store.getString("theme_mode", ThemeMode.SYSTEM.name)
            ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: ThemeMode.SYSTEM
        val savedWatchlist = store.getStringSet("watchlist_ids", null)
        val savedRecents = store.getString("recent_searches", null)
            ?.split("|")
            ?.filter { it.isNotBlank() }

        _uiState.update { state ->
            state.copy(
                themeMode = savedTheme,
                recentSearches = savedRecents?.takeIf { it.isNotEmpty() } ?: state.recentSearches,
                items = state.items.map { item ->
                    item.copy(
                        inWatchlist = savedWatchlist?.contains(item.id) ?: item.inWatchlist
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
            .putString("recent_searches", state.recentSearches.joinToString("|"))
            .apply()
    }

    // --- CR-005: Deterministic Local Source Selection & Bounded Failover ---

    /**
     * Lexicographic reliability tier (lower is better):
     * 0: proven clean (success > 0 && fail == 0)
     * 1: untried (success == 0 && fail == 0)
     * 2: mixed history (success > 0 && fail > 0)
     * 3: failed only (success == 0 && fail > 0)
     */
    private fun reliabilityTier(rec: SourceReliabilityRecord): Int = when {
        rec.successCount > 0 && rec.failureCount == 0 -> 0
        rec.successCount == 0 && rec.failureCount == 0 -> 1
        rec.successCount > 0 && rec.failureCount > 0 -> 2
        else -> 3
    }

    private fun sourceComparator(
        contentId: String,
        providerPriority: List<String>
    ): Comparator<StreamSource> = compareBy<StreamSource>(
        { src -> reliabilityTier(reliabilityByKey[contentId to src.id] ?: SourceReliabilityRecord()) },
        { src -> (reliabilityByKey[contentId to src.id] ?: SourceReliabilityRecord()).failureCount },
        { src -> -(reliabilityByKey[contentId to src.id] ?: SourceReliabilityRecord()).successCount },
        { src -> -src.qualityRank },
        { src ->
            val idx = providerPriority.indexOfFirst { it.equals(src.provider, ignoreCase = true) }
            if (idx >= 0) idx else Int.MAX_VALUE
        },
        { src -> src.id }
    )

    /**
     * Conflict-free precedence (CR-005):
     * 1. Exclude permanently incompatible and already-tried sources in current cycle.
     * 2. Partition into eligible (not in cooldown) vs. cooled (in 5-min cooldown).
     * 3. Configured preferred provider wins ONLY if compatible, available, and NOT in cooldown.
     * 4. Rank remaining eligible by lexicographic reliability -> quality -> providerPriority -> sourceId.
     * 5. Consider cooled candidates only after all eligible non-cooled candidates are exhausted.
     */
    fun selectBestSourceIndex(
        contentId: String,
        sources: List<StreamSource>,
        preferredProvider: String = _uiState.value.settings.preferredProvider,
        providerPriority: List<String> = _uiState.value.settings.providerPriority,
        excludedIds: Set<String> = emptySet(),
        nowMs: Long = clockMs()
    ): Int? {
        if (sources.isEmpty()) return null
        val candidates = sources.filter { src ->
            val rec = reliabilityByKey[contentId to src.id]
            (rec == null || !rec.permanentlyIncompatible) && src.id !in excludedIds
        }
        if (candidates.isEmpty()) return null

        val (eligible, cooled) = candidates.partition { src ->
            val rec = reliabilityByKey[contentId to src.id]
            rec == null || nowMs >= rec.cooldownUntilMs
        }

        val comparator = sourceComparator(contentId, providerPriority)

        // Step 3: Preferred provider wins only among eligible (non-cooled) candidates
        if (preferredProvider.isNotBlank()) {
            val preferredEligible = eligible.filter { it.provider.equals(preferredProvider, ignoreCase = true) }
            if (preferredEligible.isNotEmpty()) {
                val chosen = preferredEligible.sortedWith(comparator).first()
                return sources.indexOfFirst { it.id == chosen.id }.takeIf { it >= 0 }
            }
        }

        // Steps 4–6: Eligible non-cooled first, then cooled fallback
        val pool = if (eligible.isNotEmpty()) eligible else cooled
        val chosen = pool.sortedWith(comparator).first()
        return sources.indexOfFirst { it.id == chosen.id }.takeIf { it >= 0 }
    }

    /**
     * Records a genuine playback start (not mere prepare) for per-(contentId, sourceId) reliability.
     */
    fun recordPlaybackStarted(contentId: String, sourceId: String) {
        val key = contentId to sourceId
        val prev = reliabilityByKey[key] ?: SourceReliabilityRecord()
        reliabilityByKey[key] = prev.copy(
            successCount = prev.successCount + 1,
            cooldownUntilMs = 0L
        )
    }

    /**
     * Resets in-session cooldowns and cycle history when starting a new playback session.
     */
    fun resetInSessionCooldowns() {
        reliabilityByKey.keys.toList().forEach { key ->
            val rec = reliabilityByKey[key] ?: return@forEach
            if (!rec.permanentlyIncompatible) {
                reliabilityByKey[key] = rec.copy(cooldownUntilMs = 0L)
            }
        }
        triedSourceIdsInCycle.clear()
    }

    fun currentFailoverGeneration(): Long = failoverGeneration

    // --- Navigation (CR-002: Back stack is sole source of truth) ---

    fun selectRootTab(tab: ScreenRoute) {
        require(tab.isRootTab)
        _uiState.update { state ->
            val updatedStack = if (tab is ScreenRoute.Search) {
                listOf(state.lastRootTab.takeIf { it !is ScreenRoute.Search } ?: ScreenRoute.Home, ScreenRoute.Search)
            } else {
                listOf(tab)
            }
            state.copy(
                backStack = updatedStack,
                lastRootTab = if (tab !is ScreenRoute.Search) tab else state.lastRootTab,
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
        preferredSourceIndex: Int? = null,
        openSourcesTab: Boolean = false
    ) {
        _uiState.update { state ->
            if (state.currentRoute == route && !startFromBeginning && preferredSourceIndex == null && !openSourcesTab) {
                return@update state
            }
            val updatedStack = when {
                route is ScreenRoute.Home || route is ScreenRoute.Library -> listOf(route)
                route is ScreenRoute.Player && state.currentRoute is ScreenRoute.Player -> {
                    state.backStack.dropLast(1) + route
                }
                else -> state.backStack + route
            }

            val updatedPlayer = if (route is ScreenRoute.Player) {
                val item = state.itemById(route.itemId)
                // Fresh playback session resets tried cycle; manual override or deterministic auto-select
                triedSourceIdsInCycle.clear()
                failoverGeneration++
                val chosenIndex = preferredSourceIndex
                    ?: selectBestSourceIndex(
                        contentId = item.id,
                        sources = item.sources,
                        preferredProvider = state.settings.preferredProvider,
                        providerPriority = state.settings.providerPriority
                    )
                    ?: 0
                val chosenSource = item.sources.getOrNull(chosenIndex)
                if (chosenSource != null) {
                    triedSourceIdsInCycle.add(chosenSource.id)
                }
                state.player.copy(
                    isPlaying = true,
                    currentSeconds = if (startFromBeginning) 0 else state.player.currentSeconds,
                    activeSourceIndex = chosenIndex,
                    activeSourceId = chosenSource?.id,
                    activeTabIndex = if (openSourcesTab) 0 else state.player.activeTabIndex,
                    isLandscapeFullscreen = false,
                    isLocked = false,
                    showAudioSheet = false,
                    showMoreDrawer = false,
                    streamError = null,
                    sourcesExhausted = chosenSource == null
                )
            } else {
                state.player.copy(isLandscapeFullscreen = false, isLocked = false)
            }

            state.copy(
                backStack = updatedStack,
                lastRootTab = if (route is ScreenRoute.Home || route is ScreenRoute.Library) route else state.lastRootTab,
                dockCompacted = false,
                contextMenu = null,
                playerOriginBounds = if (route is ScreenRoute.Player) originBounds else null,
                player = updatedPlayer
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

    fun removeFromLibrary(itemId: String) {
        _uiState.update { state ->
            val target = state.items.firstOrNull { it.id == itemId } ?: return@update state
            val snapshot = UndoRemovalSnapshot(
                itemId = target.id,
                previousWatchlist = target.inWatchlist,
                previousProgress = target.progress
            )
            val updated = state.items.map { item ->
                if (item.id == itemId) item.copy(inWatchlist = false, progress = 0f)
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
                            progress = snap.previousProgress
                        )
                    } else item
                },
                pendingUndo = null,
                toastMessage = null
            )
        }
        persistLibraryAndTheme(_uiState.value)
    }

    // --- Context Menu & Conditional Cast Sheet (CR-007) ---

    fun openContextMenu(itemId: String, anchorBoundsInRoot: Rect, episodeIndex: Int? = null) {
        _uiState.update { it.copy(contextMenu = ContextMenuRequest(itemId, anchorBoundsInRoot, episodeIndex)) }
    }

    fun dismissContextMenu() {
        _uiState.update { it.copy(contextMenu = null) }
    }

    fun openCastSheet() {
        if (!_uiState.value.player.isCastAvailable) return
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

    /**
     * CR-005: Manual source selection bypasses cooldown and invalidates any in-flight automatic failover.
     */
    fun selectPlayerSource(index: Int) {
        failoverGeneration++
        _uiState.update { state ->
            val activeItem = (state.currentRoute as? ScreenRoute.Player)?.let { state.itemById(it.itemId) }
                ?: state.items.first()
            val sources = activeItem.sources
            val safeIdx = index.coerceIn(0, (sources.size - 1).coerceAtLeast(0))
            val chosen = sources.getOrNull(safeIdx)
            triedSourceIdsInCycle.clear()
            if (chosen != null) triedSourceIdsInCycle.add(chosen.id)
            state.copy(
                player = state.player.copy(
                    activeSourceIndex = safeIdx,
                    activeSourceId = chosen?.id,
                    streamError = null,
                    sourcesExhausted = false,
                    isPlaying = true
                ),
                toastMessage = "Switched to Source ${safeIdx + 1}/${sources.size}"
            )
        }
    }

    fun reportStreamError(reason: String, errorType: StreamErrorType = StreamErrorType.RECOVERABLE) {
        val state = _uiState.value
        val activeItem = (state.currentRoute as? ScreenRoute.Player)?.let { state.itemById(it.itemId) }
            ?: state.items.first()
        val failedSource = activeItem.sources.getOrNull(state.player.activeSourceIndex)
        if (failedSource != null) {
            val key = activeItem.id to failedSource.id
            val prev = reliabilityByKey[key] ?: SourceReliabilityRecord()
            reliabilityByKey[key] = when (errorType) {
                StreamErrorType.PERMANENT -> prev.copy(
                    failureCount = prev.failureCount + 1,
                    permanentlyIncompatible = true
                )
                StreamErrorType.RECOVERABLE -> prev.copy(
                    failureCount = prev.failureCount + 1,
                    cooldownUntilMs = clockMs() + COOLDOWN_MS
                )
            }
            triedSourceIdsInCycle.add(failedSource.id)
        }
        _uiState.update { it.copy(player = it.player.copy(streamError = reason)) }
    }

    /**
     * CR-005: Bounded failover — attempts each candidate at most once per cycle, respects manual
     * override generation, and restores playback position only when target is seekable within duration.
     */
    fun failoverToNextSource(
        expectedGeneration: Long = failoverGeneration,
        targetSeekable: Boolean = _uiState.value.player.seekable,
        targetDurationSeconds: Int = _uiState.value.player.totalSeconds
    ): Boolean {
        if (expectedGeneration != failoverGeneration) return false
        val state = _uiState.value
        val activeItem = (state.currentRoute as? ScreenRoute.Player)?.let { state.itemById(it.itemId) }
            ?: state.items.first()
        val currentSource = activeItem.sources.getOrNull(state.player.activeSourceIndex)
        if (currentSource != null) {
            triedSourceIdsInCycle.add(currentSource.id)
        }

        val nextIdx = selectBestSourceIndex(
            contentId = activeItem.id,
            sources = activeItem.sources,
            preferredProvider = state.settings.preferredProvider,
            providerPriority = state.settings.providerPriority,
            excludedIds = triedSourceIdsInCycle
        )

        if (nextIdx == null) {
            _uiState.update { s ->
                s.copy(
                    player = s.player.copy(
                        isPlaying = false,
                        sourcesExhausted = true,
                        streamError = s.player.streamError ?: "All sources exhausted"
                    )
                )
            }
            return false
        }

        val nextSource = activeItem.sources[nextIdx]
        triedSourceIdsInCycle.add(nextSource.id)
        val preservedPos = if (targetSeekable && state.player.currentSeconds in 0..targetDurationSeconds) {
            state.player.currentSeconds
        } else {
            0
        }

        _uiState.update { s ->
            s.copy(
                player = s.player.copy(
                    activeSourceIndex = nextIdx,
                    activeSourceId = nextSource.id,
                    currentSeconds = preservedPos,
                    totalSeconds = targetDurationSeconds,
                    seekable = targetSeekable,
                    streamError = null,
                    sourcesExhausted = false,
                    isPlaying = true
                ),
                toastMessage = "Switched to Source ${nextIdx + 1}/${activeItem.sources.size}"
            )
        }
        return true
    }

    fun retryCurrentSource() {
        _uiState.update {
            it.copy(
                player = it.player.copy(
                    streamError = null,
                    sourcesExhausted = false,
                    isPlaying = true
                )
            )
        }
    }

    fun updateDecoderStats(stats: String?) {
        _uiState.update { it.copy(player = it.player.copy(decoderStats = stats)) }
    }

    fun updateAvailableTracks(audioTracks: List<String>, subtitleTracks: List<String>) {
        _uiState.update {
            it.copy(
                player = it.player.copy(
                    availableAudioTracks = audioTracks,
                    availableSubtitleTracks = subtitleTracks
                )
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
        if (!_uiState.value.player.hasAlternateTracks) return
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
