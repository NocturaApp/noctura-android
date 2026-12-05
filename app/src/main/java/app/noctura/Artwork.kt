// O poză de pe internet (poster, fundal, episod) cu „scheletul” desktopului
// (`skeleton.rs`): cât poza e pe drum, locul ei pulsează încet, ca omul să vadă
// că vine ceva, nu un card gol. Dacă poza lipsește sau nu vine, rămâne numele
// titlului pe placa închisă, ca pe Netflix. Cadrele de pe Internet Archive primesc
// numele scris pe ele (`FrameCaption.kt`).
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

private enum class Art { Loading, Shown, Missing }

@Composable
fun Artwork(url: String?, name: String?, modifier: Modifier = Modifier, scale: ContentScale = ContentScale.Crop) {
    var art by remember(url) { mutableStateOf(if (url == null) Art.Missing else Art.Loading) }
    Box(modifier.background(Noctura.Surface), contentAlignment = Alignment.Center) {
        when (art) {
            Art.Loading -> Pulse(Modifier.matchParentSize())
            Art.Missing -> if (name != null) {
                Text(name, color = Noctura.TextMuted, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(8.dp))
            }
            Art.Shown -> {}
        }
        if (url != null) {
            AsyncImage(
                model = url,
                contentDescription = name,
                contentScale = scale,
                modifier = Modifier.matchParentSize(),
                onSuccess = { art = Art.Shown },
                onError = { art = Art.Missing },
            )
        }
        if (art == Art.Shown && name != null && isFrame(url)) FrameCaption(name)
    }
}
