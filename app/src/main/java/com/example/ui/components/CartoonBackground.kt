package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.example.ui.theme.CountingMintBottom
import com.example.ui.theme.CountingMintTop
import com.example.ui.theme.EnglishCoolBottom
import com.example.ui.theme.EnglishCoolTop
import com.example.ui.theme.HindiWarmBottom
import com.example.ui.theme.HindiWarmTop
import com.example.ui.theme.MeadowGreenDeep
import com.example.ui.theme.MeadowGreenLight
import com.example.ui.theme.SkyBottom
import com.example.ui.theme.SkyMid
import com.example.ui.theme.SkyTop
import com.example.ui.theme.SunYellow

enum class BackdropStyle {
    HOME,
    HINDI,
    ENGLISH,
    COUNTING
}

@Composable
fun CartoonBackdrop(
    style: BackdropStyle,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val skyColors = when (style) {
        BackdropStyle.HOME -> listOf(SkyTop, SkyMid, SkyBottom)
        BackdropStyle.HINDI -> listOf(HindiWarmTop, Color(0xFFFFD8A8), HindiWarmBottom)
        BackdropStyle.ENGLISH -> listOf(EnglishCoolTop, Color(0xFF90CAF9), EnglishCoolBottom)
        BackdropStyle.COUNTING -> listOf(CountingMintTop, Color(0xFFA5D6A7), CountingMintBottom)
    }

    val hillBackColor = when (style) {
        BackdropStyle.HOME -> MeadowGreenLight
        BackdropStyle.HINDI -> Color(0xFFFFCC80)
        BackdropStyle.ENGLISH -> Color(0xFF81D4FA)
        BackdropStyle.COUNTING -> Color(0xFF81C784)
    }

    val hillFrontColor = when (style) {
        BackdropStyle.HOME -> MeadowGreenDeep
        BackdropStyle.HINDI -> Color(0xFFFFB74D)
        BackdropStyle.ENGLISH -> Color(0xFF4FC3F7)
        BackdropStyle.COUNTING -> Color(0xFF4CAF50)
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Sky gradient
            drawRect(
                brush = Brush.verticalGradient(colors = skyColors),
                size = size
            )

            // Soft glowing cartoon sun in top-left corner
            val sunCenter = Offset(x = w * 0.14f, y = h * 0.08f)
            drawCircle(
                color = SunYellow.copy(alpha = 0.25f),
                radius = w * 0.24f,
                center = sunCenter
            )
            drawCircle(
                color = SunYellow.copy(alpha = 0.55f),
                radius = w * 0.15f,
                center = sunCenter
            )

            // Fluffy cartoon clouds
            drawCloud(
                center = Offset(w * 0.80f, h * 0.13f),
                scale = w * 0.0011f,
                color = Color.White.copy(alpha = 0.72f)
            )
            drawCloud(
                center = Offset(w * 0.18f, h * 0.24f),
                scale = w * 0.00085f,
                color = Color.White.copy(alpha = 0.58f)
            )
            drawCloud(
                center = Offset(w * 0.86f, h * 0.44f),
                scale = w * 0.00075f,
                color = Color.White.copy(alpha = 0.42f)
            )

            // Playful subtle sparkles
            drawSparkle(Offset(w * 0.36f, h * 0.14f), w * 0.018f, Color.White.copy(alpha = 0.7f))
            drawSparkle(Offset(w * 0.65f, h * 0.07f), w * 0.014f, SunYellow.copy(alpha = 0.85f))
            drawSparkle(Offset(w * 0.12f, h * 0.54f), w * 0.015f, Color.White.copy(alpha = 0.55f))
            drawSparkle(Offset(w * 0.90f, h * 0.62f), w * 0.016f, Color.White.copy(alpha = 0.5f))

            // Rolling back hill
            val backHill = Path().apply {
                moveTo(0f, h * 0.86f)
                quadraticTo(w * 0.28f, h * 0.78f, w * 0.58f, h * 0.85f)
                quadraticTo(w * 0.82f, h * 0.90f, w, h * 0.82f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path = backHill, color = hillBackColor.copy(alpha = 0.55f))

            // Rolling front hill
            val frontHill = Path().apply {
                moveTo(0f, h * 0.91f)
                quadraticTo(w * 0.35f, h * 0.86f, w * 0.68f, h * 0.92f)
                quadraticTo(w * 0.88f, h * 0.95f, w, h * 0.89f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path = frontHill, color = hillFrontColor.copy(alpha = 0.45f))

            // Subtle decorative meadow dots
            if (style == BackdropStyle.HOME || style == BackdropStyle.COUNTING) {
                drawOval(
                    color = Color.White.copy(alpha = 0.55f),
                    topLeft = Offset(w * 0.18f, h * 0.93f),
                    size = Size(w * 0.022f, w * 0.022f)
                )
                drawOval(
                    color = SunYellow.copy(alpha = 0.75f),
                    topLeft = Offset(w * 0.76f, h * 0.94f),
                    size = Size(w * 0.020f, w * 0.020f)
                )
            }
        }
        content()
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCloud(
    center: Offset,
    scale: Float,
    color: Color
) {
    val r = 34f * scale
    drawCircle(color = color, radius = r, center = center)
    drawCircle(color = color, radius = r * 0.78f, center = Offset(center.x - r * 0.95f, center.y + r * 0.22f))
    drawCircle(color = color, radius = r * 0.82f, center = Offset(center.x + r * 0.95f, center.y + r * 0.20f))
    drawRoundRect(
        color = color,
        topLeft = Offset(center.x - r * 1.45f, center.y + r * 0.15f),
        size = Size(r * 2.9f, r * 0.85f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(r * 0.5f, r * 0.5f)
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSparkle(
    center: Offset,
    radius: Float,
    color: Color
) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x, center.y, center.x + radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + radius)
        quadraticTo(center.x, center.y, center.x - radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - radius)
        close()
    }
    drawPath(path = path, color = color)
}
