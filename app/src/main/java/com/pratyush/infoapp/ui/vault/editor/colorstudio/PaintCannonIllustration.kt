package com.pratyush.infoapp.ui.vault.editor.colorstudio

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * Layered Compose Canvas illustration of the paint cannon and paintball box.
 * Reports the barrel muzzle tip in root coordinates via [onMuzzlePositioned].
 */
@Composable
fun PaintCannonIllustration(
    isShooting: Boolean,
    projectileColor: Color,
    onMuzzlePositioned: (Offset) -> Unit,
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = false
) {
    val recoilOffset by animateFloatAsState(
        targetValue = if (isShooting && !reducedMotion) -4f else 0f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 500f),
        label = "CannonRecoil"
    )

    val barrelAimAngle by animateFloatAsState(
        targetValue = if (isShooting && !reducedMotion) -36f else -28f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
        label = "CannonAim"
    )

    val muzzleFlashAlpha by animateFloatAsState(
        targetValue = if (isShooting && !reducedMotion) 0.75f else 0f,
        animationSpec = spring(stiffness = 600f),
        label = "MuzzleFlash"
    )

    Canvas(
        modifier = modifier
            .size(width = 86.dp, height = 84.dp)
            .onGloballyPositioned { coords ->
                val pos = coords.positionInRoot()
                // Barrel muzzle sits near the upper-center-right of the illustration
                onMuzzlePositioned(
                    Offset(
                        x = pos.x + coords.size.width * 0.64f,
                        y = pos.y + coords.size.height * 0.22f
                    )
                )
            }
            .semantics { contentDescription = "Paint cannon and paintball box" }
    ) {
        val w = size.width
        val h = size.height

        // Decorative ambient cloud / base
        drawOval(
            color = Color(0xFF2D2548).copy(alpha = 0.55f),
            topLeft = Offset(w * 0.04f, h * 0.74f),
            size = Size(w * 0.90f, h * 0.20f)
        )

        // Cannon barrel (tilted up toward Attachments)
        val barrelPivot = Offset(w * 0.34f, h * 0.58f)
        rotate(degrees = barrelAimAngle, pivot = barrelPivot) {
            val recoilPx = recoilOffset.dp.toPx()
            val barrelLeft = w * 0.14f + recoilPx
            val barrelTop = h * 0.38f
            val barrelW = w * 0.58f
            val barrelH = h * 0.26f

            // Barrel body
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF7B61FF), Color(0xFF47349A)),
                    startY = barrelTop,
                    endY = barrelTop + barrelH
                ),
                topLeft = Offset(barrelLeft, barrelTop),
                size = Size(barrelW, barrelH),
                cornerRadius = CornerRadius(barrelH * 0.45f, barrelH * 0.45f)
            )

            // Decorative gold band on barrel
            drawRoundRect(
                color = Color(0xFFFFC857),
                topLeft = Offset(barrelLeft + barrelW * 0.28f, barrelTop + 1.dp.toPx()),
                size = Size(barrelW * 0.11f, barrelH - 2.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )

            // Muzzle ring
            val muzzleX = barrelLeft + barrelW - barrelH * 0.22f
            val muzzleCenter = Offset(muzzleX, barrelTop + barrelH / 2f)
            drawOval(
                color = Color(0xFFBFA8FF),
                topLeft = Offset(muzzleCenter.x - barrelH * 0.24f, barrelTop - 1.5.dp.toPx()),
                size = Size(barrelH * 0.48f, barrelH + 3.dp.toPx())
            )
            drawOval(
                color = Color(0xFF1A1433),
                topLeft = Offset(muzzleCenter.x - barrelH * 0.14f, barrelTop + barrelH * 0.16f),
                size = Size(barrelH * 0.28f, barrelH * 0.68f)
            )

            // Muzzle flash glow on fire
            if (muzzleFlashAlpha > 0.01f) {
                drawCircle(
                    color = projectileColor.copy(alpha = muzzleFlashAlpha * 0.6f),
                    radius = barrelH * 0.62f,
                    center = muzzleCenter + Offset(barrelH * 0.28f, 0f)
                )
            }
        }

        // Cannon wheel
        val wheelCenter = Offset(w * 0.34f, h * 0.70f)
        val wheelRadius = h * 0.14f
        drawCircle(
            color = Color(0xFF3A2D6B),
            radius = wheelRadius,
            center = wheelCenter
        )
        drawCircle(
            color = Color(0xFF8C73FF),
            radius = wheelRadius,
            center = wheelCenter,
            style = Stroke(width = 2.dp.toPx())
        )
        drawCircle(
            color = Color(0xFFFFC857),
            radius = wheelRadius * 0.42f,
            center = wheelCenter
        )

        // Paintball box on the right side
        val boxLeft = w * 0.56f
        val boxTop = h * 0.64f
        val boxW = w * 0.36f
        val boxH = h * 0.24f

        // Paintballs peeking out of the box
        val ballRadius = w * 0.058f
        val ballColors = listOf(
            Color(0xFFFF8FAB),
            Color(0xFF72EFDD),
            Color(0xFFFFD166),
            projectileColor
        )
        ballColors.forEachIndexed { idx, color ->
            val bx = boxLeft + boxW * (0.20f + idx * 0.20f)
            val by = boxTop - ballRadius * 0.25f + (if (idx % 2 == 0) 0f else ballRadius * 0.3f)
            drawCircle(color = color, radius = ballRadius, center = Offset(bx, by))
            drawCircle(
                color = Color.White.copy(alpha = 0.45f),
                radius = ballRadius * 0.32f,
                center = Offset(bx - ballRadius * 0.3f, by - ballRadius * 0.3f)
            )
        }

        // Paintbox front
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF5D46A8), Color(0xFF3B2B73)),
                startY = boxTop,
                endY = boxTop + boxH
            ),
            topLeft = Offset(boxLeft, boxTop),
            size = Size(boxW, boxH),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFF9F8BFF).copy(alpha = 0.45f),
            topLeft = Offset(boxLeft, boxTop),
            size = Size(boxW, boxH),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}
