package com.litestream.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.HighQuality
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.litestream.app.model.AppSettingsState
import com.litestream.app.model.SettingsSubpage
import com.litestream.app.ui.components.PixelChipGroupRow
import com.litestream.app.ui.components.PixelGroupedColumn
import com.litestream.app.ui.components.PixelSectionLabel
import com.litestream.app.ui.components.PixelSettingNavRow
import com.litestream.app.ui.components.PixelSwitchRow
import com.litestream.app.ui.components.TopFeatherScrim
import com.litestream.app.ui.theme.LocalLiteStreamColors

private data class HubRowSpec(
    val page: SettingsSubpage,
    val icon: ImageVector,
    val tint: Color,
    val bg: Color,
    val badge: String? = null
)

/**
 * Settings & Sources Hub — Pixel Android 16 grouped white pill-rows with 2dp gaps,
 * 18dp outer corners, 4dp inner corners, and 30dp pastel circular icons.
 */
@Composable
fun SettingsHubScreen(
    settings: AppSettingsState,
    isDarkTheme: Boolean,
    onToggleDarkTheme: () -> Unit,
    onOpenSubpage: (SettingsSubpage) -> Unit
) {
    val ext = LocalLiteStreamColors.current
    var searchQuery by remember { mutableStateOf("") }
    val q = searchQuery.trim()

    val sourcesGroup = listOf(
        HubRowSpec(SettingsSubpage.SOURCES, Icons.Outlined.Bolt, Color(0xFFB45309), Color(0xFFFEF3C7), "2 repos"),
        HubRowSpec(SettingsSubpage.TELEGRAM, Icons.Outlined.Send, Color(0xFF0369A1), Color(0xFFE0F2FE)),
        HubRowSpec(SettingsSubpage.WEBSITES, Icons.Outlined.Language, Color(0xFF0F766E), Color(0xFFCCFBF1)),
        HubRowSpec(SettingsSubpage.TRACKING, Icons.Outlined.Sync, Color(0xFF4338CA), Color(0xFFE0E7FF), settings.trackingStyle),
        HubRowSpec(SettingsSubpage.YOUTUBE, Icons.Outlined.SmartDisplay, Color(0xFFB91C1C), Color(0xFFFEE2E2), if (settings.youtubeSignedIn) "On" else "Off")
    )

    val playbackGroup = listOf(
        HubRowSpec(SettingsSubpage.VIDEO_PLAYER, Icons.Outlined.PlayCircle, Color(0xFF1D4ED8), Color(0xFFDBEAFE)),
        HubRowSpec(SettingsSubpage.VIDEO_QUALITY, Icons.Outlined.HighQuality, Color(0xFF7E22CE), Color(0xFFF3E8FF), settings.preferredWifiQuality),
        HubRowSpec(SettingsSubpage.SUBTITLES, Icons.Outlined.ClosedCaption, Color(0xFF047857), Color(0xFFD1FAE5)),
        HubRowSpec(SettingsSubpage.DOWNLOADS, Icons.Outlined.Download, Color(0xFF0369A1), Color(0xFFE0F2FE), settings.downloadWith)
    )

    val systemGroup = listOf(
        HubRowSpec(SettingsSubpage.NOTIFICATIONS, Icons.Outlined.Notifications, Color(0xFFBE185D), Color(0xFFFCE7F3)),
        HubRowSpec(SettingsSubpage.NETWORK, Icons.Outlined.Wifi, Color(0xFF0F766E), Color(0xFFCCFBF1), settings.dohProvider),
        HubRowSpec(SettingsSubpage.BATTERY, Icons.Outlined.BatteryChargingFull, Color(0xFF15803D), Color(0xFFDCFCE7)),
        HubRowSpec(SettingsSubpage.PRIVACY, Icons.Outlined.Security, Color(0xFF475569), Color(0xFFE2E8F0))
    )

    Box(modifier = Modifier.fillMaxSize().background(ext.settingsCanvas)) {
        LazyColumn(
            contentPadding = PaddingValues(top = 10.dp, bottom = 104.dp),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Compact Profile Card
            item(key = "profile") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(42.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("SR", color = MaterialTheme.colorScheme.onPrimaryContainer, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Sumit Ray", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("LiteStream · Pixel 8a", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Live Pixel Android 16 Search Settings Pill
            item(key = "settings_search") {
                Surface(
                    shape = CircleShape,
                    color = ext.settingsRowSurface,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .height(44.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                            cursorBrush = SolidColor(ext.accent),
                            decorationBox = { inner ->
                                if (searchQuery.isEmpty()) Text("Search settings", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                inner()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Appearance quick toggle
            item(key = "appearance") {
                PixelGroupedColumn(itemCount = 1) { _, shape ->
                    PixelSwitchRow(
                        title = "Dark theme",
                        subtitle = "Match Pixel system dark surface",
                        checked = isDarkTheme,
                        shape = shape,
                        onCheckedChange = { onToggleDarkTheme() }
                    )
                }
            }

            // Group 1: Sources & Integrations
            item(key = "grp_sources") {
                PixelSectionLabel("SOURCES & INTEGRATIONS")
                val filteredSources = sourcesGroup.filter { q.isEmpty() || it.page.title.contains(q, true) || it.page.subtitle.contains(q, true) }
                PixelGroupedColumn(itemCount = filteredSources.size) { idx, shape ->
                    val row = filteredSources[idx]
                    PixelSettingNavRow(
                        title = row.page.title,
                        subtitle = row.page.subtitle,
                        icon = row.icon,
                        iconTint = row.tint,
                        iconBg = row.bg,
                        badgeText = row.badge,
                        shape = shape,
                        onClick = { onOpenSubpage(row.page) }
                    )
                }
            }

            // Group 2: Video & Downloads
            item(key = "grp_video") {
                PixelSectionLabel("VIDEO & DOWNLOADS")
                val filteredPlayback = playbackGroup.filter { q.isEmpty() || it.page.title.contains(q, true) || it.page.subtitle.contains(q, true) }
                PixelGroupedColumn(itemCount = filteredPlayback.size) { idx, shape ->
                    val row = filteredPlayback[idx]
                    PixelSettingNavRow(
                        title = row.page.title,
                        subtitle = row.page.subtitle,
                        icon = row.icon,
                        iconTint = row.tint,
                        iconBg = row.bg,
                        badgeText = row.badge,
                        shape = shape,
                        onClick = { onOpenSubpage(row.page) }
                    )
                }
            }

            // Group 3: System & Privacy
            item(key = "grp_system") {
                PixelSectionLabel("SYSTEM & PRIVACY")
                val filteredSystem = systemGroup.filter { q.isEmpty() || it.page.title.contains(q, true) || it.page.subtitle.contains(q, true) }
                PixelGroupedColumn(itemCount = filteredSystem.size) { idx, shape ->
                    val row = filteredSystem[idx]
                    PixelSettingNavRow(
                        title = row.page.title,
                        subtitle = row.page.subtitle,
                        icon = row.icon,
                        iconTint = row.tint,
                        iconBg = row.bg,
                        badgeText = row.badge,
                        shape = shape,
                        onClick = { onOpenSubpage(row.page) }
                    )
                }
            }
        }
        TopFeatherScrim(color = ext.settingsCanvas, modifier = Modifier.align(Alignment.TopCenter))
    }
}

/**
 * Complete implementation of all 13 Yumeiro Settings Sub-Pages styled in native Pixel Android 16 grouped rows.
 */
@Composable
fun SettingsSubpageScreen(
    page: SettingsSubpage,
    settings: AppSettingsState,
    onUpdateSettings: ((AppSettingsState) -> AppSettingsState) -> Unit,
    onActionToast: (String) -> Unit
) {
    val ext = LocalLiteStreamColors.current

    Box(modifier = Modifier.fillMaxSize().background(ext.settingsCanvas)) {
        LazyColumn(
            contentPadding = PaddingValues(top = 12.dp, bottom = 104.dp),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            item(key = "sub_header") {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    Text(page.title, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(page.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(6.dp))
            }

            item(key = "sub_body") {
                when (page) {
                    SettingsSubpage.SOURCES -> {
                        PixelSectionLabel("EXTENSIONS & REPOSITORIES")
                        PixelGroupedColumn(itemCount = 4) { i, shape ->
                            when (i) {
                                0 -> PixelSwitchRow("Stremio add-ons", "Torrentio, MediaFusion & direct CDN providers", settings.stremioAddonEnabled, shape) { v -> onUpdateSettings { it.copy(stremioAddonEnabled = v) } }
                                1 -> PixelSwitchRow("Aniyomi / Mihon repos", "2 active extension repositories synced", settings.aniyomiRepoEnabled, shape) { v -> onUpdateSettings { it.copy(aniyomiRepoEnabled = v) } }
                                2 -> PixelSwitchRow("Jellyfin / Home server", "Local NAS 4K Remux discovery on LAN", settings.jellyfinServerEnabled, shape) { v -> onUpdateSettings { it.copy(jellyfinServerEnabled = v) } }
                                else -> PixelSwitchRow("Auto-update extensions", "Check for source patches on Wi-Fi", settings.autoUpdateExtensions, shape) { v -> onUpdateSettings { it.copy(autoUpdateExtensions = v) } }
                            }
                        }
                    }

                    SettingsSubpage.TELEGRAM -> {
                        PixelSectionLabel("TELEGRAM STREAMING")
                        PixelGroupedColumn(itemCount = 3) { i, shape ->
                            when (i) {
                                0 -> PixelSwitchRow("Link Telegram account", if (settings.telegramSignedIn) "Connected to private chats" else "Sign in to stream private channels", settings.telegramSignedIn, shape) { v -> onUpdateSettings { it.copy(telegramSignedIn = v) } }
                                1 -> PixelSwitchRow("Stream buffer cache", "Cache active chunks for smoother seeking", settings.telegramStreamCache, shape) { v -> onUpdateSettings { it.copy(telegramStreamCache = v) } }
                                else -> PixelChipGroupRow("Parallel download chunks", "Higher values speed up 4K Telegram streams", listOf("2", "4", "8"), settings.telegramParallelChunks, shape) { v -> onUpdateSettings { it.copy(telegramParallelChunks = v) } }
                            }
                        }
                    }

                    SettingsSubpage.WEBSITES -> {
                        PixelSectionLabel("BUILT-IN WEB EXTRACTOR")
                        PixelGroupedColumn(itemCount = 3) { i, shape ->
                            when (i) {
                                0 -> PixelSwitchRow("Ad-blocker", "Strip video ads and tracker scripts automatically", settings.webAdBlocker, shape) { v -> onUpdateSettings { it.copy(webAdBlocker = v) } }
                                1 -> PixelSwitchRow("Block pop-ups & redirects", "Prevent malicious tabs when tapping Play", settings.webBlockPopups, shape) { v -> onUpdateSettings { it.copy(webBlockPopups = v) } }
                                else -> PixelSwitchRow("Desktop user-agent", "Request desktop stream players when mobile fails", settings.webDesktopUserAgent, shape) { v -> onUpdateSettings { it.copy(webDesktopUserAgent = v) } }
                            }
                        }
                    }

                    SettingsSubpage.VIDEO_PLAYER -> {
                        PixelSectionLabel("PLAYBACK & GESTURES")
                        PixelGroupedColumn(itemCount = 5) { i, shape ->
                            when (i) {
                                0 -> PixelChipGroupRow("Double-tap seek", "Jump backward or forward", listOf("5s", "10s", "15s", "30s"), settings.doubleTapSeekSec, shape) { v -> onUpdateSettings { it.copy(doubleTapSeekSec = v) } }
                                1 -> PixelSwitchRow("Swipe brightness & volume", "Left edge brightness, right edge volume", settings.swipeBrightnessVolume, shape) { v -> onUpdateSettings { it.copy(swipeBrightnessVolume = v) } }
                                2 -> PixelSwitchRow("Hardware decoding (HW+)", "Use Tensor G3 MediaCodec for 4K HDR10+", settings.hardwareDecoding, shape) { v -> onUpdateSettings { it.copy(hardwareDecoding = v) } }
                                3 -> PixelSwitchRow("Auto Picture-in-Picture", "Shrink to PiP when swiping home", settings.autoPipOnHome, shape) { v -> onUpdateSettings { it.copy(autoPipOnHome = v) } }
                                else -> PixelSwitchRow("Remember playback speed", "Keep last selected speed across episodes", settings.rememberPlaybackSpeed, shape) { v -> onUpdateSettings { it.copy(rememberPlaybackSpeed = v) } }
                            }
                        }
                    }

                    SettingsSubpage.VIDEO_QUALITY -> {
                        PixelSectionLabel("STREAM QUALITY & TORRSERVER")
                        PixelGroupedColumn(itemCount = 4) { i, shape ->
                            when (i) {
                                0 -> PixelChipGroupRow("Preferred quality on Wi-Fi", "Automatically pick highest matching stream", listOf("Best", "2160p", "1080p", "720p"), settings.preferredWifiQuality, shape) { v -> onUpdateSettings { it.copy(preferredWifiQuality = v) } }
                                1 -> PixelChipGroupRow("Preferred quality on mobile data", "Save cellular bandwidth", listOf("1080p", "720p", "480p", "360p"), settings.preferredMobileQuality, shape) { v -> onUpdateSettings { it.copy(preferredMobileQuality = v) } }
                                2 -> PixelSwitchRow("Prefer HEVC / AV1 codecs", "Better quality at lower bitrates on Pixel 8a", settings.preferHevcAv1, shape) { v -> onUpdateSettings { it.copy(preferHevcAv1 = v) } }
                                else -> PixelSwitchRow("TorrServer local engine", "Endpoint: ${settings.torrServerUrl}", settings.torrServerEnabled, shape) { v -> onUpdateSettings { it.copy(torrServerEnabled = v) } }
                            }
                        }
                    }

                    SettingsSubpage.SUBTITLES -> {
                        PixelSectionLabel("SUBTITLES & SKIP INTROS")
                        PixelGroupedColumn(itemCount = 4) { i, shape ->
                            when (i) {
                                0 -> PixelChipGroupRow("Preferred subtitle language", "Auto-load matching track when available", listOf("English", "Hindi", "Japanese", "Off"), settings.defaultSubtitleLang, shape) { v -> onUpdateSettings { it.copy(defaultSubtitleLang = v) } }
                                1 -> PixelChipGroupRow("Subtitle text scale", "Applied in Portrait and 20:9 Landscape", listOf("Small", "Medium", "Large"), settings.subtitleFontSize, shape) { v -> onUpdateSettings { it.copy(subtitleFontSize = v) } }
                                2 -> PixelSwitchRow("Auto-skip intros", "Skip opening credits via IntroDB / AniSkip", settings.autoSkipIntro, shape) { v -> onUpdateSettings { it.copy(autoSkipIntro = v) } }
                                else -> PixelSwitchRow("Auto-skip outros", "Jump straight to next episode countdown", settings.autoSkipOutro, shape) { v -> onUpdateSettings { it.copy(autoSkipOutro = v) } }
                            }
                        }
                    }

                    SettingsSubpage.DOWNLOADS -> {
                        PixelSectionLabel("DOWNLOADS & LIBRARY")
                        PixelGroupedColumn(itemCount = 8) { i, shape ->
                            when (i) {
                                0 -> PixelSwitchRow("Ask before each download", "Shows where it's saved and lets you pick Permanent or Offline", settings.askBeforeDownload, shape) { v -> onUpdateSettings { it.copy(askBeforeDownload = v) } }
                                1 -> PixelChipGroupRow("Download with", "Send single videos to another app. Whole seasons always use built-in.", listOf("Built-in", "ADM", "Ask each time"), settings.downloadWith, shape) { v -> onUpdateSettings { it.copy(downloadWith = v) } }
                                2 -> PixelChipGroupRow("Auto-delete watched downloads", "Offline copies are removed after finishing. Permanent ones stay.", listOf("Never", "1 day", "3 days", "7 days", "14 days", "30 days"), settings.autoDeleteWatched, shape) { v -> onUpdateSettings { it.copy(autoDeleteWatched = v) } }
                                3 -> PixelSwitchRow("Permanent by default", "New episode downloads skip the auto-delete timer", settings.permanentByDefault, shape) { v -> onUpdateSettings { it.copy(permanentByDefault = v) } }
                                4 -> PixelChipGroupRow("Episode quality", "Highest quality to save offline", listOf("Best", "1080p", "720p", "480p", "360p"), settings.downloadEpisodeQuality, shape) { v -> onUpdateSettings { it.copy(downloadEpisodeQuality = v) } }
                                5 -> PixelChipGroupRow("Downloads at once", "Never more than one per extension, so sites don't block you", listOf("1", "2", "3"), settings.concurrentDownloads, shape) { v -> onUpdateSettings { it.copy(concurrentDownloads = v) } }
                                6 -> PixelSwitchRow("Save YouTube & link downloads to phone", "Visible in Movies/LiteStream and gallery", settings.saveYtToPhoneGallery, shape) { v -> onUpdateSettings { it.copy(saveYtToPhoneGallery = v) } }
                                else -> PixelSwitchRow("Hide the Private entry", "Hide the lock icon at the top of Downloads", settings.hidePrivateEntry, shape) { v -> onUpdateSettings { it.copy(hidePrivateEntry = v) } }
                            }
                        }
                    }

                    SettingsSubpage.TRACKING -> {
                        PixelSectionLabel("WATCH HISTORY SYNC")
                        PixelGroupedColumn(itemCount = 5) { i, shape ->
                            when (i) {
                                0 -> PixelChipGroupRow("Tracker layout style", "Classic list or compact grid sync badges", listOf("Classic", "Compact"), settings.trackingStyle, shape) { v -> onUpdateSettings { it.copy(trackingStyle = v) } }
                                1 -> PixelSwitchRow("Trakt.tv", "Sync movies & TV progress automatically", settings.traktConnected, shape) { v -> onUpdateSettings { it.copy(traktConnected = v) } }
                                2 -> PixelSwitchRow("AniList", "Sync anime episodes & scores", settings.aniListConnected, shape) { v -> onUpdateSettings { it.copy(aniListConnected = v) } }
                                3 -> PixelSwitchRow("MyAnimeList", "Connect MAL account", settings.malConnected, shape) { v -> onUpdateSettings { it.copy(malConnected = v) } }
                                else -> PixelSwitchRow("Auto-scrobble at 80%", "Mark watched when 80% of runtime completes", settings.autoScrobbleAt80, shape) { v -> onUpdateSettings { it.copy(autoScrobbleAt80 = v) } }
                            }
                        }
                    }

                    SettingsSubpage.YOUTUBE -> {
                        PixelSectionLabel("YOUTUBE INTEGRATION")
                        PixelGroupedColumn(itemCount = 3) { i, shape ->
                            when (i) {
                                0 -> PixelSwitchRow("Google sign-in", if (settings.youtubeSignedIn) "Signed in for subscriptions & playlists" else "Anonymous playback enabled", settings.youtubeSignedIn, shape) { v -> onUpdateSettings { it.copy(youtubeSignedIn = v) } }
                                1 -> PixelSwitchRow("SponsorBlock", "Skip sponsor segments and self-promotions", settings.youtubeSponsorBlock, shape) { v -> onUpdateSettings { it.copy(youtubeSponsorBlock = v) } }
                                else -> PixelSwitchRow("Return YouTube Dislikes", "Show community dislike counts", settings.youtubeReturnDislikes, shape) { v -> onUpdateSettings { it.copy(youtubeReturnDislikes = v) } }
                            }
                        }
                    }

                    SettingsSubpage.NOTIFICATIONS -> {
                        PixelSectionLabel("ALERT CHANNELS")
                        PixelGroupedColumn(itemCount = 3) { i, shape ->
                            when (i) {
                                0 -> PixelSwitchRow("New episodes", "Notify when tracked shows air new episodes", settings.notifyNewEpisodes, shape) { v -> onUpdateSettings { it.copy(notifyNewEpisodes = v) } }
                                1 -> PixelSwitchRow("Download progress", "Persistent progress and completion alerts", settings.notifyDownloads, shape) { v -> onUpdateSettings { it.copy(notifyDownloads = v) } }
                                else -> PixelSwitchRow("Extension & app updates", "Notify when new builds are available", settings.notifyAppUpdates, shape) { v -> onUpdateSettings { it.copy(notifyAppUpdates = v) } }
                            }
                        }
                    }

                    SettingsSubpage.NETWORK -> {
                        PixelSectionLabel("DNS & PROXY")
                        PixelGroupedColumn(itemCount = 3) { i, shape ->
                            when (i) {
                                0 -> PixelChipGroupRow("DNS over HTTPS (DoH)", "Bypass ISP blocks on extension domains", listOf("Off", "Cloudflare", "Quad9", "AdGuard"), settings.dohProvider, shape) { v -> onUpdateSettings { it.copy(dohProvider = v) } }
                                1 -> PixelSwitchRow("SOCKS5 / HTTP Proxy", "Route extension requests through custom proxy", settings.proxyEnabled, shape) { v -> onUpdateSettings { it.copy(proxyEnabled = v) } }
                                else -> PixelSwitchRow("Force IPv4", "Avoid stalled IPv6 handshakes on mobile networks", settings.forceIpv4, shape) { v -> onUpdateSettings { it.copy(forceIpv4 = v) } }
                            }
                        }
                    }

                    SettingsSubpage.BATTERY -> {
                        PixelSectionLabel("BACKGROUND EXECUTION")
                        PixelGroupedColumn(itemCount = 2) { i, shape ->
                            when (i) {
                                0 -> PixelSwitchRow("Unrestricted battery usage", "Prevent Android Doze from killing active downloads", settings.batteryUnrestricted, shape) { v -> onUpdateSettings { it.copy(batteryUnrestricted = v) } }
                                else -> PixelSwitchRow("Wi-Fi only background sync", "Defer library & extension updates until on Wi-Fi", settings.wifiOnlyBackgroundSync, shape) { v -> onUpdateSettings { it.copy(wifiOnlyBackgroundSync = v) } }
                            }
                        }
                    }

                    SettingsSubpage.PRIVACY -> {
                        PixelSectionLabel("INCOGNITO & APP LOCK")
                        PixelGroupedColumn(itemCount = 3) { i, shape ->
                            when (i) {
                                0 -> PixelSwitchRow("Incognito mode", "Pause watch history, Continue Watching & tracker updates", settings.incognitoMode, shape) { v -> onUpdateSettings { it.copy(incognitoMode = v) } }
                                1 -> PixelSwitchRow("Lock LiteStream", "Require fingerprint, face, or device screen lock", settings.appLockBiometric, shape) { v -> onUpdateSettings { it.copy(appLockBiometric = v) } }
                                else -> PixelSwitchRow("Hide in Recents", "Blur app preview in Android multitasking switcher", settings.hideInRecents, shape) { v -> onUpdateSettings { it.copy(hideInRecents = v) } }
                            }
                        }
                        PixelSectionLabel("PERMISSIONS")
                        PixelGroupedColumn(itemCount = 3) { i, shape ->
                            when (i) {
                                0 -> PixelSettingNavRow("Notifications", "New episodes, extensions & app updates", badgeText = "Allowed", shape = shape) { onActionToast("Notifications permission allowed") }
                                1 -> PixelSettingNavRow("Music & videos", "Find songs and videos on this device", badgeText = "Allowed", shape = shape) { onActionToast("Media storage permission allowed") }
                                else -> PixelSettingNavRow("Install app updates", "Let LiteStream install updates after tapping Update", badgeText = "Allowed", shape = shape) { onActionToast("Install unknown apps allowed") }
                            }
                        }
                    }
                }
            }
        }
        TopFeatherScrim(color = ext.settingsCanvas, modifier = Modifier.align(Alignment.TopCenter))
    }
}
