// Instalarea și ștergerea unui add-on, apelate din rânduri și din câmpul
// pentru link. Rețeaua și discul merg pe `Dispatchers.IO`; ecranul se
// actualizează abia după, ca lista să arate ce e de fapt salvat.
package app.noctura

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
    if (added != null && link == state.link) state.link = ""
    state.installed = withContext(Dispatchers.IO) { installedAddons() }
    state.busy = null
}

suspend fun remove(state: SettingsState, link: String) {
    withContext(Dispatchers.IO) { removeAddon(link) }
    state.installed = withContext(Dispatchers.IO) { installedAddons() }
}
