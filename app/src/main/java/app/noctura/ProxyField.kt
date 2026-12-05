// Proxy-ul SOCKS5 al torentelor, în Setări → Confidențialitate, ca „Prin proxy
// SOCKS5” de pe desktop (de exemplu cel de la PIA, fără aplicația lor de VPN).
// „Salvează” îl încearcă pe loc, ca omul să afle acum, nu la film, că adresa
// e greșită sau proxy-ul nu răspunde. O adresă greșită nu se salvează: ar opri
// toate filmele. După salvare, adresa IP de deasupra se cere din nou, prin proxy.
package app.noctura

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.Prefs
import uniffi.noctura_mobile.proxyAnswers
import uniffi.noctura_mobile.proxyValid
import uniffi.noctura_mobile.publicIp

@Composable
fun ProxyField(state: SettingsState, prefs: Prefs, onSave: (Prefs) -> Unit) {
    val scope = rememberCoroutineScope()
    var typed by remember { mutableStateOf(prefs.proxy) }
    var status by remember { mutableStateOf<Int?>(null) }
    var busy by remember { mutableStateOf(false) }
    Text(stringResource(R.string.proxy_title), color = Noctura.Text, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 16.dp))
    NocturaField(typed, { typed = it; status = null }, stringResource(R.string.proxy_hint),
        Modifier.fillMaxWidth().padding(vertical = 6.dp), KeyboardOptions(keyboardType = KeyboardType.Uri), container = Noctura.Bg)
    SmallButton(stringResource(R.string.save), busy = busy) {
        scope.launch {
            busy = true
            val proxy = typed.trim()
            val found = withContext(Dispatchers.IO) { check(proxy) }
            if (found != R.string.proxy_bad) {
                onSave(prefs.copy(proxy = proxy))
                state.ip = null
                state.ip = withContext(Dispatchers.IO) { publicIp() } ?: ""
            }
            status = found
            busy = false
        }
    }
    status?.let { Text(stringResource(it), color = Noctura.Accent, modifier = Modifier.padding(top = 8.dp)) }
    SettingsNoteText(stringResource(R.string.proxy_note))
}

private fun check(proxy: String): Int = when {
    proxy.isEmpty() -> R.string.proxy_off
    !proxyValid(proxy) -> R.string.proxy_bad
    proxyAnswers(proxy) -> R.string.proxy_ok
    else -> R.string.proxy_silent
}
