package nl.giejay.mediaslider.nowplaying

/** What one app's media session reports (e.g. Spotify). */
data class MediaSessionInfo(val packageName: String, val playing: Boolean, val title: String?, val artist: String?)

/** "Song — Artist" of the first session that is playing a titled track, or null when nothing is. */
fun nowPlayingText(sessions: List<MediaSessionInfo>): String? {
    val session = sessions.firstOrNull { it.playing && !it.title.isNullOrBlank() } ?: return null
    val title = session.title!!.trim()
    val artist = session.artist?.trim().orEmpty()
    return if (artist.isEmpty()) title else "$title — $artist"
}
