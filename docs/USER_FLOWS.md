# Stage 5 — User Flows & Interaction Specifications (`USER_FLOWS.md`)

**Project:** LiteStream (`skray9403/litestream-v4`)  
**Inputs Read:** `STAGE_PLAN.md`, `PRD.md`, `INFORMATION_ARCHITECTURE.md`, `UX_AUDIT.md`  
**Output Written:** `docs/USER_FLOWS.md`  
**Role:** Senior UX Interaction Designer  
**Constraint:** Interaction and flow specification only — no visual screen design, no source code edits.

---

## 1. End-to-End Core User Flows (P0 & P1)

### Flow 1 — First-Time Launch vs. Returning Launch (`F1`, `F2`, `F9`)
* **Entry Point:** Launcher icon (`MainActivity`, `ACTION_MAIN`).
* **User Action:** Opens LiteStream.
* **App Response:**
  1. Reads persisted theme (`System` / `Light` / `Dark`) from DataStore and local library/sources from Room.
  2. **Returning User (≥1 source configured):** Loads `ScreenRoute.Home` with cached catalog immediately (stale-while-revalidate), refreshes remote metadata/rails asynchronously, and restores `Continue Watching` progress.
  3. **First-Time User (0 sources configured):** Renders `ScreenRoute.Home` in **Empty-Source Onboarding State** (inline banner: *"Add a streaming source to start watching"* with primary CTA -> `SettingsSub(SOURCES)` + browsable local Watchlist/metadata if cached — fixes `UX-07`).
* **Failure / Offline:** If offline with cache -> show cached catalog + non-blocking *"Offline — showing saved catalog"* banner; if offline with empty cache -> show Offline Empty State with *"Retry"* and *"Open Library"* buttons.
* **Cancellation / Back:** System back on `Home` exits app cleanly.

### Flow 2 — Home Discovery, Filtering & Quick Play (`F1`, `F7`, `F8`)
* **Entry Point:** `ScreenRoute.Home`.
* **User Actions & Responses:**
  * Tap hero carousel dot or swipe hero -> updates `heroIndex` smoothly.
  * Tap Hero Primary CTA (`Play` / `Resume S1, E5`) -> navigates via Container Transform (310ms) to `ScreenRoute.Player(itemId, resumeEpIdx)`, automatically selecting the last working `StreamSource` for that title (`COMPETITIVE_RESEARCH.md` §3.1).
  * Tap Hero Watchlist squircle -> persists `inWatchlist` in Room and shows Snackbar (*"Saved to Watchlist"* / *"Removed from Watchlist"*).
  * Tap Category Filter Chip -> filters rails against real catalog categories; if 0 matches -> renders inline Empty Filter State with *"Reset to All"* CTA (fixes `UX-07`).
  * Scroll vertically -> compacts `MorphingBottomBar` to `0.84x` on Compact widths.
  * Tap any card -> pushes `ScreenRoute.Detail(itemId)` via Shared Axis X (260ms).
  * Tap card `⋮` (≥48dp hit target) -> opens `SplitContextMenuOverlay` anchored to trigger bounds.
* **Back / Cancel:** Predictive back from `Detail` returns to `Home` preserving scroll position and active filter chip.

### Flow 3 — Unified Library Management (`F2`, `F8`)
* **Entry Point:** `Library` tab in `MorphingBottomBar` (Compact) or `NavigationRail` (Medium/Expanded).
* **User Actions & Responses:**
  * Tap `ConnectedSegmentedBar` segment (`Up Next` / `Watchlist` / `Downloads` [P2]) -> queries persisted Room list for that segment.
  * If segment has 0 items -> displays segment-specific Empty State (*"Nothing in Up Next yet"*, *"Your Watchlist is empty"*, *"No offline downloads"*) with *"Browse Home"* CTA (fixes `UX-07`).
  * Tap row -> pushes `ScreenRoute.Detail(itemId)`.
  * Tap row `⋮` -> opens `SplitContextMenuOverlay`; tapping `Remove` removes from `Up Next` (clears progress), `Watchlist` (unbookmarks), or `Downloads` (deletes local file after confirmation) with **Undo** Snackbar (fixes `UX-09`).
