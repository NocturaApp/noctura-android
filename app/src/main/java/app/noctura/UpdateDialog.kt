// Fereastra „Versiune nouă”: întâi întrebarea, apoi bara descărcării, iar dacă
// n-a mers, pagina release-ului, de unde omul poate lua APK-ul cu mâna lui.
// Stă în NocturaApp, deasupra oricărei pagini; descărcarea ține cât fereastra.
package app.noctura

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable
fun UpdateDialog(updater: Updater) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val found = updater.found
    if (!updater.open || found == null) return
    val title = when {
        updater.failed -> stringResource(R.string.update_failed)
        updater.downloading -> stringResource(R.string.update_downloading, found.version)
        else -> stringResource(R.string.update_title)
    }
    AlertDialog(
        onDismissRequest = { if (!updater.downloading) closeUpdate(updater) },
        containerColor = Noctura.Surface,
        title = { Text(title, color = Noctura.Text) },
        text = { if (updater.downloading) Progress(updater) else Text("Noctura ${found.version}", color = Noctura.Text) },
        confirmButton = {
            if (updater.failed) TextButton(onClick = {
                closeUpdate(updater)
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(found.page)))
            }) { Text(stringResource(R.string.open_page), color = Noctura.Accent) }
            else if (!updater.downloading) TextButton(onClick = { startUpdate(updater, context, scope) }) {
                Text(stringResource(R.string.install), color = Noctura.Accent)
            }
        },
        dismissButton = { TextButton(onClick = { closeUpdate(updater) }) { Text(stringResource(R.string.close), color = Noctura.TextMuted) } },
    )
}

@Composable
private fun Progress(updater: Updater) {
    val mb = 1024 * 1024
    Column {
        val part = if (updater.total > 0) updater.done.toFloat() / updater.total else 0f
        LinearProgressIndicator({ part }, Modifier.fillMaxWidth(), color = Noctura.Accent, trackColor = Noctura.Skeleton)
        val text = stringResource(R.string.update_mb, (updater.done / mb).toString(), (updater.total / mb).toString())
        Text(text, color = Noctura.TextMuted, modifier = Modifier.padding(top = 8.dp))
    }
}
