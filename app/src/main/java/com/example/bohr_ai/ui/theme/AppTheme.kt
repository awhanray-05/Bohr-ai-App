package com.example.bohr_ai.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bohr_ai.data.ThemeMode

private val BrandPurple = Color(0xFF7F77DD)
private val BrandTeal = Color(0xFF1D9E75)
private val BrandAmber = Color(0xFFEF9F27)
private val DarkSurface = Color(0xFF12131A)
private val DarkBackground = Color(0xFF0B0C12)

private val LightColors = lightColorScheme(
    primary = BrandPurple,
    onPrimary = Color.White,
    secondary = BrandTeal,
    onSecondary = Color.White,
    tertiary = BrandAmber,
    onTertiary = Color.Black,
    background = Color(0xFFF7F6FF),
    surface = Color.White,
    onSurface = Color(0xFF1B1B1F)
)

private val DarkColors = darkColorScheme(
    primary = BrandPurple,
    onPrimary = Color.Black,
    secondary = BrandTeal,
    onSecondary = Color.Black,
    tertiary = BrandAmber,
    onTertiary = Color.Black,
    background = DarkBackground,
    surface = DarkSurface,
    onSurface = Color(0xFFE7E1EE)
)

@Composable
fun AppTheme(
    content: @Composable () -> Unit
) {
    val viewModel: ThemeViewModel = hiltViewModel()
    val themeState by viewModel.themeState.collectAsStateWithLifecycle()
    val darkTheme = when (themeState.mode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = resolveColorScheme(
        darkTheme = darkTheme,
        dynamicColor = themeState.dynamicColor
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
private fun resolveColorScheme(
    darkTheme: Boolean,
    dynamicColor: Boolean
): ColorScheme {
    val context = LocalContext.current
    return if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        if (darkTheme) DarkColors else LightColors
    }
}
