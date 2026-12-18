package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = PureWhite,
    primaryContainer = NavyContainer,
    onPrimaryContainer = OnNavyContainer,
    secondary = SlateSecondary,
    onSecondary = PureWhite,
    secondaryContainer = SlateContainer,
    onSecondaryContainer = OnSlateContainer,
    tertiary = GoldAccent,
    onTertiary = NavyDeep,
    tertiaryContainer = GoldSoftContainer,
    onTertiaryContainer = OnGoldContainer,
    background = IvoryBackground,
    onBackground = TextPrimary,
    surface = PureWhite,
    onSurface = TextPrimary,
    surfaceVariant = SoftSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = OutlineSubtle,
    error = StatusError,
    onError = PureWhite,
    errorContainer = StatusErrorContainer,
    onErrorContainer = StatusError
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = NavyDeep,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = PureWhite,
    secondary = GoldBright,
    onSecondary = NavyDeep,
    secondaryContainer = NavySurface,
    onSecondaryContainer = GoldSoftContainer,
    tertiary = GoldBright,
    onTertiary = NavyDeep,
    tertiaryContainer = OnGoldContainer,
    onTertiaryContainer = GoldSoftContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = SlateSecondary,
    error = StatusErrorContainer,
    onError = StatusError
)

val BharatLegalShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BharatLegalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Use our intentional Navy, White, and Gold legal identity rather than overriding with wallpaper dynamicColor
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BharatLegalTypography,
        shapes = BharatLegalShapes,
        content = content
    )
}
