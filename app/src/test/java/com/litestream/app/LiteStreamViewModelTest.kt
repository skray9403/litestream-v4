package com.litestream.app

import androidx.compose.ui.geometry.Rect
import com.litestream.app.model.LibrarySegment
import com.litestream.app.model.LiteStreamCatalog
import com.litestream.app.model.ScreenRoute
import com.litestream.app.model.SettingsSubpage
import com.litestream.app.model.StreamErrorType
import com.litestream.app.model.StreamSource
import com.litestream.app.model.ThemeMode
import com.litestream.app.state.LiteStreamViewModel
import com.litestream.app.ui.components.DockMode
import com.litestream.app.ui.components.dockModeFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Characterization & CR-001 through CR-007 verification unit test suite.
 * Includes all 14 mandatory CR-005 deterministic source-selection & bounded failover tests.
 */
class LiteStreamViewModelTest {

    // --- CR-001 / CR-002: Derived DockMode & Navigation Ownership ---

    @Test
    fun dockMode_isStrictlyDerivedFromBackStackRoutePerCr002() {
        assertEquals(DockMode.RootNav(ScreenRoute.Home), dockModeFor(ScreenRoute.Home))
        assertEquals(DockMode.RootNav(ScreenRoute.Library), dockModeFor(ScreenRoute.Library))
        assertEquals(DockMode.Search, dockModeFor(ScreenRoute.Search))
        assertEquals(DockMode.DetailToolbar, dockModeFor(ScreenRoute.Detail("morning-show")))
        assertEquals(DockMode.PlayerTransport, dockModeFor(ScreenRoute.Player("morning-show", 0)))
        assertEquals(DockMode.SettingsToolbar, dockModeFor(ScreenRoute.SettingsHub))
        assertEquals(DockMode.SettingsToolbar, dockModeFor(ScreenRoute.SettingsSub(SettingsSubpage.SOURCES)))
        assertTrue(dockModeFor(ScreenRoute.Player("morning-show", 0)).isCinema)
        assertFalse(dockModeFor(ScreenRoute.Home).hasBackCapsule)
        assertTrue(dockModeFor(ScreenRoute.Detail("morning-show")).hasBackCapsule)
    }

    @Test
    fun switchingEpisodeInPlayer_replacesTopRouteInsteadOfPushing() {
        val vm = LiteStreamViewModel()
        vm.navigateTo(ScreenRoute.Detail("morning-show"))
        vm.navigateTo(ScreenRoute.Player("morning-show", 0))
        vm.navigateTo(ScreenRoute.Player("morning-show", 1))
        vm.navigateTo(ScreenRoute.Player("morning-show", 2))

        assertEquals(3, vm.uiState.value.backStack.size)
        assertEquals(ScreenRoute.Player("morning-show", 2), vm.uiState.value.currentRoute)

        vm.popBack()
        assertEquals(ScreenRoute.Detail("morning-show"), vm.uiState.value.currentRoute)
    }

    // --- CR-003 & CR-004: Content-Type Filters & Explicit v1 Route Graph ---

    @Test
    fun homeFilterChips_arePureContentTypesMatchingRealItemsPerCr003() {
        assertEquals(listOf("All", "Movies", "Series"), LiteStreamCatalog.filterChips)
        assertTrue(LiteStreamCatalog.initialItems.any { it.isMovie })
        assertTrue(LiteStreamCatalog.initialItems.any { !it.isMovie })
    }

    @Test
    fun v1RouteGraph_prunesDeferredP2LibraryAndSettingsPerCr004() {
        assertEquals(listOf(LibrarySegment.UP_NEXT, LibrarySegment.WATCHLIST), LibrarySegment.entries)
        assertEquals(8, SettingsSubpage.entries.size)
        val names = SettingsSubpage.entries.map { it.name }.toSet()
        assertFalse(names.contains("DOWNLOADS"))
        assertFalse(names.contains("TELEGRAM"))
        assertFalse(names.contains("WEBSITES"))
        assertFalse(names.contains("YOUTUBE"))
        assertFalse(names.contains("BATTERY"))
    }

