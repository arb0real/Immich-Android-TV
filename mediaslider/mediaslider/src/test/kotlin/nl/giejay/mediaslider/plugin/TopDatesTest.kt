package nl.giejay.mediaslider.plugin

import org.junit.Assert.assertEquals
import org.junit.Test

class TopDatesTest {
    @Test
    fun singlePhotoShowsItsDateOnTheLeftOnly() {
        assertEquals(TopDates("Monday, 13 July 2026", ""), topDates(" Monday, 13 July 2026 ", null))
    }

    @Test
    fun pairShowsEachPhotosDateAboveIt() {
        assertEquals(TopDates("11 April 2026", "2 May 2025"), topDates("11 April 2026", "2 May 2025"))
    }

    @Test
    fun missingDatesStayEmpty() {
        assertEquals(TopDates("", "2 May 2025"), topDates(null, "2 May 2025"))
    }
}
