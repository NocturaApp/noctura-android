// Pagina unui titlu, deschisă peste file când omul apasă un poster. Până vin
// detaliile de la Cinemeta arătăm ce știm deja din poster (nume, imagine), ca
// pagina să apară imediat, nu după o pauză goală. Aprecierea și titlurile
// asemănătoare vin separat, ca pagina să nu le aștepte.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.Card
import uniffi.noctura_mobile.Details
import uniffi.noctura_mobile.Resume
import uniffi.noctura_mobile.Seen
import uniffi.noctura_mobile.titleDetails
import uniffi.noctura_mobile.titleOpened
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/// Ce știe pagina în afară de detalii: unde ai rămas, aprecierea, titlurile asemănătoare.
class TitleExtras {
    var resume by mutableStateOf<Resume?>(null)
    // Cât s-a văzut din fiecare episod, pentru lista de episoade.
    var seen by mutableStateOf<List<Seen>>(emptyList())
    var thumb by mutableStateOf("none")
    var similar by mutableStateOf<List<Card>>(emptyList())
    // Cererea pentru care e deschisă foaia „Altă sursă”; `null` când e închisă.
    var choosing by mutableStateOf<PlayRequest?>(null)
}

@Composable
fun TitleScreen(card: Card, myList: MyList, onBack: () -> Unit, onOpen: (Card) -> Unit) {
    var details by remember { mutableStateOf<Details?>(null) }
    var failed by remember { mutableStateOf(false) }
    var attempt by remember { mutableIntStateOf(0) }
    val extras = remember { TitleExtras() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Citit din nou la întoarcerea din player, ca „Continuă” să fie la zi.
    val back = backFromPlayer()
    LaunchedEffect(back) {
        readProgress(card.id, extras)
        delay(PLAYER_SAVES_MS)
        readProgress(card.id, extras)
    }
    LaunchedEffect(attempt) {
        failed = false
        details = withContext(Dispatchers.IO) { titleDetails(card.kind, card.id) }
        failed = details == null
    }
    LaunchedEffect(details) {
        val loaded = details ?: return@LaunchedEffect
        // Pagina deschisă e un semnal mic de gust (`taste_events.rs`).
        Thread { titleOpened(loaded) }.start()
        loadExtras(loaded, extras)
    }

    LazyColumn(Modifier.fillMaxSize().background(Noctura.Bg).navigationBarsPadding()) {
        item { TitleHeader(card, details, onBack) }
        val loaded = details
        when {
            loaded != null -> {
                val actions = TitleActs(
                    play = { context.startPlayer(it) },
                    choose = { extras.choosing = it },
                    list = { scope.launch { flipMyList(myList, card) } },
                    thumb = { scope.launch { rate(loaded, it, extras) } },
                )
                titleBody(loaded, extras, myList.has(card), actions)
                similarGrid(extras.similar, onOpen)
            }
            failed -> item { TitleFailed(onRetry = { attempt += 1 }) }
            else -> item { Loading() }
        }
    }
    extras.choosing?.let { request ->
        SourceSheet(request, stalled = false, onDismiss = { extras.choosing = null }, onPlay = { extras.choosing = null; context.startPlayer(it) })
    }
}

@Composable
private fun Loading() {
    Box(Modifier.fillMaxSize().padding(40.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Noctura.Accent)
    }
}
