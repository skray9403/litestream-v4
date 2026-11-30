# Stage 2 — UX Audit (`UX_AUDIT.md`)

**Project:** LiteStream (`skray9403/litestream-v4`)  
**Repository:** `https://github.com/skray9403/litestream-v4`  
**Inputs Read:** `STAGE_PLAN.md`, `PRD.md`, `BASELINE.md`, `baseline/screenshots/README.md`, and all 13 Kotlin source files (`f5cfdbd`)  
**Role:** Senior UX Researcher and Usability Auditor  
**Audit Method & Limitations:** Because baseline screenshots and live device execution were `NOT RUN` in Stage 0 (headless cloud sandbox, no Android SDK/`adb`), every finding below is grounded in static inspection of the exact Jetpack Compose UI code and `AndroidManifest.xml`. Runtime-only visual rendering, TalkBack focus order, and live contrast verification on-device remain `UNVERIFIED ON DEVICE` until Stages 12–13. No source code was modified.

---

## 1. Screen-by-Screen Coverage Matrix

All 19 concrete screens (7 `ScreenRoute` types) and 5 overlays/chrome components from `BASELINE.md` are audited below:

| Screen / Component | File & Lines | Screenshot Status | Primary Usability Issues Found |
| --- | --- | --- | --- |
| `HomeScreen` | `HomeAndLibraryScreens.kt:69-200` | NOT RUN (code-audited) | Empty `"Series"` filter with no empty state; dead `SectionRowHeader` clicks; Cast icon hijacks nav to Player; sub-48dp hero dots & `⋮` triggers; tight `lineHeight` clipping. |
| `LibraryScreen` | `HomeAndLibraryScreens.kt:532-643` | NOT RUN (code-audited) | No empty states for `Up Next`/`Watchlist`/`Downloads`; Cast icon hijacks nav to Player; 28dp `⋮` touch target. |
| `ShowDetailScreen` | `DetailAndSearchScreens.kt:64-279` | NOT RUN (code-audited) | Duplicate split-menu actions; episode `⋮` menu acts on parent show (always plays Ep 0); episode progress hidden; sub-48dp action/menu targets. |
| `VideoPlayerScreen` (Portrait, Landscape, Locked) | `VideoPlayerScreen.kt:88-500` | NOT RUN (code-audited) | Simulated playback placeholder; hardcoded caption & dead `"Act II ›"` pill; episode switching bloats back stack; `MoreDrawer` dock collision & no scroll; portrait orientation lock blocks natural rotation; sub-48dp controls. |
| `SearchScreen` | `DetailAndSearchScreens.kt:286-373` | NOT RUN (code-audited) | No zero-results empty state; no clear-query button or auto-focus; static recent searches; 26dp `⋮` target. |
| `SettingsHubScreen` | `SettingsScreens.kt:75-246` | NOT RUN (code-audited) | Hardcoded personal profile (`"Sumit Ray"`); empty section labels persist during search; no zero-results state; search ignores sub-page items; right dock `MoreVert` silently toggles dark theme. |
| `SettingsSubpageScreen` (13 sub-pages: `SOURCES`, `TELEGRAM`, `WEBSITES`, `VIDEO_PLAYER`, `VIDEO_QUALITY`, `SUBTITLES`, `DOWNLOADS`, `TRACKING`, `YOUTUBE`, `NOTIFICATIONS`, `NETWORK`, `BATTERY`, `PRIVACY`) | `SettingsScreens.kt:252-443` | NOT RUN (code-audited) | Zero persistence; hardcoded `"Allowed"` permission badges in `PRIVACY`; uneditable `torrServerUrl` in `VIDEO_QUALITY`; account sign-in modeled as bare switches (`TELEGRAM`, `YOUTUBE`); `CompactPixelSwitch` missing `Role.Switch` semantics & double-clickable; Yumeiro manga/downloads copy mismatch. |
| `MorphingBottomBar` | `MorphingBottomBar.kt:147-417` | NOT RUN (code-audited) | `MoreVert` toggles dark theme on Detail/SettingsHub; missing `contentDescription` on Back/Close button; `DockTabItem` has `indication = null` & no tab semantics; 38dp player buttons; fixed 364dp rail shrinks targets on narrow screens. |
| `PredictiveBackContainer` | `PredictiveBackContainer.kt:43-124` | NOT RUN (code-audited) | Predictive back scales screen and peeks `previousRoute` even when back only dismisses `SplitContextMenu` or exits landscape fullscreen. |
| `SplitContextMenuOverlay` | `SplitContextMenu.kt:70-212` | NOT RUN (code-audited) | Red `"Remove"` is a no-op; `"Cast to TV"` submenu ignores chosen device and re-opens Cast sheet; hardcoded `92dp`/`136dp` submenu offsets break on font scaling; 42–44dp rows. |
| `Audio & Subtitles Sheet`, `Cast Sheet`, `MoreDrawer`, `Detail DropdownMenu`, `SnackbarHost` | `VideoPlayerScreen.kt:400-499`, `DetailAndSearchScreens.kt:169-173`, `LiteStreamApp.kt:235-240` | NOT RUN (code-audited) | Simulated track/cast state; `MoreDrawer` non-scrollable & lacks bottom dock inset; `SnackbarHost` overlaps nothing in portrait but is positioned at fixed `80.dp` even when dock is hidden in landscape. |

