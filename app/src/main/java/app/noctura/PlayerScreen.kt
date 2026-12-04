// Ce se vede în player: întâi ecranul de pornire (caut surse, pornesc
// filmul), apoi filmul cu butoanele peste el. Suprafața video există de la
// început, ca mpv s-o aibă gata când vine adresa filmului.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import uniffi.noctura_mobile.Progress
import uniffi.noctura_mobile.stopPlaying

class PlayerState {
    var message by mutableStateOf("Caut surse…")
    var failed by mutableStateOf(false)
    var playing by mutableStateOf(false)
    // Cifrele torrentului, arătate cât filmul se încarcă.
    var progress by mutableStateOf<Progress?>(null)
    var infoHash: String? = null
    var fileIndex: UInt = 0u
}

@Composable
fun PlayerScreen(request: PlayRequest, mpv: Mpv, onExit: () -> Unit) {
    val state = remember { PlayerState() }
    LaunchedEffect(Unit) { startFilm(request, mpv, state) }
    LaunchedEffect(state.playing) { if (state.playing) watchProgress(state) }
    LaunchedEffect(mpv.ended) { if (mpv.ended) onExit() }
    // La ieșire torrentul trece pe pauză; pe un fir separat, ca ecranul să se
    // închidă imediat.
    DisposableEffect(Unit) {
        onDispose { state.infoHash?.let { hash -> Thread { stopPlaying(hash) }.start() } }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        MpvSurface(mpv, Modifier.fillMaxSize())
        if (state.playing) {
            PlayerControls(request.title, mpv, onExit)
            if (mpv.buffering) Buffering(state.progress)
        } else {
            PlayerWaiting(request.title, state, onExit)
        }
    }
}
