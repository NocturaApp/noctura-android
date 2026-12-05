// Citește „Continuă vizionarea” pentru profilul ales: la deschiderea filei, la
// schimbarea profilului, de fiecare dată când omul revine din player și la
// reîncărcarea ecranului Acasă (HomeRefresh).
package app.noctura

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.Profile
import uniffi.noctura_mobile.continueWatching

@Composable
fun WatchStarted(state: HomeState, profile: Profile?) {
    val back = backFromPlayer()
    LaunchedEffect(profile?.uid, back, state.personal) {
        state.started = withContext(Dispatchers.IO) { continueWatching() }
        delay(PLAYER_SAVES_MS)
        state.started = withContext(Dispatchers.IO) { continueWatching() }
    }
}
