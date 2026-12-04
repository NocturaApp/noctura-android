// Un rând de postere cu titlul deasupra, derulat cu degetul spre lateral.
// Mărimile urmează rândurile de pe Netflix pe telefon: cam trei postere și
// jumătate pe lățimea ecranului, ca să se vadă că rândul continuă.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import uniffi.noctura_mobile.Card
import uniffi.noctura_mobile.Row

@Composable
fun PosterRow(row: Row, onOpen: (Card) -> Unit) {
    Column(Modifier.padding(top = 18.dp)) {
        RowTitle(row.title)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Fără chei: un catalog poate avea același titlu de două ori.
            items(row.cards) { card -> Poster(card, onOpen) }
        }
    }
}

@Composable
fun RowTitle(title: String) {
    Text(
        title,
        color = Noctura.Text,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 16.dp, bottom = 8.dp),
    )
}

@Composable
fun Poster(card: Card, onOpen: (Card) -> Unit) {
    Box(
        Modifier
            .size(width = 110.dp, height = 165.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Noctura.Surface)
            .clickable { onOpen(card) },
    ) {
        AsyncImage(
            model = card.poster,
            contentDescription = card.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
        )
    }
}
