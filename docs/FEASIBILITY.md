# Stage 7B — Engineering Feasibility Check (`FEASIBILITY.md`)

**Project:** LiteStream (`skray9403/litestream-v4`)  
**Inputs Read:** `STAGE_PLAN.md`, `DESIGN_SYSTEM.md`, `WIREFRAMES.md`, `build.gradle.kts`, `app/build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, `.github/workflows/android-build.yml` *(note: `gradle/libs.versions.toml` does not exist yet)*  
**Output Written:** `docs/FEASIBILITY.md`  
**Role:** Senior Android Engineer  
**Constraint:** Pre-freeze technical audit only — zero source code modified.

---

## 1. Current Stack Verification Against Official Release Notes

| Dependency / Tool | Current Project Version | Official Status (Nov 2026) | Upgrade Needed? | Risk |
| --- | --- | --- | --- | --- |
| **Compose BOM** | `androidx.compose:compose-bom:2026.11.01` (`app/build.gradle.kts:51`) | Latest stable BOM (Compose `1.13.0`, Material 3 `1.5.0`) ([BOM Mapping](https://developer.android.com/develop/ui/compose/bom/bom-mapping)) | No | Low |
| **Kotlin Compose Plugin** | `2.3.21` (`build.gradle.kts:3`) | Exceeds Compose `1.13.0` minimum (`kotlinc 2.2+`, [BOM Mapping](https://developer.android.com/develop/ui/compose/bom/bom-mapping)) | No | Low |
| **AGP / Gradle** | AGP `9.2.1` (`build.gradle.kts:2`), Gradle `9.6.0` (CI) | Current; built-in Kotlin enabled | Add `gradlew` wrapper (`9.6.0`) | Low |
| **Media3** | `1.11.1` (`app/build.gradle.kts:68-72`) | Latest stable line (`1.12.0-alpha01` is alpha — [Media3 Releases](https://developer.android.com/jetpack/androidx/releases/media3)) | Stay on `1.11.1` stable; add `media3-session` (PiP/notification) & `media3-cast` (P1) | Medium (`@UnstableApi` in `media3-ui-compose`) |
| **Coil 3** | `3.1.0` (`app/build.gradle.kts:75-76`) | Stable (`coil-compose` + `coil-network-okhttp`) | No | Low |
| **SDK Levels** | `minSdk 28`, `targetSdk 37`, `compileSdk 37.1` | Current | No | Low |

---

## 2. Design Element Feasibility Matrix

Every component, layout, and motion pattern from `DESIGN_SYSTEM.md` and `WIREFRAMES.md`:

| Design Element | Status | Library & Version | Opt-In Annotation | Stability Risk | Stable API Fallback | Effort |
| --- | --- | --- | --- | --- | --- | --- |
| `MaterialTheme` (ColorScheme, Typography, Shapes, Dynamic Color) | **AVAILABLE** | `material3` `1.5.0` (BOM `2026.11.01`) | None | None | N/A | S |
| `Switch`, `FilterChip`, `Slider`, `AlertDialog`, `DropdownMenu`, `SnackbarHost`, `Surface` | **AVAILABLE** | `material3` `1.5.0` (BOM `2026.11.01`) | None | None | N/A | S |
| `NavigationRail` / `NavigationRailItem` | **AVAILABLE** | `material3` `1.5.0` ([Docs](https://developer.android.com/develop/ui/compose/components/navigation-rail)) | None | None | N/A | S |
| `ModalBottomSheet` | **EXPERIMENTAL** | `material3` `1.5.0` | `@OptIn(ExperimentalMaterial3Api::class)` | Low (already used in `VideoPlayerScreen.kt:55,86`) | Custom `Dialog` / anchored sheet | S |
| `SplitButtonLayout` (Show Detail Play + Dropdown) | **EXPERIMENTAL** | `material3` `1.5.0` ([M3 Releases](https://developer.android.com/jetpack/androidx/releases/compose-material3)) | `@OptIn(ExperimentalMaterial3ExpressiveApi::class)` | Medium (Expressive API signatures may tweak) | Twin `Button` + `FilledIconButton` with `2.dp` gap and mirrored corner radii (already proven in `DetailAndSearchScreens.kt:131-175`) | S |
| `SingleChoiceSegmentedButtonRow` / `ButtonGroup` | **EXPERIMENTAL** | `material3` `1.5.0` | `@OptIn(ExperimentalMaterial3Api::class)` / `ExperimentalMaterial3ExpressiveApi` | Low–Medium | Custom `ConnectedSegmentedBar` using M3 `Surface` + `Role.Tab` semantics (already in `PixelSettingsComponents.kt:266-303`) | S |
| `WideNavigationRail` (Expanded collapse/expand rail) | **EXPERIMENTAL** | `material3` `1.5.0` ([Docs](https://developer.android.com/develop/ui/compose/components/navigation-rail)) | `@OptIn(ExperimentalMaterial3ExpressiveApi::class)` | Medium | Stable `NavigationRail` (Medium) + `PermanentNavigationDrawer` (Expanded) | S |
| `MotionScheme.standard()` / Expressive Motion Theming | **EXPERIMENTAL** | `material3` `1.5.0` ([M3 Releases](https://developer.android.com/jetpack/androidx/releases/compose-material3)) | `@OptIn(ExperimentalMaterial3ExpressiveApi::class)` | Low–Medium | Explicit `spring(dampingRatio, stiffness)` & `tween` specs in `LiteStreamMotion` | S |
| `ListDetailPaneScaffold` & `SupportingPaneScaffold` | **AVAILABLE** (new dep) | `androidx.compose.material3.adaptive:adaptive-layout:1.3.0` ([Adaptive Releases](https://developer.android.com/jetpack/androidx/releases/compose-material3-adaptive)) | `@OptIn(ExperimentalMaterial3AdaptiveApi::class)` for select strategy overrides | Low (`1.3.0` is stable, Oct 2026) | Manual `Row` split using `currentWindowAdaptiveInfo()` (`WindowSizeClass`) | M |
| `PlayerSurface` (Pure-Compose Media3 Video) | **EXPERIMENTAL** | `androidx.media3:media3-ui-compose:1.11.1` ([Media3 Releases](https://developer.android.com/jetpack/androidx/releases/media3)) | `@OptIn(UnstableApi::class)` | Medium (`media3-ui-compose-material3` control slots had breaking changes in `1.12.0-alpha01`; raw `PlayerSurface` is much more stable) | Use `PlayerSurface` directly with LiteStream's own Compose overlays instead of `media3-ui-compose-material3` `Player` slots | M |
| `PredictiveBackHandler` (1:1 gesture scrub) | **AVAILABLE** | `androidx.activity:activity-compose:1.13.0` | None | None (already in `PredictiveBackContainer.kt:57`) | N/A | S |
| `MorphingBottomBar` (3-capsule zero-sum dock) | **CUSTOM** | Compose Foundation + Animation | None | Low (already built; needs ≥48dp targets, `Role.Tab`, ripple, `contentDescription`, dynamic width) | Standard M3 `NavigationBar` if ever simplified | M |
| `SplitContextMenuOverlay` (2-layer single-pass `Popup`) | **CUSTOM** | Compose UI `Popup` + `Layout` | None | Low (already built; needs ≥48dp rows & dynamic Layer 2 anchor) | Standard M3 `DropdownMenu` | S |
| `PixelGroupedColumn` / `PixelSettingRow` | **CUSTOM** | M3 `Surface` + `Switch` + `Toggleable` | None | Low (built on stable M3 primitives) | Standard M3 `ListItem` | S |
| `Anime4K` Real-Time GLSL Upscaling (P2) | **CUSTOM** | Custom `Media3` `GlEffect` / `VideoFrameProcessor` or MPV | `@UnstableApi` | High (GPU thermal/battery cost on mid/low-end) | Defer to P2; keep toggle hidden/disabled until P2 | L |

> **IMPOSSIBLE items:** **None.** Every screen, layout, motion, and component in `DESIGN_SYSTEM.md` and `WIREFRAMES.md` is achievable in native Jetpack Compose today.

---

## 3. `minSdk = 28` Impact Analysis

| Capability | Min API | Impact on `minSdk = 28` (Android 9–17) | Required Guard / Fallback |
| --- | --- | --- | --- |
| **Dynamic Color (Material You)** | API 31 (Android 12) | Unavailable on API 28–30 | Guard with `Build.VERSION.SDK_INT >= Build.VERSION_CODES.S`; fall back to static `LiteStreamLightColorScheme`/`DarkColorScheme` |
| **Real-Time Blur / RenderEffect** | API 31 (Android 12) | Unavailable on API 28–30 + GPU cost | **Not used** — `DESIGN_SYSTEM.md` §5 uses opaque/tonal M3 surfaces (`0` blur cost) |
| **Predictive Back (`PredictiveBackHandler`)** | API 33/34 (Android 13/14) | `enableOnBackInvokedCallback="true"` works on API 33+; on API 28–32 falls back to standard discrete back commit | Handled automatically by `activity-compose:1.13.0` |
| **`POST_NOTIFICATIONS` Runtime Permission** | API 33 (Android 13) | Implicitly granted on API 28–32 | Guard runtime request with `Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU` |
| **Picture-in-Picture (`setAutoEnterEnabled`)** | API 26 (PiP) / API 31 (`setAutoEnterEnabled`) | Basic `enterPictureInPictureMode` works on `minSdk = 28`; `setAutoEnterEnabled(true)` requires API 31+ | Use `setAutoEnterEnabled(true)` on API 31+ and `onUserLeaveHint()` fallback on API 28–30 |
| **Media3 `PlayerSurface` on API 28–30** | API 21+ | Historical `SURFACE_TYPE_SURFACE_VIEW` black-background bug on Android ≤11 ([Media3 Releases](https://developer.android.com/jetpack/androidx/releases/media3)) | Test on API 28–30; use `SURFACE_TYPE_TEXTURE_VIEW` fallback if black-box artifact occurs on API ≤30 |

---

## 4. Performance Risk Assessment (Low-End & Mid-Range Devices)

1. **`MorphingBottomBar` Recompositions During Predictive Back (`High` risk if unoptimized):** Currently uses 11 separate `animateFloatAsState` calls (`MorphingBottomBar.kt:183-193`) read during composition. **Mitigation:** Defer `alpha`, `scale`, and `translationY` reads into `Modifier.graphicsLayer { ... }` lambdas and use `derivedStateOf` / single `Animatable` or `updateTransition` where appropriate.
2. **Real-Time Backdrop Blur (`Avoided`):** Explicitly excluded in `DESIGN_SYSTEM.md` §5 in favor of tonal M3 surfaces, keeping GPU frame times within 8.3ms (120Hz) / 16.6ms (60Hz) budgets.
3. **Coil 3 Image Decoding (`Medium` risk):** Must specify exact `Size` / `ContentScale.Crop` and memory/disk cache limits when replacing `MediaArtworkPlaceholder` so 4K hero backdrops don't cause GC spikes during scrolling.
4. **Settings Hub List Allocations (`Low–Medium` risk):** Wrap `sourcesGroup`, `playbackGroup`, `systemGroup` in `remember(settings)` (`SettingsScreens.kt:85-105`) and provide stable `key` + `contentType` on every `LazyColumn`/`LazyRow`.

---

## 5. Required New Dependencies & Build Changes (For Approval)

| Dependency / Change | Purpose | Risk to Existing Code | Priority |
| --- | --- | --- | --- |
| `androidx.lifecycle:lifecycle-runtime-compose:2.11.0` | `collectAsStateWithLifecycle()` (`UX` / Stage 11 rule) | None | P0 |
| `androidx.compose.material3.adaptive:adaptive:1.3.0` + `adaptive-layout:1.3.0` + `adaptive-navigation:1.3.0` | `currentWindowAdaptiveInfo()`, `ListDetailPaneScaffold`, `SupportingPaneScaffold` | None | P0 |
| `androidx.datastore:datastore-preferences:1.1.7` *(verify latest patch in CI)* | Persist `AppSettingsState`, theme, recent searches (`UX-02`) | None | P0 |
| `androidx.room:room-runtime` + `room-ktx` + `room-compiler` (KSP) | Persist Watchlist, Up Next progress, Sources, Catalog cache (`UX-02`) | Low (adds KSP plugin) | P0 |
| `androidx.media3:media3-session:1.11.1` | MediaSession & PiP/notification controls | None | P0 |
| `androidx.media3:media3-cast:1.11.1` | Real Cast receiver discovery & playback (`UX-10`) | Low (P1) | P1 |
| `org.jetbrains.kotlinx:kotlinx-serialization-json` + `com.squareup.okhttp3:okhttp` | Stremio add-on / Jellyfin JSON parsing & HTTP client (OkHttp already pulled transitively by `coil-network-okhttp`) | None | P0 |
| `junit:junit`, `kotlinx-coroutines-test`, `androidx.compose.ui:ui-test-junit4`, **Roborazzi** (or Paparazzi) | Unit, ViewModel characterization, and Stage 12 screenshot tests | None | P0/P1 |
| `gradle/libs.versions.toml` + `gradlew` (`9.6.0`) + `app/proguard-rules.pro` | Reproducible local/CI builds & working R8 release minification (`BASELINE.md` §7 #5–6) | None | P0 |
