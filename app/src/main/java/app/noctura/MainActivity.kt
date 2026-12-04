// Singura activitate a aplicației: pornește tema Noctura și scheletul cu file
// (`NocturaApp`). Toate ecranele sunt Compose, schimbate în interiorul ei.
package app.noctura

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Posterul de sus trece pe sub bara de stare, ca pe Netflix. Aplicația e
        // mereu întunecată, deci ora și bateria rămân albe și pe un telefon în
        // tema luminoasă.
        val bars = SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        super.onCreate(savedInstanceState)
        setContent {
            NocturaTheme {
                NocturaApp()
            }
        }
    }
}
