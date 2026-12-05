// Setări → Confidențialitate, ca pe desktop: testul de scurgere a adresei IP
// (ce adresă vede internetul pe drumul torentelor, cu „Verifică din nou” după
// ce omul pornește un VPN sau pune un proxy). Pe telefon nu există VPN în
// Noctura, deci nota spune ce poate face omul, iar comutatorul repornește
// întrebarea dinaintea filmului (VpnCheck.kt). Dedesubt, proxy-ul SOCKS5
// (ProxyField.kt) și setările avansate (PrivacyAdvanced.kt).
package app.noctura

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.Prefs
import uniffi.noctura_mobile.publicIp

@Composable
fun PrivacySection(state: SettingsState, onSave: (Prefs) -> Unit) {
    val scope = rememberCoroutineScope()
    SectionCard(stringResource(R.string.privacy)) {
        val ip = state.ip
        val line = when {
            ip == null -> "…"
            ip.isEmpty() -> stringResource(R.string.ip_unknown)
            else -> stringResource(R.string.your_ip, ip)
        }
        Text(line, color = Noctura.Text)
        SettingsNoteText(stringResource(R.string.ip_note))
        SmallButton(stringResource(R.string.check_again), busy = state.ip == null, filled = false) {
            state.ip = null
            scope.launch { state.ip = withContext(Dispatchers.IO) { publicIp() } ?: "" }
        }
        AskWithoutVpn()
        state.prefs?.let { ProxyField(state, it, onSave) }
        state.prefs?.let { PrivacyAdvanced(it, onSave) }
    }
}

/// Repornește întrebarea dinaintea filmului, oprită cu „Nu mai întreba”.
@Composable
private fun AskWithoutVpn() {
    val context = LocalContext.current
    var ask by remember { mutableStateOf(askWithoutVpn(context)) }
    SwitchRow(stringResource(R.string.vpn_ask), ask) { ask = it; setAskWithoutVpn(context, it) }
}
