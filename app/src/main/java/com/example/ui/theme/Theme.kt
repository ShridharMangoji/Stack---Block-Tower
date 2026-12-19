package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val StackColorScheme = darkColorScheme(
    primary = ArcadeYellow,
    onPrimary = DarkNavy,
    primaryContainer = PrimaryPurple,
    onPrimaryContainer = Color.White,
    secondary = SkyBlue,
    onSecondary = Color.White,
    secondaryContainer = PanelNavy,
    onSecondaryContainer = Color.White,
    tertiary = ArcadeGreen,
    onTertiary = DarkNavy,
    background = EndlessTop,
    onBackground = Color.White,
    surface = PanelNavy,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF313F92),
    onSurfaceVariant = Color(0xFFDDE3FF),
    outline = Color(0x55FFFFFF),
    error = ArcadeOrange,
    onError = Color.White,
)

private val StackShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun StackBlockTowerTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = StackColorScheme,
        typography = AppTypography,
        shapes = StackShapes,
        content = content,
    )
}
