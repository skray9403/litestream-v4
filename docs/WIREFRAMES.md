# Stage 6 — Low-Fidelity Grayscale Wireframes (`WIREFRAMES.md`)

**Project:** LiteStream (`skray9403/litestream-v4`)  
**Inputs Read:** `STAGE_PLAN.md` (Design-source mode: HTML prototype `ASSUMPTION`), `INFORMATION_ARCHITECTURE.md`, `USER_FLOWS.md`  
**Outputs Written:** `docs/WIREFRAMES.md`, `design-reference/wireframes/litestream-wireframes.html`  
**Role:** Senior UX Wireframe Designer  
**Visual Rule:** Strictly grayscale low-fidelity layout only — zero color accents, zero gradients, zero shadows, zero production Kotlin. All interactive targets annotated at ≥48×48dp hit bounds (`UX-03`).

---

## 1. Responsive Window Size Class Rules (All Screens)

| Window Class | Width Range | Primary Navigation | Content Layout |
| --- | --- | --- | --- |
| **Compact** | `< 600dp` (e.g., Pixel 8a `412dp`) | Persistent bottom 3-capsule `MorphingBottomBar` (`58dp` tall, `>= 48dp` hit targets, compacts on root scroll) | Single-column scrolling list (`16dp` horizontal margins) |
| **Medium** | `600dp – 839dp` (foldables, split-screen, small tablets) | Left `NavigationRail` (`80dp` wide: `Home`, `Library`, `Search`, `Cast`, `Settings`) | Single-column widened rails / 2-column grids (`24dp` horizontal margins) |
| **Expanded** | `>= 840dp` (tablets, desktop) | Left `NavigationRail` or permanent `NavigationDrawer` (`240dp`) | 2-pane `ListDetailPaneScaffold` on `Settings` and side-by-side Video + Sources/Episodes on `Player`; 3–4 column grids on `Library`/`Search` |

---

## 2. Screen-by-Screen Wireframe Specifications

### 2.1 `ScreenRoute.Home` — Home Discovery
* **Purpose:** Primary entry point for resuming playback, browsing hero highlights, filtering by category, and opening titles.
* **Primary Content Region:** Full-bleed vertical `LazyColumn` (`104dp` bottom inset on Compact for dock clearance).
  1. **Top Chrome Row (over Hero top):** Left wordmark (`LiteStream`), Right `Cast` (`48×48dp` hit target -> Root `CastSheet`) + `Profile/Settings` (`48×48dp` -> `SettingsHub`). On Medium/Expanded, `Cast` & `Settings` move to `NavigationRail`.
  2. **Hero Container (`360–388dp` compact; `420dp` medium/expanded):** Title, metadata line, 2-line tagline, primary `Resume/Play` pill (`48dp` hit height), secondary `Watchlist` toggle (`48×48dp`), and carousel indicator dots (each wrapped in `48×48dp` hit box or swipeable pager).
  3. **Category Filter Chip Row (`LazyRow`):** Chips mapped strictly to real catalog categories (`48dp` min touch height).
  4. **Horizontal Media Rails (`LazyRow`):** `Continue Watching` (16:9.5 landscape cards with progress bar + `48×48dp` top-end `⋮` hit area), `All Movies` (2:3 posters + `48×48dp` `⋮`), `Top picks for you` (2:3 posters + rating). Section headers have **no** dead chevrons (`UX-09`).
* **Scrolling Behaviour:** Vertical scroll compacts `MorphingBottomBar` to `0.84x` on Compact (`firstVisibleItemOffset > 70`).
* **Required States:**
  * **Populated:** Hero + filter chips + 3 populated rails.
  * **Loading:** Grayscale skeleton blocks for hero (`388dp`), 5 chip pills, and 3 card rows.
  * **Empty (0 Sources / First Launch):** Inline onboarding card ("Add a streaming source to start watching" + primary CTA -> `SettingsSub(SOURCES)`) above any cached local Watchlist.
  * **Empty (Filter = 0 Matches):** Inline message ("No titles in <Category>") + primary *"Reset to All"* button (`UX-07`).
  * **Error:** Inline error banner with *"Retry"* CTA; keeps cached rails visible if available.
  * **Offline:** Non-blocking top banner ("Offline — showing saved catalog") or full Offline Empty State with *"Retry"* and *"Open Library"* when cache is empty.
