package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.RoseBlush
import com.example.ui.theme.VelvetDeep
import com.example.ui.theme.VelvetNight
import com.example.ui.theme.VelvetWine
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class AmbientParticle(
    val xFraction: Float,
    val yOffset: Float,
    val speed: Float,
    val radiusDp: Float,
    val swayAmp: Float,
    val swayFreq: Float,
    val phase: Float,
    val isHeart: Boolean,
    val maxAlpha: Float,
    val isGold: Boolean
)

@Composable
fun RomanticAtmosphereBackground(
    modifier: Modifier = Modifier,
    heartIntensity: Float = 1f
) {
    val particles = remember {
        val r = Random(2026)
        List(34) { idx ->
            val isHeart = idx % 4 == 0
            AmbientParticle(
                xFraction = r.nextFloat(),
                yOffset = r.nextFloat(),
                speed = if (isHeart) 0.032f + r.nextFloat() * 0.03f else 0.022f + r.nextFloat() * 0.035f,
                radiusDp = if (isHeart) 5.5f + r.nextFloat() * 6f else 1.5f + r.nextFloat() * 2.5f,
                swayAmp = 10f + r.nextFloat() * 24f,
                swayFreq = 1.2f + r.nextFloat() * 1.8f,
                phase = r.nextFloat() * (2f * PI.toFloat()),
                isHeart = isHeart,
                maxAlpha = if (isHeart) 0.16f + r.nextFloat() * 0.18f else 0.25f + r.nextFloat() * 0.45f,
                isGold = idx % 3 != 1
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "atmosphere_loop")
    val clock by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 120_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "atmosphere_clock"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        // Fundo em veludo de noite com brilho quente central
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(VelvetNight, VelvetDeep, VelvetNight)
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    VelvetWine.copy(alpha = 0.85f),
                    ChampagneGold.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.5f, size.height * 0.34f),
                radius = size.minDimension * 0.92f
            ),
            radius = size.minDimension * 0.92f,
            center = Offset(size.width * 0.5f, size.height * 0.34f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    RoseBlush.copy(alpha = 0.07f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.8f, size.height * 0.85f),
                radius = size.minDimension * 0.7f
            ),
            radius = size.minDimension * 0.7f,
            center = Offset(size.width * 0.8f, size.height * 0.85f)
        )

        // Partículas douradas e corações subindo discretamente
        particles.forEach { p ->
            val progress = (p.yOffset + clock * p.speed * (if (p.isHeart) 1f + (heartIntensity - 1f) * 0.35f else 1f)) % 1f
            val y = size.height * (1.06f - progress * 1.12f)
            val sway = sin(clock * p.swayFreq * 0.8f + p.phase) * p.swayAmp * density
            val x = p.xFraction * size.width + sway
            val edgeFade = when {
                progress < 0.12f -> progress / 0.12f
                progress > 0.88f -> (1f - progress) / 0.12f
                else -> 1f
            }.coerceIn(0f, 1f)
            val twinkle = 0.65f + 0.35f * sin(clock * 2.8f + p.phase * 2f)
            val alpha = (p.maxAlpha * edgeFade * twinkle * (if (p.isHeart) heartIntensity else 1f)).coerceIn(0f, 0.85f)
            val color = if (p.isGold) ChampagneGoldBright.copy(alpha = alpha) else RoseBlush.copy(alpha = alpha)

            if (p.isHeart) {
                drawMiniHeart(
                    center = Offset(x, y),
                    size = p.radiusDp * density,
                    color = color
                )
            } else {
                drawCircle(
                    color = color,
                    radius = p.radiusDp * density,
                    center = Offset(x, y)
                )
            }
        }
    }
}

fun DrawScope.drawMiniHeart(
    center: Offset,
    size: Float,
    color: Color
) {
    val path = Path().apply {
        val w = size
        val h = size
        val cx = center.x
        val cy = center.y
        moveTo(cx, cy + h * 0.45f)
        cubicTo(
            cx - w * 0.72f, cy + h * 0.05f,
            cx - w * 0.75f, cy - h * 0.55f,
            cx, cy - h * 0.16f
        )
        cubicTo(
            cx + w * 0.75f, cy - h * 0.55f,
            cx + w * 0.72f, cy + h * 0.05f,
            cx, cy + h * 0.45f
        )
        close()
    }
    drawPath(path = path, color = color)
}