* **Back / Cancel:** Switching back to `Home` preserves selected `LibrarySegment`.

### Flow 4 — Show Detail, Episode Selection & Split Play (`F3`, `F8`)
* **Entry Point:** Card/row tap from `Home`, `Library`, or `Search`.
* **User Actions & Responses:**
  * Shows backdrop, metadata, Watchlist toggle, conditional Download button (P2), synopsis, and episode list with **per-episode progress bar / watched check** (fixes `UX-17`).
  * Tap Split Button Primary (`Resume S1, E5` / `Play Movie`) -> opens `ScreenRoute.Player(itemId, resumeEpIdx)` at saved position.
  * Tap Split Button Trailing Dropdown (`▾`):
    * *"Play from beginning"* -> opens `Player(itemId, 0, startPositionMs = 0L)` (fixes `UX-09`).
    * *"Play 4K HDR Direct CDN"* (or highest quality source) -> opens `Player(itemId, resumeEpIdx, preferredSourceId = bestId)` (fixes `UX-09`).
    * *"Download Season"* (P2) -> queues download or opens quality confirmation.
  * Tap Episode Row -> opens `Player(itemId, epIdx)`.
  * Tap Episode `⋮` -> opens **episode-scoped** `SplitContextMenuOverlay` (`Play this episode`, `Mark watched/unwatched`, `Download episode` [P2], `Cast episode` — fixes `UX-09`).
  * Tap Right Dock `⋮` -> opens show-scoped `SplitContextMenuOverlay` (fixes `UX-06`).
* **Loading / Failure:** Shows skeleton shimmer while fetching episode metadata; on network error shows inline *"Couldn't load episodes"* + *"Retry"* button.

### Flow 5 — Video Playback, Source Failover, Fullscreen & PiP (`F5`, `F6`)
* **Entry Point:** Hero CTA (`Home`), Play/Episode tap (`Detail`), or `Play now` (`SplitContextMenu`).
* **User Actions & Responses:**
  1. **Startup & Buffering:** Instantiates/binds `ExoPlayer` + pure-Compose `PlayerSurface`, displays centered loading spinner over video frame until `STATE_READY`.
  2. **Portrait Mode:** Transport (`Rewind 10s`, `Play/Pause`, `Forward 10s`) and utility cluster (`Cast`, `CC`, `Settings`) live in `MorphingBottomBar`; below video sit `Sources (N)` and `Episodes (N)` tabs.
  3. **Source Failover:**
     * Automatic/Manual: If `ExoPlayer` emits HTTP 4xx/5xx, timeout, or `MediaCodec` audio/video decoder error -> displays inline error banner (*"Source failed — trying next mirror"* or *"Try another source / Retry"*) with 1-tap failover to the next ranked `StreamSource` (and software audio fallback when available, addressing Findroid `#1332` & `UX-01`).
     * Tapping a source in `Sources (N)` switches `MediaItem` preserving current playback timestamp (`currentPositionMs`) and remembers that source for future resume.
  4. **Episode Switch:** Tapping an episode in `Episodes (N)` **replaces** the top `ScreenRoute.Player` route in place (does NOT push onto `backStack` — fixes `UX-11`).
  5. **20:9 Landscape Fullscreen & Auto-Hide:** Tapping Fullscreen (or physically rotating device when auto-rotate is on — fixes `UX-04`) hides `MorphingBottomBar`, enters immersive system bars, and shows YouTube-style overlay that **auto-hides after 3.5s** of inactivity (tap video surface to toggle — fixes `UX-14`). Skip Intro/Outro pill stays **decoupled** from control visibility (Findroid `#833`).
  6. **Lock Mode:** Tapping `Lock controls` in `MoreDrawer` hides all overlays except a brief *"Tap to unlock controls"* pill.
  7. **Audio & Subtitles (`CC`):** Opens `ModalBottomSheet` populated from real `ExoPlayer.currentTracks` (audio tracks, subtitle tracks, Off, subtitle size/delay).
  8. **More Drawer (`⚙`):** Opens **vertically scrollable** right panel with bottom dock inset clearance in portrait (`UX-14`): Speed, Aspect ratio, PiP, Lock controls, Video details, Rotate video, Sleep timer, Anime4K (P2).
  9. **Picture-in-Picture (`F6`):** Tapping PiP (or pressing Home while playing with `autoPipOnHome == true`) calls `enterPictureInPictureMode` (16:9 `Rational`), hides all Compose overlays/sheets, and binds remote Play/Pause/Seek PiP actions.
