package com.deargormint.android

import com.deargormint.android.data.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeTest {
    @Test
    fun fromNameFallsBackToAuto() {
        assertEquals(ThemeMode.AUTO, ThemeMode.fromName(null))
        assertEquals(ThemeMode.AUTO, ThemeMode.fromName(""))
        assertEquals(ThemeMode.AUTO, ThemeMode.fromName("sepia"))
    }

    @Test
    fun fromNameReadsStoredValues() {
        assertEquals(ThemeMode.AUTO, ThemeMode.fromName("AUTO"))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromName("LIGHT"))
        assertEquals(ThemeMode.DARK, ThemeMode.fromName("dark"))
    }
}
