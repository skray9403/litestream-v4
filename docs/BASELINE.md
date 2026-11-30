# Stage 0 — Baseline Capture (`BASELINE.md`)

**Project:** LiteStream (`skray9403/litestream-v4`)  
**Repository:** `https://github.com/skray9403/litestream-v4`  
**Baseline Tag:** `baseline-pre-redesign` (commit `f5cfdbd` — *"Fix 1st-party Pixel 8a scaling and Popup context menu"*)  
**Working Branch:** `redesign/main` (branched from `baseline-pre-redesign`)  
**Codebase Footprint:** 13 Kotlin source files (`4,497` lines) + `app/build.gradle.kts` (`82` lines) + `AndroidManifest.xml` (`29` lines) = `4,608` lines total; 0 XML layouts, 0 resource files (`app/src/main/res` does not exist), 0 test files.

---

## 1. Git Baseline

* Tag created: `baseline-pre-redesign` -> `f5cfdbd`
* Branch created and checked out: `redesign/main`
* Recent commits on `main`:
  * `f5cfdbd` — Fix 1st-party Pixel 8a scaling and Popup context menu
  * `70eb746` — Set compileSdk to 37.1 for Compose 1.13.0
  * `c5b7c8f` — Remove legacy kotlin-android plugin for AGP 9 built-in Kotlin
  * `8066bc3` — Add GitHub Actions workflow and root Gradle config
  * `f3cecfd` — Initial LiteStream v4 Compose project

---

## 2. Screen, Overlay & Component Inventory

### 2.1 Activities (1)
* **`MainActivity`** (`app/src/main/AndroidManifest.xml:15-26`, `app/src/main/java/com/litestream/app/MainActivity.kt:25-89`)
  * `launchMode="singleTask"`, `supportsPictureInPicture="true"`, `configChanges="orientation|screenSize|smallestScreenSize|screenLayout|keyboardHidden"`, `windowSoftInputMode="adjustResize"`, `enableOnBackInvokedCallback="true"`.
  * Configures edge-to-edge (`MainActivity.kt:32-35`), dynamic status/nav bar appearance (`MainActivity.kt:43-50`), PiP (`MainActivity.kt:59-66`), and orientation lock (`SCREEN_ORIENTATION_SENSOR_LANDSCAPE` when fullscreen, `SCREEN_ORIENTATION_PORTRAIT` otherwise — `MainActivity.kt:79-87`).

### 2.2 Navigation Destinations (7 `ScreenRoute` types / 19 concrete views)
All routes are defined in `ScreenRoute` (`model/LiteStreamModels.kt:11-22`) and rendered inside `PredictiveBackContainer` (`ui/LiteStreamApp.kt:77-182`).

| # | Route | Composable & File | Key Regions / States |
| --- | --- | --- | --- |
| 1 | `ScreenRoute.Home` | `HomeScreen` (`ui/screens/HomeAndLibraryScreens.kt:69-200`) | Feathered hero carousel (3 items), top wordmark + Cast + `SR` avatar, 7 filter chips, 3 horizontal rails (Continue Watching, All Movies, Top picks for you). |
| 2 | `ScreenRoute.Library` | `LibraryScreen` (`ui/screens/HomeAndLibraryScreens.kt:532-643`) | Header + Cast + `SR` avatar, 3-segment `ConnectedSegmentedBar` (`Up Next`, `Watchlist`, `Downloads`), vertical media list. |
| 3 | `ScreenRoute.Detail(itemId)` | `ShowDetailScreen` (`ui/screens/DetailAndSearchScreens.kt:64-279`) | Feathered backdrop, title/metadata, M3 split play button + dropdown, Watchlist toggle, Download button, synopsis, numbered episode list. |
| 4 | `ScreenRoute.Player(itemId, episodeIndex)` | `VideoPlayerScreen` (`ui/screens/VideoPlayerScreen.kt:88-500`) | Portrait (16:9 placeholder video frame + scrubber + fullscreen toggle + Sources/Episodes segmented list); Landscape 20:9 fullscreen (YouTube-style top/center transport overlay); Locked state ("Tap to unlock controls" pill). |
| 5 | `ScreenRoute.Search` | `SearchScreen` (`ui/screens/DetailAndSearchScreens.kt:286-373`) | Recent search chips (`FlowRow`) when query blank; filtered media results list (input lives in bottom `MorphingBottomBar`). |
| 6 | `ScreenRoute.SettingsHub` | `SettingsHubScreen` (`ui/screens/SettingsScreens.kt:75-246`) | Hardcoded profile header (`Sumit Ray` / `LiteStream · Pixel 8a`), live settings search pill, Dark theme switch, 3 grouped sections linking to 13 sub-pages. |
| 7–19 | `ScreenRoute.SettingsSub(page)` | `SettingsSubpageScreen` (`ui/screens/SettingsScreens.kt:252-443`) | 13 sub-pages (`SettingsSubpage`, `LiteStreamModels.kt:24-38`): `SOURCES`, `TELEGRAM`, `WEBSITES`, `VIDEO_PLAYER`, `VIDEO_QUALITY`, `SUBTITLES`, `DOWNLOADS`, `TRACKING`, `YOUTUBE`, `NOTIFICATIONS`, `NETWORK`, `BATTERY`, `PRIVACY`. |

