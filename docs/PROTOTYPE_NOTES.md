# Stage 9 — Interactive Prototype Notes (`PROTOTYPE_NOTES.md`)

**Project:** LiteStream (`skray9403/litestream-v4`)  
**Prototype File:** `design-reference/prototype/litestream-prototype.html` (also opened in Canvas)  
**Inputs Read:** `design-reference/hifi/litestream-hifi.html`, `docs/DESIGN_SPEC.md`, `docs/USER_FLOWS.md`, `docs/STAGE_PLAN.md`  
**Role:** Senior Interaction Designer  
**Constraint:** Prototype verification only — no production Android/Kotlin development started.

---

## 1. End-to-End Walkthrough Verification (`USER_FLOWS.md` Flows 1–8)

Every flow in `USER_FLOWS.md` is clickable end-to-end inside `litestream-prototype.html`:

1. **Flow 1 (First-Time 0-Sources vs. Returning Launch):** Toggle *"Toggle 0-Sources Mode"* in the top bar to test the Empty-Source Onboarding card -> *"Configure Sources"* -> `SettingsSub(Sources)`.
2. **Flow 2 (Home Discovery, Filtering & Quick Play):** Click hero carousel dots, toggle hero Watchlist, filter by category chips (with empty-state reset), tap cards to open `Show Detail`, or tap Hero CTA to open `Video Player`.
3. **Flow 3 (Unified Library Management):** Switch `Library` tab -> toggle `Up Next` / `Watchlist` / `Downloads` -> open `⋮` -> `Remove` -> verify **Undo** Snackbar restores state and empty segment renders *"Browse Home"* CTA.
4. **Flow 4 (Show Detail & Split Play):** Tap Split Play primary vs. trailing `▾` dropdown (*"Play from beginning (00:00)"* resets scrubber to `00:00`; *"Play 4K HDR Direct CDN"* selects Source #3; *"Download Season"* marks item downloaded); inspect per-episode progress bars and episode-scoped `⋮` menu (`Play now (S1, E2)` plays exact episode).
5. **Flow 5 (Video Playback, Source Failover, Portrait Action Strip, Fullscreen & Lock):**
   * Portrait Player showcases the newly approved **Action Pill Strip** (`Cast`, `Audio & CC`, `Settings`) below title + roomy 2-capsule Cinema Bottom Dock (`[ ← ]` + `[ ↺10 · ❚❚ · 10↻ ]`).
   * Live 1-second playback timer, working scrubber, `-10s`/`+10s` seek, source switching (preserving timestamp), replace-in-place episode switching (single Back exits Player — `UX-11`), *"Simulate Stream Error"* -> *"Try Next Source"* failover, `Audio & Subtitles` sheet, scrollable `MoreDrawer`, `20:9 Landscape` rotation with tap-to-toggle overlay and decoupled `Skip Intro ›` pill, and `Lock controls`.
6. **Flow 6 (Global Search):** Tap bottom-right `⌕` capsule -> bottom dock morphs and auto-focuses input -> type query (or tap Recent chips) -> test Clear `✕` button and zero-results empty state.
7. **Flow 7 (Root Cast Connection):** Tap `⎙` from `Home`, `Library`, `Player`, or `SplitContextMenu -> Cast to TV` -> opens root-hosted Cast sheet without hijacking navigation (`UX-10`) or connects directly from context menu.
8. **Flow 8 (Settings Deep Search & Live Permissions):** Tap `LS` avatar -> search nested setting keywords (e.g., `"doh"`, `"torrserver"`, `"incognito"`) -> empty groups hide cleanly -> toggle Dark theme, edit TorrServer URL (with `http://` validation), and toggle `POST_NOTIFICATIONS` permission status in `Privacy & Security`.

---

## 2. Explicit List of Unimplemented Interactions (Prototype Scope Boundary)

These require native Android / Stage 11 implementation and are intentionally not simulated as fake OS features:

1. **Real Media3 `ExoPlayer` / `PlayerSurface` Decoding:** Prototype uses a ticking timer over a styled frame rather than decoding real HLS/MP4 streams or hardware `MediaCodec` pipelines.
2. **OS-Level Picture-in-Picture (`enterPictureInPictureMode`):** Tapping PiP in `MoreDrawer` displays an explicit note that PiP requires Android OS runtime.
3. **Native 1:1 Gesture-Driven Predictive Back Scrubbing:** HTML prototype implements discrete Back pop with exact back-stack priority (overlays -> lock -> landscape -> route pop), whereas continuous edge-swipe progress (`0f..1f`) requires Android `PredictiveBackHandler` in Stage 11.
4. **Disk Persistence Across Reload (Room / DataStore):** Prototype state lives in browser memory during the session and resets on page reload or *"Reset State"*.
5. **Real Cast mDNS / MediaRouter Discovery & System Android Permission Dialogs:** Simulated with realistic sample receivers and toggleable permission state.
6. **Remote Extension / Stremio HTTP Network Calls & Offline Cache Sync:** Uses realistic local sample catalog data (`6` titles, `4` sources).
