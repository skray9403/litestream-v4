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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.litestream.app.model.ContextMenuRequest
import com.litestream.app.model.LiteStreamCatalog
import com.litestream.app.model.MediaItem
import com.litestream.app.ui.theme.LiteStreamTokens
import com.litestream.app.ui.theme.LocalLiteStreamColors
import kotlin.math.roundToInt

private enum class ElevatedSubmenu { DOWNLOAD, CAST }

/**
 * Stage 11 Slice 5 — SplitContextMenuOverlay (frozen DESIGN_SPEC.md §2.8):
 * - Single-pass deterministic Popup Layout (zero 2-frame jump)
 * - >=48dp minimum row heights for 200% font scaling (UX-03, UX-15)
 * - Dynamic Layer 2 submenu anchoring via measured parent row Y (UX-15)
 * - Episode-aware header & Play label (UX-09)
 * - Direct Cast device connect (UX-10) and functional Remove with Undo (UX-09)
 */
@Composable
fun SplitContextMenuOverlay(
    request: ContextMenuRequest?,
    item: MediaItem?,
    onDismiss: () -> Unit,
    onPlay: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onDownloadQuality: (String) -> Unit,
    onCastDevice: (String) -> Unit,
    onRemove: () -> Unit
) {
    if (request == null || item == null) return

    val ext = LocalLiteStreamColors.current
    val density = LocalDensity.current
    var activeSub by remember(request) { mutableStateOf<ElevatedSubmenu?>(null) }
    var downloadRowY by remember(request) { mutableIntStateOf(0) }
    var castRowY by remember(request) { mutableIntStateOf(0) }

    val ep = request.episodeIndex?.let { item.episodes.getOrNull(it) }
    val headerLabel = if (ep != null) "${item.title} · ${ep.code}" else "${item.title} · ${item.qualityBadge}"
    val playLabel = if (ep != null) "Play ${ep.code}" else "Play now"

    val parentAlpha by animateFloatAsState(if (activeSub != null) 0.38f else 1f, tween(160), label = "parentAlpha")
    val parentScale by animateFloatAsState(if (activeSub != null) 0.98f else 1f, tween(160), label = "parentScale")

    Popup(
        onDismissRequest = { if (activeSub != null) activeSub = null else onDismiss() },
        properties = PopupProperties(focusable = true, clippingEnabled = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.08f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { if (activeSub != null) activeSub = null else onDismiss() }
                )
        ) {
            val edgePadPx = with(density) { 12.dp.roundToPx() }
            val dockGuardPx = with(density) { 104.dp.roundToPx() }
            val gapPx = with(density) { 6.dp.roundToPx() }
            val topGuardPx = with(density) { 44.dp.roundToPx() }

            Layout(
                content = {
                    Box(modifier = Modifier.width(LiteStreamTokens.MenuWidth)) {
                        // Layer 1: Primary Menu Card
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
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(
                                    text = headerLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                                MenuActionRow(Icons.Outlined.PlayArrow, playLabel, null) { onPlay(); onDismiss() }
                                MenuActionRow(
                                    Icons.Outlined.BookmarkBorder,
                                    if (item.inWatchlist) "Saved" else "Watchlist",
                                    if (item.inWatchlist) "✓" else "+"
                                ) { onToggleWatchlist(); onDismiss() }
                                MenuActionRow(
                                    icon = Icons.Outlined.Download,
                                    label = "Download",
                                    trailing = "›",
                                    modifier = Modifier.onGloballyPositioned { downloadRowY = it.positionInParent().y.roundToInt() }
                                ) { activeSub = ElevatedSubmenu.DOWNLOAD }
                                MenuActionRow(
                                    icon = Icons.Outlined.Cast,
                                    label = "Cast to TV",
                                    trailing = "›",
                                    modifier = Modifier.onGloballyPositioned { castRowY = it.positionInParent().y.roundToInt() }
                                ) { activeSub = ElevatedSubmenu.CAST }
                                MenuActionRow(
                                    icon = Icons.Outlined.DeleteOutline,
                                    label = "Remove",
                                    trailing = null,
                                    tint = MaterialTheme.colorScheme.error
                                ) { onRemove(); onDismiss() }
                            }
                        }

                        // Layer 2: Elevated Submenu Card dynamically anchored over clicked parent row (UX-15)
                        val anchorOffsetY = if (activeSub == ElevatedSubmenu.CAST) castRowY else downloadRowY
                        AnimatedVisibility(
                            visible = activeSub != null,
                            enter = fadeIn(tween(140)) + scaleIn(initialScale = 0.95f, animationSpec = tween(170)),
                            exit = fadeOut(tween(110)) + scaleOut(targetScale = 0.95f, animationSpec = tween(110)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset { IntOffset(0, anchorOffsetY) }
                        ) {
                            Surface(
                                shape = RoundedCornerShape(LiteStreamTokens.MenuCorner),
                                color = ext.menuCardBg,
                                border = BorderStroke(1.dp, ext.outlineSubtle),
                                shadowElevation = 18.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    when (activeSub) {
                                        ElevatedSubmenu.DOWNLOAD -> {
                                            MenuActionRow(Icons.Outlined.Download, "Download", "⌄") { activeSub = null }
                                            HorizontalDivider(color = ext.outlineSubtle, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                            SubmenuActionRow("4K HDR10+", item.downloadSize) { onDownloadQuality("4K HDR"); onDismiss() }
                                            SubmenuActionRow("1080p BluRay", "1.4 GB") { onDownloadQuality("1080p"); onDismiss() }
                                            SubmenuActionRow("720p Compact", "680 MB") { onDownloadQuality("720p"); onDismiss() }
                                        }
                                        ElevatedSubmenu.CAST -> {
                                            MenuActionRow(Icons.Outlined.Cast, "Cast to TV", "⌄") { activeSub = null }
                                            HorizontalDivider(color = ext.outlineSubtle, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                            LiteStreamCatalog.castDevices.forEach { dev ->
                                                SubmenuActionRow(dev.name, "›") { onCastDevice(dev.id); onDismiss() }
                                            }
                                        }
                                        null -> Unit
                                    }
                                }
                            }
                        }
                    }
                }
            ) { measurables, constraints ->
                val placeable = measurables.first().measure(constraints.copy(minWidth = 0, minHeight = 0))
                val maxW = constraints.maxWidth
                val maxH = constraints.maxHeight

                val rawX = (request.anchorBoundsInRoot.right - placeable.width).roundToInt()
                val x = rawX.coerceIn(edgePadPx, (maxW - placeable.width - edgePadPx).coerceAtLeast(edgePadPx))

                val belowY = (request.anchorBoundsInRoot.bottom + gapPx).roundToInt()
                val y = if (belowY + placeable.height > maxH - dockGuardPx) {
                    (request.anchorBoundsInRoot.top - placeable.height - gapPx).roundToInt().coerceAtLeast(topGuardPx)
                } else {
                    belowY.coerceAtLeast(topGuardPx)
                }

                layout(maxW, maxH) {
                    placeable.placeRelative(x, y)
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
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = LiteStreamTokens.MinTouchTarget)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            Text(text = label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = tint, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (trailing != null) {
            Text(text = trailing, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SubmenuActionRow(label: String, meta: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = LiteStreamTokens.MinTouchTarget)
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        Text(text = meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
