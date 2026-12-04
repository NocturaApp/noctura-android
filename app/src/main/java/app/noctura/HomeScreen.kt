// Ecranul Acasă: posterul mare de sus și rândurile de dedesubt, ca pe Netflix
// pe telefon. Rândurile vin din miezul Rust (`home_rows`), pe un fir de fundal,
// fiindcă cererile către add-on-uri durează.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.Row
import uniffi.noctura_mobile.homeRows

@Composable
fun HomeScreen() {
    // `null` cât timp rândurile sunt pe drum; o listă goală înseamnă că n-a venit nimic.
    var rows by remember { mutableStateOf<List<Row>?>(null) }
    // Crește la „Încearcă din nou”, ca să pornească iar încărcarea.
    var attempt by remember { mutableIntStateOf(0) }

    LaunchedEffect(attempt) {
        rows = null
        rows = withContext(Dispatchers.IO) { homeRows() }
    }

    val loaded = rows
    when {
        loaded == null -> HomeLoading()
        loaded.isEmpty() -> HomeOffline(onRetry = { attempt += 1 })
        else -> HomeRows(loaded)
    }
}

@Composable
private fun HomeRows(rows: List<Row>) {
    LazyColumn(Modifier.fillMaxSize().background(Noctura.Bg)) {
        item { Hero(rows.first().cards.first()) }
        items(rows) { row -> PosterRow(row) }
    }
}
