// Legarea cu Noctura Server. Nelegat: adresa serverului și codul arătat de
// Noctura de pe calculator (Setări → Server acasă → Dispozitive). Legat:
// adresa, „Sincronizează acum” și „Deconectează”.
package app.noctura

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun ServerSection(server: ServerState, onSynced: () -> Unit) {
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { loadServer(server) }
    Column(Modifier.padding(horizontal = 16.dp)) {
        val linked = server.linked
        if (linked != null) {
            SettingsNoteText("Legat de $linked. Profilurile și progresul sunt aceleași ca pe calculator.")
            Row2(
                first = { OutlinedButton(onClick = { scope.launch { syncServer(server); onSynced() } }) { Text("Sincronizează acum", color = Noctura.Text) } },
                second = { OutlinedButton(onClick = { scope.launch { unlink(server) } }) { Text("Deconectează", color = Noctura.Text) } },
            )
        } else {
            SettingsNoteText("Leagă telefonul de serverul de acasă ca să ai aceleași profiluri și să continui filmele începute pe calculator.")
            NocturaField(server.address, { server.address = it }, "Adresa serverului, de ex. 192.168.1.5",
                Modifier.fillMaxWidth().padding(vertical = 6.dp), KeyboardOptions(keyboardType = KeyboardType.Uri))
            NocturaField(server.code, { server.code = it.uppercase() }, "Codul de pe calculator",
                Modifier.fillMaxWidth().padding(vertical = 6.dp))
            SmallButton("Leagă", busy = server.busy) { scope.launch { link(server); onSynced() } }
        }
        server.message?.let { Text(it, color = Noctura.Accent, modifier = Modifier.padding(top = 8.dp)) }
    }
}
