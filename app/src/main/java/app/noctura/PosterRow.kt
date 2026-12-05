// Un rând de postere cu titlul deasupra, derulat cu degetul spre lateral.
// Mărimile urmează rândurile de pe Netflix pe telefon: cam trei postere și
// jumătate pe lățimea ecranului, ca să se vadă că rândul continuă.
package app.noctura

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row as LayoutRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.Card
import uniffi.noctura_mobile.Row

/// `onAll` deschide rândul întreg (`RowScreen`); fără el titlul nu se atinge.
@Composable
fun PosterRow(row: Row, onOpen: (Card) -> Unit, onAll: ((Row) -> Unit)? = null) {
    CardRow(coreText(row.title), row.cards, onOpen, onAll?.let { { it(row) } })
}

@Composable
fun CardRow(title: String, cards: List<Card>, onOpen: (Card) -> Unit, onAll: (() -> Unit)? = null) {
    Column(Modifier.padding(top = 18.dp)) {
        RowTitle(title, onAll)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Fără chei: un catalog poate avea același titlu de două ori.
            items(cards) { card -> Poster(card, onOpen) }
        }
    }
}

/// Ca pe Netflix: titlul rândului cu o săgeată mică, când rândul se poate deschide.
@Composable
fun RowTitle(title: String, onAll: (() -> Unit)? = null) {
    val touch = if (onAll != null) Modifier.clickable(onClick = onAll) else Modifier
    LayoutRow(touch.padding(start = 16.dp, end = 16.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = Noctura.Text, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
        if (onAll != null) Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = stringResource(R.string.see_all),
            tint = Noctura.TextMuted, modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
fun Poster(card: Card, onOpen: (Card) -> Unit) {
    Box(
        Modifier
            .size(width = 110.dp, height = 165.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable { onOpen(card) },
    ) {
        Artwork(card.poster, card.name, Modifier.matchParentSize())
    }
}
