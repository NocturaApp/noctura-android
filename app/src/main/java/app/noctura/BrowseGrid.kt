// Grila paginilor Filme și Seriale. Cinemeta (sau catalogul add-on-ului ales)
// dă câte o pagină de titluri;
// când omul se apropie de capăt cerem următoarea, iar un titlu venit de două
// ori (cataloagele se mai mișcă între pagini) apare o singură dată.
package app.noctura

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.Card
import uniffi.noctura_mobile.BrowseSource
import uniffi.noctura_mobile.browse
import uniffi.noctura_mobile.browseSource
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/// Cu câte postere înainte de capăt cerem pagina următoare.
private const val AHEAD = 12

@Composable
fun BrowseGrid(kind: String, genre: String, source: BrowseSource?, onOpen: (Card) -> Unit) {
    // `BrowseScreen` o face din nou pentru fiecare gen, deci începe de sus.
    val grid = rememberLazyGridState()
    var cards by remember { mutableStateOf<List<Card>>(emptyList()) }
    // Câte titluri a dat Cinemeta până acum: de acolo cere pagina următoare.
    var skip by remember { mutableStateOf(0) }
    var done by remember { mutableStateOf(false) }
    val near by remember { derivedStateOf { (grid.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0) >= cards.size - AHEAD } }
    LaunchedEffect(near, skip, done) {
        if (!near || done) return@LaunchedEffect
        val page = withContext(Dispatchers.IO) {
            if (source == null) browse(kind, genre, skip.toUInt()) else browseSource(source, kind, skip.toUInt())
        }
        val fresh = page.filter { new -> cards.none { it.id == new.id } }
        // Un add-on care nu știe de pagini dă iar aceleași titluri: atunci ne oprim.
        done = fresh.isEmpty()
        cards = cards + fresh
        skip += page.size
    }
    if (cards.isEmpty() && !done) {
        SearchWaiting()
        return
    }
    LazyVerticalGrid(
        GridCells.Fixed(3), state = grid,
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(cards, key = { it.id }) { card ->
            Artwork(card.poster, card.name, Modifier.aspectRatio(2f / 3f).clip(RoundedCornerShape(6.dp)).clickable { onOpen(card) })
        }
    }
}
