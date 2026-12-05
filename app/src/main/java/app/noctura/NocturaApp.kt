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
import uniffi.noctura_mobile.Row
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
    // Rândul de pe Acasă deschis întreg (`RowScreen`), peste file.
    var wholeRow by remember { mutableStateOf<Row?>(null) }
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
    SyncTimer(who)
    // O versiune nouă se anunță o dată, la pornire; apoi stă în Setări.
    LaunchedEffect(Unit) {
        if (isLocalBuild(context)) return@LaunchedEffect
        checkForUpdate(updater, context)
        if (updater.found != null) updater.open = true
    }
    LaunchedEffect(who.current?.uid) {
        kept = who.current?.uid
        who.current?.let { applyProfileLanguage(context, it.uid) }
    }
    // Un profil devenit „Copii” (sau invers) își vede îndată rândurile potrivite.
    var kids by remember { mutableStateOf(who.current?.kids) }
    LaunchedEffect(who.current?.kids) {
        val now = who.current?.kids
        if (kids != null && now != null && now != kids) home.refresh()
        if (now != null) kids = now
    }
    val back = backFromPlayer()
    LaunchedEffect(who.current?.uid, back, home.personal) { loadMyList(myList) }

    val profiles = who.profiles
    if (who.current == null) {
        if (profiles == null) Box(Modifier.fillMaxSize().background(Noctura.Bg))
        else WhoScreen(who, profiles, onChosen = { scope.launch { pick(who, it) } })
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
                    Tab.Home -> HomeScreen(home, who.current, myList, onOpen = open, onProfile = { tab = Tab.Profile }, onPage = { page = it }, onRow = { wholeRow = it })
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
        wholeRow?.let { RowScreen(it, onBack = { wholeRow = null }, onOpen = open) }
        // „Înapoi” închide întâi titlul, apoi rândul, apoi pagina: ultimul `BackHandler` câștigă.
        // Pe Căutare sau Profil duce întâi la Acasă, ca pe Netflix, nu afară din aplicație.
        if (tab != Tab.Home) BackHandler { tab = Tab.Home }
        if (page != null) BackHandler { page = null }
        if (wholeRow != null) BackHandler { wholeRow = null }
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
