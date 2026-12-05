// Pagina unui rând întreg de pe Acasă, deschisă din titlul lui, ca pe desktop
// (`row_page.rs`): pe Acasă încap douăzeci de titluri, aici sunt toate, trei pe
// rând, întâi cele de pe Acasă și apoi restul (`Row.more`).
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import uniffi.noctura_mobile.Card
import uniffi.noctura_mobile.Row

@Composable
fun RowScreen(row: Row, onBack: () -> Unit, onOpen: (Card) -> Unit) {
    Column(Modifier.fillMaxSize().background(Noctura.Bg).navigationBarsPadding()) {
        PageBar(coreText(row.title), onBack)
        LazyVerticalGrid(
            GridCells.Fixed(3),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(row.cards + row.more) { card ->
                Artwork(card.poster, card.name, Modifier.aspectRatio(2f / 3f).clip(RoundedCornerShape(6.dp)).clickable { onOpen(card) })
            }
        }
    }
}
