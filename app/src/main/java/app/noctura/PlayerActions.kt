// Rândul de sub bara de timp, ca la Netflix pe telefon: „Audio și
// subtitrări”, „Altă sursă” și, la seriale, „Episodul următor”.
package app.noctura

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class PlayerActs(
    val exit: () -> Unit,
    val tracks: () -> Unit,
    val source: () -> Unit,
    // `null` la filme și la ultimul episod.
    val next: (() -> Unit)?,
)

@Composable
fun PlayerActions(acts: PlayerActs, modifier: Modifier) {
    Row(modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterHorizontally)) {
        Action(stringResource(R.string.audio_subs), acts.tracks)
        Action(stringResource(R.string.other_source), acts.source)
        val next = acts.next
        if (next != null) Action(stringResource(R.string.next_episode), next, arrow = true)
    }
}

@Composable
private fun Action(label: String, onClick: () -> Unit, arrow: Boolean = false) {
    Row(Modifier.clickable(onClick = onClick).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Noctura.Text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        if (arrow) {
            Spacer(Modifier.width(6.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Noctura.Text, modifier = Modifier.size(18.dp))
        }
    }
}
