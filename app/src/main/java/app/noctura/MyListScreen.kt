// Pagina „Lista mea”, deschisă din fila Profil: posterele titlurilor puse
// deoparte, trei pe rând, cel mai nou primul. Goală, spune cum se adaugă unul.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.Card

@Composable
fun MyListScreen(list: MyList, onBack: () -> Unit, onOpen: (Card) -> Unit) {
    Column(Modifier.fillMaxSize().background(Noctura.Bg).navigationBarsPadding()) {
        PageBar(stringResource(R.string.my_list), onBack)
        if (list.cards.isEmpty()) {
            Empty()
            return@Column
        }
        LazyVerticalGrid(
            GridCells.Fixed(3),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(list.cards) { card ->
                Artwork(card.poster, card.name, Modifier.aspectRatio(2f / 3f).clip(RoundedCornerShape(6.dp)).clickable { onOpen(card) })
            }
        }
    }
}

@Composable
private fun Empty() {
    Column(Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 80.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Filled.Add, contentDescription = null, tint = Noctura.TextMuted, modifier = Modifier.size(40.dp))
        Text(stringResource(R.string.my_list_empty), color = Noctura.Text, fontSize = 18.sp, modifier = Modifier.padding(top = 14.dp))
        Text(stringResource(R.string.my_list_hint), color = Noctura.TextMuted, fontSize = 14.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp))
    }
}
