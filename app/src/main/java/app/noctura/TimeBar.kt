// Bara de timp de jos: cât a trecut, glisorul și cât durează filmul. Cât omul
// trage de glisor arătăm locul tras; mpv sare acolo abia când ridică degetul,
// ca să nu ceară zeci de salturi torrentului.
package app.noctura

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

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
            colors = SliderDefaults.colors(
                thumbColor = Noctura.Accent,
                activeTrackColor = Noctura.Accent,
                inactiveTrackColor = Noctura.Text.copy(alpha = 0.3f),
            ),
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
        )
        Text(clock(mpv.duration), color = Noctura.Text)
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