---

## 2. Prioritised Usability Issue Register

Severity uses **§3.1 definitions only** (`Critical`, `High`, `Medium`, `Low`). Real usability problems are explicitly separated from visual polish items (§3).

### Critical (2)

#### UX-01 — Video playback is simulated with placeholder artwork and invalid URLs
* **Screen & Component:** `VideoPlayerScreen` (`VideoPlayerScreen.kt:136-137`, `LiteStreamModels.kt:212-217`)
* **Observed Problem:** The player frame renders `MediaArtworkPlaceholder` instead of Media3 `PlayerSurface`, uses `https://example.invalid/stream*.m3u8`, and play/pause/seek only mutate integer state without advancing playback or surfacing buffering/error states.
* **Why It Is a UX Problem:** Blocks the core task of the application — users cannot watch any video or recover from stream failures.
* **Severity:** **Critical**
* **Recommended Correction:** Wire real `ExoPlayer` + pure-Compose `PlayerSurface`, expose loading/buffering/error/retry overlays, and bind transport, speed, aspect ratio, audio/subtitle tracks, and source switching directly to player callbacks.
* **Expected User Benefit:** Delivers functional, resilient video playback with clear feedback when streams buffer or fail.
* **Evidence:** `VideoPlayerScreen.kt:136-137`, `LiteStreamModels.kt:212-217`, `LiteStreamViewModel.kt:185-209`.

#### UX-02 — All user state (Watchlist, Continue Watching, Downloads, Settings) resets on process death
* **Screen & Component:** App-wide state (`LiteStreamViewModel.kt:47`)
* **Observed Problem:** `LiteStreamUiState` is held only in an in-memory `MutableStateFlow` with no Room/DataStore persistence.
* **Why It Is a UX Problem:** Causes silent data loss whenever Android terminates the background process or the user relaunches the app.
* **Severity:** **Critical**
* **Recommended Correction:** Persist settings in DataStore and watchlist/progress/history/sources in Room; restore state automatically on launch.
* **Expected User Benefit:** Users keep their library, playback resume positions, theme, and source settings reliably across sessions.
* **Evidence:** `LiteStreamViewModel.kt:45-48`, `BASELINE.md` §7 #2.

---

### High (7)

