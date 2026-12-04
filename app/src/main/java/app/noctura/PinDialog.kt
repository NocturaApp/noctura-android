// Fereastra pentru PIN-ul unui profil. Codul se verifică în miez, la fel ca pe
// desktop; o greșeală golește câmpul și spune asta, fără alte pedepse.
package app.noctura

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import uniffi.noctura_mobile.Profile
import uniffi.noctura_mobile.checkPin

@Composable
fun PinDialog(profile: Profile, onCancel: () -> Unit, onRight: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onCancel,
        containerColor = Noctura.Surface,
        title = { Text("PIN pentru ${profile.name}", color = Noctura.Text) },
        text = {
            OutlinedTextField(
                value = pin,
                onValueChange = { pin = it.filter(Char::isDigit).take(8); wrong = false },
                singleLine = true,
                isError = wrong,
                supportingText = { if (wrong) Text("PIN greșit") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            )
        },
        confirmButton = {
            TextButton(onClick = {
                if (checkPin(profile.uid, pin)) onRight() else { wrong = true; pin = "" }
            }) { Text("Intră", color = Noctura.Accent) }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text("Renunță", color = Noctura.TextMuted) } },
    )
}
