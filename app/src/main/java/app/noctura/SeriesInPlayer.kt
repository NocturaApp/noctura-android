// Serialul filmului pornit, citit o dată din Cinemeta la deschiderea playerului:
// episoadele (pentru lista din player), episodul următor (pentru „Urmează”) și
// dacă acesta e ultimul (pentru „Ai terminat serialul”). Sezonul 0 (extra,
// trailere) nu intră nicăieri.
package app.noctura

import uniffi.noctura_mobile.Details
import uniffi.noctura_mobile.Episode
import uniffi.noctura_mobile.titleDetails

class SeriesInPlayer(val details: Details, val episodes: List<Episode>, val next: PlayRequest?, val last: Boolean)

fun seriesInPlayer(request: PlayRequest): SeriesInPlayer? {
    val season = request.season ?: return null
    val episode = request.episode ?: return null
    val details = titleDetails("series", request.id.substringBefore(':')) ?: return null
    val episodes = details.episodes.filter { it.season > 0u }.sortedWith(compareBy({ it.season }, { it.number }))
    val at = episodes.indexOfFirst { it.season.toInt() == season && it.number.toInt() == episode }
    if (at < 0) return SeriesInPlayer(details, episodes, null, false)
    val next = episodes.getOrNull(at + 1)?.let { episodeRequest(request, it) }
    return SeriesInPlayer(details, episodes, next, last = at == episodes.lastIndex)
}

/// Același serial, alt episod; sursa aleasă de om ținea de episodul vechi.
fun episodeRequest(request: PlayRequest, episode: Episode) =
    request.copy(id = episode.id, season = episode.season.toInt(), episode = episode.number.toInt(), link = null)
