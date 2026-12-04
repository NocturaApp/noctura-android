// Suprafața pe care desenează mpv. Android o poate distruge oricând (ecran
// stins, aplicație în fundal); atunci mpv trece pe „vo=null” și continuă
// sunetul, iar la revenire primește suprafața nouă.
package app.noctura

import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import dev.jdtech.mpv.MPVLib

@Composable
fun MpvSurface(mpv: Mpv, modifier: Modifier = Modifier) {
    AndroidView(
        factory = { context -> SurfaceView(context).apply { holder.addCallback(Callback(mpv)) } },
        modifier = modifier,
    )
}

private class Callback(private val mpv: Mpv) : SurfaceHolder.Callback {
    override fun surfaceCreated(holder: SurfaceHolder) {
        MPVLib.attachSurface(holder.surface)
        MPVLib.setOptionString("force-window", "yes")
        MPVLib.setPropertyString("vo", "gpu")
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        MPVLib.setPropertyString("android-surface-size", "${width}x$height")
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        MPVLib.setPropertyString("vo", "null")
        MPVLib.setOptionString("force-window", "no")
        MPVLib.detachSurface()
    }
}