* **Back / Cancellation Hierarchy (fixes `UX-12`):**
  1. If `AudioSheet`, `CastSheet`, or `MoreDrawer` is open -> close overlay (no screen predictive-back shrink).
  2. Else if `isLocked` -> pulse *"Tap to unlock controls"* pill (ignore accidental back).
  3. Else if `isLandscapeFullscreen` -> exit fullscreen to portrait (no screen predictive-back shrink).
  4. Else -> 1:1 `PredictiveBackHandler` pops `Player`, persists playback position to Room (unless `incognitoMode == true`), and releases/pauses player.

### Flow 6 — Global Search (`F4`)
* **Entry Point:** Search capsule in `MorphingBottomBar` (`Home`/`Library`) or `NavigationRail`.
* **User Actions & Responses:**
  1. Entering `Search` morphs the bottom dock into the search input capsule, **auto-focuses** the field, and opens the IME keyboard (`UX-13`).
  2. When query is blank -> shows persisted `Recent Searches` chips (tappable to fill query; long-press/✕ to delete) + trending items.
  3. While typing (debounced 250ms) -> shows trailing **Clear (`✕`)** button (`UX-13`), queries local catalog + enabled remote sources, shows loading indicator while fetching, and renders results list.
  4. If 0 matches -> displays *"No results for '<query>'"* empty state with *"Clear search"* CTA (`UX-07`).
* **Back / Cancel:** Tapping morphing Close (`✕`) capsule or Back closes IME and pops to previous root tab.

### Flow 7 — Root Cast Connection (`F5`, `UX-10`)
* **Entry Point:** Cast pill on `Home`/`Library`, Cast icon in `Player`, or device tap in `SplitContextMenuOverlay`.
* **User Actions & Responses:**
  * From `Home`/`Library`/`Player`: Opens root-hosted `CastSheet` **without changing current route** (`UX-10`). Scans local receivers; shows loading state while discovering, empty state (*"No Cast devices found on Wi-Fi"*) if none detected, or device list.
  * From `SplitContextMenuOverlay`: Selecting a device connects directly to that `deviceId` (skipping redundant sheet open — `UX-10`).
  * Failure: Shows *"Couldn't connect to <device>"* Snackbar with *"Retry"*.

### Flow 8 — Settings, Deep Search & Live Permissions (`F9`, `F10`)
* **Entry Point:** Profile/Settings pill on `Home` or `Library`.
* **User Actions & Responses:**
  * `SettingsHub`: Displays editable local profile header (`UX-16`), deep search bar (with clear `✕` button, filtering both sub-page titles and nested setting labels, hiding empty section headers, and showing *"No matching settings"* on 0 hits — `UX-07`, `UX-13`), Theme selector (`System`/`Light`/`Dark`), and 3 groups.
  * `SettingsSub(page)`: Persists every toggle/chip/URL dialog immediately to DataStore.
  * `SettingsSub(VIDEO_QUALITY)`: Tapping `TorrServer` endpoint opens a URL edit dialog with validation (`http://` or `https://`).
  * `SettingsSub(PRIVACY)`: Queries live Android permission state on `ON_RESUME` for declared permissions only (`POST_NOTIFICATIONS` on API 33+, `UX-08`).
    * **Permission Denied (1st time):** Requests runtime permission via `ActivityResultContracts.RequestPermission`.
    * **Permission Permanently Denied / Revoked:** Opens Android App Info / Notification Settings intent (`ACTION_APP_NOTIFICATION_SETTINGS`), and updates badge automatically on return.

---

## 2. Mermaid Flow Diagrams

