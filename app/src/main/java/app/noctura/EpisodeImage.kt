// Imaginea unui episod din listă, cu ce s-a văzut din el: o bară sub imagine
// la episodul început, ca în „Continuă vizionarea”, și o bifă la cel terminat.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import uniffi.noctura_mobile.Episode
import uniffi.noctura_mobile.Seen

@Composable
fun EpisodeImage(episode: Episode, seen: Seen?) {
    Box(Modifier.width(130.dp).aspectRatio(16f / 9f).clip(RoundedCornerShape(4.dp))) {
        Artwork(episode.thumbnail, null, Modifier.fillMaxSize())
        if (seen?.finished == true) Icon(
            Icons.Filled.CheckCircle, contentDescription = null, tint = Noctura.Text,
            modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(20.dp).background(Noctura.Bg.copy(alpha = 0.6f), CircleShape),
        )
        else if (seen != null && seen.done > 0f) Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(3.dp).background(Color.White.copy(alpha = 0.25f))) {
            Box(Modifier.fillMaxWidth(seen.done).fillMaxHeight().background(Noctura.Accent))
        }
    }
}
