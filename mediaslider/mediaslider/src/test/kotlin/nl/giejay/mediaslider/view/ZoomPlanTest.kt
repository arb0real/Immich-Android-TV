package nl.giejay.mediaslider.view

import nl.giejay.mediaslider.model.Box
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ZoomPlanTest {
    @Test
    fun noZoomBelowFiveSeconds() {
        assertNull(planZoom(1920f, 1080f, emptyList(), 50, 4))
    }

    @Test
    fun durationIsSixtyPercentOfTheIntervalClamped() {
        assertEquals(3000L, planZoom(1920f, 1080f, emptyList(), 50, 5)!!.durationMs)
        assertEquals(6000L, planZoom(1920f, 1080f, emptyList(), 50, 10)!!.durationMs)
        assertEquals(8000L, planZoom(1920f, 1080f, emptyList(), 50, 30)!!.durationMs)
    }

    @Test
    fun noFacesZoomsToTheCenter() {
        val plan = planZoom(1920f, 1080f, emptyList(), 50, 10)!!
        assertEquals(1.15f, plan.scale, 0.001f)
        assertEquals(0f, plan.translationX, 0.001f)
        assertEquals(0f, plan.translationY, 0.001f)
        assertFalse(plan.towardFaces)
    }

    @Test
    fun movesTheFaceTowardTheCenterWithoutShowingEdges() {
        // a face near the right edge wants a big shift, limited to (scale - 1) * width / 2
        val plan = planZoom(1920f, 1080f, listOf(Box(1700f, 500f, 1800f, 600f)), 50, 10)!!
        assertEquals(-(0.15f * 1920f / 2), plan.translationX, 0.5f)
        assertTrue(plan.towardFaces)
    }

    @Test
    fun scaleIsReducedToKeepAllFacesOnScreen() {
        val faces = listOf(Box(50f, 400f, 150f, 500f), Box(1770f, 400f, 1870f, 500f))
        val plan = planZoom(1920f, 1080f, faces, 100, 10)!!
        assertTrue(plan.scale < 1.3f)
        assertTrue(plan.scale >= 1f)
    }

    @Test
    fun strengthZeroMeansNoZoom() {
        assertNull(planZoom(1920f, 1080f, emptyList(), 0, 10))
    }

    @Test
    fun describesWhereItZooms() {
        assertEquals("1.15× toward center", planZoom(1920f, 1080f, emptyList(), 50, 10)!!.describe())
    }
}
