// Butoanele de pe căști, din mașină și de pe ceas, ca „Now Playing” de pe desktop
// (now_playing.rs): Android le trimite aplicației care are o sesiune media
// activă. Pauza, pornirea și ±10 secunde merg în mpv; poziția și titlul se
// trimit înapoi, ca sistemul să le arate.
package app.noctura

import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

private const val ACTIONS = PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_PLAY_PAUSE or
    PlaybackState.ACTION_SEEK_TO or PlaybackState.ACTION_FAST_FORWARD or PlaybackState.ACTION_REWIND

@Composable
fun MediaSessionFor(title: String, mpv: Mpv) {
    val context = LocalContext.current
    val session = remember { mediaSession(context, mpv) }
    DisposableEffect(Unit) { onDispose { session.release() } }
    LaunchedEffect(title, mpv.duration) {
        val about = MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, title)
            .putLong(MediaMetadata.METADATA_KEY_DURATION, (mpv.duration * 1000).toLong())
        session.setMetadata(about.build())
    }
    // Poziția se trimite la pauză și la fiecare 5 secunde; sistemul o duce singur între ele.
    LaunchedEffect(mpv.paused, (mpv.position / 5).toInt(), mpv.speed) {
        val playing = if (mpv.paused) PlaybackState.STATE_PAUSED else PlaybackState.STATE_PLAYING
        val now = PlaybackState.Builder().setActions(ACTIONS)
            .setState(playing, (mpv.position * 1000).toLong(), if (mpv.paused) 0f else mpv.speed.toFloat())
        session.setPlaybackState(now.build())
    }
}

private fun mediaSession(context: Context, mpv: Mpv): MediaSession {
    val session = MediaSession(context, "Noctura")
    session.setCallback(object : MediaSession.Callback() {
        override fun onPlay() { if (mpv.paused) mpv.togglePause() }
        override fun onPause() = mpv.pause()
        override fun onSeekTo(pos: Long) = mpv.seekTo(pos / 1000.0)
        override fun onFastForward() = mpv.seekBy(10)
        override fun onRewind() = mpv.seekBy(-10)
    })
    session.isActive = true
    return session
}
