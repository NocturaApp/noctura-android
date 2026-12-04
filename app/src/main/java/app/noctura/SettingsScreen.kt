// Fila Setări. Deocamdată are o singură parte, sursele: Noctura nu vine cu
// surse de filme, ca pe desktop, deci omul își alege aici add-on-urile.
// Profilul și legarea cu Noctura Server vin în faza 4.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.AddonInfo
import uniffi.noctura_mobile.installedAddons
import uniffi.noctura_mobile.popularAddons
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/// Listele rămân încărcate cât omul trece pe alte file.
class SettingsState {
    var installed by mutableStateOf<List<AddonInfo>>(emptyList())
    // `null` până vine lista comunității.
    var popular by mutableStateOf<List<AddonInfo>?>(null)
    var link by mutableStateOf("")
    // Linkul care se instalează acum, ca butonul lui să arate așteptarea.
    var busy by mutableStateOf<String?>(null)
    var failed by mutableStateOf(false)
}

@Composable
fun SettingsScreen(state: SettingsState, onBack: () -> Unit) {
    LaunchedEffect(Unit) {
        state.installed = withContext(Dispatchers.IO) { installedAddons() }
        if (state.popular == null) {
            state.popular = withContext(Dispatchers.IO) { popularAddons() }
        }
    }
    val mine = state.installed.map { it.link }.toSet()
    LazyColumn(Modifier.fillMaxSize().background(Noctura.Bg).navigationBarsPadding()) {
        item { PageBar(stringResource(R.string.settings), onBack) }
        item { SectionTitle(stringResource(R.string.sources_addons)) }
        item { AddonLinkField(state) }
        item { SectionTitle(stringResource(R.string.installed)) }
        if (state.installed.isEmpty()) item { SettingsNote(stringResource(R.string.no_addons, stringResource(R.string.play))) }
        items(state.installed) { addon -> AddonRow(addon, AddonAction.Remove, state) }
        item { SectionTitle(stringResource(R.string.popular)) }
        val popular = state.popular
        if (popular == null) item { SearchWaiting() }
        else items(popular.filter { it.link !in mine }) { addon -> AddonRow(addon, AddonAction.Install, state) }
    }
}
