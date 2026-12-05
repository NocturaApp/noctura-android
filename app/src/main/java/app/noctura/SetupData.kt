// Ce ține minte configurarea: semnul „s-a făcut o dată”, salvarea preferințelor
// și listele aduse la început (preferințele, add-on-urile puse și cele populare),
// aceleași pe care le folosește apoi ecranul Setări.
package app.noctura

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.Prefs
import uniffi.noctura_mobile.getPrefs
import uniffi.noctura_mobile.installedAddons
import uniffi.noctura_mobile.popularAddons
import uniffi.noctura_mobile.setPrefs

private const val PREFS = "noctura"
private const val DONE = "setup_done"

fun setupDone(context: Context): Boolean =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(DONE, false)

fun markSetupDone(context: Context, done: Boolean) =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(DONE, done).apply()

/// Pe loc pe ecran, apoi pe disc, pe alt fir: scrierea nu trebuie să țină ecranul.
fun savePrefs(state: SettingsState, changed: Prefs) {
    state.prefs = changed
    Thread { setPrefs(changed) }.start()
}

/// Lista populară vine de pe internet și durează câteva secunde, deci o cerem
/// de la primul pas, ca la pasul cu sursele să fie deja aici.
@Composable
fun SetupLoad(state: SettingsState) {
    LaunchedEffect(Unit) {
        state.prefs = withContext(Dispatchers.IO) { getPrefs() }
        state.installed = withContext(Dispatchers.IO) { installedAddons() }
        if (state.popular == null) state.popular = withContext(Dispatchers.IO) { popularAddons() }
    }
}
