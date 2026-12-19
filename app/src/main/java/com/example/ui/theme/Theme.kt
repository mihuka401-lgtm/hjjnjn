package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val GameColorScheme = darkColorScheme(
    primary = EmeraldMine,
    onPrimary = DarkInk,
    primaryContainer = EmeraldDark,
    onPrimaryContainer = WarmCream,
    secondary = AmberGold,
    onSecondary = DarkInk,
    secondaryContainer = AmberDark,
    onSecondaryContainer = WarmCream,
    tertiary = CoralDanger,
    onTertiary = WarmCream,
    tertiaryContainer = CoralDark,
    onTertiaryContainer = WarmCream,
    background = NightIndigo,
    onBackground = WarmCream,
    surface = SlateSurface,
    onSurface = WarmCream,
    surfaceVariant = SlateCard,
    onSurfaceVariant = SoftSlateText,
    outline = SlateCardBorder,
    outlineVariant = SlateCardBorder.copy(alpha = 0.6f)
)

private val GameShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun OtberiPcTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GameColorScheme,
        typography = AppTypography,
        shapes = GameShapes,
        content = content
    )
}
