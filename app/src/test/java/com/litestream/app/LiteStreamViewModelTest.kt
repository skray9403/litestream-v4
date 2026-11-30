package com.litestream.app

import androidx.compose.ui.geometry.Rect
import com.litestream.app.model.LibrarySegment
import com.litestream.app.model.LiteStreamCatalog
import com.litestream.app.model.ScreenRoute
import com.litestream.app.model.SettingsSubpage
import com.litestream.app.model.ThemeMode
import com.litestream.app.state.LiteStreamViewModel
import com.litestream.app.ui.components.RightCapsuleMode
import com.litestream.app.ui.components.dockSpecFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Stage 11 Slice 1 characterization & regression tests pinning frozen DESIGN_SPEC.md contracts.
 */
class LiteStreamViewModelTest {

    @Test
    fun dockSpec_alwaysSumsToZeroSum364dpAcrossAllRoutes() {
        val routes = listOf(
            ScreenRoute.Home,
            ScreenRoute.Library,
            ScreenRoute.Search,
            ScreenRoute.Detail("morning-show"),
            ScreenRoute.Player("morning-show", 0),
            ScreenRoute.SettingsHub,
            ScreenRoute.SettingsSub(SettingsSubpage.SOURCES)
        )
        routes.forEach { route ->
            val spec = dockSpecFor(route)
            val total = spec.leftW + spec.leftGap + spec.centerW + spec.rightGap + spec.rightW
            assertEquals("Zero-sum 364dp failed for $route", 364f, total, 0.01f)
        }
    }

    @Test
    fun playerDock_usesRoomyTwoCapsuleGeometryPerDec003() {
        val spec = dockSpecFor(ScreenRoute.Player("morning-show", 0))
        assertEquals(58f, spec.leftW, 0.01f)
        assertEquals(296f, spec.centerW, 0.01f)
        assertEquals(0f, spec.rightW, 0.01f)
        assertEquals(RightCapsuleMode.NONE, spec.rightMode)
        assertTrue(spec.cinema)
    }

    @Test
    fun settingsHubDock_hasNoRightMoreCapsulePerUx06() {
        val spec = dockSpecFor(ScreenRoute.SettingsHub)
        assertEquals(RightCapsuleMode.NONE, spec.rightMode)
        assertEquals(0f, spec.rightW, 0.01f)
    }

    @Test
    fun switchingEpisodeInPlayer_replacesTopRouteInsteadOfPushingPerUx11() {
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

    @Test
    fun openCastSheet_doesNotHijackNavigationPerUx10() {
        val vm = LiteStreamViewModel()
        vm.openCastSheet()
        assertEquals(ScreenRoute.Home, vm.uiState.value.currentRoute)
        assertTrue(vm.uiState.value.showCastSheet)

        vm.popBack()
        assertFalse(vm.uiState.value.showCastSheet)
        assertEquals(ScreenRoute.Home, vm.uiState.value.currentRoute)
    }

    @Test
    fun removeFromLibrary_andUndo_restoresItemStatePerUx09() {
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

    @Test
    fun everyFilterChipMatchesAtLeastOneCatalogItemPerUx07() {
        val nonAll = LiteStreamCatalog.filterChips.filterNot { it == "All" }
        nonAll.forEach { chip ->
            val matches = LiteStreamCatalog.initialItems.count { it.category.equals(chip, ignoreCase = true) }
            assertTrue("Filter chip '$chip' matched 0 items", matches > 0)
        }
    }

    @Test
    fun librarySegments_switchAndReflectEmptyStateAfterRemoval() {
        val vm = LiteStreamViewModel()
        vm.selectLibrarySegment(LibrarySegment.WATCHLIST)
        assertEquals(LibrarySegment.WATCHLIST, vm.uiState.value.librarySegment)

        val savedIds = vm.uiState.value.items.filter { it.inWatchlist }.map { it.id }
        savedIds.forEach { vm.removeFromLibrary(it) }
        assertTrue(vm.uiState.value.items.none { it.inWatchlist })

        vm.undoLastRemoval()
        assertEquals(1, vm.uiState.value.items.count { it.inWatchlist })
    }

    @Test
    fun detailSplitPlay_andEpisodeContextMenu_preserveDistinctTargetsPerUx09() {
        val vm = LiteStreamViewModel()
        vm.navigateTo(ScreenRoute.Player("morning-show", 0), startFromBeginning = true, preferredSourceIndex = 2)
        assertEquals(0, vm.uiState.value.player.currentSeconds)
        assertEquals(2, vm.uiState.value.player.activeSourceIndex)

        vm.openContextMenu("morning-show", Rect.Zero, episodeIndex = 3)
        assertEquals(3, vm.uiState.value.contextMenu?.episodeIndex)
    }

    @Test
    fun playerStreamError_failoverAdvancesSourceAndClearsErrorPerEc05() {
        val vm = LiteStreamViewModel()
        val initialIdx = vm.uiState.value.player.activeSourceIndex
        vm.reportStreamError("ERROR_CODE_IO_BAD_HTTP_STATUS")
        assertEquals("ERROR_CODE_IO_BAD_HTTP_STATUS", vm.uiState.value.player.streamError)

        vm.failoverToNextSource()
        assertEquals((initialIdx + 1) % LiteStreamCatalog.defaultSources.size, vm.uiState.value.player.activeSourceIndex)
        assertEquals(null, vm.uiState.value.player.streamError)

        vm.setInPictureInPictureMode(true)
        assertTrue(vm.uiState.value.player.isInPipMode)
    }

    @Test
    fun searchHistory_deduplicatesAndDirectCastConnectsWithoutOpeningSheet() {
        val vm = LiteStreamViewModel()
        vm.submitSearchQuery("Silo")
        vm.submitSearchQuery("Silo")
        assertEquals("Silo", vm.uiState.value.recentSearches.first())
        assertEquals(1, vm.uiState.value.recentSearches.count { it.equals("Silo", ignoreCase = true) })

        vm.selectCastDevice("oled")
        assertEquals("oled", vm.uiState.value.player.connectedCastDeviceId)
        assertFalse(vm.uiState.value.showCastSheet)
    }

    @Test
    fun settingsAndThemeMode_updateCleanlyWithoutHardcodedIdentity() {
        val vm = LiteStreamViewModel()
        assertEquals("Local Profile", vm.uiState.value.settings.profileName)
        vm.setThemeMode(ThemeMode.DARK)
        assertEquals(ThemeMode.DARK, vm.uiState.value.themeMode)
        vm.updateSettings { it.copy(torrServerUrl = "http://192.168.1.50:8090", dynamicColor = true) }
        assertEquals("http://192.168.1.50:8090", vm.uiState.value.settings.torrServerUrl)
        assertTrue(vm.uiState.value.settings.dynamicColor)
    }
}
