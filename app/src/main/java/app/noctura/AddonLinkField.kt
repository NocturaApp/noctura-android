// Câmpul în care omul lipește linkul unui add-on (cel care se termină în
// `manifest.json`), pentru add-on-urile care nu sunt în lista populară sau
// care cer o configurare pe site-ul lor.
package app.noctura

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun AddonLinkField(state: SettingsState) {
    val scope = rememberCoroutineScope()
    Column(Modifier.padding(16.dp)) {
        NocturaField(
            value = state.link,
            onChange = { state.link = it; state.failed = false },
            hint = stringResource(R.string.addon_link_hint),
            keyboard = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth(),
            trailing = {
                if (state.link.isNotBlank()) SmallButton(stringResource(R.string.add), busy = state.busy == state.link) {
                    scope.launch { install(state, state.link) }
                }
            },
        )
        if (state.failed) Text(stringResource(R.string.addon_link_bad), color = Noctura.Accent, modifier = Modifier.padding(top = 6.dp))
    }
}
