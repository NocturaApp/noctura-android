// Legarea cu Noctura Server. Nelegat: adresa serverului și codul arătat de
// Noctura de pe calculator (Setări → Server acasă → Dispozitive). Legat:
// adresa, „Sincronizează acum” și „Deconectează”.
package app.noctura

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun ServerSection(server: ServerState, onSynced: () -> Unit) {
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { loadServer(server) }
    Column {
        val linked = server.linked
        if (linked != null) {
            SettingsNoteText(stringResource(R.string.linked_to, linked))
            Row2(
                first = { WideButton(stringResource(R.string.sync_now), light = false, icon = null) { scope.launch { syncServer(server); onSynced() } } },
                second = { WideButton(stringResource(R.string.disconnect), light = false, icon = null) { scope.launch { unlink(server) } } },
            )
        } else {
            SettingsNoteText(stringResource(R.string.link_intro))
            NocturaField(server.address, { server.address = it }, stringResource(R.string.server_address),
                Modifier.fillMaxWidth().padding(vertical = 6.dp), KeyboardOptions(keyboardType = KeyboardType.Uri))
            NocturaField(server.code, { server.code = it.uppercase() }, stringResource(R.string.server_code),
                Modifier.fillMaxWidth().padding(vertical = 6.dp))
            SmallButton(stringResource(R.string.link), busy = server.busy) { scope.launch { link(server); onSynced() } }
        }
        server.message?.let { Text(it, color = Noctura.Accent, modifier = Modifier.padding(top = 8.dp)) }
    }
}
