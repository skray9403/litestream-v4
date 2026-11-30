# Stage 0 — Stage Selection Plan (`STAGE_PLAN.md`)

**Status:** `PENDING HUMAN CONFIRMATION` (pre-ticked for **Full** track per *"Do everything"* instruction; awaiting approval of Stage 0 exit gate and confirmation of the `ASSUMPTION` items below before starting Stage 1).

---

## 1. Selected Track & Checklist

**Track:** **Full** (`0–15`, all of Stage 14: `14A–14J`)

```
[x] 0   Setup, baseline capture & stage selection  -> STAGE_PLAN.md, BASELINE.md, ENVIRONMENT.md
[x] 1   Product discovery                          -> PRD.md
[x] 2   UX audit                                   -> UX_AUDIT.md
[x] 3   Competitive research                       -> COMPETITIVE_RESEARCH.md
[x] 4   Information architecture                   -> INFORMATION_ARCHITECTURE.md
[x] 5   User flows                                 -> USER_FLOWS.md
[x] 6   Wireframing                                -> WIREFRAMES.md
[x] 7   Design system                              -> DESIGN_SYSTEM.md
[x] 7B  Feasibility check                          -> FEASIBILITY.md
[x] 8   High-fidelity visual design                -> DESIGN_SPEC.md + design source
[x] 9   Interactive prototype                      -> prototype + unimplemented list
[x] 10  Design approval and freeze                 -> approval report, frozen spec
[x] 11  Jetpack Compose implementation             -> code + IMPLEMENTATION_STATUS.md
[x] 12  Visual QA (+ screenshot tests)             -> VISUAL_QA.md
[x] 13  UX and accessibility testing               -> UX_A11Y_TEST_REPORT.md
[x] 14  Performance — all parts:
    [x] 14A Budgets and device matrix
    [x] 14B Static analysis (Compose compiler reports, Lint, APK Analyzer)
    [x] 14C Microbenchmarks (non-UI hot paths)
    [x] 14D Macrobenchmarks (startup, scroll, animation, memory, power)
    [x] 14E Baseline Profiles and Startup Profiles
    [x] 14F JankStats and runtime frame metrics
    [x] 14G System tracing (Perfetto, custom trace sections, Compose tracing)
    [x] 14H Android Studio Profiler session (CPU, memory, energy, network)
    [x] 14I Leaks, StrictMode and ANR safety
    [x] 14J Build size, R8 and performance CI
[x] 15  Regression and release verification        -> REGRESSION_REPORT.md
```

---

## 2. Dependency Check

All upstream dependencies in the prompt pack's dependency table are satisfied on the **Full** track:
* Stages 8–10 depend on Stages 6 & 7 -> **Ticked**.
* Stage 11 depends on Stage 10 (frozen spec) -> **Ticked**.
* Stage 12 depends on Stage 11 + design reference -> **Ticked**.
* Stages 14D & 14E depend on Stage 14A, a physical device, and a benchmark build variant -> **Ticked** (physical-device execution is `MANUAL` on Pixel 8a; benchmark build variant will be added in 14A).
* Stage 15 depends on Stage 0 baseline -> **Ticked** (on-device baseline screenshots & rough perf snapshot still `NOT RUN` until captured on device).

---

## 3. Project Configuration (Awaiting Confirmation)

| Setting | Proposed Value | Status |
| --- | --- | --- |
| **Design-source mode (Stages 6–10)** | **HTML prototype** (self-contained static/interactive HTML+CSS using design tokens, viewable directly in browser/Canvas) — or **Compose Preview catalogue** if preferred. *(Figma is UNAVAILABLE.)* | `ASSUMPTION` — please confirm |
| **Target devices (testing & benchmarking)** | Primary physical device: **Google Pixel 8a** (mid-range, 412×915dp, Tensor G3, 8GB RAM, Android 16 / GrapheneOS). Low-end / flagship / tablet devices TBD. | `ASSUMPTION` — please confirm |
| **Supported Android versions** | `minSdk = 28` (Android 9) to `targetSdk = 37` / `compileSdk = 37.1` (per `app/build.gradle.kts:8-17`). | Verified in code — confirm if unchanged |
| **Must-not-change constraints** | 1. Pure Jetpack Compose + Media3 `PlayerSurface` (zero XML layouts / `PlayerView`).<br>2. Persistent Zero-Sum 3-Capsule `MorphingBottomBar` + 1:1 Predictive Back.<br>3. Portrait player controls (Cast/CC/Settings) in persistent bottom bar (no duplicate top icons).<br>4. Package ID `com.litestream.app` and streaming-only focus (no manga/novels/music bloat). | `ASSUMPTION` — please confirm or edit |
