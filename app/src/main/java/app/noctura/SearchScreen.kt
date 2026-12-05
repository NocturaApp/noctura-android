// Căutarea: câmpul de sus și rezultatele dedesubt, filme și seriale pe rânduri
// separate, apoi câte un rând pentru fiecare add-on care știe să caute. Căutăm la scurt timp după ce omul se oprește din scris, nu la
// fiecare literă, ca să nu trimitem zeci de cereri pe date mobile.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.Card
import uniffi.noctura_mobile.Found
import uniffi.noctura_mobile.rememberSearch
import uniffi.noctura_mobile.search
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/// Ce ține minte Căutarea cât omul e pe altă filă sau într-un titlu.
class SearchState {
    var query by mutableStateOf("")
    // `null` cât timp așteptăm răspunsul pentru textul de acum.
    var results by mutableStateOf<Found?>(Found(emptyList(), 0u, 0u))
    // Textul pentru care sunt rezultatele de pe ecran.
    var answered by mutableStateOf("")
}

/// Cât așteptăm după ultima literă înainte să căutăm.
private const val PAUSE_MS = 400L

@Composable
fun SearchScreen(state: SearchState, onOpen: (Card) -> Unit) {
    LaunchedEffect(state.query) {
        val query = state.query.trim()
        if (query == state.answered) return@LaunchedEffect
        delay(PAUSE_MS)
        state.results = null
        state.results = withContext(Dispatchers.IO) { search(query) }
        state.answered = query
    }

    // Tastatura se închide când omul alege un titlu; altfel ar acoperi jumătate
    // din pagina lui, cu butonul „Redă” cu tot.
    val keyboard = LocalSoftwareKeyboardController.current
    // Căutarea după care s-a deschis un titlu a găsit ceva: o ținem minte.
    val open = { card: Card ->
        keyboard?.hide()
        val query = state.answered
        Thread { rememberSearch(query) }.start()
        onOpen(card)
    }

    Column(Modifier.fillMaxSize().background(Noctura.Bg).topSafePadding()) {
        SearchField(state.query, onChange = { state.query = it })
        val results = state.results
        when {
            results == null -> SearchWaiting()
            state.answered.length < 2 -> SearchSuggest(onPick = { state.query = it })
            results.rows.isEmpty() -> {
                SearchNothing(state.answered)
                SearchSources(results.asked, results.answered)
            }
            else -> LazyColumn {
                items(results.rows) { row -> PosterRow(row, open) }
                item { SearchSources(results.asked, results.answered) }
            }
        }
    }
}
