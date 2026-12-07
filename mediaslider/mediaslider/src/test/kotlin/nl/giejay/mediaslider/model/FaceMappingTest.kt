package nl.giejay.mediaslider.model

import org.junit.Assert.assertEquals
import org.junit.Test

class FaceMappingTest {
    @Test
    fun uncroppedFaceScalesToBitmap() {
        val box = FocusArea(0.1f, 0.2f, 0.3f, 0.4f).toBitmapBox(CropRecord.NONE, 1000, 500)
        assertEquals(Box(100f, 100f, 300f, 200f), box)
    }

    @Test
    fun croppedFaceIsRelativeToTheCrop() {
        // the top and bottom 12.5% were cut off
        val crop = CropRecord(0f, 0.125f, 1f, 0.875f, 25, Axis.HEIGHT, true)
        val box = FocusArea(0.5f, 0.5f, 0.6f, 0.65f).toBitmapBox(crop, 1920, 1080)
        assertEquals(960f, box.left, 0.01f)
        assertEquals(540f, box.top, 0.01f)
        assertEquals(1152f, box.right, 0.01f)
        assertEquals(756f, box.bottom, 0.01f)
    }
}
