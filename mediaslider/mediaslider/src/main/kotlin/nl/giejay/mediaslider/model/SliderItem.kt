package nl.giejay.mediaslider.model

import java.util.Objects

interface MetaDataProvider {
    suspend fun getValue(): String?
}

class StaticMetaDataProvider(private val value: String?) : MetaDataProvider {
    override suspend fun getValue(): String? = value
}

class SliderItem(
    var id: String,
    val url: String?,
    val type: SliderItemType,
    val orientation: Int,
    private val metaData: Map<MetaDataType, MetaDataProvider>,
    val thumbnailUrl: String?,
    val isPanorama: Boolean,
    var isFavorite: Boolean = false,
    private val focusAreaProvider: FocusAreaProvider? = null,
    /** Label/value pairs shown in the debug info, e.g. date, file name and size. */
    val debugDetails: List<Pair<String, String>> = emptyList()
) {
    @Volatile
    private var focusAreas: List<FocusArea>? = null

    /** The crop applied when the photo was last drawn, set by the transformation. */
    @Volatile
    var crop: CropRecord? = null

    @Volatile
    var faceStatus: FaceStatus = FaceStatus.NotLoaded

    /** The focus areas if they were loaded already, without loading them. */
    fun cachedFocusAreas(): List<FocusArea>? = focusAreas

    suspend fun getFocusAreas(): List<FocusArea> {
        focusAreas?.let { return it }
        val areas = focusAreaProvider?.getFocusAreas() ?: emptyList()
        focusAreas = areas
        return areas
    }

    suspend fun get(metaDataType: MetaDataType): String? {
        return this.metaData[metaDataType]?.getValue()
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || javaClass != other.javaClass) return false
        val that = other as SliderItem
        return url == that.url
    }

    override fun hashCode(): Int {
        return Objects.hash(url)
    }
}
