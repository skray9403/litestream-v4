# Stage 1 — Product Requirements Document (`PRD.md`)

**Project:** LiteStream (`skray9403/litestream-v4`)  
**Repository:** `https://github.com/skray9403/litestream-v4`  
**Baseline Reference:** `BASELINE.md` (tag `baseline-pre-redesign`, commit `f5cfdbd`)  
**Stage Plan Reference:** `STAGE_PLAN.md` (Full track, Stage 1 ticked)  
**Role:** Senior Product Manager  
**Constraint:** Discovery and requirements only — no UI redesign, no source code edits, no invented features.

---

## 1. Core Purpose

LiteStream (`com.litestream.app`, `app/build.gradle.kts:7,15`) is a lightweight, native Android streaming client built 100% in Jetpack Compose (`viewBinding = false`, `app/build.gradle.kts:42-46`) with Material 3 styling and Media3 (`1.11.1`) video playback dependencies (`app/build.gradle.kts:68-72`). Its purpose is to let users discover, search, organize (Up Next, Watchlist, Downloads), and stream movies and TV series across multiple user-configured sources (Stremio add-ons, extension repositories, home media servers like Jellyfin, TorrServer, web extractors, Telegram, and YouTube — `LiteStreamModels.kt:24-38`, `SettingsScreens.kt:277-408`) inside a unified, gesture-first mobile interface featuring a persistent morphing bottom dock and 1:1 predictive back navigation (`LiteStreamApp.kt:35-41`).

---

## 2. Target Users & Needs-Based Personas

Derived strictly from the capabilities, settings, and workflows present in the codebase (no invented demographics):

### Persona A — Multi-Source Streamer
* **Primary Needs:** Browse a unified catalog across Stremio add-ons, extension repositories, and direct CDN mirrors (`LiteStreamModels.kt:211-218`, `SettingsScreens.kt:281-282`); switch streams rapidly when a source buffers or fails (`VideoPlayerScreen.kt:334-371`); pick audio/subtitle tracks and control playback speed/aspect ratio (`VideoPlayerScreen.kt:433-476`).
* **Friction Today:** Catalog is hardcoded to 6 items (`LiteStreamModels.kt:220-359`) and playback renders a static gradient placeholder with `example.invalid` URLs (`VideoPlayerScreen.kt:136-137`, `LiteStreamModels.kt:212-217`).

### Persona B — Home-Server & Local-Network Viewer
* **Primary Needs:** Stream high-bitrate 4K HDR / HEVC / AV1 remuxes from a local Jellyfin NAS or local TorrServer (`http://127.0.0.1:8090`, `LiteStreamModels.kt:153-154,216-217`); cast playback to living-room TVs or secondary displays (`VideoPlayerScreen.kt:479-499`); use hardware decoding (`HW+`) and Picture-in-Picture (`SettingsScreens.kt:317-318`, `MainActivity.kt:59-66`).
* **Friction Today:** Cast devices (`LiteStreamCatalog.castDevices`), TorrServer, and Jellyfin discovery are UI-only state toggles with no network or MediaRouter integration.

### Persona C — Tracker-Synced & Offline Commuter
* **Primary Needs:** Keep watch progress synced across Trakt, AniList, and MyAnimeList with 80% auto-scrobble (`SettingsScreens.kt:364-375`); queue single episodes or full seasons offline via built-in downloader or external ADM with auto-delete policies (`SettingsScreens.kt:348-362`); maintain privacy via Incognito mode, biometric app lock, and DNS-over-HTTPS (`SettingsScreens.kt:399-437`).
* **Friction Today:** Watchlist, download flags, and all 13 settings sub-pages live solely in RAM (`LiteStreamViewModel.kt:47`) and reset on process death.

---

## 3. Key Problems LiteStream Solves

1. **Fragmented Video Sources:** Unifies third-party add-ons, home servers (Jellyfin/TorrServer), web extractors, and direct mirrors behind a single discovery/detail/player flow (`SettingsSubpage`, `LiteStreamModels.kt:24-38`).
2. **Cluttered, Non-Native Player Chrome:** Consolidates portrait playback transport, Cast, CC, and Settings into a single persistent `MorphingBottomBar` (`MorphingBottomBar.kt:107-111`, `VideoPlayerScreen.kt:79-85`), avoiding duplicate top/bottom overlays in portrait while expanding to full controls in 20:9 landscape.
3. **Resilient Source Failover & Network Control:** Exposes inline source switching directly beneath the portrait player (`VideoPlayerScreen.kt:322-371`) alongside DoH, proxy, and IPv4 toggles (`SettingsScreens.kt:399-408`) for ISP-restricted or unstable mirrors.
4. **One-Handed Reachability:** Keeps navigation, search input, contextual titles, and portrait playback transport at the bottom edge via the 3-capsule `MorphingBottomBar` (`MorphingBottomBar.kt:147-417`) paired with 1:1 `PredictiveBackContainer` (`PredictiveBackContainer.kt:43-124`).

