// Starea legăturii cu serverul și pașii ei: legare, sincronizare, deconectare.
// Toate apelurile merg pe `Dispatchers.IO`, pentru că așteaptă rețeaua.
package app.noctura

import android.os.Build
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.linkServer
import uniffi.noctura_mobile.linkedServer
import uniffi.noctura_mobile.syncNow
import uniffi.noctura_mobile.unlinkServer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class ServerState {
    var linked by mutableStateOf<String?>(null)
    var address by mutableStateOf("")
    var code by mutableStateOf("")
    var busy by mutableStateOf(false)
    // La legare: profilurile telefonului se ascund dacă serverul are deja (ca pe desktop).
    var onlyServer by mutableStateOf(false)
    // Ultimul mesaj pentru om: o greșeală sau „Sincronizat”.
    var message by mutableStateOf<String?>(null)
}

suspend fun loadServer(server: ServerState) {
    server.linked = withContext(Dispatchers.IO) { linkedServer() }
}

suspend fun link(server: ServerState) {
    server.busy = true
    server.message = null
    // Numele telefonului apare în lista de dispozitive de pe calculator.
    val device = "${Build.MANUFACTURER} ${Build.MODEL}"
    server.message = withContext(Dispatchers.IO) { linkServer(server.address, server.code, device, server.onlyServer) }?.let { coreText(it) }
    if (server.message == null) server.code = ""
    loadServer(server)
    server.busy = false
}

suspend fun syncServer(server: ServerState) {
    server.message = withContext(Dispatchers.IO) { syncNow() }?.let { coreText(it) } ?: text(R.string.synced)
    loadServer(server)
}

suspend fun unlink(server: ServerState) {
    withContext(Dispatchers.IO) { unlinkServer() }
    server.message = null
    loadServer(server)
}
