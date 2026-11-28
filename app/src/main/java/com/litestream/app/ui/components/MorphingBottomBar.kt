package com.litestream.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cast
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.FastForward
import androidx.compose.material.icons.outlined.FastRewind
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.litestream.app.model.ScreenRoute
import com.litestream.app.ui.theme.LiteStreamMotion
import com.litestream.app.ui.theme.LocalLiteStreamColors

/**
 * Exact zero-sum 324dp geometry specification for the 3 permanent root capsules:
 * leftW + leftGap + centerW + rightGap + rightW == 324dp ALWAYS.
 */
@Immutable
data class DockSpec(
    val leftW: Float,
    val leftGap: Float,
    val centerW: Float,
    val rightGap: Float,
    val rightW: Float,
    val leftIconMorph: Float, // 0f = Back Arrow (←), 1f = Close Cross (×)
    val tabPos: Float,        // 0f = Home, 1f = Library
    val opTabs: Float,
    val opTitle: Float,
    val opSearch: Float,
    val opPlayer: Float,
    val rightCast: Float,
    val rightCc: Float,
    val rightMode: RightCapsuleMode,
    val cinema: Boolean
)

enum class RightCapsuleMode { SEARCH, MORE, GEAR, NONE }

fun dockSpecFor(route: ScreenRoute): DockSpec = when (route) {
    ScreenRoute.Home -> DockSpec(
        leftW = 0f, leftGap = 0f, centerW = 263f, rightGap = 9f, rightW = 52f,
        leftIconMorph = 0f, tabPos = 0f, opTabs = 1f, opTitle = 0f, opSearch = 0f, opPlayer = 0f,
        rightCast = 0f, rightCc = 0f, rightMode = RightCapsuleMode.SEARCH, cinema = false
    )
    ScreenRoute.Library -> DockSpec(
        leftW = 0f, leftGap = 0f, centerW = 263f, rightGap = 9f, rightW = 52f,
        leftIconMorph = 0f, tabPos = 1f, opTabs = 1f, opTitle = 0f, opSearch = 0f, opPlayer = 0f,
        rightCast = 0f, rightCc = 0f, rightMode = RightCapsuleMode.SEARCH, cinema = false
    )
    ScreenRoute.Search -> DockSpec(
        leftW = 52f, leftGap = 9f, centerW = 263f, rightGap = 0f, rightW = 0f,
        leftIconMorph = 1f, tabPos = 0f, opTabs = 0f, opTitle = 0f, opSearch = 1f, opPlayer = 0f,
        rightCast = 0f, rightCc = 0f, rightMode = RightCapsuleMode.NONE, cinema = false
    )
    is ScreenRoute.Player -> DockSpec(
        leftW = 52f, leftGap = 7f, centerW = 138f, rightGap = 7f, rightW = 120f,
        leftIconMorph = 0f, tabPos = 0f, opTabs = 0f, opTitle = 0f, opSearch = 0f, opPlayer = 1f,
        rightCast = 1f, rightCc = 1f, rightMode = RightCapsuleMode.GEAR, cinema = true
    )
    is ScreenRoute.Detail,
    ScreenRoute.SettingsHub -> DockSpec(
        leftW = 52f, leftGap = 8f, centerW = 204f, rightGap = 8f, rightW = 52f,
        leftIconMorph = 0f, tabPos = 0f, opTabs = 0f, opTitle = 1f, opSearch = 0f, opPlayer = 0f,
        rightCast = 0f, rightCc = 0f, rightMode = RightCapsuleMode.MORE, cinema = false
    )
    is ScreenRoute.SettingsSub -> DockSpec(
        leftW = 52f, leftGap = 8f, centerW = 264f, rightGap = 0f, rightW = 0f,
        leftIconMorph = 0f, tabPos = 0f, opTabs = 0f, opTitle = 1f, opSearch = 0f, opPlayer = 0f,
        rightCast = 0f, rightCc = 0f, rightMode = RightCapsuleMode.NONE, cinema = false
    )
}

