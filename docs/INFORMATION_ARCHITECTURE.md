# Stage 4 — Information Architecture (`INFORMATION_ARCHITECTURE.md`)

**Project:** LiteStream (`skray9403/litestream-v4`)  
**Inputs Read:** `STAGE_PLAN.md`, `PRD.md`, `UX_AUDIT.md`, `COMPETITIVE_RESEARCH.md`  
**Output Written:** `docs/INFORMATION_ARCHITECTURE.md`  
**Role:** Senior Information Architect  
**Constraint:** Information architecture only — no visual screen design, no source code edits.

---

## 1. Feature Categories

All LiteStream features from `PRD.md` (`F1–F10`) are grouped into four logical product domains:

1. **Discovery & Search** — Home hero carousel, category filter chips, curated horizontal rails (`Continue Watching`, `All Movies`, `Top picks for you`), global search & persisted recent searches (`F1`, `F4`).
2. **Personal Library** — Unified local-first library segmented into `Up Next`, `Watchlist`, and conditional `Downloads` (P2) (`F2`).
3. **Title Inspection & Playback** — Show/movie detail, episode progress & selection, Media3 `PlayerSurface` playback, inline source failover, Audio & Subtitles sheet, `MoreDrawer` (speed, aspect, PiP, lock, details, rotate, sleep timer, Anime4K), and global Cast sheet (`F3`, `F5`, `F6`).
4. **Configuration & System** — Theme preference, source/extension management, playback/quality/subtitle defaults, network/DoH, notifications, battery, privacy & live Android permissions, and conditional P2 integrations (`F9`, `F10`).

---

## 2. Primary, Secondary & Contextual Navigation

