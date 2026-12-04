// Alegerea avatarului, ca în formularul de profil de pe desktop: aceleași 24
// de desene, pe patru coloane. Alegerea ajunge pe server și apoi peste tot.
package app.noctura

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage

@Composable
fun AvatarPicker(onClose: () -> Unit, onPick: (String) -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = Noctura.Surface,
        title = { Text(stringResource(R.string.pick_avatar), color = Noctura.Text) },
        text = {
            LazyVerticalGrid(GridCells.Fixed(4)) {
                items(AVATARS) { name ->
                    AsyncImage(
                        model = avatarUrl(name),
                        contentDescription = name,
                        modifier = Modifier.padding(6.dp).size(56.dp).clip(CircleShape)
                            .clickable { onClose(); onPick(name) },
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.cancel), color = Noctura.TextMuted) } },
    )
}
