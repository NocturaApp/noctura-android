// „Ai terminat serialul”, ca pe desktop și pe Netflix (player_finale.rs): după
// ultimul episod (sau de când începe genericul lui) playerul întreabă dacă
// ți-a plăcut serialul. 👍 / 👎 sunt aceleași ca pe pagina titlului, deci intră
// în recomandări. „Vezi genericul” apare doar cât genericul încă rulează.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.Details
import uniffi.noctura_mobile.setThumb
import uniffi.noctura_mobile.thumbOf

@Composable
fun FinaleCard(details: Details, credits: Boolean, onBack: () -> Unit, onCredits: () -> Unit) {
    var thumb by remember { mutableStateOf(thumbOf(details.id)) }
    val rate = { value: String ->
        thumb = if (thumb == value) "none" else value
        val chosen = thumb
        Thread { setThumb(details, chosen) }.start()
    }
    val block = remember { MutableInteractionSource() }
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.65f)).clickable(block, null) {}, contentAlignment = Alignment.Center) {
        Column(Modifier.width(460.dp).background(PanelBack, RoundedCornerShape(16.dp)).padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(R.string.finished_series).uppercase(), color = Noctura.Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(details.name, color = Noctura.Text, fontSize = 26.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
            Text(stringResource(R.string.did_you_like), color = Noctura.TextMuted, fontSize = 16.sp, modifier = Modifier.padding(top = 16.dp))
            Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CardButton("👍  " + stringResource(R.string.liked_it), main = thumb == "up") { rate("up") }
                CardButton("👎  " + stringResource(R.string.not_for_me), main = thumb == "down") { rate("down") }
            }
            if (thumb != "none") Text(stringResource(R.string.thanks_taste), color = Noctura.TextMuted, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp))
            Row(Modifier.padding(top = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CardButton(stringResource(R.string.back), main = false, onClick = onBack)
                if (credits) CardButton(stringResource(R.string.watch_credits), main = false, onClick = onCredits)
            }
        }
    }
}
