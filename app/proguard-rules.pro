# LiteStream R8 / ProGuard Rules (Stage 11 Foundation — fixes BASELINE.md §7 #5)

# Keep model classes used in serialization / UI state
-keep class com.litestream.app.model.** { *; }

# Keep Media3 ExoPlayer & Compose surface reflection hooks
-dontwarn androidx.media3.**
-keep class androidx.media3.ui.compose.** { *; }

# Keep Coil 3 OkHttp components
-dontwarn coil3.**
-dontwarn okhttp3.**
-dontwarn okio.**

# Strip verbose debug logs in release builds
-assumenosideeffects class android.util.Log {
    public static int d(...);
    public static int v(...);
}
