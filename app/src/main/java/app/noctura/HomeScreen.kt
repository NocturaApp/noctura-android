// Ecranul Acasă: posterul mare de sus, „Continuă vizionarea” și rândurile de
// dedesubt, ca pe Netflix pe telefon. Rândurile vin din miezul Rust
// (`home_rows`), pe un fir de fundal, fiindcă cererile către add-on-uri durează.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import uniffi.noctura_mobile.Card
import uniffi.noctura_mobile.Profile
import uniffi.noctura_mobile.Resume
import uniffi.noctura_mobile.Row
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/// Ce ține minte Acasă cât omul e pe altă filă: rândurile și locul din listă.
class HomeState {
    // `null` cât timp rândurile sunt pe drum; o listă goală înseamnă că n-a venit nimic.
    var rows by mutableStateOf<List<Row>?>(null)
    var started by mutableStateOf<List<Resume>>(emptyList())
    // Crește la „Încearcă din nou” și la reîncărcare (HomeRefresh).
    var attempt by mutableIntStateOf(0)
    // Adevărat cât se reîncarcă rândurile, cu cele vechi încă pe ecran.
    var refreshing by mutableStateOf(false)
    // Crește când trebuie citite iar „Continuă vizionarea” și „Lista mea”.
    var personal by mutableIntStateOf(0)
    val list = LazyListState()
}

@Composable
fun HomeScreen(
    state: HomeState, profile: Profile?, myList: MyList,
    onOpen: (Card) -> Unit, onProfile: () -> Unit, onPage: (Page) -> Unit, onRow: (Row) -> Unit,
) {
    LaunchedEffect(state.attempt) { loadHome(state) }
    WatchStarted(state, profile)
    val loaded = state.rows
    Box(Modifier.fillMaxSize().background(Noctura.Bg)) {
        when {
            loaded == null -> HomeLoading()
            loaded.isEmpty() -> HomeOffline(onRetry = { state.attempt += 1 })
            else -> HomePull(state) { HomeRows(loaded, state, myList, onOpen, { onPage(Page.MyList) }, onRow) }
        }
        HomeTopBar(profile, { barShade(state.list) }, onProfile, onPage)
    }
}

@Composable
private fun HomeRows(rows: List<Row>, state: HomeState, myList: MyList, onOpen: (Card) -> Unit, onMyList: () -> Unit, onRow: (Row) -> Unit) {
    val context = LocalContext.current
    // Alt titlu la fiecare încărcare; „Continuă vizionarea” poate sosi după rânduri.
    val chosen = remember(rows) { heroOf(rows) }
    val hero = chosen?.let { HeroPick(it.card, it.from, state.started.firstOrNull { resume -> resume.id == it.card.id }) }
    // Un titlu început continuă de unde a rămas; un film nou pornește direct;
    // la un serial nou omul alege episodul pe pagina lui.
    val play = { card: Card ->
        val started = hero?.started
        when {
            started != null && started.id == card.id -> context.startPlayer(started.playRequest())
            card.kind == "movie" -> context.startPlayer(PlayRequest(card.kind, card.id, card.name, poster = card.poster))
            else -> onOpen(card)
        }
    }
    // Fiecare rând are cheia lui: când „Continuă vizionarea” sau „Lista mea” sosesc
    // după ce omul a început să deruleze, lista rămâne pe rândul la care se uita,
    // în loc să sară cu un rând mai jos.
    LazyColumn(Modifier.fillMaxSize(), state = state.list) {
        if (hero != null) item(key = "hero") { Hero(hero, onOpen, play) }
        if (state.started.isNotEmpty()) {
            item(key = "continue") { ContinueRow(state.started, onPlay = { context.startPlayer(it.playRequest()) }) }
        }
        // Ca pe Netflix: „Lista mea” vine imediat după ce ai început deja.
        if (myList.cards.isNotEmpty()) {
            item(key = "my_list") { CardRow(stringResource(R.string.my_list), myList.cards, onOpen, onMyList) }
        }
        itemsIndexed(rows, key = { index, row -> "row/$index/${row.title}" }) { _, row -> PosterRow(row, onOpen, onRow) }
    }
}
