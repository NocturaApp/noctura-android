// Pagina unui titlu, deschisă peste file când omul apasă un poster. Până vin
// detaliile de la Cinemeta arătăm ce știm deja din poster (nume, imagine), ca
// pagina să apară imediat, nu după o pauză goală.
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
import uniffi.noctura_mobile.resumeTitle
import uniffi.noctura_mobile.titleDetails
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@Composable
fun TitleScreen(card: Card, myList: MyList, onBack: () -> Unit) {
    var details by remember(card.id) { mutableStateOf<Details?>(null) }
    var failed by remember(card.id) { mutableStateOf(false) }
    var attempt by remember(card.id) { mutableIntStateOf(0) }
    var resume by remember(card.id) { mutableStateOf<Resume?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Citit din nou la întoarcerea din player, ca „Continuă” să fie la zi.
    val back = backFromPlayer()
    LaunchedEffect(card.id, back) {
        resume = withContext(Dispatchers.IO) { resumeTitle(card.id) }
        delay(PLAYER_SAVES_MS)
        resume = withContext(Dispatchers.IO) { resumeTitle(card.id) }
    }

    LaunchedEffect(card.id, attempt) {
        failed = false
        details = withContext(Dispatchers.IO) { titleDetails(card.kind, card.id) }
        failed = details == null
    }

    LazyColumn(Modifier.fillMaxSize().background(Noctura.Bg).navigationBarsPadding()) {
        item { TitleHeader(card, details, onBack) }
        val loaded = details
        when {
            loaded != null -> titleBody(loaded, resume, myList.has(card), onList = { scope.launch { flipMyList(myList, card) } }, onPlay = { context.startPlayer(it) })
            failed -> item { TitleFailed(onRetry = { attempt += 1 }) }
            else -> item { Loading() }
        }
    }
}

@Composable
private fun Loading() {
    Box(Modifier.fillMaxSize().padding(40.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Noctura.Accent)
    }
}
