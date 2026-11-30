package com.litestream.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FastForward
import androidx.compose.material.icons.outlined.FastRewind
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.litestream.app.R
import com.litestream.app.model.ScreenRoute
import com.litestream.app.ui.theme.LiteStreamMotion
import com.litestream.app.ui.theme.LocalLiteStreamColors

/**
 * Frozen Stage 10 zero-sum 364dp geometry:
 * leftW + leftGap + centerW + rightGap + rightW == 364dp ALWAYS.
 * - Portrait Player uses roomy 2-capsule Cinema dock (58 + 10 + 296 = 364dp) after moving
 *   Cast / Audio & CC / Settings to the portrait action pill strip (DEC-003).
 * - SettingsHub uses RightCapsuleMode.NONE (UX-06 fix).
 */
@Immutable
data class DockSpec(
    val leftW: Float,
    val leftGap: Float,
    val centerW: Float,
    val rightGap: Float,
    val rightW: Float,
    val leftIconMorph: Float,
    val tabPos: Float,
    val opTabs: Float,
    val opTitle: Float,
    val opSearch: Float,
    val opPlayer: Float,
    val rightMode: RightCapsuleMode,
    val cinema: Boolean
)

enum class RightCapsuleMode { SEARCH, MORE, NONE }

fun dockSpecFor(route: ScreenRoute): DockSpec = when (route) {
    ScreenRoute.Home -> DockSpec(
        leftW = 0f, leftGap = 0f, centerW = 296f, rightGap = 10f, rightW = 58f,
        leftIconMorph = 0f, tabPos = 0f, opTabs = 1f, opTitle = 0f, opSearch = 0f, opPlayer = 0f,
        rightMode = RightCapsuleMode.SEARCH, cinema = false
    )
    ScreenRoute.Library -> DockSpec(
        leftW = 0f, leftGap = 0f, centerW = 296f, rightGap = 10f, rightW = 58f,
        leftIconMorph = 0f, tabPos = 1f, opTabs = 1f, opTitle = 0f, opSearch = 0f, opPlayer = 0f,
        rightMode = RightCapsuleMode.SEARCH, cinema = false
    )
    ScreenRoute.Search -> DockSpec(
        leftW = 58f, leftGap = 10f, centerW = 296f, rightGap = 0f, rightW = 0f,
        leftIconMorph = 1f, tabPos = 0f, opTabs = 0f, opTitle = 0f, opSearch = 1f, opPlayer = 0f,
        rightMode = RightCapsuleMode.NONE, cinema = false
    )
    is ScreenRoute.Player -> DockSpec(
        leftW = 58f, leftGap = 10f, centerW = 296f, rightGap = 0f, rightW = 0f,
        leftIconMorph = 0f, tabPos = 0f, opTabs = 0f, opTitle = 0f, opSearch = 0f, opPlayer = 1f,
        rightMode = RightCapsuleMode.NONE, cinema = true
    )
    is ScreenRoute.Detail -> DockSpec(
        leftW = 58f, leftGap = 9f, centerW = 230f, rightGap = 9f, rightW = 58f,
        leftIconMorph = 0f, tabPos = 0f, opTabs = 0f, opTitle = 1f, opSearch = 0f, opPlayer = 0f,
        rightMode = RightCapsuleMode.MORE, cinema = false
    )
    ScreenRoute.SettingsHub,
    is ScreenRoute.SettingsSub -> DockSpec(
        leftW = 58f, leftGap = 10f, centerW = 296f, rightGap = 0f, rightW = 0f,
        leftIconMorph = 0f, tabPos = 0f, opTabs = 0f, opTitle = 1f, opSearch = 0f, opPlayer = 0f,
        rightMode = RightCapsuleMode.NONE, cinema = false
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
        rightMode = if (t < 0.5f) from.rightMode else to.rightMode,
        cinema = if (t < 0.5f) from.cinema else to.cinema
    )
}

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
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalLiteStreamColors.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp.toFloat()
    val fitScale = ((screenWidthDp - 24f) / LiteStreamMotion.DOCK_RAIL_WIDTH_DP).coerceAtMost(1f)
    val dockH = LiteStreamMotion.DOCK_HEIGHT_DP.dp
    val searchFocusRequester = remember { FocusRequester() }

    LaunchedEffect(currentRoute) {
        if (currentRoute is ScreenRoute.Search) {
            runCatching { searchFocusRequester.requestFocus() }
        }
    }

    val baseSpec = remember(currentRoute) { dockSpecFor(currentRoute) }
    val targetSpec = if (predictiveBackProgress > 0f && previousRoute != null) {
        lerpDockSpec(baseSpec, dockSpecFor(previousRoute), predictiveBackProgress)
    } else {
        baseSpec
    }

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

    val dockScale by animateFloatAsState(
        targetValue = (if (currentRoute.isRootTab && isCompacted && !isScrubbing) LiteStreamMotion.DOCK_SCROLL_COMPACT_SCALE else 1f) * fitScale,
        animationSpec = springSpec,
        label = "dockScale"
    )
    val dockAlpha by animateFloatAsState(if (isHidden) 0f else 1f, springSpec, label = "dockAlpha")
    val dockTranslationY by animateDpAsState(
        targetValue = if (isHidden) 96.dp else if (currentRoute.isRootTab && isCompacted) 4.dp else 0.dp,
        animationSpec = LiteStreamMotion.dockSpring(),
        label = "dockY"
    )

    val capsuleBg by animateColorAsState(if (targetSpec.cinema) ext.cinemaDockBg else ext.dockPillBg, label = "capsuleBg")
    val capsuleFg by animateColorAsState(if (targetSpec.cinema) Color.White else MaterialTheme.colorScheme.onSurface, label = "capsuleFg")
    val capsuleBorder by animateColorAsState(if (targetSpec.cinema) Color.White.copy(alpha = 0.14f) else ext.dockPillBorder, label = "capsuleBorder")

    val backCd = if (currentRoute is ScreenRoute.Search) {
        stringResource(R.string.cd_close_search)
    } else {
        stringResource(R.string.cd_navigate_back)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 12.dp)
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
                .height(dockH),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leftW > 1f) {
                Surface(
                    modifier = Modifier
                        .width(leftW.dp)
                        .height(dockH)
                        .graphicsLayer { alpha = (leftW / 58f).coerceIn(0f, 1f) }
                        .semantics {
                            contentDescription = backCd
                            role = Role.Button
                        },
                    shape = CircleShape,
                    color = capsuleBg,
                    border = BorderStroke(1.dp, capsuleBorder),
                    shadowElevation = 8.dp,
                    onClick = onBackClick
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        MorphingBackToCloseIcon(progress = leftMorph, tint = capsuleFg, modifier = Modifier.size(22.dp))
                    }
                }
            }

            if (leftGap > 0.5f) Spacer(Modifier.width(leftGap.dp))

            Surface(
                modifier = Modifier
                    .width(centerW.dp)
                    .height(dockH),
                shape = CircleShape,
                color = capsuleBg,
                border = BorderStroke(1.dp, capsuleBorder),
                shadowElevation = 8.dp
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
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
                                    label = stringResource(R.string.nav_home),
                                    selected = tabPos < 0.5f,
                                    icon = Icons.Outlined.Home,
                                    onClick = { onSelectTab(ScreenRoute.Home) },
                                    modifier = Modifier.weight(1f)
                                )
                                DockTabItem(
                                    label = stringResource(R.string.nav_library),
                                    selected = tabPos >= 0.5f,
                                    icon = Icons.Outlined.VideoLibrary,
                                    onClick = { onSelectTab(ScreenRoute.Library) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    if (opTitle > 0.02f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp)
                                .alpha(opTitle),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = centerTitle,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = capsuleFg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (opSearch > 0.02f) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 16.dp, end = 6.dp)
                                .alpha(opSearch),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Outlined.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChange,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = capsuleFg, fontWeight = FontWeight.Medium),
                                cursorBrush = SolidColor(ext.accent),
                                decorationBox = { inner ->
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = stringResource(R.string.search_placeholder),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    inner()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .focusRequester(searchFocusRequester)
                            )
                            if (searchQuery.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable(onClick = { onSearchQueryChange("") }),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = stringResource(R.string.cd_clear_search),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (opPlayer > 0.02f) {
                        val playCorner by animateDpAsState(if (isPlaying) 14.dp else 22.dp, LiteStreamMotion.dockSpring(), label = "playCorner")
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp)
                                .alpha(opPlayer),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onRewindClick),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.FastRewind, contentDescription = stringResource(R.string.cd_rewind_10), tint = Color.White, modifier = Modifier.size(24.dp))
                            }
                            Surface(
                                modifier = Modifier.size(width = 64.dp, height = 44.dp),
                                shape = RoundedCornerShape(playCorner),
                                color = Color(0xFF7B93F5),
                                onClick = onPlayPauseClick
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                        contentDescription = stringResource(if (isPlaying) R.string.cd_pause else R.string.cd_play),
                                        tint = Color(0xFF0E1325),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onForwardClick),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.FastForward, contentDescription = stringResource(R.string.cd_forward_10), tint = Color.White, modifier = Modifier.size(24.dp))
                            }
                        }
                    }
                }
            }

            if (rightGap > 0.5f) Spacer(Modifier.width(rightGap.dp))

            if (rightW > 1f) {
                Surface(
                    modifier = Modifier
                        .width(rightW.dp)
                        .height(dockH)
                        .graphicsLayer { alpha = (rightW / 58f).coerceIn(0f, 1f) },
                    shape = CircleShape,
                    color = capsuleBg,
                    border = BorderStroke(1.dp, capsuleBorder),
                    shadowElevation = 8.dp,
                    onClick = {
                        if (targetSpec.rightMode == RightCapsuleMode.SEARCH) onSearchClick()
                        else onMoreClick()
                    }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (targetSpec.rightMode == RightCapsuleMode.SEARCH) Icons.Outlined.Search else Icons.Outlined.MoreVert,
                            contentDescription = stringResource(if (targetSpec.rightMode == RightCapsuleMode.SEARCH) R.string.cd_search else R.string.cd_more_options),
                            tint = capsuleFg,
                            modifier = Modifier.size(22.dp)
                        )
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
            .clip(CircleShape)
            .semantics {
                role = Role.Tab
                this.selected = selected
            }
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
        Text(text = label, color = fg, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun MorphingBackToCloseIcon(progress: Float, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 2.2.dp.toPx()
        val p = progress.coerceIn(0f, 1f)
        drawLine(tint, Offset(lerp(w * 0.48f, w * 0.22f, p), lerp(h * 0.20f, h * 0.22f, p)), Offset(lerp(w * 0.18f, w * 0.78f, p), lerp(h * 0.50f, h * 0.78f, p)), stroke, StrokeCap.Round)
        drawLine(tint, Offset(lerp(w * 0.48f, w * 0.22f, p), lerp(h * 0.80f, h * 0.78f, p)), Offset(lerp(w * 0.18f, w * 0.78f, p), lerp(h * 0.50f, h * 0.22f, p)), stroke, StrokeCap.Round)
        val shaftAlpha = (1f - p * 1.4f).coerceIn(0f, 1f)
        if (shaftAlpha > 0.01f) {
            drawLine(tint.copy(alpha = shaftAlpha), Offset(lerp(w * 0.22f, w * 0.50f, p), h * 0.50f), Offset(lerp(w * 0.82f, w * 0.50f, p), h * 0.50f), stroke, StrokeCap.Round)
        }
    }
}
