// Câmpul de text al aplicației: fundal închis, fără linie dedesubt, cursor
// coral. Același pentru linkul unui add-on, numele unui profil și server.
package app.noctura

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun NocturaField(
    value: String,
    onChange: (String) -> Unit,
    hint: String,
    modifier: Modifier = Modifier,
    keyboard: KeyboardOptions = KeyboardOptions.Default,
    trailing: @Composable () -> Unit = {},
    // Într-o casetă de Setări, care are deja fundalul `Surface`, câmpul ia `Bg`.
    container: Color = Noctura.Surface,
) {
    TextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        placeholder = { Text(hint, color = Noctura.TextMuted) },
        trailingIcon = trailing,
        keyboardOptions = keyboard,
        shape = RoundedCornerShape(8.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = container,
            unfocusedContainerColor = container,
            focusedTextColor = Noctura.Text,
            unfocusedTextColor = Noctura.Text,
            cursorColor = Noctura.Accent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        modifier = modifier,
    )
}
