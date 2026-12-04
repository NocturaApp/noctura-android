// Un profil ca pe Netflix: pătrat colorat cu inițiala, numele dedesubt și un
// lacăt mic când are PIN. Pozele de profil de pe desktop vin mai târziu;
// până atunci culoarea și inițiala ajung ca să-ți recunoști profilul.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.Profile

@Composable
fun ProfileTile(profile: Profile, size: Dp = 96.dp, onClick: () -> Unit) {
    Column(Modifier.clickable(onClick = onClick).padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(size).clip(RoundedCornerShape(8.dp)).background(Color(profile.color.toInt())),
            contentAlignment = Alignment.Center,
        ) {
            Text(profile.name.take(1).uppercase(), color = Color.White, fontSize = (size.value / 2).sp, fontWeight = FontWeight.Bold)
        }
        Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(profile.name, color = Noctura.TextMuted, fontSize = 14.sp, maxLines = 1)
            if (profile.locked) {
                Icon(Icons.Filled.Lock, contentDescription = "Are PIN", tint = Noctura.TextMuted, modifier = Modifier.padding(start = 4.dp).size(14.dp))
            }
        }
    }
}