### 2.1 Playback, Source Failover & Interruption State Machine
```mermaid
flowchart TD
    Start["Entry: Hero CTA / Detail Play / Context Menu"] --> Load["Bind ExoPlayer + PlayerSurface (Buffering)"]
    Load -->|STATE_READY| Playing["Playing (Portrait or 20:9 Landscape)"]
    Load -->|HTTP / Timeout / Codec Error| Fail{"Auto-Failover Mirror Available?"}
    Fail -->|Yes| NextSrc["Switch to Next Ranked Source (Keep Position)"] --> Load
    Fail -->|No| ErrUI["Inline Error Overlay: Retry / Pick Source"]
    ErrUI -->|Tap Source or Retry| Load

    Playing -->|Tap Fullscreen or Rotate| Land["20:9 Landscape Fullscreen (Auto-Hide 3.5s)"]
    Land -->|Tap Lock| Locked["Locked Mode (Unlock Pill Only)"]
    Locked -->|Tap Unlock| Land
    Land -->|Back / Exit Fullscreen| Playing

    Playing -->|Home Gesture & Auto-PiP or PiP Action| PiP["PiP Mode (Overlays Hidden)"]
    PiP -->|Tap Expand| Playing
    PiP -->|Close PiP| SaveExit["Persist Progress (if not Incognito) & Release"]

    Playing -->|Audio Focus Loss / Incoming Call| Paused["Paused (Preserve Position)"]
    Paused -->|Focus Regained / User Tap Play| Playing
    Playing -->|Back Gesture (No Overlay Open)| SaveExit
```

### 2.2 Permission Request, Denial & Revocation Flow (`POST_NOTIFICATIONS`)
```mermaid
flowchart TD
    Entry["User Enables Notifications or Taps Privacy -> Notifications"] --> Check{"API >= 33?"}
    Check -->|No| Granted["Badge: Allowed (System Default)"]
    Check -->|Yes| Query{"checkSelfPermission == GRANTED?"}
    Query -->|Yes| Granted
    Query -->|No| Rationale{"shouldShowRequestPermissionRationale?"}
    Rationale -->|Yes / First Ask| Prompt["Launch System Permission Dialog"]
    Prompt -->|User Grants| Granted
    Prompt -->|User Denies| Denied["Badge: Denied + Non-Blocking Explanation"]
    Rationale -->|Permanently Denied| AppSettings["Open Android App Notification Settings"]
    AppSettings -->|User Returns ON_RESUME| Query
    Granted -->|User Revokes in OS Settings -> ON_RESUME| Denied
```

---

## 3. Screen Transition Specifications

| Transition | Trigger | Motion Spec | Back Behavior |
| --- | --- | --- | --- |
| `Home <-> Library` | Root tab tap | Fade-through (`150ms` in / `120ms` out) | `Library` back -> `Home`; `Home` back -> exit app |
| `Any -> Detail / Search / SettingsHub / SettingsSub` | Forward navigation | M3 Shared Axis X (`260ms`, ±30dp glide, `EmphasizedDecelerate`) | 1:1 `PredictiveBackContainer` (`0.89x` scale, `28dp` corners, peeking `previousRoute`, 1:1 dock morph) |
| `Any -> Player` | Play / Episode tap | M3 Container Transform (`310ms`, origin-scaled expansion) | 1:1 `PredictiveBackContainer` (only when no sheet/drawer/fullscreen active) |
| `Player(ep A) -> Player(ep B)` | Episodes tab tap | In-place route replacement (crossfade `150ms`, no back-stack push) | Single Back pops directly to pre-Player route (`UX-11`) |
| `Overlay / Sheet / Drawer / Fullscreen` | Trigger tap | Scrim fade + sheet/drawer slide (`140–220ms`) | Dedicated `BackHandler` closes overlay/fullscreen without triggering route predictive-back (`UX-12`) |
| `Reduced Motion (Animator Scale = 0)` | OS Accessibility setting | Disable slide/scale transforms; use instant cut or short opacity crossfade (`<= 100ms`) | Immediate commit without scale scrub |

---

## 4. Complete Interactive Element Behaviour Matrix