#### UX-03 — Widespread touch targets below the 48dp accessibility minimum
* **Screen & Component:** `HomeScreen`, `LibraryScreen`, `ShowDetailScreen`, `SearchScreen`, `VideoPlayerScreen`, `MorphingBottomBar`
* **Observed Problem:** Primary and secondary interactive controls are sized well below 48dp: hero dots (`5dp` / `14×5dp`), card `⋮` triggers (`22dp`, `24dp`, `26dp`, `28dp`), player fullscreen toggle (`26dp`), landscape top buttons (`30dp`), dock player buttons (`38dp`), landscape skip buttons (`38dp`), and slider height (`22dp`).
* **Why It Is a UX Problem:** Causes frequent mistaps (especially opening a card instead of its `⋮` menu or missing fullscreen/rewind buttons) and fails Android accessibility guidelines for motor-impaired and one-handed users.
* **Severity:** **High**
* **Recommended Correction:** Enforce `Modifier.minimumInteractiveComponentSize()` or `48.dp` hit-target boxes around compact visual icons (keeping visual icon size crisp while expanding clickable bounds to ≥48×48dp).
* **Expected User Benefit:** Eliminates accidental card taps and makes player and card controls reliable one-handed.
* **Evidence:** `HomeAndLibraryScreens.kt:364,430,495,630`, `DetailAndSearchScreens.kt:268,360`, `VideoPlayerScreen.kt:163,174,177,180,192,205,274,300`, `MorphingBottomBar.kt:340,358,385,388,391`.

#### UX-04 — Non-fullscreen screens hard-locked to portrait orientation
* **Screen & Component:** `MainActivity.applySystemBarMode` (`MainActivity.kt:79-87`)
* **Observed Problem:** Whenever `fullscreenLandscape` is false, `MainActivity` forces `ActivityInfo.SCREEN_ORIENTATION_PORTRAIT`.
* **Why It Is a UX Problem:** Breaks tablets, foldables, multi-window split-screen, and users who physically rotate their phone to watch a video in landscape.
* **Severity:** **High**
* **Recommended Correction:** Use `SCREEN_ORIENTATION_UNSPECIFIED` by default, adopt Compose Window Size Classes for adaptive layouts, and allow sensor-driven rotation into fullscreen playback when auto-rotate is enabled.
* **Expected User Benefit:** Natural landscape browsing/watching on phones, tablets, foldables, and split-screen.
* **Evidence:** `MainActivity.kt:79-87`.

#### UX-05 — Missing accessibility semantics on Back/Close button, bottom tabs, and custom switches
* **Screen & Component:** `MorphingBottomBar` (`MorphingBottomBar.kt:232-246,420-445`) & `CompactPixelSwitch` (`PixelSettingsComponents.kt:151-209`)
* **Observed Problem:** (a) Left Back/Close `Surface` renders a `Canvas` icon with zero `contentDescription` (`MorphingBottomBar.kt:244`); (b) `DockTabItem` uses `.clickable(indication = null)` without `Role.Tab` or `selected` semantics (`MorphingBottomBar.kt:431-444`); (c) `CompactPixelSwitch` is a plain clickable `Box` inside an already-clickable `PixelSwitchRow` `Surface`, lacking `Role.Switch` / `toggleable` semantics and creating nested focusable targets (`PixelSettingsComponents.kt:162,198`).
* **Why It Is a UX Problem:** TalkBack and keyboard/switch-access users cannot identify the Back/Close button, do not hear which tab is active, and hear duplicate unlabeled controls on every settings switch row.
* **Severity:** **High**
* **Recommended Correction:** Add dynamic `contentDescription` (`"Close search"` / `"Navigate back"`), merge semantics with `Role.Tab` + `selected`, and use `Modifier.toggleable(role = Role.Switch)` on `PixelSwitchRow` (removing inner clickable on `CompactPixelSwitch`).
* **Expected User Benefit:** Full screen-reader and keyboard usability across navigation and all 13 settings pages.
* **Evidence:** `MorphingBottomBar.kt:232-246,431-444`, `PixelSettingsComponents.kt:159-209`.