### 2.3 Persistent Chrome, Menus, Sheets & Drawers
* **`MorphingBottomBar`** (`ui/components/MorphingBottomBar.kt:147-417`): Persistent root-level zero-sum 364dp 3-capsule morphing dock; compacts to `0.84x` on root tab scroll; interpolates 1:1 with `predictiveBackProgress`; hidden in landscape fullscreen or locked player.
* **`PredictiveBackContainer`** (`ui/components/PredictiveBackContainer.kt:43-124`): 1:1 `PredictiveBackHandler` with live peeking previous screen, Shared Axis X forward transitions (260ms), and Container Transform for Player (310ms).
* **`SplitContextMenuOverlay`** (`ui/components/SplitContextMenu.kt:70-212`): Trigger-anchored 2-layer `Popup` menu (`Play now`, `Watchlist/Saved`, `Download ›` submenu with 4K/1080p/720p, `Cast to TV ›` submenu with 3 sample devices, `Remove`).
* **ShowDetail Split-Button `DropdownMenu`** (`ui/screens/DetailAndSearchScreens.kt:169-173`): 3 actions (`Play from beginning`, `Play 4K HDR Direct CDN`, `Download Season`).
* **Audio & Subtitles `ModalBottomSheet`** (`ui/screens/VideoPlayerScreen.kt:448-476`): 3 audio tracks, 3 subtitle tracks.
* **Cast Device `ModalBottomSheet`** (`ui/screens/VideoPlayerScreen.kt:479-499`): 3 hardcoded cast devices (`Living Room OLED TV`, `Pixel Tablet`, `Bedroom Nest Hub`).
* **Player `MoreDrawer`** (`ui/screens/VideoPlayerScreen.kt:400-444`): Right slide-in panel with Speed, Aspect ratio, PiP, Lock controls, Video details, Rotate video, Sleep timer, Anime4K.
* **`SnackbarHost`** (`ui/LiteStreamApp.kt:235-240`): Floating snackbar 80dp above bottom edge driven by `uiState.toastMessage`.

### 2.4 Widgets, Services & Notifications
* **App Widgets:** None.
* **Background Services / Workers:** None.
* **Notifications:** `POST_NOTIFICATIONS` permission is declared in `AndroidManifest.xml:5`, but no `NotificationManager`, channels, or notification builders exist in code.

---

## 3. Baseline Screenshots (`/baseline/screenshots`)

* **Status:** **NOT RUN** — Android SDK, `adb`, emulators, and physical devices are unavailable in this cloud sandbox.
* **Unreachable Screens (19 screens + 5 overlays):** All screens listed in §2.2 and overlays in §2.3 could not be captured here. A capture checklist has been placed at `baseline/screenshots/README.md` for capturing light and dark theme screenshots on Pixel 8a.

---

## 4. Feature Inventory & Current Implementation Status

> **Key Architectural Observation:** As of `f5cfdbd`, `litestream-v4` is a **pure Jetpack Compose UI shell/prototype**. Navigation, theme switching, PiP, edge-to-edge, and predictive back are wired to Android/Compose APIs, while catalog data, artwork, video playback, downloads, casting, sources, and settings persistence are currently **in-memory/simulated** (no networking, database, DataStore, or ExoPlayer instance is instantiated).

