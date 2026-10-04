package nl.giejay.mediaslider.nowplaying

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import timber.log.Timber

/** Watches the media sessions of other apps and reports [nowPlayingText] whenever it changes. */
object NowPlayingMonitor {
    private var loggedNoAccess = false

    /** Calls [onChange] on the main thread, now and on every change, until the result is closed. */
    fun observe(context: Context, onChange: (String?) -> Unit): AutoCloseable {
        val appContext = context.applicationContext
        val manager = appContext.getSystemService(MediaSessionManager::class.java)
        val listener = ComponentName(appContext, NowPlayingListener::class.java)
        val handler = Handler(Looper.getMainLooper())
        var controllers: List<MediaController> = emptyList()
        var lastText: String? = null

        fun report() {
            val text = nowPlayingText(controllers.map { it.toInfo() })
            if (text != lastText) {
                lastText = text
                Timber.i("Now playing: %s", text ?: "nothing")
            }
            onChange(text)
        }

        val callback = object : MediaController.Callback() {
            override fun onPlaybackStateChanged(state: PlaybackState?) = report()
            override fun onMetadataChanged(metadata: MediaMetadata?) = report()
            override fun onSessionDestroyed() = report()
        }

        fun watch(newControllers: List<MediaController>?) {
            controllers.forEach { it.unregisterCallback(callback) }
            controllers = newControllers.orEmpty()
            controllers.forEach { it.registerCallback(callback, handler) }
            report()
        }

        val sessionsListener = MediaSessionManager.OnActiveSessionsChangedListener { watch(it) }
        try {
            watch(manager.getActiveSessions(listener))
            manager.addOnActiveSessionsChangedListener(sessionsListener, listener, handler)
        } catch (e: SecurityException) {
            if (!loggedNoAccess) {
                loggedNoAccess = true
                Timber.i(
                    "Now playing needs notification access: adb shell cmd notification allow_listener %s",
                    listener.flattenToString()
                )
            }
            onChange(null)
        }

        return AutoCloseable {
            manager.removeOnActiveSessionsChangedListener(sessionsListener)
            controllers.forEach { it.unregisterCallback(callback) }
            controllers = emptyList()
        }
    }

    private fun MediaController.toInfo() = MediaSessionInfo(
        packageName,
        playing = playbackState?.state == PlaybackState.STATE_PLAYING,
        title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE),
        artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
    )
}
