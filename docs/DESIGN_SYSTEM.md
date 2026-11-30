# Stage 7 — Design System Specification (`DESIGN_SYSTEM.md`)

**Project:** LiteStream (`skray9403/litestream-v4`)  
**Inputs Read:** `STAGE_PLAN.md`, `PRD.md`, `WIREFRAMES.md`, official Material Design 3 & Android Jetpack Compose documentation  
**Outputs Written:** `docs/DESIGN_SYSTEM.md`, `design-reference/tokens/tokens.json`, `design-reference/tokens/tokens.css`  
**Role:** Senior Design Systems Architect (Android & Material 3 Expressive)  
**Compliance Rule:** Every rule below cites an official Google page or is explicitly labelled **`CUSTOM`** with product justification. No full screens are designed and no production Kotlin in `app/` is modified.

---

## 1. Color System & Semantic Roles (Light & Dark)

**Official Source:** [Material 3 Color Roles](https://m3.material.io/styles/color/roles), [Material 3 Color System](https://m3.material.io/styles/color/system/overview), [Material Design 3 in Compose](https://developer.android.com/develop/ui/compose/designsystems/material3).

### 1.1 Dynamic Color Decision
* **Decision:** Support **opt-in Dynamic Color** (`dynamicLightColorScheme` / `dynamicDarkColorScheme`) on Android 12+ (`API 31+`) per [Material Design 3 in Compose](https://developer.android.com/develop/ui/compose/designsystems/material3), **defaulting to LiteStream's static warm-neutral + cobalt scheme** so cinematic media artwork maintains predictable neutral framing across light and dark modes (`minSdk = 28` always uses the static fallback on API 28–30).
* **Pairing Rule:** Always pair `on*` tokens with their exact parent container (`onPrimary` on `primary`, `onPrimaryContainer` on `primaryContainer`, `onSurface` on `surface`/`surfaceContainer*`) to guarantee accessible contrast ([Material 3 Color Roles](https://m3.material.io/styles/color/roles)).

### 1.2 Static Color Tokens (Light & Dark)

| Semantic Role | Kotlin Token (`ColorScheme` / Extended) | Light Hex | Dark Hex | Usage |
| --- | --- | --- | --- | --- |
| Primary | `colorScheme.primary` | `#14171F` | `#F2F4FA` | Primary buttons, active tab pill, active chips |
| On Primary | `colorScheme.onPrimary` | `#FFFFFF` | `#0E1015` | Text/icons on primary fill |
| Primary Container | `colorScheme.primaryContainer` | `#DDE5FF` | `#24335E` | Selected source/track rows, profile avatar badge |
| On Primary Container | `colorScheme.onPrimaryContainer` | `#152B69` | `#D8E2FF` | Text/icons on primary container |
| Secondary / Accent | `colorScheme.secondary` | `#3154D1` | `#8AA8FF` | Section labels, active switch track, active icons |
| On Secondary | `colorScheme.onSecondary` | `#FFFFFF` | `#0E1015` | Text/icons on secondary |
| Error | `colorScheme.error` | `#B3261E` | `#F2B8B5` | Destructive actions (`Remove`), playback/form errors |
| On Error | `colorScheme.onError` | `#FFFFFF` | `#601410` | Text/icons on error fill |
| Surface / Background | `colorScheme.surface` | `#F3F0EB` | `#0E1015` | Primary screen canvas (warm stone light, deep ink dark) |
| Surface Container Lowest | `colorScheme.surfaceContainerLowest` | `#FFFFFF` | `#0A0C10` | Settings grouped pill rows (Light), Settings canvas (Dark) |
| Surface Container Low | `colorScheme.surfaceContainerLow` | `#F8F6F2` | `#13161D` | Subtle elevated cards |
| Surface Container | `colorScheme.surfaceContainer` | `#FFFFFF` | `#171A22` | Cards, source rows, bottom sheets |
| Surface Container High | `colorScheme.surfaceContainerHigh` | `#EAE6DF` | `#1F232E` | Unselected segmented tabs, secondary icon buttons |
| Surface Container Highest | `colorScheme.surfaceContainerHighest` | `#DFDAD1` | `#292E3C` | Unchecked switch track, progress track |
| On Surface | `colorScheme.onSurface` | `#14161C` | `#F2F4FA` | Primary headlines, titles, body copy |
| On Surface Variant | `colorScheme.onSurfaceVariant` | `#5A6070` | `#9AA2B4` | Metadata, subtitles, secondary icons |
| Outline | `colorScheme.outline` | `#2112141A` | `#24FFFFFF` | Hairline borders, dividers |
| **CUSTOM** `cinemaDockBg` | `ext.cinemaDockBg` | `#EE161922` | `#F212151D` | **CUSTOM** — Dark translucent dock capsule during video playback so controls never distract from 16:9 media (`PRD` §5 #4) |
| **CUSTOM** `scrubberAccent` | `ext.scrubberAccent` | `#FF3B5C` | `#FF3B5C` | **CUSTOM** — High-visibility crimson video progress scrubber over dark video frames |

---

## 2. Typography Scale

**Official Source:** [Material Design 3 in Compose — Typography](https://developer.android.com/develop/ui/compose/designsystems/material3).  
**Audit Fix (`UX-18`):** Every style enforces `lineHeight >= fontSize + 4.sp` to eliminate vertical clipping on multi-line titles and at 200% system font scaling.

| M3 Role | Kotlin Token (`MaterialTheme.typography`) | Weight | Size / Line Height | Letter Spacing | Usage |
| --- | --- | --- | --- | --- | --- |
| Headline Medium | `typography.headlineMedium` | ExtraBold (800) | `26.sp / 32.sp` | `-0.4.sp` | Screen titles (`Library`, `Show Detail`, `Settings Sub`) |
| Title Large | `typography.titleLarge` | Bold (700) | `22.sp / 28.sp` | `-0.2.sp` | Hero title, wordmark |
| Title Medium | `typography.titleMedium` | Bold (700) | `18.sp / 24.sp` | `-0.1.sp` | Section headers, sheet titles |
| Title Small | `typography.titleSmall` | Medium (500) | `15.sp / 20.sp` | `0.sp` | Card titles, settings row titles, episode titles |
| Body Medium | `typography.bodyMedium` | Normal (400) | `14.sp / 20.sp` | `0.sp` | Synopsis, search input, hero tagline |
| Body Small | `typography.bodySmall` | Normal (400) | `12.5.sp / 18.sp` | `0.1.sp` | Subtitles, metadata, timecodes |
| Label Medium | `typography.labelMedium` | SemiBold (600) | `13.sp / 18.sp` | `0.1.sp` | Buttons, tabs, chips |
| Label Small | `typography.labelSmall` | SemiBold (600) | `11.5.sp / 16.sp` | `0.5.sp` | All-caps section labels, badges |

---

## 3. Spacing, Dimensions & Touch Targets

**Official Source:** [Compose Accessibility API Defaults](https://developer.android.com/develop/ui/compose/accessibility/api-defaults), [Use Material 3 Insets](https://developer.android.com/develop/ui/compose/system/material-insets).

| Token Name | Kotlin Name (`LiteStreamSpacing` / `LiteStreamSizes`) | Value | Rule / Justification |
| --- | --- | --- | --- |
| Base Grid Unit | `SpaceXs` / `SpaceSm` / `SpaceMd` / `SpaceLg` / `SpaceXl` | `4.dp` / `8.dp` / `16.dp` / `24.dp` / `32.dp` | 4dp spatial rhythm |
| Screen Horizontal Margin | `ScreenMarginCompact` / `ScreenMarginMedium` | `16.dp` / `24.dp` | Matches M3 responsive margins |
| Minimum Interactive Target | `MinTouchTarget` | **`48.dp`** | Official Android minimum (`UX-03`). Visual icons may be `20–24.dp`, wrapped in `48.dp` clickable hit bounds. |
| Grouped Row Gap | `GroupRowGap` | `2.dp` | **CUSTOM** — Pixel Android 16 grouped pill-row separation |
| Dock Height | `DockHeight` | `58.dp` | **CUSTOM** — Locked persistent 3-capsule `MorphingBottomBar` height (`PRD` §5 #2) |
| Dock Clearance Inset | `DockBottomClearance` | `104.dp` | Scrollable `contentPadding.bottom` on Compact so last items clear floating dock |
| Hero CTA / Split Button Height | `PrimaryCtaHeight` | `48.dp` | Upgraded from `42.dp` to meet 48dp touch floor (`UX-03`) |
| Segmented Bar Height | `SegmentedBarHeight` | `48.dp` (visual `40.dp` + touch padding) | Upgraded from `38.dp` (`UX-03`) |

---

## 4. Shape & Corner-Radius System

**Official Source:** [Material Design 3 in Compose — Shapes](https://developer.android.com/develop/ui/compose/designsystems/material3), [M3 Expressive](https://m3.material.io/blog/building-with-m3-expressive).

| Shape Role | Kotlin Token | Radius | Usage |
| --- | --- | --- | --- |
| Extra Small | `shapes.extraSmall` | `4.dp` | **CUSTOM** inner corners of grouped settings rows (`GroupInnerCorner`) |
| Small | `shapes.small` | `10.dp` | Unselected filter chips, small thumbnails |
| Medium | `shapes.medium` | `12.dp` | Media cards (`ContinueWatchingCard`, `PosterCard`), source/episode cards |
| Large | `shapes.large` | `22.dp` | Floating `SplitContextMenuOverlay` card, `MoreDrawer` container |
| Extra Large | `shapes.extraLarge` | `24.dp` | Outer corners of grouped settings cards (`GroupOuterCorner`), bottom sheets |
| Full (Pill) | `CircleShape` | `50%` | `MorphingBottomBar` capsules, primary CTAs, selected chips, search pill |

---

## 5. Elevation & Surface Hierarchy

**Official Source:** [Material Design 3 in Compose — Elevation](https://developer.android.com/develop/ui/compose/designsystems/material3).
* **Tonal Elevation First:** Differentiate canvas (`surface`), cards (`surfaceContainer`), and secondary controls (`surfaceContainerHigh`) via tonal surface roles rather than heavy drop shadows or expensive real-time GPU blur (validated by `COMPETITIVE_RESEARCH.md` §3.1 — avoids GPU overhead on Pixel 8a and low-end devices).
* **Shadow Elevation Reserved For Floating Chrome Only:** `MorphingBottomBar` (`8.dp`), `SplitContextMenuOverlay` Layer 1 (`12.dp`) & Layer 2 (`18.dp`), and `ModalBottomSheet` (official M3 default).

---

## 6. Component Catalogue (Official M3 vs. `CUSTOM`)

| Component | Classification | Compose Implementation | Usage & Accessibility Rule |
| --- | --- | --- | --- |
| **NavigationRail / WideNavigationRail** | Official M3 / Expressive | `androidx.compose.material3.NavigationRail` ([Docs](https://developer.android.com/develop/ui/compose/components/navigation-rail)) | Primary nav on Medium (`600–839dp`) & Expanded (`≥840dp`) windows. |
| **ModalBottomSheet** | Official M3 | `androidx.compose.material3.ModalBottomSheet` ([Insets Docs](https://developer.android.com/develop/ui/compose/system/material-insets)) | Root `CastSheet` and Player `AudioSubtitlesSheet`. |
| **Switch** | Official M3 | `androidx.compose.material3.Switch` ([Docs](https://developer.android.com/develop/ui/compose/designsystems/material3)) | Replaces custom `CompactPixelSwitch` (`UX-05`) inside `PixelSwitchRow` with `Modifier.toggleable(role = Role.Switch)` on the row and `onCheckedChange = null` on inner switch so TalkBack reads a single switch target. |
| **FilterChip** | Official M3 | `androidx.compose.material3.FilterChip` | Category filters on Home and chip groups in Settings (48dp touch enforcement). |
| **SplitButtonLayout** | Official M3 Expressive | `SplitButtonLayout` (API stability verified in Stage 7B; fallback: twin `Button` + `IconButton` with 2dp gap) | Show Detail primary Play + dropdown (`PRD` F3). |
| **SingleChoiceSegmentedButtonRow / ButtonGroup** | Official M3 / Expressive | Official M3 segmented controls (verified in Stage 7B) | Library (`Up Next`/`Watchlist`/`Downloads`) and Player (`Sources`/`Episodes`). |
| **Slider / AlertDialog / DropdownMenu / SnackbarHost** | Official M3 | `androidx.compose.material3.*` | Scrubber, URL edit dialogs, split dropdown, and toast feedback. |
| **MorphingBottomBar** | **`CUSTOM`** | Custom zero-sum 3-capsule morphing bar | **Justification:** Core product differentiator (`PRD` §5 #2, #4) integrating 2-tab nav, bottom search input, and portrait video player transport + 1:1 predictive back interpolation. Must enforce `≥48dp` hit bounds, `Role.Tab`, ripple indication, and dynamic `contentDescription` (`UX-03`, `UX-05`). |
| **SplitContextMenuOverlay** | **`CUSTOM`** | Single-pass `Popup` + `Layout` 2-layer floating menu | **Justification:** Eliminates 2-frame jump glitches (`PRD` §5 #7) and supports anchored Download/Cast submenus. Must enforce `≥48dp` row height and dynamic submenu anchoring (`UX-15`). |
| **PixelGroupedColumn / PixelSettingRow** | **`CUSTOM`** | Grouped `Surface` container (`24dp` outer / `4dp` inner / `2dp` gap) | **Justification:** Native Pixel Android 16 settings visual idiom (`PRD` F10) using official M3 `Surface` + `Switch` + `Icon` primitives inside. |

---

## 7. Motion Physics & Reduced-Motion Tokens

**Official Source:** [M3 Motion Physics — How It Works](https://m3.material.io/styles/motion/overview/how-it-works), [M3 Motion Specs](https://m3.material.io/styles/motion/overview/specs), [Adding Motion Physics with Jetpack Compose](https://m3.material.io/blog/m3-expressive-motion-theming).

* **Motion Scheme Choice:** Use Material 3 Expressive's **Standard / Restrained Expressive** spring physics — crisp, responsive spatial springs with **minimal/no overshoot** so video controls and navigation never feel sluggish or bouncy.
* **Spatial Springs (position, size, morphing):**
  * `DockMorphSpring`: `dampingRatio = 0.95f`, `stiffness = 920f` (**CUSTOM** locked dock spring, zero visible bounce).
  * `SnappySpatialSpring`: `dampingRatio = 1.0f` (`Spring.DampingRatioNoBouncy`), `stiffness = 700f` (overlays, chips, predictive-back scrub).
* **Effects Springs / Transitions (opacity, color):**
  * `TabCrossfade`: `150ms` in / `120ms` out.
  * `SharedAxisX`: `260ms`, `±30.dp` slide, `CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)`.
  * `PlayerContainerTransform`: `310ms`, `EmphasizedDecelerate`.
* **Reduced Motion (`Settings.Global.ANIMATOR_DURATION_SCALE == 0f`):** Replace all scale/slide/spring spatial animations with instant state switches or `<= 100ms` opacity crossfades.

---

## 8. Accessibility & Responsive Rules

**Official Sources:** [Compose Accessibility API Defaults](https://developer.android.com/develop/ui/compose/accessibility/api-defaults), [Build Adaptive Apps](https://developer.android.com/develop/ui/compose/build-adaptive-apps), [Window Size Classes](https://developer.android.com/develop/ui/views/layout/use-window-size-classes), [Canonical Layouts](https://developer.android.com/develop/adaptive-apps/guides/canonical-layouts), [Jetpack WindowManager 1.5](https://developer.android.com/blog/posts/jetpack-window-manager-1-5-is-stable).

* **Contrast:** ≥ `4.5:1` for body/metadata text, ≥ `3.0:1` for large text (`≥18sp` bold / `≥24sp`) and active UI icons/controls ([M3 Color Roles](https://m3.material.io/styles/color/roles)).
* **Touch Targets:** Minimum `48×48dp` across every interactive control (`UX-03`).
* **Font Scaling:** All text in `sp`; zero fixed-height text containers (`defaultMinSize` instead of fixed `height` on list/menu rows) verified up to `200%` scale.
* **Semantics:** `Role.Tab` + `selected` on tabs, `Role.Switch` on merged settings rows, non-null `contentDescription` on every icon-only button (`UX-05`), `AutoMirrored` icons for RTL.
* **Window Size Class Breakpoints:**
  * **Compact:** `width < 600dp` -> `MorphingBottomBar`, 1-pane.
  * **Medium:** `600dp ≤ width < 840dp` -> `NavigationRail`, 2-column grids / `ShowDetail` 2-pane.
  * **Expanded / Large / Extra-Large:** `width ≥ 840dp` (`1200dp+`, `1600dp+` per WindowManager 1.5) -> `NavigationRail` / `WideNavigationRail`, `ListDetailPaneScaffold` for Settings, `SupportingPaneScaffold` (65%/35%) for Player.

---

## 9. Theme Architecture (`LiteStreamTheme`)

1. `LiteStreamTheme(themeMode: ThemeMode, dynamicColor: Boolean, content: ...)` resolves `darkTheme` from `System` (`isSystemInDarkTheme()`), `Light`, or `Dark`.
2. Selects `dynamicLightColorScheme`/`dynamicDarkColorScheme` on API 31+ when `dynamicColor == true`, else `LiteStreamLightColorScheme`/`LiteStreamDarkColorScheme`.
3. Provides `LocalLiteStreamColors` (only for the 2 justified `CUSTOM` cinema tokens: `cinemaDockBg`, `scrubberAccent`) and `LocalLiteStreamReducedMotion` via `CompositionLocalProvider`.
4. Supplies `MaterialTheme(colorScheme, typography, shapes, motionScheme)` — exact `motionScheme` API verified in **Stage 7B**.
