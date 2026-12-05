// Primul pas: sigla mare, promisiunea aplicației și „Începe”. Dedesubt stă limba,
// ca cine nu citește limba telefonului să schimbe înainte de restul pașilor.
package app.noctura

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable
fun SetupWelcome(onStart: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Spacer(Modifier.height(48.dp))
        Image(painterResource(R.drawable.noctura_logo), contentDescription = null, modifier = Modifier.size(96.dp))
        CenterText("Noctura", 36, bold = true)
        CenterText(stringResource(R.string.setup_tagline), 17, color = Noctura.TextMuted)
        WideButton(
            stringResource(R.string.setup_start), light = true,
            Modifier.fillMaxWidth().padding(top = 32.dp), icon = null, onClick = onStart,
        )
        LanguagePicker()
    }
}
