package com.deargormint.android

import com.deargormint.android.util.DearGormintFormat
import org.junit.Assert.assertEquals
import org.junit.Test

class DearGormintFormatTest {
    @Test
    fun rupeesUseIndianDigitGrouping() {
        assertEquals("₹0", DearGormintFormat.rupees(0))
        assertEquals("₹999", DearGormintFormat.rupees(999))
        assertEquals("₹1,000", DearGormintFormat.rupees(1_000))
        assertEquals("₹2,453", DearGormintFormat.rupees(2_453))
        assertEquals("₹1,00,000", DearGormintFormat.rupees(100_000))
        assertEquals("-₹1,000", DearGormintFormat.rupees(-1_000))
    }

    @Test
    fun quantitiesUseSingularOnlyForOne() {
        assertEquals("0 rides", DearGormintFormat.quantity(0, "ride"))
        assertEquals("1 ride", DearGormintFormat.quantity(1, "ride"))
        assertEquals("2 rides", DearGormintFormat.quantity(2, "ride"))
        assertEquals("1 GPS sample", DearGormintFormat.quantity(1, "GPS sample"))
    }
}
