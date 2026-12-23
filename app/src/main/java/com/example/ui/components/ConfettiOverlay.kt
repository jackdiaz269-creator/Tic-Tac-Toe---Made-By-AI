package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.ui.theme.TicTacToeThemeDefaults
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val angleRad: Float,
    val speed: Float,
    val spinDeg: Float,
    val widthDp: Float,
    val heightDp: Float,
    val colorIndex: Int,
    val isCircle: Boolean,
)

@Composable
fun ConfettiOverlay(
    trigger: Int,
    modifier: Modifier = Modifier,
) {
    if (trigger <= 0) return

    val gameColors = TicTacToeThemeDefaults.gameColors
    val palette = remember(gameColors) {
        listOf(
            gameColors.playerX,
            gameColors.playerO,
            gameColors.winGold,
            if (gameColors.isDark) Color(0xFFF3EFE6) else Color(0xFF1F1C19),
        )
    }

    val particles = remember(trigger) {
        val rng = Random(trigger * 31 + 17)
        List(44) {
            ConfettiParticle(
                angleRad = (rng.nextFloat() * 140f - 160f) * (Math.PI.toFloat() / 180f),
                speed = 0.45f + rng.nextFloat() * 0.75f,
                spinDeg = (rng.nextFloat() * 540f - 270f),
                widthDp = 6f + rng.nextFloat() * 6f,
                heightDp = 4f + rng.nextFloat() * 4f,
                colorIndex = rng.nextInt(4),
                isCircle = rng.nextBoolean(),
            )
        }
    }

    val progress = remember(trigger) { Animatable(0f) }

    LaunchedEffect(trigger) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1250, easing = LinearEasing),
        )
    }

    val t = progress.value
    if (t >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val origin = Offset(size.width / 2f, size.height * 0.42f)
        val maxDist = size.minDimension * 0.65f
        val gravity = size.height * 0.45f
        val fade = (1f - ((t - 0.55f) / 0.45f).coerceIn(0f, 1f))

        for (p in particles) {
            val dx = cos(p.angleRad) * p.speed * maxDist * t
            val dy = sin(p.angleRad) * p.speed * maxDist * t + gravity * t * t
            val pos = Offset(origin.x + dx, origin.y + dy)
            val color = palette[p.colorIndex].copy(alpha = fade * 0.92f)
            val w = p.widthDp.dp.toPx()
            val h = p.heightDp.dp.toPx()

            if (p.isCircle) {
                drawCircle(color = color, radius = h * 0.6f, center = pos)
            } else {
                rotate(degrees = p.spinDeg * t, pivot = pos) {
                    drawRect(
                        color = color,
                        topLeft = Offset(pos.x - w / 2f, pos.y - h / 2f),
                        size = Size(w, h),
                    )
                }
            }
        }
    }
}
