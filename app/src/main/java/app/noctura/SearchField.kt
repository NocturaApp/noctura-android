// Câmpul de căutare și mesajele din locul rezultatelor: îndemnul de la început,
// cercul de așteptare și „nimic găsit”.
package app.noctura

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun SearchField(text: String, onChange: (String) -> Unit) {
    val keyboard = LocalSoftwareKeyboardController.current
    TextField(
        value = text,
        onValueChange = onChange,
        singleLine = true,
        placeholder = { Text(stringResource(R.string.search_hint), color = Noctura.TextMuted) },
        leadingIcon = { Icon(Icons.Filled.Search, null, tint = Noctura.TextMuted) },
        // „Caută” de pe tastatură doar o ascunde: căutarea pornește oricum singură.
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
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
        modifier = Modifier.fillMaxWidth().padding(16.dp),
    )
}

@Composable
fun SearchWaiting() {
    Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Noctura.Accent)
    }
}

@Composable
fun SearchHint() {
    Message(stringResource(R.string.search_prompt))
}

@Composable
fun SearchNothing(query: String) {
    Message(stringResource(R.string.search_nothing, query))
}

@Composable
private fun Message(text: String) {
    Text(
        text,
        color = Noctura.TextMuted,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(32.dp),
    )
}
