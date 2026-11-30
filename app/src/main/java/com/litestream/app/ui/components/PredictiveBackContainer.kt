package com.litestream.app.ui.components

import androidx.activity.BackEventCompat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.litestream.app.model.ScreenRoute
import com.litestream.app.ui.theme.LiteStreamMotion
import com.litestream.app.ui.theme.LocalLiteStreamReducedMotion
import kotlinx.coroutines.CancellationException

/**
 * Frozen Stage 10 Predictive Back Container:
 * - Separates overlay/fullscreen dismissal (BackHandler) from route pops (PredictiveBackHandler) (UX-12).
 * - Honors OS reduced-motion (ANIMATOR_DURATION_SCALE == 0).
 */
@Composable
fun PredictiveBackContainer(
    currentRoute: ScreenRoute,
    previousRoute: ScreenRoute?,
    canPopRoute: Boolean,
    hasActiveOverlayOrFullscreen: Boolean,
    playerOriginBounds: Rect?,
    onBackProgressChange: (Float) -> Unit,
    onDismissOverlayOrFullscreen: () -> Unit,
    onCommitRouteBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (ScreenRoute) -> Unit
) {
    var backProgress by remember { mutableFloatStateOf(0f) }
    var swipeEdge by remember { mutableIntStateOf(BackEventCompat.EDGE_LEFT) }
    val density = LocalDensity.current
    val reducedMotion = LocalLiteStreamReducedMotion.current

    // Priority 1: Dismiss overlay, sheet, drawer, or exit fullscreen without shrinking the screen (UX-12)
    BackHandler(enabled = hasActiveOverlayOrFullscreen) {
        onDismissOverlayOrFullscreen()
    }

    // Priority 2: 1:1 Predictive Back strictly for route pops
    PredictiveBackHandler(enabled = canPopRoute && !hasActiveOverlayOrFullscreen) { progressFlow ->
        try {
            progressFlow.collect { backEvent ->
                swipeEdge = backEvent.swipeEdge
                backProgress = if (reducedMotion) 0f else backEvent.progress
                onBackProgressChange(backProgress)
            }
            backProgress = 0f
            onBackProgressChange(0f)
            onCommitRouteBack()
        } catch (_: CancellationException) {
            backProgress = 0f
            onBackProgressChange(0f)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (!reducedMotion && backProgress > 0.001f && previousRoute != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val underScale = lerp(0.96f, 1f, backProgress)
                        scaleX = underScale
                        scaleY = underScale
                        alpha = lerp(0.75f, 1f, backProgress)
                    }
            ) {
                content(previousRoute)
            }
        }

        val cornerDp = if (reducedMotion) 0.dp else lerp(0f, LiteStreamMotion.BACK_MAX_CORNER_DP, backProgress).dp
        val outScale = if (reducedMotion) 1f else lerp(1f, LiteStreamMotion.BACK_MIN_SCALE, backProgress)
        val shiftSign = if (swipeEdge == BackEventCompat.EDGE_LEFT) 1f else -1f
        val shiftPx = if (reducedMotion) 0f else with(density) { (22.dp * backProgress).toPx() * shiftSign }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = outScale
                    scaleY = outScale
                    translationX = shiftPx
                }
                .clip(RoundedCornerShape(cornerDp))
        ) {
            AnimatedContent(
                targetState = currentRoute,
                transitionSpec = {
                    buildForwardTransition(
                        from = initialState,
                        to = targetState,
                        densityPx = with(density) { LiteStreamMotion.SHARED_AXIS_SLIDE_DP.dp.toPx().toInt() },
                        hasOrigin = playerOriginBounds != null,
                        reducedMotion = reducedMotion
                    )
                },
                label = "LiteStreamScreenTransition"
            ) { route ->
                content(route)
            }
        }
    }
}

private fun buildForwardTransition(
    from: ScreenRoute,
    to: ScreenRoute,
    densityPx: Int,
    hasOrigin: Boolean,
    reducedMotion: Boolean
): ContentTransform {
    if (reducedMotion) {
        return fadeIn(tween(80)) togetherWith fadeOut(tween(80))
    }

    if (from.isRootTab && to.isRootTab) {
        return fadeIn(tween(150)) togetherWith fadeOut(tween(120))
    }

    if (to is ScreenRoute.Player) {
        val enter = scaleIn(
            initialScale = if (hasOrigin) 0.86f else 0.92f,
            animationSpec = tween(
                durationMillis = LiteStreamMotion.CONTAINER_TRANSFORM_DURATION_MS,
                easing = LiteStreamMotion.EmphasizedDecelerate
            )
        ) + fadeIn(tween(160))
        val exit = fadeOut(tween(180))
        return enter togetherWith exit
    }

    val enter = slideInHorizontally(
        initialOffsetX = { densityPx },
        animationSpec = tween(
            durationMillis = LiteStreamMotion.SHARED_AXIS_DURATION_MS,
            easing = LiteStreamMotion.EmphasizedDecelerate
        )
    ) + fadeIn(animationSpec = tween(durationMillis = 180, delayMillis = 70))
    val exit = slideOutHorizontally(
        targetOffsetX = { -densityPx },
        animationSpec = tween(
            durationMillis = LiteStreamMotion.SHARED_AXIS_DURATION_MS,
            easing = LiteStreamMotion.EmphasizedDecelerate
        )
    ) + fadeOut(animationSpec = tween(durationMillis = 80))

    return enter togetherWith exit
}
