package nl.giejay.mediaslider.config

import android.graphics.Typeface
import android.widget.TextView
import androidx.annotation.FontRes
import androidx.core.content.res.ResourcesCompat
import timber.log.Timber

/**
 * How the info text on top of the photos looks (bottom info, clock, date at the top).
 * The defaults are the original look. Font is either a system [fontFamily] or a bundled [fontRes].
 */
data class OverlayTextStyle(
    val fontFamily: String? = "sans-serif-light",
    @FontRes val fontRes: Int? = null,
    val bold: Boolean = true,
    /** scales every item's own font size */
    val sizePercent: Int = 100,
    val rgb: Int = 0xFFFFFF,
    val opacityPercent: Int = 100,
    val shadowRadius: Float = 6f,
    val shadowOffset: Float = 0f
) {
    private val alpha: Int
        get() = Math.round(255 * opacityPercent.coerceIn(0, 100) / 100f)

    val argb: Int
        get() = (alpha shl 24) or (rgb and 0xFFFFFF)

    /** Black, as transparent as the text; none without a shadow. */
    val shadowColor: Int
        get() = if (shadowRadius > 0f) alpha shl 24 else 0

    fun textSizeSp(baseSp: Int): Float = baseSp * sizePercent / 100f

    fun applyTo(view: TextView, baseSp: Int) {
        val typeface = fontRes?.let {
            try {
                ResourcesCompat.getFont(view.context, it)
            } catch (e: Exception) {
                Timber.w(e, "Could not load overlay font")
                null
            }
        } ?: Typeface.create(fontFamily, Typeface.NORMAL)
        view.setTypeface(typeface, if (bold) Typeface.BOLD else Typeface.NORMAL)
        view.textSize = textSizeSp(baseSp)
        view.setTextColor(argb)
        view.setShadowLayer(shadowRadius, shadowOffset, shadowOffset, shadowColor)
    }
}
