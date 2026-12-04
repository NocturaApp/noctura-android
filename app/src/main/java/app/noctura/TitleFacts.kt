// Rândul scurt de sub numele titlului: anul, durata și nota IMDb, ca pe
// Netflix („2023 · 2 h 13 min · ★ 7,8”). Ce lipsește la un titlu nu apare.
package app.noctura

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.Details

@Composable
fun TitleFacts(details: Details) {
    Row(
        Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        details.year?.let { Fact(it.toString()) }
        details.minutes?.let { Fact(duration(it.toInt())) }
        if (details.episodes.isNotEmpty()) {
            Fact(seasons(details.episodes.last().season.toInt()))
        }
        details.rating?.let {
            Text("★ " + "%.1f".format(it), color = Noctura.Accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun Fact(text: String) {
    Text(text, color = Noctura.TextMuted, fontSize = 14.sp)
}

fun duration(minutes: Int): String = when {
    minutes < 60 -> "$minutes min"
    minutes % 60 == 0 -> "${minutes / 60} h"
    else -> "${minutes / 60} h ${minutes % 60} min"
}

fun seasons(count: Int): String = if (count == 1) "1 sezon" else "$count sezoane"
