// Un episod din listă: imaginea lată în stânga, numărul și numele în dreapta,
// data sub ele, iar descrierea pe toată lățimea, tăiată la trei rânduri ca
// lista să rămână ușor de parcurs.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import uniffi.noctura_mobile.Episode

@Composable
fun EpisodeRow(episode: Episode, onPick: (Episode) -> Unit) {
    Column(Modifier.clickable { onPick(episode) }.padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = episode.thumbnail,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(130.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Noctura.Surface),
            )
            Column(Modifier.padding(start = 12.dp)) {
                Text(
                    "${episode.number}. ${episode.title}",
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

/// „2008-01-20” devine „20 ian. 2008”; o dată pe care n-o înțelegem rămâne cum e.
fun niceDate(date: String): String = try {
    LocalDate.parse(date).format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("ro")))
} catch (error: Exception) {
    date
}
