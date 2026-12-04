// Bara de jos, ca pe Netflix pe telefon: pictogramă și nume, fila activă în
// alb, celelalte estompate. Descărcările se adaugă odată cu faza lor din
// PLAN.md, ca bara să nu aibă butoane care nu fac nimic.
package app.noctura

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

@Composable
fun BottomBar(current: Tab, onPick: (Tab) -> Unit) {
    NavigationBar(containerColor = Noctura.Bg) {
        BarItem(Tab.Home, current, Icons.Filled.Home, "Acasă", onPick)
        BarItem(Tab.Search, current, Icons.Filled.Search, "Căutare", onPick)
        BarItem(Tab.Settings, current, Icons.Filled.Settings, "Setări", onPick)
        BarItem(Tab.Profile, current, Icons.Filled.Person, "Profil", onPick)
    }
}

@Composable
private fun RowScope.BarItem(
    tab: Tab,
    current: Tab,
    icon: ImageVector,
    label: String,
    onPick: (Tab) -> Unit,
) {
    NavigationBarItem(
        selected = tab == current,
        onClick = { onPick(tab) },
        icon = { Icon(icon, contentDescription = label) },
        label = { Text(label) },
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
