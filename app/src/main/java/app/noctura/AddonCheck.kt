// Ce s-a aflat despre linkul lipit, înainte de instalare, ca pe desktop
// (`settings_addon_check.rs` acolo): numele adevărat, ce aduce add-on-ul și
// avertismentul că va vedea ce cauți și ce vezi. Abia apoi „Adaugă”.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import uniffi.noctura_mobile.AddonInfo

@Composable
fun AddonCheck(addon: AddonInfo, state: SettingsState) {
    val scope = rememberCoroutineScope()
    Column(
        Modifier.padding(top = 10.dp).fillMaxWidth().background(Noctura.Surface, RoundedCornerShape(12.dp)).padding(14.dp),
    ) {
        Text(addon.name, color = Noctura.Text, fontWeight = FontWeight.SemiBold)
        Text(addonGives(addon), color = Noctura.TextMuted, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
        Text(stringResource(R.string.addon_sees), color = Noctura.TextMuted, fontSize = 13.sp, modifier = Modifier.padding(vertical = 8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallButton(stringResource(R.string.add), busy = state.busy == state.link) {
                scope.launch { install(state, state.link) }
            }
            SmallButton(stringResource(R.string.cancel), busy = false, filled = false) { state.checked = null }
        }
    }
}

/// „Cataloage · Surse · Subtitrări”, doar ce aduce de fapt add-on-ul.
@Composable
fun addonGives(addon: AddonInfo): String {
    val parts = mutableListOf<String>()
    if (addon.catalogs) parts.add(stringResource(R.string.addon_gives_catalogs))
    if (addon.streams) parts.add(stringResource(R.string.addon_gives_sources))
    if (addon.subtitles) parts.add(stringResource(R.string.addon_gives_subs))
    return parts.joinToString(" · ")
}
