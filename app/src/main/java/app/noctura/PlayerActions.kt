// Rândul de sub bara de timp, ca la Netflix pe telefon: „Audio și
// subtitrări”, viteza, „Altă sursă”, la seriale „Episoade” și „Episodul
// următor”, apoi „Detalii stream”. Viteza e coral cât nu e cea normală.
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
    val source: () -> Unit,
    val open: (PlayerPanel) -> Unit,
    val series: Boolean,
    // `null` la filme și la ultimul episod.
    val next: (() -> Unit)?,
)

@Composable
fun PlayerActions(acts: PlayerActs, speed: Double, modifier: Modifier) {
    Row(modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally)) {
        Action(stringResource(R.string.audio_subs), { acts.open(PlayerPanel.Tracks) })
        val speedName = if (speed == 1.0) stringResource(R.string.speed) else speedLabel(speed)
        Action(speedName, { acts.open(PlayerPanel.Speed) }, lit = speed != 1.0)
        Action(stringResource(R.string.other_source), acts.source)
        if (acts.series) Action(stringResource(R.string.episodes), { acts.open(PlayerPanel.Episodes) })
        Action(stringResource(R.string.stream_details), { acts.open(PlayerPanel.Stats) })
        val next = acts.next
        if (next != null) Action(stringResource(R.string.next_episode), next, arrow = true)
    }
}

@Composable
private fun Action(label: String, onClick: () -> Unit, arrow: Boolean = false, lit: Boolean = false) {
    Row(Modifier.clickable(onClick = onClick).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = if (lit) Noctura.Accent else Noctura.Text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        if (arrow) {
            Spacer(Modifier.width(6.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Noctura.Text, modifier = Modifier.size(18.dp))
        }
    }
}
