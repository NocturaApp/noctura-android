// Textele cerute din afara ecranelor Compose: mesajele de la pornirea filmului
// și de la sincronizare, puse în stare și arătate mai târziu, plus etichetele
// scurte („96 min rămase”). Ecranele iau textele direct cu `stringResource`.
// Ambele citesc din res/values*/strings.xml, în limba telefonului.
package app.noctura

import android.content.Context

object Texts {
    // Contextul aplicației, pus de fiecare activitate în `onCreate`, înainte de ecrane.
    lateinit var context: Context
}

fun text(id: Int, vararg args: Any): String = Texts.context.getString(id, *args)

fun plural(id: Int, count: Int): String = Texts.context.resources.getQuantityString(id, count, count)
