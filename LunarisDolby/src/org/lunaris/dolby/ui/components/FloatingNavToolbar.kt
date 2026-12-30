/*
 * Copyright (C) 2024-2025 Lunaris AOSP
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lunaris.dolby.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.lunaris.dolby.R
import org.lunaris.dolby.utils.*
import kotlin.math.roundToInt

private data class NavItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun FloatingNavToolbar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = rememberHapticFeedback()
    val scope = rememberCoroutineScope()
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val items = listOf(
        NavItem("settings", R.string.home, Icons.Filled.Home, Icons.Outlined.Home),
        NavItem("equalizer", R.string.equalizer, Icons.Filled.GraphicEq, Icons.Outlined.GraphicEq),
        NavItem("advanced", R.string.advanced, Icons.Filled.Settings, Icons.Outlined.Settings)
    )
    val selectedIndex = items.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
    val latestSelectedIndex by rememberUpdatedState(selectedIndex)
    val latestOnNavigate by rememberUpdatedState(onNavigate)
    var dragIndex by remember { mutableStateOf<Float?>(null) }
    var pendingIndex by remember { mutableStateOf<Int?>(null) }
    var lastDragStep by remember { mutableIntStateOf(selectedIndex) }
    val isDragging = dragIndex != null
    val pillTarget = dragIndex ?: pendingIndex?.toFloat() ?: selectedIndex.toFloat()
    val pillIndex by animateFloatAsState(
        targetValue = pillTarget,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "dock_pill"
    )
    val visualPillIndex = if (isRtl) (items.lastIndex - pillIndex) else pillIndex
    val visualIndex = pillIndex.roundToInt().coerceIn(0, items.lastIndex)
    val dockScale by animateFloatAsState(
        targetValue = if (isDragging) 1.015f else 1f,
        animationSpec = spring(
            dampingRatio = 0.7f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "dock_scale"
    )

    LaunchedEffect(selectedIndex) {
        if (pendingIndex == selectedIndex) {
            pendingIndex = null
        }
        lastDragStep = selectedIndex
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 26.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .graphicsLayer {
                    scaleX = dockScale
                    scaleY = dockScale
                }
                .pointerInput(items.size, isRtl) {
                    val insetPx = 6.dp.toPx()
                    val itemWidthPx = (size.width - insetPx * 2) / items.size
                    fun indexAt(x: Float): Float {
                        val visual = ((x - insetPx) / itemWidthPx - 0.5f)
                            .coerceIn(0f, items.lastIndex.toFloat())
                        return if (isRtl) items.lastIndex - visual else visual
                    }
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            val index = indexAt(offset.x)
                            dragIndex = index
                            lastDragStep = index.roundToInt()
                        },
                        onDragEnd = {
                            val target = (dragIndex ?: latestSelectedIndex.toFloat())
                                .roundToInt()
                                .coerceIn(0, items.lastIndex)
                            dragIndex = null
                            pendingIndex = target
                            if (target != latestSelectedIndex) {
                                scope.launch {
                                    haptic.performHaptic(
                                        HapticFeedbackHelper.HapticIntensity.TICK
                                    )
                                }
                                latestOnNavigate(items[target].route)
                            }
                        },
                        onDragCancel = {
                            dragIndex = null
                        }
                    ) { change, _ ->
                        change.consume()
                        val index = indexAt(change.position.x)
                        dragIndex = index
                        val step = index.roundToInt()
                        if (step != lastDragStep) {
                            lastDragStep = step
                            scope.launch {
                                haptic.performHaptic(
                                    HapticFeedbackHelper.HapticIntensity.TEXTURE_TICK
                                )
                            }
                        }
                    }
                },
            shape = RoundedCornerShape(34.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shadowElevation = if (isDragging) 14.dp else 8.dp
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val itemWidth = (maxWidth - 12.dp) / items.size
                val pillInset by animateFloatAsState(
                    targetValue = if (isDragging) 3f else 6f,
                    animationSpec = spring(
                        dampingRatio = 0.7f,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "dock_pill_inset"
                )
                Surface(
                    modifier = Modifier
                        .offset(x = 6.dp + itemWidth * visualPillIndex)
                        .padding(vertical = pillInset.dp)
                        .width(itemWidth)
                        .fillMaxHeight(),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {}
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEachIndexed { index, item ->
                        NavToolbarItem(
                            item = item,
                            selected = index == visualIndex,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                if (index != latestSelectedIndex) {
                                    pendingIndex = index
                                    scope.launch {
                                        haptic.performHaptic(
                                            HapticFeedbackHelper.HapticIntensity.TICK
                                        )
                                    }
                                    latestOnNavigate(item.route)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavToolbarItem(
    item: NavItem,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "dock_item_color"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = spring(
            dampingRatio = 0.55f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "dock_icon_scale"
    )
    Box(
        modifier = modifier
            .fillMaxHeight()
            .squishable(scaleDown = 0.96f)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            Icon(
                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                contentDescription = stringResource(item.labelRes),
                tint = contentColor,
                modifier = Modifier
                    .size(21.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = stringResource(item.labelRes),
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
