// „Cine se uită?”, ecranul de la pornire când sunt mai multe profiluri, ca pe
// Netflix pe telefon: sigla sus, avatarele mari pe două coloane și „Profil nou”
// la capăt. Un profil cu PIN cere codul înainte să intre. „Editează”, sus,
// face ca o atingere să deschidă profilul pentru schimbat, ca pe Netflix.
package app.noctura

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.Profile
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@Composable
fun WhoScreen(who: Who, profiles: List<Profile>, onChosen: (Profile) -> Unit) {
    var asking by remember { mutableStateOf<Profile?>(null) }
    var editing by remember { mutableStateOf(false) }
    val editor = remember { ProfileEditor() }
    Column(
        Modifier.fillMaxSize().background(Noctura.Bg).systemBarsPadding().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Image(painterResource(R.drawable.noctura_logo), contentDescription = "Noctura", modifier = Modifier.size(44.dp))
            TextButton(onClick = { editing = !editing }, Modifier.align(Alignment.CenterEnd)) {
                Text(stringResource(if (editing) R.string.done else R.string.edit), color = Noctura.Text)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(R.string.who_watching), color = Noctura.Text, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            LazyVerticalGrid(GridCells.Fixed(2), Modifier.padding(top = 28.dp), horizontalArrangement = Arrangement.Center) {
                items(profiles) { profile ->
                    ProfileTile(profile, size = 112.dp) {
                        when {
                            editing -> editor.edit(profile)
                            profile.locked -> asking = profile
                            else -> onChosen(profile)
                        }
                    }
                }
                item { AddTile(112.dp) { editor.new(who) } }
            }
        }
    }
    asking?.let { profile ->
        PinDialog(profile, onCancel = { asking = null }, onRight = { asking = null; onChosen(profile) })
    }
    ProfileEditorDialogs(editor, who)
}