Every visible interactive element defined in `INFORMATION_ARCHITECTURE.md` has a defined behaviour:

| Screen / Surface | Interactive Element | Defined Behaviour |
| --- | --- | --- |
| `MorphingBottomBar` | `Home` / `Library` tabs | Switch root tab (ripple feedback + `Role.Tab` semantics); scroll-to-top if re-tapping active root tab. |
| `MorphingBottomBar` | Left Back / Close capsule | Dynamic `contentDescription` (`"Close search"` / `"Navigate back"`); executes `popBack()`. |
| `MorphingBottomBar` | Right `Search` capsule | Opens `ScreenRoute.Search` and auto-focuses input. |
| `MorphingBottomBar` | Right `MoreVert` (`Detail` only) | Opens show-scoped `SplitContextMenuOverlay` (never toggles dark theme). |
| `MorphingBottomBar` | Search `BasicTextField` + Clear `✕` | Filters search results live (250ms debounce); `✕` clears query without closing Search. |
| `MorphingBottomBar` | Player `Rewind 10s` / `Play-Pause` / `Forward 10s` | Seeks/toggles `ExoPlayer` (≥48dp hit target). |
| `MorphingBottomBar` | Player `Cast` / `CC` / `Settings` | Opens Root `CastSheet`, `AudioSubtitlesSheet`, or `MoreDrawer` (≥48dp hit target). |
| `HomeScreen` | Top `Cast` pill | Opens Root `CastSheet` without leaving `Home`. |
| `HomeScreen` | Top Profile/Settings pill | Pushes `ScreenRoute.SettingsHub`. |
| `HomeScreen` | Hero `Play/Resume` CTA | Opens `Player` at saved episode/position with remembered source. |
| `HomeScreen` | Hero Watchlist squircle | Toggles & persists `inWatchlist` + Snackbar. |
| `HomeScreen` | Hero carousel dots | Switches `heroIndex` (≥48dp hit area wrapping visual dot). |
| `HomeScreen` | Category filter chips | Filters rails; shows empty filter state + reset CTA if 0 matches. |
| `HomeScreen` | Media card / Card `⋮` | Card pushes `Detail(itemId)`; `⋮` (≥48dp) opens item-scoped `SplitContextMenuOverlay`. |
| `LibraryScreen` | `Up Next` / `Watchlist` / `Downloads` segments | Switches persisted list view; shows segment empty state if 0 items. |
| `LibraryScreen` | Row / Row `⋮` | Row pushes `Detail(itemId)`; `⋮` (≥48dp) opens item-scoped `SplitContextMenuOverlay`. |
| `ShowDetailScreen` | Split Primary Play button | Opens `Player` at resume episode & saved position. |
| `ShowDetailScreen` | Split Dropdown (`▾`) items | Distinct actions: *"Play from beginning"* (`pos = 0`), *"Play best source"* (selects top source), *"Download Season"* (P2). |
| `ShowDetailScreen` | Watchlist / Download buttons | Toggles Watchlist in Room / queues Download (P2). |
| `ShowDetailScreen` | Episode row / Episode `⋮` | Row opens `Player(itemId, epIdx)`; `⋮` opens **episode-scoped** `SplitContextMenuOverlay`. |
| `VideoPlayerScreen` | Video surface tap | In Landscape: toggles overlay visibility + resets 3.5s auto-hide timer; double-tap left/right seeks by `doubleTapSeekSec`. |
| `VideoPlayerScreen` | Scrubber `Slider` | Seeks `ExoPlayer` smoothly; displays live preview timecode. |
| `VideoPlayerScreen` | Fullscreen / Exit Fullscreen button | Toggles 20:9 landscape fullscreen (≥48dp hit target). |
| `VideoPlayerScreen` | Unlock pill (Locked mode) | Unlocks player controls. |
| `VideoPlayerScreen` | `Sources (N)` / `Episodes (N)` tabs & rows | Switches active stream (preserving timestamp) or replaces active episode in place. |
| `VideoPlayerScreen` | `MoreDrawer` items (8 items) | Cycles Speed/Aspect/Sleep timer, enters PiP, locks controls, shows technical stream stats dialog/toast, toggles rotation, toggles Anime4K (P2). |
| `VideoPlayerScreen` | `AudioSubtitlesSheet` rows | Applies selected `ExoPlayer` audio/subtitle track override immediately. |
| `SplitContextMenuOverlay` | `Play now`, `Watchlist`, `Download ›`, `Cast to TV ›`, `Remove` | Plays target item/episode; toggles Watchlist; queues chosen quality (P2); connects directly to chosen Cast device; removes from active Library segment with Undo Snackbar. |
| `SearchScreen` | Recent chips & Result rows / `⋮` | Chip fills query; row opens `Detail`; `⋮` opens item-scoped `SplitContextMenuOverlay`. |
| `SettingsHubScreen` | Search pill + Clear `✕`, Theme selector, Sub-page rows | Deep-filters settings (hiding empty groups), persists theme, pushes `SettingsSub(page)`. |
| `SettingsSubpageScreen` | Switches (`Role.Switch`), Chip groups, URL dialogs, Permission rows | Persists to DataStore; validates URLs; queries/launches live Android permission flows. |

