// Fila Profil, ca „Netflix-ul meu” de pe telefon: avatarul mare al celui care
// se uită (atins, schimbă desenul), numele și „Schimbă profilul”, legăturile
// spre istoric, „Lista mea” și setări, apoi profilurile casei (atinse, se
// schimbă) și Noctura Server. Un profil „Copii” nu face și nu schimbă profiluri.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import uniffi.noctura_mobile.Profile
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@Composable
fun ProfileScreen(who: Who, server: ServerState, onPage: (Page) -> Unit, onSetup: () -> Unit) {
    val scope = rememberCoroutineScope()
    val editor = remember { ProfileEditor() }
    // Copiii nu fac profiluri, nu refac configurarea și nu leagă serverul, ca pe desktop.
    val kids = who.current?.kids == true
    LazyColumn(Modifier.fillMaxSize().background(Noctura.Bg).topSafePadding(), contentPadding = PaddingValues(bottom = 16.dp)) {
        who.current?.let { current ->
            item { Me(current, onPicture = { scope.launch { changePicture(who, current, it) } }, onSwitch = { who.current = null }) }
        }
        item {
            // Ca în meniul „Netflix-ul meu”: istoricul și setările sunt pagini, nu file.
            SectionCard("Noctura") {
                LinkRow(painterResource(R.drawable.ic_history), stringResource(R.string.watch_history)) { onPage(Page.History) }
                LinkRow(rememberVectorPainter(Icons.AutoMirrored.Filled.List), stringResource(R.string.my_list)) { onPage(Page.MyList) }
                LinkRow(rememberVectorPainter(Icons.Outlined.Settings), stringResource(R.string.settings)) { onPage(Page.Settings) }
                if (!kids) LinkRow(rememberVectorPainter(Icons.Outlined.Refresh), stringResource(R.string.setup_redo), onSetup)
            }
        }
        if (!kids) item {
            SectionCard(stringResource(R.string.profiles)) {
                // Plăcile au 10dp de jur împrejur pentru atingere; trase la stânga
                // cu atât, avatarul stă pe aceeași linie cu titlul secțiunii.
                LazyRow(Modifier.offset(x = (-10).dp)) {
                    // Alt profil se alege cu „Schimbă profilul”; aici doar se schimbă.
                    items(who.profiles ?: emptyList()) { profile -> ProfileTile(profile, size = 60.dp) { editor.edit(profile) } }
                    item { AddTile(60.dp) { editor.new(who) } }
                }
            }
        }
        if (!kids) item {
            SectionCard("Noctura Server") {
                ServerSection(server, onSynced = { scope.launch { refreshProfiles(who) } })
            }
        }
    }
    ProfileEditorDialogs(editor, who)
}

@Composable
private fun Me(profile: Profile, onPicture: (String) -> Unit, onSwitch: () -> Unit) {
    var picking by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().padding(top = 28.dp, bottom = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Avatar(profile, 96.dp, Modifier.clickable { picking = true })
        Text(profile.name, color = Noctura.Text, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
        Text(stringResource(R.string.tap_avatar), color = Noctura.TextMuted, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
        WideButton(stringResource(R.string.switch_profile), light = false, Modifier.padding(top = 16.dp), icon = null, onClick = onSwitch)
    }
    if (picking) AvatarPicker(onClose = { picking = false }, onPick = onPicture)
}
