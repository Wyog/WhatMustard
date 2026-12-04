package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = MustardGold,
    onPrimary = EspressoInk,
    primaryContainer = MustardSoft,
    onPrimaryContainer = EspressoInk,
    secondary = SignalMint,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD7F7F3),
    onSecondaryContainer = Color(0xFF063A35),
    tertiary = TangyCoral,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE1DA),
    onTertiaryContainer = Color(0xFF5A1506),
    background = CreamSurface,
    onBackground = EspressoInk,
    surface = CreamSurface,
    onSurface = EspressoInk,
    surfaceVariant = CreamElevated,
    onSurfaceVariant = EspressoMuted,
    outline = Color(0xFFD9CBA8),
    surfaceContainerLow = CreamElevated,
    surfaceContainer = Color(0xFFFFF1C7),
    surfaceContainerHigh = MustardSoft
)

private val DarkColors = darkColorScheme(
    primary = MustardGold,
    onPrimary = EspressoInk,
    primaryContainer = Color(0xFF4A3800),
    onPrimaryContainer = MustardLight,
    secondary = SignalMint,
    onSecondary = Color(0xFF002925),
    secondaryContainer = Color(0xFF0B4640),
    onSecondaryContainer = Color(0xFFB3F7EF),
    tertiary = TangyCoral,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF5C1E10),
    onTertiaryContainer = Color(0xFFFFD8CF),
    background = DarkBg,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkElevated,
    onSurfaceVariant = DarkTextMuted,
    outline = Color(0xFF473E2D),
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkElevated,
    surfaceContainerHigh = Color(0xFF362D1E)
)

private val WhatmustardShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun WhatmustardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        shapes = WhatmustardShapes,
        content = content
    )
}
