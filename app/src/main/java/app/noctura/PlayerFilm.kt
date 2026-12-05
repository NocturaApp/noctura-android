// Un film pornit în player: întâi ecranul de pornire (caut surse, pornesc
// filmul), apoi butoanele peste film și, deasupra lor, ce poate apărea: „Sari
// peste intro”, panourile din dreapta, foaia „Altă sursă” și finalul
// („Urmează” sau „Ai terminat serialul”, vezi PlayerEnd).
package app.noctura

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.getPrefs

@Composable
fun PlayerFilm(request: PlayRequest, mpv: Mpv, onExit: () -> Unit, onSwitch: (PlayRequest) -> Unit) {
    val context = LocalContext.current
    val state = remember { PlayerState() }
    var panel by remember { mutableStateOf(PlayerPanel.None) }
    var choosing by remember { mutableStateOf(false) }
    var series by remember { mutableStateOf<SeriesInPlayer?>(null) }
    var chapters by remember { mutableStateOf("[]") }
    LaunchedEffect(Unit) {
        val prefs = withContext(Dispatchers.IO) { getPrefs() }
        applySubtitlePrefs(prefs)
        state.shielded = prefs.proxy.isNotEmpty() || vpnOn(context)
        launch { series = withContext(Dispatchers.IO) { seriesInPlayer(request) } }
        launch { findFilmSubtitles(request, mpv, state, prefs) }
        startFilm(request, mpv, state)
    }
    LaunchedEffect(state.playing) { if (state.playing) watchProgress(state) }
    LaunchedEffect(mpv.loaded) {
        if (!mpv.loaded) return@LaunchedEffect
        chapters = mpvChapters()
        skipCommentary()
    }
    // Zece secunde de încărcare la rând: sursa s-a împotmolit.
    LaunchedEffect(mpv.buffering, state.playing) {
        state.stalled = false
        if (!mpv.buffering || !state.playing) return@LaunchedEffect
        delay(10_000)
        state.stalled = true
    }
    // La ieșire: progresul se salvează și pleacă la server, torrentul trece pe
    // pauză. Pe un fir separat, ca ecranul să se închidă imediat.
    // O pornire se numără o dată, nu la fiecare schimbare de sursă.
    var counted by remember { mutableStateOf(false) }
    LaunchedEffect(state.playing) {
        if (!state.playing || counted) return@LaunchedEffect
        counted = true
        noteStarted(request)
    }
    DisposableEffect(Unit) {
        onDispose {
            noteWatched(request, mpv.position, mpv.duration)
            val hash = state.infoHash ?: return@onDispose
            val watched = watched(request, hash, state.fileIndex, mpv.position, mpv.duration)
            Thread { leave(hash, watched) }.start()
        }
    }
    if (!state.playing) {
        PlayerWaiting(request.title, state, onExit)
        return
    }
    MediaSessionFor(episodeTitle(request), mpv)
    val open = { which: PlayerPanel -> panel = which }
    val next = series?.next
    val acts = PlayerActs(onExit, { choosing = true }, open, series != null, next?.let { { onSwitch(it) } })
    PlayerControls(episodeTitle(request), mpv, state, acts)
    if (mpv.buffering) Buffering(state.progress)
    SkipButton(chapters, mpv)
    PlayerPanels(panel, request, series, state, mpv, onSwitch) { panel = PlayerPanel.None }
    if (choosing) SourceSheet(request, state.stalled, onDismiss = { choosing = false }, onPlay = onSwitch)
    PlayerEnd(series, chapters, mpv, onSwitch, onExit)
}

@Composable
private fun PlayerPanels(panel: PlayerPanel, request: PlayRequest, series: SeriesInPlayer?, state: PlayerState, mpv: Mpv, onSwitch: (PlayRequest) -> Unit, onClose: () -> Unit) {
    when (panel) {
        PlayerPanel.None -> {}
        PlayerPanel.Tracks -> TracksPanel(state, onClose)
        PlayerPanel.Speed -> SpeedPanel(mpv, onClose)
        PlayerPanel.Episodes -> EpisodesPanel(request, series, onSwitch, onClose)
        PlayerPanel.Stats -> StatsPanel(state, mpv, onClose)
    }
}

/// „Breaking Bad · S2:E5”, ca omul să știe ce episod vede.
fun episodeTitle(request: PlayRequest): String {
    val season = request.season ?: return request.title
    return "${request.title} · S$season:E${request.episode}"
}
