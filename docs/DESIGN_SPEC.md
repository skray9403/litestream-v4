# Stage 10 — Final Implementation-Ready Design Specification (`DESIGN_SPEC.md`)

**Project:** LiteStream (`skray9403/litestream-v4`)  
**Status:** `FINAL CANDIDATE — AWAITING HUMAN FREEZE APPROVAL` *(Once approved, this file is FROZEN; all later changes require an entry in `CHANGE_REQUESTS.md`.)*  
**Reference Sources:** `PRD.md`, `UX_AUDIT.md`, `INFORMATION_ARCHITECTURE.md`, `USER_FLOWS.md`, `WIREFRAMES.md`, `DESIGN_SYSTEM.md`, `FEASIBILITY.md`, `design-reference/hifi/litestream-hifi.html`, `design-reference/prototype/litestream-prototype.html`, `design-reference/tokens/tokens.json`  
**Role:** Design QA Lead (Implementation Handoff for Stage 11)

---

## 1. Global Theme, Adaptive & Motion Contract

* **Theme Composable (`LiteStreamTheme`):**
  * Signature: `LiteStreamTheme(themeMode: ThemeMode, dynamicColor: Boolean, content: @Composable () -> Unit)`
  * Light Static Scheme: `primary=#14171F`, `onPrimary=#FFFFFF`, `primaryContainer=#DDE5FF`, `onPrimaryContainer=#152B69`, `secondary=#3154D1`, `error=#B3261E`, `surface=#F3F0EB`, `surfaceContainer=#FFFFFF`, `surfaceContainerHigh=#EAE6DF`, `surfaceContainerHighest=#DFDAD1`, `onSurface=#14161C`, `onSurfaceVariant=#5A6070`, `outline=#2112141A`.
  * Dark Static Scheme: `primary=#F2F4FA`, `onPrimary=#0E1015`, `primaryContainer=#24335E`, `onPrimaryContainer=#D8E2FF`, `secondary=#8AA8FF`, `error=#F2B8B5`, `surface=#0E1015`, `surfaceContainerLowest=#0A0C10`, `surfaceContainer=#171A22`, `surfaceContainerHigh=#1F232E`, `surfaceContainerHighest=#292E3C`, `onSurface=#F2F4FA`, `onSurfaceVariant=#9AA2B4`, `outline=#24FFFFFF`.
  * `CUSTOM` Extended Cinema Tokens (`LocalLiteStreamColors`): `cinemaDockBg` (`#EE161922` Light / `#F212151D` Dark), `scrubberAccent` (`#FF3B5C`).
  * Dynamic Color: Guarded by `Build.VERSION.SDK_INT >= Build.VERSION_CODES.S` (`dynamicLightColorScheme`/`dynamicDarkColorScheme`), off by default.
* **Typography (`LiteStreamTypography`):** `headlineMedium` `26/32sp` ExtraBold, `titleLarge` `22/28sp` Bold, `titleMedium` `18/24sp` Bold, `titleSmall` `15/20sp` Medium, `bodyMedium` `14/20sp` Normal, `bodySmall` `12.5/18sp` Normal, `labelMedium` `13/18sp` SemiBold, `labelSmall` `11.5/16sp` SemiBold. Every style enforces `lineHeight >= fontSize + 4.sp`.
* **Accessibility Floor:** Every interactive target `>= 48.dp` (`Modifier.minimumInteractiveComponentSize()` or `48.dp` hit box), `Role.Tab` on tabs, `Role.Switch` + `Modifier.toggleable` on whole switch rows, non-null `contentDescription` on icon-only controls, 100% strings in `res/values/strings.xml`, `AutoMirrored` icons for RTL.
* **Adaptive Navigation (`currentWindowAdaptiveInfo()`):**
  * Compact (`<600dp`): Root `MorphingBottomBar` (`58.dp` tall, `104.dp` scrollable bottom clearance).
  * Medium (`600–839dp`): Official `NavigationRail` (`80.dp` wide: `Home`, `Library`, `Search`, `Cast`, `Settings`).
  * Expanded (`>=840dp`): `NavigationRail` / `PermanentNavigationDrawer` + `ListDetailPaneScaffold` (Settings) + `SupportingPaneScaffold` (Player).
  * `MainActivity`: Remove forced `SCREEN_ORIENTATION_PORTRAIT` lock (`SCREEN_ORIENTATION_UNSPECIFIED` default).
