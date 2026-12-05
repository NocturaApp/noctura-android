// Pasul „Cum îți ascunzi adresa?”: într-un torrent, toți cei care împart filmul
// văd adresa IP. Trei răspunsuri, spuse simplu, ca pe desktop: o aplicație de VPN
// (Noctura amintește înaintea filmului dacă e oprită), un proxy SOCKS5 doar pentru
// torente, sau direct. Pe „direct” întrebarea dinaintea filmului tace: omul a ales
// știind, iar Setări → Confidențialitate o poate porni din nou.
package app.noctura

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

enum class Way { Vpn, Proxy, Direct }

/// Ce a ales omul, citit din ce s-a salvat: proxy-ul pus, apoi întrebarea oprită.
fun currentWay(context: Context, state: SettingsState): Way = when {
    !state.prefs?.proxy.isNullOrEmpty() -> Way.Proxy
    !askWithoutVpn(context) -> Way.Direct
    else -> Way.Vpn
}

@Composable
fun SetupPrivacy(state: SettingsState) {
    val context = LocalContext.current
    var way by remember(state.prefs != null) { mutableStateOf(currentWay(context, state)) }
    val choose = { picked: Way ->
        way = picked
        setAskWithoutVpn(context, picked != Way.Direct)
        // Alt drum decât proxy-ul îl scoate, ca torentele să nu treacă prin el pe ascuns.
        val prefs = state.prefs
        if (picked != Way.Proxy && prefs != null && prefs.proxy.isNotEmpty()) savePrefs(state, prefs.copy(proxy = ""))
    }
    SetupPage {
        SetupHeading(stringResource(R.string.setup_privacy_title), stringResource(R.string.setup_privacy_note))
        ChoiceCard(stringResource(R.string.setup_way_vpn), stringResource(R.string.setup_way_vpn_note), way == Way.Vpn) { choose(Way.Vpn) }
        ChoiceCard(stringResource(R.string.setup_way_proxy), stringResource(R.string.setup_way_proxy_note), way == Way.Proxy) { choose(Way.Proxy) }
        val prefs = state.prefs
        // Pe o placă, ca în Setări: acolo câmpul are culoarea fundalului și se vede.
        if (way == Way.Proxy && prefs != null) Column(Modifier.padding(bottom = 10.dp).background(Noctura.Surface, RoundedCornerShape(10.dp)).padding(horizontal = 16.dp).padding(bottom = 12.dp)) {
            ProxyField(state, prefs) { savePrefs(state, it) }
        }
        ChoiceCard(stringResource(R.string.setup_way_direct), stringResource(R.string.setup_way_direct_note), way == Way.Direct, warn = true) { choose(Way.Direct) }
    }
}
