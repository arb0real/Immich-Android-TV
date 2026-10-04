package nl.giejay.mediaslider.config

import org.junit.Assert.assertEquals
import org.junit.Test

class OverlayTextStyleTest {
    @Test
    fun defaultIsTheOriginalLook() {
        val style = OverlayTextStyle()
        assertEquals("sans-serif-light", style.fontFamily)
        assertEquals(true, style.bold)
        assertEquals(18f, style.textSizeSp(18), 0f)
        assertEquals(0xFFFFFFFF.toInt(), style.argb)
        assertEquals(6f, style.shadowRadius, 0f)
    }

    @Test
    fun sizeScalesEveryItem() {
        val style = OverlayTextStyle(sizePercent = 150)
        assertEquals(27f, style.textSizeSp(18), 0f)
        assertEquals(72f, style.textSizeSp(48), 0f)
    }

    @Test
    fun opacityGoesIntoTheAlpha() {
        val style = OverlayTextStyle(rgb = 0xFFF1D6, opacityPercent = 70)
        assertEquals(0xB3FFF1D6.toInt(), style.argb)
    }

    @Test
    fun shadowFadesWithTheText() {
        assertEquals(0xB3000000.toInt(), OverlayTextStyle(opacityPercent = 70).shadowColor)
        assertEquals(0, OverlayTextStyle(shadowRadius = 0f).shadowColor)
    }
}
