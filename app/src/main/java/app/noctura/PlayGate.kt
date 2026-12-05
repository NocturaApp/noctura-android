// Ce trebuie să se întâmple înainte de film. Cu proxy SOCKS5 în Setări,
// torentele pleacă doar prin el: dacă răspunde, nu mai cerem VPN, iar dacă nu
// răspunde, filmul nu pornește deloc (ProxyDown). Fără proxy, întrebăm de VPN
// ca până acum (VpnCheck.kt).
package app.noctura

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.getPrefs
import uniffi.noctura_mobile.proxyAnswers

enum class Gate { Checking, Play, NoVpn, ProxyDown }

suspend fun firstGate(context: Context): Gate = withContext(Dispatchers.IO) {
    val proxy = getPrefs().proxy.trim()
    when {
        proxy.isNotEmpty() -> if (proxyAnswers(proxy)) Gate.Play else Gate.ProxyDown
        vpnOn(context) || !askWithoutVpn(context) -> Gate.Play
        else -> Gate.NoVpn
    }
}
