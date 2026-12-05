// Facerea și schimbarea profilurilor, din „Cine se uită?”, din fila Profil și de
// la configurare, ca formularul de pe desktop. Un profil cu PIN cere codul
// înainte să poată fi schimbat; un profil nou primește din prima un avatar.
package app.noctura

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uniffi.noctura_mobile.Profile
import uniffi.noctura_mobile.profilePin

/// Ce scrie omul în formular; `uid` gol înseamnă un profil nou.
data class ProfileDraft(val uid: String, val name: String, val kids: Boolean, val pin: String, val picture: String)

class ProfileEditor {
    var draft by mutableStateOf<ProfileDraft?>(null)
    var asking by mutableStateOf<Profile?>(null)
}

fun ProfileEditor.new(who: Who) {
    val count = who.profiles?.size ?: 0
    draft = ProfileDraft("", "", false, "", AVATARS[count % AVATARS.size])
}

fun ProfileEditor.edit(profile: Profile) {
    if (profile.locked) asking = profile else draft = draftOf(profile, "")
}

private fun draftOf(profile: Profile, pin: String) = ProfileDraft(profile.uid, profile.name, profile.kids, pin, profile.picture)

/// Ferestrele editorului: întâi PIN-ul, dacă e cazul, apoi formularul.
@Composable
fun ProfileEditorDialogs(editor: ProfileEditor, who: Who) {
    val scope = rememberCoroutineScope()
    editor.asking?.let { profile ->
        PinDialog(profile, onCancel = { editor.asking = null }, onRight = {
            editor.asking = null
            scope.launch { editor.draft = draftOf(profile, withContext(Dispatchers.IO) { profilePin(profile.uid) }) }
        })
    }
    editor.draft?.let { draft ->
        // Ultimul profil nu se poate șterge, deci nici butonul nu apare.
        val removable = draft.uid.isNotEmpty() && (who.profiles?.size ?: 0) > 1
        ProfileForm(
            draft, removable,
            onClose = { editor.draft = null },
            onSave = { editor.draft = null; scope.launch { saveProfile(who, it) } },
            onRemove = { editor.draft = null; scope.launch { deleteProfile(who, draft.uid) } },
        )
    }
}
