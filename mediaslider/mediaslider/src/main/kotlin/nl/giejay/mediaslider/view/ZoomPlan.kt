package nl.giejay.mediaslider.view

import nl.giejay.mediaslider.model.Box
import java.util.Locale

/** One slow zoom: animate the view to this scale and translation, then hold still. */
data class ZoomPlan(val scale: Float,
                    val translationX: Float,
                    val translationY: Float,
                    val durationMs: Long,
                    val towardFaces: Boolean) {
    fun describe(): String = String.format(Locale.US, "%.2f× toward %s", scale, if (towardFaces) "faces" else "center")
}

/** Room kept around the faces (fraction of the group's size) when limiting the zoom. */
private const val FACE_MARGIN = 0.15f

/**
 * Plans the zoom for a photo filling a [viewWidth]x[viewHeight] view: toward the [faces] (view
 * coordinates) or the center when there are none, never so far that a face leaves the screen or
 * the photo's edges come into view. Null when the slide is too short (under 5 s) to zoom calmly.
 */
fun planZoom(viewWidth: Float, viewHeight: Float, faces: List<Box>, strengthPercent: Int, intervalSeconds: Int): ZoomPlan? {
    if (intervalSeconds < 5 || strengthPercent <= 0 || viewWidth <= 0 || viewHeight <= 0) return null
    val duration = (intervalSeconds * 600L).coerceIn(3000L, 8000L)
    var scale = 1f + 0.3f * strengthPercent.coerceAtMost(100) / 100f
    if (faces.isEmpty()) return ZoomPlan(scale, 0f, 0f, duration, false)

    val left = faces.minOf { it.left }
    val right = faces.maxOf { it.right }
    val top = faces.minOf { it.top }
    val bottom = faces.maxOf { it.bottom }
    val groupWidth = (right - left) * (1 + 2 * FACE_MARGIN)
    val groupHeight = (bottom - top) * (1 + 2 * FACE_MARGIN)
    scale = minOf(scale, viewWidth / groupWidth, viewHeight / groupHeight).coerceAtLeast(1f)

    // the view scales around its center: a point p ends up at c + scale * (p - c) + translation
    val maxX = (scale - 1) * viewWidth / 2
    val maxY = (scale - 1) * viewHeight / 2
    val translationX = (-scale * ((left + right) / 2 - viewWidth / 2)).coerceIn(-maxX, maxX)
    val translationY = (-scale * ((top + bottom) / 2 - viewHeight / 2)).coerceIn(-maxY, maxY)
    return ZoomPlan(scale, translationX, translationY, duration, true)
}
