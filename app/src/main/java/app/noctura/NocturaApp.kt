// Scheletul aplicației: întâi „Cine se uită?”, apoi filele de jos (Acasă,
// Căutare, Setări, Profil) și pagina titlului deschisă peste ele. Filele rămân dedesubt cât e deschis un titlu, ca la
// întoarcere rândurile și locul din listă să fie cum le-a lăsat omul.
package app.noctura

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.coroutines.launch
import uniffi.noctura_mobile.Card

enum class Tab { Home, Search, Settings, Profile }

@Composable
fun NocturaApp() {
    var tab by remember { mutableStateOf(Tab.Home) }
    // Titlul deschis peste file; `null` când omul e pe Acasă sau Căutare.
    var open by remember { mutableStateOf<Card?>(null) }
    val home = remember { HomeState() }
    val search = remember { SearchState() }
    val settings = remember { SettingsState() }
    val who = remember { Who() }
    val server = remember { ServerState() }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { startProfiles(who) }

    val profiles = who.profiles
    if (who.current == null) {
        if (profiles == null) Box(Modifier.fillMaxSize().background(Noctura.Bg))
        else WhoScreen(profiles, onChosen = { scope.launch { pick(who, it) } })
        return
    }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Noctura.Bg,
            bottomBar = { BottomBar(tab, onPick = { tab = it }) },
        ) { bars ->
            Box(Modifier.padding(bottom = bars.calculateBottomPadding())) {
                when (tab) {
                    Tab.Home -> HomeScreen(home, onOpen = { open = it })
                    Tab.Search -> SearchScreen(search, onOpen = { open = it })
                    Tab.Settings -> SettingsScreen(settings)
                    Tab.Profile -> ProfileScreen(who, server)
                }
            }
        }
        val title = open
        if (title != null) {
            BackHandler { open = null }
            TitleScreen(title, onBack = { open = null })
        }
        StatusBarScrim()
    }
}
