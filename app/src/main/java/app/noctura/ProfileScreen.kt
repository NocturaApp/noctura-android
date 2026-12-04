// Fila Profil: cine se uită acum, celelalte profiluri (și unul nou), apoi
// legarea cu Noctura Server, care ține profilurile și progresul la fel pe
// telefon și pe calculator.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(who: Who, server: ServerState) {
    val scope = rememberCoroutineScope()
    LazyColumn(Modifier.fillMaxSize().background(Noctura.Bg).statusBarsPadding()) {
        item { SettingsTitle("Profil") }
        who.current?.let { current ->
            item { ProfileTile(current, size = 96.dp) {} }
        }
        item {
            OutlinedButton(onClick = { who.current = null }, modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("Schimbă profilul", color = Noctura.Text)
            }
        }
        item { SectionTitle("Toate profilurile") }
        item {
            LazyRow {
                items(who.profiles ?: emptyList()) { profile -> ProfileTile(profile, size = 64.dp) {} }
            }
        }
        item { AddProfileField(onAdded = { scope.launch { refreshProfiles(who) } }) }
        item { SectionTitle("Noctura Server") }
        item { ServerSection(server, onSynced = { scope.launch { refreshProfiles(who) } }) }
    }
}