fun lerpDockSpec(from: DockSpec, to: DockSpec, fraction: Float): DockSpec {
    val t = fraction.coerceIn(0f, 1f)
    return DockSpec(
        leftW = lerp(from.leftW, to.leftW, t),
        leftGap = lerp(from.leftGap, to.leftGap, t),
        centerW = lerp(from.centerW, to.centerW, t),
        rightGap = lerp(from.rightGap, to.rightGap, t),
        rightW = lerp(from.rightW, to.rightW, t),
        leftIconMorph = lerp(from.leftIconMorph, to.leftIconMorph, t),
        tabPos = lerp(from.tabPos, to.tabPos, t),
        opTabs = lerp(from.opTabs, to.opTabs, t),
        opTitle = lerp(from.opTitle, to.opTitle, t),
        opSearch = lerp(from.opSearch, to.opSearch, t),
        opPlayer = lerp(from.opPlayer, to.opPlayer, t),
        rightCast = lerp(from.rightCast, to.rightCast, t),
        rightCc = lerp(from.rightCc, to.rightCc, t),
        rightMode = if (t < 0.5f) from.rightMode else to.rightMode,
        cinema = if (t < 0.5f) from.cinema else to.cinema
    )
}

/**
 * LOCKED Persistent Root-Level Zero-Sum 3-Capsule Morphing Bottom Bar.
 * Mounted ONCE at root and never unmounted except hidden via translateY/alpha in 20:9 landscape fullscreen.
 */
