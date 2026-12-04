// Rândul scurt de sub numele titlului, ca pe desktop: nota IMDb cu eticheta ei,
// apoi anul, durata sau sezoanele („IMDb 7,8  2023 · 2 h 13 min”). Ce lipsește
// la un titlu nu apare.
package app.noctura

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.Details

/// Galbenul IMDb, ca eticheta să fie recunoscută dintr-o privire.
private val ImdbYellow = Color(0xFFF5C518)

@Composable
fun TitleFacts(details: Details) {
    Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        details.rating?.let { rating ->
            Text("IMDb", color = ImdbYellow, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.border(1.dp, ImdbYellow, RoundedCornerShape(3.dp)).padding(horizontal = 4.dp, vertical = 1.dp))
            Text("%.1f".format(rating), color = Noctura.Text, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 6.dp, end = 12.dp))
        }
        Text(facts(details).joinToString(" · "), color = Noctura.TextMuted, fontSize = 14.sp)
    }
}

private fun facts(details: Details): List<String> {
    val list = mutableListOf<String>()
    details.year?.let { list.add(it.toString()) }
    details.minutes?.let { list.add(duration(it.toInt())) }
    if (details.episodes.isNotEmpty()) list.add(seasons(details.episodes.last().season.toInt()))
    return list
}

fun duration(minutes: Int): String = when {
    minutes < 60 -> text(R.string.minutes, minutes)
    minutes % 60 == 0 -> text(R.string.hours, minutes / 60)
    else -> text(R.string.hours_minutes, minutes / 60, minutes % 60)
}

fun seasons(count: Int): String = plural(R.plurals.seasons, count)
