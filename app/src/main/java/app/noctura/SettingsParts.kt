// Bucățile mici ale Setărilor: titlul paginii, titlurile de secțiune, notele
// și butonul mic folosit în rânduri.
package app.noctura

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsTitle(text: String) {
    Text(text, color = Noctura.Text, fontSize = 24.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp))
}

@Composable
fun SectionTitle(text: String) {
    Text(text, color = Noctura.Text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 4.dp))
}

@Composable
fun SettingsNote(text: String) {
    Text(text, color = Noctura.TextMuted, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
}

@Composable
fun SettingsNoteText(text: String) {
    Text(text, color = Noctura.TextMuted, fontSize = 14.sp, modifier = Modifier.padding(vertical = 6.dp))
}

/// Două butoane unul lângă altul.
@Composable
fun Row2(first: @Composable () -> Unit, second: @Composable () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        first()
        second()
    }
}

/// Plin pentru „Adaugă”, cu contur pentru „Scoate”, ca ștergerea să nu fie
/// butonul care sare în ochi. Plinul e gri cu text coral, nu coral întreg: pe o
/// listă lungă de add-on-uri, zece butoane coral țipă mai tare decât posterele.
@Composable
fun SmallButton(label: String, busy: Boolean, filled: Boolean = true, onClick: () -> Unit) {
    val shape = RoundedCornerShape(6.dp)
    if (!filled) {
        OutlinedButton(onClick = onClick, shape = shape) { Text(label, color = Noctura.Text) }
        return
    }
    Button(
        onClick = onClick,
        enabled = !busy,
        shape = shape,
        colors = ButtonDefaults.buttonColors(containerColor = Noctura.Skeleton, contentColor = Noctura.Accent),
    ) {
        if (busy) CircularProgressIndicator(Modifier.size(16.dp), color = Noctura.Accent, strokeWidth = 2.dp)
        else Text(label, fontWeight = FontWeight.SemiBold)
    }
}
