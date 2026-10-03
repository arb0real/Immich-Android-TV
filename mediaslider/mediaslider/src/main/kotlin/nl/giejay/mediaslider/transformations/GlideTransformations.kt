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
    SMART_CROP(usesFocusAreas = true, transform = { _, config, focusAreas, onCrop -> SafeCenterCrop(config.maxCutOffHeight, config.maxCutOffWidth, focusAreas, onCrop = onCrop) });

    companion object {
        fun valueOfSafe(name: String, default: GlideTransformations): GlideTransformations {
            return entries.find { it.toString() == name } ?: default
        }
    }

}
