// Ecranul filmului, separat de restul aplicației ca să poată sta doar culcat
// (`sensorLandscape` în manifest), cum a cerut omul: telefonul se rotește
// singur la pornire și revine la ieșire. Barele sistemului se ascund, ecranul
// nu se stinge cât merge filmul.
package app.noctura

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class PlayerActivity : ComponentActivity() {
    private lateinit var mpv: Mpv

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Texts.context = applicationContext
        fullScreen()
        mpv = Mpv(this)
        mpv.fill(savedFill(this))
        val request = intent.playRequest()
        setContent {
            NocturaTheme {
                PlayerScreen(request, mpv, onExit = { finish() })
            }
        }
    }

    // Un apel venit în timpul filmului nu trebuie să-l lase să meargă mai departe.
    override fun onStop() {
        super.onStop()
        mpv.pause()
    }

    override fun onDestroy() {
        // Episodul pornit dinainte și nevăzut nu mai are cine să-l oprească.
        Prefetch.drop()
        mpv.destroy()
        super.onDestroy()
    }

    private fun fullScreen() {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= 28) {
            // Filmul trece și pe lângă camera din ecran, ca pe Netflix.
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        val bars = WindowCompat.getInsetsController(window, window.decorView)
        bars.hide(WindowInsetsCompat.Type.systemBars())
        bars.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}
