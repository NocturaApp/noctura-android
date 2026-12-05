// Instalarea și ștergerea unui add-on, apelate din rânduri și din câmpul
// pentru link. Rețeaua și discul merg pe `Dispatchers.IO`; ecranul se
// actualizează abia după, ca lista să arate ce e de fapt salvat.
package app.noctura

import android.content.Context
import android.content.Intent
import android.net.Uri
import uniffi.noctura_mobile.checkAddon
import uniffi.noctura_mobile.setAddonEnabled
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.installAddon
import uniffi.noctura_mobile.installedAddons
import uniffi.noctura_mobile.removeAddon

enum class AddonAction { Install, Remove }

suspend fun install(state: SettingsState, link: String) {
    state.busy = link
    state.failed = false
    val added = withContext(Dispatchers.IO) { installAddon(link.trim()) }
    state.failed = added == null
    if (added != null && link == state.link) { state.link = ""; state.checked = null }
    state.installed = withContext(Dispatchers.IO) { installedAddons() }
    state.busy = null
}

suspend fun remove(state: SettingsState, link: String) {
    withContext(Dispatchers.IO) { removeAddon(link) }
    state.installed = withContext(Dispatchers.IO) { installedAddons() }
}

/// Citește manifestul linkului lipit, fără să-l instaleze (AddonCheck.kt).
suspend fun check(state: SettingsState) {
    state.busy = state.link
    state.failed = false
    state.checked = withContext(Dispatchers.IO) { checkAddon(state.link.trim()) }
    state.failed = state.checked == null
    state.busy = null
}

suspend fun setEnabled(state: SettingsState, link: String, on: Boolean) {
    withContext(Dispatchers.IO) { setAddonEnabled(link, on) }
    state.installed = withContext(Dispatchers.IO) { installedAddons() }
}

/// Pagina de configurare a unui add-on, în browserul telefonului.
fun openPage(context: Context, url: String) {
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
}
