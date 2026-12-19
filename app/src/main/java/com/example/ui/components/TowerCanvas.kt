package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import com.example.data.model.GraphicsQuality
import com.example.game.GameFrameState
import com.example.ui.theme.DarkNavy
import kotlin.math.sin

@Composable
fun TowerGameCanvas(
    state: GameFrameState,
    quality: GraphicsQuality,
    effectId: String,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val playHalfW = w * 0.42f
        val centerScreenX = w * 0.5f
        val blockHeightPx = (w * 0.118f).coerceIn(34f, 64f)
        val depthX = blockHeightPx * 0.24f
        val depthY = blockHeightPx * 0.24f
        val baseScreenY = h * 0.80f

        val shakeAmp = state.screenShake * 18f
        val shakeX = if (shakeAmp > 0.2f) sin(System.nanoTime() / 16_000_000.0).toFloat() * shakeAmp else 0f
        val shakeY = if (shakeAmp > 0.2f) sin(System.nanoTime() / 12_000_000.0 + 1.4).toFloat() * shakeAmp * 0.6f else 0f

        fun toScreenY(levelY: Float): Float {
            return baseScreenY - (levelY - state.cameraY) * blockHeightPx
        }

        translate(left = shakeX, top = shakeY) {
            // Draw pedestal platform below block 0
            val pedTop = toScreenY(0f) + blockHeightPx * 0.02f
            if (pedTop < h + 160f) {
                val pedW = playHalfW * 1.65f
                val pedLeft = centerScreenX - pedW / 2f
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF283470), DarkNavy),
                        startY = pedTop,
                        endY = pedTop + blockHeightPx * 1.3f,
                    ),
                    topLeft = Offset(pedLeft, pedTop),
                    size = Size(pedW, blockHeightPx * 2.2f),
                    cornerRadius = CornerRadius(14f, 14f),
                )
                val pedCapTop = Path().apply {
                    moveTo(pedLeft - 14f, pedTop)
                    lineTo(pedLeft + depthX, pedTop - depthY)
                    lineTo(pedLeft + pedW + depthX + 14f, pedTop - depthY)
                    lineTo(pedLeft + pedW + 14f, pedTop)
                    close()
                }
                drawPath(pedCapTop, color = Color(0xFF3E4FA1))
            }

            // Draw placed stack blocks from bottom to top
            state.stack.forEach { block ->
                val bottomY = toScreenY(block.levelIndex.toFloat())
                val topY = bottomY - blockHeightPx
                if (topY < h + blockHeightPx && bottomY > -blockHeightPx * 2f) {
                    val bw = block.width * playHalfW * 2f
                    val left = centerScreenX + block.centerX * playHalfW - bw / 2f
                    drawGlossyBlock(
                        left = left,
                        top = topY,
                        width = bw,
                        height = blockHeightPx,
                        depthX = depthX,
                        depthY = depthY,
                        color = block.color,
                        isPerfect = block.isPerfect,
                        highQuality = quality != GraphicsQuality.LOW,
                    )
                }
            }

            // Perfect stack expanding shockwave ring
            if (state.perfectRingProgress < 0.99f) {
                val topY = toScreenY(state.perfectRingY)
                val ringW = playHalfW * (0.9f + state.perfectRingProgress * 0.95f)
                val alpha = (1f - state.perfectRingProgress) * 0.85f
                val ringColor = if (effectId == "nova_ring") Color(0xFF29C2FF) else Color(0xFFFFE169)
                drawOval(
                    color = ringColor.copy(alpha = alpha),
                    topLeft = Offset(centerScreenX - ringW / 2f, topY - blockHeightPx * 0.3f),
                    size = Size(ringW, blockHeightPx * 0.6f),
                    style = Stroke(width = 6f * (1f - state.perfectRingProgress * 0.5f)),
                )
            }

            // Falling sliced pieces
            state.fallingPieces.forEach { piece ->
                val bottomY = toScreenY(piece.y)
                val topY = bottomY - blockHeightPx
                val bw = piece.width * playHalfW * 2f
                val left = centerScreenX + piece.x * playHalfW - bw / 2f
                rotate(
                    degrees = piece.rotationDeg,
                    pivot = Offset(left + bw / 2f, topY + blockHeightPx / 2f),
                ) {
                    drawGlossyBlock(
                        left = left,
                        top = topY,
                        width = bw,
                        height = blockHeightPx,
                        depthX = depthX * 0.7f,
                        depthY = depthY * 0.7f,
                        color = piece.color.copy(alpha = piece.alpha),
                        isPerfect = false,
                        highQuality = false,
                    )
                }
            }

            // Dashed horizontal alignment guide line above tower (like mockup panel 3)
            if (!state.isGameOver && !state.isLevelComplete) {
                val guideLevel = (state.stack.lastOrNull()?.levelIndex ?: 0) + 1.0f
                val guideY = toScreenY(guideLevel) - blockHeightPx * 0.16f
                drawLine(
                    color = Color.White.copy(alpha = 0.58f),
                    start = Offset(w * 0.14f, guideY),
                    end = Offset(w * 0.86f, guideY),
                    strokeWidth = 3.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), 0f),
                )

                // Moving active block slightly above guide line with subtle vertical drop motion streaks
                val activeBottomY = toScreenY(guideLevel + 1.35f)
                val activeTopY = activeBottomY - blockHeightPx
                val bw = state.activeBlockWidth * playHalfW * 2f
                val left = centerScreenX + state.activeBlockX * playHalfW - bw / 2f

                // Motion streaks above moving block
                if (quality != GraphicsQuality.LOW) {
                    for (i in 0..3) {
                        val sx = left + bw * (0.18f + i * 0.21f)
                        val streakH = blockHeightPx * (1.8f + (i % 2) * 0.7f)
                        drawLine(
                            brush = Brush.verticalGradient(
                                listOf(Color.Transparent, Color.White.copy(alpha = 0.28f)),
                                startY = activeTopY - streakH,
                                endY = activeTopY,
                            ),
                            start = Offset(sx, activeTopY - streakH),
                            end = Offset(sx, activeTopY - 4f),
                            strokeWidth = 3f,
                        )
                    }
                }

                drawGlossyBlock(
                    left = left,
                    top = activeTopY,
                    width = bw,
                    height = blockHeightPx,
                    depthX = depthX,
                    depthY = depthY,
                    color = state.activeBlockColor,
                    isPerfect = false,
                    highQuality = quality != GraphicsQuality.LOW,
                )
            }

            // Spark particles
            state.particles.forEach { p ->
                val px = centerScreenX + p.x * playHalfW
                val py = toScreenY(p.y)
                val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
                drawCircle(
                    color = p.color.copy(alpha = alpha),
                    radius = p.size * (0.6f + alpha * 0.6f),
                    center = Offset(px, py),
                )
            }

            // Floating score/combo callouts
            state.callouts.forEach { c ->
                val alpha = (c.life / c.maxLife).coerceIn(0f, 1f)
                val cy = toScreenY(c.towerY)
                drawContext.canvas.nativeCanvas.apply {
                    val textPaint = android.graphics.Paint().apply {
                        isAntiAlias = true
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = 54f
                        typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                        color = android.graphics.Color.argb(
                            (alpha * 255).toInt(),
                            (c.color.red * 255).toInt(),
                            (c.color.green * 255).toInt(),
                            (c.color.blue * 255).toInt(),
                        )
                        setShadowLayer(8f, 0f, 4f, android.graphics.Color.argb((alpha * 200).toInt(), 23, 35, 91))
                    }
                    drawText(c.text, centerScreenX, cy, textPaint)
                    if (c.subText != null) {
                        val subPaint = android.graphics.Paint(textPaint).apply {
                            textSize = 36f
                            color = android.graphics.Color.argb((alpha * 255).toInt(), 255, 255, 255)
                        }
                        drawText(c.subText, centerScreenX, cy + 44f, subPaint)
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawGlossyBlock(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    depthX: Float,
    depthY: Float,
    color: Color,
    isPerfect: Boolean,
    highQuality: Boolean,
) {
    val right = left + width
    val bottom = top + height

    // Right 3D face
    val rightFace = Path().apply {
        moveTo(right, top)
        lineTo(right + depthX, top - depthY)
        lineTo(right + depthX, bottom - depthY)
        lineTo(right, bottom)
        close()
    }
    drawPath(rightFace, color = darkenColor(color, 0.28f))

    // Top 3D face
    val topFace = Path().apply {
        moveTo(left, top)
        lineTo(left + depthX, top - depthY)
        lineTo(right + depthX, top - depthY)
        lineTo(right, top)
        close()
    }
    drawPath(topFace, color = lightenColor(color, 0.26f))

    // Front glossy face
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(lightenColor(color, 0.12f), color, darkenColor(color, 0.12f)),
            startY = top,
            endY = bottom,
        ),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(6f, 6f),
    )

    if (highQuality) {
        // Specular top sheen line
        drawLine(
            color = Color.White.copy(alpha = if (isPerfect) 0.72f else 0.42f),
            start = Offset(left + 5f, top + 3.5f),
            end = Offset(right - 5f, top + 3.5f),
            strokeWidth = 3f,
        )
        // Subtle shadow seam on bottom
        drawLine(
            color = Color.Black.copy(alpha = 0.18f),
            start = Offset(left + 3f, bottom - 2f),
            end = Offset(right - 3f, bottom - 2f),
            strokeWidth = 2.5f,
        )
    }
}
