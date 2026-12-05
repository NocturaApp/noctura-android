// Ecranul dinaintea filmului când telefonul nu are VPN: spune pe scurt ce văd
// ceilalți din torrent și lasă omul să aleagă. Torrentul nu pornește până nu
// apasă „Redă oricum”, deci „Înapoi” nu lasă nicio urmă în swarm.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun VpnWarning(onPlay: () -> Unit, onNever: () -> Unit, onBack: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        Column(Modifier.widthIn(max = 560.dp).padding(24.dp).verticalScroll(rememberScrollState())) {
            Text(stringResource(R.string.vpn_title), color = Noctura.Text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.vpn_text), color = Noctura.TextMuted, fontSize = 15.sp, modifier = Modifier.padding(vertical = 12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                WideButton(stringResource(R.string.back), light = true, icon = null, onClick = onBack)
                WideButton(stringResource(R.string.vpn_play), light = false, icon = null, onClick = onPlay)
            }
            TextButton(onClick = onNever, modifier = Modifier.padding(top = 4.dp)) {
                Text(stringResource(R.string.vpn_never), color = Noctura.TextMuted)
            }
        }
    }
}
