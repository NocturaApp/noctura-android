// Câmpul în care omul lipește linkul unui add-on (cel care se termină în
// `manifest.json`), pentru add-on-urile care nu sunt în lista populară sau
// care cer o configurare pe site-ul lor.
package app.noctura

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun AddonLinkField(state: SettingsState) {
    val scope = rememberCoroutineScope()
    Column(Modifier.padding(16.dp)) {
        TextField(
            value = state.link,
            onValueChange = { state.link = it; state.failed = false },
            singleLine = true,
            placeholder = { Text("Lipește linkul unui add-on", color = Noctura.TextMuted) },
            trailingIcon = {
                if (state.link.isNotBlank()) SmallButton("Adaugă", busy = state.busy == state.link) {
                    scope.launch { install(state, state.link) }
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
            shape = RoundedCornerShape(8.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Noctura.Surface,
                unfocusedContainerColor = Noctura.Surface,
                focusedTextColor = Noctura.Text,
                unfocusedTextColor = Noctura.Text,
                cursorColor = Noctura.Accent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        if (state.failed) Text("Linkul nu e un add-on sau nu răspunde.", color = Noctura.Accent, modifier = Modifier.padding(top = 6.dp))
    }
}
