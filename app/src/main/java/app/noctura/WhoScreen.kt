// „Cine se uită?”, ecranul de la pornire când sunt mai multe profiluri, ca pe
// Netflix. Un profil cu PIN cere codul înainte să intre.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.Profile

@Composable
fun WhoScreen(profiles: List<Profile>, onChosen: (Profile) -> Unit) {
    var asking by remember { mutableStateOf<Profile?>(null) }
    Column(
        Modifier.fillMaxSize().background(Noctura.Bg).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Cine se uită?", color = Noctura.Text, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
        LazyVerticalGrid(GridCells.Fixed(2), Modifier.padding(top = 24.dp)) {
            items(profiles) { profile ->
                ProfileTile(profile, size = 110.dp) {
                    if (profile.locked) asking = profile else onChosen(profile)
                }
            }
        }
    }
    asking?.let { profile ->
        PinDialog(profile, onCancel = { asking = null }, onRight = { asking = null; onChosen(profile) })
    }
}