---

## 4. Feature Inventory & Keep / Change / Remove Decisions

Every feature recorded in `BASELINE.md` §4 is mapped below with a proposed product decision and priority:

| # | Baseline Feature | Evidence | Proposed Decision | Rationale & Required Action | Priority |
| --- | --- | --- | --- | --- | --- |
| F1 | **Home Discovery & Hero Carousel** | `HomeAndLibraryScreens.kt:69-200`, `LiteStreamViewModel.kt:132-138` | **CHANGE** | Replace hardcoded 6-item `LiteStreamCatalog` and `MediaArtworkPlaceholder` gradients with real catalog repository + Coil 3 `AsyncImage` loading; wire or remove no-op `SectionRowHeader` clicks (`HomeAndLibraryScreens.kt:137,157,180`); fix sub-48dp hero dot and `⋮` touch targets. | P0 |
| F2 | **Library (Up Next / Watchlist / Downloads)** | `HomeAndLibraryScreens.kt:532-643`, `LiteStreamViewModel.kt:148-171` | **CHANGE** | Persist Watchlist, Up Next progress, and Downloads locally (Room/DataStore) so data survives process death; add empty states for each segment; fix 28dp `⋮` touch target (`HomeAndLibraryScreens.kt:630`). | P0 |
| F3 | **Show Detail & Episodes** | `DetailAndSearchScreens.kt:64-279` | **CHANGE** | Wire split-button dropdown actions distinctly ("Play from beginning" resets to 0s; "Play 4K HDR Direct CDN" selects matching source instead of identical `onPlayEpisode(0)` calls on lines `170-171`); display real episode progress; fix 26dp episode `⋮` touch targets (`line 268`). | P0 |
| F4 | **Search (Bottom-Dock Input)** | `DetailAndSearchScreens.kt:286-373`, `MorphingBottomBar.kt:303-328` | **CHANGE** | Persist user recent searches (replace hardcoded list at `LiteStreamViewModel.kt:29`), support remote source search with loading/empty/error states, and add a clear-query affordance. | P1 |
| F5 | **Video Player (Portrait & 20:9 Landscape)** | `VideoPlayerScreen.kt:88-500`, `LiteStreamViewModel.kt:185-296` | **CHANGE** | Replace `MediaArtworkPlaceholder` (`VideoPlayerScreen.kt:136-137`) with real Media3 `ExoPlayer` + pure-Compose `PlayerSurface`; wire play/pause, seek, speed, aspect ratio, audio/subtitle tracks, and live source switching to `ExoPlayer`; remove hardcoded caption string (`line 241`) and non-interactive `"Act II ›"` pill (`line 270`); fix sub-48dp controls and portrait `MoreDrawer` dock clearance (`line 421`). | P0 |
| F6 | **Picture-in-Picture (PiP)** | `MainActivity.kt:59-66`, `VideoPlayerScreen.kt:435` | **KEEP (ENHANCE)** | Preserve real `enterPictureInPictureMode` (16:9 `Rational`); add `onUserLeaveHint` auto-PiP honoring `settings.autoPipOnHome` (`LiteStreamModels.kt:147`) and hide player overlays while in PiP mode. | P1 |
| F7 | **Predictive Back & Morphing Bottom Dock** | `PredictiveBackContainer.kt:57-73`, `MorphingBottomBar.kt:147-417` | **KEEP (CHANGE)** | Preserve the persistent 3-capsule `MorphingBottomBar` and 1:1 `PredictiveBackHandler`. **Change:** fix right `MoreVert` button on `Detail` and `SettingsHub` (`LiteStreamApp.kt:211-214`) so it opens an actual overflow menu instead of silently toggling dark theme; lift player dock icon touch targets from `38dp` to `48dp`; ensure adaptive layout support beyond fixed 364dp / portrait lock. | P0 |
| F8 | **Trigger-Anchored 2-Layer Context Menu** | `SplitContextMenu.kt:70-212` | **CHANGE** | Preserve deterministic single-pass `Popup` `Layout` and elevated submenus. **Change:** wire `Remove` (`line 148`) to real Up Next / Watchlist / Download removal (or hide when inapplicable); wire selected Cast device ID into `onCast` (`line 181`). | P1 |
| F9 | **Light / Dark Theme Toggle** | `SettingsScreens.kt:175-185`, `LiteStreamViewModel.kt:126-128`, `LiteStreamTheme.kt:232-246` | **CHANGE** | Persist theme preference (`System` / `Light` / `Dark`) in DataStore instead of defaulting to `isDarkTheme = false` in RAM; consider dynamic color decision in Stage 7. | P1 |
| F10 | **Settings Hub & 13 Sub-Pages** | `SettingsScreens.kt:75-443`, `LiteStreamModels.kt:129-195` | **CHANGE (PRUNE / WIRE)** | Persist all retained settings in DataStore; remove hardcoded personal identity (`"Sumit Ray"`, `"SR"`, `"LiteStream · Pixel 8a"`, `SettingsScreens.kt:129-134`); hide empty section headers during Settings search (`lines 189-242`); query real Android runtime permissions instead of hardcoded `"Allowed"` badges (`lines 432-434`). **Scope decision needed (see §6 & §9):** confirm whether Downloads, Telegram, YouTube, and Mihon/Aniyomi remain in scope or are pruned for a streaming-only client. | P1 |

