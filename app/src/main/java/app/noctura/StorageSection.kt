// Setări → Stocare și Confidențialitate, ca pe desktop: cât ocupă filmele
// descărcate (și golirea lor) și adresa IP pe care o văd ceilalți din torrent.
// Pe telefon nu există VPN în Noctura, deci nota spune ce poate face omul.
package app.noctura

import android.text.format.Formatter
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable
fun StorageSection(state: SettingsState, onClear: () -> Unit) {
    val context = LocalContext.current
    SectionCard(stringResource(R.string.storage)) {
        val size = state.filmsSize?.let { Formatter.formatShortFileSize(context, it.toLong()) } ?: "…"
        Text(stringResource(R.string.films_on_phone, size), color = Noctura.Text, modifier = Modifier.padding(bottom = 8.dp))
        SmallButton(stringResource(R.string.clear_cache), busy = state.clearing, onClick = onClear)
        SettingsNoteText(stringResource(R.string.storage_note))
    }
}

@Composable
fun PrivacySection(state: SettingsState) {
    SectionCard(stringResource(R.string.privacy)) {
        val ip = state.ip
        val line = when {
            ip == null -> "…"
            ip.isEmpty() -> stringResource(R.string.ip_unknown)
            else -> stringResource(R.string.your_ip, ip)
        }
        Text(line, color = Noctura.Text)
        SettingsNoteText(stringResource(R.string.ip_note))
    }
}
