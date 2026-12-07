package nl.giejay.mediaslider.transformations

import android.content.Context
import com.bumptech.glide.load.resource.bitmap.BitmapTransformation
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.CenterInside
import nl.giejay.mediaslider.config.MediaSliderConfiguration
import nl.giejay.mediaslider.model.CropRecord
import nl.giejay.mediaslider.model.FocusArea

/** onCrop receives the crop a transformation applied, for the debug info and the zoom. */
enum class GlideTransformations(val usesFocusAreas: Boolean = false,
                                val transform: (Context, MediaSliderConfiguration, List<FocusArea>, (CropRecord) -> Unit) -> BitmapTransformation) {
    CENTER_CROP(transform = { _, _, _, _ -> CenterCrop() }),
    CENTER_INSIDE(transform = { _, _, _, onCrop -> onCrop(CropRecord.NONE); CenterInside() }),
    SAFE_CENTER_CROP(transform = { _, config, _, onCrop -> SafeCenterCrop(config.maxCutOffHeight, config.maxCutOffWidth, onCrop = onCrop) }),
    SMART_CROP(usesFocusAreas = true, transform = { _, config, focusAreas, onCrop -> SafeCenterCrop(config.maxCutOffHeight, config.maxCutOffWidth, focusAreas, onCrop = onCrop) }),

    /** Fill the screen, placed on the faces; the adapter picks the variant per slide, see [fillTransformation]. */
    FILL(usesFocusAreas = true, transform = { _, _, focusAreas, onCrop -> fillTransformation(focusAreas, isHalf = false, scrollsAsPanorama = false, onCrop) });

    companion object {
        fun valueOfSafe(name: String, default: GlideTransformations): GlideTransformations {
            return entries.find { it.toString() == name } ?: default
        }
    }

}

/** The most a photo in a portrait pair may be cut off; the rest is letterboxed. */
const val HALF_MAX_CUT_OFF = 20

/**
 * Fill: a single photo always fills the screen, centered on its faces. A half of a portrait pair
 * crops at most [HALF_MAX_CUT_OFF]% and crops less rather than cutting off a face. A panorama
 * that scrolls across the screen is not cropped at all.
 */
fun fillTransformation(focusAreas: List<FocusArea>,
                       isHalf: Boolean,
                       scrollsAsPanorama: Boolean,
                       onCrop: (CropRecord) -> Unit): BitmapTransformation = when {
    scrollsAsPanorama -> {
        onCrop(CropRecord.NONE)
        CenterInside()
    }
    isHalf -> SafeCenterCrop(HALF_MAX_CUT_OFF, HALF_MAX_CUT_OFF, focusAreas, allowWiden = true, onCrop = onCrop)
    else -> SafeCenterCrop(100, 100, focusAreas, allowWiden = false, onCrop = onCrop)
}
