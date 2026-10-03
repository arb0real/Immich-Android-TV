package nl.giejay.mediaslider.view

import android.view.KeyEvent

enum class SlideshowKeyAction { TOGGLE_PAUSE, NEXT, PREVIOUS, TOGGLE_DEBUG, DEFAULT, IGNORE }

/** Keys that keep their own handling: exit, controller, video seeking and volume. */
private val DEFAULT_KEYS = setOf(
    KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_DPAD_DOWN,
    KeyEvent.KEYCODE_MEDIA_FAST_FORWARD, KeyEvent.KEYCODE_MEDIA_SKIP_FORWARD, KeyEvent.KEYCODE_FORWARD,
    KeyEvent.KEYCODE_MEDIA_REWIND, KeyEvent.KEYCODE_MEDIA_SKIP_BACKWARD,
    KeyEvent.KEYCODE_VOLUME_UP, KeyEvent.KEYCODE_VOLUME_DOWN, KeyEvent.KEYCODE_VOLUME_MUTE
)

/**
 * What a remote key does while the slideshow is shown. Only Play/Pause pauses: a stray press
 * (or a dog on the remote) must never leave the screensaver stuck on one photo.
 */
fun slideshowKeyAction(keyCode: Int, controllerVisible: Boolean): SlideshowKeyAction = when {
    keyCode == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE || keyCode == KeyEvent.KEYCODE_MEDIA_PLAY ||
        keyCode == KeyEvent.KEYCODE_MEDIA_PAUSE -> SlideshowKeyAction.TOGGLE_PAUSE
    controllerVisible -> SlideshowKeyAction.DEFAULT
    keyCode == KeyEvent.KEYCODE_DPAD_RIGHT -> SlideshowKeyAction.NEXT
    keyCode == KeyEvent.KEYCODE_DPAD_LEFT -> SlideshowKeyAction.PREVIOUS
    keyCode == KeyEvent.KEYCODE_DPAD_UP -> SlideshowKeyAction.TOGGLE_DEBUG
    keyCode in DEFAULT_KEYS -> SlideshowKeyAction.DEFAULT
    else -> SlideshowKeyAction.IGNORE
}
