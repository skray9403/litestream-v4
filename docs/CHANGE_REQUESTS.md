# Change Requests Log (`CHANGE_REQUESTS.md`)

All proposed modifications to frozen artifacts (`docs/DESIGN_SPEC.md` and upstream approved docs) must be logged here in §3.2 format and explicitly approved by the human before editing frozen files or changing Stage 11 code.

**Trigger:** Post-Stage 11 independent design & production-readiness audit and specification reviews (2026-11-30). Note: [Run #46343524628](https://github.com/skray9403/litestream-v4/actions/runs/46343524628) verifies the pre-CR Stage 11 baseline only; each approved CR batch requires fresh green CI runs and Batch D running-device evidence.

**Scope Lock & Consolidation Gate:** This change-request set is locked at `CR-001`–`CR-010` (no further CR expansion). No new feature development may start until Batches A–C and the revised navigation, Home screen, Detail-to-Player flow, and Search experience pass visual verification on actual running devices (Stage 12 / Batch D).

## Coupled Delivery Batches & Execution Order

| Batch | Internal Sequence | Type | Final Acceptance Requirement | Status |
| --- | --- | --- | --- | --- |
| **Batch A** | **CR-002 -> CR-001** | Architecture -> Layout (Spec + Code) | Back stack owns navigation state (`DockMode` derived); deterministic adaptive layout (`320–599dp` responsive dock with per-mode width budget, `600–839dp` `NavigationRail`, `>=840dp` `PermanentNavigationDrawer` on root routes); player transport & mini-player lifecycle defined; zero `Modifier.scale()` or `<48dp` hitboxes; working predictive back | `APPROVED` (Human, 2026-11-30) |
| **Batch B** | **CR-004 -> CR-003** | Scope Pruning -> Home Density (Spec + Code) | Explicit v1 route graph with zero dead controls, orphaned menus, or P2 routes; compact Home hero (`280/290/300dp` full-component experiment) shows `Continue Watching` heading + `>=50%` of first card (with legible title/resume cue) above fold on Pixel 8a rendered viewport | `APPROVED` (Human, 2026-11-30) |
| **Batch C** | **CR-005 -> CR-007 -> CR-006** | Source Contract -> Player Map -> Tokens (Spec + Code) | Conflict-free deterministic auto-source & failover contract passes all 14 unit tests; `Cast` hidden until real integration exists; complete 6-column v1 player control inventory with `Anime4K` deferred; 200%-safe scalable typography & named `cinemaAccent` token | `APPROVED` (Human, 2026-11-30) |
| **Batch D** | **CR-008, CR-009, CR-010** | Stage 12 Device Investigations (Evidence Only) | Repeatable running-app Evidence Packet + Minimum Coverage Matrix across Compact (Pixel 8a) and Medium/Expanded windows for Detail, Player, and Search (including live IME keyboard and predictive back) | `APPROVED` (Human, 2026-11-30) |

## Approved Code & Spec Change Requests (CR-001 to CR-007)

### CR-001 — 2026-11-30 — Stages 7, 8, 10, 11 (`R02`: Responsive Dock Sizing Contract & Per-Mode Width Budget — Batch A after `CR-002`)
- **What changes:** Replace proportional geometric compression of the fixed `364dp` `MorphingBottomBar` with an explicit responsive allocation contract:
  - **Root destinations:** 3 root navigation destinations (`Home`, `Library`, `Search`) inside the primary navigation pill (`144.dp` = total minimum width for all 3 destinations at `48.dp` each, not a single capsule). No duplicate Search capsule.
  - **Modifier & sizing contract:** Apply `Modifier.widthIn(max = 380.dp).fillMaxWidth()` (constraint *before* `fillMaxWidth`) with horizontal system-bar/gesture inset padding and full RTL mirroring. **Never use `Modifier.scale()`** to make the dock fit — the `48.dp` minimum applies to actual clickable hitboxes, not scaled visuals. Selected vs. unselected destinations are differentiated via M3 `secondaryContainer` pill fill + icon/label contrast.
  - **Per-Mode Layout Width Budget (available width = viewport minus horizontal system/gesture insets, e.g. `288–304dp` on a `320dp` screen):**

| `DockMode` | Nav / Primary Min Width | Coexisting Contextual Controls | Spacing (Min / Pref) | Exact Overflow Fallback Order (Before Touch Shrink) |
| --- | --- | --- | --- | --- |
| `RootNav` | `144dp` (3-dest pill: `Home`, `Library`, `Search` = `3 × 48dp`) | Optional Settings icon capsule (`48dp`); total min `198dp` | `6dp` / `10dp` | 1) Reduce gaps `10->6dp`; 2) Drop optional destination text labels (keep `contentDescription`); 3) Compact icon-only capsules at `48dp` |
| `Search` | `48dp` Back capsule | Flexible search input pill (`>=160dp`) + optional Clear icon (`48dp` when non-empty); total min `214dp` without Clear / `268dp` with Clear | `6dp` / `10dp` | 1) Reduce gaps `10->6dp`; 2) Ellipsize placeholder text; input shrinks horizontally down to `160dp` while Back/Clear stay `48dp` |
| `DetailToolbar` | `48dp` Back capsule | Title pill (`>=120dp`, `maxLines=1` ellipsis) + Overflow (`48dp`); total min `228dp` | `6dp` / `10dp` | 1) Reduce gaps `10->6dp`; 2) Ellipsize title pill first; Back & action capsules remain `>=48dp` |
| `PlayerTransport` | `48dp` Back capsule | Transport pill (`↺10` `48dp` + `Play/Pause` `48dp` + `10↻` `48dp` = `144dp` min); total min `198dp` | `6dp` / `10dp` | 1) Reduce gaps `10->6dp`; 2) Reduce internal transport pill horizontal padding while keeping all 3 buttons `>=48dp` |
| `SettingsToolbar` | `48dp` Back capsule | Title/Search pill (`>=140dp`); total min `194dp` | `6dp` / `10dp` | 1) Reduce gaps `10->6dp`; 2) Ellipsize title/placeholder text; Back stays `48dp` |

  - **Required verification widths:** Test at `320dp`, `360dp`, `380dp`, `412dp`, and `599dp` (plus 200% font scale and RTL at `320dp`), with zero clipping, overlap, horizontal scrolling, or `<48dp` hit targets; verify clean handoff to `NavigationRail` at `>=600dp`.
