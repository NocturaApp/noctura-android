// Bucățile din care sunt făcute Setările de redare și subtitrări: o etichetă,
// un rând de butoane din care se alege unul și un rând cu comutator. Separat,
// ca fișierele cu secțiuni să conțină doar ce se alege, nu cum se desenează.
package app.noctura

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ChoiceLabel(text: String) {
    Text(text, color = Noctura.TextMuted, modifier = Modifier.padding(top = 8.dp))
}

@Composable
fun <T> ChoiceChips(values: List<T>, name: (T) -> String, chosen: T, onPick: (T) -> Unit) {
    LazyRow(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(values) { value -> Chip(name(value), lit = value == chosen) { onPick(value) } }
    }
}

@Composable
fun SwitchRow(text: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    // Tot rândul se apasă, nu doar comutatorul, ca pe Android în Setări.
    Row(Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text, color = Noctura.Text, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Noctura.Accent),
        )
    }
}
