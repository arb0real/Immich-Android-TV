package nl.giejay.mediaslider.view

import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Test

class SlideshowKeysTest {
    @Test
    fun playPausePauses() {
        listOf(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.KEYCODE_MEDIA_PLAY, KeyEvent.KEYCODE_MEDIA_PAUSE)
            .forEach { assertEquals(SlideshowKeyAction.TOGGLE_PAUSE, slideshowKeyAction(it, false)) }
    }

    @Test
    fun leftRightChangeSlides() {
        assertEquals(SlideshowKeyAction.NEXT, slideshowKeyAction(KeyEvent.KEYCODE_DPAD_RIGHT, false))
        assertEquals(SlideshowKeyAction.PREVIOUS, slideshowKeyAction(KeyEvent.KEYCODE_DPAD_LEFT, false))
    }

    @Test
    fun upTogglesDebug() {
        assertEquals(SlideshowKeyAction.TOGGLE_DEBUG, slideshowKeyAction(KeyEvent.KEYCODE_DPAD_UP, false))
    }

    @Test
    fun selectBackDownAndSeekKeepDefault() {
        listOf(KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_BACK,
            KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_MEDIA_FAST_FORWARD, KeyEvent.KEYCODE_MEDIA_REWIND)
            .forEach { assertEquals(SlideshowKeyAction.DEFAULT, slideshowKeyAction(it, false)) }
    }

    @Test
    fun otherKeysAreIgnored() {
        listOf(KeyEvent.KEYCODE_MENU, KeyEvent.KEYCODE_A, KeyEvent.KEYCODE_SETTINGS)
            .forEach { assertEquals(SlideshowKeyAction.IGNORE, slideshowKeyAction(it, false)) }
    }

    @Test
    fun controllerVisibleKeepsDefaultForDpad() {
        listOf(KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_DPAD_UP)
            .forEach { assertEquals(SlideshowKeyAction.DEFAULT, slideshowKeyAction(it, true)) }
    }
}
