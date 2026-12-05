// Acasă se reîncarcă la cerere, ca pe Netflix: când omul trage lista în jos sau
// atinge „Acasă” în bara de jos. Rândurile vechi rămân pe ecran cât vin cele
// noi; dacă nu vine nimic (fără internet), rămân acolo în loc de mesajul de eroare.
// „Continuă vizionarea” și „Lista mea” se citesc din nou și când omul închide
// pagina unui titlu, ca ce a văzut sau a adăugat acolo să apară imediat.
package app.noctura

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.homeRows

fun HomeState.refresh() {
    refreshing = true
    attempt += 1
    personal += 1
}

/// „Acasă” atinsă în bara de jos: lista urcă sus și rândurile se reîncarcă.
fun pickTab(picked: Tab, current: Tab, home: HomeState, scope: CoroutineScope) {
    if (picked != Tab.Home) return
    home.refresh()
    scope.launch {
        if (current == Tab.Home) home.list.animateScrollToItem(0) else home.list.scrollToItem(0)
    }
}

/// La prima deschidere, la „Încearcă din nou” și la fiecare `refresh`.
suspend fun loadHome(state: HomeState) {
    if (!state.rows.isNullOrEmpty() && !state.refreshing) return
    if (state.rows.isNullOrEmpty()) state.rows = null
    val fresh = withContext(Dispatchers.IO) { homeRows() }
    if (fresh.isNotEmpty() || state.rows == null) state.rows = fresh
    state.refreshing = false
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePull(state: HomeState, content: @Composable BoxScope.() -> Unit) {
    val pull = rememberPullToRefreshState()
    PullToRefreshBox(
        isRefreshing = state.refreshing,
        onRefresh = { state.refresh() },
        state = pull,
        // Sub bara de sus a ecranului Acasă, nu ascuns de ea.
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = pull,
                isRefreshing = state.refreshing,
                containerColor = Noctura.Surface,
                color = Noctura.Accent,
                modifier = Modifier.align(Alignment.TopCenter).topSafePadding().padding(top = 56.dp),
            )
        },
        content = content,
    )
}
