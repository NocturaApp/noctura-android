// Ce aduce pagina unui titlu pe lângă detalii: aprecierea profilului și
// titlurile asemănătoare, plus ce fac butoanele ei. Separat de `TitleScreen.kt`,
// ca fișierele să rămână scurte.
package app.noctura

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.Details
import uniffi.noctura_mobile.setThumb
import uniffi.noctura_mobile.similarTitles
import uniffi.noctura_mobile.syncNow
import uniffi.noctura_mobile.thumbOf

/// Ce pot face butoanele paginii: pornesc filmul, deschid „Altă sursă”, schimbă lista sau aprecierea.
class TitleActs(
    val play: (PlayRequest) -> Unit,
    val choose: (PlayRequest) -> Unit,
    val list: () -> Unit,
    val thumb: (String) -> Unit,
)

suspend fun loadExtras(details: Details, extras: TitleExtras) {
    extras.thumb = withContext(Dispatchers.IO) { thumbOf(details.id) }
    extras.similar = withContext(Dispatchers.IO) { similarTitles(details.kind, details.id, details.genres) }
}

/// Aprecierea se vede imediat și pleacă apoi la server, ca s-o știe și calculatorul.
suspend fun rate(details: Details, thumb: String, extras: TitleExtras) {
    extras.thumb = thumb
    withContext(Dispatchers.IO) {
        setThumb(details, thumb)
        syncNow()
    }
}
