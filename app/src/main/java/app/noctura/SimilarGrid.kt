// „Mai multe ca acesta” la capătul paginii unui titlu, ca pe Netflix pe
// telefon: posterele câte trei pe rând. O atingere deschide titlul acela în
// locul celui de acum. Fără titluri asemănătoare, secțiunea lipsește.
package app.noctura

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.Card

fun LazyListScope.similarGrid(cards: List<Card>, onOpen: (Card) -> Unit) {
    if (cards.isEmpty()) return
    item {
        Text(
            text(R.string.more_like_this), color = Noctura.Text, fontSize = 18.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 10.dp),
        )
    }
    // Rânduri de câte trei în lista paginii; o grilă separată n-ar derula odată cu ea.
    items(cards.chunked(3)) { three ->
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            for (card in three) {
                Artwork(
                    card.poster, card.name,
                    Modifier.weight(1f).aspectRatio(2f / 3f).clip(RoundedCornerShape(6.dp)).clickable { onOpen(card) },
                )
            }
            // Ultimul rând poate fi incomplet; posterele rămân cât celelalte.
            repeat(3 - three.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}
