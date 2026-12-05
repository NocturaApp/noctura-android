// Pasul „Ce-ți place?”, ca pe desktop: întâi genurile și epocile, apoi filme din
// ele, iar omul atinge câteva care i-au plăcut. Fiecare atingere e un „Îmi place”
// pus pe loc, același ca pe pagina titlului, deci Acasă pornește de la gusturile
// lui din prima zi, nu după câteva filme văzute. A doua atingere îl scoate.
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.Card
import uniffi.noctura_mobile.startTaste

@Composable
fun SetupTaste(taste: TasteState) {
    LaunchedEffect(Unit) {
        // La „Refă configurarea” apar alegerile de data trecută, nu o pagină goală.
        if (taste.loaded) return@LaunchedEffect
        val saved = withContext(Dispatchers.IO) { startTaste() }
        taste.genres.addAll(saved.genres)
        taste.eras.addAll(saved.eras)
        taste.loaded = true
    }
    LaunchedEffect(taste.loaded, taste.genres.toList()) {
        if (!taste.loaded) return@LaunchedEffect
        // Cine bifează trei genuri la rând cere o singură dată, după ultimul.
        delay(400)
        taste.films = fetchTasteFilms(taste.genres.toList())
    }
    LazyVerticalGrid(GridCells.Fixed(3), Modifier.fillMaxSize().padding(horizontal = 14.dp)) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(Modifier.padding(horizontal = 6.dp)) {
                SetupHeading(stringResource(R.string.setup_taste_title), stringResource(R.string.setup_taste_note))
                TasteChips(taste)
                ChipsTitle(stringResource(R.string.setup_films))
            }
        }
        val films = taste.films
        if (films == null) item(span = { GridItemSpan(maxLineSpan) }) { SearchWaiting() }
        else items(tasteGrid(films, taste.liked, taste.eras), key = { it.id }) { card ->
            TasteTile(card, taste.liked.any { it.id == card.id }) { like(taste, card) }
        }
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
