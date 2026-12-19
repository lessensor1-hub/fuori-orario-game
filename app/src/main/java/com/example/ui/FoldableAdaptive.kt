package com.example.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Rect
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker

enum class WidthClass {
    COMPACT,  // < 600.dp (phones, foldable cover screens, narrow split-screen)
    MEDIUM,   // 600..839.dp (unfolded foldables, small tablets)
    EXPANDED  // >= 840.dp (large unfoldables in landscape, tablets, ChromeOS)
}

enum class FoldPosture {
    FLAT,
    TABLETOP, // Horizontal half-opened or separating hinge (Flip / Fold tabletop)
    BOOK      // Vertical half-opened or separating hinge (Fold book mode)
}

data class FoldableUiState(
    val widthClass: WidthClass = WidthClass.COMPACT,
    val posture: FoldPosture = FoldPosture.FLAT,
    val isCompactHeight: Boolean = false,
    val isNarrowCover: Boolean = false,
    val hingeBoundsWindowPx: Rect? = null,
    val isHingeSeparating: Boolean = false
) {
    val isWideScreen: Boolean
        get() = widthClass != WidthClass.COMPACT || posture == FoldPosture.BOOK

    val useNavigationRail: Boolean
        get() = widthClass != WidthClass.COMPACT && posture != FoldPosture.TABLETOP

    val shopGridColumns: Int
        get() = when {
            widthClass == WidthClass.EXPANDED -> 3
            widthClass == WidthClass.MEDIUM || posture == FoldPosture.BOOK -> 2
            else -> 1
        }
}

private tailrec fun Context?.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
}

/**
 * Observes Jetpack WindowManager [FoldingFeature] alongside container constraints
 * so every foldable form factor (cover display, unfolded inner screen, book mode,
 * tabletop half-fold, and multi-window) adapts cleanly without relying on fixed screen metrics.
 */
@Composable
fun FoldableResponsiveContainer(
    modifier: Modifier = Modifier,
    overrideStateForTest: FoldableUiState? = null,
    content: @Composable (FoldableUiState) -> Unit
) {
    val context = LocalContext.current
    var foldingFeature by remember { mutableStateOf<FoldingFeature?>(null) }

    if (overrideStateForTest == null) {
        val activity = remember(context) { context.findHostActivity() }
        LaunchedEffect(activity) {
            if (activity != null) {
                runCatching {
                    WindowInfoTracker.getOrCreate(activity)
                        .windowLayoutInfo(activity)
                        .collect { layoutInfo ->
                            foldingFeature = layoutInfo.displayFeatures
                                .filterIsInstance<FoldingFeature>()
                                .firstOrNull()
                        }
                }
            }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val state = if (overrideStateForTest != null) {
            overrideStateForTest
        } else {
            val widthClass = when {
                maxWidth >= 840.dp -> WidthClass.EXPANDED
                maxWidth >= 600.dp -> WidthClass.MEDIUM
                else -> WidthClass.COMPACT
            }
            val ff = foldingFeature
            val posture = when {
                ff != null &&
                    ff.orientation == FoldingFeature.Orientation.HORIZONTAL &&
                    (ff.state == FoldingFeature.State.HALF_OPENED || ff.isSeparating) -> FoldPosture.TABLETOP
                ff != null &&
                    ff.orientation == FoldingFeature.Orientation.VERTICAL &&
                    (ff.state == FoldingFeature.State.HALF_OPENED || ff.isSeparating) -> FoldPosture.BOOK
                else -> FoldPosture.FLAT
            }
            FoldableUiState(
                widthClass = widthClass,
                posture = posture,
                isCompactHeight = maxHeight < 520.dp,
                isNarrowCover = maxWidth < 360.dp,
                hingeBoundsWindowPx = ff?.bounds,
                isHingeSeparating = ff?.isSeparating == true
            )
        }
        content(state)
    }
}

/**
 * Splits content cleanly above and below a physical horizontal hinge in Tabletop posture,
 * converting window hinge coordinates to local coordinates via [windowToLocal].
 */
@Composable
fun TabletopSplitLayout(
    foldState: FoldableUiState,
    modifier: Modifier = Modifier,
    topPane: @Composable () -> Unit,
    bottomPane: @Composable () -> Unit
) {
    val density = LocalDensity.current
    var localHingeTopPx by remember { mutableStateOf<Float?>(null) }
    var localHingeBottomPx by remember { mutableStateOf<Float?>(null) }
    var containerHeightPx by remember { mutableStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                containerHeightPx = coords.size.height.toFloat()
                val hinge = foldState.hingeBoundsWindowPx
                if (hinge != null && hinge.height() >= 0) {
                    val topLocal = coords.windowToLocal(Offset(0f, hinge.top.toFloat())).y
                    val bottomLocal = coords.windowToLocal(Offset(0f, hinge.bottom.toFloat())).y
                    if (topLocal > 80f && bottomLocal < containerHeightPx - 80f) {
                        localHingeTopPx = topLocal
                        localHingeBottomPx = bottomLocal
                    } else {
                        localHingeTopPx = null
                        localHingeBottomPx = null
                    }
                } else {
                    localHingeTopPx = null
                    localHingeBottomPx = null
                }
            }
    ) {
        val hTop = localHingeTopPx
        val hBottom = localHingeBottomPx
        if (hTop != null && hBottom != null && containerHeightPx > 0f) {
            val topDp: Dp = with(density) { hTop.toDp() }
            val gapDp: Dp = with(density) { (hBottom - hTop).coerceAtLeast(8f).toDp() }
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(topDp)
                ) {
                    topPane()
                }
                Spacer(modifier = Modifier.height(gapDp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    bottomPane()
                }
            }
        } else {
            // Clean 52/48 tabletop fallback when hinge rect is zero-height or simulated
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.54f)
                ) {
                    topPane()
                }
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.46f)
                ) {
                    bottomPane()
                }
            }
        }
    }
}

