// Ecranul de dinainte de film și cercul de încărcare de peste film. Cât
// torrentul se încarcă arătăm câți oameni îl dau și cât de repede vine, ca
// omul să vadă că se întâmplă ceva.
package app.noctura

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.Progress

@Composable
fun PlayerWaiting(title: String, state: PlayerState, onExit: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        TopBar(title, onExit)
        Column(
            Modifier.align(Alignment.Center).padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (!state.failed) CircularProgressIndicator(color = Noctura.Accent)
            Text(state.message, color = Noctura.Text, fontSize = 16.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun Buffering(progress: Progress?) {
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        CircularProgressIndicator(color = Noctura.Accent)
        if (progress != null) {
            Text(
                stringResource(R.string.buffering, progress.peers.toInt(), progress.mibPerS),
                color = Noctura.Text,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
