package nl.giejay.android.tv.immich.screensaver

import androidx.annotation.FontRes
import androidx.annotation.StringRes
import nl.giejay.android.tv.immich.ImmichApplication
import nl.giejay.android.tv.immich.R
import nl.giejay.android.tv.immich.shared.prefs.EnumWithTitle
import nl.giejay.mediaslider.config.OverlayTextStyle

private fun string(@StringRes id: Int) = ImmichApplication.appContext!!.getString(id)

/** Font of the info text: Android TV's own fonts, or one bundled in res/font (latin only). */
enum class OverlayFont(val family: String?, @FontRes val fontRes: Int?, val bold: Boolean, private val title: () -> String) : EnumWithTitle {
    LIGHT("sans-serif-light", null, true, { string(R.string.font_light) }),
    REGULAR("sans-serif", null, false, { string(R.string.font_regular) }),
    MEDIUM("sans-serif-medium", null, false, { string(R.string.font_medium) }),
    THIN("sans-serif-thin", null, false, { string(R.string.font_thin) }),
    CONDENSED("sans-serif-condensed", null, true, { string(R.string.font_condensed) }),
    SERIF("serif", null, false, { string(R.string.font_serif) }),
    MONOSPACE("monospace", null, false, { string(R.string.font_monospace) }),
    QUICKSAND(null, R.font.quicksand_semibold, false, { "Quicksand" }),
    NUNITO(null, R.font.nunito_semibold, false, { "Nunito" }),
    MONTSERRAT(null, R.font.montserrat_medium, false, { "Montserrat" }),
    PLAYFAIR(null, R.font.playfair_display_semibold, false, { "Playfair Display" });

    override fun getTitle(): String = title()
}

enum class OverlayTextColor(val rgb: Int, @StringRes private val titleRes: Int) : EnumWithTitle {
    WHITE(0xFFFFFF, R.string.color_white),
    WARM_WHITE(0xFFF1D6, R.string.color_warm_white),
    LIGHT_GRAY(0xCCCCCC, R.string.color_light_gray);

    override fun getTitle(): String = string(titleRes)
}

enum class OverlayTextShadow(val radius: Float, val offset: Float, @StringRes private val titleRes: Int) : EnumWithTitle {
    NONE(0f, 0f, R.string.shadow_none),
    SOFT(6f, 0f, R.string.shadow_soft),
    STRONG(10f, 2f, R.string.shadow_strong);

    override fun getTitle(): String = string(titleRes)
}

fun overlayTextStyle(
    font: OverlayFont,
    sizePercent: Int,
    color: OverlayTextColor,
    opacityPercent: Int,
    shadow: OverlayTextShadow
): OverlayTextStyle = OverlayTextStyle(
    fontFamily = font.family,
    fontRes = font.fontRes,
    bold = font.bold,
    sizePercent = sizePercent,
    rgb = color.rgb,
    opacityPercent = opacityPercent,
    shadowRadius = shadow.radius,
    shadowOffset = shadow.offset
)
