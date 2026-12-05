// Singura activitate a aplicației: pornește tema Noctura și scheletul cu file
// (`NocturaApp`). Toate ecranele sunt Compose, schimbate în interiorul ei.
package app.noctura

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.svg.SvgDecoder
import uniffi.noctura_mobile.setAppLanguage
import uniffi.noctura_mobile.setFolders

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Posterul de sus ocupă tot ecranul. Aplicația e mereu întunecată, deci
        // bara de jos rămâne cu iconițe albe și pe un telefon în tema luminoasă.
        val bars = SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        super.onCreate(savedInstanceState)
        Texts.context = applicationContext
        // Rust nu știe singur unde are voie aplicația să scrie pe Android.
        setFolders(filesDir.path, cacheDir.path)
        // „Redă” ocolește dublajele într-o limbă pe care omul n-a ales-o (source_lang.rs).
        setAppLanguage(appLanguage(this))
        hideStatusBar()
        setContent {
            // Avatarele profilurilor sunt SVG; posterele trec mai departe ca până acum.
            setSingletonImageLoaderFactory { context ->
                ImageLoader.Builder(context).components { add(SvgDecoder.Factory()) }.build()
            }
            NocturaTheme {
                NocturaApp()
            }
        }
    }

    // Și după un dialog sau după player: cât au focusul ei, Android arată iar
    // bara, iar la întoarcere o lasă vizibilă.
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideStatusBar()
    }

    /// Bara de stare (ora, notificările) stă ascunsă cât e deschisă Noctura;
    /// omul o trage în jos când are nevoie de ea, iar apoi dispare singură.
    private fun hideStatusBar() {
        val bars = WindowCompat.getInsetsController(window, window.decorView)
        bars.hide(WindowInsetsCompat.Type.statusBars())
        bars.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}
