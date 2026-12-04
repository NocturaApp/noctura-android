// Un profil nou: numele și butonul. Culoarea o alege miezul, următoarea din
// paleta desktopului; PIN-ul se pune deocamdată din Noctura de pe calculator.
package app.noctura

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.addProfile
import uniffi.noctura_mobile.syncNow

@Composable
fun AddProfileField(onAdded: () -> Unit) {
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    NocturaField(
        value = name,
        onChange = { name = it.take(30) },
        hint = "Numele unui profil nou",
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        trailing = {
            if (name.isNotBlank()) SmallButton("Adaugă", busy = false) {
                val chosen = name
                name = ""
                scope.launch {
                    withContext(Dispatchers.IO) { addProfile(chosen); syncNow() }
                    onAdded()
                }
            }
        },
    )
}
