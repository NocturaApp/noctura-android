// Episodul următor, pornit dinainte, ca pe desktop (next_up.rs): pe la 90% din
// episod cerem motorului fișierul lui, ca să se descarce cât omul vede finalul.
// Când pornește, playerul îl ia de aici în loc să mai caute surse. Dacă omul
// iese sau alege altceva, torrentul pornit degeaba trece pe pauză.
package app.noctura

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.Started
import uniffi.noctura_mobile.findSources
import uniffi.noctura_mobile.startPlaying
import uniffi.noctura_mobile.stopPlaying

object Prefetch {
    private var request: PlayRequest? = null
    private var started: Started? = null

    /// Ce s-a pornit pentru `wanted`, o singură dată; altfel `null`.
    @Synchronized
    fun take(wanted: PlayRequest): Started? {
        if (request != wanted) return null
        val found = started
        request = null
        started = null
        return found
    }

    @Synchronized
    fun keep(wanted: PlayRequest, found: Started) {
        drop()
        request = wanted
        started = found
    }

    /// La ieșirea din player: ce n-a folosit nimeni se oprește.
    @Synchronized
    fun drop() {
        started?.infoHash?.let { hash -> Thread { stopPlaying(hash) }.start() }
        request = null
        started = null
    }
}

@Composable
fun PrefetchNext(next: PlayRequest?, mpv: Mpv) {
    val near = mpv.duration > 0 && mpv.position / mpv.duration > 0.9
    LaunchedEffect(next, near) {
        if (next == null || !near) return@LaunchedEffect
        withContext(Dispatchers.IO) {
            val sources = toStart(findSources(next.kind, next.id), null)
            if (sources.isEmpty()) return@withContext
            val started = startPlaying(sources, next.season?.toUInt(), next.episode?.toUInt())
            if (started.url != null) Prefetch.keep(next, started)
        }
    }
}
