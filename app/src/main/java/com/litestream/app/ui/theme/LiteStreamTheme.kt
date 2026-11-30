package com.litestream.app.ui.theme

import android.os.Build
import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.litestream.app.model.ThemeMode

/**
 * Motion & dock constants (CR-001/CR-002: responsive max width 380dp, zero proportional scaling).
 */
object LiteStreamMotion {
    const val DOCK_MAX_WIDTH_DP = 380f
    const val DOCK_HEIGHT_DP = 56f
    const val DOCK_SPRING_STIFFNESS = 920f
    const val DOCK_SPRING_DAMPING_RATIO = 0.95f

    const val BACK_COMMIT_THRESHOLD = 0.36f
    const val BACK_MIN_SCALE = 0.89f
    const val BACK_MAX_CORNER_DP = 28f

    const val SHARED_AXIS_DURATION_MS = 260
    const val SHARED_AXIS_SLIDE_DP = 30f
    const val CONTAINER_TRANSFORM_DURATION_MS = 310

    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
    val StandardSpatial = CubicBezierEasing(0.2f, 0.92f, 0.24f, 1.06f)

    fun <T> dockSpring(visibilityThreshold: T? = null): SpringSpec<T> = spring(
        dampingRatio = DOCK_SPRING_DAMPING_RATIO,
        stiffness = DOCK_SPRING_STIFFNESS,
        visibilityThreshold = visibilityThreshold
    )

    fun <T> snappySpring(): SpringSpec<T> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
    )
}

/**
 * Material 3 Expressive spacing, shape hierarchy, and 48dp accessibility touch-target tokens.
 */
object LiteStreamTokens {
    val MinTouchTarget = 48.dp
    val GroupOuterCorner = 20.dp
    val GroupInnerCorner = 4.dp
    val GroupRowGap = 2.dp

    val HeroCorner = 24.dp
    val MediaCardCorner = 16.dp
    val PosterCorner = 14.dp
    val MenuWidth = 228.dp
    val MenuCorner = 20.dp

    val HeroCtaHeight = 48.dp
    val ChipHeight = 40.dp
    val DetailButtonHeight = 48.dp

    fun groupedRowShape(index: Int, count: Int): RoundedCornerShape {
        return when {
            count <= 1 -> RoundedCornerShape(GroupOuterCorner)
            index == 0 -> RoundedCornerShape(
                topStart = GroupOuterCorner,
                topEnd = GroupOuterCorner,
                bottomStart = GroupInnerCorner,
                bottomEnd = GroupInnerCorner
            )
            index == count - 1 -> RoundedCornerShape(
                topStart = GroupInnerCorner,
                topEnd = GroupInnerCorner,
                bottomStart = GroupOuterCorner,
                bottomEnd = GroupOuterCorner
            )
            else -> RoundedCornerShape(GroupInnerCorner)
        }
    }
}

/**
 * Extended theme tokens complementing MaterialTheme.colorScheme tonal surfaces.
 * - cinemaAccent (#FF3B5C) is strictly confined to active playback progress, scrubbers & live playback indicators.
 */
@Immutable
data class LiteStreamExtendedColors(
    val cinemaDockBg: Color,
    val cinemaAccent: Color,
    val heroFadeTarget: Color
)

private val LightExtendedColors = LiteStreamExtendedColors(
    cinemaDockBg = Color(0xFF1A1C23),
    cinemaAccent = Color(0xFFFF3B5C),
    heroFadeTarget = Color(0xFFF6F3EE)
)

private val DarkExtendedColors = LiteStreamExtendedColors(
    cinemaDockBg = Color(0xFF171A21),
    cinemaAccent = Color(0xFFFF3B5C),
    heroFadeTarget = Color(0xFF101218)
)

val LocalLiteStreamColors = staticCompositionLocalOf { LightExtendedColors }
val LocalLiteStreamReducedMotion = staticCompositionLocalOf { false }

/**
 * Material 3 Expressive tonal surface ladder (Light): warm neutral stone surfaces with clear
 * tonal separation between background, surfaceContainerLow, surfaceContainer, and surfaceContainerHigh.
 */
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF2847B8),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE3FF),
    onPrimaryContainer = Color(0xFF0A1D5E),
    secondary = Color(0xFF4F5D78),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCE3F6),
    onSecondaryContainer = Color(0xFF141F35),
    tertiary = Color(0xFF6B538C),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFEDDCFF),
    onTertiaryContainer = Color(0xFF25143D),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    background = Color(0xFFF6F3EE),
    onBackground = Color(0xFF17191F),
    surface = Color(0xFFF6F3EE),
    onSurface = Color(0xFF17191F),
    surfaceVariant = Color(0xFFE7E3DC),
    onSurfaceVariant = Color(0xFF4B505E),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0ECE6),
    surfaceContainer = Color(0xFFEAE5DE),
    surfaceContainerHigh = Color(0xFFE3DDD5),
    surfaceContainerHighest = Color(0xFFDBD4CB),
    outline = Color(0xFF797E8C),
    outlineVariant = Color(0xFFC9C4BC)
)

/**
 * Material 3 Expressive tonal surface ladder (Dark): deep ink canvas with crisp tonal elevation steps
 * so hierarchy comes from surface tone rather than 1dp white outlines.
 */
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFB5C4FF),
    onPrimary = Color(0xFF0E2268),
    primaryContainer = Color(0xFF223678),
    onPrimaryContainer = Color(0xFFDCE3FF),
    secondary = Color(0xFFBFC8DC),
    onSecondary = Color(0xFF263044),
    secondaryContainer = Color(0xFF293246),
    onSecondaryContainer = Color(0xFFDCE3F6),
    tertiary = Color(0xFFD7BAFB),
    onTertiary = Color(0xFF3B255A),
    tertiaryContainer = Color(0xFF523B72),
    onTertiaryContainer = Color(0xFFEDDCFF),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    background = Color(0xFF101218),
    onBackground = Color(0xFFECEDF3),
    surface = Color(0xFF101218),
    onSurface = Color(0xFFECEDF3),
    surfaceVariant = Color(0xFF232732),
    onSurfaceVariant = Color(0xFFA7AEC0),
    surfaceContainerLowest = Color(0xFF0B0D12),
    surfaceContainerLow = Color(0xFF161921),
    surfaceContainer = Color(0xFF1C202A),
    surfaceContainerHigh = Color(0xFF242936),
    surfaceContainerHighest = Color(0xFF2D3342),
    outline = Color(0xFF788094),
    outlineVariant = Color(0xFF343A4A)
)

/**
 * Material 3 Expressive typography hierarchy:
 * - Distinct contrast between Hero/Screen titles (displaySmall/headlineMedium), Section headings (titleLarge/titleMedium),
 *   Media titles (titleSmall), Interactive labels (labelLarge/labelMedium), and Supporting metadata (bodyMedium/bodySmall).
 * - LabelSmall >= 12sp; generous line heights for 200% font-scale resilience.
 */
private val LiteStreamTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.1).sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    )
)

@Composable
fun LiteStreamTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val context = LocalContext.current
    val reducedMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }

    val scheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val extended = if (darkTheme) {
        DarkExtendedColors.copy(heroFadeTarget = scheme.surface)
    } else {
        LightExtendedColors.copy(heroFadeTarget = scheme.surface)
    }

    CompositionLocalProvider(
        LocalLiteStreamColors provides extended,
        LocalLiteStreamReducedMotion provides reducedMotion
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = LiteStreamTypography,
            content = content
        )
    }
}
