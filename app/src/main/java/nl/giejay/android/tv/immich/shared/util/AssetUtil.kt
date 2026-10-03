package nl.giejay.android.tv.immich.shared.util

import nl.giejay.mediaslider.model.SliderItem
import nl.giejay.mediaslider.model.SliderItemType
import nl.giejay.mediaslider.model.SliderItemViewHolder
import nl.giejay.android.tv.immich.api.util.ApiUtil
import nl.giejay.android.tv.immich.api.model.Asset
import nl.giejay.android.tv.immich.card.Card
import nl.giejay.android.tv.immich.shared.prefs.PreferenceManager
import nl.giejay.android.tv.immich.shared.prefs.SLIDER_FORCE_ORIGINAL_VIDEO
import nl.giejay.android.tv.immich.shared.prefs.SLIDER_LOAD_EDITED_PHOTO
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun List<Asset>.toSliderItems(keepOrder: Boolean, mergePortrait: Boolean): List<SliderItemViewHolder> {
    if (!mergePortrait) {
        return this.map { SliderItemViewHolder(it.toSliderItem()) }
    }
    if (!keepOrder) {
        val portraits = this.filter { it.isPortraitImage() }
        val queue = portraits.toMutableList()
        val portraitSliders = mutableListOf<Pair<Asset, Asset?>>()

        while (queue.isNotEmpty()) {
            val first = queue.removeAt(0)
            val firstDate = first.fileModifiedAt?.time

            // pick the second portrait image that is most furthest away in time to the first one
            val second = if (first.people?.isNotEmpty() == true && firstDate != null) {
                // Try strict match: same people size and city
                queue.filter { candidate ->
                    candidate.people?.size == first.people.size &&
                            candidate.people.firstOrNull()?.id == first.people.first().id &&
                            candidate.exifInfo?.city != null && first.exifInfo?.city != null &&
                            candidate.exifInfo.city == first.exifInfo.city &&
                            candidate.exifInfo.dateTimeOriginal != null
                }.maxByOrNull { candidate ->
                    kotlin.math.abs(candidate.exifInfo!!.dateTimeOriginal!!.time - firstDate)
                } ?: // Fallback: only same people id
                queue.filter { candidate ->
                    candidate.people?.firstOrNull()?.id == first.people.first().id &&
                            candidate.exifInfo?.dateTimeOriginal != null
                }.maxByOrNull { candidate ->
                    kotlin.math.abs(candidate.exifInfo!!.dateTimeOriginal!!.time - firstDate)
                }
            } else null // no people or date info, or simply no match with the first, just add a random one next to it

            if (second != null) {
                portraitSliders.add(first to second)
                queue.remove(second)
            } else {
                portraitSliders.add(first to queue.removeFirstOrNull())
            }
        }

        val landscapeItems = this - portraits.toSet()
        val pairs = dropUnpairedPortrait(landscapeItems, portraitSliders)
            .map { (left, right) -> SliderItemViewHolder(left.toSliderItem(), right?.toSliderItem()) }
        return (landscapeItems.map { SliderItemViewHolder(it.toSliderItem()) } + pairs).shuffled()
    }

    val queue = this.toMutableList()
    val items = mutableListOf<SliderItemViewHolder>()

    while (queue.isNotEmpty()) {
        val first = queue.removeAt(0)
        val second = queue.firstOrNull()

        if (first.isPortraitImage() && second?.isPortraitImage() == true) {
            items.add(SliderItemViewHolder(first.toSliderItem(), second.toSliderItem()))
            queue.remove(second)
        } else {
            items.add(SliderItemViewHolder(first.toSliderItem()))
        }
    }
    return items
}

