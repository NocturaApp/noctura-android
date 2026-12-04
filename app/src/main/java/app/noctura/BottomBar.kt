// Bara de jos, ca pe Netflix pe telefon: pictogramă și nume, fila activă albă
// și plină, celelalte gri și doar cu contur. Fila Profil arată avatarul celui
// care se uită, ca „Netflix-ul meu”; setările și istoricul se deschid de acolo.
// Descărcările se adaugă odată cu faza lor.
package app.noctura

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uniffi.noctura_mobile.Profile

@Composable
fun BottomBar(current: Tab, profile: Profile?, onPick: (Tab) -> Unit) {
    NavigationBar(containerColor = Noctura.Bg, tonalElevation = 0.dp) {
        BarItem(Tab.Home, current, stringResource(R.string.tab_home), onPick) { Icon(if (it) Icons.Filled.Home else Icons.Outlined.Home, null) }
        BarItem(Tab.Search, current, stringResource(R.string.tab_search), onPick) { Icon(if (it) Icons.Filled.Search else Icons.Outlined.Search, null) }
        BarItem(Tab.Profile, current, stringResource(R.string.tab_profile), onPick) { picked ->
            if (profile == null) return@BarItem
            // Conturul alb arată fila aleasă, cum face și Netflix cu avatarul.
            val ring = if (picked) Modifier.border(1.5.dp, Color.White, CircleShape) else Modifier
            Avatar(profile, 24.dp, ring)
        }
    }
}

@Composable
private fun RowScope.BarItem(tab: Tab, current: Tab, label: String, onPick: (Tab) -> Unit, icon: @Composable (Boolean) -> Unit) {
    NavigationBarItem(
        selected = tab == current,
        onClick = { onPick(tab) },
        icon = { icon(tab == current) },
        label = { Text(label, fontSize = 11.sp) },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = Noctura.Text,
            selectedTextColor = Noctura.Text,
            unselectedIconColor = Noctura.TextMuted,
            unselectedTextColor = Noctura.TextMuted,
            // Fără „pastila” de sub pictogramă din Material: Netflix n-o are.
            indicatorColor = Color.Transparent,
        ),
    )
}
