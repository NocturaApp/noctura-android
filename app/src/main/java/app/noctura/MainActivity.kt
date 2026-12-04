// Singura activitate a aplicației: pornește tema Noctura și scheletul cu file
// (`NocturaApp`). Toate ecranele sunt Compose, schimbate în interiorul ei.
package app.noctura

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.svg.SvgDecoder
import uniffi.noctura_mobile.setFolders

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Posterul de sus trece pe sub bara de stare, ca pe Netflix. Aplicația e
        // mereu întunecată, deci ora și bateria rămân albe și pe un telefon în
        // tema luminoasă.
        val bars = SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        super.onCreate(savedInstanceState)
        Texts.context = applicationContext
        // Rust nu știe singur unde are voie aplicația să scrie pe Android.
        setFolders(filesDir.path, cacheDir.path)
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
}
