package nl.giejay.android.tv.immich.screensaver

import android.content.Context
import nl.giejay.android.tv.immich.ImmichApplication
import nl.giejay.android.tv.immich.api.model.Asset

/** Where the ids of shown assets are kept between screensaver starts, oldest first. */
interface ShownAssetStore {
    fun load(): List<String>
    fun save(ids: Collection<String>)
}

/** Its own preferences file, so the long id list stays out of the settings file. */
internal class SharedPreferencesShownAssetStore(
    context: Context = ImmichApplication.appContext!!
) : ShownAssetStore {
    private val prefs = context.getSharedPreferences("screensaver_shown_assets", Context.MODE_PRIVATE)

    override fun load(): List<String> =
        prefs.getString(KEY, null)?.split(",")?.filter { it.isNotEmpty() } ?: emptyList()

    override fun save(ids: Collection<String>) {
        prefs.edit().putString(KEY, ids.joinToString(",")).apply()
    }

    private companion object {
        const val KEY = "shown_asset_ids"
    }
}

/**
 * Keeps the screensaver from showing a photo again until most of the pool has been shown once,
 * also across screensaver starts. Random sources return independent batches, and without this a
 * later batch repeats photos from earlier ones.
 *
 * Assets count as shown once they are on screen ([markShown]); assets loaded in this run are
 * not loaded again. When fewer than [minNewFraction] of a batch is new, the pool is nearly
 * exhausted and a new round starts. A non-empty batch therefore never comes back empty.
 * Only the [maxRemembered] most recently shown assets are kept.
 */
internal class ShownAssets(
    private val store: ShownAssetStore,
    private val minNewFraction: Double = 0.1,
    private val maxRemembered: Int = 5000
) {
    private val shownIds = LinkedHashSet(store.load())
    private val loadedIds = mutableSetOf<String>()

    @Synchronized
    fun takeUnseen(assets: List<Asset>): List<Asset> {
        val batch = assets.distinctBy { it.id }
        val notLoaded = batch.filterNot { loadedIds.contains(it.id) }
        var result = notLoaded.filterNot { shownIds.contains(it.id) }
        if (isExhausted(result, batch)) {
            shownIds.clear()
            store.save(shownIds)
            result = notLoaded
            if (isExhausted(result, batch)) {
                loadedIds.clear()
                result = batch
            }
        }
        loadedIds.addAll(result.map { it.id })
        return result
    }

    @Synchronized
    fun markShown(ids: List<String>) {
        if (ids.all { shownIds.contains(it) }) {
            return
        }
        ids.forEach {
            // re-adding moves it to the end, so the oldest are forgotten first
            shownIds.remove(it)
            shownIds.add(it)
        }
        while (shownIds.size > maxRemembered) {
            shownIds.remove(shownIds.first())
        }
        store.save(shownIds)
    }

    private fun isExhausted(fresh: List<Asset>, batch: List<Asset>) =
        batch.isNotEmpty() && fresh.size < batch.size * minNewFraction
}
