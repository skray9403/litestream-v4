#!/data/data/com.termux/files/usr/bin/bash
set -e

# LiteStream Pure Jetpack Compose (Nov 2026 BOM 2026.11.01) — On-Device Termux Pixel 8a ARM64 Build Script
export JAVA_HOME="${JAVA_HOME:-$PREFIX/lib/jvm/java-21-openjdk}"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/android-sdk}"

if [ ! -f "local.properties" ]; then
  echo "sdk.dir=$ANDROID_HOME" > local.properties
fi

echo "==> Building LiteStream debug APK with native ARM64 aapt2..."
gradle assembleDebug \
  -Pandroid.aapt2FromMavenOverride="$PREFIX/bin/aapt2" \
  --no-daemon

APK_SRC="app/build/outputs/apk/debug/app-debug.apk"
APK_DST="$HOME/storage/downloads/LiteStream-v4-debug.apk"
if [ -f "$APK_SRC" ]; then
  mkdir -p "$HOME/storage/downloads"
  cp "$APK_SRC" "$APK_DST"
  echo "==> APK copied to $APK_DST"
fi
