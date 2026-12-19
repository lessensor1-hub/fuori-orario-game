package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cloud.PuppetAppearance
import com.example.game.BossArchetype
import com.example.game.CustomerState
import com.example.game.FurnitureProp
import com.example.game.ShiftPhase
import com.example.game.ShiftSnapshot
import com.example.game.ShopCatalog
import com.example.game.ShopThemePalette
import com.example.ui.theme.ArenaBackdropDark
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.DeepInk
import com.example.ui.theme.FredokaFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RageFlame
import com.example.ui.theme.RageOrange
import com.example.ui.theme.RetailCoral
import com.example.ui.theme.StealthMint
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private sealed interface DrawableDepthItem {
    val depth: Float

    data class FurnitureItem(val prop: FurnitureProp) : DrawableDepthItem {
        override val depth: Float get() = prop.x + prop.width * 0.5f + prop.y + prop.depth * 0.5f
    }

    data class PlayerItem(val x: Float, val y: Float) : DrawableDepthItem {
        override val depth: Float get() = x + y
    }

    data class CustomerItem(val index: Int, val x: Float, val y: Float) : DrawableDepthItem {
        override val depth: Float get() = x + y
    }

    data class ManagerItem(val x: Float, val y: Float) : DrawableDepthItem {
        override val depth: Float get() = x + y
    }
}

