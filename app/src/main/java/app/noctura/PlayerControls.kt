// Butoanele de peste film: o atingere le arată, alta le ascunde, și dispar
// singure după trei secunde cât filmul merge. Sus numele, „înapoi” și „pe tot
// ecranul”, la mijloc ±10 secunde și pauza, jos bara de timp și rândul cu
// sunet, subtitrări, altă sursă și episodul următor. Atingerile duble și
// gestul cu două degete merg și cu butoanele ascunse (PlayerTaps, PlayerFit).
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

private const val HIDE_AFTER_MS = 3000L

@Composable
fun PlayerControls(title: String, mpv: Mpv, state: PlayerState, acts: PlayerActs) {
    val context = LocalContext.current
    var shown by remember { mutableStateOf(true) }
    // Orice atingere a unui buton numără din nou cele trei secunde.
    var touched by remember { mutableIntStateOf(0) }
    LaunchedEffect(shown, mpv.paused, touched) {
        if (shown && !mpv.paused) {
            delay(HIDE_AFTER_MS)
            shown = false
        }
    }
    var jumped by remember { mutableIntStateOf(0) }
    var jumps by remember { mutableIntStateOf(0) }
    val seek = { seconds: Int -> mpv.seekBy(seconds); jumped = seconds; jumps += 1 }
    val fill = { on: Boolean -> mpv.fill(on); saveFill(context, on); touched += 1 }
    val gestures = Modifier
        .pointerInput(Unit) { detectPlayerTaps(onTap = { shown = !shown }, onSeek = seek) }
        .pointerInput(Unit) { detectPinch(fill) }
    Box(Modifier.fillMaxSize().then(gestures)) {
        if (jumped != 0) SeekFlash(jumped, jumps) { jumped = 0 }
        if (!shown) return@Box
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)))
        TopBar(title, acts.exit, mpv.filled, state.shielded) { fill(!mpv.filled) }
        Row(
            Modifier.align(Alignment.Center),
            horizontalArrangement = Arrangement.spacedBy(48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SeekButton("−10") { mpv.seekBy(-10); touched += 1 }
            PlayPause(mpv.paused) { mpv.togglePause(); touched += 1 }
            SeekButton("+10") { mpv.seekBy(10); touched += 1 }
        }
        Column(Modifier.align(Alignment.BottomCenter)) {
            TimeBar(mpv, Modifier, onTouch = { touched += 1 })
            PlayerActions(acts, mpv.speed, Modifier)
        }
    }
}
