// Ce filme arată pasul „Ce-ți place?”, după aceleași reguli ca desktopul
// (setup_taste_pick.rs): fără gen ales, filmele populare; cu genuri, câte unul din
// fiecare, pe rând, ca niciun gen să nu umple singur grila. Filmele bifate stau
// mereu primele, ca să nu dispară când omul schimbă genurile, iar cele din
// epocile alese urcă înaintea celorlalte.
package app.noctura

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import uniffi.noctura_mobile.Card
import uniffi.noctura_mobile.browse

const val TASTE_SHOWN = 24

/// O pagină din fiecare gen ales, cerute deodată; fără gen, filmele populare.
suspend fun fetchTasteFilms(genres: List<String>): List<Card> = coroutineScope {
    if (genres.isEmpty()) return@coroutineScope browse("movie", "", 0u)
    val pages = genres.map { genre -> async(Dispatchers.IO) { browse("movie", genre, 0u) } }.awaitAll()
    takeTurns(pages)
}

/// Primul film din fiecare gen, apoi al doilea din fiecare și tot așa, fără dubluri.
fun takeTurns(pages: List<List<Card>>): List<Card> {
    val out = mutableListOf<Card>()
    val longest = pages.maxOfOrNull { it.size } ?: 0
    for (index in 0 until longest) {
        for (page in pages) {
            val card = page.getOrNull(index) ?: continue
            if (out.none { it.id == card.id }) out.add(card)
        }
    }
    return out
}

/// Grila de pe ecran: bifatele, apoi filmele din epocile alese, apoi restul.
fun tasteGrid(films: List<Card>, liked: List<Card>, eras: List<UInt>): List<Card> {
    val rest = films.filter { film -> liked.none { it.id == film.id } }
    val (fromEras, others) = rest.partition { inEras(it, eras) }
    return (liked + fromEras + others).take(maxOf(TASTE_SHOWN, liked.size))
}

private fun inEras(card: Card, eras: List<UInt>): Boolean {
    val year = card.year ?: return false
    return year / 10u * 10u in eras
}
