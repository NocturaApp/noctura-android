// Torentele pornite de când e deschisă aplicația, sub Setări → Stocare, ca
// meniul de descărcări de pe desktop: numele, cât s-a descărcat, vitezele și ce
// face fiecare. Lista se citește din nou la două secunde cât e pe ecran; un
// torrent care nu e în player se poate opri (de exemplu un seed).
package app.noctura

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.DownloadRow
import uniffi.noctura_mobile.downloads
import uniffi.noctura_mobile.stopDownload

@Composable
fun DownloadsList() {
    var rows by remember { mutableStateOf<List<DownloadRow>>(emptyList()) }
    LaunchedEffect(Unit) {
        while (true) {
            rows = withContext(Dispatchers.IO) { downloads() }
            delay(2000)
        }
    }
    if (rows.isEmpty()) return
    ChoiceLabel(stringResource(R.string.downloads_now, rows.size))
    for (row in rows) DownloadLine(row) { Thread { stopDownload(row.infoHash) }.start() }
}

@Composable
private fun DownloadLine(row: DownloadRow, onStop: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(row.name, color = Noctura.Text, fontWeight = FontWeight.Medium, maxLines = 1,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            if (row.doing != "playing" && row.doing != "paused") {
                TextButton(onClick = onStop) { Text(stringResource(R.string.stop), color = Noctura.Accent) }
            }
        }
        LinearProgressIndicator(progress = { row.done.toFloat() }, color = Noctura.Accent,
            trackColor = Noctura.Surface, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
        val speeds = "↓ %.1f  ↑ %.1f MB/s".format(row.down, row.up)
        Text("${doingText(row.doing)} · ${(row.done * 100).toInt()}% · $speeds", color = Noctura.TextMuted, fontSize = 13.sp)
    }
}

@Composable
private fun doingText(doing: String): String = when (doing) {
    "playing" -> stringResource(R.string.doing_playing)
    "seeding" -> stringResource(R.string.doing_seeding)
    "paused" -> stringResource(R.string.doing_paused)
    else -> stringResource(R.string.doing_busy)
}