* **Component Inventory:** `TopChromeRow`, `HeroBanner`, `FilterChipRow`, `MediaRail` (`ContinueWatchingCard`, `PosterCard`), `MorphingBottomBar` / `NavigationRail`, `SplitContextMenuOverlay`.

---

### 2.2 `ScreenRoute.Library` — Unified Library
* **Purpose:** Local-first personal hub for `Up Next`, `Watchlist`, and conditional `Downloads` (P2).
* **Primary Content Region:** Status-bar-padded `LazyColumn` (Compact) or 2–3 column `LazyVerticalGrid` (Medium/Expanded).
  1. **Header Row:** `Library` title + `Cast` & `Profile/Settings` pills (Compact only).
  2. **Segmented Control (`ConnectedSegmentedBar`, `48dp` touch height):** `Up Next` | `Watchlist` | `Downloads` (P2-gated).
  3. **Media List Rows:** Thumbnail (`108×64dp`), title, metadata/progress or download size, trailing `⋮` button (`48×48dp` hit target).
* **Scrolling Behaviour:** Compacts `MorphingBottomBar` on Compact scroll.
* **Required States:**
  * **Populated:** Active segment rows with progress/size metadata.
  * **Loading:** Grayscale skeleton rows (6 items).
  * **Empty:** Segment-specific empty message (*"Nothing in Up Next yet"*, *"Your Watchlist is empty"*, *"No offline downloads"*) + *"Browse Home"* button (`UX-07`).
  * **Error:** Inline storage/read error card + *"Retry"*.
  * **Offline:** Works fully offline from local Room database; displays subtle *"Offline"* status pill on Downloads/Watchlist.
* **Component Inventory:** `LibraryHeader`, `ConnectedSegmentedBar`, `LibraryMediaRow`, `EmptyStateBlock`, `MorphingBottomBar` / `NavigationRail`.

---

### 2.3 `ScreenRoute.Detail(itemId)` — Show / Movie Detail
* **Purpose:** Inspect title metadata, synopsis, watch progress, and launch playback or episode actions.
* **Primary Content Region:**
  * **Compact:** Single `LazyColumn`: `240dp` artwork header + title/metadata -> Action row (`Split Play Button` [`48dp` height, `48dp` trailing dropdown] + `Watchlist` `48×48dp` + conditional `Download` `48×48dp`) -> Synopsis -> `Episodes (N)` numbered rows with **per-episode progress bar / watched indicator** (`UX-17`) and episode-scoped `⋮` (`48×48dp` hit target).
  * **Medium / Expanded:** 2-column layout — Left pane (`42%` width): Artwork, title, metadata, actions, synopsis; Right pane (`58%` width): Scrollable `Episodes (N)` list.
* **Navigation & Action Positions:** Compact bottom dock morphs to `[Back 58dp] [Title 230dp] [MoreVert 58dp -> SplitContextMenuOverlay]` (`UX-06`).
* **Required States:**
  * **Populated:** Full metadata, split actions, and episodes with progress.
  * **Loading:** Backdrop + action bar + episode row skeletons.
  * **Empty (0 Episodes / Upcoming):** *"No episodes available yet"* card.
  * **Error:** *"Couldn't load details"* + *"Retry"* button.
  * **Offline:** Displays cached metadata/episodes; disables uncached stream actions with *"Offline"* note.
