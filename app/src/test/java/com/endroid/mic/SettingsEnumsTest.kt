package com.endroid.mic

import com.endroid.mic.data.ColorPalette
import com.endroid.mic.data.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsEnumsTest {
    @Test
    fun themeModes_areThree() {
        assertEquals(3, ThemeMode.entries.size)
    }

    @Test
    fun palettes_includePurpleDefault() {
        assertEquals(ColorPalette.PURPLE, ColorPalette.entries.first())
    }
}