- **Impact on frozen files:** `docs/DESIGN_SYSTEM.md`, `docs/DESIGN_SPEC.md`
- **Impact on already-built code:** `MorphingBottomBar.kt`, `LiteStreamApp.kt`
- **Decision:** `APPROVED` | **By:** Human (2026-11-30)

### CR-002 — 2026-11-30 — Stages 8, 10, 11 (`R01`: Navigation Ownership, `DockMode`, Mini-Player Lifecycle & Adaptive Breakpoints — Batch A first)
- **What changes:** Back stack owns route state; sealed `DockMode` (`RootNav`, `Search`, `DetailToolbar`, `PlayerTransport`, `SettingsToolbar`) is strictly derived. `PlayerTransport` is active `VideoPlayerScreen` transport; v1 has no persistent in-app mini-player bar (system PiP used instead). Deterministic breakpoints: `320–599dp` `MorphingBottomBar`, `600–839dp` `NavigationRail`, `>=840dp` `PermanentNavigationDrawer` on root routes (collapsing on immersive `VideoPlayerScreen`, which retains dedicated transport controls). Predictive Back tied strictly to real route transitions.
- **Impact on frozen files:** `docs/INFORMATION_ARCHITECTURE.md`, `docs/DESIGN_SPEC.md`
- **Impact on already-built code:** `MorphingBottomBar.kt`, `LiteStreamApp.kt`, `VideoPlayerScreen.kt`
- **Decision:** `APPROVED` | **By:** Human (2026-11-30)

### CR-003 — 2026-11-30 — Stages 6, 8, 10, 11 (`R03`: Compact Home Hero Experiment & Content-Type Filters — Batch B after `CR-004`)
- **What changes:** Full-component Home hero height reduced from `388dp` to `290dp` (`280–300dp` experiment) so `Continue Watching` heading + `>=50%` of first card (with legible title/resume cue) appear above the fold on Pixel 8a rendered viewport. Always-visible Home filter chips trimmed to pure content types (`All`, `Movies`, `Series`).
- **Impact on frozen files:** `docs/WIREFRAMES.md`, `docs/DESIGN_SPEC.md`
- **Impact on already-built code:** `HomeAndLibraryScreens.kt`, `LiteStreamModels.kt`
- **Decision:** `APPROVED` | **By:** Human (2026-11-30)

