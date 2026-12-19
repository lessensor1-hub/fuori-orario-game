package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.cloud.PuppetAppearance
import com.example.game.PuppetPalettes
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.DeepInk
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RageFlame
import com.example.ui.theme.RageOrange
import com.example.ui.theme.RetailCoral
import com.example.ui.theme.StealthMint
import kotlin.math.abs
import kotlin.math.sin

enum class PuppetRole {
    CLERK,
    CUSTOMER,
    BOSS,
    MANAGER
}

@Composable
fun PuppetPortraitCanvas(
    appearance: PuppetAppearance,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 64.dp,
    isRaging: Boolean = false,
    role: PuppetRole = PuppetRole.CLERK
) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val baseCenter = Offset(size.width * 0.5f, size.height * 0.84f)
        val unitScale = size.minDimension * 0.44f
        drawPuppet3D(
            feetPos = baseCenter,
            scalePx = unitScale,
            appearance = appearance,
            role = role,
            walkPhase = 0f,
            isHidden = false,
            isRaging = isRaging,
            alertSymbol = null
        )
    }
}

/**
 * Renders a stylized 3D clay-toy puppet character inspired by The WereCleaner:
 * layered radial spherical shading, cast drop shadow, bobbing gait, expressive eyes,
 * custom hairstyles, uniform apron + golden badge, and accessories.
 */
