package nl.giejay.android.tv.immich.screensaver

import nl.giejay.android.tv.immich.api.model.Asset

/**
 * Remembers which assets the screensaver already loaded, so a photo is not shown again until
 * most of the pool has been shown once. Random sources return independent batches, and without
 * this a later batch repeats photos from earlier ones.
 *
 * When fewer than [minNewFraction] of a batch is new, the pool is nearly exhausted: a new round
 * starts with that whole batch. A non-empty batch therefore never comes back empty.
 */
internal class ShownAssets(private val minNewFraction: Double = 0.1) {
    private val shownIds = mutableSetOf<String>()

    fun takeUnseen(assets: List<Asset>): List<Asset> {
        val batch = assets.distinctBy { it.id }
        val unseen = batch.filterNot { shownIds.contains(it.id) }
        if (batch.isNotEmpty() && unseen.size < batch.size * minNewFraction) {
            shownIds.clear()
            shownIds.addAll(batch.map { it.id })
            return batch
        }
        shownIds.addAll(unseen.map { it.id })
        return unseen
    }
}
