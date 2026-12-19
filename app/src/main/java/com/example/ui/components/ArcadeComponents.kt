package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BackgroundThemeSpec
import com.example.data.model.GraphicsQuality
import com.example.ui.theme.ArcadeYellow
import com.example.ui.theme.ArcadeYellowDark
import com.example.ui.theme.ArcadeYellowLight
import com.example.ui.theme.BalooDisplayFont
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinRim
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.SoftIndigo
import com.example.ui.theme.StarEmpty
import com.example.ui.theme.StarGold

@Composable
fun ArcadeSkyBackdrop(
    theme: BackgroundThemeSpec,
    quality: GraphicsQuality = GraphicsQuality.MEDIUM,
    showCity: Boolean = true,
    showSparkles: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(theme.skyTop, theme.skyMid, theme.skyBottom),
            )
        )

        // Subtle sunlit / cosmic glow halo near upper middle
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(theme.accentGlow.copy(alpha = 0.22f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.28f),
                radius = w * 0.65f,
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.5f, h * 0.28f),
        )

        // Soft puffy clouds
        if (quality != GraphicsQuality.LOW) {
            val cloudAlpha = theme.cloudColor
            drawCloud(Offset(w * 0.14f, h * 0.22f), w * 0.20f, cloudAlpha)
            drawCloud(Offset(w * 0.85f, h * 0.17f), w * 0.22f, cloudAlpha.copy(alpha = cloudAlpha.alpha * 0.85f))
            drawCloud(Offset(w * 0.82f, h * 0.44f), w * 0.16f, cloudAlpha.copy(alpha = cloudAlpha.alpha * 0.65f))
            drawCloud(Offset(w * 0.18f, h * 0.52f), w * 0.18f, cloudAlpha.copy(alpha = cloudAlpha.alpha * 0.55f))
        }

        // Layered skyline silhouette at bottom
        if (showCity) {
            val farHeights = floatArrayOf(0.14f, 0.22f, 0.18f, 0.28f, 0.16f, 0.24f, 0.30f, 0.19f, 0.25f, 0.15f)
            val farW = w / farHeights.size
            farHeights.forEachIndexed { idx, frac ->
                val bh = h * frac
                drawRoundRect(
                    color = theme.cityFar,
                    topLeft = Offset(idx * farW - 2f, h - bh),
                    size = Size(farW + 4f, bh + 12f),
                    cornerRadius = CornerRadius(6f, 6f),
                )
            }
            val nearHeights = floatArrayOf(0.11f, 0.16f, 0.10f, 0.20f, 0.13f, 0.15f, 0.22f, 0.12f, 0.18f, 0.13f, 0.16f, 0.11f)
            val nearW = w / nearHeights.size
            nearHeights.forEachIndexed { idx, frac ->
                val bh = h * frac
                drawRoundRect(
                    color = theme.cityNear,
                    topLeft = Offset(idx * nearW - 1f, h - bh),
                    size = Size(nearW + 3f, bh + 12f),
                    cornerRadius = CornerRadius(5f, 5f),
                )
                // Tiny glowing windows on dark themes
                if (theme.isDark && quality == GraphicsQuality.HIGH && idx % 2 == 0) {
                    drawRect(
                        color = theme.accentGlow.copy(alpha = 0.28f),
                        topLeft = Offset(idx * nearW + nearW * 0.35f, h - bh + 22f),
                        size = Size(nearW * 0.16f, 10f),
                    )
                    drawRect(
                        color = theme.accentGlow.copy(alpha = 0.22f),
                        topLeft = Offset(idx * nearW + nearW * 0.58f, h - bh + 44f),
                        size = Size(nearW * 0.16f, 10f),
                    )
                }
            }
        }

        if (showSparkles) {
            val stars = listOf(
                Triple(0.16f, 0.18f, 7f),
                Triple(0.84f, 0.24f, 8f),
                Triple(0.24f, 0.38f, 5f),
                Triple(0.78f, 0.42f, 6f),
                Triple(0.12f, 0.56f, 10f),
                Triple(0.88f, 0.58f, 11f),
                Triple(0.32f, 0.14f, 4f),
                Triple(0.68f, 0.13f, 5f),
            )
            stars.forEachIndexed { idx, (fx, fy, sz) ->
                val c = if (idx % 2 == 0) ArcadeYellowLight else Color(0xFFFF7A3E)
                rotate(45f, pivot = Offset(w * fx, h * fy)) {
                    drawRoundRect(
                        color = c.copy(alpha = 0.85f),
                        topLeft = Offset(w * fx - sz, h * fy - sz),
                        size = Size(sz * 2, sz * 2),
                        cornerRadius = CornerRadius(3f, 3f),
                    )
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCloud(
    center: Offset,
    width: Float,
    color: Color,
) {
    val r = width * 0.28f
    drawCircle(color = color, radius = r, center = Offset(center.x - r * 0.9f, center.y + r * 0.15f))
    drawCircle(color = color, radius = r * 1.25f, center = Offset(center.x, center.y - r * 0.1f))
    drawCircle(color = color, radius = r * 0.95f, center = Offset(center.x + r * 0.95f, center.y + r * 0.18f))
    drawRoundRect(
        color = color,
        topLeft = Offset(center.x - r * 1.7f, center.y),
        size = Size(r * 3.4f, r * 1.1f),
        cornerRadius = CornerRadius(r * 0.6f, r * 0.6f),
    )
}

@Composable
fun GlossyPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    isPrimaryYellow: Boolean = false,
    height: Dp = 56.dp,
    fontSize: TextUnit = 21.sp,
    testTag: String = "",
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val lipHeight by animateDpAsState(
        targetValue = if (pressed) 1.dp else 5.dp,
        animationSpec = spring(stiffness = 700f),
        label = "lip",
    )
    val topGradient = if (isPrimaryYellow) {
        listOf(ArcadeYellowLight, ArcadeYellow)
    } else {
        listOf(SoftIndigo, PrimaryPurple)
    }
    val bottomLipColor = if (isPrimaryYellow) ArcadeYellowDark else DeepPurple
    val contentColor = if (isPrimaryYellow) DarkNavy else Color.White

    Box(
        modifier = modifier
            .height(height + 5.dp)
            .clip(RoundedCornerShape(50))
            .background(bottomLipColor)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = (5.dp - lipHeight))
                .clip(RoundedCornerShape(50))
                .background(Brush.verticalGradient(topGradient))
                .border(
                    width = 1.5.dp,
                    color = Color.White.copy(alpha = if (isPrimaryYellow) 0.55f else 0.25f),
                    shape = RoundedCornerShape(50),
                ),
            contentAlignment = Alignment.Center,
        ) {
            // Subtle top specular highlight
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 20.dp, vertical = 4.dp)
                    .fillMaxWidth()
                    .height(height * 0.30f)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = if (isPrimaryYellow) 0.32f else 0.16f))
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 20.dp),
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(if (isPrimaryYellow) 28.dp else 22.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    color = contentColor,
                    fontFamily = BalooDisplayFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = fontSize,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun RoundHeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = Color.White,
    containerColor: Color = Color(0x4DFFFFFF),
    testTag: String = "",
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = containerColor,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .shadow(4.dp, CircleShape, ambientColor = DarkNavy)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .semantics { this.contentDescription = contentDescription },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(25.dp),
            )
        }
    }
}

