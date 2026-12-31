package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val GreenifyColorScheme = darkColorScheme(
    primary = LimeElectric,
    onPrimary = LimeInk,
    primaryContainer = EmeraldSurfaceBright,
    onPrimaryContainer = LimeTextPrimary,
    secondary = EmeraldMint,
    onSecondary = LimeInk,
    secondaryContainer = EmeraldSurfaceHigh,
    onSecondaryContainer = LimeTextPrimary,
    tertiary = CinemaSage,
    onTertiary = LimeInk,
    background = EmeraldBackground,
    onBackground = LimeTextPrimary,
    surface = EmeraldSurface,
    onSurface = LimeTextPrimary,
    surfaceVariant = EmeraldSurfaceHigh,
    onSurfaceVariant = LimeTextSoft,
    outline = EmeraldBorder,
    outlineVariant = EmeraldBorderSubtle,
    error = CoralAlert,
    onError = LimeInk
)

val GreenifyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun GreenifyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GreenifyColorScheme,
        typography = Typography,
        shapes = GreenifyShapes,
        content = content
    )
}
