// Scheletul aplicației: întâi „Cine se uită?”, la prima pornire configurarea
// (Setup.kt), apoi filele de jos (Acasă, Căutare, Profil). Peste ele se deschid
// paginile (Filme și Seriale de pe Acasă; Istoric, Lista mea și Setări din
// Profil) și paginile titlurilor, una peste
// alta: „Înapoi” de pe un titlu asemănător duce la titlul de dinainte. Filele
// rămân dedesubt, ca la întoarcere rândurile și locul din listă să fie cum le-a
// lăsat omul.
package app.noctura

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import uniffi.noctura_mobile.Card
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

enum class Tab { Home, Search, Profile }

/// Paginile deschise peste file: Filme și Seriale de pe Acasă, restul din Profil.
enum class Page { Movies, Series, History, MyList, Settings }

@Composable
fun NocturaApp() {
    // Fila, pagina și profilul trec și prin repornirea ecranului (de pildă la
    // schimbarea limbii), ca omul să nu fie întors la „Cine se uită?”.
    var tab by rememberSaveable { mutableStateOf(Tab.Home) }
    var page by rememberSaveable { mutableStateOf<Page?>(null) }
    var kept by rememberSaveable { mutableStateOf<String?>(null) }
    // Titlurile deschise peste file și pagini, ultimul deasupra.
    var opened by remember { mutableStateOf<List<Card>>(emptyList()) }
    val open = { card: Card -> opened = opened + card }
    val home = remember { HomeState() }
    val search = remember { SearchState() }
    val settings = remember { SettingsState() }
    val who = remember { Who() }
    val server = remember { ServerState() }
    val myList = remember { MyList() }
    val updater = remember { Updater() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val restore = kept
    // Configurarea apare o dată, după alegerea profilului, și din nou din fila Profil.
    var setup by rememberSaveable { mutableStateOf(!setupDone(context)) }
    LaunchedEffect(Unit) { startProfiles(who, restore) }
    // O versiune nouă se anunță o dată, la pornire; apoi stă în Setări.
    LaunchedEffect(Unit) {
        if (isLocalBuild(context)) return@LaunchedEffect
        checkForUpdate(updater, context)
        if (updater.found != null) updater.open = true
    }
    LaunchedEffect(who.current?.uid) { kept = who.current?.uid }
    val back = backFromPlayer()
    LaunchedEffect(who.current?.uid, back, home.personal) { loadMyList(myList) }

    val profiles = who.profiles
    if (who.current == null) {
        if (profiles == null) Box(Modifier.fillMaxSize().background(Noctura.Bg))
        else WhoScreen(profiles, onChosen = { scope.launch { pick(who, it) } }, onAdd = { scope.launch { addNewProfile(who, it) } })
        return
    }
    if (setup) {
        SetupScreen(settings, who, server, onDone = { setup = false; tab = Tab.Home; home.refresh() })
        return
    }

    Box(Modifier.fillMaxSize()) {
        Scaffold(containerColor = Noctura.Bg, bottomBar = { BottomBar(tab, who.current, onPick = { picked -> pickTab(picked, tab, home, scope); tab = picked }) }) { bars ->
            Box(Modifier.padding(bottom = bars.calculateBottomPadding())) {
                when (tab) {
                    Tab.Home -> HomeScreen(home, who.current, myList, onOpen = open, onProfile = { tab = Tab.Profile }, onPage = { page = it })
                    Tab.Search -> SearchScreen(search, onOpen = open)
                    Tab.Profile -> ProfileScreen(who, server, onPage = { page = it }, onSetup = { setup = true })
                }
            }
        }
        when (page) {
            Page.Movies -> BrowseScreen("movie", onBack = { page = null }, onOpen = open)
            Page.Series -> BrowseScreen("series", onBack = { page = null }, onOpen = open)
            Page.History -> HistoryScreen(onBack = { page = null }, onOpen = open)
            Page.MyList -> MyListScreen(myList, onBack = { page = null }, onOpen = open)
            Page.Settings -> SettingsScreen(settings, updater, onBack = { page = null })
            null -> {}
        }
        // „Înapoi” închide întâi titlul, apoi pagina: ultimul `BackHandler` câștigă.
        if (page != null) BackHandler { page = null }
        opened.lastOrNull()?.let { title ->
            val close = {
                opened = opened.dropLast(1)
                if (opened.isEmpty()) home.personal += 1
            }
            BackHandler(onBack = close)
            // Altă cheie pentru fiecare titlu: pagina nouă pornește de sus, cu starea ei.
            key(opened.size, title.id) { TitleScreen(title, myList, onBack = close, onOpen = open) }
        }
        UpdateDialog(updater)
    }
}
