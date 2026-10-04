package nl.giejay.mediaslider.nowplaying

import android.service.notification.NotificationListenerService

/**
 * Does nothing itself. Android only lets an app read other apps' media sessions (song, artist)
 * when it has notification access, and that access is granted to a listener service. Android TV
 * has no screen for it, so it is granted over adb:
 * `adb shell cmd notification allow_listener <app id>/nl.giejay.mediaslider.nowplaying.NowPlayingListener`
 */
class NowPlayingListener : NotificationListenerService()
