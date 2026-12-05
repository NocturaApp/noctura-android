// Lista episoadelor din player, ca pe desktop (player_episodes.rs): toate
// episoadele serialului, cu cel pornit bifat. O atingere pornește episodul, ca
// „Urmează”, fără să mai ieși din player.
package app.noctura

import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

@Composable
fun EpisodesPanel(request: PlayRequest, series: SeriesInPlayer?, onPlay: (PlayRequest) -> Unit, onClose: () -> Unit) {
    SidePanel(stringResource(R.string.episodes), onClose) {
        if (series == null) {
            item { SearchWaiting() }
            return@SidePanel
        }
        items(series.episodes, key = { it.id }) { episode ->
            val playing = episode.season.toInt() == request.season && episode.number.toInt() == request.episode
            val name = "S${episode.season}:E${episode.number} · ${episode.title}"
            TrackLine(name, playing) { if (!playing) onPlay(episodeRequest(request, episode)) }
        }
    }
}