    @Test
    fun removeFromLibrary_andUndo_restoresWatchlistAndProgress() {
        val vm = LiteStreamViewModel()
        vm.removeFromLibrary("morning-show")
        val removed = vm.uiState.value.itemById("morning-show")
        assertFalse(removed.inWatchlist)
        assertEquals(0f, removed.progress, 0.001f)

        vm.undoLastRemoval()
        val restored = vm.uiState.value.itemById("morning-show")
        assertTrue(restored.inWatchlist)
        assertTrue(restored.progress > 0f)
    }

    // --- CR-007: Cast Hiding & Conditional Audio/CC & Decoder Stats ---

    @Test
    fun castHiddenByDefault_andSingleTrackDisablesAudioSheetPerCr007() {
        val vm = LiteStreamViewModel()
        assertFalse(vm.uiState.value.player.isCastAvailable)
        vm.openCastSheet()
        assertFalse(vm.uiState.value.showCastSheet)

        vm.updateAvailableTracks(listOf("English"), listOf("Off"))
        assertFalse(vm.uiState.value.player.hasAlternateTracks)
        vm.openAudioSheet()
        assertFalse(vm.uiState.value.player.showAudioSheet)

        assertNull(vm.uiState.value.player.decoderStats)
        vm.updateDecoderStats("3840×2160 · HEVC · 24fps")
        assertEquals("3840×2160 · HEVC · 24fps", vm.uiState.value.player.decoderStats)
    }

    // --- CR-005: 14 Mandatory Deterministic Source-Selection & Failover Tests ---

    private val testSources = listOf(
        StreamSource("src-b", "B 1080p", "ProvB", "1080p", "HEVC", "2 GB", "DD5.1", "https://example.invalid/b.m3u8"),
        StreamSource("src-a", "A 1080p", "ProvA", "1080p", "HEVC", "2 GB", "DD5.1", "https://example.invalid/a.m3u8"),
        StreamSource("src-c", "C 2160p", "ProvC", "2160p", "HEVC", "4 GB", "Atmos", "https://example.invalid/c.m3u8")
    )

    @Test
    fun cr005_01_preferredSourceAvailableCompatibleNotCooledSelectedFirst() {
        val vm = LiteStreamViewModel(clockMs = { 10_000L })
        val idx = vm.selectBestSourceIndex("show-1", testSources, preferredProvider = "ProvB", providerPriority = listOf("ProvC", "ProvA", "ProvB"))
        assertEquals(0, idx)
    }

    @Test
    fun cr005_02_preferredSourceIncompatibleFallsThroughToNextEligible() {
        var now = 10_000L
        val vm = LiteStreamViewModel(clockMs = { now })
        vm.updateSettings { it.copy(preferredProvider = "Local NAS") }
        vm.navigateTo(ScreenRoute.Player("morning-show", 0))
        // Local NAS is index 4 (s5)
        assertEquals("s5", vm.uiState.value.player.activeSourceId)
        vm.reportStreamError("DECODING_FORMAT_UNSUPPORTED", StreamErrorType.PERMANENT)
        val next = vm.selectBestSourceIndex("morning-show", LiteStreamCatalog.defaultSources, preferredProvider = "Local NAS")
        assertNotEquals(4, next)
    }

    @Test
    fun cr005_03_preferredSourceInCooldownIsSkippedForEligibleNonCooled() {
        var now = 10_000L
        val vm = LiteStreamViewModel(clockMs = { now })
        vm.updateSettings { it.copy(preferredProvider = "Local NAS") }
        vm.navigateTo(ScreenRoute.Player("morning-show", 0))
        assertEquals("s5", vm.uiState.value.player.activeSourceId)
        // Recoverable failure puts s5 in 5-min cooldown
        vm.reportStreamError("IO_NETWORK_TIMEOUT", StreamErrorType.RECOVERABLE)
        val next = vm.selectBestSourceIndex("morning-show", LiteStreamCatalog.defaultSources, preferredProvider = "Local NAS", nowMs = now + 1_000L)
        assertNotEquals(4, next)
    }

    @Test
    fun cr005_04_lexicographicReliabilityComparatorRanksTiersDeterministically() {
        val now = 1_000_000L
        val vm = LiteStreamViewModel(clockMs = { now })
        // s1 (1080p) proven clean (Tier 0) beats s3 (2160p) untried (Tier 1)
        vm.recordPlaybackStarted("morning-show", "s1")
        val idx = vm.selectBestSourceIndex("morning-show", LiteStreamCatalog.defaultSources, preferredProvider = "", nowMs = now)
        assertEquals(0, idx)
    }

