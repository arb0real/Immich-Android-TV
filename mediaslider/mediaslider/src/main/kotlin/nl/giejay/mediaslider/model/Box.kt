package nl.giejay.mediaslider.model

/** A rectangle in pixels (bitmap or view coordinates). */
data class Box(val left: Float, val top: Float, val right: Float, val bottom: Float)

/**
 * Where this focus area (fractions of the source image) lands in the bitmap that was drawn,
 * which is the [crop] of the source scaled to [bitmapWidth]x[bitmapHeight].
 */
fun FocusArea.toBitmapBox(crop: CropRecord, bitmapWidth: Int, bitmapHeight: Int): Box {
    val cropWidth = crop.right - crop.left
    val cropHeight = crop.bottom - crop.top
    return Box(
        (left - crop.left) / cropWidth * bitmapWidth,
        (top - crop.top) / cropHeight * bitmapHeight,
        (right - crop.left) / cropWidth * bitmapWidth,
        (bottom - crop.top) / cropHeight * bitmapHeight
    )
}
