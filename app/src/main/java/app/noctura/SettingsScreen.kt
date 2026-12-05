// Pagina Setări, cu aceleași părți ca pe desktop: redarea și subtitrările,
// stocarea, confidențialitatea, actualizările și sursele. Noctura nu vine cu
// surse de filme, deci omul își alege aici add-on-urile.
package app.noctura

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import uniffi.noctura_mobile.AddonInfo
import uniffi.noctura_mobile.Prefs
import uniffi.noctura_mobile.clearFilms
import uniffi.noctura_mobile.filmsSize
import uniffi.noctura_mobile.getPrefs
import uniffi.noctura_mobile.publicIp
import uniffi.noctura_mobile.setPrefs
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
    var prefs by mutableStateOf<Prefs?>(null)
    // `null` cât se numără; adresa IP e goală când n-a venit.
    var filmsSize by mutableStateOf<ULong?>(null)
    var ip by mutableStateOf<String?>(null)
    var clearing by mutableStateOf(false)
    // Browserul de add-on-uri: tabul (0 oficiale, 1 comunitate) și căutarea în el.
    var tab by mutableStateOf(0)
    var query by mutableStateOf("")
    // Manifestul linkului lipit, citit înainte de instalare (AddonCheck.kt).
    var checked by mutableStateOf<AddonInfo?>(null)
}

@Composable
fun SettingsScreen(state: SettingsState, updater: Updater, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    LaunchedEffect(Unit) { checkForUpdate(updater, context) }
    LaunchedEffect(Unit) {
        state.prefs = withContext(Dispatchers.IO) { getPrefs() }
        state.filmsSize = withContext(Dispatchers.IO) { filmsSize() }
        if (state.ip == null) state.ip = withContext(Dispatchers.IO) { publicIp() } ?: ""
        state.installed = withContext(Dispatchers.IO) { installedAddons() }
        if (state.popular == null) {
            state.popular = withContext(Dispatchers.IO) { popularAddons() }
        }
    }
    val mine = state.installed.map { it.link }.toSet()
    val save = { changed: Prefs -> state.prefs = changed; Thread { setPrefs(changed) }.start() }
    LazyColumn(Modifier.fillMaxSize().background(Noctura.Bg).navigationBarsPadding()) {
        item { PageBar(stringResource(R.string.settings), onBack) }
        val prefs = state.prefs
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) item {
            SectionCard(stringResource(R.string.setup_language)) { LanguagePicker(titled = false) }
        }
        if (prefs != null) item { PlaybackSection(prefs, save) }
        item { StorageSection(state, save) { scope.launch { clear(state) } } }
        item { PrivacySection(state, save) }
        item { UpdatesSection(updater) }
        item { SectionTitle(stringResource(R.string.sources_addons)) }
        if (prefs != null) item { ArchiveSwitch(prefs, save) }
        item { AddonLinkField(state) }
        item { SectionTitle(stringResource(R.string.installed)) }
        if (state.installed.isEmpty()) item { SettingsNote(stringResource(R.string.no_addons, stringResource(R.string.play))) }
        items(state.installed) { addon -> AddonRow(addon, AddonAction.Remove, state) }
        addonBrowser(state, mine)
    }
}

private suspend fun clear(state: SettingsState) {
    state.clearing = true
    state.filmsSize = withContext(Dispatchers.IO) { clearFilms(); filmsSize() }
    state.clearing = false
}
