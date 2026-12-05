// Ecranul dinaintea filmului când proxy-ul din Setări nu răspunde. Torentele
// merg doar prin el, deci filmul n-ar porni oricum; spunem de ce și nu lăsăm
// torrentul să plece direct. „Încearcă din nou” verifică proxy-ul încă o dată.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProxyDown(onRetry: () -> Unit, onBack: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        Column(Modifier.widthIn(max = 560.dp).padding(24.dp).verticalScroll(rememberScrollState())) {
            Text(stringResource(R.string.proxy_down_title), color = Noctura.Text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.proxy_down_text), color = Noctura.TextMuted, fontSize = 15.sp, modifier = Modifier.padding(vertical = 12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                WideButton(stringResource(R.string.back), light = true, icon = null, onClick = onBack)
                WideButton(stringResource(R.string.try_again), light = false, icon = null, onClick = onRetry)
            }
        }
    }
}
