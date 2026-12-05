// Posterul mare din capul ecranului Acasă, ca pe Netflix pe telefon: un poster
// înalt, centrat, cu numele rândului din care vine, genurile și butoanele „Redă”
// și „Detalii” în partea lui de jos. Un titlu început are și bara „Ai rămas la”,
// iar „Redă” continuă de acolo. În spate, același poster mărit și estompat umple
// ecranul cu culorile lui și se stinge în culoarea paginii.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import uniffi.noctura_mobile.Card

@Composable
fun Hero(pick: HeroPick, onOpen: (Card) -> Unit, onPlay: (Card) -> Unit) {
    val card = pick.card
    Box(Modifier.fillMaxWidth()) {
        // Fundalul estompat e posterul cerut la 24 de pixeli și întins: arată la fel
        // ca o estompare, dar nu se mai calculează la fiecare cadru de derulare.
        AsyncImage(
            model = ImageRequest.Builder(LocalPlatformContext.current).data(card.poster).size(16, 24).build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            filterQuality = FilterQuality.Low,
            modifier = Modifier.matchParentSize().alpha(0.6f),
        )
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Noctura.Bg.copy(alpha = 0.2f), Noctura.Bg))))
        Column(
            Modifier.fillMaxWidth().topSafePadding().padding(top = 104.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HeroCard(pick, onOpen, onPlay)
        }
    }
}

@Composable
private fun HeroCard(pick: HeroPick, onOpen: (Card) -> Unit, onPlay: (Card) -> Unit) {
    val card = pick.card
    val shape = RoundedCornerShape(12.dp)
    Box(
        Modifier.fillMaxWidth(0.84f).aspectRatio(2f / 3f).shadow(28.dp, shape).clip(shape)
            .background(Noctura.Surface).clickable { onOpen(card) },
    ) {
        Artwork(bigPoster(card.poster), card.name, Modifier.matchParentSize())
        val shade = Brush.verticalGradient(0.55f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.85f))
        Box(Modifier.matchParentSize().background(shade))
        Column(Modifier.align(Alignment.BottomCenter).padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            HeroKicker(pick.from)
            Text(card.genres.take(3).joinToString("  •  ") { genreName(it) }, color = Noctura.TextOnArt, fontSize = 13.sp)
            pick.started?.let { HeroStopped(it) }
            Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val play = if (pick.started != null) R.string.resume else R.string.play
                WideButton(stringResource(play), light = true, Modifier.weight(1f)) { onPlay(card) }
                WideButton(stringResource(R.string.details), light = false, Modifier.weight(1f)) { onOpen(card) }
            }
        }
    }
}

/// Cinemeta dă postere mici (metahub `…/poster/small/…`); pe tot ecranul s-ar
/// vedea pixelii, așa că cerem varianta mare a aceluiași poster.
fun bigPoster(url: String?): String? = url?.replace("/poster/small/", "/poster/large/")