@Composable
fun CoinPill(
    coins: Int,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val clickMod = if (onClick != null) {
        Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
    } else {
        Modifier
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(DarkNavy.copy(alpha = 0.72f))
            .border(1.5.dp, CoinGold.copy(alpha = 0.6f), RoundedCornerShape(50))
            .then(clickMod)
            .padding(start = 6.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(ArcadeYellowLight, CoinGold)))
                .border(2.dp, CoinRim, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "$",
                color = Color(0xFF9C5E00),
                fontFamily = BalooDisplayFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
            )
        }
        Spacer(Modifier.width(6.dp))
        Text(
            text = coins.toString(),
            color = Color.White,
            fontFamily = BalooDisplayFont,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
        )
    }
}

@Composable
fun StackLogoTitle(
    titleSize: TextUnit = 54.sp,
    subtitleSize: TextUnit = 21.sp,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(contentAlignment = Alignment.Center) {
            // Thick dark navy outline stroke
            Text(
                text = "Stack",
                style = TextStyle(
                    fontFamily = BalooDisplayFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = titleSize,
                    drawStyle = Stroke(width = 16f, join = StrokeJoin.Round),
                ),
                color = DarkNavy,
            )
            Text(
                text = "Stack",
                style = TextStyle(
                    fontFamily = BalooDisplayFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = titleSize,
                ),
                color = Color.White,
            )
        }
        Box(
            modifier = Modifier
                .offset(y = (-10).dp)
                .shadow(6.dp, RoundedCornerShape(50))
                .clip(RoundedCornerShape(50))
                .background(DarkNavy)
                .padding(horizontal = 14.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "- Block Tower -",
                color = ArcadeYellow,
                fontFamily = BalooDisplayFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = subtitleSize,
            )
        }
    }
}

@Composable
fun StarBadgeRow(
    earned: Int,
    total: Int = 3,
    starSize: Dp = 18.dp,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(total) { index ->
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = if (index < earned) StarGold else StarEmpty,
                modifier = Modifier.size(starSize),
            )
        }
    }
}

/**
 * Decorative glossy 3D stacked block tower used on Splash, Main Menu, and Endless Mode screens.
 */
