// Cine se uită acum, ținut pentru toată aplicația. La pornire citim profilurile
// de pe telefon (imediat), apoi sincronizăm cu serverul în fundal și le citim
// din nou, ca un profil nou făcut pe calculator să apară fără repornire.
package app.noctura

import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.Profile
import uniffi.noctura_mobile.addProfile
import uniffi.noctura_mobile.chooseProfile
import uniffi.noctura_mobile.setPicture
import uniffi.noctura_mobile.profiles
import uniffi.noctura_mobile.syncNow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class Who {
    // `null` până le citim prima dată.
    var profiles by mutableStateOf<List<Profile>?>(null)
    // `null` cât timp ecranul „Cine se uită?” e deschis.
    var current by mutableStateOf<Profile?>(null)
}

/// `keep` e profilul ales înainte ca ecranul să pornească din nou, dacă era unul.
suspend fun startProfiles(who: Who, keep: String?) {
    refreshProfiles(who, keep)
    withContext(Dispatchers.IO) { syncNow() }
    refreshProfiles(who)
}

/// Un singur profil fără PIN intră direct; altfel omul alege, ca pe Netflix.
suspend fun refreshProfiles(who: Who, keep: String? = null) {
    val list = withContext(Dispatchers.IO) { profiles() }
    who.profiles = list
    val now = who.current
    val kept = list.find { it.uid == keep }
    if (now != null) {
        who.current = list.find { it.uid == now.uid }
    } else if (kept != null) {
        pick(who, kept)
    } else if (list.size == 1 && !list[0].locked) {
        pick(who, list[0])
    }
}

suspend fun pick(who: Who, profile: Profile) {
    withContext(Dispatchers.IO) { chooseProfile(profile.uid) }
    who.current = profile
}

/// Profilul nou ajunge și pe server, ca să apară imediat și pe calculator.
suspend fun addNewProfile(who: Who, name: String) {
    withContext(Dispatchers.IO) { addProfile(name); syncNow() }
    refreshProfiles(who)
}

suspend fun changePicture(who: Who, profile: Profile, picture: String) {
    withContext(Dispatchers.IO) { setPicture(profile.uid, picture); syncNow() }
    refreshProfiles(who)
}
