// Bucățile panoului „Audio și subtitrări”: o coloană cu titlu și rândurile
// ei. Pista pornită are bifă și litere albe; celelalte sunt mai stinse.
package app.noctura

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TrackColumn(title: String, modifier: Modifier, lines: LazyListScope.() -> Unit) {
    Column(modifier.padding(horizontal = 12.dp)) {
        Text(title, color = Noctura.Text, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
        LazyColumn(content = lines)
    }
}

@Composable
fun TrackLine(name: String, selected: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(28.dp)) {
            if (selected) Icon(Icons.Filled.Check, contentDescription = null, tint = Noctura.Text, modifier = Modifier.size(20.dp))
        }
        Text(
            name,
            color = if (selected) Noctura.Text else Noctura.TextMuted,
            fontSize = 16.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
        )
    }
}

@Composable
fun TrackNote(text: String) {
    Text(text, color = Noctura.TextMuted, fontSize = 14.sp, modifier = Modifier.padding(start = 28.dp, top = 8.dp))
}
