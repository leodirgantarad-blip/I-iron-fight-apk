package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val IronFightColorScheme = darkColorScheme(
    primary = UiGold,
    onPrimary = UiShadow,
    primaryContainer = UiMediumBrown,
    onPrimaryContainer = UiWhite,
    secondary = EarthMid,
    onSecondary = UiShadow,
    secondaryContainer = UiDarkBrown,
    onSecondaryContainer = UiCream,
    tertiary = WaterMid,
    onTertiary = UiShadow,
    background = UiShadow,
    onBackground = UiCream,
    surface = UiDarkBrown,
    onSurface = UiCream,
    surfaceVariant = UiMediumBrown,
    onSurfaceVariant = UiCream,
    outline = UiGold,
    error = UiBloodRed,
    onError = UiWhite
)

private val PixelShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(3.dp),
    medium = RoundedCornerShape(4.dp),
    large = RoundedCornerShape(6.dp),
    extraLarge = RoundedCornerShape(8.dp)
)

@Composable
fun IronFightTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = IronFightColorScheme,
        typography = IronFightTypography,
        shapes = PixelShapes,
        content = content
    )
}
