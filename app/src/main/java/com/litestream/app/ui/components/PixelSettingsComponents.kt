package com.litestream.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.litestream.app.ui.theme.LiteStreamMotion
import com.litestream.app.ui.theme.LiteStreamTokens
import com.litestream.app.ui.theme.LocalLiteStreamColors

/**
 * Pixel Android 16 grouped section header.
 */
@Composable
fun PixelSectionLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = LocalLiteStreamColors.current.accent,
        modifier = modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp)
    )
}

/**
 * Pixel Android 16 grouped pill-row container:
 * White/dark individual pill rows separated by crisp 2dp gaps,
 * 18dp outer corners on first/last items, 4dp inner corners.
 */
@Composable
fun PixelGroupedColumn(
    modifier: Modifier = Modifier,
    itemCount: Int,
    itemContent: @Composable (index: Int, shape: RoundedCornerShape) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(LiteStreamTokens.GroupRowGap)
    ) {
        for (i in 0 until itemCount) {
            itemContent(i, LiteStreamTokens.groupedRowShape(i, itemCount))
        }
    }
}

/**
 * Native Pixel Android 16 Settings row with 30dp pastel circular icon badge,
 * compact 13.5sp title, 11.5sp subtitle, optional status pill, and chevron.
 */
@Composable
fun PixelSettingNavRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconTint: Color = LocalLiteStreamColors.current.accent,
    iconBg: Color = LocalLiteStreamColors.current.accentSoft,
    badgeText: String? = null,
    shape: RoundedCornerShape,
    onClick: () -> Unit
) {
    val ext = LocalLiteStreamColors.current
    Surface(
        shape = shape,
        color = ext.settingsRowSurface,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(LiteStreamTokens.SettingIconBadgeSize)
                        .clip(CircleShape)
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (badgeText != null) {
                Surface(
                    shape = CircleShape,
                    color = ext.surfaceContainerHigh
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

/**
 * Compact Pixel Android 16 / Google Messages Switch Row (36×21dp switch).
 */
@Composable
fun PixelSwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    shape: RoundedCornerShape,
    onCheckedChange: (Boolean) -> Unit
) {
    val ext = LocalLiteStreamColors.current
    Surface(
        shape = shape,
        color = ext.settingsRowSurface,
        onClick = { onCheckedChange(!checked) },
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            CompactPixelSwitch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

/**
 * Native-scale 36×21dp Material 3 Expressive switch matching Google Messages & Pixel Settings.
 */
@Composable
fun CompactPixelSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val ext = LocalLiteStreamColors.current
    val trackColor by animateColorAsState(
        targetValue = if (checked) ext.accent else ext.surfaceContainerHighest,
        label = "switchTrack"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 16.dp else 3.dp,
        animationSpec = LiteStreamMotion.dockSpring(),
        label = "switchThumb"
    )
    val thumbSize by animateDpAsState(
        targetValue = if (checked) 15.dp else 13.dp,
        animationSpec = LiteStreamMotion.dockSpring(),
        label = "switchThumbSize"
    )

    Box(
        modifier = Modifier
            .size(width = LiteStreamTokens.SwitchWidth, height = LiteStreamTokens.SwitchHeight)
            .clip(CircleShape)
            .background(trackColor)
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(thumbSize)
                .clip(CircleShape)
                .background(if (checked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
        )
    }
}

/**
 * Compact Pixel Settings Chip Selector Row (24dp height M3 filter chips).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PixelChipGroupRow(
    title: String,
    subtitle: String? = null,
    options: List<String>,
    selected: String,
    shape: RoundedCornerShape,
    onSelect: (String) -> Unit
) {
    val ext = LocalLiteStreamColors.current
    Surface(
        shape = shape,
        color = ext.settingsRowSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                options.forEach { opt ->
                    val isSelected = opt == selected
                    CompactM3Chip(
                        label = opt,
                        selected = isSelected,
                        onClick = { onSelect(opt) }
                    )
                }
            }
        }
    }
}

/**
 * Native-scale 24dp M3 Expressive Filter Chip (morphs corner radius 8dp -> 12dp when active).
 */
@Composable
fun CompactM3Chip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalLiteStreamColors.current
    val corner by animateDpAsState(if (selected) 12.dp else 8.dp, LiteStreamMotion.dockSpring(), label = "chipCorner")
    Surface(
        modifier = modifier.height(LiteStreamTokens.ChipHeight),
        shape = RoundedCornerShape(corner),
        color = if (selected) MaterialTheme.colorScheme.primary else ext.surfaceContainer,
        border = if (selected) null else BorderStroke(1.dp, ext.outlineSubtle),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

/**
 * Compact 28dp Connected Button Group (Library: Up Next / Watchlist / Downloads; Player: Sources / Episodes).
 */
@Composable
fun ConnectedSegmentedBar(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalLiteStreamColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(LiteStreamTokens.ConnectedSegmentHeight),
        horizontalArrangement = Arrangement.spacedBy(2.5.dp)
    ) {
        options.forEachIndexed { index, label ->
            val isSelected = index == selectedIndex
            val shape = when {
                isSelected -> CircleShape
                index == 0 -> RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp, topEnd = 6.dp, bottomEnd = 6.dp)
                index == options.lastIndex -> RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 14.dp, bottomEnd = 14.dp)
                else -> RoundedCornerShape(6.dp)
            }
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(LiteStreamTokens.ConnectedSegmentHeight),
                shape = shape,
                color = if (isSelected) MaterialTheme.colorScheme.primary else ext.surfaceContainerHigh,
                onClick = { onSelect(index) }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Zero hard cutoffs: subtle top and bottom surface gradient feathers.
 */
@Composable
fun TopFeatherScrim(
    color: Color = MaterialTheme.colorScheme.surface,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .background(Brush.verticalGradient(listOf(color, color.copy(alpha = 0f))))
    )
}

@Composable
fun BottomFeatherScrim(
    color: Color = MaterialTheme.colorScheme.surface,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(84.dp)
            .background(Brush.verticalGradient(listOf(color.copy(alpha = 0f), color.copy(alpha = 0.92f), color)))
    )
}
