// Pasul „Cine se uită?”: fiecare om cu profilul lui (lista, progresul și
// recomandările lui), cu aceleași dale și aceeași fereastră ca în fila Profil.
// Vine după „Ce-ți place?”, ca gusturile alese acolo să rămână ale profilului cu
// care s-a intrat. Dedesubt, legarea cu Noctura Server, pentru cine are Noctura
// pe calculator: atunci profilurile de acolo apar și aici.
package app.noctura

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupViewers(who: Who, server: ServerState) {
    val scope = rememberCoroutineScope()
    var adding by remember { mutableStateOf(false) }
    SetupPage {
        SetupHeading(stringResource(R.string.setup_who_title), stringResource(R.string.setup_who_note))
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            for (profile in who.profiles ?: emptyList()) ProfileTile(profile, size = 80.dp) {}
            AddTile(80.dp) { adding = true }
        }
        Text("Noctura Server", color = Noctura.Text, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 28.dp, bottom = 6.dp))
        ServerSection(server, onSynced = { scope.launch { refreshProfiles(who) } })
    }
    if (adding) AddProfileDialog(onClose = { adding = false }, onAdd = { scope.launch { addNewProfile(who, it) } })
}
