// Paleta Noctura, copiată din `crates/app/src/theme.rs` al aplicației de desktop,
// ca telefonul și calculatorul să arate la fel. O culoare schimbată acolo se
// schimbă și aici.
package app.noctura

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object Noctura {
    // Albastru-cerneală, nu negru pur, ca posterele să iasă în evidență.
    val Bg = Color(0xFF0B0F1A)
    // Cardurile cât timp poza încă vine.
    val Surface = Color(0xFF151B2B)
    val Skeleton = Color(0xFF232B3F)
    val Text = Color(0xFFFFFFFF)
    val TextMuted = Color(0xFFB8C0D4)
    // Text peste imagini: puțin mai cald decât albul pur.
    val TextOnArt = Color(0xFFE2E7F2)
    // Accentul coral: logo, progres, butonul principal.
    val Accent = Color(0xFFFF7A59)
    // Galbenul de avertizare, de pildă pentru „adresa IP e la vedere”.
    val Warn = Color(0xFFF5C46B)
    // Verde pentru ce e bine: protejat, „Aleasă de tine”.
    val Safe = Color(0xFF6BD49A)
    // Roșu pentru ce nu se mai poate desface, ca „Șterge profilul” (roșul din paleta profilurilor).
    val Danger = Color(0xFFE5484D)
}

@Composable
fun NocturaTheme(content: @Composable () -> Unit) {
    val colors = darkColorScheme(
        background = Noctura.Bg,
        surface = Noctura.Bg,
        primary = Noctura.Accent,
        onBackground = Noctura.Text,
        onSurface = Noctura.Text,
    )
    MaterialTheme(colorScheme = colors, content = content)
}