---

## 5. Existing Functionality That MUST Be Preserved

1. **100% Pure Jetpack Compose UI** (`viewBinding = false`, `app/build.gradle.kts:42-46`) using Media3 `media3-ui-compose` / `PlayerSurface` rather than XML `PlayerView` (`app/build.gradle.kts:68-72`).
2. **Persistent Root-Level `MorphingBottomBar`** that stays mounted across routes, compacts on root-tab scroll (`0.84x`), and interpolates 1:1 with `predictiveBackProgress` (`LiteStreamApp.kt:192-216`, `MorphingBottomBar.kt:147-205`).
3. **1:1 Predictive Back Transitions** (`PredictiveBackContainer.kt:57-124`) with peeking previous screen, Shared Axis X forward navigation (260ms), and Player Container Transform (310ms).
4. **Portrait Video Player Control Placement:** Transport (rewind, play/pause, forward) and Cast / CC / Settings live in the persistent bottom dock in portrait (`MorphingBottomBar.kt:330-394`), avoiding duplicate top-bar controls over the 16:9 frame (`VideoPlayerScreen.kt:79-85`).
5. **20:9 Landscape Fullscreen & Lock Controls:** Fullscreen hides the persistent dock, switches to immersive system bars (`MainActivity.kt:79-83`), exposes YouTube-style overlay transport + `MoreDrawer`, and supports touch lock/unlock (`VideoPlayerScreen.kt:153-230`).
6. **Picture-in-Picture Support** (`AndroidManifest.xml:20`, `MainActivity.kt:59-66`).
7. **Trigger-Anchored 2-Layer `SplitContextMenuOverlay`** (`SplitContextMenu.kt:70-212`) with zero-jump single-pass `Layout` positioning.
8. **Package Identity:** `com.litestream.app` (`app/build.gradle.kts:7,15`).

---

## 6. Incomplete, Redundant, or Unnecessary Features

### Incomplete (UI Shell Only — No Backing Implementation)
* **Video Playback & Failover:** `VideoPlayerScreen.kt:136-137` renders `MediaArtworkPlaceholder`; `ExoPlayer` is never constructed; `StreamSource.streamUrl` points to `example.invalid` (`LiteStreamModels.kt:212-217`).
* **Artwork Loading:** Coil 3 (`3.1.0`) is declared in `app/build.gradle.kts:75-76` but unused; all posters/backdrops are gradient boxes (`HomeAndLibraryScreens.kt:650-662`).
* **Persistence:** Zero Room, DataStore, or SharedPreferences usage (`LiteStreamViewModel.kt:47`).
* **Casting, Downloads, Trackers, Network/DoH, Biometric Lock:** All UI toggles/sheets update in-memory state and show snackbars only (`LiteStreamViewModel.kt:161-171,288-302`).
* **Permissions Reporting:** `SettingsScreens.kt:432-434` displays hardcoded `"Allowed"` badges for Notifications, Music & videos, and Install app updates without calling `ContextCompat.checkSelfPermission` or `PackageManager.canRequestPackageInstalls()`.
* **Resources & Release Config:** No `app/src/main/res/` directory (no `strings.xml`, launcher icons, or splash resources); missing `app/proguard-rules.pro` referenced at `app/build.gradle.kts:31`; missing Gradle wrapper (`gradlew`).