#### UX-06 — Misleading `MoreVert` dock button silently toggles Dark Theme
* **Screen & Component:** `MorphingBottomBar` on `ShowDetailScreen` & `SettingsHubScreen` (`LiteStreamApp.kt:211-214`, `MorphingBottomBar.kt:406-408`)
* **Observed Problem:** The right capsule shows a `MoreVert` (`⋮`) icon with `contentDescription = "More options"`, yet tapping it calls `viewModel.toggleDarkTheme()`.
* **Why It Is a UX Problem:** Violates interaction consistency and user expectations — users tapping "More options" on a show detail page expect share/download/refresh actions, not an abrupt theme flash.
* **Severity:** **High**
* **Recommended Correction:** Wire `Detail`'s `⋮` capsule to open `SplitContextMenuOverlay` for the current show; on `SettingsHub`, either remove the right capsule (`RightCapsuleMode.NONE`) or replace it with an explicit "About / Reset" menu (Dark theme already has a dedicated switch on `SettingsHub`).
* **Expected User Benefit:** Predictable contextual menus and zero accidental theme changes.
* **Evidence:** `LiteStreamApp.kt:211-214`, `MorphingBottomBar.kt:112-117,406-408`.

#### UX-07 — Missing empty, loading, and error states across Home, Library, Search, and Settings
* **Screen & Component:** `HomeScreen`, `LibraryScreen`, `SearchScreen`, `SettingsHubScreen`
* **Observed Problem:** (a) Tapping the `"Series"` filter chip on `HomeScreen` produces 0 matching items (`LiteStreamModels.kt:198` has `"Series"` but no item in `initialItems` has `category == "Series"`), leaving both rails blank with no message; (b) `LibraryScreen` shows empty whitespace if a segment has 0 items; (c) `SearchScreen` shows blank space on 0 matches; (d) `SettingsHubScreen` leaves empty section headers (`SOURCES & INTEGRATIONS`, etc.) when search filters all rows out.
* **Why It Is a UX Problem:** Users cannot tell whether content is loading, broken, or genuinely empty, nor how to recover (e.g., reset filter or browse catalog).
* **Severity:** **High**
* **Recommended Correction:** Add dedicated empty, loading (skeleton/progress), and error+retry states on all data-driven screens; hide empty Settings section headers when filtered to 0 items; ensure filter chips match actual categories.
* **Expected User Benefit:** Clear feedback and one-tap recovery whenever a filter, search, or network call returns no items.
* **Evidence:** `HomeAndLibraryScreens.kt:94-97,144,164,549-555`, `DetailAndSearchScreens.kt:294-301`, `SettingsScreens.kt:188-242`, `LiteStreamModels.kt:198,220-359`.

#### UX-08 — Hardcoded `"Allowed"` permission badges misrepresent actual Android privacy state
* **Screen & Component:** `SettingsSubpageScreen` -> `PRIVACY` (`SettingsScreens.kt:429-436`)
* **Observed Problem:** The Notifications, Music & videos, and Install app updates rows hardcode `badgeText = "Allowed"` and display `"allowed"` toasts on tap without checking Android runtime permissions (`READ_MEDIA_VIDEO` and `REQUEST_INSTALL_PACKAGES` are not even declared in `AndroidManifest.xml`).
* **Why It Is a UX Problem:** Misleads privacy-conscious users about what permissions the app holds and provides no working path to grant or revoke permissions in system settings.
* **Severity:** **High**
* **Recommended Correction:** Query real Android permission status on `ON_RESUME`, remove undeclared/unused permissions, and open the appropriate system permission prompt or App Info intent on tap.
* **Expected User Benefit:** Accurate privacy transparency and real control over device permissions.
* **Evidence:** `SettingsScreens.kt:429-436`, `AndroidManifest.xml:3-5`.

