// Episodul de după cel pornit, din lista Cinemeta a serialului. Sezonul 0
// (extra, trailere) nu intră; după ultimul episod nu mai e nimic.
package app.noctura

import uniffi.noctura_mobile.titleDetails

fun nextEpisode(request: PlayRequest): PlayRequest? {
    val season = request.season ?: return null
    val episode = request.episode ?: return null
    val details = titleDetails("series", request.id.substringBefore(':')) ?: return null
    val episodes = details.episodes.filter { it.season > 0u }.sortedWith(compareBy({ it.season }, { it.number }))
    val at = episodes.indexOfFirst { it.season.toInt() == season && it.number.toInt() == episode }
    if (at < 0) return null
    val next = episodes.getOrNull(at + 1) ?: return null
    return request.copy(id = next.id, season = next.season.toInt(), episode = next.number.toInt(), link = null)
}
