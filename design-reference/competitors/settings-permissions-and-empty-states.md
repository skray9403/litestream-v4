# Reference Patterns — Settings, Permissions & Empty States

* **Honest Runtime Permissions:** Findroid requests runtime permissions during setup and exposes real permission management in Settings ([Findroid Releases](https://github.com/jarnedemeulemeester/findroid/releases)). Directly addresses `UX-08` (hardcoded `"Allowed"` badges) and `PRD` §7.
* **Graceful Empty-Source State:** Nekomo remains usable in tracker-only mode with episode progress when no sources are installed ([Nekomo](https://github.com/Nekomo-App/neko-source)). Directly addresses `UX-07` (blank screens on empty filters/libraries/sources).
* **Lightweight Material 3 Surfaces Over Heavy Blur:** Stremio Mobile explicitly provides a lower-cost Classic Material style alongside optional translucent glass ([Stremio Mobile](https://github.com/stremio-native/stremio-android)), validating LiteStream's crisp opaque/tonal M3 surfaces for low-end and mid-range frame budgets (`PRD` §7, Stage 14).