| Feature | Entry Point(s) | Current Reality (Verified in Code) |
| --- | --- | --- |
| Home Discovery & Hero Carousel | `HomeScreen` (`HomeAndLibraryScreens.kt:69-200`), `LiteStreamViewModel.setHeroIndex` / `selectFilterChip` (`LiteStreamViewModel.kt:132-138`) | Hardcoded 6-item catalog (`LiteStreamCatalog.initialItems`, `LiteStreamModels.kt:220-359`); gradient placeholders instead of Coil `AsyncImage` (`HomeAndLibraryScreens.kt:650-662`). |
| Library (Up Next / Watchlist / Downloads) | `LibraryScreen` (`HomeAndLibraryScreens.kt:532-643`), `toggleWatchlist` / `queueDownload` (`LiteStreamViewModel.kt:148-171`) | Filters in-memory `items` list; mutations show Snackbar and reset on process death. |
| Show Detail & Episodes | `ShowDetailScreen` (`DetailAndSearchScreens.kt:64-279`) | Displays sample metadata/episodes; split-button play launches `ScreenRoute.Player(id, 0)`. |
| Search (Bottom-Dock Input) | `SearchScreen` (`DetailAndSearchScreens.kt:286-373`), `MorphingBottomBar` (`MorphingBottomBar.kt:303-328`) | Filters 6 in-memory items by title/category/tagline; recent search chips hardcoded (`LiteStreamViewModel.kt:29`). |
| Video Player (Portrait & 20:9 Landscape) | `VideoPlayerScreen` (`VideoPlayerScreen.kt:88-500`), `LiteStreamViewModel` player actions (`LiteStreamViewModel.kt:185-296`) | **Simulated playback**: renders `MediaArtworkPlaceholder` (`VideoPlayerScreen.kt:136-137`) instead of Media3 `PlayerSurface`; `streamUrl` values are `https://example.invalid/stream*.m3u8` (`LiteStreamModels.kt:212-217`); play/pause/seek mutate integer state only. |
| Picture-in-Picture (PiP) | `MainActivity.enterPlayerPip()` (`MainActivity.kt:59-66`), `MoreDrawer` (`VideoPlayerScreen.kt:435`) | Calls real `enterPictureInPictureMode` with 16:9 `Rational` on API 26+. |
| Predictive Back & Morphing Dock | `PredictiveBackContainer.kt:57-73`, `MorphingBottomBar.kt:174-178` | Real `PredictiveBackHandler` driving 1:1 dock interpolation and screen scale/corner transform. |
| Trigger-Anchored 2-Layer Context Menu | `SplitContextMenuOverlay` (`SplitContextMenu.kt:70-212`) | Deterministic single-pass `Layout` in `Popup` with Download & Cast submenus. |
| Light / Dark Theme Toggle | `SettingsHubScreen` (`SettingsScreens.kt:175-185`), `LiteStreamViewModel.toggleDarkTheme` (`LiteStreamViewModel.kt:126-128`) | In-memory boolean (`isDarkTheme = false` default); does not follow system dark mode or persist. |
| Settings Hub & 13 Sub-Pages | `SettingsScreens.kt:75-443`, `AppSettingsState` (`LiteStreamModels.kt:129-195`) | Live search filters hub rows; all 13 sub-pages update in-memory `AppSettingsState` only (no DataStore/backend integration). |

---

## 5. Existing Tests & Characterization Tests

* **Unit Tests:** `0` found (`app/src/test` does not exist).
* **Instrumented / UI Tests:** `0` found (`app/src/androidTest` does not exist).
* **Characterization Tests:** **NOT RUN** — cannot compile or execute tests in this sandbox without Gradle/Android SDK. Once Gradle is available (CI or Termux), priority characterization tests should pin `LiteStreamViewModel` navigation stack (`selectRootTab`, `navigateTo`, `popBack`), `dockSpecFor` zero-sum 364dp invariant (`leftW + leftGap + centerW + rightGap + rightW == 364f`), and watchlist/download/player state transitions.

---

## 6. Quick Performance Snapshot

