// Bucățile mici ale Setărilor: titlul paginii, titlurile de secțiune, notele
// și butonul mic folosit în rânduri.
package app.noctura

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
fun SettingsTitle() {
    Text("Surse și add-on-uri", color = Noctura.Text, fontSize = 24.sp, fontWeight = FontWeight.Bold,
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

/// Plin (coral) pentru „Adaugă”, cu contur pentru „Scoate”, ca ștergerea să nu
/// fie butonul care sare în ochi.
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
        colors = ButtonDefaults.buttonColors(containerColor = Noctura.Accent, contentColor = Noctura.Text),
    ) {
        if (busy) CircularProgressIndicator(Modifier.size(16.dp), color = Noctura.Text, strokeWidth = 2.dp)
        else Text(label)
    }
}
