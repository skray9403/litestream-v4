package com.litestream.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Cast
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.litestream.app.model.ContextMenuRequest
import com.litestream.app.model.LiteStreamCatalog
import com.litestream.app.model.MediaItem
import com.litestream.app.ui.theme.LiteStreamTokens
import com.litestream.app.ui.theme.LocalLiteStreamColors
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class ElevatedSubmenu { DOWNLOAD, CAST }

/**
 * 2-Layer Elevated Floating Context Menu (matching LiteTune v4.0 & morphing-dock-predictive-back skill):
 * - Anchors tightly to the exact `⋮` trigger rect or long-press coordinates (auto-flips above bottom dock).
 * - Tapping a submenu parent (`Download ›` / `Cast to TV ›`) dims the parent card underneath (alpha = 0.42f)
 *   and elevates a secondary floating card directly over that row with rotated `v` collapsible header.
 * - Supports sideways flick-to-dismiss.
 */
@Composable
fun SplitContextMenuOverlay(
    request: ContextMenuRequest?,
    item: MediaItem?,
    onDismiss: () -> Unit,
    onPlay: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onDownloadQuality: (String) -> Unit,
    onCast: () -> Unit
) {
    if (request == null || item == null) return

    val ext = LocalLiteStreamColors.current
    val density = LocalDensity.current
    val config = LocalConfiguration.current
    val screenWpx = with(density) { config.screenWidthDp.dp.toPx() }
    val screenHpx = with(density) { config.screenHeightDp.dp.toPx() }
    val dockGuardPx = with(density) { 96.dp.toPx() }
    val edgePadPx = with(density) { 10.dp.toPx() }
    val gapPx = with(density) { 4.dp.toPx() }

    var menuSize by remember(request) {
        mutableStateOf(IntSize(with(density) { 196.dp.roundToPx() }, with(density) { 196.dp.roundToPx() }))
    }
    var activeSub by remember(request) { mutableStateOf<ElevatedSubmenu?>(null) }
    var flickOffsetX by remember(request) { mutableFloatStateOf(0f) }

    val parentAlpha by animateFloatAsState(if (activeSub != null) 0.42f else 1f, tween(180), label = "parentAlpha")
    val parentScale by animateFloatAsState(if (activeSub != null) 0.985f else 1f, tween(180), label = "parentScale")

    val rawLeft = request.anchorBoundsInRoot.right - menuSize.width
    val clampedLeft = rawLeft
        .coerceAtLeast(edgePadPx)
        .coerceAtMost((screenWpx - menuSize.width - edgePadPx).coerceAtLeast(edgePadPx))

    val belowTop = request.anchorBoundsInRoot.bottom + gapPx
    val finalTop = if (belowTop + menuSize.height > screenHpx - dockGuardPx) {
        (request.anchorBoundsInRoot.top - menuSize.height - gapPx).coerceAtLeast(with(density) { 40.dp.toPx() })
    } else {
        belowTop
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { if (activeSub != null) activeSub = null else onDismiss() }
            )
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset((clampedLeft + flickOffsetX).roundToInt(), finalTop.roundToInt()) }
                .width(LiteStreamTokens.MenuWidth)
                .onSizeChanged { menuSize = it }
                .pointerInput(request, activeSub) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (activeSub == null && abs(flickOffsetX) > 64f) onDismiss() else flickOffsetX = 0f
                        },
                        onDragCancel = { flickOffsetX = 0f },
                        onHorizontalDrag = { _, dragAmount ->
                            if (activeSub == null) flickOffsetX += dragAmount
                        }
                    )
                }
        ) {
            // Layer 1: Primary Floating Menu Card (stays visible & dimmed when submenu opens)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = parentAlpha
                        scaleX = parentScale
                        scaleY = parentScale
                    },
                shape = RoundedCornerShape(LiteStreamTokens.MenuCorner),
                color = ext.menuCardBg,
                border = BorderStroke(1.dp, ext.outlineSubtle),
                shadowElevation = 12.dp
            ) {
                Column(
                    modifier = Modifier.padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = "${item.title} · ${item.qualityBadge}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                    MenuActionRow(Icons.Outlined.PlayArrow, "Play now", null) { onPlay(); onDismiss() }
                    MenuActionRow(
                        Icons.Outlined.BookmarkBorder,
                        if (item.inWatchlist) "Saved in Watchlist" else "Add to Watchlist",
                        if (item.inWatchlist) "✓" else "+"
                    ) { onToggleWatchlist(); onDismiss() }
                    MenuActionRow(Icons.Outlined.Download, "Download", "›") { activeSub = ElevatedSubmenu.DOWNLOAD }
                    MenuActionRow(Icons.Outlined.Cast, "Cast to TV", "›") { activeSub = ElevatedSubmenu.CAST }
                    MenuActionRow(
                        icon = Icons.Outlined.DeleteOutline,
                        label = "Remove",
                        trailing = null,
                        tint = Color(0xFFDC2626)
                    ) { onDismiss() }
                }
            }

            // Layer 2: Elevated Submenu Card popping directly over the clicked row
            val subTopOffset = if (activeSub == ElevatedSubmenu.CAST) 108.dp else 72.dp
            AnimatedVisibility(
                visible = activeSub != null,
                enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.94f, animationSpec = tween(180)),
                exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.95f, animationSpec = tween(120)),
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = subTopOffset)
            ) {
                Surface(
                    shape = RoundedCornerShape(LiteStreamTokens.MenuCorner),
                    color = ext.menuCardBg,
                    border = BorderStroke(1.dp, ext.outlineSubtle),
                    shadowElevation = 18.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        when (activeSub) {
                            ElevatedSubmenu.DOWNLOAD -> {
                                MenuActionRow(
                                    icon = Icons.Outlined.Download,
                                    label = "Download",
                                    trailing = "⌄",
                                    onClick = { activeSub = null }
                                )
                                HorizontalDivider(color = ext.outlineSubtle, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                SubmenuActionRow("4K HDR10+", item.downloadSize) { onDownloadQuality("4K HDR"); onDismiss() }
                                SubmenuActionRow("1080p BluRay", "1.4 GB") { onDownloadQuality("1080p"); onDismiss() }
                                SubmenuActionRow("720p Compact", "680 MB") { onDownloadQuality("720p"); onDismiss() }
                            }
                            ElevatedSubmenu.CAST -> {
                                MenuActionRow(
                                    icon = Icons.Outlined.Cast,
                                    label = "Cast to TV",
                                    trailing = "⌄",
                                    onClick = { activeSub = null }
                                )
                                HorizontalDivider(color = ext.outlineSubtle, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                LiteStreamCatalog.castDevices.forEach { dev ->
                                    SubmenuActionRow(dev.name, "›") { onCast(); onDismiss() }
                                }
                            }
                            null -> Unit
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuActionRow(
    icon: ImageVector,
    label: String,
    trailing: String?,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
            Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = tint, maxLines = 1)
        }
        if (trailing != null) {
            Text(text = trailing, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SubmenuActionRow(label: String, meta: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
        Text(text = meta, fontSize = 10.5.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
