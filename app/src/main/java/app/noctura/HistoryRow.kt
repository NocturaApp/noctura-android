// Un rând din istoric: posterul mic, numele, episodul și ora, apoi „Văzut”
// sau bara cu cât s-a văzut. Titlurile de pe calculator din Internet Archive
// apar și ele, dar nu se deschid: telefonul nu le poate porni încă.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import uniffi.noctura_mobile.Card
import uniffi.noctura_mobile.Resume

@Composable
fun HistoryRow(entry: Resume, onOpen: (Card) -> Unit) {
    val open = if (entry.playable) Modifier.clickable { onOpen(entry.card()) } else Modifier
    Row(open.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Artwork(entry.poster, entry.name, Modifier.size(width = 64.dp, height = 96.dp).clip(RoundedCornerShape(4.dp)))
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Text(entry.name, color = Noctura.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
            Text(subtitle(entry), color = Noctura.TextMuted, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
            if (entry.finished) Seen() else Bar(entry)
        }
    }
}

@Composable
private fun Seen() {
    Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Noctura.Accent, modifier = Modifier.size(16.dp))
        Text(stringResource(R.string.seen), color = Noctura.TextMuted, fontSize = 12.sp, modifier = Modifier.padding(start = 6.dp))
    }
}

@Composable
private fun Bar(entry: Resume) {
    Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f).height(3.dp).background(Color.White.copy(alpha = 0.25f))) {
            Box(Modifier.fillMaxWidth(entry.done).fillMaxHeight().background(Noctura.Accent))
        }
        Text(stringResource(R.string.minutes_left, entry.minutesLeft.toInt()), color = Noctura.TextMuted, fontSize = 12.sp, modifier = Modifier.padding(start = 10.dp))
    }
}

/// „S1:E3 · 20:41” la episoade, doar ora la filme.
private fun subtitle(entry: Resume): String {
    val time = Instant.ofEpochMilli(entry.watchedAt).atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))
    if (entry.season == null || entry.episode == null) return time
    return "S${entry.season}:E${entry.episode} · $time"
}

/// Pagina titlului primește un poster; din istoric știm doar ce trebuie ca să-l deschidem.
fun Resume.card() = Card(id = id, kind = kind, name = name, poster = poster, year = null, rating = null, genres = emptyList())
