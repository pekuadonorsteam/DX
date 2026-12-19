package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PekuaLightColorScheme = lightColorScheme(
    primary = CrimsonPrimary,
    onPrimary = Color.White,
    primaryContainer = CrimsonContainer,
    onPrimaryContainer = CrimsonDark,
    secondary = CallGreen,
    onSecondary = Color.White,
    secondaryContainer = CallGreenSoft,
    onSecondaryContainer = CallGreenDark,
    tertiary = InkSecondary,
    onTertiary = Color.White,
    background = CanvasBackground,
    onBackground = InkPrimary,
    surface = SurfaceWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = InkSecondary,
    outline = CardBorder,
    outlineVariant = Color(0xFFF1F5F9),
    error = CrimsonDark,
    onError = Color.White,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonDark,
)

private val PekuaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PekuaBloodDonorTheme(
    content: @Composable () -> Unit,
) {
    // Always preserve the clean red-and-white visual hierarchy matching the reference screenshot
    MaterialTheme(
        colorScheme = PekuaLightColorScheme,
        typography = AppTypography,
        shapes = PekuaShapes,
        content = content,
    )
}
