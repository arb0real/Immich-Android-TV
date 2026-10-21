package nl.giejay.android.tv.immich.screensaver

import com.google.common.truth.Truth.assertThat
import nl.giejay.android.tv.immich.api.model.Asset
import org.junit.Test

class ShownAssetsTest {
    @Test
    fun `drops assets that an earlier batch of this run already returned`() {
        val shown = ShownAssets(MemoryShownAssetStore())
        shown.takeUnseen(assets("a", "b", "c"))

        assertThat(ids(shown.takeUnseen(assets("b", "c", "d", "e")))).containsExactly("d", "e").inOrder()
    }

    @Test
    fun `drops duplicates within one batch`() {
        assertThat(ids(ShownAssets(MemoryShownAssetStore()).takeUnseen(assets("a", "b", "a")))).containsExactly("a", "b").inOrder()
    }

    @Test
    fun `remembers shown assets across runs, but not assets that were only loaded`() {
        val store = MemoryShownAssetStore()
        ShownAssets(store).apply {
            takeUnseen(assets("a", "b", "c"))
            markShown(listOf("a", "b"))
        }

        assertThat(ids(ShownAssets(store).takeUnseen(assets("a", "b", "c", "d")))).containsExactly("c", "d").inOrder()
    }

    @Test
    fun `starts a new round with the whole batch when almost everything in it was shown`() {
        val store = MemoryShownAssetStore((1..19).map { "$it" })
        val shown = ShownAssets(store, minNewFraction = 0.1)

        // 1 new out of 20 is below 10%: the pool is exhausted, so show the batch again
        val batch = assets(*(1..20).map { "$it" }.toTypedArray())
        assertThat(shown.takeUnseen(batch)).isEqualTo(batch)
        assertThat(store.ids).isEmpty()
    }

    @Test
    fun `a new round leaves out assets already loaded in this run`() {
        val shown = ShownAssets(MemoryShownAssetStore((3..20).map { "$it" }), minNewFraction = 0.1)
        shown.takeUnseen(assets("1", "2"))

        val round = shown.takeUnseen(assets(*(1..20).map { "$it" }.toTypedArray()))
        assertThat(ids(round)).containsExactlyElementsIn((3..20).map { "$it" }).inOrder()
    }

    @Test
    fun `never turns a non-empty batch into an empty one`() {
        val shown = ShownAssets(MemoryShownAssetStore())
        shown.takeUnseen(assets("a", "b"))

        assertThat(ids(shown.takeUnseen(assets("a", "b")))).containsExactly("a", "b")
    }

    @Test
    fun `empty batch stays empty`() {
        assertThat(ShownAssets(MemoryShownAssetStore()).takeUnseen(emptyList())).isEmpty()
    }

    @Test
    fun `forgets the oldest shown assets beyond the limit`() {
        val store = MemoryShownAssetStore()
        ShownAssets(store, maxRemembered = 3).markShown(listOf("a", "b", "c", "d"))

        assertThat(store.ids).containsExactly("b", "c", "d").inOrder()
    }

    private fun ids(assets: List<Asset>) = assets.map { it.id }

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

internal class MemoryShownAssetStore(initial: List<String> = emptyList()) : ShownAssetStore {
    var ids: List<String> = initial
        private set

    override fun load(): List<String> = ids

    override fun save(ids: Collection<String>) {
        this.ids = ids.toList()
    }
}