| Navigation Tier | Surface | Destinations / Actions | Rationale |
| --- | --- | --- | --- |
| **Primary Navigation** | Persistent Root `MorphingBottomBar` (Compact) / `NavigationRail` (Medium/Expanded) | 2 root tabs: **`Home`** and **`Library`** + dedicated right **`Search`** capsule | Preserves LiteStream's locked 2-tab root dock (`PRD` §5 #2), validated by Google TV's unified Library+Watchlist model (`COMPETITIVE_RESEARCH.md` §3.4). |
| **Global Top Chrome (Root Tabs Only)** | Floating top-right action pills on `Home` & `Library` | **Cast** (opens root-level Cast `ModalBottomSheet` without navigating away — fixes `UX-10`) and **Profile / Settings** icon (opens `SettingsHub`) | Keeps Settings accessible in 1 tap without cluttering the 2-tab bottom bar (`PRD` §5 #2). |
| **Secondary / Stack Navigation** | Push destinations over root tabs (1:1 `PredictiveBackContainer`) | `Detail(itemId)`, `Player(itemId, episodeIndex)`, `Search`, `SettingsHub`, `SettingsSub(page)` | Clear shallow depth (max 3 levels: `Home -> Detail -> Player` or `Home -> SettingsHub -> SettingsSub`). |
| **In-Screen Segmented Navigation** | `ConnectedSegmentedBar` | `Library`: `Up Next` / `Watchlist` / `Downloads` (P2-gated); `Player (Portrait)`: `Sources (N)` / `Episodes (N)` | Eliminates extra tabs while keeping high-frequency sub-views 1 tap away. |
| **Contextual Menus & Overlays** | Root-hosted overlays (never push onto screen back stack) | `SplitContextMenuOverlay` (on media cards, episode rows, and Detail `⋮` dock button — fixes `UX-06`, `UX-09`), Root `CastSheet` (fixes `UX-10`), Player `AudioSubtitlesSheet`, Player `MoreDrawer`, Detail Split-Button `DropdownMenu` | Separates transient actions from route navigation and fixes predictive-back mismatch (`UX-12`). |

---

## 3. Screen Hierarchy & Sitemap

```
LiteStream Root (LiteStreamApp)
├── [Root Tab 1] Home (ScreenRoute.Home)
│   ├── Hero Carousel -> Detail(itemId) or Player(itemId, resumeEp)
│   ├── Category Filter Chips (matched to real catalog categories — fixes UX-07)
│   └── Rails (Continue Watching, All Movies, Top Picks) -> Detail(itemId) | SplitContextMenu
├── [Root Tab 2] Library (ScreenRoute.Library)
│   ├── Segment: Up Next -> Detail(itemId) | SplitContextMenu
│   ├── Segment: Watchlist -> Detail(itemId) | SplitContextMenu
│   └── Segment: Downloads (P2 — hidden when downloads disabled) -> Detail(itemId) | SplitContextMenu
├── [Root Action] Search (ScreenRoute.Search)
│   └── Bottom-dock Search Input + Clear + Recent Searches + Filtered Results -> Detail(itemId)
├── [Shared Destination] Show Detail (ScreenRoute.Detail(itemId))
│   ├── Split Play Button + Dropdown -> Player(itemId, epIdx, sourceOverride?)
│   ├── Watchlist / Download actions + Right Dock MoreVert -> SplitContextMenu
│   └── Episode List (with watch progress) -> Player(itemId, epIdx) | Episode SplitContextMenu
├── [Shared Destination] Video Player (ScreenRoute.Player(itemId, episodeIndex))
│   ├── Portrait Mode: 16:9 PlayerSurface + Sources/Episodes Tabs + Bottom Dock Controls
│   ├── 20:9 Landscape Fullscreen Mode: Auto-hiding Transport Overlay + Decoupled Skip Pill + Lock Mode
│   ├── Picture-in-Picture (PiP) Mode (suppresses all overlays)
│   └── Player Overlays: AudioSubtitlesSheet, MoreDrawer (scrollable), Root CastSheet
├── [Settings Destination] Settings Hub (ScreenRoute.SettingsHub)
│   ├── Editable Local Profile Header (replaces hardcoded "Sumit Ray" — fixes UX-16)
│   ├── Deep Settings Search (searches sub-page titles AND nested setting items — fixes UX-13)
│   ├── Appearance: Theme Mode (System / Light / Dark)
│   ├── Group 1 — Sources & Playback:
│   │   ├── Sources (Stremio add-ons, Jellyfin/LAN, Extensions — streaming-focused)
│   │   ├── Video Player (gestures, HW+, auto-PiP, remember speed)
│   │   ├── Video Quality (Wi-Fi/mobile quality, HEVC/AV1, editable TorrServer URL)
│   │   └── Subtitles & Intros (language, scale, delay, auto-skip intro/outro)
│   ├── Group 2 — Sync & System:
│   │   ├── Tracking (Trakt, AniList, MAL, auto-scrobble)
│   │   ├── Network (DoH, proxy, IPv4)
│   │   ├── Notifications (new episodes, updates — only active channels)
│   │   ├── Background & Battery (unrestricted, Wi-Fi sync)
│   │   └── Privacy & Security (incognito, app lock, hide in recents, LIVE Android permissions)
│   └── Group 3 — Optional Extensions (P2 — collapsible/gated, keeps Hub uncluttered):
│       ├── Downloads (P2)
│       ├── Telegram (P2)
│       ├── Websites (P2)
│       └── YouTube Account (P2)
└── [Root-Level Transient Overlays]
    ├── CastSheet (accessible from Home, Library, Context Menu, and Player without route change)
    ├── SplitContextMenuOverlay (item- or episode-scoped)
    └── SnackbarHost (adaptive bottom inset: 80dp with dock, 16dp when dock hidden)
```

---

## 4. Navigation Diagram (Mermaid)

```mermaid
flowchart TD
    Root["LiteStreamApp Root + MorphingBottomBar"]
    Home["Home (Root Tab 1)"]
    Library["Library (Root Tab 2): Up Next / Watchlist / Downloads"]
    Search["Search (Bottom-Dock Input)"]
    Detail["Show Detail (itemId)"]
    Player["Video Player (itemId, episodeIndex) — Replace-in-Place on Episode Switch"]
    SettingsHub["Settings Hub (Deep Search + 3 Groups)"]
    SettingsSub["Settings Sub-Page (SettingsSubpage)"]

    CastSheet["Root Overlay: Cast Device Sheet"]
    ContextMenu["Root Overlay: SplitContextMenu (Item / Episode)"]
    AudioSheet["Player Overlay: Audio & Subtitles Sheet"]
    MoreDrawer["Player Overlay: Scrollable MoreDrawer"]
    PiP["System Mode: Picture-in-Picture"]

    Root --> Home
    Root --> Library
    Home <-->|Tab Switch| Library
    Home -->|Search Capsule| Search
    Library -->|Search Capsule| Search

    Home -->|Card Tap| Detail
    Library -->|Row Tap| Detail
    Search -->|Result Tap| Detail
    Home -->|Hero Play CTA| Player

    Detail -->|Play / Episode Tap| Player
    Player -.->|Episode Tab Switch: Replace Top Route| Player
    Player -->|PiP Action / Auto-PiP| PiP

    Home -->|Settings Avatar| SettingsHub
    Library -->|Settings Avatar| SettingsHub
    SettingsHub -->|Row Tap| SettingsSub

    Home -.->|Cast Pill| CastSheet
    Library -.->|Cast Pill| CastSheet
    Player -.->|Dock / Landscape Cast| CastSheet
    ContextMenu -.->|Direct Device Select| CastSheet

    Home -.->|Card More| ContextMenu
    Library -.->|Row More| ContextMenu
    Search -.->|Row More| ContextMenu
    Detail -.->|Dock More / Episode More| ContextMenu

    Player -.->|CC Button| AudioSheet
    Player -.->|Settings Button| MoreDrawer
```

---

## 5. Feature-to-Screen Mapping (1:1 Home Screen Guarantee)

Every feature in `PRD.md` (`F1–F10`) maps to **exactly one** primary home screen:

| PRD ID | Feature | Primary Home Screen (Single Source of Truth) | Secondary Access / Entry Points |
| --- | --- | --- | --- |
| **F1** | Home Discovery & Hero Carousel | `ScreenRoute.Home` | App launch default |
| **F2** | Library (`Up Next` / `Watchlist` / `Downloads`) | `ScreenRoute.Library` | Watchlist/Download toggles on `Home`, `Detail`, `SplitContextMenu` write to Library |
| **F3** | Show Detail & Episodes | `ScreenRoute.Detail(itemId)` | Cards/rows on `Home`, `Library`, `Search` |
| **F4** | Search & Recent Searches | `ScreenRoute.Search` | Right Search capsule on `Home` & `Library` |
| **F5** | Video Player, Source Failover & Track Selection | `ScreenRoute.Player(itemId, epIdx)` | Hero CTA (`Home`), Play/Episode tap (`Detail`), Play now (`SplitContextMenu`) |
| **F6** | Picture-in-Picture (PiP) | `ScreenRoute.Player` (System PiP state) | `MoreDrawer` -> PiP or Home gesture when `autoPipOnHome` enabled |
| **F7** | Persistent Morphing Dock & Predictive Back | `LiteStreamApp` (Root Navigation Chrome) | Mounted across all routes; hidden in Landscape/Locked Player |
| **F8** | Trigger-Anchored 2-Layer Context Menu | `SplitContextMenuOverlay` (Root Overlay) | `⋮` trigger on `Home`, `Library`, `Search`, `Detail` dock & episode rows |
| **F9** | Light / Dark / System Theme Preference | `ScreenRoute.SettingsHub` (Appearance row) | Single home (removed duplicate `MoreVert` dark-theme toggle — `UX-06`) |
| **F10** | Settings Hub & Sub-Pages (Sources, Playback, System, P2 Extensions) | `ScreenRoute.SettingsHub` -> `ScreenRoute.SettingsSub(page)` | Top-right Profile/Settings pill on `Home` & `Library` |

---

## 6. Proposed Changes From Existing Structure (`BASELINE.md` -> New IA)

| Area | Current Baseline (`f5cfdbd`) | Proposed IA Change | Resolves |
| --- | --- | --- | --- |
| **Cast Sheet Ownership** | Hosted inside `VideoPlayerScreen`; tapping Cast on Home/Library forces navigation to `Player(items.first())`. | Hoist `CastSheet` to `LiteStreamApp` root overlay; connect directly from `SplitContextMenu` device tap. | `UX-10`, `COMPETITIVE_RESEARCH.md` §3.4 |
| **Detail & SettingsHub Right Dock `MoreVert`** | Silently calls `viewModel.toggleDarkTheme()`. | On `Detail`, open `SplitContextMenuOverlay` for the active show; on `SettingsHub`, set `RightCapsuleMode.NONE` (Appearance already lives on screen). | `UX-06`, `PRD` F7, F9 |
| **Player Episode Switching** | Appends new `ScreenRoute.Player` onto `backStack` on every episode tap. | Replace top `ScreenRoute.Player` entry in place so 1 Back gesture always exits Player. | `UX-11` |
| **Predictive Back Scope** | `PredictiveBackContainer` shrinks screen & peeks `previousRoute` even when dismissing context menu or exiting fullscreen. | Separate overlay/fullscreen `BackHandler` from route-pop `PredictiveBackHandler`. | `UX-12` |
| **Home Section Headers** | Clickable chevron `>` rows with empty `onClick = {}`. | Remove dead chevron affordance until dedicated category-browse route is scoped (or map to filter chip selection). | `UX-09` |
| **Episode Context Menu** | Episode `⋮` opens show-level menu (`item.id`), playing Episode 0 instead of tapped episode. | Pass optional `episodeIndex` in `ContextMenuRequest` so episode actions target that exact episode. | `UX-09` |
| **Settings Organization & Search** | 3 flat groups mixing P0 streaming settings with P2 Yumeiro legacy pages; search only checks sub-page titles and leaves empty headers visible. | Group into **Sources & Playback**, **Sync & System**, and **Optional Extensions (P2)**; hide empty groups during search and index nested setting labels. | `UX-07`, `UX-13`, `UX-16`, `PRD` §6 |
| **Profile Header** | Hardcodes `"Sumit Ray"`, `"SR"`, `"LiteStream · Pixel 8a"`. | Generic/editable local profile name & initials (or neutral Settings icon). | `UX-16`, `PRD` §9 #3 |

---

## 7. Cross-Cutting Checks (§3.3)

### 7.1 Adaptive Layouts & Navigation (Window Size Classes)
* **Compact (`< 600dp`, phones):** Remove forced portrait lock (`MainActivity.kt:85` -> `SCREEN_ORIENTATION_UNSPECIFIED`). Keep persistent 3-capsule `MorphingBottomBar` (with dynamic width rather than scaling down touch targets below 48dp).
* **Medium (`600dp–839dp`, foldables / small tablets / split-screen):** Replace bottom tab bar with a left `NavigationRail` (`Home`, `Library`, `Search`, `Settings`, `Cast`); keep compact floating player controls inside the Player pane.
* **Expanded (`>= 840dp`, tablets / landscape foldables):** `NavigationRail` or permanent `NavigationDrawer`; use 2-pane `ListDetailPaneScaffold` for `SettingsHub` + `SettingsSub` and side-by-side Video + Sources/Episodes panel on `VideoPlayerScreen`.

### 7.2 Localization & RTL
* Externalize 100% of screen titles, section headers, chips, menu items, and settings labels into `app/src/main/res/values/strings.xml` (replacing all hardcoded Kotlin strings).
* Use `Start`/`End` alignment and padding everywhere so `android:supportsRtl="true"` (`AndroidManifest.xml:12`) mirrors navigation rails, chevrons (`AutoMirrored.Outlined.ChevronRight`), back arrows, and swipe edges cleanly.
* Design chip labels, dock titles, and settings rows to wrap or ellipsize cleanly for 30–40% longer localized strings (e.g., German, Hindi).

### 7.3 Privacy & Permissions
* Only list and query permissions actually declared in `AndroidManifest.xml` (`INTERNET`, `ACCESS_NETWORK_STATE`, `POST_NOTIFICATIONS`).
* Remove undeclared `Music & videos` and `Install app updates` rows from `SettingsSubpage.PRIVACY` unless those features are explicitly added and declared; query real runtime grant status via Android APIs (`UX-08`) and route taps to system permission prompts or App Info settings.
* Respect `incognitoMode` across all history/Continue Watching/tracker writers once persistence is wired.
