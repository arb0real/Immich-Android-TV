package nl.giejay.android.tv.immich.screensaver

import nl.giejay.android.tv.immich.R
import nl.giejay.mediaslider.config.OverlayTextStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OverlayStyleTest {
    @Test
    fun defaultSettingsKeepTheOriginalLook() {
        assertEquals(
            OverlayTextStyle(),
            overlayTextStyle(OverlayFont.LIGHT, 100, OverlayTextColor.WHITE, 100, OverlayTextShadow.SOFT)
        )
    }

    @Test
    fun bundledFontUsesItsFontFileWithoutFakeBold() {
        val style = overlayTextStyle(OverlayFont.QUICKSAND, 125, OverlayTextColor.WARM_WHITE, 70, OverlayTextShadow.STRONG)
        assertEquals(R.font.quicksand_semibold, style.fontRes)
        assertNull(style.fontFamily)
        assertEquals(false, style.bold)
        assertEquals(125, style.sizePercent)
        assertEquals(OverlayTextColor.WARM_WHITE.rgb, style.rgb)
        assertEquals(70, style.opacityPercent)
        assertEquals(OverlayTextShadow.STRONG.radius, style.shadowRadius, 0f)
    }

    @Test
    fun noShadowMeansRadiusZero() {
        val style = overlayTextStyle(OverlayFont.SERIF, 100, OverlayTextColor.WHITE, 100, OverlayTextShadow.NONE)
        assertEquals(0f, style.shadowRadius, 0f)
    }
}