#### UX-09 — Dead/broken interactive controls across Home, Detail, Context Menu, and Player
* **Screen & Component:** `HomeScreen`, `ShowDetailScreen`, `SplitContextMenuOverlay`, `VideoPlayerScreen`
* **Observed Problem:**
  1. `SectionRowHeader` (`HomeAndLibraryScreens.kt:137,157,180`) renders a clickable row with a `>` chevron and `onClick = {}`.
  2. `SplitContextMenu` red `"Remove"` button (`SplitContextMenu.kt:143-148`) only calls `onDismiss()`.
  3. `ShowDetailScreen` split-menu `"Play from beginning"` and `"Play 4K HDR Direct CDN"` both call `onPlayEpisode(0, splitOrigin)` identically (`DetailAndSearchScreens.kt:170-171`).
  4. Episode row `⋮` opens the show-level menu (`LiteStreamApp.kt:125,223`), so `"Play now"` plays Episode 0 instead of the tapped episode.
  5. Player `"Act II ›"` chapter pill (`VideoPlayerScreen.kt:269-271`) displays a chevron affordance with no click handler.
* **Why It Is a UX Problem:** Breaks trust and creates dead ends where visible affordances promise actions that fail or execute the wrong target.
* **Severity:** **High**
* **Recommended Correction:** Wire every visible interactive affordance to its real action (or remove the chevron/button if no destination exists); pass `episodeIndex` into `ContextMenuRequest` when opened from an episode row.
* **Expected User Benefit:** Every button behaves as labeled with zero dead taps.
* **Evidence:** `HomeAndLibraryScreens.kt:137,157,180`, `SplitContextMenu.kt:143-148`, `DetailAndSearchScreens.kt:170-171,271`, `LiteStreamApp.kt:125,223`, `VideoPlayerScreen.kt:269-271`.

---

### Medium (8)

#### UX-10 — Cast icon on Home & Library hijacks navigation into Video Player
* **Screen & Component:** `HomeScreen` & `LibraryScreen` top bar Cast button (`LiteStreamApp.kt:96-99,110-113`), `SplitContextMenuOverlay` Cast submenu (`SplitContextMenu.kt:177-183`, `LiteStreamApp.kt:226-231`)
* **Observed Problem:** Tapping Cast on Home or Library forces navigation to `VideoPlayerScreen` for `items.first()` ("The Morning Show") just to show the Cast sheet; picking a specific device in `SplitContextMenu` ignores the device ID and re-opens the Cast sheet inside the player.
* **Why It Is a UX Problem:** Unexpectedly launches playback of an unrelated show and adds redundant confirmation steps.
* **Severity:** **Medium**
* **Recommended Correction:** Host the Cast `ModalBottomSheet` at root level (`LiteStreamApp`) so users can connect/disconnect Cast from any screen without navigating, and pass the selected `device.id` directly from `SplitContextMenu`.
* **Expected User Benefit:** Faster, non-disruptive Cast connection from anywhere in the app.
* **Evidence:** `LiteStreamApp.kt:96-99,110-113,226-231`, `SplitContextMenu.kt:177-183`.

#### UX-11 — Switching episodes in Player pushes duplicate Player routes onto the back stack
* **Screen & Component:** `VideoPlayerScreen` Episodes tab (`LiteStreamApp.kt:139`, `LiteStreamViewModel.kt:65-70`)
* **Observed Problem:** Selecting another episode calls `navigateTo(ScreenRoute.Player(item.id, epIdx))`, which appends a new `Player` route to `backStack` instead of replacing the current player route.
* **Why It Is a UX Problem:** After watching 4 episodes, pressing Back cycles backwards through every prior episode instead of returning to Show Detail/Home.
* **Severity:** **Medium**
* **Recommended Correction:** Replace the top `ScreenRoute.Player` entry in `backStack` (or update `episodeIndex` in place) when switching episodes inside the player.
* **Expected User Benefit:** Single back gesture always exits the player cleanly.
* **Evidence:** `LiteStreamApp.kt:139`, `LiteStreamViewModel.kt:65-70`.

