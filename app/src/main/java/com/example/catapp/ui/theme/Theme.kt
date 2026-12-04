package com.example.catapp.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// O app tem um visual só (laranja claro e branco), então não usa tema escuro nem cores do sistema.
private val CatColorScheme = lightColorScheme(
    primary = Orange,
    onPrimary = Color.White,
    primaryContainer = OrangeSoft,
    onPrimaryContainer = HomeInk,
    secondary = Color(0xFF9A5B1E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE8CC),
    onSecondaryContainer = HomeInk,
    tertiary = Color(0xFF8A6A3B),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFEFD6),
    onTertiaryContainer = HomeInk,
    background = WarmWhite,
    onBackground = Brown,
    surface = WarmWhite,
    onSurface = Brown,
    surfaceVariant = Color(0xFFFFEBD3),
    onSurfaceVariant = BrownSoft,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFFF8EE),
    surfaceContainer = Cream,
    surfaceContainerHigh = Color(0xFFFFEEDA),
    surfaceContainerHighest = Color(0xFFFFEBD6),
    outline = Color(0xFFC49A66),
    outlineVariant = Color(0xFFEBD3B3),
    inverseSurface = Color(0xFF4A2F1A),
    inverseOnSurface = Cream
)

private val CatShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun CatAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CatColorScheme,
        typography = Typography,
        shapes = CatShapes,
        content = content
    )
}
