// Bucățile formularului de profil (`ProfileForm.kt`): comutatorul „Profil pentru
// copii” și întrebarea dinaintea ștergerii, care nu se mai poate desface.
package app.noctura

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun KidsSwitch(on: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.kids_profile), color = Noctura.Text)
            Text(stringResource(R.string.kids_profile_note), color = Noctura.TextMuted, fontSize = 12.sp)
        }
        Switch(on, onChange, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Noctura.Accent))
    }
}

@Composable
fun RemoveProfileDialog(name: String, onCancel: () -> Unit, onYes: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancel,
        containerColor = Noctura.Surface,
        text = { Text(stringResource(R.string.delete_profile_ask, name), color = Noctura.Text) },
        confirmButton = { TextButton(onClick = onYes) { Text(stringResource(R.string.delete_profile), color = Noctura.Danger) } },
        dismissButton = { TextButton(onClick = onCancel) { Text(stringResource(R.string.cancel), color = Noctura.TextMuted) } },
    )
}
