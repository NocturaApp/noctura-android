// Scheletul aplicației: întâi „Cine se uită?”, apoi filele de jos (Acasă,
// Căutare, Profil). Peste ele se deschid paginile din Profil (Istoric, Lista mea,
// Setări)
// și pagina unui titlu. Filele rămân dedesubt cât e deschis ceva peste ele, ca
// la întoarcere rândurile și locul din listă să fie cum le-a lăsat omul.
package app.noctura

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import kotlinx.coroutines.launch
import uniffi.noctura_mobile.Card
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

enum class Tab { Home, Search, Profile }

/// Paginile deschise din fila Profil.
enum class Page { History, MyList, Settings }

@Composable
fun NocturaApp() {
    // Fila, pagina și profilul trec și prin repornirea ecranului (de pildă la
    // schimbarea limbii), ca omul să nu fie întors la „Cine se uită?”.
    var tab by rememberSaveable { mutableStateOf(Tab.Home) }
    var page by rememberSaveable { mutableStateOf<Page?>(null) }
    var kept by rememberSaveable { mutableStateOf<String?>(null) }
    // Titlul deschis peste file și pagini; `null` când nu e niciunul.
    var open by remember { mutableStateOf<Card?>(null) }
    val home = remember { HomeState() }
    val search = remember { SearchState() }
    val settings = remember { SettingsState() }
    val who = remember { Who() }
    val server = remember { ServerState() }
    val myList = remember { MyList() }
    val scope = rememberCoroutineScope()
    val restore = kept
    LaunchedEffect(Unit) { startProfiles(who, restore) }
    LaunchedEffect(who.current?.uid) { kept = who.current?.uid }
    val back = backFromPlayer()
    LaunchedEffect(who.current?.uid, back) { loadMyList(myList) }

    val profiles = who.profiles
    if (who.current == null) {
        if (profiles == null) Box(Modifier.fillMaxSize().background(Noctura.Bg))
        else WhoScreen(profiles, onChosen = { scope.launch { pick(who, it) } }, onAdd = { scope.launch { addNewProfile(who, it) } })
        return
    }

    Box(Modifier.fillMaxSize()) {
        Scaffold(containerColor = Noctura.Bg, bottomBar = { BottomBar(tab, who.current, onPick = { tab = it }) }) { bars ->
            Box(Modifier.padding(bottom = bars.calculateBottomPadding())) {
                when (tab) {
                    Tab.Home -> HomeScreen(home, who.current, myList, onOpen = { open = it }, onProfile = { tab = Tab.Profile })
                    Tab.Search -> SearchScreen(search, onOpen = { open = it })
                    Tab.Profile -> ProfileScreen(who, server, onPage = { page = it })
                }
            }
        }
        when (page) {
            Page.History -> HistoryScreen(onBack = { page = null }, onOpen = { open = it })
            Page.MyList -> MyListScreen(myList, onBack = { page = null }, onOpen = { open = it })
            Page.Settings -> SettingsScreen(settings, onBack = { page = null })
            null -> {}
        }
        // „Înapoi” închide întâi titlul, apoi pagina: ultimul `BackHandler` câștigă.
        if (page != null) BackHandler { page = null }
        open?.let { title ->
            BackHandler { open = null }
            TitleScreen(title, myList, onBack = { open = null })
        }
        // Pe Acasă bara de sus are umbra ei, care trece lin în poster.
        if (tab != Tab.Home || page != null || open != null) StatusBarScrim()
    }
}
