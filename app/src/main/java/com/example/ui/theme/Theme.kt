package com.example.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = RoyalBlue,
    secondary = AccentGold,
    tertiary = EmeraldGreen,
    background = Navy950,
    surface = DeepNavy,
    onPrimary = Color.White,
    onSecondary = Navy950,
    onBackground = OffWhite,
    onSurface = OffWhite,
    error = CoralRed,
    outlineVariant = BorderSlate,
    surfaceVariant = DarkSlate
)

private val LightColorScheme = lightColorScheme(
    primary = RoyalBlue,
    secondary = AccentGold,
    tertiary = EmeraldGreen,
    background = OffWhite,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = DarkSlate,
    onBackground = DeepNavy,
    onSurface = DeepNavy,
    error = CoralRed,
    outlineVariant = LightSlate,
    surfaceVariant = OffWhite
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Enforce our custom brand colors instead of random device wall tints
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

// ==================== Frosted Glass Custom Modifier ====================
fun androidx.compose.ui.Modifier.frostedGlass(
    shape: androidx.compose.ui.graphics.Shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
    borderAlpha: Float = 0.15f,
    backgroundAlpha: Float = 0.08f,
    shadowElevation: androidx.compose.ui.unit.Dp = 0.dp
): androidx.compose.ui.Modifier = this
    .shadow(
        elevation = shadowElevation,
        shape = shape,
        clip = false,
        ambientColor = Color.Black.copy(alpha = 0.25f),
        spotColor = Color.Black.copy(alpha = 0.25f)
    )
    .background(
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = backgroundAlpha + 0.04f),
                Color.White.copy(alpha = backgroundAlpha)
            )
        ),
        shape = shape
    )
    .border(
        width = 1.dp,
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = borderAlpha + 0.05f),
                Color.White.copy(alpha = borderAlpha - 0.05f)
            )
        ),
        shape = shape
    )
