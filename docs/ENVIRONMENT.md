# Stage 0 — Environment Check (`ENVIRONMENT.md`)

**Project:** LiteStream (`skray9403/litestream-v4`)  
**Repository:** `https://github.com/skray9403/litestream-v4`  
**Branch / Commit Checked:** `redesign/main` from tag `baseline-pre-redesign` (`f5cfdbd`, 2026-11-29)  
**Audit Environment:** Cloud Linux sandbox (`/working_dir/.../litestream-v4`)

---

## 1. Toolchain, SDK & Dependency Versions

| Item | Version / Value | Evidence | Status |
| --- | --- | --- | --- |
| Sandbox JDK | `OpenJDK 17.0.21` (`build 17.0.21+9-1-deb12u1-Debian`) | `java -version` output | AVAILABLE |
| Target / CI JDK | `Temurin JDK 21` (CI) / `java-21-openjdk` (Termux) | `.github/workflows/android-build.yml:17-20`, `termux-build.sh:5` | MANUAL / CI |
| Gradle Wrapper (`gradlew`) | Not present in repository | `ls -la gradlew` -> `No such file or directory`; `gradle/wrapper/gradle-wrapper.properties` missing | UNAVAILABLE |
| System Gradle (Sandbox) | Not installed | `which gradle` -> exit non-zero (`no system gradle`) | UNAVAILABLE |
| CI Gradle Version | `9.6.0` | `.github/workflows/android-build.yml:22-25` | AVAILABLE (CI) |
| Android Gradle Plugin (AGP) | `9.2.1` (built-in Kotlin, no `kotlin-android` plugin) | `build.gradle.kts:2`, commit `c5b7c8f` | RECORDED |
| Kotlin Compose Compiler Plugin | `2.3.21` | `build.gradle.kts:3` | RECORDED |
| Compose BOM | `androidx.compose:compose-bom:2026.11.01` (Compose `1.13.0`) | `app/build.gradle.kts:51` | RECORDED |
| Media3 | `1.11.1` (`exoplayer`, `exoplayer-hls`, `ui-compose`, `ui-compose-material3`) | `app/build.gradle.kts:68-72` | RECORDED |
| Coil 3 | `3.1.0` (`coil-compose`, `coil-network-okhttp`) | `app/build.gradle.kts:75-76` | RECORDED |
| AndroidX Core / Lifecycle / Activity | `core-ktx:1.18.0`, `lifecycle-runtime-ktx:2.11.0`, `lifecycle-viewmodel-compose:2.11.0`, `activity-compose:1.13.0` | `app/build.gradle.kts:56-59` | RECORDED |
| `compileSdk` | `37` (`minorApiLevel = 1`, i.e., `37.1`) | `app/build.gradle.kts:8-12` | RECORDED |
| `minSdk` | `28` (Android 9) | `app/build.gradle.kts:16` | RECORDED |
| `targetSdk` | `37` | `app/build.gradle.kts:17` | RECORDED |
| `applicationId` / `namespace` | `com.litestream.app` (`versionCode = 1`, `versionName = "1.0.0"`) | `app/build.gradle.kts:7,15,18-19` | RECORDED |
| Version Catalog (`libs.versions.toml`) | Not present (dependencies hardcoded in `app/build.gradle.kts`) | `cat gradle/libs.versions.toml` -> `No such file or directory` | UNAVAILABLE |

---

## 2. Android SDK, `adb`, Devices & Emulators

| Item | Evidence | Status |
| --- | --- | --- |
| Android SDK (`ANDROID_HOME`) | `env \| grep -iE "ANDROID\|SDK"` empty; `$HOME/Android` and `/usr/lib/android-sdk` do not exist | UNAVAILABLE |
| `adb` | `which adb` -> not found (`no adb`) | UNAVAILABLE |
| Connected physical devices | None attached in cloud sandbox | UNAVAILABLE |
| Available emulators | None available in cloud sandbox | UNAVAILABLE |

---

## 3. Build & Test Verification

| Check | Evidence | Status |
| --- | --- | --- |
| Local `./gradlew assembleDebug` | Cannot run in sandbox (`gradlew`, system `gradle`, and Android SDK are unavailable) | UNAVAILABLE |
| CI Debug Build (`gradle :app:assembleDebug --no-daemon`) | GitHub Actions run `#46230176937` on HEAD `f5cfdbd` (`https://github.com/skray9403/litestream-v4/actions/runs/46230176937`): `status: completed`, `conclusion: success` | AVAILABLE (CI PASS) |
| Release Variant (`assembleRelease`) | Defined in `app/build.gradle.kts:26-33` (`isMinifyEnabled = true`), NOT executed in CI, and references missing `app/proguard-rules.pro` | NOT RUN / MANUAL |
| Benchmark Variant / Modules | No `benchmark` buildType or `:benchmark` / `:macrobenchmark` module exists (`settings.gradle.kts:23` includes `:app` only) | UNAVAILABLE |
| Existing Unit Tests (`app/src/test`) | Directory does not exist (`find app -type f` shows 0 test files; no JUnit dependency in `app/build.gradle.kts`) | 0 TESTS (NOT RUN) |
| Existing Instrumented Tests (`app/src/androidTest`) | Directory does not exist (0 test files; only `androidTestImplementation(composeBom)` on `app/build.gradle.kts:53`) | 0 TESTS (NOT RUN) |

---

## 4. Design & Profiling Tooling Matrix

| Tool / Capability | Owner | Status | Notes |
| --- | --- | --- | --- |
| Git (`2.39.5`) & static codebase analysis | Agent (Sandbox) | AVAILABLE | Verified via `git --version` |
| Docs, Markdown specs, HTML wireframes/prototypes | Agent (Sandbox) | AVAILABLE | Can generate self-contained HTML prototypes & docs |
| Figma (MCP / API / file editing) | N/A | UNAVAILABLE | No Figma integration available in this environment |
| Gradle builds & unit/screenshot tests (Paparazzi/Roborazzi) | CI / Human (Termux) | MANUAL / CI | GitHub Actions (`ubuntu-latest`, JDK 21, Gradle 9.6.0) or Termux (`termux-build.sh`) |
| Physical device installation, `adb`, screenshots, Macrobenchmark, Baseline Profiles | Human (Pixel 8a / Termux) | MANUAL | Requires physical Android device + `adb` |
| TalkBack, Accessibility Scanner, font-scale & RTL manual passes | Human | MANUAL | Requires running app on device |
| Android Studio Profiler GUI, Layout Inspector, Perfetto UI, Play Console | Human | MANUAL | GUI tools not runnable from headless sandbox |
