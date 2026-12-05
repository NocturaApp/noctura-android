// Episoadele unui serial: sezoanele ca butoane pe un rând (ușor de atins cu
// degetul, fără meniu derulant), apoi episoadele sezonului ales, fiecare cu
// imaginea lui, numele și descrierea, ca pe Netflix pe telefon. Atingerea
// unui episod îl pornește. Episoadele începute au o bară, cele văzute o bifă.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.Episode
import uniffi.noctura_mobile.Seen
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@Composable
fun Episodes(episodes: List<Episode>, seen: List<Seen>, resumeSeason: UInt?, onPick: (Episode) -> Unit) {
    val seasons = episodes.map { it.season }.distinct()
    // Pagina se deschide la sezonul la care a rămas omul, nu mereu la primul.
    val start = resumeSeason?.takeIf { it in seasons } ?: seasons.first()
    var season by remember(episodes, start) { mutableStateOf(start) }

    Column(Modifier.padding(top = 20.dp)) {
        RowTitle(stringResource(R.string.episodes))
        if (seasons.size > 1) {
            SeasonPicker(seasons, season, onPick = { season = it })
        }
        for (episode in episodes) {
            if (episode.season == season) {
                EpisodeRow(episode, seen.find { it.season == episode.season && it.episode == episode.number }, onPick)
            }
        }
    }
}

@Composable
private fun SeasonPicker(seasons: List<UInt>, current: UInt, onPick: (UInt) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(bottom = 8.dp),
    ) {
        items(seasons) { season ->
            val picked = season == current
            Box(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (picked) Noctura.Accent else Noctura.Surface)
                    .clickable { onPick(season) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(
                    stringResource(R.string.season_n, season.toInt()),
                    color = Noctura.Text,
                    fontSize = 14.sp,
                    fontWeight = if (picked) FontWeight.Bold else FontWeight.Normal,
                )
            }
        }
    }
}