#### UX-12 — Predictive back animates full-screen shrink even when back only closes an overlay or fullscreen
* **Screen & Component:** `PredictiveBackContainer` (`LiteStreamApp.kt:80`, `PredictiveBackContainer.kt:77-106`, `LiteStreamViewModel.kt:91-104`)
* **Observed Problem:** `canGoBack` is `true` when `contextMenu != null` or `isLandscapeFullscreen == true`, causing the entire screen to shrink to `0.89x` and peek `previousRoute` during a back swipe even though committing back only dismisses the popup or exits fullscreen.
* **Why It Is a UX Problem:** Visual preview contradicts the actual back outcome, causing disorientation.
* **Severity:** **Medium**
* **Recommended Correction:** Gate screen-level peeking/scaling strictly to route pops (`backStack.size > 1 && contextMenu == null && !isLandscapeFullscreen && !anyPlayerSheetOpen`); handle overlay/fullscreen dismissal with dedicated `BackHandler`.
* **Expected User Benefit:** Accurate 1:1 predictive back preview that matches what happens on release.
* **Evidence:** `LiteStreamApp.kt:80`, `PredictiveBackContainer.kt:77-106`, `LiteStreamViewModel.kt:91-104`.

#### UX-13 — Search lacks clear-query button, auto-focus, and dynamic history; Settings search ignores sub-page controls
* **Screen & Component:** `MorphingBottomBar` (`MorphingBottomBar.kt:303-328`), `SearchScreen` (`DetailAndSearchScreens.kt:286-373`), `SettingsHubScreen` (`SettingsScreens.kt:140-172,190`)
* **Observed Problem:** Neither search input has a clear (`✕`) icon; entering `Search` does not auto-focus the text field or open the keyboard; recent searches never update; Settings search only checks the 13 sub-page titles/subtitles, not individual toggles inside them.
* **Why It Is a UX Problem:** Increases steps per task (backspacing manually, extra tap to focus) and makes deep settings hard to find.
* **Severity:** **Medium**
* **Recommended Correction:** Add trailing clear icon when query is non-empty, request focus on `ScreenRoute.Search` entry, record submitted searches, and index sub-page setting titles in Settings search.
* **Expected User Benefit:** Faster search entry, one-tap clearing, and instant discovery of nested settings.
* **Evidence:** `MorphingBottomBar.kt:303-328`, `SettingsScreens.kt:140-172,190,209,228`.

#### UX-14 — Portrait `MoreDrawer` lacks scrollability and bottom dock clearance; landscape controls never auto-hide
* **Screen & Component:** `VideoPlayerScreen` (`VideoPlayerScreen.kt:153-209,418-444`)
* **Observed Problem:** `MoreDrawer` uses `fillMaxHeight()` with `12.dp` vertical padding and a non-scrollable `Column`, which can overlap `MorphingBottomBar` in portrait and clip items at 130%–200% font scale or in landscape; landscape overlays remain permanently visible unless the user locks controls.
* **Why It Is a UX Problem:** Obstructs or clips player settings (Sleep timer, Anime4K) on shorter viewports and obscures video content during landscape viewing.
* **Severity:** **Medium**
* **Recommended Correction:** Make `MoreDrawer` vertically scrollable (`verticalScroll`) with bottom dock clearance in portrait; add tap-to-toggle + 3–4s auto-hide timer for landscape controls.
* **Expected User Benefit:** Unobstructed fullscreen viewing and accessible player settings at any font scale.
* **Evidence:** `VideoPlayerScreen.kt:153-209,418-444`.

