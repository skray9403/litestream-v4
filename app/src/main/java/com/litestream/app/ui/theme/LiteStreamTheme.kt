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
 * Locked motion constants matching LiteTune v4.0 & LiteStream Pixel 8a M3 Expressive prototype.
 * Critically-damped dock spring (stiffness = 920f, dampingRatio = 0.95f) settles in ~220ms with zero wobble.
 */
object LiteStreamMotion {
    const val DOCK_RAIL_WIDTH_DP = 324f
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

object LiteStreamTokens {
    val GroupOuterCorner = 20.dp
    val GroupInnerCorner = 4.dp
    val GroupRowGap = 2.dp

    val MenuWidth = 196.dp
    val MenuCorner = 20.dp

    val HeroCtaHeight = 31.dp
    val ChipHeight = 24.dp
    val ConnectedSegmentHeight = 28.dp
    val DetailSplitButtonHeight = 32.dp
    val SettingIconBadgeSize = 32.dp
    val SwitchWidth = 36.dp
    val SwitchHeight = 21.dp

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

// LiteTune v4.0 Warm Surface Hierarchy (#F3F0EB canvas + crisp #FFFFFF cards & floating pills)
private val LightExtendedColors = LiteStreamExtendedColors(
    settingsCanvas = Color(0xFFF3F0EB),
    settingsRowSurface = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFEAE6DF),
    surfaceContainerHighest = Color(0xFFDFDAD1),
    outlineSubtle = Color(0x0F12141A),
    accent = Color(0xFF3154D1),
    accentSoft = Color(0x1F3154D1),
    dockPillBg = Color(0xF5FFFFFF),
    dockPillBorder = Color(0x1712141A),
    cinemaDockBg = Color(0xEC161922),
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
    outlineSubtle = Color(0x12FFFFFF),
    accent = Color(0xFF8AA8FF),
    accentSoft = Color(0x298AA8FF),
    dockPillBg = Color(0xF01C202A),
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

private val LiteStreamTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.4).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.2).sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 18.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 17.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp,
        lineHeight = 15.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.4.sp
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
