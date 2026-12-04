// Un profil pe „Cine se uită?” și în fila Profil: avatarul rotund, ca pe
// desktop, numele dedesubt și un lacăt mic când are PIN.
package app.noctura

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.Profile

@Composable
fun ProfileTile(profile: Profile, size: Dp = 96.dp, onClick: () -> Unit) {
    Column(Modifier.clickable(onClick = onClick).padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Avatar(profile, size)
        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(profile.name, color = Noctura.Text, fontSize = if (size > 80.dp) 16.sp else 13.sp, maxLines = 1)
            if (profile.locked) {
                Icon(Icons.Filled.Lock, contentDescription = stringResource(R.string.has_pin), tint = Noctura.TextMuted, modifier = Modifier.padding(start = 4.dp).size(14.dp))
            }
        }
    }
}