### Redundant or Misleading Interactions
* **Right `MoreVert` Dock Button on Detail & SettingsHub:** Labeled `"More options"` (`MorphingBottomBar.kt:407`) but wired to `viewModel.toggleDarkTheme()` (`LiteStreamApp.kt:211-214`), duplicating the explicit Dark theme switch on `SettingsHubScreen` (`SettingsScreens.kt:175-185`).
* **Dead / No-Op Triggers:** `SectionRowHeader` clicks on Home (`HomeAndLibraryScreens.kt:137,157,180`), `"Remove"` in `SplitContextMenu` (`SplitContextMenu.kt:148`), `"Act II ›"` chapter pill (`VideoPlayerScreen.kt:270`), and duplicate split-menu actions (`DetailAndSearchScreens.kt:170-171`).
* **Hardcoded Personal Data:** `"Sumit Ray"`, `"SR"`, and `"LiteStream · Pixel 8a"` hardcoded in UI (`SettingsScreens.kt:129-134`, `HomeAndLibraryScreens.kt:275,586`).

### Potentially Out-of-Scope / Scope-Tension Features (`ASSUMPTION` — Needs Decision)
* **Downloads, Telegram, YouTube, and Mihon/Aniyomi Sub-Pages:** `SettingsSubpage` (`LiteStreamModels.kt:24-38`) and `LibrarySegment.DOWNLOADS` (`LiteStreamModels.kt:43`) carry over Yumeiro's full 13-page settings surface (including Mihon manga repos, Downloads, Telegram, YouTube, and `"Music & videos"` local storage permission at `SettingsScreens.kt:433`). If LiteStream is strictly **streaming-only**, keeping non-streaming or unimplemented download/manga/music controls creates dead weight and user confusion.

---

## 7. Technical & Product Constraints

* **Android SDK & Build Stack:** `minSdk = 28` (Android 9), `targetSdk = 37`, `compileSdk = 37.1` (`app/build.gradle.kts:8-17`), AGP `9.2.1` (`build.gradle.kts:2`), Kotlin Compose plugin `2.3.21` (`build.gradle.kts:3`), Gradle `9.6.0` (`.github/workflows/android-build.yml:25`), Compose BOM `2026.11.01` (`app/build.gradle.kts:51`), Java 17 bytecode compatibility (`app/build.gradle.kts:36-38`), JDK 21 in CI/Termux.
* **Adaptive Layout Constraint (§3.3):** `MainActivity.kt:85` currently locks non-fullscreen screens to `SCREEN_ORIENTATION_PORTRAIT`, and `MorphingBottomBar` hardcodes a 364dp rail scaled down on narrow screens (`MorphingBottomBar.kt:170`). Supporting tablets, foldables, landscape, and multi-window requires removing the forced portrait lock and adopting window size classes.
* **Offline & Persistence Needs:** Watchlist, Continue Watching playback positions, recent searches, source configurations, and user settings must persist locally across app restarts and process death; network failures must degrade gracefully with cached catalog/metadata and clear offline states.
* **Background Work:** If Downloads, New Episode notifications, or extension auto-updates remain in scope, they require `WorkManager` / foreground media or download services with Android 14+ foreground service types; if streaming-only, background work is minimal (only MediaSession playback + optional tracker sync).
* **Permissions (`AndroidManifest.xml:3-5`):**
  * Declared: `INTERNET`, `ACCESS_NETWORK_STATE`, `POST_NOTIFICATIONS`.
  * Referenced in UI (`SettingsScreens.kt:433-434`) but **not** declared in `AndroidManifest.xml`: `READ_MEDIA_VIDEO` / `READ_MEDIA_AUDIO` and `REQUEST_INSTALL_PACKAGES`. Every retained permission must be justified, declared, and handle denial/revocation (§3.3).
* **Localization & RTL (§3.3):** `android:supportsRtl="true"` is declared (`AndroidManifest.xml:12`), but 100% of strings are hardcoded in Kotlin with no `strings.xml`. All user-facing strings must be externalized.
* **Performance & Accessibility:** Minimum 48dp touch targets across all interactive controls, lifecycle-aware `collectAsStateWithLifecycle()`, stable keys + `contentType` on lazy lists, and R8 release minification with valid `proguard-rules.pro`.

---

## 8. Confirmed Requirements vs. Assumptions

### Confirmed (Verified in Codebase / CI)
1. Single-activity (`MainActivity`), 100% Compose app (`com.litestream.app`), `minSdk 28`, `targetSdk 37`, `compileSdk 37.1`, Compose BOM `2026.11.01`, Media3 `1.11.1`, Coil `3.1.0`.
2. Existing 7 `ScreenRoute` destinations (19 concrete views including 13 Settings sub-pages) and 5 overlays/sheets/menus (`BASELINE.md` §2).
3. CI builds `:app:assembleDebug` cleanly via GitHub Actions (`#46230176937`), and on-device Termux build script (`termux-build.sh`) targets Pixel 8a ARM64.
4. Current repo is a UI shell with 0 tests, 0 `res/` files, and no wired Media3 playback or persistence.

