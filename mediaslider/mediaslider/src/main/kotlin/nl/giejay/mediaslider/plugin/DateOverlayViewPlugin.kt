package nl.giejay.mediaslider.plugin

import android.os.Handler
import android.view.View
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import com.zeuskartik.mediaslider.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import nl.giejay.mediaslider.config.MediaSliderConfiguration
import nl.giejay.mediaslider.config.OverlayTextStyle
import nl.giejay.mediaslider.model.MetaDataType
import nl.giejay.mediaslider.model.SliderItemViewHolder

/** The dates shown at the top: [left] above the photo (the left one of a pair), [right] above the right photo of a pair. */
data class TopDates(val left: String, val right: String)

fun topDates(mainDate: String?, secondaryDate: String?): TopDates =
    TopDates(mainDate.orEmpty().trim(), secondaryDate.orEmpty().trim())

/**
 * Optional top-of-screen date overlay with a dark-to-transparent scrim: the photo's date at the
 * top left, and for a pair also the right photo's date at the top right.
 * Controlled by [MediaSliderConfiguration.showDateTopLeft]; bottom DATE metadata is unchanged.
 */
private const val DATE_FONT_SIZE = 22

class DateOverlayViewPlugin : SliderViewPlugin<Unit?> {
    private var holder: View? = null
    private var leftView: TextView? = null
    private var rightView: TextView? = null
    private var pendingDateAssetId: String? = null
    private var styledWith: OverlayTextStyle? = null

    override fun attachView(rootView: ConstraintLayout, state: Unit?) {
        val view = View.inflate(rootView.context, R.layout.metadata_date_overlay, null)
        holder = view
        leftView = view.findViewById(R.id.metadata_date)
        rightView = view.findViewById(R.id.metadata_date_right)
        val params = ConstraintLayout.LayoutParams(
            ConstraintLayout.LayoutParams.MATCH_CONSTRAINT,
            ConstraintLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            startToStart = ConstraintLayout.LayoutParams.PARENT_ID
            endToEnd = ConstraintLayout.LayoutParams.PARENT_ID
            topToTop = ConstraintLayout.LayoutParams.PARENT_ID
        }
        rootView.addView(view, params)
    }

    override fun onPageSelected(context: SliderViewPluginContext, sliderItemIndex: Int, state: Unit?) {
        // Clear immediately while paging so the previous asset's date does not linger.
        show(TopDates("", ""))
    }

    override fun onPageSettled(
        context: SliderViewPluginContext,
        config: MediaSliderConfiguration,
        sliderItem: SliderItemViewHolder,
        sliderItemIndex: Int,
        handler: Handler,
        state: Unit?
    ) {
        if (!config.showDateTopLeft) {
            show(TopDates("", ""))
            return
        }
        if (styledWith != config.textStyle) {
            listOfNotNull(leftView, rightView).forEach { config.textStyle.applyTo(it, DATE_FONT_SIZE) }
            styledWith = config.textStyle
        }
        if (!config.gradiantOverlay) holder?.background = null
        updateDateOverlay(context, sliderItem)
    }

    override fun onDestroy(context: SliderViewPluginContext, state: Unit?) {
        holder?.let { view ->
            (view.parent as? ConstraintLayout)?.removeView(view)
        }
        holder = null
        leftView = null
        rightView = null
        pendingDateAssetId = null
        styledWith = null
    }

    private fun updateDateOverlay(context: SliderViewPluginContext, sliderItem: SliderItemViewHolder) {
        pendingDateAssetId = sliderItem.mainItem.id
        show(TopDates("", ""))

        context.ioScope.launch {
            val dates = topDates(
                sliderItem.mainItem.get(MetaDataType.DATE),
                sliderItem.secondaryItem?.get(MetaDataType.DATE)
            )
            withContext(Dispatchers.Main) {
                if (pendingDateAssetId != sliderItem.mainItem.id) return@withContext
                show(dates)
            }
        }
    }

    private fun show(dates: TopDates) {
        leftView?.text = dates.left
        rightView?.text = dates.right
        holder?.visibility = if (dates.left.isNotEmpty() || dates.right.isNotEmpty()) View.VISIBLE else View.GONE
    }
}
