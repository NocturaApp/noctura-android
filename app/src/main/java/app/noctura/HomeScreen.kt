// Ecranul Acasă: posterul mare de sus și rândurile de dedesubt, ca pe Netflix
// pe telefon. Rândurile vin din miezul Rust (`home_rows`), pe un fir de fundal,
// fiindcă cererile către add-on-uri durează.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.Card
import uniffi.noctura_mobile.Row
import uniffi.noctura_mobile.homeRows

/// Ce ține minte Acasă cât omul e pe altă filă: rândurile și locul din listă.
class HomeState {
    // `null` cât timp rândurile sunt pe drum; o listă goală înseamnă că n-a venit nimic.
    var rows by mutableStateOf<List<Row>?>(null)
    // Crește la „Încearcă din nou”, ca să pornească iar încărcarea.
    var attempt by mutableIntStateOf(0)
    val list = LazyListState()
}

@Composable
fun HomeScreen(state: HomeState, onOpen: (Card) -> Unit) {
    LaunchedEffect(state.attempt) {
        if (state.rows.isNullOrEmpty()) {
            state.rows = null
            state.rows = withContext(Dispatchers.IO) { homeRows() }
        }
    }

    val loaded = state.rows
    when {
        loaded == null -> HomeLoading()
        loaded.isEmpty() -> HomeOffline(onRetry = { state.attempt += 1 })
        else -> HomeRows(loaded, state.list, onOpen)
    }
}

@Composable
private fun HomeRows(rows: List<Row>, list: LazyListState, onOpen: (Card) -> Unit) {
    LazyColumn(Modifier.fillMaxSize().background(Noctura.Bg), state = list) {
        item { Hero(rows.first().cards.first(), onOpen) }
        items(rows) { row -> PosterRow(row, onOpen) }
    }
}