@Composable
fun IsometricArenaCanvas(
    snapshot: ShiftSnapshot,
    playerAppearance: PuppetAppearance,
    onDragInput: (Float, Float) -> Unit,
    onTapDestination: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = remember(snapshot.shop, snapshot.shopThemeIndex) {
        ShopCatalog.themeFor(snapshot.shop, snapshot.shopThemeIndex)
    }
    val density = LocalDensity.current
    var thumbOrigin by remember { mutableStateOf<Offset?>(null) }
    var thumbCurrent by remember { mutableStateOf<Offset?>(null) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(ArenaBackdropDark)
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        // Compute 2:1 isometric projection scale so the entire 10x10 store diorama + walls fit any aspect ratio
        val isShortPane = heightPx < widthPx * 0.78f
        val tileHalfW = min(widthPx / 20.8f, heightPx / (if (isShortPane) 13.4f else 15.2f))
        val tileHalfH = tileHalfW * 0.52f
        val originX = widthPx * 0.5f
        val originY = heightPx * 0.5f - tileHalfH * 10.0f + tileHalfH * (if (isShortPane) 1.45f else 1.2f)

        fun worldToScreen(wx: Float, wy: Float, wz: Float = 0f): Offset {
            val sx = originX + (wx - wy) * tileHalfW
            val sy = originY + (wx + wy) * tileHalfH - wz * tileHalfH * 1.9f
            return Offset(sx, sy)
        }

        fun screenToWorld(sx: Float, sy: Float): Pair<Float, Float> {
            val dx = (sx - originX) / tileHalfW
            val dy = (sy - originY) / tileHalfH
            val wx = (dx + dy) * 0.5f
            val wy = (dy - dx) * 0.5f
            return wx to wy
        }

        // Unified Simplified One-Thumb Touch Input:
        // Quick tap -> walks to tapped isometric tile; Hold & drag -> smooth 360° steering!
        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("isometric_arena_surface")
                .pointerInput(snapshot.phase, tileHalfW, originX, originY) {
                    if (snapshot.phase != ShiftPhase.PLAYING) {
                        thumbOrigin = null
                        thumbCurrent = null
                        onDragInput(0f, 0f)
                        return@pointerInput
                    }
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = true)
                        val startPos = down.position
                        thumbOrigin = startPos
                        thumbCurrent = startPos
                        var movedFar = false

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull() ?: break
                            if (!change.pressed) {
                                if (!movedFar) {
                                    val (wx, wy) = screenToWorld(startPos.x, startPos.y)
                                    onTapDestination(wx, wy)
                                }
                                thumbOrigin = null
                                thumbCurrent = null
                                onDragInput(0f, 0f)
                                break
                            }
                            val cur = change.position
                            thumbCurrent = cur
                            val sdx = cur.x - startPos.x
                            val sdy = cur.y - startPos.y
                            if (hypot(sdx, sdy) > 22f) {
                                movedFar = true
                                // Convert screen drag delta into isometric world direction!
                                val isoX = (sdx / tileHalfW) + (sdy / tileHalfH)
                                val isoY = (sdy / tileHalfH) - (sdx / tileHalfW)
                                val len = hypot(isoX, isoY).coerceAtLeast(0.001f)
                                onDragInput(isoX / len, isoY / len)
                            }
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val shakePx = snapshot.shakeIntensity * 12f
                val shakeOffset = if (shakePx > 0.2f) {
                    Offset(
                        sin(snapshot.timeRemainingSec * 45f) * shakePx,
                        cos(snapshot.timeRemainingSec * 39f) * shakePx
                    )
                } else Offset.Zero

                fun iso(wx: Float, wy: Float, wz: Float = 0f): Offset =
                    worldToScreen(wx, wy, wz) + shakeOffset

                // 1. Back Diorama Walls (Left & Right)
                drawDioramaWalls(::iso, palette)

                // 2. Checkered 10x10 Isometric Floor Tiles
                for (gx in 0 until 10) {
                    for (gy in 0 until 10) {
                        val isEven = (gx + gy) % 2 == 0
                        val tileColor = if (isEven) palette.floorA else palette.floorB
                        val path = Path().apply {
                            val p0 = iso(gx.toFloat(), gy.toFloat())
                            val p1 = iso(gx + 1f, gy.toFloat())
                            val p2 = iso(gx + 1f, gy + 1f)
                            val p3 = iso(gx.toFloat(), gy + 1f)
                            moveTo(p0.x, p0.y)
                            lineTo(p1.x, p1.y)
                            lineTo(p2.x, p2.y)
                            lineTo(p3.x, p3.y)
                            close()
                        }
                        drawPath(path, tileColor)
                        drawPath(path, DeepInk.copy(alpha = 0.05f), style = Stroke(width = 1f))
                    }
                }

                // Floor Diorama Slab Rim (gives authentic 3D tabletop thickness!)
                drawDioramaSlabRim(::iso, palette)

                // 3. Tap-to-Go Target Ripple on Floor
                if (snapshot.tapTargetX != null && snapshot.tapTargetY != null) {
                    val tPos = iso(snapshot.tapTargetX, snapshot.tapTargetY)
                    drawCircle(
                        color = palette.accent.copy(alpha = 0.26f),
                        radius = tileHalfW * 0.52f,
                        center = tPos
                    )
                    drawCircle(
                        color = palette.accent,
                        radius = tileHalfW * 0.52f,
                        center = tPos,
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                }

                // 4. Customer & Manager Isometric Vision Cones (on floor)
                for (c in snapshot.customers) {
                    if (c.state == CustomerState.EJECTED) continue
                    val coneColor = when {
                        snapshot.rageActiveSec > 0f -> Color.Transparent
                        c.state == CustomerState.CHASING -> RetailCoral.copy(alpha = 0.34f)
                        c.state == CustomerState.SUSPICIOUS -> CautionAmber.copy(alpha = 0.30f)
                        c.bossType != BossArchetype.NONE -> RageOrange.copy(alpha = 0.25f)
                        else -> CautionAmber.copy(alpha = 0.16f)
                    }
                    if (coneColor != Color.Transparent) {
                        val range = if (c.bossType != BossArchetype.NONE) 3.3f else 2.6f
                        drawVisionCone(::iso, c.x, c.y, c.facingAngleRad, range, 0.65f, coneColor)
                    }
                }
                if (snapshot.manager.active) {
                    drawVisionCone(
                        ::iso,
                        snapshot.manager.x,
                        snapshot.manager.y,
                        snapshot.manager.facingAngleRad,
                        2.5f,
                        0.55f,
                        RetailCoral.copy(alpha = 0.20f)
                    )
                }

                // 5. Quick Mini-Tasks glowing on floor
                for (task in snapshot.tasks) {
                    val pos = iso(task.x, task.y)
                    val pulse = 0.85f + 0.18f * sin(snapshot.timeRemainingSec * 7f + task.id)
                    drawCircle(
                        color = CautionAmber.copy(alpha = 0.28f),
                        radius = tileHalfW * 0.56f * pulse,
                        center = pos
                    )
                    drawCircle(
                        color = CautionAmber,
                        radius = tileHalfW * 0.28f,
                        center = pos
                    )
                    drawCircle(
                        color = PureWhite,
                        radius = tileHalfW * 0.12f,
                        center = pos
                    )
                }

                // 6. Z-Sorted 3D Furniture & 3D Puppet Characters (Painter's Algorithm!)
                val depthList = mutableListOf<DrawableDepthItem>()
                snapshot.furniture.forEach { depthList += DrawableDepthItem.FurnitureItem(it) }
                depthList += DrawableDepthItem.PlayerItem(snapshot.playerX, snapshot.playerY)
                snapshot.customers.forEachIndexed { idx, c ->
                    depthList += DrawableDepthItem.CustomerItem(idx, c.x, c.y)
                }
                if (snapshot.manager.active) {
                    depthList += DrawableDepthItem.ManagerItem(snapshot.manager.x, snapshot.manager.y)
                }
                depthList.sortBy { it.depth }

                val puppetScale = tileHalfW * 0.72f
                for (item in depthList) {
                    when (item) {
                        is DrawableDepthItem.FurnitureItem -> {
                            val isNearbyHide = snapshot.nearbyHideSpot?.id == item.prop.id
                            drawIsometricBox(
                                iso = ::iso,
                                prop = item.prop,
                                palette = palette,
                                highlightHide = isNearbyHide
                            )
                        }
                        is DrawableDepthItem.PlayerItem -> {
                            val pos = iso(item.x, item.y)
                            drawPuppet3D(
                                feetPos = pos,
                                scalePx = puppetScale,
                                appearance = playerAppearance,
                                role = PuppetRole.CLERK,
                                walkPhase = snapshot.playerWalkPhase,
                                isHidden = snapshot.isHidden,
                                isRaging = snapshot.rageActiveSec > 0f
                            )
                        }
                        is DrawableDepthItem.CustomerItem -> {
                            val c = snapshot.customers[item.index]
                            val pos = iso(c.x, c.y)
                            val symbol = when (c.state) {
                                CustomerState.CHASING -> "!"
                                CustomerState.SUSPICIOUS -> "?"
                                else -> null
                            }
                            drawPuppet3D(
                                feetPos = pos,
                                scalePx = puppetScale,
                                appearance = PuppetAppearance(
                                    skinToneIndex = c.skinToneIndex,
                                    hairStyleIndex = (c.id % 5).toInt(),
                                    hairColorIndex = c.hairColorIndex,
                                    uniformColorIndex = c.shirtColorIndex
                                ),
                                role = if (c.bossType != BossArchetype.NONE) PuppetRole.BOSS else PuppetRole.CUSTOMER,
                                walkPhase = c.walkPhase,
                                isHidden = false,
                                isRaging = false,
                                alertSymbol = symbol
                            )
                        }
                        is DrawableDepthItem.ManagerItem -> {
                            val pos = iso(item.x, item.y)
                            drawPuppet3D(
                                feetPos = pos,
                                scalePx = puppetScale * 1.06f,
                                appearance = PuppetAppearance(skinToneIndex = 1, hairStyleIndex = 4),
                                role = PuppetRole.MANAGER,
                                walkPhase = snapshot.manager.walkPhase,
                                isHidden = false,
                                isRaging = false,
                                alertSymbol = if (snapshot.isHidden && snapshot.hideDurationSec > 3.2f) "!" else null
                            )
                        }
                    }
                }

                // 7. Subtle floating joystick indicator when dragging
                val origin = thumbOrigin
                val current = thumbCurrent
                if (origin != null && current != null && hypot(current.x - origin.x, current.y - origin.y) > 22f) {
                    val maxR = 46.dp.toPx()
                    val dx = current.x - origin.x
                    val dy = current.y - origin.y
                    val d = hypot(dx, dy).coerceAtLeast(1f)
                    val clamped = if (d > maxR) Offset(origin.x + dx / d * maxR, origin.y + dy / d * maxR) else current
                    drawCircle(
                        color = PureWhite.copy(alpha = 0.16f),
                        radius = maxR,
                        center = origin
                    )
                    drawCircle(
                        color = PureWhite.copy(alpha = 0.45f),
                        radius = maxR,
                        center = origin,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawCircle(
                        color = if (snapshot.rageActiveSec > 0f) RageFlame else PureWhite.copy(alpha = 0.85f),
                        radius = 18.dp.toPx(),
                        center = clamped
                    )
                }
            }

            // Crisp floating comic speech popups above characters
            Box(modifier = Modifier.fillMaxSize()) {
                snapshot.popups.forEach { pop ->
                    val frac = (pop.lifeSec / pop.maxLifeSec).coerceIn(0f, 1f)
                    val screenPos = worldToScreen(pop.x, pop.y, 1.4f + (1f - frac) * 0.9f)
                    Surface(
                        color = when {
                            pop.isRage -> RageFlame.copy(alpha = frac)
                            pop.isPositive -> StealthMint.copy(alpha = frac)
                            else -> RetailCoral.copy(alpha = frac)
                        },
                        shape = RoundedCornerShape(50),
                        shadowElevation = 4.dp,
                        modifier = Modifier.offset {
                            val clampedX = (screenPos.x - 86f).coerceIn(12f, (widthPx - 200f).coerceAtLeast(12f))
                            val clampedY = (screenPos.y - 24f).coerceIn(72f, (heightPx - 120f).coerceAtLeast(72f))
                            IntOffset(clampedX.roundToInt(), clampedY.roundToInt())
                        }
                    ) {
                        Text(
                            text = pop.text,
                            color = PureWhite.copy(alpha = frac),
                            fontFamily = FredokaFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawDioramaWalls(
    iso: (Float, Float, Float) -> Offset,
    palette: ShopThemePalette
) {
    val wallH = 1.85f
    // Back-left wall (y = 0, x = 0..10)
    val leftWall = Path().apply {
        val b0 = iso(0f, 0f, 0f)
        val b1 = iso(10f, 0f, 0f)
        val t1 = iso(10f, 0f, wallH)
        val t0 = iso(0f, 0f, wallH)
        moveTo(b0.x, b0.y); lineTo(b1.x, b1.y); lineTo(t1.x, t1.y); lineTo(t0.x, t0.y); close()
    }
    drawPath(leftWall, palette.wallLeft)

    // Back-right wall (x = 0, y = 0..10)
    val rightWall = Path().apply {
        val b0 = iso(0f, 0f, 0f)
        val b1 = iso(0f, 10f, 0f)
        val t1 = iso(0f, 10f, wallH)
        val t0 = iso(0f, 0f, wallH)
        moveTo(b0.x, b0.y); lineTo(b1.x, b1.y); lineTo(t1.x, t1.y); lineTo(t0.x, t0.y); close()
    }
    drawPath(rightWall, palette.wallRight)

    // Decorative stripe accent along upper walls
    val stripe = Path().apply {
        val a = iso(0f, 0f, wallH * 0.72f)
        val b = iso(10f, 0f, wallH * 0.72f)
        val c = iso(10f, 0f, wallH * 0.86f)
        val d = iso(0f, 0f, wallH * 0.86f)
        moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close()
    }
    drawPath(stripe, PureWhite.copy(alpha = 0.24f))
}

private fun DrawScope.drawDioramaSlabRim(
    iso: (Float, Float, Float) -> Offset,
    palette: ShopThemePalette
) {
    val rimDepth = -0.45f
    val leftRim = Path().apply {
        val a = iso(0f, 10f, 0f)
        val b = iso(10f, 10f, 0f)
        val c = iso(10f, 10f, rimDepth)
        val d = iso(0f, 10f, rimDepth)
        moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close()
    }
    drawPath(leftRim, palette.wallRight.darken(0.35f))

    val rightRim = Path().apply {
        val a = iso(10f, 0f, 0f)
        val b = iso(10f, 10f, 0f)
        val c = iso(10f, 10f, rimDepth)
        val d = iso(10f, 0f, rimDepth)
        moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close()
    }
    drawPath(rightRim, palette.wallLeft.darken(0.45f))
}

private fun DrawScope.drawIsometricBox(
    iso: (Float, Float, Float) -> Offset,
    prop: FurnitureProp,
    palette: ShopThemePalette,
    highlightHide: Boolean
) {
    val x0 = prop.x
    val y0 = prop.y
    val x1 = prop.x + prop.width
    val y1 = prop.y + prop.depth
    val h = prop.height

    // Subtle emerald stealth aura around hiding spots
    if (prop.isHidingSpot) {
        val pad = if (highlightHide) 0.35f else 0.18f
        val hideHalo = Path().apply {
            val a = iso(x0 - pad, y0 - pad, 0.01f)
            val b = iso(x1 + pad, y0 - pad, 0.01f)
            val c = iso(x1 + pad, y1 + pad, 0.01f)
            val d = iso(x0 - pad, y1 + pad, 0.01f)
            moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close()
        }
        drawPath(
            hideHalo,
            palette.hideSpotColor.copy(alpha = if (highlightHide) 0.38f else 0.14f)
        )
        if (highlightHide) {
            drawPath(hideHalo, palette.hideSpotColor, style = Stroke(width = 2.5.dp.toPx()))
        }
    }

    val topCol = if (prop.isHidingSpot) palette.furnitureTop.lighten(0.14f) else palette.furnitureTop
    val leftCol = palette.furnitureSide
    val rightCol = palette.furnitureSide.darken(0.2f)

    // Left visible vertical face (y = y1)
    val leftFace = Path().apply {
        val a = iso(x0, y1, 0f)
        val b = iso(x1, y1, 0f)
        val c = iso(x1, y1, h)
        val d = iso(x0, y1, h)
        moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close()
    }
    drawPath(leftFace, leftCol)

    // Right visible vertical face (x = x1)
    val rightFace = Path().apply {
        val a = iso(x1, y0, 0f)
        val b = iso(x1, y1, 0f)
        val c = iso(x1, y1, h)
        val d = iso(x1, y0, h)
        moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close()
    }
    drawPath(rightFace, rightCol)

    // Sunlit top face (z = h)
    val topFace = Path().apply {
        val a = iso(x0, y0, h)
        val b = iso(x1, y0, h)
        val c = iso(x1, y1, h)
        val d = iso(x0, y1, h)
        moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close()
    }
    drawPath(topFace, topCol)
    drawPath(topFace, PureWhite.copy(alpha = 0.32f), style = Stroke(width = 1.4.dp.toPx()))
}

private fun DrawScope.drawVisionCone(
    iso: (Float, Float, Float) -> Offset,
    cx: Float,
    cy: Float,
    facingRad: Float,
    range: Float,
    halfSpreadRad: Float,
    color: Color
) {
    val origin = iso(cx, cy, 0.02f)
    val steps = 8
    val path = Path().apply {
        moveTo(origin.x, origin.y)
        for (i in 0..steps) {
            val angle = facingRad - halfSpreadRad + (2f * halfSpreadRad * i / steps)
            val wx = (cx + cos(angle) * range).coerceIn(0.2f, 9.8f)
            val wy = (cy + sin(angle) * range).coerceIn(0.2f, 9.8f)
            val pt = iso(wx, wy, 0.02f)
            lineTo(pt.x, pt.y)
        }
        close()
    }
    drawPath(path, color)
}
