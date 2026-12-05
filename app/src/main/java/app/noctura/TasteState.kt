// Ce a ales omul în „Ce-ți place?”, ținut cât durează configurarea, ca înapoi și
// înainte între pași să nu piardă nimic. Filmele bifate se țin întregi, nu doar
// ca id-uri, ca să rămână în grilă și după ce omul schimbă genurile.
package app.noctura

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import uniffi.noctura_mobile.Card
import uniffi.noctura_mobile.setThumb
import uniffi.noctura_mobile.titleDetails

class TasteState {
    // `null` până vin filmele de la Cinemeta.
    var films by mutableStateOf<List<Card>?>(null)
    val liked = mutableStateListOf<Card>()
    val genres = mutableStateListOf<String>()
    val eras = mutableStateListOf<UInt>()
    // Alegerile salvate data trecută s-au citit (vezi SetupTaste).
    var loaded by mutableStateOf(false)
}

/// Bifa se vede imediat; aprecierea cere detaliile filmului, deci se scrie pe alt fir.
fun like(taste: TasteState, card: Card) {
    val on = taste.liked.none { it.id == card.id }
    if (on) taste.liked.add(card) else taste.liked.removeAll { it.id == card.id }
    Thread {
        val details = titleDetails(card.kind, card.id) ?: return@Thread
        setThumb(details, if (on) "up" else "none")
    }.start()
}
