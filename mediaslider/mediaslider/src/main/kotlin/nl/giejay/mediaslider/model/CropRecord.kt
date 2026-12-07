package nl.giejay.mediaslider.model

enum class Axis { NONE, WIDTH, HEIGHT }

/**
 * The crop that was applied to a photo, as fractions (0..1) of the source image, so it can be
 * shown in the debug info and used to place face boxes and the zoom.
 */
data class CropRecord(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val cutOffPercent: Int,
    val axis: Axis,
    val placedOnFaces: Boolean
) {
    fun describe(): String {
        if (axis == Axis.NONE) return "not cropped"
        val side = if (axis == Axis.WIDTH) "width" else "height"
        return "cut $cutOffPercent% of $side, ${if (placedOnFaces) "placed on faces" else "centered"}"
    }

    companion object {
        val NONE = CropRecord(0f, 0f, 1f, 1f, 0, Axis.NONE, false)
    }
}

/** Result of looking up the faces Immich detected in a photo. */
sealed class FaceStatus {
    data object NotLoaded : FaceStatus()
    data class Found(val count: Int) : FaceStatus()
    data object TimedOut : FaceStatus()
    data object Failed : FaceStatus()

    fun describe(): String = when (this) {
        NotLoaded -> "not loaded"
        is Found -> "$count"
        TimedOut -> "timed out"
        Failed -> "lookup failed"
    }
}
