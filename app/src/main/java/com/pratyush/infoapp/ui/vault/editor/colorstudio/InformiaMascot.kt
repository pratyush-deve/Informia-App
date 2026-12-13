package com.pratyush.infoapp.ui.vault.editor.colorstudio

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * Mood state for [InformiaMascot].
 */
enum class MascotMood {
    IDLE,
    EXCITED,
    SHOOTING
}

/**
 * Stylized Informia letter-'i' mascot: the dot forms the expressive head
 * and the vertical pill stem forms the body.
 */
@Composable
fun InformiaMascot(
    mood: MascotMood,
    accentColor: Color,
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "MascotIdle")

    val idleBob by infiniteTransition.animateFloat(
        initialValue = -1.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "MascotBob"
    )

    val blinkPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600),
            repeatMode = RepeatMode.Restart
        ),
        label = "MascotBlink"
    )

    val reactionLift by animateFloatAsState(
        targetValue = when (mood) {
            MascotMood.IDLE -> 0f
            MascotMood.EXCITED -> -5f
            MascotMood.SHOOTING -> 2f
        },
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 420f),
        label = "MascotReactionLift"
    )

    val leanDegrees by animateFloatAsState(
        targetValue = when (mood) {
            MascotMood.IDLE -> 0f
            MascotMood.EXCITED -> 4f
            MascotMood.SHOOTING -> -8f
        },
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 450f),
        label = "MascotLean"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val bodyTop = accentColor.copy(alpha = 0.95f)
    val bodyBottom = primaryColor.copy(alpha = 0.85f)

    Canvas(
        modifier = modifier
            .size(width = 52.dp, height = 82.dp)
            .semantics { contentDescription = "Informia mascot" }
    ) {
        val bobOffset = if (reducedMotion) 0f else idleBob.dp.toPx()
        val liftOffset = if (reducedMotion) 0f else reactionLift.dp.toPx()
        val totalYOffset = bobOffset + liftOffset
        val isBlinking = !reducedMotion && blinkPhase > 0.93f

        val cx = size.width * 0.48f
        val pivot = Offset(cx, size.height * 0.88f)

        rotate(degrees = if (reducedMotion) 0f else leanDegrees, pivot = pivot) {
            // Soft ground shadow
            drawOval(
                color = Color.Black.copy(alpha = 0.28f),
                topLeft = Offset(cx - size.width * 0.28f, size.height * 0.90f),
                size = Size(size.width * 0.56f, size.height * 0.08f)
            )

            // Body (stem of letter 'i')
            val stemWidth = size.width * 0.36f
            val stemHeight = size.height * 0.44f
            val stemLeft = cx - stemWidth / 2f
            val stemTop = size.height * 0.46f + totalYOffset * 0.6f

            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(bodyTop, bodyBottom),
                    startY = stemTop,
                    endY = stemTop + stemHeight
                ),
                topLeft = Offset(stemLeft, stemTop),
                size = Size(stemWidth, stemHeight),
                cornerRadius = CornerRadius(stemWidth / 2f, stemWidth / 2f)
            )

            // Gloss highlight on stem
            drawRoundRect(
                color = Color.White.copy(alpha = 0.22f),
                topLeft = Offset(stemLeft + stemWidth * 0.16f, stemTop + stemHeight * 0.10f),
                size = Size(stemWidth * 0.22f, stemHeight * 0.68f),
                cornerRadius = CornerRadius(stemWidth * 0.11f, stemWidth * 0.11f)
            )

            // Little arm reaching toward cannon
            val armStart = Offset(stemLeft + stemWidth * 0.85f, stemTop + stemHeight * 0.32f)
            val armEnd = Offset(size.width * 0.94f, stemTop + stemHeight * 0.44f)
            drawLine(
                color = bodyTop,
                start = armStart,
                end = armEnd,
                strokeWidth = size.width * 0.11f,
                cap = StrokeCap.Round
            )

            // Head (dot of letter 'i')
            val headRadius = size.width * 0.30f
            val headCenter = Offset(cx, size.height * 0.24f + totalYOffset)

            // Subtle outer glow around head
            drawCircle(
                color = accentColor.copy(alpha = 0.22f),
                radius = headRadius * 1.18f,
                center = headCenter
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, Color(0xFFE6ECFF)),
                    center = headCenter - Offset(headRadius * 0.25f, headRadius * 0.30f),
                    radius = headRadius * 1.4f
                ),
                radius = headRadius,
                center = headCenter
            )

            // Dark visor/face plate inside the dot
            val visorRadius = headRadius * 0.74f
            drawCircle(
                color = Color(0xFF151929),
                radius = visorRadius,
                center = headCenter + Offset(headRadius * 0.06f, 0f)
            )

            // Expressive eyes
            val eyeY = headCenter.y - visorRadius * 0.04f
            val leftEyeX = headCenter.x - visorRadius * 0.24f
            val rightEyeX = headCenter.x + visorRadius * 0.34f
            val eyeColor = Color(0xFF8BE9FD)

            if (mood == MascotMood.EXCITED || mood == MascotMood.SHOOTING) {
                // Happy curved ^ ^ eyes
                val eyeW = visorRadius * 0.24f
                val eyeH = visorRadius * 0.18f
                listOf(leftEyeX, rightEyeX).forEach { ex ->
                    val arcPath = Path().apply {
                        moveTo(ex - eyeW, eyeY + eyeH * 0.4f)
                        quadraticTo(ex, eyeY - eyeH, ex + eyeW, eyeY + eyeH * 0.4f)
                    }
                    drawPath(
                        path = arcPath,
                        color = eyeColor,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            } else if (isBlinking) {
                val eyeW = visorRadius * 0.22f
                listOf(leftEyeX, rightEyeX).forEach { ex ->
                    drawLine(
                        color = eyeColor,
                        start = Offset(ex - eyeW, eyeY),
                        end = Offset(ex + eyeW, eyeY),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            } else {
                val eyeR = visorRadius * 0.14f
                listOf(leftEyeX, rightEyeX).forEach { ex ->
                    drawCircle(color = eyeColor, radius = eyeR, center = Offset(ex, eyeY))
                    drawCircle(
                        color = Color.White,
                        radius = eyeR * 0.4f,
                        center = Offset(ex - eyeR * 0.25f, eyeY - eyeR * 0.25f)
                    )
                }
            }

            // Excitement spark lines above head when reacting
            if (mood == MascotMood.EXCITED && !reducedMotion) {
                val sparkColor = Color(0xFFFFD166)
                listOf(-14f, 0f, 14f).forEach { dx ->
                    val start = Offset(headCenter.x + dx.dp.toPx() * 0.5f, headCenter.y - headRadius * 1.25f)
                    val end = Offset(headCenter.x + dx.dp.toPx() * 0.85f, headCenter.y - headRadius * 1.55f)
                    drawLine(
                        color = sparkColor,
                        start = start,
                        end = end,
                        strokeWidth = 1.8.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}
