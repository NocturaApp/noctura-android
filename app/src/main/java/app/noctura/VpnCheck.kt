// Merge acum un VPN pe telefon? Android știe: rețeaua folosită are atunci
// transportul VPN, oricare ar fi aplicația care l-a pornit. Fără VPN, cei din
// torrent (și firmele care urmăresc torrentele) văd adresa reală a omului,
// deci îl întrebăm înainte de film. Întrebarea se poate opri și reporni.
package app.noctura

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

private const val SAVED = "noctura"
private const val ASK = "ask_without_vpn"

fun vpnOn(context: Context): Boolean {
    val manager = context.getSystemService(ConnectivityManager::class.java) ?: return false
    val network = manager.activeNetwork ?: return false
    val abilities = manager.getNetworkCapabilities(network) ?: return false
    return abilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
}

fun askWithoutVpn(context: Context): Boolean =
    context.getSharedPreferences(SAVED, Context.MODE_PRIVATE).getBoolean(ASK, true)

fun setAskWithoutVpn(context: Context, ask: Boolean) {
    context.getSharedPreferences(SAVED, Context.MODE_PRIVATE).edit().putBoolean(ASK, ask).apply()
}
