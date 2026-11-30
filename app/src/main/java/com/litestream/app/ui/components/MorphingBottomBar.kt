package com.litestream.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.Close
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.litestream.app.R
import com.litestream.app.model.ScreenRoute
import com.litestream.app.ui.theme.LiteStreamMotion
import com.litestream.app.ui.theme.LiteStreamTokens
import com.litestream.app.ui.theme.LocalLiteStreamColors

/**
 * CR-002: Explicit sealed DockMode strictly derived from the navigation back stack's currentRoute.
 * Never maintains an independent navigation state.
 */
@Immutable
sealed interface DockMode {
    data class RootNav(val activeTab: ScreenRoute) : DockMode
    data object Search : DockMode
    data object DetailToolbar : DockMode
    data object PlayerTransport : DockMode
    data object SettingsToolbar : DockMode

    val isCinema: Boolean get() = this is PlayerTransport
    val hasBackCapsule: Boolean get() = this !is RootNav
}

fun dockModeFor(route: ScreenRoute): DockMode = when (route) {
    ScreenRoute.Home -> DockMode.RootNav(ScreenRoute.Home)
    ScreenRoute.Library -> DockMode.RootNav(ScreenRoute.Library)
    ScreenRoute.Search -> DockMode.Search
    is ScreenRoute.Detail -> DockMode.DetailToolbar
    is ScreenRoute.Player -> DockMode.PlayerTransport
    ScreenRoute.SettingsHub,
    is ScreenRoute.SettingsSub -> DockMode.SettingsToolbar
}

