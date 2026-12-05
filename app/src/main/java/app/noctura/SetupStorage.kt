// Pasul „Stocare”, ca pe desktop (`setup_storage.rs` acolo): ce rămâne pe telefon
// după un film și dacă mai trimite altora după terminare. Valorile implicite
// (până la 10 GB, fără seed) sunt deja alese, deci omul poate trece mai departe
// fără să schimbe nimic. Aceleași alegeri ca în Setări → Stocare (`CacheChoices`).
package app.noctura

import android.text.format.Formatter
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import uniffi.noctura_mobile.Prefs

@Composable
fun SetupStorage(state: SettingsState) {
    val context = LocalContext.current
    SetupPage {
        val free = Formatter.formatShortFileSize(context, context.cacheDir.usableSpace)
        SetupHeading(stringResource(R.string.storage), stringResource(R.string.setup_storage_note, free))
        val prefs = state.prefs ?: return@SetupPage
        CacheChoices(prefs) { savePrefs(state, it) }
    }
}

/// Pentru rezumat: modul ales, cu limita lui când e cazul.
fun cacheName(prefs: Prefs): String = when (prefs.cache) {
    0u -> text(R.string.cache_after_watch)
    2u -> text(R.string.cache_keep_all)
    else -> "${text(R.string.cache_limit)} · ${prefs.cacheLimit} GB"
}
