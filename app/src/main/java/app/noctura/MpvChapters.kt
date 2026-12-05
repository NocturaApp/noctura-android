// Capitolele filmului, citite din mpv ca listă JSON pentru miez (chapters.rs),
// care știe ce e intro, rezumat sau generic de final. Le citim o dată, după ce
// mpv a deschis fișierul: nu se schimbă cât merge filmul.
package app.noctura

import dev.jdtech.mpv.MPVLib
import org.json.JSONArray
import org.json.JSONObject

fun mpvChapters(): String {
    val list = JSONArray()
    val count = MPVLib.getPropertyInt("chapter-list/count") ?: 0
    for (i in 0 until count) {
        val chapter = JSONObject()
        chapter.put("title", MPVLib.getPropertyString("chapter-list/$i/title") ?: "")
        chapter.put("time", MPVLib.getPropertyDouble("chapter-list/$i/time") ?: 0.0)
        list.put(chapter)
    }
    return list.toString()
}
