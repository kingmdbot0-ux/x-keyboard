package com.example.keyboard

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun AnimatedKeyboardBackground(
    effectType: String,
    primaryColor: Color,
    secondaryColor: Color,
    speed: String = "normal",
    intensity: Float = 1.0f,
    modifier: Modifier = Modifier
) {
    val durationMs = when (speed) {
        "slow" -> 6000
        "fast" -> 2000
        else -> 3500
    }

    val transition = rememberInfiniteTransition(label = "bg_anim")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "anim_phase"
    )

    // Cached particle offsets
    val randomPoints = remember(effectType) {
        List(40) {
            Triple(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 4f + 2f)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        when {
            effectType.contains("water_ripple") || effectType == "ripple" -> {
                drawWaterRipple(phase, width, height, primaryColor, intensity)
            }
            effectType.contains("reactive_neon") || effectType == "neon_aura" -> {
                drawReactiveNeonAura(phase, width, height, primaryColor, secondaryColor, intensity)
            }
            effectType.contains("holographic") || effectType == "hologram" -> {
                drawHolographicGlass(phase, width, height, intensity)
            }
            effectType.contains("particles") || effectType == "neon_particles" -> {
                drawParticles(randomPoints, phase, width, height, primaryColor, secondaryColor, intensity)
            }
            effectType.contains("galaxy") || effectType.contains("stars") || effectType == "starfield" -> {
                drawStars(randomPoints, phase, width, height, primaryColor, secondaryColor, intensity)
            }
            effectType.contains("rain") || effectType == "matrix_rain" -> {
                drawRain(randomPoints, phase, width, height, primaryColor, secondaryColor, intensity)
            }
            effectType.contains("hearts") || effectType == "floating_hearts" -> {
                drawFloatingHearts(randomPoints, phase, width, height, primaryColor, secondaryColor, intensity)
            }
            effectType.contains("flames") -> {
                drawFlames(phase, width, height, primaryColor, secondaryColor, intensity)
            }
            effectType.contains("neon_lines") -> {
                drawGalaxyLines(phase, width, height, primaryColor, secondaryColor, intensity)
            }
            else -> {
                // Moving gradients
                val angle = phase * 2f * Math.PI.toFloat()
                val start = Offset(width * (0.5f + 0.4f * cos(angle)), height * (0.5f + 0.4f * sin(angle)))
                val end = Offset(width * (0.5f - 0.4f * cos(angle)), height * (0.5f - 0.4f * sin(angle)))
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = 0.35f * intensity),
                            secondaryColor.copy(alpha = 0.25f * intensity),
                            primaryColor.copy(alpha = 0.15f * intensity)
                        ),
                        start = start,
                        end = end
                    )
                )
            }
        }
    }
}

private fun DrawScope.drawParticles(
    points: List<Triple<Float, Float, Float>>,
    phase: Float,
    width: Float,
    height: Float,
    primaryColor: Color,
    secondaryColor: Color,
    intensity: Float
) {
    points.forEachIndexed { i, p ->
        val x = (p.first + phase * 0.3f) % 1.0f * width
        val y = ((p.second + phase * (0.5f + (i % 3) * 0.2f)) % 1.0f) * height
        val radius = p.third * intensity
        val color = if (i % 2 == 0) primaryColor else secondaryColor
        drawCircle(
            color = color.copy(alpha = (0.35f + 0.25f * sin((phase + p.first) * 6.28f)) * intensity),
            radius = radius,
            center = Offset(x, y)
        )
    }
}

private fun DrawScope.drawStars(
    points: List<Triple<Float, Float, Float>>,
    phase: Float,
    width: Float,
    height: Float,
    primaryColor: Color,
    secondaryColor: Color,
    intensity: Float
) {
    points.forEachIndexed { i, p ->
        val x = p.first * width
        val y = p.second * height
        val twinkle = (sin((phase * 4f + i) * 3.14159f) + 1f) / 2f
        val color = if (i % 2 == 0) primaryColor else secondaryColor
        drawCircle(
            color = color.copy(alpha = twinkle * 0.7f * intensity),
            radius = p.third * (0.6f + twinkle * 0.5f) * intensity,
            center = Offset(x, y)
        )
    }
}

private fun DrawScope.drawRain(
    points: List<Triple<Float, Float, Float>>,
    phase: Float,
    width: Float,
    height: Float,
    primaryColor: Color,
    secondaryColor: Color,
    intensity: Float
) {
    points.forEachIndexed { i, p ->
        val x = p.first * width
        val y = ((p.second + phase * 2f + (i * 0.05f)) % 1.0f) * height
        val length = 18f * intensity
        drawLine(
            color = primaryColor.copy(alpha = 0.6f * intensity),
            start = Offset(x, y),
            end = Offset(x, y + length),
            strokeWidth = 2.5f
        )
    }
}