* **Motion & Reduced Motion:**
  * `DockMorphSpring`: `spring(dampingRatio = 0.95f, stiffness = 920f)` (`graphicsLayer` deferred reads).
  * `SharedAxisX`: `260ms`, `±30.dp`, `CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)`.
  * `PlayerContainerTransform`: `310ms`, `EmphasizedDecelerate`.
  * `ReducedMotion` (`ANIMATOR_DURATION_SCALE == 0f`): Instant state switch or `<= 100ms` fade.

---

## 2. Screen-by-Screen Implementation Handoff

### 2.1 Persistent Root Chrome (`LiteStreamApp` + `MorphingBottomBar` + `PredictiveBackContainer`)
* **Purpose:** Root navigation host, persistent zero-sum 364dp bottom dock (Compact), 1:1 predictive back, root `CastSheet`, `SplitContextMenuOverlay`, and adaptive `SnackbarHost`.
* **Dock Geometry (`DockSpec`, Compact `<600dp`):**
  * `Home` / `Library`: `leftW=0`, `centerW=296`, `rightGap=10`, `rightW=58` (`SEARCH`). Compacts to `0.84x` on root vertical scroll.
  * `Search`: `leftW=58` (`Close ✕`, `contentDescription = R.string.cd_close_search`), `leftGap=10`, `centerW=296` (auto-focused `BasicTextField` + trailing Clear `✕`), `rightW=0`.
  * `Detail`: `leftW=58` (`Back`), `leftGap=9`, `centerW=230` (title), `rightGap=9`, `rightW=58` (`MoreVert` -> `SplitContextMenuOverlay`, never dark-theme toggle).
  * `Player` (Portrait — **updated in Stage 8**): `leftW=58` (`Back`), `leftGap=10`, `centerW=296` (Cinema `cinemaDockBg`: `Rewind 10s` `48.dp`, `Play/Pause` `64×42.dp` `#7B93F5` morphing `14.dp`/`22.dp` squircle, `Forward 10s` `48.dp`), `rightW=0` (`RightCapsuleMode.NONE`).
  * `SettingsHub` & `SettingsSub`: `leftW=58` (`Back`), `leftGap=10`, `centerW=296` (title), `rightW=0` (`RightCapsuleMode.NONE`).
* **Back Priority:** Separate `BackHandler` for `SplitContextMenu`, `CastSheet`, `AudioSheet`, `MoreDrawer`, `isLocked`, and `isLandscapeFullscreen`; `PredictiveBackHandler` enabled **only** for route pops (`backStack.size > 1` with no overlay/fullscreen active).
* **Compose Mapping:** `PredictiveBackHandler`, `AnimatedContent`, custom `MorphingBottomBar` (using `Surface`, `BasicTextField`, `Icon`, `Modifier.graphicsLayer`, `Role.Tab`, M3 ripple), `SnackbarHost` (`bottom = 80.dp` when dock visible, `16.dp` when hidden).

### 2.2 `ScreenRoute.Home` (`HomeScreen`)
* **Purpose:** Unified discovery, hero resume, category filtering, and horizontal media rails.
* **Layout & Dimensions:** Vertical `LazyColumn` (`contentPadding.bottom = 104.dp` Compact / `24.dp` Medium+); `HeroBanner` (`388.dp` Compact / `420.dp` Medium+, Coil `AsyncImage` + functional top/bottom scrim fading to `colorScheme.surface`); `FilterChip` `LazyRow` (`16.dp` H padding, `8.dp` gap, stable `key` + `contentType`); `ContinueWatchingCard` (`216.dp` wide, `16:9.5`, `12.dp` radius, `3.dp` progress bar, `48.dp` `⋮` hit target); `PosterCard` (`136.dp` wide, `2:3`, `12.dp` radius, `14/19sp` title, `48.dp` `⋮`). Section headers have **no** dead chevrons.
* **States:** Populated, Loading (tonal skeletons), Empty-Sources Onboarding card (-> `SettingsSub(SOURCES)`), Empty-Filter card (-> *"Reset to All"*), Error + Retry, Offline banner.
* **Compose Mapping:** `LazyColumn`, `LazyRow`, `coil3.compose.AsyncImage`, `FilterChip`, `Surface`, `IconButton` (`48.dp`).