fun DrawScope.drawPuppet3D(
    feetPos: Offset,
    scalePx: Float,
    appearance: PuppetAppearance,
    role: PuppetRole,
    walkPhase: Float,
    isHidden: Boolean,
    isRaging: Boolean,
    alertSymbol: String? = null
) {
    val skin = PuppetPalettes.skinTones[appearance.skinToneIndex.coerceIn(0, PuppetPalettes.skinTones.lastIndex)]
    val hair = PuppetPalettes.hairColors[appearance.hairColorIndex.coerceIn(0, PuppetPalettes.hairColors.lastIndex)]
    val outfit = when (role) {
        PuppetRole.MANAGER -> Color(0xFF1F2937)
        PuppetRole.BOSS -> Color(0xFF7C2D12)
        else -> PuppetPalettes.uniformColors[appearance.uniformColorIndex.coerceIn(0, PuppetPalettes.uniformColors.lastIndex)]
    }

    val bob = abs(sin(walkPhase)) * scalePx * 0.14f
    val crouchY = if (isHidden) scalePx * 0.24f else 0f
    val roleScale = if (role == PuppetRole.BOSS) 1.18f else 1.0f
    val s = scalePx * roleScale
    val alpha = if (isHidden) 0.72f else 1f

    // 1. Soft ground shadow
    drawOval(
        color = DeepInk.copy(alpha = 0.22f * alpha),
        topLeft = Offset(feetPos.x - s * 0.54f, feetPos.y - s * 0.16f),
        size = Size(s * 1.08f, s * 0.34f)
    )

    // Rage flame ring on floor
    if (isRaging) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(RageFlame.copy(alpha = 0.55f), RageOrange.copy(alpha = 0.18f), Color.Transparent),
                center = feetPos,
                radius = s * 1.25f
            ),
            topLeft = Offset(feetPos.x - s * 1.25f, feetPos.y - s * 0.52f),
            size = Size(s * 2.5f, s * 1.04f)
        )
    }

    val bodyCenterY = feetPos.y - s * 0.52f - bob + crouchY
    val headCenter = Offset(feetPos.x, feetPos.y - s * 1.12f - bob * 1.1f + crouchY)

    // 2. Little puppet shoes / feet
    val footSwing = sin(walkPhase) * s * 0.14f
    drawCircle(
        color = DeepInk.copy(alpha = alpha),
        radius = s * 0.13f,
        center = Offset(feetPos.x - s * 0.18f, feetPos.y - s * 0.08f + footSwing * 0.5f)
    )
    drawCircle(
        color = DeepInk.copy(alpha = alpha),
        radius = s * 0.13f,
        center = Offset(feetPos.x + s * 0.18f, feetPos.y - s * 0.08f - footSwing * 0.5f)
    )

    // 3. Rounded 3D torso / uniform capsule
    val torsoW = s * 0.78f
    val torsoH = s * 0.72f
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(outfit.lighten(0.18f).copy(alpha = alpha), outfit.copy(alpha = alpha), outfit.darken(0.22f).copy(alpha = alpha)),
            startY = bodyCenterY - torsoH * 0.5f,
            endY = bodyCenterY + torsoH * 0.5f
        ),
        topLeft = Offset(feetPos.x - torsoW * 0.5f, bodyCenterY - torsoH * 0.5f),
        size = Size(torsoW, torsoH),
        cornerRadius = CornerRadius(s * 0.34f, s * 0.34f)
    )

    // Role details on torso
    when (role) {
        PuppetRole.CLERK -> {
            // Golden employee name tag badge
            drawRoundRect(
                color = CautionAmber.copy(alpha = alpha),
                topLeft = Offset(feetPos.x + s * 0.05f, bodyCenterY - s * 0.12f),
                size = Size(s * 0.24f, s * 0.15f),
                cornerRadius = CornerRadius(s * 0.04f, s * 0.04f)
            )
        }
        PuppetRole.MANAGER -> {
            // Bright red executive tie
            drawLine(
                color = RetailCoral,
                start = Offset(feetPos.x, bodyCenterY - s * 0.26f),
                end = Offset(feetPos.x, bodyCenterY + s * 0.2f),
                strokeWidth = s * 0.12f,
                cap = StrokeCap.Round
            )
            // Clipboard held at side
            drawRoundRect(
                color = Color(0xFFB45309),
                topLeft = Offset(feetPos.x + s * 0.32f, bodyCenterY - s * 0.16f),
                size = Size(s * 0.26f, s * 0.34f),
                cornerRadius = CornerRadius(s * 0.05f, s * 0.05f)
            )
        }
        PuppetRole.BOSS -> {
            // Golden VIP scarf / sash
            drawLine(
                color = CautionAmber,
                start = Offset(feetPos.x - s * 0.3f, bodyCenterY - s * 0.22f),
                end = Offset(feetPos.x + s * 0.3f, bodyCenterY + s * 0.18f),
                strokeWidth = s * 0.11f,
                cap = StrokeCap.Round
            )
        }
        PuppetRole.CUSTOMER -> {
            // Shopping bag in hand
            drawRoundRect(
                color = CautionAmber.copy(alpha = 0.9f),
                topLeft = Offset(feetPos.x + s * 0.34f, bodyCenterY - s * 0.04f),
                size = Size(s * 0.22f, s * 0.26f),
                cornerRadius = CornerRadius(s * 0.05f, s * 0.05f)
            )
        }
    }

    // 4. Floating clay puppet hands
    drawCircle(
        color = skin.copy(alpha = alpha),
        radius = s * 0.12f,
        center = Offset(feetPos.x - s * 0.44f, bodyCenterY + footSwing * 0.4f)
    )
    drawCircle(
        color = skin.copy(alpha = alpha),
        radius = s * 0.12f,
        center = Offset(feetPos.x + s * 0.44f, bodyCenterY - footSwing * 0.4f)
    )

    // 5. Spherical 3D Puppet Head with top-left specular glow
    val headR = s * 0.46f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                skin.lighten(0.22f).copy(alpha = alpha),
                skin.copy(alpha = alpha),
                skin.darken(0.18f).copy(alpha = alpha)
            ),
            center = Offset(headCenter.x - headR * 0.28f, headCenter.y - headR * 0.28f),
            radius = headR * 1.45f
        ),
        radius = headR,
        center = headCenter
    )

    // Soft rosy cheeks
    drawCircle(
        color = RetailCoral.copy(alpha = if (isRaging) 0.55f else 0.25f),
        radius = headR * 0.18f,
        center = Offset(headCenter.x - headR * 0.45f, headCenter.y + headR * 0.18f)
    )
    drawCircle(
        color = RetailCoral.copy(alpha = if (isRaging) 0.55f else 0.25f),
        radius = headR * 0.18f,
        center = Offset(headCenter.x + headR * 0.45f, headCenter.y + headR * 0.18f)
    )

    // 6. Hair Style (5 distinct 3D clay hairstyles)
    val hairCol = if (role == PuppetRole.MANAGER) Color(0xFF64748B) else hair
    when (appearance.hairStyleIndex.coerceIn(0, 4)) {
        0 -> { // Quiff
            drawOval(
                color = hairCol.copy(alpha = alpha),
                topLeft = Offset(headCenter.x - headR * 0.78f, headCenter.y - headR * 1.15f),
                size = Size(headR * 1.56f, headR * 0.68f)
            )
            drawCircle(
                color = hairCol.lighten(0.15f).copy(alpha = alpha),
                radius = headR * 0.34f,
                center = Offset(headCenter.x - headR * 0.15f, headCenter.y - headR * 0.92f)
            )
        }
        1 -> { // Bob
            drawOval(
                color = hairCol.copy(alpha = alpha),
                topLeft = Offset(headCenter.x - headR * 1.05f, headCenter.y - headR * 1.05f),
                size = Size(headR * 2.1f, headR * 1.18f)
            )
        }
        2 -> { // Curly puffs
            for (i in -2..2) {
                drawCircle(
                    color = hairCol.copy(alpha = alpha),
                    radius = headR * 0.34f,
                    center = Offset(headCenter.x + i * headR * 0.34f, headCenter.y - headR * 0.85f + abs(i) * headR * 0.12f)
                )
            }
        }
        3 -> { // Top bun
            drawOval(
                color = hairCol.copy(alpha = alpha),
                topLeft = Offset(headCenter.x - headR * 0.82f, headCenter.y - headR * 1.02f),
                size = Size(headR * 1.64f, headR * 0.55f)
            )
            drawCircle(
                color = hairCol.copy(alpha = alpha),
                radius = headR * 0.36f,
                center = Offset(headCenter.x, headCenter.y - headR * 1.24f)
            )
        }
        else -> { // Short cap
            drawArc(
                color = hairCol.copy(alpha = alpha),
                startAngle = 190f,
                sweepAngle = 160f,
                useCenter = true,
                topLeft = Offset(headCenter.x - headR * 0.96f, headCenter.y - headR * 1.02f),
                size = Size(headR * 1.92f, headR * 1.3f)
            )
        }
    }

    // 7. Expressive Cartoon Eyes
    val eyeY = headCenter.y - headR * 0.02f
    val eyeSpread = headR * 0.34f
    val eyeR = headR * 0.21f
    drawCircle(color = PureWhite.copy(alpha = alpha), radius = eyeR, center = Offset(headCenter.x - eyeSpread, eyeY))
    drawCircle(color = PureWhite.copy(alpha = alpha), radius = eyeR, center = Offset(headCenter.x + eyeSpread, eyeY))

    val pupilColor = if (isRaging) RageFlame else DeepInk
    drawCircle(color = pupilColor.copy(alpha = alpha), radius = eyeR * 0.52f, center = Offset(headCenter.x - eyeSpread, eyeY))
    drawCircle(color = pupilColor.copy(alpha = alpha), radius = eyeR * 0.52f, center = Offset(headCenter.x + eyeSpread, eyeY))

    // Eyebrows (angry for Rage / Boss / Manager!)
    if (isRaging || role == PuppetRole.BOSS || role == PuppetRole.MANAGER) {
        val browColor = if (isRaging) RageFlame else DeepInk
        drawLine(
            color = browColor,
            start = Offset(headCenter.x - eyeSpread - eyeR, eyeY - eyeR * 1.4f),
            end = Offset(headCenter.x - eyeSpread + eyeR * 0.8f, eyeY - eyeR * 0.7f),
            strokeWidth = s * 0.08f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = browColor,
            start = Offset(headCenter.x + eyeSpread + eyeR, eyeY - eyeR * 1.4f),
            end = Offset(headCenter.x + eyeSpread - eyeR * 0.8f, eyeY - eyeR * 0.7f),
            strokeWidth = s * 0.08f,
            cap = StrokeCap.Round
        )
    }

    // 8. Custom Accessories (Clerk only)
    if (role == PuppetRole.CLERK) {
        when (appearance.accessoryIndex.coerceIn(0, 4)) {
            1 -> { // Glasses
                drawCircle(
                    color = DeepInk,
                    radius = eyeR * 1.25f,
                    center = Offset(headCenter.x - eyeSpread, eyeY),
                    style = Stroke(width = s * 0.055f)
                )
                drawCircle(
                    color = DeepInk,
                    radius = eyeR * 1.25f,
                    center = Offset(headCenter.x + eyeSpread, eyeY),
                    style = Stroke(width = s * 0.055f)
                )
                drawLine(
                    color = DeepInk,
                    start = Offset(headCenter.x - eyeSpread + eyeR * 1.25f, eyeY),
                    end = Offset(headCenter.x + eyeSpread - eyeR * 1.25f, eyeY),
                    strokeWidth = s * 0.055f
                )
            }
            2 -> { // Staff Headset
                drawArc(
                    color = DeepInk,
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(headCenter.x - headR * 1.08f, headCenter.y - headR * 1.08f),
                    size = Size(headR * 2.16f, headR * 2.16f),
                    style = Stroke(width = s * 0.08f)
                )
                drawCircle(
                    color = RetailCoral,
                    radius = s * 0.11f,
                    center = Offset(headCenter.x + headR * 0.98f, headCenter.y + headR * 0.08f)
                )
            }
            3 -> { // Zen Headband
                drawRoundRect(
                    color = StealthMint,
                    topLeft = Offset(headCenter.x - headR * 0.92f, headCenter.y - headR * 0.56f),
                    size = Size(headR * 1.84f, headR * 0.24f),
                    cornerRadius = CornerRadius(s * 0.06f, s * 0.06f)
                )
            }
            4 -> { // Bow Tie
                val bowY = bodyCenterY - torsoH * 0.42f
                drawCircle(color = CautionAmber, radius = s * 0.1f, center = Offset(feetPos.x - s * 0.12f, bowY))
                drawCircle(color = CautionAmber, radius = s * 0.1f, center = Offset(feetPos.x + s * 0.12f, bowY))
                drawCircle(color = RetailCoral, radius = s * 0.06f, center = Offset(feetPos.x, bowY))
            }
        }
    }

    // 9. Rage Steam Puff or Boss Crown Indicator above head
    if (isRaging) {
        drawCircle(
            color = RageOrange.copy(alpha = 0.85f),
            radius = s * 0.18f,
            center = Offset(headCenter.x, headCenter.y - headR * 1.48f - bob * 0.6f)
        )
        drawCircle(
            color = CautionAmber.copy(alpha = 0.9f),
            radius = s * 0.11f,
            center = Offset(headCenter.x + s * 0.14f, headCenter.y - headR * 1.65f - bob * 0.6f)
        )
    } else if (role == PuppetRole.BOSS) {
        drawCircle(
            color = CautionAmber,
            radius = s * 0.16f,
            center = Offset(headCenter.x, headCenter.y - headR * 1.42f)
        )
    } else if (alertSymbol != null) {
        val badgeColor = if (alertSymbol == "!") RetailCoral else CautionAmber
        drawCircle(
            color = badgeColor,
            radius = s * 0.22f,
            center = Offset(headCenter.x, headCenter.y - headR * 1.52f)
        )
        drawCircle(
            color = PureWhite,
            radius = s * 0.08f,
            center = Offset(headCenter.x, headCenter.y - headR * 1.52f)
        )
    }
}

fun Color.lighten(factor: Float): Color = Color(
    red = (red + (1f - red) * factor).coerceIn(0f, 1f),
    green = (green + (1f - green) * factor).coerceIn(0f, 1f),
    blue = (blue + (1f - blue) * factor).coerceIn(0f, 1f),
    alpha = alpha
)

fun Color.darken(factor: Float): Color = Color(
    red = (red * (1f - factor)).coerceIn(0f, 1f),
    green = (green * (1f - factor)).coerceIn(0f, 1f),
    blue = (blue * (1f - factor)).coerceIn(0f, 1f),
    alpha = alpha
)
