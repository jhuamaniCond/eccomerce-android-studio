package com.example.labtiecomerce.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary          = Brand500,
    onPrimary        = Color.White,
    primaryContainer = Brand100,
    onPrimaryContainer = Brand900,
    secondary        = SlateBlue,
    onSecondary      = Color.White,
    secondaryContainer = Color(0xFFE8EAF6),
    onSecondaryContainer = DeepBlue,
    tertiary         = AccentBlue,
    onTertiary       = Color.White,
    background       = SurfaceLight,
    onBackground     = TextPrimary,
    surface          = CardLight,
    onSurface        = TextPrimary,
    surfaceVariant   = Color(0xFFF5F5F5),
    onSurfaceVariant = TextSecondary,
    outline          = Color(0xFFE0E0E0),
    error            = Error,
    onError          = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary          = Brand300,
    onPrimary        = Color.Black,
    primaryContainer = Brand700,
    onPrimaryContainer = Brand50,
    secondary        = Color(0xFF9FA8DA),
    onSecondary      = Color.Black,
    secondaryContainer = SlateBlue,
    onSecondaryContainer = Color(0xFFE8EAF6),
    tertiary         = Color(0xFFCE93D8),
    onTertiary       = Color.Black,
    background       = SurfaceDark,
    onBackground     = Color(0xFFE8E8E8),
    surface          = CardDark,
    onSurface        = Color(0xFFE8E8E8),
    surfaceVariant   = Color(0xFF2C2C2C),
    onSurfaceVariant = Color(0xFFBBBBBB),
    outline          = Color(0xFF3C3C3C),
    error            = Color(0xFFEF9A9A),
    onError          = Color.Black,
)

@Composable
fun LabTiEcomerceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography  = AppTypography,
        content     = content
    )
}