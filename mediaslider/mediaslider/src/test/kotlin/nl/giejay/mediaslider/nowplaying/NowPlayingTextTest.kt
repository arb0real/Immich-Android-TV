package nl.giejay.mediaslider.nowplaying

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NowPlayingTextTest {
    private val spotify = MediaSessionInfo("com.spotify.tv.android", playing = true, title = "Geometry", artist = "Virtual Mage")

    @Test
    fun showsSongAndArtistOfWhatIsPlaying() {
        assertEquals("Geometry — Virtual Mage", nowPlayingText(listOf(spotify)))
    }

    @Test
    fun pausedMusicShowsNothing() {
        assertNull(nowPlayingText(listOf(spotify.copy(playing = false))))
    }

    @Test
    fun skipsSessionsWithoutASongTitle() {
        val sling = MediaSessionInfo("com.sling", playing = true, title = null, artist = null)
        assertEquals("Geometry — Virtual Mage", nowPlayingText(listOf(sling, spotify)))
    }

    @Test
    fun titleAloneWhenThereIsNoArtist() {
        assertEquals("Geometry", nowPlayingText(listOf(spotify.copy(artist = " "))))
    }

    @Test
    fun nothingPlaying() {
        assertNull(nowPlayingText(emptyList()))
    }
}
