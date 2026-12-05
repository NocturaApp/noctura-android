// Legarea cu Noctura Server. Nelegat: adresa serverului și codul arătat de
// Noctura de pe calculator (Setări → Server acasă → Dispozitive). Legat:
// adresa, „Sincronizează acum” și „Deconectează”. La legare omul alege ce se
// întâmplă cu profilurile telefonului dacă serverul are deja profiluri.
package app.noctura

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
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
                Modifier.fillMaxWidth().padding(vertical = 6.dp), KeyboardOptions(keyboardType = KeyboardType.Uri), container = Noctura.Bg)
            NocturaField(server.code, { server.code = it.uppercase() }, stringResource(R.string.server_code),
                Modifier.fillMaxWidth().padding(vertical = 6.dp), container = Noctura.Bg)
            JoinChoice(server)
            SmallButton(stringResource(R.string.link), busy = server.busy) { scope.launch { link(server); onSynced() } }
        }
        server.message?.let { Text(it, color = Noctura.Accent, modifier = Modifier.padding(top = 8.dp)) }
    }
}

/// Ce se întâmplă cu profilurile de aici dacă serverul are deja profiluri.
@Composable
private fun JoinChoice(server: ServerState) {
    ChoiceLabel(stringResource(R.string.join_title))
    Row(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Chip(stringResource(R.string.join_by_name), lit = !server.onlyServer) { server.onlyServer = false }
        Chip(stringResource(R.string.join_only_server), lit = server.onlyServer) { server.onlyServer = true }
    }
    val note = if (server.onlyServer) R.string.join_only_server_note else R.string.join_by_name_note
    SettingsNoteText(stringResource(note))
}
