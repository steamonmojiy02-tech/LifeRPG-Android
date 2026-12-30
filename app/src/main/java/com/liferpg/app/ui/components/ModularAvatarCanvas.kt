package com.liferpg.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.liferpg.app.domain.GameFormulas
import com.liferpg.app.domain.Gender

/**
 * Nhân vật 2D ghép 5 lớp (Background, Dáng/STR, Trang phục/Level, Gương mặt/CHA, Phụ kiện/INT).
 */
@Composable
fun ModularAvatarCanvas(
    gender: Gender,
    str: Int,
    cha: Int,
    intStat: Int,
    level: Int,
    moodTired: Boolean,
    size: Dp = 200.dp,
    modifier: Modifier = Modifier
) {
    val strStage = GameFormulas.getEvoStage(str)
    val chaStage = GameFormulas.getEvoStage(cha)
    val intStage = GameFormulas.getEvoStage(intStat)
    val totalStats = str + cha + intStat
    val bgStage = when {
        totalStats >= 300 -> 4
        totalStats >= 160 -> 3
        totalStats >= 80 -> 2
        else -> 1
    }
    val outfitStage = when {
        level >= 30 -> 3
        level >= 10 -> 2
        else -> 1
    }

    val frameColor = when {
        level >= 50 -> Color(0xFFFBBF24)
        level >= 20 -> Color(0xFFCBD5E1)
        level >= 5 -> Color(0xFFFB923C)
        else -> Color(0xFF334155)
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF0F172A))
            .border(2.dp, frameColor, RoundedCornerShape(20.dp))
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val isFemale = gender == Gender.FEMALE

            // Layer 1: Background theo tổng điểm
            val bgTop = when (bgStage) {
                4 -> Color(0xFF4C1D95)
                3 -> Color(0xFF312E81)
                2 -> Color(0xFF1E3A5F)
                else -> Color(0xFF1E293B)
            }
            drawRect(
                brush = Brush.verticalGradient(listOf(bgTop, Color(0xFF0F172A)))
            )

            // Shadow floor
            drawOval(
                color = Color(0x88020617),
                topLeft = Offset(cx - w * 0.34f, h * 0.85f),
                size = Size(w * 0.68f, h * 0.10f)
            )

            // Layer 5 (Back Aura): STR Stage 4 & CHA Stage 4 & INT Stage 4
            if (strStage == 4) {
                drawCircle(
                    color = Color(0x66FB923C),
                    radius = w * 0.36f,
                    center = Offset(cx, h * 0.56f),
                    style = Stroke(width = 4f)
                )
            }
            if (chaStage == 4) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x66F472B6), Color.Transparent),
                        center = Offset(cx, h * 0.40f),
                        radius = w * 0.32f
                    ),
                    radius = w * 0.32f,
                    center = Offset(cx, h * 0.40f)
                )
            }
            if (intStage == 4) {
                drawCircle(
                    color = Color(0x8822D3EE),
                    radius = w * 0.40f,
                    center = Offset(cx, h * 0.46f),
                    style = Stroke(width = 2.5f)
                )
            }

            // Skin tone & proportions
            val skinColor = when (chaStage) {
                4 -> Color(0xFFFFE2CC)
                3 -> Color(0xFFFBD9C2)
                2 -> Color(0xFFF3CFB6)
                else -> Color(0xFFE8C3A8)
            }
            val hairColor = if (chaStage >= 3 && isFemale) Color(0xFF312E81) else Color(0xFF1E293B)

            val shoulderFactor = if (isFemale) {
                listOf(0.08f, 0.09f, 0.10f, 0.11f)[strStage - 1]
            } else {
                listOf(0.095f, 0.11f, 0.125f, 0.14f)[strStage - 1]
            }
            val shoulderHalf = w * shoulderFactor
            val armWidth = w * (if (isFemale) 0.035f else 0.045f + (strStage - 1) * 0.005f)

            // Female back hair
            if (isFemale) {
                val hairLen = h * (0.28f + (chaStage - 1) * 0.04f)
                drawRoundRect(
                    color = hairColor,
                    topLeft = Offset(cx - w * 0.15f, h * 0.28f),
                    size = Size(w * 0.30f, hairLen),
                    cornerRadius = CornerRadius(24f, 24f)
                )
            }

            // Layer 2: Arms (STR)
            drawRoundRect(
                color = skinColor,
                topLeft = Offset(cx - shoulderHalf - armWidth + 2f, h * 0.54f),
                size = Size(armWidth, h * 0.23f),
                cornerRadius = CornerRadius(armWidth / 2f, armWidth / 2f)
            )
            drawRoundRect(
                color = skinColor,
                topLeft = Offset(cx + shoulderHalf - 2f, h * 0.54f),
                size = Size(armWidth, h * 0.23f),
                cornerRadius = CornerRadius(armWidth / 2f, armWidth / 2f)
            )

            // Sport wristband from STR stage 2+
            if (strStage >= 2) {
                drawRect(
                    color = Color(0xFFF97316),
                    topLeft = Offset(cx - shoulderHalf - armWidth + 1f, h * 0.71f),
                    size = Size(armWidth + 2f, h * 0.025f)
                )
                drawRect(
                    color = Color(0xFFF97316),
                    topLeft = Offset(cx + shoulderHalf - 3f, h * 0.71f),
                    size = Size(armWidth + 2f, h * 0.025f)
                )
            }

            // Layer 4: Outfit Torso (Level)
            val outfitColor = when (outfitStage) {
                3 -> Color(0xFF7C3AED)
                2 -> if (isFemale) Color(0xFFDB2777) else Color(0xFF2563EB)
                else -> Color(0xFF475569)
            }
            val waistHalf = w * (if (isFemale) 0.06f else 0.075f)
            val torsoPath = Path().apply {
                moveTo(cx - shoulderHalf, h * 0.53f)
                lineTo(cx + shoulderHalf, h * 0.53f)
                lineTo(cx + waistHalf, h * 0.80f)
                lineTo(cx - waistHalf, h * 0.80f)
                close()
            }
            drawPath(torsoPath, color = outfitColor)

            // Legs
            drawRoundRect(
                color = Color(0xFF0F172A),
                topLeft = Offset(cx - waistHalf + 2f, h * 0.79f),
                size = Size(waistHalf - 4f, h * 0.11f),
                cornerRadius = CornerRadius(8f, 8f)
            )
            drawRoundRect(
                color = Color(0xFF0F172A),
                topLeft = Offset(cx + 2f, h * 0.79f),
                size = Size(waistHalf - 4f, h * 0.11f),
                cornerRadius = CornerRadius(8f, 8f)
            )

            // Neck
            drawRoundRect(
                color = skinColor,
                topLeft = Offset(cx - w * 0.035f, h * 0.47f),
                size = Size(w * 0.07f, h * 0.07f),
                cornerRadius = CornerRadius(8f, 8f)
            )

            // Layer 3: Head, Face & Hair (CHA)
            drawOval(
                color = skinColor,
                topLeft = Offset(cx - w * 0.13f, h * 0.23f),
                size = Size(w * 0.26f, h * 0.28f)
            )

            // Eyes
            val eyeRadius = if (moodTired) w * 0.009f else w * 0.013f
            drawCircle(Color(0xFF0F172A), eyeRadius, Offset(cx - w * 0.05f, h * 0.37f))
            drawCircle(Color(0xFF0F172A), eyeRadius, Offset(cx + w * 0.05f, h * 0.37f))

            // Dark circles if CHA stage 1 or tired
            if (chaStage == 1 || moodTired) {
                drawLine(
                    color = Color(0xAA94A3B8),
                    start = Offset(cx - w * 0.07f, h * 0.395f),
                    end = Offset(cx - w * 0.03f, h * 0.395f),
                    strokeWidth = 2.5f
                )
                drawLine(
                    color = Color(0xAA94A3B8),
                    start = Offset(cx + w * 0.03f, h * 0.395f),
                    end = Offset(cx + w * 0.07f, h * 0.395f),
                    strokeWidth = 2.5f
                )
            }

            // Blush from CHA stage 2+ when fresh
            if (chaStage >= 2 && !moodTired) {
                drawOval(
                    color = Color(0x44FB7185),
                    topLeft = Offset(cx - w * 0.095f, h * 0.40f),
                    size = Size(w * 0.045f, h * 0.02f)
                )
                drawOval(
                    color = Color(0x44FB7185),
                    topLeft = Offset(cx + w * 0.05f, h * 0.40f),
                    size = Size(w * 0.045f, h * 0.02f)
                )
            }

            // Hair cap
            drawArc(
                color = hairColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - w * 0.135f, h * 0.20f),
                size = Size(w * 0.27f, h * 0.22f)
            )

            // Layer 5: INT Accessories (Glasses from stage 2+, glowing tablet from stage 3+)
            if (intStage >= 2) {
                drawRoundRect(
                    color = Color(0xFFE2E8F0),
                    topLeft = Offset(cx - w * 0.085f, h * 0.348f),
                    size = Size(w * 0.07f, h * 0.045f),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = Stroke(width = 3f)
                )
                drawRoundRect(
                    color = Color(0xFFE2E8F0),
                    topLeft = Offset(cx + w * 0.015f, h * 0.348f),
                    size = Size(w * 0.07f, h * 0.045f),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = Stroke(width = 3f)
                )
                drawLine(
                    color = Color(0xFFE2E8F0),
                    start = Offset(cx - w * 0.015f, h * 0.37f),
                    end = Offset(cx + w * 0.015f, h * 0.37f),
                    strokeWidth = 3f
                )
            }
            if (intStage >= 3) {
                drawRoundRect(
                    color = Color(0xFF0E7490),
                    topLeft = Offset(cx + shoulderHalf + armWidth * 0.4f, h * 0.58f),
                    size = Size(w * 0.11f, h * 0.13f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    color = Color(0xFF67E8F9),
                    topLeft = Offset(cx + shoulderHalf + armWidth * 0.4f, h * 0.58f),
                    size = Size(w * 0.11f, h * 0.13f),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = Stroke(width = 2.5f)
                )
            }
        }
    }
}
