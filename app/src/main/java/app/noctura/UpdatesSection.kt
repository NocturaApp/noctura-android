// Setări → Actualizări, ca pe desktop: versiunea instalată, butonul pentru una
// nouă (când există) și canalul de test. Schimbarea canalului caută pe loc,
// ca omul să vadă imediat dacă are ce instala.
package app.noctura

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun UpdatesSection(updater: Updater) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var test by remember { mutableStateOf(testVersions(context)) }
    SectionCard(stringResource(R.string.updates)) {
        Text("Noctura ${currentVersion(context)}", color = Noctura.Text, modifier = Modifier.padding(bottom = 8.dp))
        val found = updater.found
        if (found != null) SmallButton(stringResource(R.string.update_to, found.version), busy = false) { updater.open = true }
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.test_versions), color = Noctura.Text, modifier = Modifier.weight(1f))
            Switch(
                checked = test,
                onCheckedChange = {
                    test = it
                    setTestVersions(context, it)
                    scope.launch { checkForUpdate(updater, context) }
                },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Noctura.Accent),
            )
        }
        SettingsNoteText(stringResource(R.string.test_versions_note))
    }
}