@Composable
fun MorphingBottomBar(
    currentRoute: ScreenRoute,
    previousRoute: ScreenRoute?,
    predictiveBackProgress: Float,
    isCompacted: Boolean,
    isHidden: Boolean,
    centerTitle: String,
    searchQuery: String,
    isPlaying: Boolean,
    onSelectTab: (ScreenRoute) -> Unit,
    onBackClick: () -> Unit,
    onSearchClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onRewindClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onForwardClick: () -> Unit,
    onCastClick: () -> Unit,
    onCcClick: () -> Unit,
    onMoreOrGearClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalLiteStreamColors.current
    val baseSpec = remember(currentRoute) { dockSpecFor(currentRoute) }
    val targetSpec = if (predictiveBackProgress > 0f && previousRoute != null) {
        lerpDockSpec(baseSpec, dockSpecFor(previousRoute), predictiveBackProgress)
    } else {
        baseSpec
    }

    // Critically-damped snappy spring (stiffness = 920f, dampingRatio = 0.95f)
    val springSpec = remember { LiteStreamMotion.dockSpring<Float>() }
    val isScrubbing = predictiveBackProgress > 0f

    val leftW by animateFloatAsState(targetSpec.leftW, if (isScrubbing) LiteStreamMotion.snappySpring() else springSpec, label = "leftW")
    val leftGap by animateFloatAsState(targetSpec.leftGap, springSpec, label = "leftGap")
    val centerW by animateFloatAsState(targetSpec.centerW, springSpec, label = "centerW")
    val rightGap by animateFloatAsState(targetSpec.rightGap, springSpec, label = "rightGap")
    val rightW by animateFloatAsState(targetSpec.rightW, springSpec, label = "rightW")
    val leftMorph by animateFloatAsState(targetSpec.leftIconMorph, springSpec, label = "leftMorph")
    val tabPos by animateFloatAsState(targetSpec.tabPos, springSpec, label = "tabPos")
    val opTabs by animateFloatAsState(targetSpec.opTabs, springSpec, label = "opTabs")
    val opTitle by animateFloatAsState(targetSpec.opTitle, springSpec, label = "opTitle")
    val opSearch by animateFloatAsState(targetSpec.opSearch, springSpec, label = "opSearch")
    val opPlayer by animateFloatAsState(targetSpec.opPlayer, springSpec, label = "opPlayer")

    // Safari-style 0.84x proportional scroll shrink on Home/Library (keeps full Home/Library text!)
    val dockScale by animateFloatAsState(
        targetValue = if (currentRoute.isRootTab && isCompacted && !isScrubbing) LiteStreamMotion.DOCK_SCROLL_COMPACT_SCALE else 1f,
        animationSpec = springSpec,
        label = "dockScale"
    )
    val dockAlpha by animateFloatAsState(if (isHidden) 0f else 1f, springSpec, label = "dockAlpha")
    val dockTranslationY by animateDpAsState(
        targetValue = if (isHidden) 96.dp else if (currentRoute.isRootTab && isCompacted) 4.dp else 0.dp,
        animationSpec = LiteStreamMotion.dockSpring(),
        label = "dockY"
    )

    val capsuleBg by animateColorAsState(
        targetValue = if (targetSpec.cinema) ext.cinemaDockBg else ext.dockPillBg,
        label = "capsuleBg"
    )
    val capsuleFg by animateColorAsState(
        targetValue = if (targetSpec.cinema) Color.White else MaterialTheme.colorScheme.onSurface,
        label = "capsuleFg"
    )
    val capsuleBorder by animateColorAsState(
        targetValue = if (targetSpec.cinema) Color.White.copy(alpha = 0.14f) else ext.dockPillBorder,
        label = "capsuleBorder"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 10.dp)
            .graphicsLayer {
                alpha = dockAlpha
                scaleX = dockScale
                scaleY = dockScale
                translationY = dockTranslationY.toPx()
            },
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .width(LiteStreamMotion.DOCK_RAIL_WIDTH_DP.dp)
                .height(52.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // 1. PERMANENT LEFT CAPSULE (Back Arrow ← morphing cleanly into Close Cross × on Search)
            if (leftW > 1f) {
                Surface(
                    modifier = Modifier
                        .width(leftW.dp)
                        .height(52.dp)
                        .alpha((leftW / 52f).coerceIn(0f, 1f)),
                    shape = CircleShape,
                    color = capsuleBg,
                    border = BorderStroke(1.dp, capsuleBorder),
                    shadowElevation = 8.dp,
                    onClick = onBackClick
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        MorphingBackToCloseIcon(
                            progress = leftMorph,
                            tint = capsuleFg,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (leftGap > 0.5f) Spacer(Modifier.width(leftGap.dp))

            // 2. PERMANENT CENTER CAPSULE (Home/Library Tabs ↔ Subpage Title ↔ Search Input ↔ Player Transport)
            Surface(
                modifier = Modifier
                    .width(centerW.dp)
                    .height(52.dp),
                shape = CircleShape,
                color = capsuleBg,
                border = BorderStroke(1.dp, capsuleBorder),
                shadowElevation = 8.dp
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Layer A: Home & Library 2-Tab Pill with sliding active indicator
                    if (opTabs > 0.02f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp)
                                .alpha(opTabs)
                        ) {
                            val halfWidth = ((centerW - 8f) / 2f).coerceAtLeast(0f)
                            Box(
                                modifier = Modifier
                                    .offset(x = (halfWidth * tabPos).dp)
                                    .width(halfWidth.dp)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                            Row(modifier = Modifier.fillMaxSize()) {
                                DockTabItem(
                                    label = "Home",
                                    selected = tabPos < 0.5f,
                                    icon = Icons.Outlined.Home,
                                    onClick = { onSelectTab(ScreenRoute.Home) },
                                    modifier = Modifier.weight(1f)
                                )
                                DockTabItem(
                                    label = "Library",
                                    selected = tabPos >= 0.5f,
                                    icon = Icons.Outlined.VideoLibrary,
                                    onClick = { onSelectTab(ScreenRoute.Library) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Layer B: Sub-screen Title Capsule (Show Detail, Settings Hub, 13 Settings Sub-pages)
                    if (opTitle > 0.02f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp)
                                .alpha(opTitle),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = centerTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = capsuleFg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Layer C: Search Input Capsule
                    if (opSearch > 0.02f) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp)
                                .alpha(opSearch),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChange,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = capsuleFg,
                                    fontWeight = FontWeight.Medium
                                ),
                                cursorBrush = SolidColor(ext.accent),
                                decorationBox = { inner ->
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Search movies, shows, sources…",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    inner()
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Layer D: Player Transport Capsule (Rewind + Shape-Morphing Play/Pause + Forward)
                    if (opPlayer > 0.02f) {
                        val playCorner by animateDpAsState(
                            targetValue = if (isPlaying) 12.dp else 20.dp,
                            animationSpec = LiteStreamMotion.dockSpring(),
                            label = "playCorner"
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp)
                                .alpha(opPlayer),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onRewindClick),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.FastRewind, contentDescription = "Rewind 10s", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Surface(
                                modifier = Modifier.size(width = 44.dp, height = 36.dp),
                                shape = RoundedCornerShape(playCorner),
                                color = Color(0xFF7B93F5),
                                onClick = onPlayPauseClick
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                        contentDescription = if (isPlaying) "Pause" else "Play",
                                        tint = Color(0xFF0E1325),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onForwardClick),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.FastForward, contentDescription = "Forward 10s", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            if (rightGap > 0.5f) Spacer(Modifier.width(rightGap.dp))

            // 3. PERMANENT RIGHT CAPSULE (Search Circle ↔ Overflow ⋮ ↔ Player [Cast · CC · ⚙])
            if (rightW > 1f) {
                Surface(
                    modifier = Modifier
                        .width(rightW.dp)
                        .height(52.dp)
                        .alpha((rightW / 52f).coerceIn(0f, 1f)),
                    shape = CircleShape,
                    color = capsuleBg,
                    border = BorderStroke(1.dp, capsuleBorder),
                    shadowElevation = 8.dp
                ) {
                    if (targetSpec.rightMode == RightCapsuleMode.GEAR && rightW > 90f) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onCastClick),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Cast, contentDescription = "Cast", tint = Color.White, modifier = Modifier.size(17.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onCcClick),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.ClosedCaption, contentDescription = "Audio & Subtitles", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onMoreOrGearClick),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Settings, contentDescription = "Player settings", tint = Color.White, modifier = Modifier.size(17.dp))
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable {
                                    if (targetSpec.rightMode == RightCapsuleMode.SEARCH) onSearchClick()
                                    else onMoreOrGearClick()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (targetSpec.rightMode == RightCapsuleMode.SEARCH) Icons.Outlined.Search else Icons.Outlined.MoreVert,
                                contentDescription = if (targetSpec.rightMode == RightCapsuleMode.SEARCH) "Search" else "More options",
                                tint = capsuleFg,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DockTabItem(
    label: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "tabFg"
    )
    Row(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
        Text(
            text = label,
            color = fg,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

/**
 * True vector stroke morphing between Back Arrow (← at progress=0f) and Close Cross (× at progress=1f).
 */
@Composable
private fun MorphingBackToCloseIcon(
    progress: Float,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 2.2.dp.toPx()
        val p = progress.coerceIn(0f, 1f)

        // Top chevron arm -> Diagonal 1 of ×
        drawLine(
            color = tint,
            start = Offset(lerp(w * 0.48f, w * 0.22f, p), lerp(h * 0.20f, h * 0.22f, p)),
            end = Offset(lerp(w * 0.18f, w * 0.78f, p), lerp(h * 0.50f, h * 0.78f, p)),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        // Bottom chevron arm -> Diagonal 2 of ×
        drawLine(
            color = tint,
            start = Offset(lerp(w * 0.48f, w * 0.22f, p), lerp(h * 0.80f, h * 0.78f, p)),
            end = Offset(lerp(w * 0.18f, w * 0.78f, p), lerp(h * 0.50f, h * 0.22f, p)),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        // Center shaft fades & shrinks cleanly into center point
        val shaftAlpha = (1f - p * 1.4f).coerceIn(0f, 1f)
        if (shaftAlpha > 0.01f) {
            drawLine(
                color = tint.copy(alpha = shaftAlpha),
                start = Offset(lerp(w * 0.22f, w * 0.50f, p), h * 0.50f),
                end = Offset(lerp(w * 0.82f, w * 0.50f, p), h * 0.50f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}
