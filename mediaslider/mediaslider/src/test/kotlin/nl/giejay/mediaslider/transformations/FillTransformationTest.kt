package nl.giejay.mediaslider.transformations

import com.bumptech.glide.load.resource.bitmap.CenterInside
import nl.giejay.mediaslider.model.FocusArea
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FillTransformationTest {
    private val faces = listOf(FocusArea(0.1f, 0.1f, 0.2f, 0.2f))

    @Test
    fun singlePhotoFillsFully() {
        val t = fillTransformation(faces, isHalf = false, scrollsAsPanorama = false) {}
        assertEquals(SafeCenterCrop(100, 100, faces, allowWiden = false), t)
    }

    @Test
    fun pairHalfCropsAtMostTwentyPercent() {
        val t = fillTransformation(faces, isHalf = true, scrollsAsPanorama = false) {}
        assertEquals(SafeCenterCrop(HALF_MAX_CUT_OFF, HALF_MAX_CUT_OFF, faces, allowWiden = true), t)
        assertEquals(20, HALF_MAX_CUT_OFF)
    }

    @Test
    fun scrollingPanoramaIsNotCropped() {
        assertTrue(fillTransformation(faces, isHalf = false, scrollsAsPanorama = true) {} is CenterInside)
    }

    @Test
    fun widenIsPartOfTheCacheIdentity() {
        assertNotEquals(SafeCenterCrop(100, 100, faces, allowWiden = false), SafeCenterCrop(100, 100, faces, allowWiden = true))
    }
}
