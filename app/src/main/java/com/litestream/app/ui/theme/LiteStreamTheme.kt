package com.litestream.app.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Locked motion constants matching LiteTune v4.0 & Pixel 8a (412x915dp) 1st-party Google app scale.
 */
object LiteStreamMotion {
    // Zero-sum rail sized for real 412dp Pixel 8a width (24dp side margins = 364dp rail)
    const val DOCK_RAIL_WIDTH_DP = 364f
    const val DOCK_HEIGHT_DP = 58f
    const val DOCK_SPRING_STIFFNESS = 920f
    const val DOCK_SPRING_DAMPING_RATIO = 0.95f
    const val DOCK_SCROLL_COMPACT_SCALE = 0.84f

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
 * True 1st-party Google Pixel Android 16 & Google Messages sizing tokens (calibrated for 412dp width).
 */
object LiteStreamTokens {
    val GroupOuterCorner = 24.dp
    val GroupInnerCorner = 4.dp
    val GroupRowGap = 2.dp

    val MenuWidth = 228.dp
    val MenuCorner = 22.dp

    val HeroCtaHeight = 42.dp
    val ChipHeight = 34.dp
    val ConnectedSegmentHeight = 38.dp
    val DetailSplitButtonHeight = 42.dp
    val SettingIconBadgeSize = 40.dp
    val SwitchWidth = 50.dp
    val SwitchHeight = 30.dp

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

@Immutable
data class LiteStreamExtendedColors(
    val settingsCanvas: Color,
    val settingsRowSurface: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val outlineSubtle: Color,
    val accent: Color,
    val accentSoft: Color,
    val dockPillBg: Color,
    val dockPillBorder: Color,
    val cinemaDockBg: Color,
    val menuCardBg: Color,
    val menuHighlight: Color,
    val heroFadeTarget: Color
)

private val LightExtendedColors = LiteStreamExtendedColors(
    settingsCanvas = Color(0xFFF3F0EB),
    settingsRowSurface = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFEAE6DF),
    surfaceContainerHighest = Color(0xFFDFDAD1),
    outlineSubtle = Color(0x1212141A),
    accent = Color(0xFF3154D1),
    accentSoft = Color(0x1F3154D1),
    dockPillBg = Color(0xF7FFFFFF),
    dockPillBorder = Color(0x1712141A),
    cinemaDockBg = Color(0xEE161922),
    menuCardBg = Color(0xFFFFFFFF),
    menuHighlight = Color(0xFFEAEFF9),
    heroFadeTarget = Color(0xFFF3F0EB)
)

private val DarkExtendedColors = LiteStreamExtendedColors(
    settingsCanvas = Color(0xFF0A0C10),
    settingsRowSurface = Color(0xFF171A22),
    surfaceContainer = Color(0xFF171A22),
    surfaceContainerHigh = Color(0xFF1F232E),
    surfaceContainerHighest = Color(0xFF292E3C),
    outlineSubtle = Color(0x14FFFFFF),
    accent = Color(0xFF8AA8FF),
    accentSoft = Color(0x298AA8FF),
    dockPillBg = Color(0xF21C202A),
    dockPillBorder = Color(0x24FFFFFF),
    cinemaDockBg = Color(0xF212151D),
    menuCardBg = Color(0xFF1E212B),
    menuHighlight = Color(0x388AA8FF),
    heroFadeTarget = Color(0xFF0E1015)
)

val LocalLiteStreamColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF14171F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDDE5FF),
    onPrimaryContainer = Color(0xFF152B69),
    secondary = Color(0xFF3154D1),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFF3F0EB),
    onBackground = Color(0xFF14161C),
    surface = Color(0xFFF3F0EB),
    onSurface = Color(0xFF14161C),
    surfaceVariant = Color(0xFFFFFFFF),
    onSurfaceVariant = Color(0xFF5A6070),
    outline = Color(0x2112141A)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFF2F4FA),
    onPrimary = Color(0xFF0E1015),
    primaryContainer = Color(0xFF24335E),
    onPrimaryContainer = Color(0xFFD8E2FF),
    secondary = Color(0xFF8AA8FF),
    onSecondary = Color(0xFF0E1015),
    background = Color(0xFF0E1015),
    onBackground = Color(0xFFF2F4FA),
    surface = Color(0xFF0E1015),
    onSurface = Color(0xFFF2F4FA),
    surfaceVariant = Color(0xFF171A22),
    onSurfaceVariant = Color(0xFF9AA2B4),
    outline = Color(0x24FFFFFF)
)

// True 1st-party Google Pixel Android 16 typography scale
private val LiteStreamTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.4).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 21.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.5.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.5.sp
    )
)

@Composable
fun LiteStreamTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val extended = if (darkTheme) DarkExtendedColors else LightExtendedColors
    val scheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalLiteStreamColors provides extended) {
        MaterialTheme(
            colorScheme = scheme,
            typography = LiteStreamTypography,
            content = content
        )
    }
}
