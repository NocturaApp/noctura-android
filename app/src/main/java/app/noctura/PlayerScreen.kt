// Ce se vede în player: suprafața video, apoi filmul pornit (vezi
// PlayerFilm). „Altă sursă” și „Episodul următor” pornesc alt film în același
// ecran: mpv e unul singur pe toată aplicația, deci nu putem deschide încă un
// player peste acesta. Suprafața rămâne aceeași de la un film la altul.
// Înainte de primul film trece întâi de PlayGate: avertismentul fără VPN
// (VpnWarning) sau, cu proxy care nu răspunde, ProxyDown.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import uniffi.noctura_mobile.Progress
import uniffi.noctura_mobile.SubtitleFile
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class PlayerState {
    var message by mutableStateOf(text(R.string.finding_sources))
    var failed by mutableStateOf(false)
    var playing by mutableStateOf(false)
    // Cifrele torrentului, arătate cât filmul se încarcă.
    var progress by mutableStateOf<Progress?>(null)
    var infoHash: String? = null
    var fileIndex: UInt = 0u
    // Subtitrările de la add-on-uri: `null` cât încă le căutăm.
    var subtitles by mutableStateOf<List<SubtitleFile>?>(null)
    // Adresele celor deja date lui mpv, care apar acum ca piste ale filmului.
    val added = mutableStateListOf<String>()
    // Sursa stă de mult în încărcare: „Altă sursă” o spune (SourceSheet).
    var stalled by mutableStateOf(false)
    // Adresa e ascunsă (VPN pornit sau proxy pus): insigna din bara de sus.
    var shielded by mutableStateOf<Boolean?>(null)
}

@Composable
fun PlayerScreen(first: PlayRequest, mpv: Mpv, onExit: () -> Unit) {
    var request by remember { mutableStateOf(first) }
    val switch = { next: PlayRequest ->
        mpv.stop()
        request = next
    }
    // Verificăm o dată, la deschidere; altă sursă sau episodul următor nu mai întreabă
    // (miezul refuză oricum să pornească printr-un proxy căzut).
    val context = LocalContext.current
    var gate by remember { mutableStateOf(Gate.Checking) }
    var tries by remember { mutableIntStateOf(0) }
    LaunchedEffect(tries) { gate = firstGate(context) }
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        MpvSurface(mpv, Modifier.fillMaxSize())
        when (gate) {
            Gate.Checking -> CircularProgressIndicator(Modifier.align(Alignment.Center), color = Noctura.Accent)
            Gate.Play -> key(request) { PlayerFilm(request, mpv, onExit, switch) }
            Gate.NoVpn -> VpnWarning(
                onPlay = { gate = Gate.Play },
                onNever = { setAskWithoutVpn(context, false); gate = Gate.Play },
                onBack = onExit,
            )
            Gate.ProxyDown -> ProxyDown(onRetry = { gate = Gate.Checking; tries++ }, onBack = onExit)
        }
    }
}
