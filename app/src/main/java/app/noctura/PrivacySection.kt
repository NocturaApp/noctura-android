// Setări → Confidențialitate, ca pe desktop: adresa IP pe care o văd ceilalți din
// torrent. Pe telefon nu există VPN în Noctura, deci nota spune ce poate face
// omul, iar comutatorul repornește întrebarea dinaintea filmului (VpnCheck.kt).
// Dedesubt, proxy-ul SOCKS5 prin care pot trece torentele (ProxyField.kt).
package app.noctura

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import uniffi.noctura_mobile.Prefs

@Composable
fun PrivacySection(state: SettingsState, onSave: (Prefs) -> Unit) {
    SectionCard(stringResource(R.string.privacy)) {
        val ip = state.ip
        val line = when {
            ip == null -> "…"
            ip.isEmpty() -> stringResource(R.string.ip_unknown)
            else -> stringResource(R.string.your_ip, ip)
        }
        Text(line, color = Noctura.Text)
        SettingsNoteText(stringResource(R.string.ip_note))
        AskWithoutVpn()
        state.prefs?.let { ProxyField(state, it, onSave) }
    }
}

/// Repornește întrebarea dinaintea filmului, oprită cu „Nu mai întreba”.
@Composable
private fun AskWithoutVpn() {
    val context = LocalContext.current
    var ask by remember { mutableStateOf(askWithoutVpn(context)) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.vpn_ask), color = Noctura.Text, modifier = Modifier.weight(1f))
        Switch(
            checked = ask,
            onCheckedChange = { ask = it; setAskWithoutVpn(context, it) },
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Noctura.Accent),
        )
    }
}
