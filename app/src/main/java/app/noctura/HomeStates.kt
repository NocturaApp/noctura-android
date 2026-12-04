// Acasă înainte să aibă rânduri: schelete gri cât timp vin (ca pe desktop,
// `skeleton.rs`) și un mesaj cu „Încearcă din nou” când n-a venit nimic.
package app.noctura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun HomeLoading() {
    Column(
        Modifier.fillMaxSize().background(Noctura.Bg).statusBarsPadding().padding(top = 64.dp),
    ) {
        repeat(3) {
            Row(
                Modifier.padding(start = 16.dp, top = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                repeat(4) {
                    Box(
                        Modifier
                            .size(width = 110.dp, height = 165.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Noctura.Skeleton),
                    )
                }
            }
        }
    }
}

@Composable
fun HomeOffline(onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Noctura.Bg).padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            stringResource(R.string.home_failed),
            color = Noctura.TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = Noctura.Accent),
            modifier = Modifier.padding(top = 20.dp),
        ) {
            Text(stringResource(R.string.try_again), color = Noctura.Text)
        }
    }
}
