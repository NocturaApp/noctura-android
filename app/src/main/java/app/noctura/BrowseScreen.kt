// Paginile Filme și Seriale, deschise din pastilele de pe Acasă, ca pe Netflix
// pe telefon și ca filele Filme și Seriale de pe desktop: genurile ca pastile
// deasupra și o grilă de postere, câte trei pe rând, care se umple pe măsură ce
// omul ajunge jos (`BrowseGrid.kt`). După genuri vin cataloagele add-on-urilor
// instalate, cu numele lor, ca filele de pe desktop.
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
import uniffi.noctura_mobile.BrowseSource
import uniffi.noctura_mobile.browseGenres
import uniffi.noctura_mobile.browseSources
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@Composable
fun BrowseScreen(kind: String, onBack: () -> Unit, onOpen: (Card) -> Unit) {
    var genres by remember { mutableStateOf<List<String>>(emptyList()) }
    // Gol înseamnă toate genurile.
    var genre by remember { mutableStateOf("") }
    var sources by remember { mutableStateOf<List<BrowseSource>>(emptyList()) }
    // Un catalog de add-on ales în locul genului; `null` înseamnă Cinemeta.
    var source by remember { mutableStateOf<BrowseSource?>(null) }
    LaunchedEffect(kind) {
        genres = withContext(Dispatchers.IO) { browseGenres(kind) }
        sources = withContext(Dispatchers.IO) { browseSources(kind) }
    }
    val title = text(if (kind == "series") R.string.series else R.string.movies)
    Column(Modifier.fillMaxSize().background(Noctura.Bg).navigationBarsPadding()) {
        PageBar(title, onBack)
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { Chip(text(R.string.all), lit = genre == "" && source == null) { genre = ""; source = null } }
            items(genres) { name -> Chip(genreName(name), lit = genre == name && source == null) { genre = name; source = null } }
            items(sources) { one -> Chip(one.name, lit = source == one) { source = one; genre = "" } }
        }
        key(genre, source) { BrowseGrid(kind, genre, source, onOpen) }
    }
}
