// Starea actualizării, ținută de NocturaApp cât e deschisă aplicația: versiunea
// găsită, fereastra și descărcarea. Se caută la pornire și când omul deschide
// Setările sau schimbă canalul. Canalul de test e ales pe telefon, nu în profil:
// e despre aplicația instalată, nu despre cine se uită.
package app.noctura

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class Updater {
    var found by mutableStateOf<NewVersion?>(null)
    // Fereastra „Versiune nouă” e deschisă.
    var open by mutableStateOf(false)
    var downloading by mutableStateOf(false)
    var failed by mutableStateOf(false)
    var done by mutableLongStateOf(0L)
    var total by mutableLongStateOf(0L)
    var job: Job? = null
}

suspend fun checkForUpdate(updater: Updater, context: Context) {
    val current = currentVersion(context)
    val test = testVersions(context)
    // Fără internet sau cu GitHub căzut nu e nimic de anunțat; încercăm data viitoare.
    updater.found = withContext(Dispatchers.IO) { runCatching { findUpdate(current, test) }.getOrNull() }
    withContext(Dispatchers.IO) { clearOldUpdates(context, updater.found?.version) }
}

fun startUpdate(updater: Updater, context: Context, scope: CoroutineScope) {
    val found = updater.found ?: return
    updater.failed = false
    updater.downloading = true
    updater.done = 0
    updater.job = scope.launch {
        val file = updateFile(context, found.version)
        // Descărcat deja, înainte ca Android să ceară voie și să repornească Noctura.
        val ok = file.exists() || withContext(Dispatchers.IO) {
            runCatching { download(found.apk, file) { done, total -> updater.done = done; updater.total = total } }.isSuccess
        }
        updater.downloading = false
        updater.failed = !ok
        if (!ok) return@launch
        updater.open = false
        install(context, file)
    }
}

fun closeUpdate(updater: Updater) {
    updater.job?.cancel()
    updater.downloading = false
    updater.open = false
}

private const val SAVED = "noctura"
private const val TEST = "test_versions"

fun testVersions(context: Context): Boolean =
    context.getSharedPreferences(SAVED, Context.MODE_PRIVATE).getBoolean(TEST, false)

fun setTestVersions(context: Context, test: Boolean) {
    context.getSharedPreferences(SAVED, Context.MODE_PRIVATE).edit().putBoolean(TEST, test).apply()
}
