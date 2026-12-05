// „Detalii stream”, ca pe desktop (player_stats.rs): ce primește playerul acum.
// Din torrent: câți oameni îl dau, cât de repede vine și cât s-a descărcat. Din
// mpv: imaginea, sunetul, decodarea și câte secunde are deja în față. Se citesc
// din nou în fiecare secundă cât panoul e deschis.
package app.noctura

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.jdtech.mpv.MPVLib
import kotlinx.coroutines.delay

@Composable
fun StatsPanel(state: PlayerState, mpv: Mpv, onClose: () -> Unit) {
    var lines by remember { mutableStateOf(emptyList<Pair<Int, String>>()) }
    LaunchedEffect(Unit) {
        while (true) {
            lines = statLines(state, mpv)
            delay(1000)
        }
    }
    SidePanel(stringResource(R.string.stream_details), onClose) {
        for ((label, value) in lines) item { StatLine(stringResource(label), value) }
    }
}

private fun statLines(state: PlayerState, mpv: Mpv): List<Pair<Int, String>> {
    val lines = mutableListOf<Pair<Int, String>>()
    state.progress?.let { progress ->
        lines.add(R.string.stats_peers to progress.peers.toString())
        lines.add(R.string.stats_speed to "%.1f MB/s".format(progress.mibPerS))
        lines.add(R.string.stats_done to "%.0f%%".format(progress.done * 100))
    }
    lines.add(R.string.stats_cached to "%.0f s".format(mpv.cached))
    val width = MPVLib.getPropertyInt("video-params/w")
    val height = MPVLib.getPropertyInt("video-params/h")
    val codec = MPVLib.getPropertyString("video-format") ?: ""
    if (width != null && height != null) lines.add(R.string.stats_video to "${width}×$height $codec".trim())
    MPVLib.getPropertyString("audio-codec-name")?.let { audio ->
        val channels = MPVLib.getPropertyString("audio-params/hr-channels") ?: ""
        lines.add(R.string.stats_audio to "$audio $channels".trim())
    }
    val hardware = MPVLib.getPropertyString("hwdec-current").let { it != null && it != "no" && it.isNotEmpty() }
    lines.add(R.string.stats_decoder to text(if (hardware) R.string.stats_hw else R.string.stats_sw))
    return lines
}

@Composable
private fun StatLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 9.dp)) {
        Text(label, color = Noctura.TextMuted, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Text(value, color = Noctura.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
    }
}
