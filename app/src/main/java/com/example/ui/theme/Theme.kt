package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AsiaDarkColorScheme = darkColorScheme(
    primary = CrimsonRed,
    onPrimary = PureWhite,
    primaryContainer = CrimsonDark,
    onPrimaryContainer = OffWhite,
    secondary = WarmGold,
    onSecondary = PureBlack,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = WarmGold,
    tertiary = OffWhite,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = OffWhite,
    surface = ElevatedDark,
    onSurface = OffWhite,
    surfaceVariant = CharcoalSurface,
    onSurfaceVariant = MutedSlate,
    outline = GraphiteBorder,
    error = CrimsonGlow,
    onError = PureWhite
)

private val AsiaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AsiaAutoSparesTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AsiaDarkColorScheme,
        typography = AsiaTypography,
        shapes = AsiaShapes,
        content = content
    )
}
