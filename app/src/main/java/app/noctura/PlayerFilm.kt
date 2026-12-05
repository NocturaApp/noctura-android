// Un film pornit în player: întâi ecranul de pornire (caut surse, pornesc
// filmul), apoi butoanele peste film, panoul cu sunet și subtitrări și foaia
// „Altă sursă”. La seriale, după ultimul minut vine singur episodul următor.
package app.noctura

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.getPrefs
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@Composable
fun PlayerFilm(request: PlayRequest, mpv: Mpv, onExit: () -> Unit, onSwitch: (PlayRequest) -> Unit) {
    val state = remember { PlayerState() }
    var panel by remember { mutableStateOf(false) }
    var choosing by remember { mutableStateOf(false) }
    var next by remember { mutableStateOf<PlayRequest?>(null) }
    LaunchedEffect(Unit) {
        val prefs = withContext(Dispatchers.IO) { getPrefs() }
        applySubtitlePrefs(prefs)
        launch { next = withContext(Dispatchers.IO) { nextEpisode(request) } }
        launch { findFilmSubtitles(request, mpv, state, prefs) }
        startFilm(request, mpv, state)
    }
    LaunchedEffect(state.playing) { if (state.playing) watchProgress(state) }
    LaunchedEffect(mpv.ended) {
        if (!mpv.ended) return@LaunchedEffect
        val after = next
        if (after != null) onSwitch(after) else onExit()
    }
    // La ieșire: progresul se salvează și pleacă la server, torrentul trece pe
    // pauză. Pe un fir separat, ca ecranul să se închidă imediat.
    DisposableEffect(Unit) {
        onDispose {
            val hash = state.infoHash ?: return@onDispose
            val watched = watched(request, hash, state.fileIndex, mpv.position, mpv.duration)
            Thread { leave(hash, watched) }.start()
        }
    }
    if (!state.playing) {
        PlayerWaiting(request.title, state, onExit)
        return
    }
    val after = next
    val acts = PlayerActs(onExit, { panel = true }, { choosing = true }, after?.let { { onSwitch(it) } })
    PlayerControls(episodeTitle(request), mpv, acts)
    if (mpv.buffering) Buffering(state.progress)
    if (panel) TracksPanel(state, onClose = { panel = false })
    if (choosing) SourceSheet(request, onDismiss = { choosing = false }, onPlay = onSwitch)
}

/// „Breaking Bad · S2:E5”, ca omul să știe ce episod vede.
fun episodeTitle(request: PlayRequest): String {
    val season = request.season ?: return request.title
    return "${request.title} · S$season:E${request.episode}"
}
