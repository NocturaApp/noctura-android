// Rândurile modului Pro: un număr cu − și + (mărime, transparență, contur...) și
// un rând de culori. Pe telefon culorile se ating, nu se scriu ca pe desktop
// („#1A2B3C”); câteva bine alese ajung pentru subtitrări.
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val PALETTE = listOf(0xFFFFFFu, 0xFFE14Du, 0x000000u, 0x808080u, 0xFF5555u, 0x6BD49Au, 0x4DD0E1u, 0x4D7CFFu, 0xFF7AC6u)

/// Un număr între `min` și `max`, schimbat cu câte `step`.
@Composable
fun Stepper(label: String, value: Float, min: Float, max: Float, step: Float, shown: String, onChange: (Float) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Noctura.Text, modifier = Modifier.weight(1f))
        Round("−") { onChange((value - step).coerceIn(min, max)) }
        Text(shown, color = Noctura.Text, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, modifier = Modifier.width(64.dp))
        Round("+") { onChange((value + step).coerceIn(min, max)) }
    }
}

@Composable
fun ColorRow(label: String, chosen: UInt, onPick: (UInt) -> Unit) {
    ChoiceLabel(label)
    LazyRow(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(PALETTE) { rgb ->
            val ring = if (rgb == chosen) Noctura.Accent else Noctura.TextMuted.copy(alpha = 0.3f)
            Box(
                Modifier.size(32.dp).clip(CircleShape).background(Color(argb(rgb, 100f)))
                    .border(if (rgb == chosen) 3.dp else 1.dp, ring, CircleShape).clickable { onPick(rgb) },
            )
        }
    }
}

@Composable
private fun Round(sign: String, onClick: () -> Unit) {
    Box(Modifier.size(36.dp).clip(CircleShape).background(Noctura.Bg).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Text(sign, color = Noctura.Text, fontSize = 20.sp)
    }
}
