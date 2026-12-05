// Bara de timp de jos: cât a trecut, glisorul și cât durează filmul. Cât omul
// trage de glisor arătăm locul tras; mpv sare acolo abia când ridică degetul,
// ca să nu ceară zeci de salturi torrentului. Pe bară, mai deschis, se vede cât
// are mpv deja în față, ca pe desktop (player_buffer.rs).
package app.noctura

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeBar(mpv: Mpv, modifier: Modifier, onTouch: () -> Unit) {
    var dragged by remember { mutableStateOf<Float?>(null) }
    val length = mpv.duration.coerceAtLeast(1.0)
    val shown = dragged ?: (mpv.position / length).toFloat()
    Row(modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(clock(shown * length), color = Noctura.Text)
        Slider(
            value = shown.coerceIn(0f, 1f),
            onValueChange = { dragged = it; onTouch() },
            onValueChangeFinished = {
                dragged?.let { mpv.seekTo(it * length) }
                dragged = null
            },
            colors = SliderDefaults.colors(thumbColor = Noctura.Accent),
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
            track = { BufferedTrack(shown.coerceIn(0f, 1f), ((mpv.position + mpv.cached) / length).toFloat()) },
        )
        Text(clock(mpv.duration), color = Noctura.Text)
    }
}

@Composable
private fun BufferedTrack(played: Float, buffered: Float) {
    Canvas(Modifier.fillMaxWidth().height(4.dp)) {
        val middle = size.height / 2
        val line = { from: Float, to: Float, color: Color ->
            drawLine(color, Offset(from * size.width, middle), Offset(to.coerceIn(0f, 1f) * size.width, middle), size.height, StrokeCap.Round)
        }
        line(0f, 1f, Noctura.Text.copy(alpha = 0.25f))
        line(0f, buffered, Noctura.Text.copy(alpha = 0.5f))
        line(0f, played, Noctura.Accent)
    }
}

/// 5025 secunde devin „1:23:45”; sub o oră, „23:45”.
fun clock(seconds: Double): String {
    val total = seconds.toLong().coerceAtLeast(0)
    val hours = total / 3600
    val minutes = total % 3600 / 60
    val secs = total % 60
    if (hours > 0) return "%d:%02d:%02d".format(hours, minutes, secs)
    return "%d:%02d".format(minutes, secs)
}
