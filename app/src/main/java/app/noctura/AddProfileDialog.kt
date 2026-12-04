// Fereastra pentru un profil nou: doar numele. Culoarea o alege miezul,
// următoarea din paleta desktopului; avatarul se alege apoi din fila Profil.
package app.noctura

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource

@Composable
fun AddProfileDialog(onClose: () -> Unit, onAdd: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = Noctura.Surface,
        title = { Text(stringResource(R.string.new_profile), color = Noctura.Text) },
        text = { NocturaField(name, { name = it.take(30) }, stringResource(R.string.profile_name)) },
        confirmButton = {
            TextButton(enabled = name.isNotBlank(), onClick = {
                onClose()
                onAdd(name)
            }) { Text(stringResource(R.string.add), color = Noctura.Accent) }
        },
        dismissButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.cancel), color = Noctura.TextMuted) } },
    )
}
