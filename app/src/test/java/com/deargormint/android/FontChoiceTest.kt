package com.deargormint.android

import com.deargormint.android.data.FontChoice
import org.junit.Assert.assertEquals
import org.junit.Test

class FontChoiceTest {
    @Test
    fun fromNameFallsBackToPlex() {
        assertEquals(FontChoice.PLEX, FontChoice.fromName(null))
        assertEquals(FontChoice.PLEX, FontChoice.fromName(""))
        assertEquals(FontChoice.PLEX, FontChoice.fromName("comic-sans"))
    }

    @Test
    fun fromNameReadsStoredValues() {
        assertEquals(FontChoice.PLEX, FontChoice.fromName("PLEX"))
        assertEquals(FontChoice.GOOGLE_SANS_FLEX, FontChoice.fromName("GOOGLE_SANS_FLEX"))
        assertEquals(FontChoice.GOOGLE_SANS_FLEX, FontChoice.fromName("google_sans_flex"))
    }
}
