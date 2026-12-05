// „Audio și subtitrări”, ca la Netflix: peste film, sunetul în stânga și
// subtitrările în dreapta. Întâi pistele din film, apoi fișierele de la
// add-on-uri; un fișier ales se descarcă și devine pistă a filmului.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@Composable
fun TracksPanel(state: PlayerState, onClose: () -> Unit) {
    var tracks by remember { mutableStateOf(mpvTracks()) }
    val scope = rememberCoroutineScope()
    val audio = tracks.filter { it.type == "audio" }
    val subs = tracks.filter { it.type == "sub" }
    val files = state.subtitles.orEmpty().filter { it.url !in state.added }
    val pick = { type: String, id: Int? -> selectTrack(type, id); tracks = mpvTracks() }
    // Atingerile nu trec la butoanele filmului de dedesubt.
    val block = remember { MutableInteractionSource() }
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.92f)).clickable(block, indication = null) {}) {
        Row(Modifier.fillMaxSize().padding(horizontal = 48.dp, vertical = 24.dp)) {
            TrackColumn(stringResource(R.string.sound), Modifier.weight(1f)) {
                items(audio) { track -> TrackLine(track.name, track.selected) { pick("audio", track.id) } }
            }
            TrackColumn(stringResource(R.string.subtitles), Modifier.weight(1f)) {
                item { TrackLine(stringResource(R.string.subs_off), subs.none { it.selected }) { pick("sub", null) } }
                items(subs) { track -> TrackLine(track.name, track.selected) { pick("sub", track.id) } }
                items(files) { file ->
                    TrackLine(trackName(0, file.lang, file.addon), false) {
                        scope.launch {
                            withContext(Dispatchers.IO) { addSubtitle(file) }
                            state.added.add(file.url)
                            tracks = mpvTracks()
                        }
                    }
                }
                if (subs.isEmpty() && state.subtitles?.isEmpty() == true) item { TrackNote(stringResource(R.string.no_subtitles)) }
            }
        }
        IconButton(onClick = onClose, modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)) {
            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.back), tint = Noctura.Text)
        }
    }
}
