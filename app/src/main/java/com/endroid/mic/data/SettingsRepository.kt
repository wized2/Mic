package com.endroid.mic.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("mic_settings")

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class ColorPalette {
    PURPLE, BLUE, GREEN, ORANGE, TEAL, ROSE
}

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val colorPalette: ColorPalette = ColorPalette.PURPLE,
)

class SettingsRepository(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_mode")
    private val paletteKey = stringPreferencesKey("color_palette")

    val settings: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            themeMode = prefs[themeKey]?.let {
                runCatching { ThemeMode.valueOf(it) }.getOrDefault(ThemeMode.SYSTEM)
            } ?: ThemeMode.SYSTEM,
            colorPalette = prefs[paletteKey]?.let {
                runCatching { ColorPalette.valueOf(it) }.getOrDefault(ColorPalette.PURPLE)
            } ?: ColorPalette.PURPLE,
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[themeKey] = mode.name }
    }

    suspend fun setColorPalette(palette: ColorPalette) {
        context.dataStore.edit { it[paletteKey] = palette.name }
    }
}
