// Internet Archive pornit sau oprit, în Setări → Surse, ca pe desktop (`archive_off.rs`
// acolo). Pornit, filmele libere și din domeniul public apar pe Acasă și în Căutare
// și se redau direct de pe archive.org, fără torrent. Oprit, nu se mai cere nimic de acolo.
package app.noctura

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import uniffi.noctura_mobile.Prefs

@Composable
fun ArchiveSwitch(prefs: Prefs, onSave: (Prefs) -> Unit) {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
        SwitchRow(stringResource(R.string.archive_switch), prefs.archive) { onSave(prefs.copy(archive = it)) }
        SettingsNoteText(stringResource(R.string.archive_switch_note))
    }
}
