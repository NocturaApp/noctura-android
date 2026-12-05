// Sincronizarea de fundal, ca pe desktop (`noctura_sync.rs` acolo): cât e
// aplicația pe ecran, o rundă la revenirea în ea și apoi la cinci minute, ca
// progresul, „Lista mea” și gusturile de pe alte dispozitive să apară singure.
// În fundal nu sincronizăm: telefonul ar consuma baterie degeaba.
package app.noctura

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.linkedServer
import uniffi.noctura_mobile.syncNow

private const val EVERY_MS = 5 * 60 * 1000L

@Composable
fun SyncTimer(who: Who) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                val linked = withContext(Dispatchers.IO) { linkedServer() }
                if (linked != null) {
                    withContext(Dispatchers.IO) { syncNow() }
                    refreshProfiles(who)
                }
                delay(EVERY_MS)
            }
        }
    }
}
