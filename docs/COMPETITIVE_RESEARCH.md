# Stage 3 — Competitive Research (`COMPETITIVE_RESEARCH.md`)

**Project:** LiteStream (`skray9403/litestream-v4`)  
**Inputs Read:** `STAGE_PLAN.md`, `PRD.md`, `UX_AUDIT.md`  
**Outputs Written:** `docs/COMPETITIVE_RESEARCH.md`, `design-reference/competitors/*`  
**Role:** Senior Product Design Researcher  
**Sourcing Compliance:** Every competitor claim below cites a verified public URL retrieved during Stage 3. No unverified claims are included.

---

## 1. Selected Reference Products & Relevance

| Product | Primary Source URL(s) | Why It Is Relevant to LiteStream |
| --- | --- | --- |
| **1. Stremio Mobile (Native Compose)** | [stremio-native/stremio-android](https://github.com/stremio-native/stremio-android), [The Stremio Blog](https://blog.stremio.com/), [Stremio Addons](https://stremio-addons.net/) | Directly comparable stack (Kotlin, Jetpack Compose, Android SDK 37, ExoPlayer/Media3 + MPV) solving Stremio add-on browsing, stream selection, remembered Continue Watching streams, and subtitle/audio controls (`PRD` F1, F2, F5, F10). |
| **2. Findroid (Native Jellyfin Android)** | [Findroid Releases](https://github.com/jarnedemeulemeester/findroid/releases), [Findroid PRs](https://github.com/jarnedemeulemeester/findroid/pulls), [JellyWatch 2026 Comparison](https://jellywatch.app/blog/findroid-vs-jellyfin-official-android-app-comparison-2026), [Findroid Issue #1332](https://github.com/jarnedemeulemeester/findroid/issues/1332), [Issue #833](https://github.com/jarnedemeulemeester/findroid/issues/833) | Benchmark Material Design 3 native Android home-server client solving Media3/ExoPlayer + MPV fallback, Media Segments intro/outro skip, trickplay seek previews, and runtime permission management in Settings (`PRD` F3, F5, F10; `UX-01`, `UX-08`). |
| **3. CloudStream & Nekomo (Extension-Based Android Players)** | [CloudStream README](https://github.com/recloudstream/cloudstream/blob/master/README.md), [Nekomo README](https://github.com/Nekomo-App/neko-source) | Directly addresses bring-your-own-source extension architecture, per-title source pickers with preferred source first, automatic metadata API failover, tracker-only empty-source mode, PiP, and local-first offline libraries without accounts (`PRD` F2, F4, F5, F6, F10; `UX-02`, `UX-07`). |
| **4. Google TV (Android App)** | [Google TV Official](https://tv.google/intl/en_in/), [Android Central Google TV Redesign](https://www.androidcentral.com/apps-software/android-tv/the-google-tv-app-gets-a-much-needed-redesign-but-theres-one-missing-piece) | Industry reference for unified cross-source discovery, combined Library + Watchlist bottom navigation, universal Watchlist, and non-disruptive Cast/remote access (`PRD` F1, F2, F7; `UX-06`, `UX-10`). |

---

## 2. Comparative Analysis Matrix

| Dimension | Stremio Mobile | Findroid | CloudStream / Nekomo | Google TV |
| --- | --- | --- | --- | --- |
| **Navigation Architecture** | Add-on discovery, catalog, library, detail, and player flows ([GitHub](https://github.com/stremio-native/stremio-android)) | Material Design 3 mobile/tablet navigation redesigned for Jellyfin 10.11/12 ([Releases](https://github.com/jarnedemeulemeester/findroid/releases), [JellyWatch](https://jellywatch.app/blog/findroid-vs-jellyfin-official-android-app-comparison-2026)) | Customizable home rows (trending, popular, genre) + phone & TV flavors ([CloudStream](https://github.com/recloudstream/cloudstream/blob/master/README.md), [Nekomo](https://github.com/Nekomo-App/neko-source)) | Combined Library and Watchlist tab to reduce bottom-bar tab sprawl ([Android Central](https://www.androidcentral.com/apps-software/android-tv/the-google-tv-app-gets-a-much-needed-redesign-but-theres-one-missing-piece)) |
| **Source Selection & Resume** | Remembered stream selection when resuming from Continue Watching; direct HTTP + local streaming server ([GitHub](https://github.com/stremio-native/stremio-android)) | Multi-version media handling and server address selection ([PR #1148](https://github.com/jarnedemeulemeester/findroid/pull/1148), [PRs](https://github.com/jarnedemeulemeester/findroid/pulls)) | Per-title sources dropdown listing preferred source first; backup metadata failover (AniList -> Kitsu -> MAL) ([Nekomo](https://github.com/Nekomo-App/neko-source)) | Single screen aggregating multiple streaming services without jumping apps ([Google TV](https://tv.google/intl/en_in/)) |
| **Playback & Resilience** | Dual internal backends: ExoPlayer/Media3 default + optional MPV; web-parity subtitle delay/size/position & local import ([GitHub](https://github.com/stremio-native/stremio-android)) | ExoPlayer + MPV backend; Media Segments API for intro/outro/credits; trickplay during seek; documented E-AC-3 HW decoder failure on Android 17 showing need for software/MPV fallback ([Releases](https://github.com/jarnedemeulemeester/findroid/releases), [Issue #1332](https://github.com/jarnedemeulemeester/findroid/issues/1332)) | Built-in player + PiP + external player fallback + Chromecast ([CloudStream](https://github.com/recloudstream/cloudstream/blob/master/README.md), [Nekomo](https://github.com/Nekomo-App/neko-source)) | Casting to Chromecast / Google TV + virtual remote ([Google TV](https://tv.google/intl/en_in/)) |
| **Design System & Performance Modes** | Global Classic (lower-cost Material) vs Modern (Liquid Glass) with configurable performance mode & adaptive contrast ([GitHub](https://github.com/stremio-native/stremio-android)) | Material Design 3 with native Compose/Android UI polish ([JellyWatch](https://jellywatch.app/blog/awesome-jellyfin-clients-complete-ecosystem-guide-2026)) | No ads, no tracking/analytics, open-source licenses in Settings ([CloudStream](https://github.com/recloudstream/cloudstream/blob/master/README.md), [Nekomo](https://github.com/Nekomo-App/neko-source)) | Material Design editorial cards & cross-device watchlist ([Google TV](https://tv.google/intl/en_in/)) |
| **Empty, Offline & Permission States** | Account-synced library & add-ons; community feedback notes subtitle add-on failures are top pain point ([GitHub](https://github.com/stremio-native/stremio-android), [Reddit](https://www.reddit.com/r/StremioAddons/comments/1cdmchv/can_we_all_agree_that_stremios_weakest_feature_is/)) | Runtime permission requests during setup + permission management in Settings ([Releases](https://github.com/jarnedemeulemeester/findroid/releases)); offline watch-progress sync & keeping downloaded items reachable when server drops them ([PRs](https://github.com/jarnedemeulemeester/findroid/pulls)) | Tracker-only mode with episode progress when no sources are installed; local offline library without account (export/import) ([Nekomo](https://github.com/Nekomo-App/neko-source)) | Optional profile personalization & cross-device watchlist ([Google TV](https://tv.google/intl/en_in/)) |

---

## 3. Per-Product Deep Dive (Adapt vs. Avoid)

### 3.1 Stremio Mobile (`stremio-native/stremio-android`)
* **What it does well:** Remembered stream selection on Continue Watching resume, dual ExoPlayer/MPV backend behind a backend-neutral player API, web-parity subtitle styling/delay/local import, and offering a low-cost Classic Material mode alongside heavy visual effects ([GitHub](https://github.com/stremio-native/stremio-android)).
* **Why it works:** Eliminates repetitive source re-picking on every resume and prevents subtitle add-on failures (Stremio's most cited weakness on [r/StremioAddons](https://www.reddit.com/r/StremioAddons/comments/1cdmchv/can_we_all_agree_that_stremios_weakest_feature_is/) and [r/Stremio](https://www.reddit.com/r/Stremio/comments/1imr6gj/what_features_would_you_add_to_stremio/)) from breaking playback.
* **What to adapt for LiteStream:**
  * Remember the last working `StreamSource` per title/episode when resuming (`PRD` F1, F5; `UX-01`, `UX-09`).
  * Keep a backend-neutral player abstraction defaulting to Media3 `PlayerSurface` (`PRD` §5 #1) while allowing FFmpeg/MPV fallback later (`PRD` P2).
  * Provide subtitle size/delay/local-track controls inside the Audio & Subtitles sheet (`PRD` F5, F10).
* **What NOT to copy:** Heavy translucent Liquid Glass blur layers (`com.kyant.backdrop`) that add GPU cost on mid/low-end devices, or bundling a Rust torrent server when LiteStream's P0 scope is lightweight HTTP/HLS streaming.
* **How to improve for LiteStream:** Combine Stremio's remembered-stream resume with LiteStream's inline portrait source list (`VideoPlayerScreen.kt:334-371`) so switching away from a stalled mirror takes 1 tap without leaving the player.

### 3.2 Findroid (`jarnedemeulemeester/findroid`)
* **What it does well:** Native Material 3 design ([JellyWatch](https://jellywatch.app/blog/awesome-jellyfin-clients-complete-ecosystem-guide-2026)), Media Segments API for skipping intros/outros/credits, trickplay thumbnails during seek gestures, and real runtime permission requests during setup paired with live Settings management ([Findroid Releases](https://github.com/jarnedemeulemeester/findroid/releases)).
* **Why it works:** Keeps playback controls responsive and honest about Android system permissions. Conversely, Findroid's open issues reveal exact UX traps to avoid:
  * **Issue #833** ([GitHub](https://github.com/jarnedemeulemeester/findroid/issues/833)): Tying the Skip Intro button to media-control visibility causes it to vanish when users hide controls.
  * **Issue #880** ([GitHub](https://github.com/jarnedemeulemeester/findroid/issues/880)): Unhandled hardware config changes (Bluetooth keyboard connect/disconnect) restart playback at 0:00.
  * **Issue #1332** ([GitHub](https://github.com/jarnedemeulemeester/findroid/issues/1332)): Android 17 hardware E-AC-3 decoder stalls at 0:00 unless falling back to software/FFmpeg audio decoding.
* **What to adapt for LiteStream:**
  * Real runtime permission checks & system Settings deep-links in Privacy Settings (`PRD` F10, `UX-08`).
  * Decoupled Skip Intro/Outro pill visibility from landscape control auto-hide (`UX-14`).
  * Automatic audio-renderer fallback / error recovery banner when `MediaCodecAudioRenderer` fails (`UX-01`, `PRD` F5).
* **What NOT to copy:** Restarting playback on peripheral/configuration changes, or tying skip buttons to control-bar visibility.
* **How to improve for LiteStream:** Ensure `MainActivity` configuration-change handling preserves `ExoPlayer` position inside a ViewModel/Player holder and surfaces clear inline recovery on decoder errors.

### 3.3 CloudStream & Nekomo (`recloudstream/cloudstream`, `Nekomo-App/neko-source`)
* **What it does well:** Local-first offline library that works without an account (with export/import), per-title source chooser ranking the user's preferred source first, automatic metadata API failover (AniList -> Kitsu -> MAL/Jikan), and a graceful "tracker-only mode with episode progress" when no sources are installed ([Nekomo](https://github.com/Nekomo-App/neko-source), [CloudStream](https://github.com/recloudstream/cloudstream/blob/master/README.md)).
* **Why it works:** Prevents blank dead-end screens on first launch before extensions are configured and ensures local watch history never depends on cloud login.
* **What to adapt for LiteStream:**
  * Graceful empty-source / first-run onboarding state on Home & Detail ("No sources configured — Add a source in Settings" + browsable metadata/watchlist) (`UX-07`, `PRD` F1, F2, F10).
  * Local-first Room persistence with zero mandatory login (`UX-02`, `PRD` §8 #5).
  * Episode-level progress indicators on Show Detail (`UX-17`, `PRD` F3).
* **What NOT to copy:** Bundling manga readers (Mihon) or sprawling multi-category extension settings that dilute a streaming-only video app (`PRD` §6, `UX-16`).
* **How to improve for LiteStream:** Keep source management streamlined inside a single clean Settings -> Sources screen with clear repo health badges instead of nested legacy plugin menus.

### 3.4 Google TV (Android App)
* **What it does well:** Combines Library and Watchlist into a single tab to simplify bottom navigation ([Android Central](https://www.androidcentral.com/apps-software/android-tv/the-google-tv-app-gets-a-much-needed-redesign-but-theres-one-missing-piece)), unifies discovery across services on one screen, and offers Cast/remote controls without hijacking the active screen into an unrelated video ([Google TV](https://tv.google/intl/en_in/)).
* **Why it works:** Two primary destinations (Home + unified Library) minimize cognitive load while keeping Cast globally accessible.
* **What to adapt for LiteStream:**
  * Validates LiteStream's 2-tab root dock (`Home` + unified `Library` containing Up Next / Watchlist / Downloads) (`PRD` F2, F7).
  * Root-hosted Cast sheet accessible from Home, Library, Detail, and Player without force-navigating to `VideoPlayerScreen` (`UX-10`).
* **What NOT to copy:** Account-gated recommendations or store/purchase upsell tabs.
* **How to improve for LiteStream:** Pair the 2-tab unified Library model with LiteStream's persistent 3-capsule `MorphingBottomBar` and bottom-edge Search capsule (`PRD` F4, F7) for superior one-handed reachability.

---

## 4. Recommendations Mapped to PRD & UX Audit

| Recommendation | Reference Source | Maps to PRD / UX Audit |
| --- | --- | --- |
| Remember last working stream source per title/episode on Continue Watching resume | [Stremio Mobile](https://github.com/stremio-native/stremio-android), [Nekomo](https://github.com/Nekomo-App/neko-source) | `PRD` F1, F5; `UX-01`, `UX-09` |
| Implement Media3 `PlayerSurface` with graceful codec/network error banner & 1-tap source failover | [Stremio Mobile](https://github.com/stremio-native/stremio-android), [Findroid #1332](https://github.com/jarnedemeulemeester/findroid/issues/1332) | `PRD` F5, §5 #1; `UX-01` |
| Keep Skip Intro/Outro pill decoupled from auto-hiding landscape controls | [Findroid #833](https://github.com/jarnedemeulemeester/findroid/issues/833), [Findroid Releases](https://github.com/jarnedemeulemeester/findroid/releases) | `PRD` F5; `UX-14` |
| Host Cast sheet at root level (`LiteStreamApp`) so casting works from any screen without hijacking nav | [Google TV](https://tv.google/intl/en_in/), [CloudStream](https://github.com/recloudstream/cloudstream/blob/master/README.md) | `PRD` F5, P1; `UX-10` |
| Local-first Room/DataStore library & watch progress with zero mandatory account | [Nekomo](https://github.com/Nekomo-App/neko-source) | `PRD` F2, §8 #5; `UX-02` |
| Explicit empty/first-run states (when 0 sources, 0 filter matches, or empty Watchlist) | [Nekomo](https://github.com/Nekomo-App/neko-source) | `PRD` F1, F2, F4; `UX-07` |
| Real Android runtime permission checks + Settings deep-links instead of hardcoded badges | [Findroid Releases](https://github.com/jarnedemeulemeester/findroid/releases) | `PRD` F10, §7; `UX-08` |
| Show episode-level progress & metadata on Show Detail | [Nekomo](https://github.com/Nekomo-App/neko-source) | `PRD` F3; `UX-17` |
| Retain 2-tab root dock (`Home` + unified `Library`) and lightweight Material 3 surfaces (no heavy blur) | [Android Central](https://www.androidcentral.com/apps-software/android-tv/the-google-tv-app-gets-a-much-needed-redesign-but-theres-one-missing-piece), [Stremio Mobile](https://github.com/stremio-native/stremio-android) | `PRD` F2, F7; `UX-03`, `UX-04` |

---

## 5. Reference Library Index (`/design-reference/competitors/`)

Organised by screen and component:
* `design-reference/competitors/README.md` — Library overview & source list
* `design-reference/competitors/navigation-and-discovery.md` — Root tabs, Home discovery, Search, and unified Library patterns
* `design-reference/competitors/detail-and-source-picker.md` — Show detail, episode progress, and multi-source selection patterns
* `design-reference/competitors/video-player-and-playback.md` — Media3/MPV resilience, subtitles, auto-hide controls, Cast, and PiP
* `design-reference/competitors/settings-permissions-and-empty-states.md` — Runtime permissions, local-first offline states, and extension settings
