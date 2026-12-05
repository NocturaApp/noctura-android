// Ce face omul cu un titlu ajunge în gusturile profilului (miezul Rust,
// `taste_events.rs`): pornit și cât a văzut. Din ele învață Acasă ce să-i
// recomande, la fel ca pe desktop. Pe un fir separat: cererile durează, iar
// ecranul nu trebuie să aștepte după ele.
package app.noctura

import uniffi.noctura_mobile.titleDetails
import uniffi.noctura_mobile.titlePlayed
import uniffi.noctura_mobile.titleWatched

/// Pornit: titlul vine cu detaliile lui (genuri, actori), ca să fie înțeles și
/// când a fost pornit direct de pe Acasă, fără pagina lui.
fun noteStarted(request: PlayRequest) = Thread {
    titleDetails(request.kind, titleOf(request))?.let { titlePlayed(it) }
}.start()

fun noteWatched(request: PlayRequest, position: Double, duration: Double) = Thread {
    titleWatched(titleOf(request), request.title, position, duration)
}.start()

// La un episod, id-ul e „tt…:1:3”; gustul ține de serial.
private fun titleOf(request: PlayRequest) = request.id.substringBefore(':')
