// Pasul „De unde vin filmele”: Noctura nu vine cu filme, add-on-urile le găsesc.
// Aceleași rânduri ca în Setări (link lipit, cele puse, cele populare), ca omul
// să pună de la început măcar unul și „Redă” să aibă de unde porni filmul.
package app.noctura

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable
fun SetupSources(state: SettingsState) {
    val mine = state.installed.map { it.link }.toSet()
    LazyColumn(Modifier.fillMaxSize()) {
        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                SetupHeading(stringResource(R.string.setup_sources_title), stringResource(R.string.setup_sources_note))
            }
        }
        item { AddonLinkField(state) }
        if (state.installed.isNotEmpty()) item { SectionTitle(stringResource(R.string.installed)) }
        items(state.installed) { addon -> AddonRow(addon, AddonAction.Remove, state) }
        item { SectionTitle(stringResource(R.string.popular)) }
        val popular = state.popular
        if (popular == null) item { SearchWaiting() }
        else items(popular.filter { it.link !in mine }) { addon -> AddonRow(addon, AddonAction.Install, state) }
    }
}
