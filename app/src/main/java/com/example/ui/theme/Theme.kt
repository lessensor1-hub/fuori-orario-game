package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FuoriOrarioLightColorScheme = lightColorScheme(
    primary = RetailCoral,
    onPrimary = PureWhite,
    primaryContainer = RetailCoralSoft,
    onPrimaryContainer = RetailCoralDark,
    secondary = TechBlue,
    onSecondary = PureWhite,
    secondaryContainer = TechBlueSoft,
    onSecondaryContainer = DeepInk,
    tertiary = StealthMint,
    onTertiary = PureWhite,
    tertiaryContainer = StealthMintSoft,
    onTertiaryContainer = DeepInk,
    error = RageFlame,
    onError = PureWhite,
    errorContainer = RageContainer,
    onErrorContainer = RageFlame,
    background = WarmCreamBg,
    onBackground = DeepInk,
    surface = SoftPaperSurface,
    onSurface = DeepInk,
    surfaceVariant = WarmCardTint,
    onSurfaceVariant = SlateInk,
    outline = SoftOutline,
    outlineVariant = SoftOutline
)

val FuoriOrarioShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun FuoriOrarioTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FuoriOrarioLightColorScheme,
        typography = FuoriOrarioTypography,
        shapes = FuoriOrarioShapes,
        content = content
    )
}