private fun DrawScope.drawFloatingHearts(
    points: List<Triple<Float, Float, Float>>,
    phase: Float,
    width: Float,
    height: Float,
    primaryColor: Color,
    secondaryColor: Color,
    intensity: Float
) {
    points.take(20).forEachIndexed { i, p ->
        val x = (p.first + 0.05f * sin((phase * 2f + i) * 3.14f)) * width
        val y = ((1.0f - (p.second + phase) % 1.0f)) * height
        val radius = (p.third + 3f) * intensity
        drawCircle(
            color = primaryColor.copy(alpha = 0.5f * intensity),
            radius = radius,
            center = Offset(x, y)
        )
        drawCircle(
            color = secondaryColor.copy(alpha = 0.3f * intensity),
            radius = radius * 0.7f,
            center = Offset(x + radius * 0.5f, y - radius * 0.2f)
        )
    }
}

private fun DrawScope.drawFlames(
    phase: Float,
    width: Float,
    height: Float,
    primaryColor: Color,
    secondaryColor: Color,
    intensity: Float
) {
    val count = 16
    val step = width / count
    for (i in 0 until count) {
        val wave = sin((phase * 6f + i * 0.8f)) * 0.2f + 0.8f
        val h = height * 0.45f * wave * intensity
        val x = i * step
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    secondaryColor.copy(alpha = 0.3f * intensity),
                    primaryColor.copy(alpha = 0.55f * intensity)
                ),
                startY = height - h,
                endY = height
            ),
            topLeft = Offset(x, height - h),
            size = androidx.compose.ui.geometry.Size(step * 1.2f, h)
        )
    }
}

private fun DrawScope.drawGalaxyLines(
    phase: Float,
    width: Float,
    height: Float,
    primaryColor: Color,
    secondaryColor: Color,
    intensity: Float
) {
    val cx = width / 2f
    val cy = height / 2f
    val count = 8
    for (i in 0 until count) {
        val angle = (phase * 3.14159f) + (i * 3.14159f / count)
        val r = width * 0.45f
        val x = cx + r * cos(angle)
        val y = cy + (r * 0.4f) * sin(angle)
        drawLine(
            brush = Brush.radialGradient(
                colors = listOf(primaryColor.copy(alpha = 0.5f * intensity), Color.Transparent),
                center = Offset(cx, cy),
                radius = r
            ),
            start = Offset(cx, cy),
            end = Offset(x, y),
            strokeWidth = 3f
        )
    }
}

private fun DrawScope.drawWaterRipple(
    phase: Float,
    width: Float,
    height: Float,
    primaryColor: Color,
    intensity: Float
) {
    val cx = width / 2f
    val cy = height / 2f
    for (i in 0..3) {
        val rPhase = (phase + i * 0.25f) % 1.0f
        val radius = rPhase * (width * 0.55f)
        val alpha = ((1.0f - rPhase) * 0.45f * intensity).coerceIn(0f, 1f)
        drawCircle(
            color = primaryColor.copy(alpha = alpha),
            radius = radius,
            center = Offset(cx, cy),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f)
        )
    }
}

private fun DrawScope.drawReactiveNeonAura(
    phase: Float,
    width: Float,
    height: Float,
    primaryColor: Color,
    secondaryColor: Color,
    intensity: Float
) {
    val auraAlpha = (0.25f + 0.2f * sin(phase * 6.28f)) * intensity
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(primaryColor.copy(alpha = auraAlpha), secondaryColor.copy(alpha = auraAlpha * 0.5f), Color.Transparent),
            center = Offset(width / 2f, height / 2f),
            radius = width * 0.65f
        )
    )
}

private fun DrawScope.drawHolographicGlass(
    phase: Float,
    width: Float,
    height: Float,
    intensity: Float
) {
    val sweepX = ((phase * 2f) % 1.4f - 0.2f) * width
    drawLine(
        brush = Brush.linearGradient(
            colors = listOf(Color.Transparent, Color.Cyan.copy(alpha = 0.35f * intensity), Color.Magenta.copy(alpha = 0.35f * intensity), Color.Transparent),
            start = Offset(sweepX - 80f, 0f),
            end = Offset(sweepX + 80f, height)
        ),
        start = Offset(sweepX - 40f, 0f),
        end = Offset(sweepX + 40f, height),
        strokeWidth = 40f
    )
}