/**
 * Material 3 Expressive MorphingBottomBar (Compact 320–599dp only):
 * - ZERO explicit 1dp outer border, zero artificial white keyline, zero glassmorphism.
 * - Uses solid Material 3 tonal surfaces (surfaceContainerHigh) with restrained tonalElevation (3dp) & shadowElevation (2dp).
 * - Uses widthIn(max = 380.dp).fillMaxWidth() (never Modifier.scale()); >=48dp real hitboxes everywhere.
 * - RootNav: exactly 3 destinations (Home, Library, Search) + contextual Settings capsule (zero duplicate Search).
 * - DetailToolbar: Back + Content Title + Watchlist toggle + Overflow.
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
    isDetailInWatchlist: Boolean,
    onSelectTab: (ScreenRoute) -> Unit,
    onBackClick: () -> Unit,
    onOpenSettings: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onRewindClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onForwardClick: () -> Unit,
    onToggleDetailWatchlist: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalLiteStreamColors.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val fontScale = LocalDensity.current.fontScale
    val isNarrowOrLargeFont = screenWidthDp < 360 || fontScale >= 1.5f
    val interGap = if (isNarrowOrLargeFont) 6.dp else 8.dp
    val showTabLabels = !isNarrowOrLargeFont
    val dockH = LiteStreamMotion.DOCK_HEIGHT_DP.dp
    val searchFocusRequester = remember { FocusRequester() }

    val activeMode = remember(currentRoute) { dockModeFor(currentRoute) }
    val targetMode = remember(currentRoute, previousRoute, predictiveBackProgress) {
        if (predictiveBackProgress >= 0.5f && previousRoute != null) dockModeFor(previousRoute)
        else activeMode
    }

    LaunchedEffect(activeMode) {
        if (activeMode is DockMode.Search) {
            runCatching { searchFocusRequester.requestFocus() }
        }
    }

    val springSpec = remember { LiteStreamMotion.dockSpring<Float>() }
    val dockAlpha by animateFloatAsState(if (isHidden) 0f else 1f, springSpec, label = "dockAlpha")
    val dockTranslationY by animateDpAsState(
        targetValue = if (isHidden) 96.dp else if (activeMode is DockMode.RootNav && isCompacted) 4.dp else 0.dp,
        animationSpec = LiteStreamMotion.dockSpring(),
        label = "dockY"
    )
    val leftMorph by animateFloatAsState(
        targetValue = if (targetMode is DockMode.Search) 1f else 0f,
        animationSpec = springSpec,
        label = "leftMorph"
    )

    val capsuleBg by animateColorAsState(
        targetValue = if (targetMode.isCinema) ext.cinemaDockBg else MaterialTheme.colorScheme.surfaceContainerHighest,
        label = "capsuleBg"
    )
    val capsuleFg by animateColorAsState(
        targetValue = if (targetMode.isCinema) Color.White else MaterialTheme.colorScheme.onSurface,
        label = "capsuleFg"
    )

    val backCd = if (targetMode is DockMode.Search) {
        stringResource(R.string.cd_close_search)
    } else {
        stringResource(R.string.cd_navigate_back)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .graphicsLayer {
                alpha = dockAlpha
                translationY = dockTranslationY.toPx()
            },
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = LiteStreamMotion.DOCK_MAX_WIDTH_DP.dp)
                .fillMaxWidth()
                .height(dockH),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(interGap, Alignment.CenterHorizontally)
        ) {
            // Left Back / Close Capsule (no border, pure M3 tonal surface)
            if (targetMode.hasBackCapsule) {
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minWidth = LiteStreamTokens.MinTouchTarget, minHeight = LiteStreamTokens.MinTouchTarget)
                        .size(dockH)
                        .semantics {
                            contentDescription = backCd
                            role = Role.Button
                        },
                    shape = CircleShape,
                    color = capsuleBg,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    onClick = onBackClick
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        MorphingBackToCloseIcon(progress = leftMorph, tint = capsuleFg, modifier = Modifier.size(22.dp))
                    }
                }
            }

            // Center Primary Navigation / Contextual Surface (no border, pure M3 tonal surface)
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minWidth = 144.dp, minHeight = LiteStreamTokens.MinTouchTarget)
                    .height(dockH),
                shape = CircleShape,
                color = if (targetMode is DockMode.Search) MaterialTheme.colorScheme.surfaceContainerHighest else capsuleBg,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                when (targetMode) {
                    is DockMode.RootNav -> {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            DockTabItem(
                                label = stringResource(R.string.nav_home),
                                showLabel = showTabLabels,
                                selected = targetMode.activeTab is ScreenRoute.Home,
                                icon = Icons.Outlined.Home,
                                onClick = { onSelectTab(ScreenRoute.Home) },
                                modifier = Modifier.weight(1f)
                            )
                            DockTabItem(
                                label = stringResource(R.string.nav_library),
                                showLabel = showTabLabels,
                                selected = targetMode.activeTab is ScreenRoute.Library,
                                icon = Icons.Outlined.VideoLibrary,
                                onClick = { onSelectTab(ScreenRoute.Library) },
                                modifier = Modifier.weight(1f)
                            )
                            DockTabItem(
                                label = stringResource(R.string.nav_search),
                                showLabel = showTabLabels,
                                selected = false,
                                icon = Icons.Outlined.Search,
                                onClick = { onSelectTab(ScreenRoute.Search) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    DockMode.Search -> {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 16.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChange,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                decorationBox = { inner ->
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = stringResource(R.string.search_placeholder),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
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
                                        .size(LiteStreamTokens.MinTouchTarget)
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

                    DockMode.DetailToolbar -> {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 18.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = centerTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = capsuleFg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .size(LiteStreamTokens.MinTouchTarget)
                                    .clip(CircleShape)
                                    .clickable(onClick = onToggleDetailWatchlist),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isDetailInWatchlist) Icons.Outlined.BookmarkAdded else Icons.Outlined.BookmarkAdd,
                                    contentDescription = stringResource(if (isDetailInWatchlist) R.string.cd_watchlist_saved else R.string.cd_watchlist_add),
                                    tint = if (isDetailInWatchlist) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    DockMode.SettingsToolbar -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = centerTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = capsuleFg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    DockMode.PlayerTransport -> {
                        val playCorner by animateDpAsState(if (isPlaying) 14.dp else 22.dp, LiteStreamMotion.dockSpring(), label = "playCorner")
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = if (isNarrowOrLargeFont) 4.dp else 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(LiteStreamTokens.MinTouchTarget)
                                    .clip(CircleShape)
                                    .clickable(onClick = onRewindClick),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.FastRewind, contentDescription = stringResource(R.string.cd_rewind_10), tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                            Surface(
                                modifier = Modifier.size(width = 60.dp, height = LiteStreamTokens.MinTouchTarget - 4.dp),
                                shape = RoundedCornerShape(playCorner),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                onClick = onPlayPauseClick
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                        contentDescription = stringResource(if (isPlaying) R.string.cd_pause else R.string.cd_play),
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(LiteStreamTokens.MinTouchTarget)
                                    .clip(CircleShape)
                                    .clickable(onClick = onForwardClick),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.FastForward, contentDescription = stringResource(R.string.cd_forward_10), tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                        }
                    }
                }
            }

            // Right Contextual Capsule (Settings on RootNav, Overflow on DetailToolbar; no border)
            when (targetMode) {
                is DockMode.RootNav -> {
                    Surface(
                        modifier = Modifier
                            .defaultMinSize(minWidth = LiteStreamTokens.MinTouchTarget, minHeight = LiteStreamTokens.MinTouchTarget)
                            .size(dockH),
                        shape = CircleShape,
                        color = capsuleBg,
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                        onClick = onOpenSettings
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = stringResource(R.string.cd_profile_settings),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                DockMode.DetailToolbar -> {
                    Surface(
                        modifier = Modifier
                            .defaultMinSize(minWidth = LiteStreamTokens.MinTouchTarget, minHeight = LiteStreamTokens.MinTouchTarget)
                            .size(dockH),
                        shape = CircleShape,
                        color = capsuleBg,
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                        onClick = onMoreClick
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.MoreVert,
                                contentDescription = stringResource(R.string.cd_more_options),
                                tint = capsuleFg,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                DockMode.Search,
                DockMode.PlayerTransport,
                DockMode.SettingsToolbar -> Unit
            }
        }
    }
}

@Composable
private fun DockTabItem(
    label: String,
    showLabel: Boolean,
    selected: Boolean,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        label = "tabBg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "tabFg"
    )
    Row(
        modifier = modifier
            .defaultMinSize(minWidth = LiteStreamTokens.MinTouchTarget, minHeight = LiteStreamTokens.MinTouchTarget)
            .fillMaxHeight()
            .clip(CircleShape)
            .background(bg)
            .semantics {
                role = Role.Tab
                this.selected = selected
                contentDescription = label
            }
            .clickable(onClick = onClick)
            .padding(horizontal = if (showLabel) 8.dp else 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
        if (showLabel) {
            Text(
                text = label,
                color = fg,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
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
