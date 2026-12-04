// Posterul mare din capul ecranului Acasă, ca pe Netflix pe telefon: un poster
// înalt, centrat, peste un fundal care se stinge în culoarea paginii. Deasupra,
// numele aplicației, pe sub bara de stare.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import uniffi.noctura_mobile.Card

@Composable
fun Hero(card: Card, onOpen: (Card) -> Unit) {
    // Pornește din culoarea paginii, ca fâșia de sub bara de stare să nu se vadă.
    val fade = Brush.verticalGradient(listOf(Noctura.Bg, Noctura.Surface, Noctura.Bg))
    Column(
        Modifier.fillMaxWidth().background(fade).statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "NOCTURA",
            color = Noctura.Accent,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 3.sp,
            modifier = Modifier.fillMaxWidth().padding(16.dp),
        )
        Box(
            Modifier
                .fillMaxWidth(0.72f)
                .aspectRatio(2f / 3f)
                .shadow(24.dp, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .background(Noctura.Surface)
                .clickable { onOpen(card) },
        ) {
            AsyncImage(
                model = bigPoster(card.poster),
                contentDescription = card.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        }
        Text(
            card.genres.take(3).joinToString("  •  "),
            color = Noctura.TextMuted,
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 14.dp),
        )
        Spacer(Modifier.height(8.dp))
    }
}

/// Cinemeta dă postere mici (metahub `…/poster/small/…`); pe tot ecranul s-ar
/// vedea pixelii, așa că cerem varianta mare a aceluiași poster.
fun bigPoster(url: String?): String? = url?.replace("/poster/small/", "/poster/large/")
