// Cheia de Subs.ro, ca pe desktop (`settings_subsro.rs`): subtitrări românești
// pentru filmele la care OpenSubtitles n-are. Cheia e a fiecăruia (gratuită, cu
// limită zilnică), deci omul și-o face pe subs.ro și o lipește aici. Cu câmpul
// gol, Subs.ro nu e întrebat deloc.
package app.noctura

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import uniffi.noctura_mobile.Prefs
import uniffi.noctura_mobile.subsroKeyPage

@Composable
fun SubsRoField(prefs: Prefs, onChange: (Prefs) -> Unit) {
    var typed by remember { mutableStateOf(prefs.subsroKey) }
    val links = LocalUriHandler.current
    Text("Subs.ro", color = Noctura.Text, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 16.dp))
    SettingsNoteText(stringResource(R.string.subsro_note))
    NocturaField(typed, { typed = it }, stringResource(R.string.subsro_key), Modifier.fillMaxWidth().padding(vertical = 6.dp), container = Noctura.Bg)
    Row2(
        { SmallButton(stringResource(R.string.save), busy = false) { onChange(prefs.copy(subsroKey = typed.trim())) } },
        { SmallButton(stringResource(R.string.subsro_get_key), busy = false, filled = false) { links.openUri(subsroKeyPage()) } },
    )
    if (prefs.subsroKey.isNotEmpty()) Text(stringResource(R.string.subsro_on), color = Noctura.Safe, modifier = Modifier.padding(top = 6.dp))
}
