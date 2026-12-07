package nl.giejay.android.tv.immich.shared.util

import org.junit.Assert.assertEquals
import org.junit.Test

class PortraitPairingTest {
    @Test
    fun unpairedPortraitIsDropped() {
        assertEquals(listOf("a" to "b"), dropUnpairedPortrait(listOf("x"), listOf("a" to "b", "c" to null)))
    }

    @Test
    fun lonePortraitIsKeptWhenNothingElseIsLeft() {
        assertEquals(listOf("c" to null), dropUnpairedPortrait(emptyList<String>(), listOf("c" to null)))
    }

    @Test
    fun pairsAreKept() {
        assertEquals(listOf("a" to "b", "c" to "d"), dropUnpairedPortrait(emptyList<String>(), listOf("a" to "b", "c" to "d")))
    }
}