fun Asset.toSliderItem(): SliderItem {
    val itemType = SliderItemType.valueOf(this.type.uppercase())
    return SliderItem(
        this.id,
        ApiUtil.getFileUrl(
            this.id,
            this.type,
            PreferenceManager.get(SLIDER_FORCE_ORIGINAL_VIDEO),
            PreferenceManager.get(SLIDER_LOAD_EDITED_PHOTO)
        ),
        itemType,
        this.exifInfo?.orientation ?: if (itemType == SliderItemType.IMAGE) 1 else 6,
        AssetMetaDataMapping.providersFor(this),
        ApiUtil.getThumbnailUrl(this.id, "preview", PreferenceManager.get(SLIDER_LOAD_EDITED_PHOTO)),
        isPanorama = this.isPanoramaImage(),
        isFavorite = this.isFavorite,
        focusAreaProvider = if (itemType == SliderItemType.IMAGE) FaceFocusAreaProvider(this.id) else null,
        debugDetails = debugDetails()
    )
}

/** Shown in the slider's debug info (Up on the remote) and in its per-photo log line. */
internal fun Asset.debugDetails(): List<Pair<String, String>> {
    val date = exifInfo?.dateTimeOriginal ?: fileCreatedAt
    val width = exifInfo?.exifImageWidth
    val height = exifInfo?.exifImageHeight
    val rotated = exifInfo?.orientation == 6 || exifInfo?.orientation == 8
    return listOfNotNull(
        date?.let { "Date" to SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(it) },
        "File" to (originalFileName ?: "?"),
        "Size" to (if (width != null && height != null) "${width}×${height}${if (rotated) " (rotated)" else ""}" else "unknown"),
        albumName?.let { "Album" to it }
    )
}

internal fun formatAssetDate(date: Date): String {
    val calendar = Calendar.getInstance()
    calendar.time = date
    val locale = Locale.getDefault(Locale.Category.FORMAT)
    val isEnglish = locale.language == "en"
    val day = calendar[Calendar.DATE]
    val formatString = if (isEnglish) {
        // English: Friday, 7th April 2006
        when (day) {
            1, 21, 31 -> "EEEE, d'st' MMMM yyyy"
            2, 22 -> "EEEE, d'nd' MMMM yyyy"
            3, 23 -> "EEEE, d'rd' MMMM yyyy"
            else -> "EEEE, d'th' MMMM yyyy"
        }
    } else {
        // All other locales: Freitag, 7. April 2006
        "EEEE, d. MMMM yyyy"
    }
    return SimpleDateFormat(formatString, locale).format(date)
}

/**
 * A photo that is shown as one half of a pair: portrait, square-ish (filling a 16:9 screen with a
 * square would cut off almost half of it) and very tall photos.
 */
fun Asset.isPortraitImage(): Boolean {
    val aspectRatio = this.getAspectRatio()
    return (this.exifInfo?.orientation == 6 || this.exifInfo?.orientation == 8 || (aspectRatio != null && aspectRatio <= 1.1)) && this.type == SliderItemType.IMAGE.toString()
}

/** A wide panorama, which scrolls across the screen instead of being cropped. */
fun Asset.isPanoramaImage(): Boolean {
    val aspectRatio = this.getAspectRatio()
    return (aspectRatio != null && aspectRatio > 2.0) && this.type == SliderItemType.IMAGE.toString()
}

/**
 * Portrait photos are only shown in pairs, so an unpaired one is dropped, unless nothing else
 * would be left to show (e.g. an album with a single portrait photo).
 */
internal fun <T> dropUnpairedPortrait(singles: List<T>, pairs: List<Pair<T, T?>>): List<Pair<T, T?>> {
    if (singles.isEmpty() && pairs.size == 1) {
        return pairs
    }
    return pairs.filter { it.second != null }
}

fun Asset.getAspectRatio(): Double? {
    return if(this.exifInfo != null && this.exifInfo.exifImageHeight != null && this.exifInfo.exifImageWidth != null && this.exifInfo.exifImageHeight > 0)
        this.exifInfo.exifImageWidth.toDouble() / this.exifInfo.exifImageHeight.toDouble()
    else
        null
}

fun List<Asset>.toCards(): List<Card> {
    return this.map {
        it.toCard()
    }
}

fun Asset.toCard(): Card {
    return Card(this.originalFileName ?: this.deviceAssetId ?: "",
        this.exifInfo?.description ?: "",
        this.id,
        ApiUtil.getThumbnailUrl(this.id, "thumbnail"),
        ApiUtil.getThumbnailUrl(this.id, "preview"))
}
