// Dala „Profil nou”, la capătul profilurilor, ca pe Netflix: un cerc cu „+”
// care deschide fereastra cu numele.
package app.noctura

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AddTile(size: Dp, onClick: () -> Unit) {
    Column(Modifier.clickable(onClick = onClick).padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(size).border(2.dp, Noctura.Skeleton, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Add, contentDescription = null, tint = Noctura.TextMuted, modifier = Modifier.size(size * 0.4f))
        }
        Text(stringResource(R.string.new_profile), color = Noctura.TextMuted, fontSize = if (size > 80.dp) 16.sp else 13.sp, modifier = Modifier.padding(top = 8.dp))
    }
}
