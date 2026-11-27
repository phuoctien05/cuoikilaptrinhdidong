package com.autoshop.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AutoShopColorScheme = lightColorScheme(
    primary = AutoShopNavy,
    onPrimary = Color.White,
    primaryContainer = AutoShopNavyContainer,
    onPrimaryContainer = AutoShopNavy,
    secondary = AutoShopBlue,
    onSecondary = Color.White,
    secondaryContainer = AutoShopBlueContainer,
    onSecondaryContainer = AutoShopNavy,
    background = AutoShopBackground,
    onBackground = AutoShopText,
    surface = AutoShopSurface,
    onSurface = AutoShopText,
    surfaceVariant = AutoShopBackground,
    onSurfaceVariant = AutoShopSecondaryText,
    outline = AutoShopOutline,
    error = AutoShopError,
    onError = Color.White
)

@Composable
fun AutoShopTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AutoShopColorScheme,
        typography = AutoShopTypography,
        shapes = AutoShopShapes,
        content = content
    )
}
