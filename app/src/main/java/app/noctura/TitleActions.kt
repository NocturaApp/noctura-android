// Butoanele de sub descriere, ca pe Netflix pe telefon și ca pe desktop
// (`details_buttons.rs`): „Lista mea” (+ / ✓), „Îmi place” și „Nu-mi place”.
// Butonul aprins e coral; aceeași apăsare încă o dată îl stinge.
package app.noctura

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TitleActions(inList: Boolean, thumb: String, onList: () -> Unit, onThumb: (String) -> Unit) {
    Row(Modifier.padding(start = 8.dp, top = 14.dp, bottom = 4.dp)) {
        Action(if (inList) Icons.Filled.Check else Icons.Filled.Add, stringResource(R.string.my_list), lit = false, onClick = onList)
        Action(Icons.Filled.ThumbUp, stringResource(R.string.like), lit = thumb == "up") { onThumb(pressed(thumb, "up")) }
        // Setul mic de pictograme n-are „deget în jos”: e degetul mare întors.
        Action(Icons.Filled.ThumbUp, stringResource(R.string.dislike), lit = thumb == "down", flip = true) { onThumb(pressed(thumb, "down")) }
    }
}

/// Același buton încă o dată stinge aprecierea; celălalt o înlocuiește.
private fun pressed(now: String, button: String) = if (now == button) "none" else button

@Composable
private fun Action(icon: ImageVector, label: String, lit: Boolean, flip: Boolean = false, onClick: () -> Unit) {
    val color = if (lit) Noctura.Accent else Noctura.Text
    Column(
        Modifier.width(96.dp).clip(RoundedCornerShape(6.dp)).clickable(onClick = onClick).padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val turn = if (flip) Modifier.graphicsLayer { rotationZ = 180f } else Modifier
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(26.dp).then(turn))
        Text(label, color = Noctura.TextMuted, fontSize = 12.sp, textAlign = TextAlign.Center, maxLines = 2, modifier = Modifier.padding(top = 4.dp))
    }
}