### CR-004 — 2026-11-30 — Stages 1, 4, 8, 10, 11 (`R06`, `R08`: Explicit v1 Route Graph & Zero-Orphan P2 Removal — Batch B first)
- **What changes:** Remove all unimplemented P2 chrome and routes from v1 (`Downloads`, `Telegram`, `Websites`, `YouTube`, standalone `Battery`) across Library, Detail, SplitContextMenu, Player, Settings hub/subpages/search, Models, ViewModel, and App routes. Retain exact 8 v1 Settings routes (`Sources`, `Video Player`, `Video Quality`, `Subtitles & Audio`, `Tracking`, `Network`, `Notifications`, `Privacy`) with calmer `56–64dp` rows and `16dp/4dp` group corners.
- **Impact on frozen files:** `docs/PRD.md`, `docs/INFORMATION_ARCHITECTURE.md`, `docs/DESIGN_SPEC.md`
- **Impact on already-built code:** `HomeAndLibraryScreens.kt`, `DetailAndSearchScreens.kt`, `SplitContextMenu.kt`, `VideoPlayerScreen.kt`, `SettingsScreens.kt`, `PixelSettingsComponents.kt`, `LiteStreamModels.kt`, `LiteStreamViewModel.kt`, `LiteStreamApp.kt`, `LiteStreamViewModelTest.kt`
- **Decision:** `APPROVED` | **By:** Human (2026-11-30)

### CR-005 — 2026-11-30 — Stages 8, 10, 11 (`R09` + Conflict-Free `R12` Contract: Detail Play Hierarchy & Auto-Source Selection — Batch C first)
- **What changes:** Dominant primary `Play`/`Resume` CTA + explicit `Sources` secondary CTA on Detail, backed by conflict-free local deterministic source selection (preferred does NOT bypass 5-min in-session cooldown; lexicographic reliability comparator Tier 0–3; quality desc -> provider priority asc -> `sourceId` asc; recoverable vs. permanent error map; bounded single-attempt failover cycle; seekability guard on position restore; manual override cancels in-flight failover) verified by 14 mandatory JUnit tests.
- **Impact on frozen files:** `docs/DESIGN_SPEC.md`, `docs/USER_FLOWS.md`
- **Impact on already-built code:** `DetailAndSearchScreens.kt`, `LiteStreamViewModel.kt`, `VideoPlayerScreen.kt`, `LiteStreamViewModelTest.kt`
- **Decision:** `APPROVED` | **By:** Human (2026-11-30)

### CR-006 — 2026-11-30 — Stages 7, 8, 10, 11 (`R10`, `R11`: Calmer Typography, 200% Font-Scale Resilience & Named Cinema Accent Token — Batch C after `CR-007`)
- **What changes:** Calmer type weights, `LabelSmall >= 12sp`, zero fixed-height text clipping at 200% font scale, and named `cinemaAccent` token (`#FF3B5C`) confined strictly to active playback progress/scrubbers.
- **Impact on frozen files:** `docs/DESIGN_SYSTEM.md`, `docs/DESIGN_SPEC.md`
- **Impact on already-built code:** `LiteStreamTheme.kt` and screen accent/type call sites
- **Decision:** `APPROVED` | **By:** Human (2026-11-30)

### CR-007 — 2026-11-30 — Stages 8, 10, 11 (`R13` + `R17` Cast Resolution: Reorganize `MoreDrawer` & Complete Conditional Control Inventory — Batch C after `CR-005`)
- **What changes:** Hide `Cast` when `isCastAvailable == false`; disable `Audio & CC` with clear feedback when single-track; rename `Settings` strip pill to `More` (`More playback options`); reorganize `MoreDrawer` into `Playback`, `Video & Display`, and `Advanced` (live decoder stats only); remove P2 `Anime4K`; verify 1:1 control reachability.
- **Impact on frozen files:** `docs/DESIGN_SPEC.md`
- **Impact on already-built code:** `VideoPlayerScreen.kt`, `SplitContextMenu.kt`, `LiteStreamViewModel.kt`, `LiteStreamViewModelTest.kt`
- **Decision:** `APPROVED` | **By:** Human (2026-11-30)

## Approved Design Investigations (CR-008 to CR-010 — Batch D: Evidence Only, Stage 12)
- **CR-008:** Detail artwork, movie/series distinction & multi-width running-app layout — `APPROVED` (Evidence Only)
- **CR-009:** Portrait & wider-window player density & Detail-to-Player flow — `APPROVED` (Evidence Only)
- **CR-010:** Bottom-dock Search live Android IME keyboard & Predictive Back precedence — `APPROVED` (Evidence Only)
