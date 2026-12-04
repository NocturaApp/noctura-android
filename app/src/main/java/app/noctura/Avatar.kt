// Avatarul rotund al unui profil, ca pe desktop (`who_avatar.rs`): desenul ales
// dintre cele care vin cu aplicația (aceleași SVG-uri, în `assets/avatars`) sau,
// fără el, un cerc în culoarea profilului cu prima literă a numelui.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import uniffi.noctura_mobile.Profile

/// Numele avatarelor, în ordinea din formularul de pe desktop (`avatars.rs`).
val AVATARS: List<String> =
    (1..12).map { "adventurer-%02d".format(it) } + (1..12).map { "emoji-%02d".format(it) }

fun avatarUrl(name: String) = "file:///android_asset/avatars/$name.svg"

@Composable
fun Avatar(profile: Profile, size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier.size(size).clip(CircleShape).background(Color(profile.color.toInt())),
        contentAlignment = Alignment.Center,
    ) {
        // Un avatar necunoscut (dintr-o versiune mai nouă) lasă cercul cu inițiala.
        if (profile.picture in AVATARS) {
            AsyncImage(
                model = avatarUrl(profile.picture),
                contentDescription = profile.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        } else {
            Text(
                profile.name.take(1).uppercase(),
                color = Color.White,
                fontSize = (size.value * 0.45f).sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
