// Genurile și epocile din „Ce-ți place?”, aceleași ca pe desktop. Se salvează la
// fiecare atingere în rândul „taste/start” (taste_start.rs), pe care îl citește
// și Acasă (genurile alese vin primele) și pe care Noctura Server îl duce și pe
// calculator. „Clasice” adună anii '30–'60, ca pe desktop.
package app.noctura

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.StartTaste
import uniffi.noctura_mobile.setStartTaste

val TASTE_GENRES = listOf(
    "Action", "Adventure", "Animation", "Biography", "Comedy", "Crime", "Documentary", "Drama", "Family", "Fantasy",
    "History", "Horror", "Mystery", "Romance", "Sci-Fi", "Sport", "Thriller", "War", "Western",
)
val TASTE_ERAS = listOf(listOf(1930u, 1940u, 1950u, 1960u), listOf(1970u), listOf(1980u), listOf(1990u), listOf(2000u), listOf(2010u), listOf(2020u))

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TasteChips(taste: TasteState) {
    val classics = stringResource(R.string.era_classics)
    ChipsTitle(stringResource(R.string.genres))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (genre in TASTE_GENRES) Chip(genreName(genre), genre in taste.genres) {
            if (!taste.genres.remove(genre)) taste.genres.add(genre)
            saveStart(taste)
        }
    }
    ChipsTitle(stringResource(R.string.setup_eras))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (decades in TASTE_ERAS) Chip(if (decades.size > 1) classics else eraName(decades[0]), decades[0] in taste.eras) {
            if (decades[0] in taste.eras) taste.eras.removeAll(decades) else taste.eras.addAll(decades)
            saveStart(taste)
        }
    }
}

@Composable
fun ChipsTitle(text: String) {
    Text(text, color = Noctura.Text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 18.dp, bottom = 10.dp))
}

/// „'90” pentru anii de dinainte de 2000, „2010” după, cum scrie desktopul.
private fun eraName(decade: UInt): String = if (decade < 2000u) "'${decade % 100u}" else "$decade"

/// Copia se face aici, pe firul interfeței; scrierea pe disc merge pe alt fir.
private fun saveStart(taste: TasteState) {
    val start = StartTaste(taste.genres.toList(), taste.eras.toList())
    Thread { setStartTaste(start) }.start()
}
