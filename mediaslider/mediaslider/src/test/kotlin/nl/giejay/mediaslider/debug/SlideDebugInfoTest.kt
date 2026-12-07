package nl.giejay.mediaslider.debug

import nl.giejay.mediaslider.model.Axis
import nl.giejay.mediaslider.model.CropRecord
import nl.giejay.mediaslider.model.FaceStatus
import nl.giejay.mediaslider.model.SliderItem
import nl.giejay.mediaslider.model.SliderItemType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SlideDebugInfoTest {
    private fun item(status: FaceStatus, crop: CropRecord?) = SliderItem(
        "id1", "u", SliderItemType.IMAGE, 1, emptyMap(), "t", false,
        debugDetails = listOf("Date" to "2026-04-11 10:00", "File" to "IMG_1.jpg", "Size" to "4032×3024")
    ).also { it.faceStatus = status; it.crop = crop }

    @Test
    fun linesContainDetailsFacesCropAndState() {
        val lines = slideDebugLines(item(FaceStatus.Found(2),
            CropRecord(0f, 0.1f, 1f, 0.85f, 25, Axis.HEIGHT, true)), "1.12× toward faces", true, 7, 3, 40)
        assertTrue(lines.contains("Date: 2026-04-11 10:00"))
        assertTrue(lines.contains("Faces: 2"))
        assertTrue(lines.contains("Crop: cut 25% of height, placed on faces"))
        assertTrue(lines.contains("Zoom: 1.12× toward faces"))
        assertTrue(lines.contains("Playing, next in 7 s · 4/40"))
    }

    @Test
    fun timedOutAndCenteredCrop() {
        val lines = slideDebugLines(item(FaceStatus.TimedOut,
            CropRecord(0.1f, 0f, 0.9f, 1f, 16, Axis.WIDTH, false)), "none", false, null, 0, 1)
        assertTrue(lines.contains("Faces: timed out"))
        assertTrue(lines.contains("Crop: cut 16% of width, centered"))
        assertTrue(lines.contains("Paused · 1/1"))
    }

    @Test
    fun uncroppedSaysSo() {
        val lines = slideDebugLines(item(FaceStatus.Failed, null), "none", true, 3, 0, 1)
        assertTrue(lines.contains("Faces: lookup failed"))
        assertTrue(lines.contains("Crop: not cropped"))
    }

    @Test
    fun logLineIsOneLine() {
        val line = slideLogLine(item(FaceStatus.Found(1), null), "none", true, 5, 0, 2)
        assertFalse(line.contains("\n"))
        assertTrue(line.startsWith("Slide 1/2 id=id1"))
    }
}
