// „Urmează”, ca pe desktop (player_next.rs): la finalul episodului (sau de când
// începe genericul), un card în colț numără zece secunde și pornește singur
// episodul următor. „Pornește acum” nu mai așteaptă; „Anulează” îl ascunde.
package app.noctura

import androidx.compose.foundation.background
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private const val COUNTDOWN = 10

@Composable
fun NextUpCard(label: String, onNow: () -> Unit, onCancel: () -> Unit) {
    var left by remember { mutableIntStateOf(COUNTDOWN) }
    val start by rememberUpdatedState(onNow)
    LaunchedEffect(Unit) {
        while (left > 0) {
            delay(1000)
            left -= 1
        }
        start()
    }
    Box(Modifier.fillMaxSize().padding(end = 32.dp, bottom = 110.dp), contentAlignment = Alignment.BottomEnd) {
        Column(Modifier.width(340.dp).background(PanelBack, RoundedCornerShape(12.dp)).padding(20.dp)) {
            Text(stringResource(R.string.up_next).uppercase(), color = Noctura.Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Noctura.Text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, modifier = Modifier.padding(top = 6.dp))
            Text(stringResource(R.string.starts_in, left), color = Noctura.TextMuted, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
            Row(Modifier.padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CardButton(stringResource(R.string.start_now), main = true, onClick = onNow)
                CardButton(stringResource(R.string.cancel), main = false, onClick = onCancel)
            }
        }
    }
}
