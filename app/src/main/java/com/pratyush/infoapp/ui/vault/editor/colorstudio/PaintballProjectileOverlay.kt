package com.pratyush.infoapp.ui.vault.editor.colorstudio

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.dp
import com.pratyush.infoapp.ui.vault.utils.GradientOption
import kotlin.math.max

/**
 * Immutable shot request dispatched when a gradient is selected.
 */
data class PaintballShot(
    val id: Long,
    val option: GradientOption
)

/**
 * Full-screen transparent overlay that animates a gradient paintball along a curved
 * quadratic Bezier trajectory from [muzzleRootOffset] to [targetRootOffset].
 *
 * Launching a new [activeShot] automatically cancels any in-flight animation.
 */
@Composable
fun PaintballProjectileOverlay(
    activeShot: PaintballShot?,
    muzzleRootOffset: Offset?,
    targetRootOffset: Offset?,
    reducedMotion: Boolean,
    onImpact: (GradientOption) -> Unit,
    onFinished: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var overlayOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(activeShot?.id) {
        val shot = activeShot ?: return@LaunchedEffect
        if (reducedMotion || muzzleRootOffset == null || targetRootOffset == null) {
            onImpact(shot.option)
            onFinished(shot.id)
            return@LaunchedEffect
        }

        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing)
        )
        onImpact(shot.option)
        onFinished(shot.id)
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                overlayOriginInRoot = coords.positionInRoot()
            }
    ) {
        val shot = activeShot ?: return@Canvas
        val startRoot = muzzleRootOffset ?: return@Canvas
        val endRoot = targetRootOffset ?: return@Canvas
        if (reducedMotion) return@Canvas

        val t = progress.value
        if (t <= 0f || t > 1f) return@Canvas

        val start = startRoot - overlayOriginInRoot
        val end = endRoot - overlayOriginInRoot

        // Curved trajectory: bow slightly outward and lift above the midpoint
        val control = Offset(
            x = (start.x + end.x) * 0.5f + 56.dp.toPx(),
            y = minOf(start.y, end.y) - 64.dp.toPx()
        )

        fun bezierPoint(u: Float): Offset {
            val inv = 1f - u
            return Offset(
                x = inv * inv * start.x + 2f * inv * u * control.x + u * u * end.x,
                y = inv * inv * start.y + 2f * inv * u * control.y + u * u * end.y
            )
        }

        val startColor = Color(shot.option.start)
        val endColor = Color(shot.option.end)
        val current = bezierPoint(t)

        // Glowing curved trail behind the projectile
        val trailStart = max(0f, t - 0.26f)
        val trailSteps = 12
        val trailPath = Path().apply {
            val p0 = bezierPoint(trailStart)
            moveTo(p0.x, p0.y)
            for (i in 1..trailSteps) {
                val u = trailStart + (t - trailStart) * (i / trailSteps.toFloat())
                val pt = bezierPoint(u)
                lineTo(pt.x, pt.y)
            }
        }
        drawPath(
            path = trailPath,
            brush = Brush.linearGradient(
                colors = listOf(startColor.copy(alpha = 0f), endColor.copy(alpha = 0.65f)),
                start = bezierPoint(trailStart),
                end = current
            ),
            style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
        )

        // Subtle trailing sparkles
        listOf(0.08f, 0.16f, 0.22f).forEachIndexed { idx, lag ->
            val u = (t - lag).coerceAtLeast(0f)
            if (u > 0.02f) {
                val sp = bezierPoint(u)
                val offset = if (idx % 2 == 0) Offset(-6.dp.toPx(), 4.dp.toPx()) else Offset(6.dp.toPx(), -4.dp.toPx())
                drawCircle(
                    color = Color.White.copy(alpha = (0.55f - idx * 0.15f).coerceAtLeast(0.15f)),
                    radius = (2.4f - idx * 0.5f).dp.toPx(),
                    center = sp + offset
                )
            }
        }

        // Paintball scale: pops slightly at launch and settles on impact
        val scale = 0.9f + 0.35f * kotlin.math.sin(t * Math.PI).toFloat()
        val ballRadius = 11.dp.toPx() * scale

        // Outer glow
        drawCircle(
            color = endColor.copy(alpha = 0.36f),
            radius = ballRadius * 1.65f,
            center = current
        )

        // Gradient paintball sphere
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(startColor, endColor),
                start = current - Offset(ballRadius, ballRadius),
                end = current + Offset(ballRadius, ballRadius)
            ),
            radius = ballRadius,
            center = current
        )

        // Specular highlight
        drawCircle(
            color = Color.White.copy(alpha = 0.65f),
            radius = ballRadius * 0.32f,
            center = current - Offset(ballRadius * 0.32f, ballRadius * 0.32f)
        )

        // Paint splash burst as it lands on the target
        if (t > 0.84f) {
            val impactT = ((t - 0.84f) / 0.16f).coerceIn(0f, 1f)
            val splashAlpha = (1f - impactT * 0.75f).coerceIn(0f, 1f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(startColor.copy(alpha = splashAlpha * 0.7f), endColor.copy(alpha = 0f)),
                    center = end,
                    radius = ballRadius * (1.8f + impactT * 2.6f)
                ),
                radius = ballRadius * (1.8f + impactT * 2.6f),
                center = end
            )
            // Small outward paint droplets on impact
            val dropletAngles = listOf(0.3, 1.4, 2.3, 3.5, 4.4, 5.5)
            dropletAngles.forEachIndexed { idx, angle ->
                val dist = ballRadius * (1.0f + impactT * (2.2f + (idx % 2) * 0.8f))
                val dx = kotlin.math.cos(angle).toFloat() * dist
                val dy = kotlin.math.sin(angle).toFloat() * dist
                drawCircle(
                    color = if (idx % 2 == 0) startColor.copy(alpha = splashAlpha) else endColor.copy(alpha = splashAlpha),
                    radius = (3.5f - (idx % 2) * 1.0f).dp.toPx() * (1f - impactT * 0.4f),
                    center = end + Offset(dx, dy)
                )
            }
        }
    }
}