---

## 5. Edge-Case & Interruption Register

| ID | Edge Case / Interruption | Required App Behaviour & Recovery Path |
| --- | --- | --- |
| **EC-01** | **Process Death** (OS kills app in background) | Persist route/tab state via `SavedStateHandle`, settings in DataStore, and Watchlist/Continue Watching/position in Room; restore active screen and playback position seamlessly on relaunch (`UX-02`). |
| **EC-02** | **Orientation / Configuration Change** (rotation, foldable unfold, Bluetooth keyboard connect) | Do not recreate or reset `ExoPlayer` to 0:00 (Findroid `#880`); retain player instance in ViewModel/scoped holder and adapt layout via Window Size Classes (`UX-04`). |
| **EC-03** | **Incoming Phone Call / Audio Focus Loss** | Register `AudioAttributes` with `ExoPlayer.setAudioAttributes(..., handleAudioFocus = true)`; automatically pause on `AUDIOFOCUS_LOSS_TRANSIENT` (call) and duck or pause on notifications; preserve exact timestamp. |
| **EC-04** | **Network Drop / Offline Mid-Playback** | Buffer until exhausted, then show non-crashing inline *"Connection lost"* banner with *"Retry"* and *"Switch Source"* buttons; retain cached Home/Library data offline. |
| **EC-05** | **Hardware Decoder / Codec Failure** (e.g., Android 17 E-AC-3 stall) | Catch `PlaybackException` (`ERROR_CODE_DECODING_FAILED`), fall back to software/FFmpeg audio renderer if available or prompt 1-tap failover to next `StreamSource` (Findroid `#1332`). |
| **EC-06** | **Permission Denied / Revoked** (`POST_NOTIFICATIONS`) | Never block app usage; reflect live `"Denied"` badge in `Settings -> Privacy`, show rationale once, and deep-link to system App Notification Settings if permanently denied (`UX-08`). |
| **EC-07** | **Low Storage** | Guard Room/Coil cache writes against `IOException` (`ENOSPC`); if P2 Downloads enabled, check `StorageManager` free space before queuing and show *"Not enough storage space"* error without corrupting partial files. |
| **EC-08** | **Background Work & Notification Entry Points** | If P1/P2 background sync or New Episode notifications are active: tapping a New Episode notification deep-links cleanly to `ScreenRoute.Detail(itemId)` with a synthetic `Home` root underneath so Back returns to `Home`. Active MediaSession notification returns to `ScreenRoute.Player`. |
| **EC-09** | **Rapid Repeated Taps** (Play, Tab switch, Watchlist, Source switch) | Debounce navigation pushes (prevent duplicate `Detail`/`Player` stack entries); make Room mutations idempotent; cancel in-flight stream load before starting newly tapped source. |
| **EC-10** | **Incognito Mode Active** | Suppress writes to Continue Watching, recent searches, and external trackers (Trakt/AniList/MAL) while `settings.incognitoMode == true`; display subtle incognito indicator in Settings/Search. |
