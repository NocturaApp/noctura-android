// Bucățile playerului: bara de sus, butoanele rotunde și bara de timp.
// Pictogramele de pauză și ±10 nu sunt în setul mic de pictograme Material,
// așa că le desenăm din forme și text, în loc să adăugăm setul mare.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/// În dreapta, „Pe tot ecranul” sau „Tot filmul”, după cum e acum (vezi PlayerFit);
/// cât filmul încă se încarcă nu e nimic de umplut, deci fără `onFill` lipsește.
@Composable
fun TopBar(title: String, onExit: () -> Unit, filled: Boolean = false, shielded: Boolean? = null, onFill: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onExit) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back), tint = Noctura.Text)
        }
        Text(title, color = Noctura.Text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, modifier = Modifier.weight(1f))
        if (shielded != null) ShieldBadge(shielded)
        if (onFill == null) return@Row
        val label = stringResource(if (filled) R.string.fit_screen else R.string.fill_screen)
        Text(label, color = Noctura.Text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable(onClick = onFill).padding(12.dp))
    }
}

@Composable
fun SeekButton(label: String, onClick: () -> Unit) {
    Box(
        Modifier.size(56.dp).border(2.dp, Noctura.Text, CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = Noctura.Text, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun PlayPause(paused: Boolean, onClick: () -> Unit) {
    Box(Modifier.size(72.dp).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        if (paused) {
            Icon(Icons.Filled.PlayArrow, contentDescription = stringResource(R.string.play), tint = Noctura.Text, modifier = Modifier.size(72.dp))
        } else {
            // Două bare albe, semnul obișnuit pentru pauză.
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.width(10.dp).height(40.dp).background(Noctura.Text))
                Box(Modifier.width(10.dp).height(40.dp).background(Noctura.Text))
            }
        }
    }
}
