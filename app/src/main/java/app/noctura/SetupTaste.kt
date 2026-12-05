// Pasul „Ce-ți place?”: filmele populare de acum, iar omul atinge câteva care
// i-au plăcut. Fiecare atingere e un „Îmi place” pus pe loc, același ca pe pagina
// titlului, deci recomandările de pe Acasă pornesc de la ele din prima zi, nu
// după câteva filme văzute. A doua atingere îl scoate.
package app.noctura

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.Card
import uniffi.noctura_mobile.browse
import uniffi.noctura_mobile.setThumb
import uniffi.noctura_mobile.titleDetails

class TasteState {
    // `null` până vin filmele de la Cinemeta.
    var films by mutableStateOf<List<Card>?>(null)
    val liked = mutableStateListOf<String>()
}

@Composable
fun SetupTaste(taste: TasteState) {
    LaunchedEffect(Unit) {
        if (taste.films == null) taste.films = withContext(Dispatchers.IO) { browse("movie", "", 0u) }
    }
    LazyVerticalGrid(GridCells.Fixed(3), Modifier.fillMaxSize().padding(horizontal = 14.dp)) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(Modifier.padding(horizontal = 6.dp)) {
                SetupHeading(stringResource(R.string.setup_taste_title), stringResource(R.string.setup_taste_note))
            }
        }
        val films = taste.films
        if (films == null) item(span = { GridItemSpan(maxLineSpan) }) { SearchWaiting() }
        else items(films) { card -> TasteTile(card, card.id in taste.liked) { like(taste, card) } }
    }
}

@Composable
private fun TasteTile(card: Card, on: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(6.dp)
    val edge = if (on) Noctura.Accent else Color.Transparent
    Box(Modifier.padding(6.dp).fillMaxWidth().aspectRatio(2f / 3f).clip(shape).border(3.dp, edge, shape).clickable(onClick = onClick)) {
        Artwork(card.poster, card.name, Modifier.fillMaxSize())
        if (on) Icon(
            Icons.Filled.CheckCircle, contentDescription = null, tint = Noctura.Accent,
            modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(26.dp).clip(CircleShape),
        )
    }
}

/// Bifa se vede imediat; aprecierea cere detaliile filmului, deci se scrie pe alt fir.
private fun like(taste: TasteState, card: Card) {
    val on = card.id !in taste.liked
    if (on) taste.liked.add(card.id) else taste.liked.remove(card.id)
    Thread {
        val details = titleDetails(card.kind, card.id) ?: return@Thread
        setThumb(details, if (on) "up" else "none")
    }.start()
}