    @Test
    fun cr005_05_qualityRankingSelectsHigherResolutionAmongEqualReliability() {
        val vm = LiteStreamViewModel(clockMs = { 10_000L })
        val idx = vm.selectBestSourceIndex("show-1", testSources, preferredProvider = "", providerPriority = listOf("ProvA", "ProvB", "ProvC"))
        // src-c is 2160p (qualityRank 4) vs 1080p (qualityRank 3)
        assertEquals(2, idx)
    }

    @Test
    fun cr005_06_providerPriorityThenStableSourceIdBreaksQualityTies() {
        val tied = listOf(
            StreamSource("id-z", "Z", "Prov2", "1080p", "HEVC", "2 GB", "AAC", "https://example.invalid/z.m3u8"),
            StreamSource("id-b", "B", "Prov1", "1080p", "HEVC", "2 GB", "AAC", "https://example.invalid/b.m3u8"),
            StreamSource("id-a", "A", "Prov1", "1080p", "HEVC", "2 GB", "AAC", "https://example.invalid/a.m3u8")
        )
        val vm = LiteStreamViewModel(clockMs = { 10_000L })
        val idx = vm.selectBestSourceIndex("show-1", tied, preferredProvider = "", providerPriority = listOf("Prov1", "Prov2"))
        // Prov1 beats Prov2, and id-a beats id-b stably
        assertEquals(2, idx)
    }

    @Test
    fun cr005_07_previouslySuccessfulSourceFailsAndTriggersFailover() {
        val vm = LiteStreamViewModel(clockMs = { 10_000L })
        vm.recordPlaybackStarted("morning-show", "s1")
        vm.navigateTo(ScreenRoute.Player("morning-show", 0))
        assertEquals("s1", vm.uiState.value.player.activeSourceId)
        vm.reportStreamError("IO_BAD_HTTP_STATUS", StreamErrorType.RECOVERABLE)
        val switched = vm.failoverToNextSource()
        assertTrue(switched)
        assertNotEquals("s1", vm.uiState.value.player.activeSourceId)
    }

    @Test
    fun cr005_08_recoverableErrorTriggersOneBoundedFailoverAndAppliesCooldown() {
        val now = 20_000L
        val vm = LiteStreamViewModel(clockMs = { now })
        vm.navigateTo(ScreenRoute.Player("morning-show", 0))
        val firstId = vm.uiState.value.player.activeSourceId
        vm.reportStreamError("IO_TIMEOUT", StreamErrorType.RECOVERABLE)
        assertTrue(vm.failoverToNextSource())
        assertNotEquals(firstId, vm.uiState.value.player.activeSourceId)
        assertNull(vm.uiState.value.player.streamError)
    }

    @Test
    fun cr005_09_permanentErrorMarksIncompatibleAndPreventsBlindRetry() {
        var now = 20_000L
        val vm = LiteStreamViewModel(clockMs = { now })
        vm.navigateTo(ScreenRoute.Player("morning-show", 0))
        val firstId = vm.uiState.value.player.activeSourceId!!
        vm.reportStreamError("DECODING_FORMAT_UNSUPPORTED", StreamErrorType.PERMANENT)
        // Even after 10 minutes (> cooldown), permanently incompatible source is never selected
        now += 10 * 60 * 1000L
        val next = vm.selectBestSourceIndex("morning-show", LiteStreamCatalog.defaultSources, nowMs = now)
        assertNotEquals(firstId, LiteStreamCatalog.defaultSources[next!!].id)
    }

    @Test
    fun cr005_10_everyCandidateAttemptedAtMostOncePerFailoverCycle() {
        val vm = LiteStreamViewModel(clockMs = { 10_000L })
        vm.navigateTo(ScreenRoute.Player("morning-show", 0))
        val seen = mutableSetOf(vm.uiState.value.player.activeSourceId!!)
        val total = LiteStreamCatalog.defaultSources.size
        repeat(total - 1) {
            vm.reportStreamError("IO_TIMEOUT", StreamErrorType.RECOVERABLE)
            assertTrue(vm.failoverToNextSource())
            val cur = vm.uiState.value.player.activeSourceId!!
            assertTrue("Duplicate source attempted in same cycle: $cur", seen.add(cur))
        }
        assertEquals(total, seen.size)
    }