### Assumptions (`ASSUMPTION` — Awaiting Confirmation)
1. `ASSUMPTION`: **Streaming-only core scope** — LiteStream's v1 production release prioritizes reliable multi-source video streaming (Media3 `PlayerSurface`, source failover, Watchlist, Up Next, Search, Cast, Subtitles/Audio) over offline downloading, manga/Mihon, or local music playback.
2. `ASSUMPTION`: **Design-source mode** for Stages 6–10 is self-contained **HTML prototypes** (viewable directly in browser/Canvas) unless you prefer Compose Previews.
3. `ASSUMPTION`: **Primary target device** is **Google Pixel 8a** (412×915dp, Tensor G3, Android 16 / GrapheneOS), with adaptive layouts still required for tablets/foldables/landscape per §3.3.
4. `ASSUMPTION`: **Persistence stack** will use DataStore (Preferences/Proto) for settings and Room for library/history/sources (subject to Stage 7B feasibility check).
5. `ASSUMPTION`: **No user accounts required** for core playback (local-first profile; optional Trakt/AniList/MAL/Telegram/YouTube integrations only if kept in scope).

---

## 9. Open Questions That Could Materially Change the Product

1. **Streaming-Only vs. Full Yumeiro Settings Parity:** Should `Downloads` (both `LibrarySegment.DOWNLOADS` and `SettingsSubpage.DOWNLOADS`), `Telegram`, `YouTube`, and `Mihon` references be **removed/deferred to P2** to keep LiteStream strictly streaming-only, or **kept in P1**?
2. **Real Backend / Source Engine Plan:** For Stage 11 implementation, which concrete source provider(s) should be wired first for P0 playback (e.g., Stremio HTTP add-on manifests + direct HLS/MP4 URLs + Jellyfin LAN API, or a specific existing Yumeiro resolver module)?
3. **Profile Header (`"Sumit Ray"` / `"SR"`):** Should the avatar and profile header be replaced with a generic/editable local profile name (or removed in favor of a Settings gear/profile icon) so the app ships without hardcoded personal info?
4. **Adaptive Orientation on Phones:** Should non-player screens remain portrait-only on compact phones while unlocking orientation on medium/expanded screens (tablets/foldables), or unlock rotation across all form factors?

---

## 10. Scope & Priorities (`P0 / P1 / P2`)

### P0 — Must-Have for Functional v1 Release
* Real Media3 `ExoPlayer` + pure-Compose `PlayerSurface` video playback (HLS/MP4, play/pause, seek, speed, aspect ratio, audio/subtitle tracks, source switching, error/buffering states).
* Real catalog/source ingestion (at least 1 working provider + Coil 3 `AsyncImage` artwork with loading/error fallbacks).
* Local persistence (Room/DataStore) for Watchlist, Continue Watching progress, and Settings.
* Fix all Critical/High baseline defects: 48dp touch targets, `collectAsStateWithLifecycle()`, `strings.xml` externalization, `proguard-rules.pro`, Gradle wrapper (`gradlew`), and misleading `MoreVert` dark-theme behavior.
* Preserved core UX: 3-capsule `MorphingBottomBar`, 1:1 `PredictiveBackContainer`, Portrait dock player controls, 20:9 Landscape fullscreen + lock.

### P1 — High-Value Core Polish & Integrations
* Adaptive layouts (window size classes for compact, medium, expanded) + RTL verification.
* Real Cast (MediaRouter / Cast SDK) or explicit graceful fallback when no receiver is available.
* Real PiP auto-enter on home (`autoPipOnHome`) + clean PiP overlay suppression.
* Persistent Search history + remote source search with empty/loading/error states.
* Real runtime permission checks in Privacy settings + persisted Light/Dark/System theme.
* Tracker sync (Trakt / AniList / MAL) and Network controls (DoH, proxy, IPv4).
* Automated unit, ViewModel characterization, and screenshot test suite.

### P2 — Deferred / Conditional Extensions
* Offline Downloads manager & ADM handoff (pending Open Question #1).
* Telegram channel streaming, YouTube integration (SponsorBlock / RYD), and built-in Web Extractor (pending Open Question #1).
* TorrServer local engine & Anime4K shader pipeline.
* Biometric App Lock, Incognito mode, and `FLAG_SECURE` Hide in Recents.
