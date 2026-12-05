// Pornirea filmului, pas cu pas: sursele de la add-on-uri, apoi cursa dintre
// cele mai bune torrente, apoi adresa dată lui mpv. Fiecare pas care nu merge
// lasă un mesaj pe care omul îl poate înțelege.
package app.noctura

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.Source
import uniffi.noctura_mobile.Started
import uniffi.noctura_mobile.findSources
import uniffi.noctura_mobile.installedAddons
import uniffi.noctura_mobile.playingStats
import uniffi.noctura_mobile.resumeAt
import uniffi.noctura_mobile.startPlaying
import uniffi.noctura_mobile.stopPlaying

suspend fun startFilm(request: PlayRequest, mpv: Mpv, state: PlayerState) {
    // Episodul pornit dinainte, pe la finalul celui de dinainte (Prefetch).
    val ready = Prefetch.take(request)
    if (ready != null) {
        play(request, ready, mpv, state)
        return
    }
    val found = withContext(Dispatchers.IO) { findSources(request.kind, request.id) }
    val sources = toStart(found, request.link)
    if (sources.isEmpty()) {
        fail(state, noSources())
        return
    }
    state.message = text(R.string.found_sources, sources.size)
    val started = withContext(Dispatchers.IO) {
        val started = startPlaying(sources, request.season?.toUInt(), request.episode?.toUInt())
        // Omul a ieșit cât așteptam: torrentul pornit nu mai are cine să-l oprească.
        if (!isActive) started.infoHash?.let { stopPlaying(it) }
        started
    }
    play(request, started, mpv, state)
}

private suspend fun play(request: PlayRequest, started: Started, mpv: Mpv, state: PlayerState) {
    state.infoHash = started.infoHash
    state.fileIndex = started.fileIndex
    val url = started.url
    if (url == null) {
        fail(state, started.error?.let { coreText(it) } ?: text(R.string.film_failed))
        return
    }
    val hash = started.infoHash
    val resume = if (hash == null) 0.0 else withContext(Dispatchers.IO) {
        resumeAt(hash, started.fileIndex, request.id, request.season?.toUInt(), request.episode?.toUInt())
    }
    mpv.load(url, resume)
    state.playing = true
}

/// Cifrele torrentului, o dată pe secundă, cât e deschis playerul.
suspend fun watchProgress(state: PlayerState) {
    val hash = state.infoHash ?: return
    while (true) {
        state.progress = withContext(Dispatchers.IO) { playingStats(hash, state.fileIndex) }
        delay(1000)
    }
}

private suspend fun noSources(): String {
    val addons = withContext(Dispatchers.IO) { installedAddons() }
    if (addons.none { it.streams }) {
        return text(R.string.no_source_addons)
    }
    return text(R.string.addons_no_sources)
}

private fun fail(state: PlayerState, message: String) {
    state.message = message
    state.failed = true
}

/// Sursa aleasă acum în „Altă sursă”, apoi cea aleasă data trecută, pornesc
/// singure, fără cursă; dacă au dispărut între timp, alegem noi dintre toate.
fun toStart(found: List<Source>, link: String?): List<Source> =
    found.filter { it.link == link }.ifEmpty { found.filter { it.chosen }.take(1) }.ifEmpty { found }
