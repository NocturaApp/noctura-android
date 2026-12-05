// O foaie de jos (ModalBottomSheet) se deschide în fereastra ei, care arată din
// nou bara de stare: ora și semnalul apăreau peste afiș, iar în player peste
// film. Ascundem bara și acolo, la fel ca în MainActivity.
package app.noctura

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/// Se cheamă din conținutul foii: urcă la fereastra ei și ascunde bara de stare.
@Composable
fun HideSheetStatusBar() {
    val view = LocalView.current
    SideEffect {
        val window = (view.parent as? DialogWindowProvider)?.window ?: return@SideEffect
        val bars = WindowCompat.getInsetsController(window, window.decorView)
        bars.hide(WindowInsetsCompat.Type.statusBars())
        bars.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}
