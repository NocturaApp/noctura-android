// Butonul „Lista mea” de pe pagina titlului, ca pe Netflix pe telefon: un +
// cu numele dedesubt, care devine bifă când titlul e deja în listă.
package app.noctura

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MyListButton(inList: Boolean, onClick: () -> Unit) {
    Column(
        Modifier.padding(start = 8.dp, top = 12.dp).clip(RoundedCornerShape(6.dp)).clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(if (inList) Icons.Filled.Check else Icons.Filled.Add, contentDescription = null, tint = Noctura.Text, modifier = Modifier.size(26.dp))
        Text(stringResource(R.string.my_list), color = Noctura.TextMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
    }
}