* **Component Inventory:** `DetailHeroHeader`, `SplitPlayButton` + `DropdownMenu`, `IconActionButton`, `EpisodeRow`, `MorphingBottomBar` (Detail mode).

---

### 2.4 `ScreenRoute.Player(itemId, episodeIndex)` — Video Player
* **Purpose:** Resilient native Media3 video playback with instant source failover, track control, fullscreen, and PiP.
* **Layout by Orientation & Window Size:**
  * **Compact Portrait:** Top `16:9` `PlayerSurface` (status-bar padded, zero duplicate top overlay icons) with bottom scrubber (`48dp` touch track), timecode, and `48×48dp` Fullscreen toggle -> Lower panel: Title/active source summary + `ConnectedSegmentedBar` (`Sources (N)` / `Episodes (N)`) + scrollable list -> Bottom `MorphingBottomBar` in Cinema mode (`[Back]` `[Rew 10s / Play-Pause / Fwd 10s]` `[Cast / CC / Settings]`, all `>= 48dp` hit bounds).
  * **Compact 20:9 Landscape Fullscreen:** Full-viewport `PlayerSurface`, `MorphingBottomBar` hidden; auto-hiding (`3.5s`) top bar (`Exit Fullscreen`, Title/Source, `Cast`, `CC`, `Settings` — all `48dp` targets), center transport (`-10s`, `Play/Pause`, `+10s`), bottom scrubber + **decoupled Skip Intro/Outro pill** (`Findroid #833`).
  * **Locked State:** All overlays and bottom dock hidden except brief *"Tap to unlock controls"* pill (`48dp` height).
  * **Medium / Expanded:** Side-by-side 2-pane (`65%` `PlayerSurface` + inline controls on left, `35%` `Sources / Episodes` pane on right); fullscreen expands video to `100%`.
  * **PiP Mode:** `100%` `PlayerSurface` with zero Compose overlays (`PRD` F6).
* **Required States:**
  * **Populated / Playing:** Active video surface + source/episode list.
  * **Loading / Buffering:** Centered spinner over `PlayerSurface`; scrubber disabled until duration ready.
  * **Empty (0 Sources):** Inline message in Sources tab (*"No playable sources found"* + *"Configure Sources"* CTA).
  * **Error (Network / Codec Fail):** Inline dark card over `PlayerSurface` (*"Source failed — <reason>"*) with *"Try Next Source"* (primary) and *"Retry"* buttons (`UX-01`, `EC-05`).
  * **Offline:** Inline *"Connection lost"* banner with *"Retry"* / *"Switch to Local/Cached Source"*.
* **Component Inventory:** `PlayerSurfaceFrame`, `ScrubberBar`, `LandscapeOverlay`, `SkipSegmentPill`, `ConnectedSegmentedBar`, `SourceRow`, `EpisodeRow`, `MoreDrawer` (vertically scrollable + portrait dock clearance), `AudioSubtitlesSheet`, `RootCastSheet`.

---

### 2.5 `ScreenRoute.Search` — Global Search
* **Purpose:** Instant local and remote catalog search with persisted recent history.
* **Primary Content Region:**
  * **Compact:** Top results/recent `LazyColumn` (`104dp` bottom inset); query is typed directly in the morphed bottom-bar search capsule (`[Close ✕]` `[Search Input + Clear ✕]`, auto-focused on entry — `UX-13`).
  * **Medium / Expanded:** Top search bar inside content pane + 2–3 column results grid.
* **Required States:**
  * **Populated (Blank Query):** `Recent Searches` chip group (`FlowRow`) + trending results.
  * **Populated (With Query):** Matching result rows (`78×46dp` thumb, title, metadata, `48×48dp` `⋮`).
  * **Loading:** Progress indicator bar below header + skeleton rows while querying remote sources.
  * **Empty:** *"No results for '<query>'"* + *"Clear search"* CTA (`UX-07`).
  * **Error:** *"Some sources failed to respond"* inline banner + *"Retry"*.
  * **Offline:** Searches local cached catalog/Library with *"Offline — searching saved items only"* note.
