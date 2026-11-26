package com.endroid.mic.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.endroid.mic.data.ColorPalette
import com.endroid.mic.data.ThemeMode

private data class Seed(val primary: Color, val secondary: Color, val tertiary: Color)

private fun seedFor(palette: ColorPalette): Seed = when (palette) {
    ColorPalette.PURPLE -> Seed(Color(0xFF6750A4), Color(0xFF625B71), Color(0xFF7D5260))
    ColorPalette.BLUE -> Seed(Color(0xFF1565C0), Color(0xFF546E7A), Color(0xFF00838F))
    ColorPalette.GREEN -> Seed(Color(0xFF2E7D32), Color(0xFF558B2F), Color(0xFF00695C))
    ColorPalette.ORANGE -> Seed(Color(0xFFE65100), Color(0xFFF57C00), Color(0xFFBF360C))
    ColorPalette.TEAL -> Seed(Color(0xFF00695C), Color(0xFF00897B), Color(0xFF004D40))
    ColorPalette.ROSE -> Seed(Color(0xFFC2185B), Color(0xFFAD1457), Color(0xFF6A1B9A))
}

@Composable
fun MicTheme(
    themeMode: ThemeMode,
    palette: ColorPalette,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val context = LocalContext.current
    val scheme = if (palette == ColorPalette.PURPLE && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        // Default palette follows system dynamic colors when available.
        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        val seed = seedFor(palette)
        if (dark) {
            darkColorScheme(
                primary = seed.primary,
                secondary = seed.secondary,
                tertiary = seed.tertiary,
            )
        } else {
            lightColorScheme(
                primary = seed.primary,
                secondary = seed.secondary,
                tertiary = seed.tertiary,
            )
        }
    }
    MaterialTheme(colorScheme = scheme, content = content)
}
