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
import com.example.data.AtmosphereMode
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class DreamParticle(
    val x: Float,
    val y: Float,
    val radius: Float,
    val speed: Float,
    val phase: Float,
    val drift: Float
)

/**
 * Live ambient particle & atmospheric shader overlay drawn directly in Compose Canvas.
 */
@Composable
fun DreamAtmosphereCanvas(
    mode: AtmosphereMode,
    modifier: Modifier = Modifier,
    intensity: Float = 1f
) {
    if (mode == AtmosphereMode.NONE) return

    val particles = remember(mode) {
        val rng = Random(mode.ordinal * 997 + 13)
        val count = when (mode) {
            AtmosphereMode.RAIN -> 42
            AtmosphereMode.STARLIGHT -> 38
            AtmosphereMode.EMBERS -> 26
            AtmosphereMode.PETALS -> 20
            AtmosphereMode.FIREFLIES -> 24
            AtmosphereMode.AURORA -> 18
            AtmosphereMode.NONE -> 0
        }
        List(count) {
            DreamParticle(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                radius = rng.nextFloat() * 3.8f + 1.4f,
                speed = rng.nextFloat() * 0.65f + 0.35f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                drift = (rng.nextFloat() - 0.5f) * 0.14f
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "dream_atmosphere")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_tick"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val alphaScale = intensity.coerceIn(0.15f, 1f)

        when (mode) {
            AtmosphereMode.AURORA -> {
                val shift = sin(progress * 2f * PI.toFloat()) * w * 0.18f
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF5CE1E6).copy(alpha = 0.24f * alphaScale),
                            Color(0xFFA78BFA).copy(alpha = 0.14f * alphaScale),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.35f + shift, h * 0.18f),
                        radius = w * 0.9f
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF6EE7B7).copy(alpha = 0.18f * alphaScale),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.72f - shift, h * 0.34f),
                        radius = w * 0.75f
                    )
                )
                particles.forEach { p ->
                    val twinkle = (0.35f + 0.65f * ((sin(progress * 4f * PI.toFloat() + p.phase) + 1f) / 2f))
                    drawCircle(
                        color = Color(0xFFE0FBFC).copy(alpha = twinkle * 0.65f * alphaScale),
                        radius = p.radius * 0.85f,
                        center = Offset(p.x * w, p.y * h)
                    )
                }
            }
            AtmosphereMode.STARLIGHT -> {
                particles.forEachIndexed { idx, p ->
                    val twinkle = 0.22f + 0.78f * ((sin(progress * 6f * PI.toFloat() * p.speed + p.phase) + 1f) / 2f)
                    val cx = ((p.x + progress * 0.02f * p.drift) % 1f + 1f) % 1f * w
                    val cy = p.y * h
                    val starColor = if (idx % 3 == 0) Color(0xFFA78BFA) else if (idx % 5 == 0) Color(0xFFF5B971) else Color(0xFFF3F5FF)
                    drawCircle(
                        color = starColor.copy(alpha = twinkle * 0.28f * alphaScale),
                        radius = p.radius * 2.8f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = starColor.copy(alpha = twinkle * 0.85f * alphaScale),
                        radius = p.radius * 0.85f,
                        center = Offset(cx, cy)
                    )
                }
            }
            AtmosphereMode.EMBERS -> {
                particles.forEachIndexed { idx, p ->
                    val rise = ((p.y - progress * p.speed) % 1f + 1f) % 1f
                    val sway = sin(progress * 4f * PI.toFloat() + p.phase) * 0.03f
                    val cx = ((p.x + sway) % 1f + 1f) % 1f * w
                    val cy = rise * h
                    val emberColor = if (idx % 2 == 0) Color(0xFFF5B971) else Color(0xFFFF8A65)
                    val fade = sin(rise * PI.toFloat()).coerceIn(0.1f, 1f)
                    drawCircle(
                        color = emberColor.copy(alpha = 0.26f * fade * alphaScale),
                        radius = p.radius * 3.4f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = Color(0xFFFFE0B2).copy(alpha = 0.9f * fade * alphaScale),
                        radius = p.radius * 0.95f,
                        center = Offset(cx, cy)
                    )
                }
            }
            AtmosphereMode.FIREFLIES -> {
                particles.forEach { p ->
                    val cx = ((p.x + cos(progress * 2f * PI.toFloat() * p.speed + p.phase) * 0.08f) % 1f + 1f) % 1f * w
                    val cy = ((p.y + sin(progress * 2f * PI.toFloat() * p.speed + p.phase) * 0.07f) % 1f + 1f) % 1f * h
                    val pulse = 0.25f + 0.75f * ((sin(progress * 6f * PI.toFloat() + p.phase) + 1f) / 2f)
                    drawCircle(
                        color = Color(0xFF5CE1E6).copy(alpha = 0.24f * pulse * alphaScale),
                        radius = p.radius * 4.0f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = Color(0xFFFDE68A).copy(alpha = 0.92f * pulse * alphaScale),
                        radius = p.radius,
                        center = Offset(cx, cy)
                    )
                }
            }
            AtmosphereMode.PETALS -> {
                particles.forEachIndexed { idx, p ->
                    val fall = ((p.y + progress * p.speed * 0.9f) % 1f + 1f) % 1f
                    val sway = sin(progress * 4f * PI.toFloat() + p.phase) * 0.06f
                    val cx = ((p.x + sway + progress * p.drift) % 1f + 1f) % 1f * w
                    val cy = fall * h
                    val petalColor = if (idx % 2 == 0) Color(0xFFF48FB1) else Color(0xFFF8BBD0)
                    drawOval(
                        color = petalColor.copy(alpha = 0.72f * alphaScale),
                        topLeft = Offset(cx - p.radius * 1.4f, cy - p.radius * 0.8f),
                        size = androidx.compose.ui.geometry.Size(p.radius * 2.8f, p.radius * 1.6f)
                    )
                }
            }
            AtmosphereMode.RAIN -> {
                particles.forEach { p ->
                    val fall = ((p.y + progress * (p.speed * 2.4f + 1.2f)) % 1f + 1f) % 1f
                    val startX = ((p.x + fall * 0.08f) % 1f) * w
                    val startY = fall * h
                    drawLine(
                        color = Color(0xFFBAE6FD).copy(alpha = 0.30f * alphaScale),
                        start = Offset(startX, startY),
                        end = Offset(startX - 8f, startY + 26f + p.radius * 6f),
                        strokeWidth = 1.6f
                    )
                }
            }
            AtmosphereMode.NONE -> Unit
        }
    }
}
