// libmpv, același player ca pe desktop, legat de o suprafață Android. mpv
// trimite evenimentele pe firul lui; le mutăm pe firul interfeței, unde
// Compose citește starea (poziția, durata, pauza, încărcarea). Biblioteca are
// un singur mpv pe toată aplicația (funcții statice), deci un singur player
// deschis odată, ceea ce oricum e cazul.
package app.noctura

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import dev.jdtech.mpv.MPVLib
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class Mpv(context: Context) : MPVLib.EventObserver {
    private val main = Handler(Looper.getMainLooper())

    var position by mutableDoubleStateOf(0.0)
    var duration by mutableDoubleStateOf(0.0)
    var paused by mutableStateOf(false)
    // Adevărat până la primul cadru și cât timp mpv așteaptă bucăți din torrent.
    var buffering by mutableStateOf(true)
    var ended by mutableStateOf(false)
    // Adevărat după ce mpv a deschis fișierul; abia atunci primește subtitrări.
    var loaded by mutableStateOf(false)
    // Pe tot ecranul (marginile tăiate) sau întreg, cu benzi negre; vezi PlayerFit.
    var filled by mutableStateOf(false)
        private set
    // Viteza de redare (PlayerSpeed); rămâne aceeași de la un episod la altul.
    var speed by mutableDoubleStateOf(1.0)
        private set
    // Câte secunde de după poziție are mpv deja în memorie, pentru bara de timp.
    var cached by mutableDoubleStateOf(0.0)

    init {
        MPVLib.create(context)
        // Folderul cu fontul subtitrărilor (vezi MpvFont.kt). Fără `config`,
        // libmpv nu se uită deloc în folder, deci nici la font.
        MPVLib.setOptionString("config", "yes")
        MPVLib.setOptionString("config-dir", mpvConfigDir(context))
        MPVLib.setOptionString("vo", "gpu")
        MPVLib.setOptionString("gpu-context", "android")
        MPVLib.setOptionString("opengl-es", "yes")
        // Decodare pe cip unde se poate; emulatorul și formatele rare merg pe procesor.
        MPVLib.setOptionString("hwdec", "mediacodec-copy")
        MPVLib.setOptionString("ao", "audiotrack,opensles")
        // Fereastra apare abia când există suprafața (vezi MpvSurface).
        MPVLib.setOptionString("force-window", "no")
        MPVLib.setOptionString("keep-open", "yes")
        MPVLib.setOptionString("demuxer-max-bytes", "64MiB")
        MPVLib.init()
        MPVLib.addObserver(this)
        MPVLib.observeProperty("time-pos", MPVLib.MPV_FORMAT_DOUBLE)
        MPVLib.observeProperty("duration", MPVLib.MPV_FORMAT_DOUBLE)
        MPVLib.observeProperty("pause", MPVLib.MPV_FORMAT_FLAG)
        MPVLib.observeProperty("paused-for-cache", MPVLib.MPV_FORMAT_FLAG)
        MPVLib.observeProperty("eof-reached", MPVLib.MPV_FORMAT_FLAG)
        MPVLib.observeProperty("demuxer-cache-duration", MPVLib.MPV_FORMAT_DOUBLE)
    }

    /// `start` în secunde, ca filmul să continue de unde a rămas omul.
    fun load(url: String, start: Double) {
        // „start” rămâne pus și pentru filmul următor, deci îl punem mereu.
        MPVLib.setPropertyString("start", if (start > 0) start.toLong().toString() else "none")
        buffering = true
        loaded = false
        MPVLib.command(arrayOf("loadfile", url))
    }

    /// Înainte de altă sursă sau alt episod: filmul vechi tace, starea lui pleacă.
    fun stop() {
        MPVLib.command(arrayOf("stop"))
        ended = false
        buffering = true
        loaded = false
    }
    fun togglePause() = MPVLib.setPropertyBoolean("pause", !paused)
    fun pause() = MPVLib.setPropertyBoolean("pause", true)
    fun seekBy(seconds: Int) = MPVLib.command(arrayOf("seek", seconds.toString(), "relative"))
    fun seekTo(seconds: Double) = MPVLib.command(arrayOf("seek", seconds.toString(), "absolute"))

    /// `panscan` 1 mărește filmul până umple ecranul; 0 îl arată întreg.
    fun fill(on: Boolean) {
        filled = on
        MPVLib.setPropertyDouble("panscan", if (on) 1.0 else 0.0)
    }

    /// mpv păstrează tonul vocilor la orice viteză.
    fun changeSpeed(value: Double) {
        speed = value
        MPVLib.setPropertyDouble("speed", value)
    }

    fun destroy() {
        MPVLib.removeObserver(this)
        MPVLib.destroy()
    }

    override fun eventProperty(property: String, value: Double) {
        main.post {
            when (property) {
                "time-pos" -> position = value
                "duration" -> duration = value
                "demuxer-cache-duration" -> cached = value
            }
        }
    }

    override fun eventProperty(property: String, value: Boolean) {
        main.post {
            when (property) {
                "pause" -> paused = value
                "paused-for-cache" -> buffering = value
                "eof-reached" -> ended = value
            }
        }
    }

    // mpv mai trimite proprietăți ca text sau numere întregi; nu le cerem.
    override fun eventProperty(property: String) {}
    override fun eventProperty(property: String, value: Long) {}
    override fun eventProperty(property: String, value: String) {}

    override fun event(eventId: Int) {
        if (eventId == MPVLib.MPV_EVENT_PLAYBACK_RESTART) main.post { buffering = false }
        if (eventId == MPVLib.MPV_EVENT_FILE_LOADED) main.post { loaded = true }
    }
}
