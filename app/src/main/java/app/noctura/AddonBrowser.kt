// „Descoperă add-on-uri”, ca pe desktop (`settings_addon_browse.rs` acolo): două
// taburi, lista oficială a Stremio și cea a comunității, și o căutare care
// filtrează după nume și descriere. Aceleași rânduri în Setări și în configurare.
package app.noctura

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import uniffi.noctura_mobile.AddonInfo

fun LazyListScope.addonBrowser(state: SettingsState, mine: Set<String>) {
    item { AddonTabs(state) }
    val popular = state.popular
    if (popular == null) {
        item { SearchWaiting() }
        return
    }
    val shown = popular.filter { it.link !in mine && it.official == (state.tab == 0) && matches(it, state.query) }
    if (shown.isEmpty()) item { SettingsNote(stringResource(R.string.addons_none_match)) }
    items(shown, key = { it.link }) { addon -> AddonRow(addon, AddonAction.Install, state) }
}

@Composable
private fun AddonTabs(state: SettingsState) {
    Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip(stringResource(R.string.addons_official), lit = state.tab == 0) { state.tab = 0 }
            Chip(stringResource(R.string.addons_community), lit = state.tab == 1) { state.tab = 1 }
        }
        NocturaField(
            value = state.query,
            onChange = { state.query = it },
            hint = stringResource(R.string.addons_search),
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        )
    }
}

private fun matches(addon: AddonInfo, query: String): Boolean {
    val words = query.trim()
    if (words.isEmpty()) return true
    return addon.name.contains(words, ignoreCase = true) || addon.description.contains(words, ignoreCase = true)
}
