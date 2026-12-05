// Pastilele de calitate de deasupra listei de surse, cu câte variante are
// fiecare treaptă, ca pe desktop (`details_quality.rs`). „Toate” e treapta 0.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.Source

/// Treptele, de la cea mai bună; ce nu spune calitatea intră doar la „Toate”.
private val STEPS = listOf(2160u, 1080u, 720u, 480u)

/// Treapta în care intră o înălțime: 1440p merge la 1080p, 576p la 480p.
fun qualityStep(height: UInt): UInt = STEPS.firstOrNull { height >= it } ?: 0u

fun qualityName(height: UInt): String = when (val step = qualityStep(height)) {
    0u -> "?"
    2160u -> "4K"
    else -> "${step}p"
}

@Composable
fun QualityChips(sources: List<Source>, shown: UInt, onPick: (UInt) -> Unit) {
    val chips = mutableListOf(0u to sources.size)
    for (step in STEPS) {
        val count = sources.count { qualityStep(it.quality) == step }
        if (count > 0) chips.add(step to count)
    }
    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(chips) { (step, count) ->
            val name = if (step == 0u) text(R.string.all) else qualityName(step)
            Chip("$name · $count", lit = step == shown) { onPick(step) }
        }
    }
}

@Composable
fun Chip(label: String, lit: Boolean, onClick: () -> Unit) {
    val back = if (lit) Color.White else Color.White.copy(alpha = 0.12f)
    val front = if (lit) Color.Black else Noctura.Text
    Text(
        label, color = front, fontSize = 13.sp,
        modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(back).clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
    )
}
