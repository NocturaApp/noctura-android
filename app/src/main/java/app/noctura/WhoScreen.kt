// „Cine se uită?”, ecranul de la pornire când sunt mai multe profiluri, ca pe
// Netflix pe telefon: sigla sus, avatarele mari pe două coloane și „Profil nou”
// la capăt. Un profil cu PIN cere codul înainte să intre.
package app.noctura

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
fun WhoScreen(profiles: List<Profile>, onChosen: (Profile) -> Unit, onAdd: (String) -> Unit) {
    var asking by remember { mutableStateOf<Profile?>(null) }
    var adding by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().background(Noctura.Bg).systemBarsPadding().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(painterResource(R.drawable.noctura_logo), contentDescription = "Noctura", modifier = Modifier.size(44.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(R.string.who_watching), color = Noctura.Text, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            LazyVerticalGrid(GridCells.Fixed(2), Modifier.padding(top = 28.dp), horizontalArrangement = Arrangement.Center) {
                items(profiles) { profile ->
                    ProfileTile(profile, size = 112.dp) {
                        if (profile.locked) asking = profile else onChosen(profile)
                    }
                }
                item { AddTile(112.dp) { adding = true } }
            }
        }
    }
    asking?.let { profile ->
        PinDialog(profile, onCancel = { asking = null }, onRight = { asking = null; onChosen(profile) })
    }
    if (adding) AddProfileDialog(onClose = { adding = false }, onAdd = onAdd)
}
