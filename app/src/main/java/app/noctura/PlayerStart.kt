// Pornirea filmului, pas cu pas: sursele de la add-on-uri, apoi cursa dintre
// cele mai bune torrente, apoi adresa dată lui mpv. Fiecare pas care nu merge
// lasă un mesaj pe care omul îl poate înțelege.
package app.noctura

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.findSources
import uniffi.noctura_mobile.installedAddons
import uniffi.noctura_mobile.playingStats
import uniffi.noctura_mobile.resumeAt
import uniffi.noctura_mobile.startPlaying
import uniffi.noctura_mobile.stopPlaying

suspend fun startFilm(request: PlayRequest, mpv: Mpv, state: PlayerState) {
    val sources = withContext(Dispatchers.IO) { findSources(request.kind, request.id) }
    if (sources.isEmpty()) {
        fail(state, noSources())
        return
    }
    state.message = "Am găsit ${sources.size} surse. Pornesc filmul…"
    val started = withContext(Dispatchers.IO) {
        val started = startPlaying(sources, request.season?.toUInt(), request.episode?.toUInt())
        // Omul a ieșit cât așteptam: torrentul pornit nu mai are cine să-l oprească.
        if (!isActive) started.infoHash?.let { stopPlaying(it) }
        started
    }
    state.infoHash = started.infoHash
    state.fileIndex = started.fileIndex
    val url = started.url
    if (url == null) {
        fail(state, started.error ?: "Filmul nu a pornit.")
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
        return "Nu ai încă niciun add-on de surse. Adaugă unul din Setări."
    }
    return "Add-on-urile tale nu au surse pentru acest titlu."
}

private fun fail(state: PlayerState, message: String) {
    state.message = message
    state.failed = true
}
