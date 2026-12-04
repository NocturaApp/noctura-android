// Un add-on în listă: sigla, numele, două rânduri de descriere și butonul
// care îl instalează sau îl scoate.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import uniffi.noctura_mobile.AddonInfo

@Composable
fun AddonRow(addon: AddonInfo, action: AddonAction, state: SettingsState) {
    val scope = rememberCoroutineScope()
    Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        AsyncImage(
            model = addon.logo,
            contentDescription = null,
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)).background(Noctura.Surface),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(addon.name, color = Noctura.Text, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(addon.description, color = Noctura.TextMuted, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.width(12.dp))
        when (action) {
            AddonAction.Install -> SmallButton(stringResource(R.string.add), busy = state.busy == addon.link) {
                scope.launch { install(state, addon.link) }
            }
            AddonAction.Remove -> SmallButton(stringResource(R.string.remove), busy = false, filled = false) {
                scope.launch { remove(state, addon.link) }
            }
        }
    }
}