#### UX-15 — Submenu hardcoded vertical offsets and `42–44dp` rows in `SplitContextMenu`
* **Screen & Component:** `SplitContextMenuOverlay` (`SplitContextMenu.kt:159,225,247`)
* **Observed Problem:** Layer 2 submenu uses hardcoded `padding(top = 136.dp / 92.dp)` and fixed `44.dp`/`42.dp` row heights.
* **Why It Is a UX Problem:** At 150%–200% font scale, fixed row heights clip text and hardcoded top offsets misalign the submenu from its parent row.
* **Severity:** **Medium**
* **Recommended Correction:** Use `defaultMinSize(minHeight = 48.dp)` on menu rows and anchor Layer 2 relative to the measured parent row bounds instead of hardcoded dp offsets.
* **Expected User Benefit:** Clean submenu alignment and readable text across all accessibility font scales.
* **Evidence:** `SplitContextMenu.kt:159,225,247`.

#### UX-16 — Hardcoded strings, personal profile info, and non-editable / mis-modeled settings controls
* **Screen & Component:** `SettingsScreens.kt:129-134,282,293,331,381` & all screens
* **Observed Problem:** All strings are hardcoded in Kotlin (zero `strings.xml`, blocking localization/RTL §3.3); Settings Hub hardcodes `"Sumit Ray"` / `"SR"` / `"LiteStream · Pixel 8a"`; `torrServerUrl` is displayed without an edit field; Telegram/YouTube sign-in use bare toggles; `SOURCES` references `"Aniyomi / Mihon repos"` (manga) and `DOWNLOADS` omits `showDownloadTips` (`LiteStreamModels.kt:168`).
* **Why It Is a UX Problem:** Prevents localization, exposes hardcoded developer info, and leaves settings controls incomplete or confusing.
* **Severity:** **Medium**
* **Recommended Correction:** Move all UI strings to `res/values/strings.xml`, replace hardcoded profile with an editable local profile (or generic Settings header), add a dialog/text field for editable URLs, and align Settings sub-pages with confirmed PRD scope.
* **Expected User Benefit:** Localization-ready UI with honest, functional settings controls.
* **Evidence:** `SettingsScreens.kt:129-134,282,293,331,381`, `LiteStreamModels.kt:168`.

#### UX-17 — ShowDetail hides episode watch progress and `DockTabItem` removes press feedback
* **Screen & Component:** `ShowDetailScreen` (`DetailAndSearchScreens.kt:225-277`), `MorphingBottomBar` (`MorphingBottomBar.kt:434-438`)
* **Observed Problem:** `Episode.progress` (`LiteStreamModels.kt:53`) is populated in the data model but never rendered in the episode list; `DockTabItem` explicitly disables ripple/press feedback (`indication = null`).
* **Why It Is a UX Problem:** Users cannot see which episodes they've already watched or partially watched on Show Detail, and root tab taps lack tactile visual press feedback.
* **Severity:** **Medium**
* **Recommended Correction:** Render a subtle progress bar or watched checkmark on episode rows; restore M3 ripple/state-layer feedback on `DockTabItem`.
* **Expected User Benefit:** Faster episode selection and clearer tactile confirmation on navigation taps.
* **Evidence:** `LiteStreamModels.kt:53`, `DetailAndSearchScreens.kt:225-277`, `MorphingBottomBar.kt:434-438`.

---

### Low / Visual Polish (2)

#### UX-18 — Tight or inverted line heights risk vertical text clipping
* **Screen & Component:** `PosterCard` (`HomeAndLibraryScreens.kt:508-510`) and `HeroBanner` tagline (`HomeAndLibraryScreens.kt:307-308`)
* **Observed Problem:** `PosterCard` sets `fontSize = 14.sp` with `lineHeight = 13.sp` (smaller than font size); Hero tagline sets `fontSize = 14.sp` with `lineHeight = 15.sp`.
* **Why It Is a UX Problem:** Visual polish / legibility defect — multi-line titles clip ascenders/descenders, especially at larger system font scales.
* **Severity:** **Low**
* **Recommended Correction:** Use Material 3 typography tokens (`titleSmall` / `bodyMedium`) or set `lineHeight >= fontSize + 4.sp` (e.g., `18.sp`–`20.sp`).
* **Expected User Benefit:** Crisp, legible two-line poster titles and hero taglines.
* **Evidence:** `HomeAndLibraryScreens.kt:307-308,508-510`.

