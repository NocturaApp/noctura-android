// Un episod din listă: imaginea lată în stânga, numărul și numele în dreapta,
// data sub ele, iar descrierea pe toată lățimea, tăiată la trei rânduri ca
// lista să rămână ușor de parcurs. Ce s-a văzut din el arată `EpisodeImage.kt`.
package app.noctura

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import uniffi.noctura_mobile.Episode
import uniffi.noctura_mobile.Seen

@Composable
fun EpisodeRow(episode: Episode, seen: Seen?, onPick: (Episode) -> Unit) {
    Column(Modifier.clickable { onPick(episode) }.padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EpisodeImage(episode, seen)
            Column(Modifier.padding(start = 12.dp)) {
                // Capitolele de pe archive.org au uneori doar număr în numele fișierului:
                // le numim „Capitolul N”, ca desktopul, în loc de un „1.” gol.
                val name = episode.title.ifBlank { stringResource(R.string.chapter_n, episode.number.toInt()) }
                Text(
                    "${episode.number}. $name",
                    color = Noctura.Text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                episode.released?.let {
                    Text(niceDate(it), color = Noctura.TextMuted, fontSize = 13.sp)
                }
            }
        }
        episode.overview?.let {
            Text(
                it,
                color = Noctura.TextMuted,
                fontSize = 13.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

/// „2008-01-20” devine „20 ian. 2008”, în limba telefonului; o dată pe care
/// n-o înțelegem rămâne cum e.
fun niceDate(date: String): String = try {
    LocalDate.parse(date).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
} catch (error: Exception) {
    date
}