### 2.3 `ScreenRoute.Library` (`LibraryScreen`)
* **Purpose:** Persisted local-first `Up Next`, `Watchlist`, and P2-gated `Downloads`.
* **Layout & Dimensions:** `headlineMedium` header + Compact `48.dp` `Cast` (opens Root `CastSheet`) & `Profile/Settings` (`SettingsHub`) pills -> `ConnectedSegmentedBar` (`48.dp` touch / `40.dp` visual pill) -> Compact `LazyColumn` rows (`108×64.dp` `10.dp`-radius thumb, `titleSmall`, `bodySmall`, `48.dp` `⋮`) or Medium/Expanded 2–3 column `LazyVerticalGrid`.
* **States:** Populated, Loading skeletons, Segment-specific Empty state (+ *"Browse Home"* CTA), Error + Retry, Offline-ready from Room.
* **Compose Mapping:** `LazyColumn` / `LazyVerticalGrid`, `ConnectedSegmentedBar` (M3 `Surface` + `Role.Tab`), `AsyncImage`, `IconButton`.

### 2.4 `ScreenRoute.Detail(itemId)` (`ShowDetailScreen`)
* **Purpose:** Title inspection, distinct split-play actions, watchlist, and episode selection with progress.
* **Layout & Dimensions:** Compact 1-pane `LazyColumn`; Medium/Expanded 2-pane (`42%` left metadata/actions, `58%` right episodes). `250.dp` feathered backdrop -> `headlineMedium` title + `bodySmall` metadata -> Action Row: Stable Split Play Button (`48.dp` height, `24.dp`/`4.dp` radius, `2.dp` gap to `48×48.dp` `▾` `DropdownMenu` with distinct *"Play from beginning (00:00)"*, *"Play Best Source"*, and P2 *"Download Season"*) + `Watchlist` (`48.dp` squircle) + P2 `Download` (`48.dp`) -> `bodyMedium` synopsis -> `Episodes (N)` rows (`32.dp` number badge, `titleSmall`, `bodySmall`, `3.dp` `secondary` episode progress bar / watched check, `48.dp` **episode-scoped** `⋮`).
* **States:** Populated, Loading skeletons, Empty episodes, Error + Retry, Offline cached detail.
* **Compose Mapping:** `LazyColumn`, `Button` + `FilledIconButton` + `DropdownMenu`, `LinearProgressIndicator`, `IconButton`.

### 2.5 `ScreenRoute.Player(itemId, episodeIndex)` (`VideoPlayerScreen`)
* **Purpose:** Native Media3 video playback, instant source failover, portrait action strip, 20:9 landscape fullscreen, lock, and PiP.
* **Layout & Dimensions:**
  * **Compact Portrait:** `16:9` `PlayerSurface` (`@OptIn(UnstableApi::class)`, `statusBarsPadding`, `SURFACE_TYPE_TEXTURE_VIEW` fallback on API 28–30 if needed) + bottom `scrubberAccent` `Slider` (`48.dp` touch height), timecode, `48.dp` Fullscreen toggle -> Lower Panel (`16.dp` H padding): `titleMedium` title + active source subtitle -> **Horizontal Action Pill Strip (`48.dp` height, `8.dp` gap, `surfaceContainerHigh`, `CircleShape`, `1.dp` `outline`)**: **`Cast`**, **`Audio & CC`**, **`Settings`** -> `ConnectedSegmentedBar` (`Sources (N)` / `Episodes (N)`) -> `12.dp`-radius source/episode cards (`primaryContainer` + `1.dp` `secondary` border when selected). Switching episodes replaces top `ScreenRoute.Player` in place.
  * **Compact 20:9 Landscape Fullscreen:** `MorphingBottomBar` hidden; immersive system bars; tap-to-toggle overlay with `3.5s` auto-hide (`48.dp` Exit, Title/Source, Cast, CC, Settings; centered `-10s` / `56.dp` Play-Pause / `+10s`; scrubber); **decoupled `Skip Intro / Outro` pill**.
  * **Locked:** Only `48.dp` *"Tap to unlock controls"* pill visible.
  * **PiP:** `100%` `PlayerSurface`, zero Compose overlays (`setAutoEnterEnabled(true)` on API 31+, `onUserLeaveHint` on API 28–30).
  * **Expanded:** `SupportingPaneScaffold` (`65%` `PlayerSurface` / `35%` Action Strip + Sources/Episodes).