* **Component Inventory:** `SearchHeader`, `RecentChipsFlow`, `SearchResultRow`, `MorphingBottomBar` (Search mode).

---

### 2.6 `ScreenRoute.SettingsHub` & `ScreenRoute.SettingsSub(page)` — Settings
* **Purpose:** Configure sources, playback, subtitles, tracking, network, permissions, and optional P2 extensions.
* **Layout by Window Size:**
  * **Compact:** Single-column `LazyColumn` on `SettingsHub` -> pushes `SettingsSub(page)`. Right dock capsule is `NONE` on both `SettingsHub` and `SettingsSub` (`[Back]` `[Title]` — fixes `UX-06`).
  * **Medium / Expanded:** 2-pane `ListDetailPaneScaffold` — Left pane (`360dp`): `SettingsHub` (profile, search, theme, 3 groups); Right pane: active `SettingsSub(page)`.
* **SettingsHub Regions:**
  1. Editable local profile row (generic initials/name, never hardcoded personal info — `UX-16`).
  2. Deep Search pill (`52dp` height, trailing Clear `✕`, matches sub-page titles AND nested setting labels — `UX-13`).
  3. Appearance row (`Theme: System / Light / Dark`).
  4. Grouped pill-rows: **Group 1: Sources & Playback** (4 rows), **Group 2: Sync & System** (5 rows), **Group 3: Optional Extensions (P2)** (4 rows). Empty groups hide completely during search (`UX-07`).
* **SettingsSub Regions:** Page title + subtitle -> Grouped pill-rows containing `SwitchRow` (`Role.Switch`, whole row toggleable), `ChipGroupRow` (`48dp` min chip touch height), `EditableValueRow` (opens URL/text dialog, e.g., TorrServer), and `PermissionRow` (queries real Android runtime state on `ON_RESUME` — `UX-08`).
* **Required States:**
  * **Populated:** All groups/controls reflecting persisted DataStore values.
  * **Loading:** Brief initial DataStore read placeholder (instant in practice).
  * **Empty (Search = 0 Matches):** *"No matching settings"* + *"Clear search"* button (`UX-07`).
  * **Error:** Inline validation error inside dialogs (e.g., invalid URL format) or DataStore write Snackbar.
  * **Offline:** All local settings remain editable; remote repo sync actions show *"Offline — requires internet"*.

---

### 2.7 Root & Player Overlays
1. **`SplitContextMenuOverlay`:** Trigger-anchored 2-layer `Popup` (`228dp` wide, `>= 48dp` row height, Layer 2 submenu anchored dynamically to parent row bounds rather than hardcoded dp offsets — `UX-15`).
2. **`RootCastSheet`:** Modal bottom sheet hosted at `LiteStreamApp` root (states: Scanning spinner, Populated device list, Empty *"No Cast devices found"*, Connected state with Disconnect CTA, Error Snackbar).
3. **`AudioSubtitlesSheet`:** Modal bottom sheet with Audio Tracks, Subtitle Tracks (`Off` + available tracks), and Subtitle Size/Delay controls.
4. **`MoreDrawer`:** Right-edge `220dp` vertically scrollable panel with portrait bottom dock inset clearance (`>= 84dp` bottom padding in portrait — `UX-14`).

---

## 3. Interactive Grayscale HTML Wireframe Deck

Open `design-reference/wireframes/litestream-wireframes.html` (also presented in Canvas) to inspect every screen above across:
* **Viewport switcher:** `Compact (412dp)` | `Medium (720dp)` | `Expanded (1024dp)`
* **State switcher:** `Populated` | `Loading` | `Empty` | `Error` | `Offline`
* **Screen selector:** `Home` | `Library` | `Show Detail` | `Video Player` | `Search` | `Settings` | `Overlays`
