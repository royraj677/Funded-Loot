package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FundedLootDarkColorScheme = darkColorScheme(
    primary = EmeraldLoot,
    onPrimary = ObsidianBg,
    primaryContainer = EmeraldDim,
    onPrimaryContainer = EmeraldLoot,
    secondary = CyanSignal,
    onSecondary = ObsidianBg,
    secondaryContainer = CyanDim,
    onSecondaryContainer = CyanSignal,
    tertiary = GoldAmber,
    onTertiary = ObsidianBg,
    tertiaryContainer = GoldDim,
    onTertiaryContainer = GoldAmber,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = CharcoalSurface,
    onSurface = TextPrimary,
    surfaceVariant = CardSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = SidebarSurface,
    surfaceContainer = CharcoalSurface,
    surfaceContainerHigh = CardSurface,
    surfaceContainerHighest = ElevatedCardSurface,
    outline = BorderSubtle,
    outlineVariant = BorderHighlight,
    error = CrimsonAlert,
    onError = TextPrimary,
    errorContainer = CrimsonDim,
    onErrorContainer = CrimsonAlert
)

val FundedLootShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun FundedLootTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FundedLootDarkColorScheme,
        typography = FundedLootTypography,
        shapes = FundedLootShapes,
        content = content
    )
}