* **Status:** **NOT RUN** — no physical device or `adb` connected in sandbox. Cold start (`adb shell am start -W`), APK size, and `dumpsys gfxinfo` must be captured on-device before Stage 11/14.

---

## 7. Known Issues Noticed (Baseline Only — Not Fixed)

| # | Severity (§3.1) | Issue | Evidence |
| --- | --- | --- | --- |
| 1 | Critical | Video player has no real playback engine wired (`MediaArtworkPlaceholder` rendered instead of Media3 `PlayerSurface`; `example.invalid` URLs). | `VideoPlayerScreen.kt:136-137`, `LiteStreamModels.kt:212-217` |
| 2 | Critical | Zero persistence layer — all settings, watchlist, downloads, and playback state live in RAM and are lost on process death. | `LiteStreamViewModel.kt:47` |
| 3 | High | Non-fullscreen screens are hard-locked to `SCREEN_ORIENTATION_PORTRAIT`, breaking tablets, foldables, landscape, and multi-window (§3.3). | `MainActivity.kt:85` |
| 4 | High | Multiple touch targets are below the 48dp accessibility minimum: hero dots (`5dp`/`14×5dp`), card `⋮` buttons (`22dp`, `24dp`, `26dp`, `28dp`), player fullscreen toggle (`26dp`), landscape top buttons (`30dp`), dock player buttons (`38dp`). | `HomeAndLibraryScreens.kt:364,430,495,630`, `DetailAndSearchScreens.kt:268,360`, `VideoPlayerScreen.kt:163,174,177,180,274`, `MorphingBottomBar.kt:340,358,385-391` |
| 5 | High | `release` buildType references `proguard-rules.pro`, which does not exist in `app/`. | `app/build.gradle.kts:29-31` |
| 6 | High | Missing Gradle wrapper (`gradlew` / `gradle-wrapper.properties`) and zero automated tests. | Repo root (`ls -la`), `find app -type f` |
| 7 | Medium | `collectAsState()` used instead of lifecycle-aware `collectAsStateWithLifecycle()`. | `MainActivity.kt:38`, `LiteStreamApp.kt:47` |
| 8 | Medium | Right `MoreVert` button on `Detail` and `SettingsHub` (`contentDescription = "More options"`) unexpectedly toggles dark theme instead of opening a menu. | `LiteStreamApp.kt:211-214`, `MorphingBottomBar.kt:407` |
| 9 | Medium | Context menu `Remove` action is a no-op that only dismisses the menu; Home `SectionRowHeader` clicks are empty `{}` lambdas; Detail split-menu options both call `onPlayEpisode(0)` identically. | `SplitContextMenu.kt:148`, `HomeAndLibraryScreens.kt:137,157,180`, `DetailAndSearchScreens.kt:170-171` |
| 10 | Medium | All UI strings, user profile (`"Sumit Ray"`, `"SR"`, `"Pixel 8a"`), permission badges (`"Allowed"`), subtitle text, and `"Act II ›"` chapter pill are hardcoded in Kotlin; no `res/` directory or `strings.xml` exists (§3.3 localization/privacy). | `SettingsScreens.kt:129-134,432-434`, `VideoPlayerScreen.kt:241,270`, `HomeAndLibraryScreens.kt:275,586` |
| 11 | Medium | Settings search leaves empty section headers visible when all rows in a group are filtered out; `sourcesGroup`/`playbackGroup`/`systemGroup` lists allocate every recomposition without `remember`. | `SettingsScreens.kt:85-105,189-242` |
| 12 | Medium | `HomeScreen` filter chips `LazyRow` lacks `key` and `contentType`; `MoreDrawer` uses `fillMaxHeight()` without bottom inset clearance for portrait dock. | `HomeAndLibraryScreens.kt:125`, `VideoPlayerScreen.kt:421` |
| 13 | Low | Tight/inverted line heights (`14.sp` text with `13.sp` lineHeight on `PosterCard`, `14.sp`/`15.sp` on hero tagline) risk vertical text clipping; unused `DarkMode` icon import; unused Media3 & Coil dependencies. | `HomeAndLibraryScreens.kt:308,508-510`, `SettingsScreens.kt:30`, `app/build.gradle.kts:68-76` |
