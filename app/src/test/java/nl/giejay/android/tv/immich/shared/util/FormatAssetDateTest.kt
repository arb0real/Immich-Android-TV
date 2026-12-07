package nl.giejay.android.tv.immich.shared.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class FormatAssetDateTest {
    private fun date(year: Int, month: Int, day: Int) =
        Calendar.getInstance().apply { clear(); set(year, month - 1, day, 15, 30) }.time

    @Test
    fun monthDayTwoDigitYear() {
        assertEquals("04/18/25", formatAssetDate(date(2025, 4, 18)))
    }

    @Test
    fun padsSingleDigits() {
        assertEquals("01/07/03", formatAssetDate(date(2003, 1, 7)))
    }
}
