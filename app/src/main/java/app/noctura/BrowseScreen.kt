// Paginile Filme și Seriale, deschise din pastilele de pe Acasă, ca pe Netflix
// pe telefon și ca filele Filme și Seriale de pe desktop: genurile ca pastile
// deasupra și o grilă de postere, câte trei pe rând, care se umple pe măsură ce
// omul ajunge jos (`BrowseGrid.kt`).
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.Card
import uniffi.noctura_mobile.browseGenres
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@Composable
fun BrowseScreen(kind: String, onBack: () -> Unit, onOpen: (Card) -> Unit) {
    var genres by remember { mutableStateOf<List<String>>(emptyList()) }
    // Gol înseamnă toate genurile.
    var genre by remember { mutableStateOf("") }
    LaunchedEffect(kind) { genres = withContext(Dispatchers.IO) { browseGenres(kind) } }
    val title = text(if (kind == "series") R.string.series else R.string.movies)
    Column(Modifier.fillMaxSize().background(Noctura.Bg).navigationBarsPadding()) {
        PageBar(title, onBack)
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { Chip(text(R.string.all), lit = genre == "") { genre = "" } }
            items(genres) { name -> Chip(genreName(name), lit = genre == name) { genre = name } }
        }
        key(genre) { BrowseGrid(kind, genre, onOpen) }
    }
}