    @Test
    fun cr005_11_allCandidatesFailExitsCleanlyWithExhaustedState() {
        val vm = LiteStreamViewModel(clockMs = { 10_000L })
        vm.navigateTo(ScreenRoute.Player("morning-show", 0))
        repeat(LiteStreamCatalog.defaultSources.size - 1) {
            vm.reportStreamError("IO_TIMEOUT", StreamErrorType.RECOVERABLE)
            assertTrue(vm.failoverToNextSource())
        }
        vm.reportStreamError("IO_TIMEOUT", StreamErrorType.RECOVERABLE)
        assertFalse(vm.failoverToNextSource())
        assertTrue(vm.uiState.value.player.sourcesExhausted)
        assertFalse(vm.uiState.value.player.isPlaying)
    }

    @Test
    fun cr005_12_manualOverrideBypassesCooldownAndInvalidatesInFlightFailover() {
        val vm = LiteStreamViewModel(clockMs = { 10_000L })
        vm.navigateTo(ScreenRoute.Player("morning-show", 0))
        val staleGen = vm.currentFailoverGeneration()
        vm.reportStreamError("IO_TIMEOUT", StreamErrorType.RECOVERABLE)
        // User manually picks source index 0
        vm.selectPlayerSource(0)
        assertEquals(0, vm.uiState.value.player.activeSourceIndex)
        // Stale in-flight failover with old generation is ignored
        assertFalse(vm.failoverToNextSource(expectedGeneration = staleGen))
        assertEquals(0, vm.uiState.value.player.activeSourceIndex)
    }

    @Test
    fun cr005_13_playbackPositionRestoredOnlyOnSeekableTargetWithinDuration() {
        val vm = LiteStreamViewModel(clockMs = { 10_000L })
        vm.navigateTo(ScreenRoute.Player("morning-show", 0))
        vm.seekTo(1200)
        vm.reportStreamError("IO_TIMEOUT", StreamErrorType.RECOVERABLE)
        assertTrue(vm.failoverToNextSource(targetSeekable = true, targetDurationSeconds = 3250))
        assertEquals(1200, vm.uiState.value.player.currentSeconds)

        // Non-seekable live stream resets position to 0 instead of blind seek
        vm.reportStreamError("IO_TIMEOUT", StreamErrorType.RECOVERABLE)
        assertTrue(vm.failoverToNextSource(targetSeekable = false, targetDurationSeconds = 3250))
        assertEquals(0, vm.uiState.value.player.currentSeconds)
    }

    @Test
    fun cr005_14_cooldownExpiresAfterFiveMinutesAndSourceBecomesEligibleAgain() {
        var now = 10_000L
        val vm = LiteStreamViewModel(clockMs = { now })
        vm.updateSettings { it.copy(preferredProvider = "Local NAS") }
        vm.navigateTo(ScreenRoute.Player("morning-show", 0))
        assertEquals("s5", vm.uiState.value.player.activeSourceId)
        vm.reportStreamError("IO_TIMEOUT", StreamErrorType.RECOVERABLE)

        // Still in cooldown at +4 min -> skipped
        now += 4 * 60 * 1000L
        assertNotEquals(4, vm.selectBestSourceIndex("morning-show", LiteStreamCatalog.defaultSources, preferredProvider = "Local NAS", nowMs = now))

        // Cooldown expired at +5 min + 1 ms -> eligible again
        now += 60 * 1000L + 1L
        assertEquals(4, vm.selectBestSourceIndex("morning-show", LiteStreamCatalog.defaultSources, preferredProvider = "Local NAS", nowMs = now))
    }

    @Test
    fun settingsAndThemeMode_updateCleanly() {
        val vm = LiteStreamViewModel()
        assertEquals("Local Profile", vm.uiState.value.settings.profileName)
        vm.setThemeMode(ThemeMode.DARK)
        assertEquals(ThemeMode.DARK, vm.uiState.value.themeMode)
        vm.updateSettings { it.copy(torrServerUrl = "http://192.168.1.50:8090", dynamicColor = true) }
        assertEquals("http://192.168.1.50:8090", vm.uiState.value.settings.torrServerUrl)
        assertTrue(vm.uiState.value.settings.dynamicColor)
    }
}
