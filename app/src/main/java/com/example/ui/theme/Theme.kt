package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val NovyraDarkColorScheme = darkColorScheme(
    primary = NovyraPurplePrimary,
    onPrimary = NovyraBlack,
    primaryContainer = NovyraPurpleContainer,
    onPrimaryContainer = NovyraPurpleLight,
    secondary = NovyraGold,
    onSecondary = NovyraBlack,
    secondaryContainer = NovyraGoldContainer,
    onSecondaryContainer = NovyraGoldLight,
    tertiary = NovyraPink,
    background = NovyraBlack,
    onBackground = NovyraTextPrimary,
    surface = NovyraSurfaceDark,
    onSurface = NovyraTextPrimary,
    surfaceVariant = NovyraCardDark,
    onSurfaceVariant = NovyraTextSecondary,
    outline = NovyraBorder,
    outlineVariant = NovyraBorderGold
)

private val NovyraLightColorScheme = lightColorScheme(
    primary = NovyraPurpleDark,
    onPrimary = NovyraLightSurface,
    primaryContainer = NovyraLightCard,
    onPrimaryContainer = NovyraPurpleDark,
    secondary = NovyraGoldDark,
    onSecondary = NovyraLightSurface,
    secondaryContainer = NovyraGoldContainer,
    onSecondaryContainer = NovyraGoldLight,
    tertiary = NovyraPink,
    background = NovyraLightBg,
    onBackground = NovyraLightText,
    surface = NovyraLightSurface,
    onSurface = NovyraLightText,
    surfaceVariant = NovyraLightCard,
    onSurfaceVariant = NovyraTextMuted,
    outline = NovyraBorder
)

@Composable
fun NovyraTheme(
    darkTheme: Boolean = true, // Default to stunning luxury dark theme
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NovyraDarkColorScheme else NovyraLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = colorScheme.background.toArgb()
                window.navigationBarColor = colorScheme.surface.toArgb()
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