/**
 * Splits two panes side-by-side cleanly around a vertical hinge in Book / Unfolded mode,
 * keeping interactive controls away from the center fold crease.
 */
@Composable
fun BookSplitLayout(
    foldState: FoldableUiState,
    modifier: Modifier = Modifier,
    leftWeight: Float = 0.46f,
    leftPane: @Composable () -> Unit,
    rightPane: @Composable () -> Unit
) {
    val density = LocalDensity.current
    var localHingeLeftPx by remember { mutableStateOf<Float?>(null) }
    var localHingeRightPx by remember { mutableStateOf<Float?>(null) }
    var containerWidthPx by remember { mutableStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                containerWidthPx = coords.size.width.toFloat()
                val hinge = foldState.hingeBoundsWindowPx
                if (foldState.posture == FoldPosture.BOOK && hinge != null) {
                    val leftLocal = coords.windowToLocal(Offset(hinge.left.toFloat(), 0f)).x
                    val rightLocal = coords.windowToLocal(Offset(hinge.right.toFloat(), 0f)).x
                    if (leftLocal > 120f && rightLocal < containerWidthPx - 120f) {
                        localHingeLeftPx = leftLocal
                        localHingeRightPx = rightLocal
                    } else {
                        localHingeLeftPx = null
                        localHingeRightPx = null
                    }
                } else {
                    localHingeLeftPx = null
                    localHingeRightPx = null
                }
            }
    ) {
        val hLeft = localHingeLeftPx
        val hRight = localHingeRightPx
        if (hLeft != null && hRight != null && containerWidthPx > 0f) {
            val leftDp = with(density) { hLeft.toDp() }
            val gapDp = with(density) { (hRight - hLeft).coerceAtLeast(16f).toDp() }
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .width(leftDp)
                        .fillMaxHeight()
                ) {
                    leftPane()
                }
                Spacer(modifier = Modifier.width(gapDp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    rightPane()
                }
            }
        } else {
            val centerGap = if (foldState.posture == FoldPosture.BOOK) 24.dp else 16.dp
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(leftWeight)
                        .fillMaxHeight()
                ) {
                    leftPane()
                }
                Spacer(modifier = Modifier.width(centerGap))
                Box(
                    modifier = Modifier
                        .weight(1f - leftWeight)
                        .fillMaxHeight()
                ) {
                    rightPane()
                }
            }
        }
    }
}
