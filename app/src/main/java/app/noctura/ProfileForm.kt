// Formularul unui profil, ca pe desktop (`who_form.rs`): avatarul (atins, se
// schimbă), numele, „Profil pentru copii” și un PIN opțional, cerut la intrare.
// La un profil existent apare și „Șterge profilul”, cu o întrebare înainte.
package app.noctura

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage

@Composable
fun ProfileForm(start: ProfileDraft, removable: Boolean, onClose: () -> Unit, onSave: (ProfileDraft) -> Unit, onRemove: () -> Unit) {
    var draft by remember { mutableStateOf(start) }
    var picking by remember { mutableStateOf(false) }
    var removing by remember { mutableStateOf(false) }
    val title = if (start.uid.isEmpty()) R.string.new_profile else R.string.edit_profile
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = Noctura.Surface,
        title = { Text(stringResource(title), color = Noctura.Text) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                AsyncImage(avatarUrl(draft.picture), null, Modifier.size(84.dp).clip(CircleShape).clickable { picking = true })
                Text(stringResource(R.string.tap_avatar), color = Noctura.TextMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp, bottom = 14.dp))
                NocturaField(draft.name, { draft = draft.copy(name = it.take(30)) }, stringResource(R.string.profile_name), container = Noctura.Bg)
                KidsSwitch(draft.kids) { draft = draft.copy(kids = it) }
                NocturaField(
                    draft.pin, { pin -> draft = draft.copy(pin = pin.filter(Char::isDigit).take(8)) }, stringResource(R.string.pin_optional),
                    keyboard = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), container = Noctura.Bg,
                )
                Text(stringResource(R.string.pin_note), color = Noctura.TextMuted, fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
                if (removable) TextButton(onClick = { removing = true }, Modifier.padding(top = 8.dp)) {
                    Text(stringResource(R.string.delete_profile), color = Noctura.Danger)
                }
            }
        },
        confirmButton = {
            TextButton(enabled = draft.name.isNotBlank(), onClick = { onSave(draft) }) { Text(stringResource(R.string.save), color = Noctura.Accent) }
        },
        dismissButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.cancel), color = Noctura.TextMuted) } },
    )
    if (picking) AvatarPicker(onClose = { picking = false }, onPick = { draft = draft.copy(picture = it) })
    if (removing) RemoveProfileDialog(start.name, onCancel = { removing = false }, onYes = onRemove)
}