#### UX-19 — `SnackbarHost` fixed bottom padding in landscape fullscreen
* **Screen & Component:** `LiteStreamApp` (`LiteStreamApp.kt:235-240`)
* **Observed Problem:** `SnackbarHost` always applies `padding(bottom = 80.dp)` even when `hideDock` is `true` in landscape fullscreen, floating awkwardly high over the video scrubber.
* **Why It Is a UX Problem:** Minor visual layout imperfection during fullscreen player toasts (e.g., speed/aspect ratio changes).
* **Severity:** **Low**
* **Recommended Correction:** Animate bottom padding to `16.dp` (or top-center toast pill) when `hideDock == true`.
* **Expected User Benefit:** Cleaner fullscreen feedback that stays clear of the video scrubber.
* **Evidence:** `LiteStreamApp.kt:60-61,235-240`.

---

## 3. Existing Usability Strengths (Preserve These)

1. **Zero-Duplication Portrait Player Chrome (`VideoPlayerScreen.kt:79-85`, `MorphingBottomBar.kt:330-394`):** Moving Play/Pause, Rewind/Forward, Cast, CC, and Settings into the persistent bottom bar keeps the 16:9 video frame uncluttered and effortlessly thumb-reachable.
2. **Cohesive 1:1 Predictive Back + Morphing Dock (`PredictiveBackContainer.kt:57-73`, `MorphingBottomBar.kt:174-178`):** Interpolating the 3-capsule dock continuously with gesture progress creates strong spatial continuity between root tabs and deep routes.
3. **Scroll-Compacting Dock (`HomeAndLibraryScreens.kt:85-88`, `MorphingBottomBar.kt:195-199`):** Compacting the root dock to `0.84x` on scroll frees vertical viewport space while keeping navigation visible.
4. **Deterministic Single-Pass Context Menu (`SplitContextMenu.kt:108-209`):** Measuring and placing the anchored `Popup` in a single `Layout` pass eliminates 2-frame jump/clip glitches and guards against overlapping the bottom dock (`dockGuardPx`).
5. **Clean Visual Grouping in Settings (`PixelSettingsComponents.kt:54-69`, `LiteStreamTheme.kt:76-93`):** Pixel Android 16 grouped pill-rows (`24.dp` outer / `4.dp` inner corners, `2.dp` row gaps) create clear visual chunking across dense settings pages.

---

## 4. Summary of Recommended Improvements (Priority Order)

1. **Core Functionality & Persistence (UX-01, UX-02):** Wire real Media3 `PlayerSurface` + catalog/source repository + Room/DataStore persistence before or during Stage 11.
2. **Accessibility & Adaptive Basics (UX-03, UX-04, UX-05):** Raise all interactive hit targets to ≥48dp, remove forced portrait lock in favor of Window Size Classes, and add proper semantics (`contentDescription`, `Role.Tab`, `Role.Switch`).
3. **Trust & Interaction Consistency (UX-06, UX-07, UX-08, UX-09):** Fix `MoreVert` dark-theme behavior, add empty/loading/error states everywhere, query real Android permissions, and wire or remove every dead control.
4. **Navigation & Player Ergonomics (UX-10–UX-17):** Root-level Cast sheet, replace-in-place episode switching, accurate predictive-back scoping, searchable/clearable inputs, scrollable `MoreDrawer` with auto-hiding landscape controls, and `strings.xml` externalization.
5. **Typography & Fullscreen Polish (UX-18, UX-19):** Fix tight line heights and fullscreen snackbar placement.
