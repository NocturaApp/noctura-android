// Ce rămâne după ce omul iese din film: cât a văzut (pentru „Redă” de data
// viitoare, pe orice dispozitiv) și torrentul pus pe pauză. Rulează pe un fir
// separat, după ce ecranul s-a închis.
package app.noctura

import uniffi.noctura_mobile.Watched
import uniffi.noctura_mobile.saveProgress
import uniffi.noctura_mobile.stopPlaying
import uniffi.noctura_mobile.syncNow

fun watched(request: PlayRequest, hash: String, fileIndex: UInt, position: Double, duration: Double) = Watched(
    kind = request.kind,
    id = request.id,
    name = request.title,
    poster = request.poster,
    infoHash = hash,
    fileIndex = fileIndex,
    season = request.season?.toUInt(),
    episode = request.episode?.toUInt(),
    position = position,
    duration = duration,
)

fun leave(hash: String, watched: Watched) {
    // Un film care n-a apucat să pornească nu are ce ține minte.
    if (watched.position > 0) saveProgress(watched)
    stopPlaying(hash)
    syncNow()
}
