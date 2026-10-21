package nl.giejay.android.tv.immich.screensaver

import com.google.common.truth.Truth.assertThat
import nl.giejay.android.tv.immich.api.model.Asset
import org.junit.Test

class ShownAssetsTest {
    @Test
    fun `drops assets that an earlier batch already returned`() {
        val shown = ShownAssets()
        shown.takeUnseen(assets("a", "b", "c"))

        assertThat(shown.takeUnseen(assets("b", "c", "d", "e")).map { it.id }).containsExactly("d", "e").inOrder()
    }

    @Test
    fun `drops duplicates within one batch`() {
        assertThat(ShownAssets().takeUnseen(assets("a", "b", "a")).map { it.id }).containsExactly("a", "b").inOrder()
    }

    @Test
    fun `starts a new round with the whole batch when almost everything in it was shown`() {
        val shown = ShownAssets(minNewFraction = 0.1)
        shown.takeUnseen(assets(*(1..19).map { "$it" }.toTypedArray()))

        // 1 new out of 20 is below 10%: the pool is exhausted, so show the batch again
        val batch = assets(*(1..20).map { "$it" }.toTypedArray())
        assertThat(shown.takeUnseen(batch)).isEqualTo(batch)
        // the new round remembers that batch
        assertThat(shown.takeUnseen(assets("5", "21")).map { it.id }).containsExactly("21")
    }

    @Test
    fun `never turns a non-empty batch into an empty one`() {
        val shown = ShownAssets()
        shown.takeUnseen(assets("a", "b"))

        assertThat(shown.takeUnseen(assets("a", "b")).map { it.id }).containsExactly("a", "b")
    }

    @Test
    fun `empty batch stays empty`() {
        assertThat(ShownAssets().takeUnseen(emptyList())).isEmpty()
    }

    private fun assets(vararg ids: String) = ids.map { id ->
        Asset(
            id = id,
            type = "IMAGE",
            deviceAssetId = null,
            exifInfo = null,
            fileModifiedAt = null,
            albumName = null,
            people = null,
            tags = null,
            originalPath = null,
            originalFileName = null
        )
    }
}
