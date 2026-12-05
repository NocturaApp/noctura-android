// Un add-on în listă: sigla, numele, ce aduce, descrierea și ce se poate face cu
// el. Unul instalat se poate opri fără să fie scos (comutatorul) sau scoate; unul
// din listă se adaugă sau, dacă cere configurare, își deschide pagina, de unde
// omul ia linkul și îl lipește mai sus, ca pe desktop.
package app.noctura

import androidx.compose.foundation.clickable
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
    val context = LocalContext.current
    Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        AsyncImage(
            model = addon.logo,
            contentDescription = null,
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)).background(Noctura.Surface),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(addon.name, color = Noctura.Text, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val gives = addonGives(addon)
            if (gives.isNotEmpty()) Text(gives, color = Noctura.Accent, fontSize = 12.sp, maxLines = 1)
            Text(addon.description, color = Noctura.TextMuted, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            // Un link mic sub descriere, aliniat cu textul; comutatorul ține locul din dreapta.
            if (action == AddonAction.Remove) Text(stringResource(R.string.remove), color = Noctura.TextMuted,
                fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { scope.launch { remove(state, addon.link) } }
                    .padding(top = 8.dp, bottom = 4.dp, end = 16.dp))
        }
        Spacer(Modifier.width(12.dp))
        when {
            action == AddonAction.Remove -> Switch(addon.enabled, { on -> scope.launch { setEnabled(state, addon.link, on) } },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Noctura.Accent))
            addon.configure != null -> SmallButton(stringResource(R.string.addon_configure), busy = false, filled = false) {
                openPage(context, addon.configure!!)
            }
            else -> SmallButton(stringResource(R.string.add), busy = state.busy == addon.link) {
                scope.launch { install(state, addon.link) }
            }
        }
    }
}