@Composable
fun BlockStackIllustration(
    colors: List<Color>,
    blockCount: Int = 6,
    tiltPattern: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val baseY = h * 0.90f
        val blockH = (h * 0.72f) / blockCount
        val depth = blockH * 0.42f

        // Action sparkle lines around top block
        if (tiltPattern) {
            val rayColor = Color.White.copy(alpha = 0.85f)
            drawLine(rayColor, Offset(w * 0.14f, h * 0.28f), Offset(w * 0.24f, h * 0.34f), strokeWidth = 5f)
            drawLine(rayColor, Offset(w * 0.11f, h * 0.37f), Offset(w * 0.22f, h * 0.39f), strokeWidth = 5f)
        }

        // Pedestal
        val pedW = w * 0.72f
        val pedLeft = (w - pedW) / 2f
        drawRoundRect(
            color = DarkNavy.copy(alpha = 0.8f),
            topLeft = Offset(pedLeft, baseY),
            size = Size(pedW, h * 0.08f),
            cornerRadius = CornerRadius(10f, 10f),
        )

        for (i in 0 until blockCount) {
            val widthFrac = 0.62f - (i * 0.045f)
            val bw = w * widthFrac
            val xOffset = if (tiltPattern) {
                when (i % 3) {
                    0 -> 0f
                    1 -> -w * 0.03f
                    else -> w * 0.035f
                }
            } else {
                0f
            }
            val cx = w / 2f + xOffset
            val yTop = baseY - (i + 1) * blockH
            val angle = if (tiltPattern) {
                when (i % 3) {
                    1 -> -2.2f
                    2 -> 2.4f
                    else -> 0f
                }
            } else 0f

            val baseColor = colors[i % colors.size]
            val topColor = lightenColor(baseColor, 0.28f)
            val sideColor = darkenColor(baseColor, 0.26f)

            rotate(angle, pivot = Offset(cx, yTop + blockH / 2f)) {
                val left = cx - bw / 2f
                val right = cx + bw / 2f

                // Right bevel face
                val rightFace = Path().apply {
                    moveTo(right, yTop)
                    lineTo(right + depth * 0.45f, yTop - depth * 0.35f)
                    lineTo(right + depth * 0.45f, yTop + blockH - depth * 0.35f)
                    lineTo(right, yTop + blockH)
                    close()
                }
                drawPath(rightFace, color = sideColor)

                // Top glossy face
                val topFace = Path().apply {
                    moveTo(left, yTop)
                    lineTo(left + depth * 0.45f, yTop - depth * 0.35f)
                    lineTo(right + depth * 0.45f, yTop - depth * 0.35f)
                    lineTo(right, yTop)
                    close()
                }
                drawPath(topFace, color = topColor)

                // Front face
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(lightenColor(baseColor, 0.08f), baseColor, darkenColor(baseColor, 0.10f)),
                        startY = yTop,
                        endY = yTop + blockH,
                    ),
                    topLeft = Offset(left, yTop),
                    size = Size(bw, blockH + 1f),
                    cornerRadius = CornerRadius(6f, 6f),
                )

                // Crisp glossy highlight line
                drawLine(
                    color = Color.White.copy(alpha = 0.48f),
                    start = Offset(left + 6f, yTop + 4f),
                    end = Offset(right - 6f, yTop + 4f),
                    strokeWidth = 3f,
                )
            }
        }
    }
}

@Composable
fun SingleBlockPreview(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val side = minOf(w, h) * 0.62f
        val cx = w / 2f
        val cy = h * 0.54f
        val dx = side * 0.46f
        val dy = side * 0.28f
        val bh = side * 0.50f

        // Top diamond
        val topPath = Path().apply {
            moveTo(cx, cy - dy)
            lineTo(cx + dx, cy)
            lineTo(cx, cy + dy)
            lineTo(cx - dx, cy)
            close()
        }
        drawPath(topPath, color = lightenColor(color, 0.28f))

        // Left face
        val leftPath = Path().apply {
            moveTo(cx - dx, cy)
            lineTo(cx, cy + dy)
            lineTo(cx, cy + dy + bh)
            lineTo(cx - dx, cy + bh)
            close()
        }
        drawPath(leftPath, color = color)

        // Right face
        val rightPath = Path().apply {
            moveTo(cx + dx, cy)
            lineTo(cx, cy + dy)
            lineTo(cx, cy + dy + bh)
            lineTo(cx + dx, cy + bh)
            close()
        }
        drawPath(rightPath, color = darkenColor(color, 0.26f))

        // Glossy ridge highlight
        drawLine(
            color = Color.White.copy(alpha = 0.62f),
            start = Offset(cx - dx + 4f, cy + 2f),
            end = Offset(cx, cy + dy),
            strokeWidth = 3f,
        )
    }
}

fun lightenColor(color: Color, factor: Float): Color {
    return Color(
        red = (color.red + (1f - color.red) * factor).coerceIn(0f, 1f),
        green = (color.green + (1f - color.green) * factor).coerceIn(0f, 1f),
        blue = (color.blue + (1f - color.blue) * factor).coerceIn(0f, 1f),
        alpha = color.alpha,
    )
}

fun darkenColor(color: Color, factor: Float): Color {
    return Color(
        red = (color.red * (1f - factor)).coerceIn(0f, 1f),
        green = (color.green * (1f - factor)).coerceIn(0f, 1f),
        blue = (color.blue * (1f - factor)).coerceIn(0f, 1f),
        alpha = color.alpha,
    )
}