* **States:** Playing, Buffering spinner, Empty sources (+ *"Configure Sources"*), Error banner (+ *"Try Next Source"* auto/manual failover & *"Retry"*), Offline banner.
* **Compose Mapping:** `androidx.media3.ui.compose.PlayerSurface`, `Slider`, `Surface`, `ConnectedSegmentedBar`, `ModalBottomSheet` (`AudioSubtitlesSheet`), vertically scrollable `MoreDrawer` (`84.dp` bottom inset in portrait), `SupportingPaneScaffold`.

### 2.6 `ScreenRoute.Search` (`SearchScreen`)
* **Purpose:** Local + remote catalog search with persisted recent queries.
* **Layout & Dimensions:** Compact bottom-dock auto-focused `BasicTextField` + Clear `✕` (`Medium/Expanded`: top `52.dp` search pill); blank query shows `Recent Searches` `FilterChip` `FlowRow` + trending; active query shows `78×46.dp` result rows + `48.dp` `⋮`.
* **States:** Recent/Trending, Results, Loading progress bar + skeletons, Zero-results Empty (+ *"Clear search"*), Error + Retry, Offline local-only note.
* **Compose Mapping:** `LazyColumn` / `LazyVerticalGrid`, `FlowRow`, `FilterChip`, `LinearProgressIndicator`.

### 2.7 `ScreenRoute.SettingsHub` & `ScreenRoute.SettingsSub(page)` (`SettingsScreens`)
* **Purpose:** Persistent configuration for Sources, Playback, Sync/System, Live Permissions, and P2 Extensions.
* **Layout & Dimensions:** Compact 1-pane; Medium/Expanded `ListDetailPaneScaffold` (`360.dp` Hub left, Sub-Page right). Canvas `surfaceContainerLowest`, grouped pill-rows `surfaceContainer` (`24.dp` outer / `4.dp` inner / `2.dp` gap). Editable local profile header (`48.dp` avatar), `52.dp` deep search pill (searches hub + nested setting labels, hides empty groups, Clear `✕`), Theme selector (`System`/`Light`/`Dark`), 3 groups (**Sources & Playback**, **Sync & System**, **Optional Extensions P2**).
* **Sub-Page Controls:** `PixelSwitchRow` (`Modifier.toggleable(role = Role.Switch)` wrapping official M3 `Switch(onCheckedChange = null)`), `FilterChip` `FlowRow`, `AlertDialog` URL editor (TorrServer), live `PRIVACY` Android permission row (`POST_NOTIFICATIONS` on API 33+, opening system dialog or App Notification Settings).
* **Compose Mapping:** `ListDetailPaneScaffold`, `LazyColumn`, `Surface`, `Switch`, `FilterChip`, `AlertDialog`.

### 2.8 Root Overlays (`SplitContextMenuOverlay` & `RootCastSheet`)
* **`SplitContextMenuOverlay`:** Single-pass deterministic `Popup` + `Layout`, `228.dp` wide, `22.dp` radius, `>=48.dp` min row height, dynamic Layer 2 submenu anchoring (`Download ›`, `Cast to TV ›` direct connect), functional `Remove` with Undo Snackbar, episode-aware `Play now`.
* **`RootCastSheet`:** Official `ModalBottomSheet` hosted at `LiteStreamApp` root (Scanning, Device List, Empty, Connected/Disconnect, Error Snackbar).
