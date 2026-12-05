// Ultimul pas: alegerile într-un loc, ca omul să le vadă o dată înainte de „Intră
// în Noctura”. Drumul direct e scris cu galben, fiindcă e singurul care îi lasă
// adresa IP la vedere. Totul se schimbă apoi din Setări și din fila Profil.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SetupSummary(state: SettingsState, taste: TasteState, who: Who) {
    val context = LocalContext.current
    val way = currentWay(context, state)
    val wayName = stringResource(
        when (way) {
            Way.Vpn -> R.string.setup_way_vpn
            Way.Proxy -> R.string.setup_way_proxy
            Way.Direct -> R.string.setup_way_direct_sum
        },
    )
    SetupPage {
        SetupHeading(stringResource(R.string.setup_done_title), stringResource(R.string.setup_done_note))
        Column(Modifier.fillMaxWidth().background(Noctura.Surface, RoundedCornerShape(10.dp)).padding(horizontal = 16.dp, vertical = 8.dp)) {
            SummaryRow(stringResource(R.string.setup_language), nativeName(appLanguage(context)))
            SummaryRow(stringResource(R.string.setup_sum_connection), wayName, if (way == Way.Direct) Noctura.Warn else Noctura.Text)
            SummaryRow(stringResource(R.string.setup_sum_addons), state.installed.size.toString())
            SummaryRow(stringResource(R.string.genres), taste.genres.size.toString())
            SummaryRow(stringResource(R.string.setup_sum_liked), taste.liked.size.toString())
            SummaryRow(stringResource(R.string.profiles), (who.profiles?.size ?: 0).toString())
            SummaryRow(stringResource(R.string.picture_quality), qualityLabel(state.prefs?.quality ?: 0u))
            state.prefs?.let { prefs ->
                SummaryRow(stringResource(R.string.setup_sum_goal), goalName(prefs.goal))
                SummaryRow(stringResource(R.string.storage), cacheName(prefs))
            }
        }
        // Fără add-on-uri, „Redă” nu are de unde porni: o spunem aici, nu la primul film.
        if (state.installed.isEmpty()) {
            Text(stringResource(R.string.no_addons, stringResource(R.string.play)), color = Noctura.Warn, fontSize = 14.sp, modifier = Modifier.padding(top = 12.dp))
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, color: Color = Noctura.Text) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Text(label, color = Noctura.TextMuted, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Text(value, color = color, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
    }
}
