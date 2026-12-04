// Singura activitate a aplicației: pornește tema Noctura și ecranul Acasă.
// Restul ecranelor vor fi tot Compose, schimbate în interiorul ei.
package app.noctura

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Posterul de sus trece pe sub bara de stare, ca pe Netflix.
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            NocturaTheme {
                HomeScreen()
            }
        }
    }
}
