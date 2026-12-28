package wl.smartled.rgb.ui.impostazioni

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import wl.smartled.rgb.R
import wl.smartled.rgb.ui.components.MlRow
import wl.smartled.rgb.ui.theme.MlDimens

@Composable
private fun divider() =
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant),
    )

/** Impostazioni screen with subpage navigation. */
@Composable
fun ImpostazioniScreen() {
    var selectedSubpage by remember { mutableStateOf<Subpage?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(MlDimens.Margin),
    ) {
        if (selectedSubpage == null) {
            // Main settings list
            Text(
                text = stringResource(R.string.screen_imp_settings),
                style = MaterialTheme.typography.titleLarge,
            )
            androidx.compose.foundation.layout.Spacer(
                modifier = Modifier.height(MlDimens.BlockGap),
            )

            MlRow(
                title = stringResource(R.string.r_led_strip),
                subtitle = "Ordine pin / numero pixel",
                onClick = { selectedSubpage = Subpage.LedStrip },
            )
            divider()

            MlRow(
                title = stringResource(R.string.r_connecting_device),
                onClick = { selectedSubpage = Subpage.AutoConnect },
            )
            divider()

            MlRow(
                title = "Tema",
                subtitle = "Colore delle luci / Colori del telefono / Fisso",
                onClick = { selectedSubpage = Subpage.Theme },
            )
            divider()

            MlRow(
                title = "Shake / Agita",
                subtitle = "Attivazione scuotimento",
                onClick = { selectedSubpage = Subpage.Shake },
            )
            divider()

            MlRow(
                title = "Feedback / Help / Istruzioni",
                onClick = { selectedSubpage = Subpage.Help },
            )
            divider()

            MlRow(
                title = "About",
                onClick = { selectedSubpage = Subpage.About },
            )
        } else {
            // Subpage placeholder
            when (selectedSubpage) {
                Subpage.LedStrip -> LedStripSubpage(onBack = { selectedSubpage = null })
                Subpage.AutoConnect -> AutoConnectSubpage(onBack = { selectedSubpage = null })
                Subpage.Theme -> ThemeSubpage(onBack = { selectedSubpage = null })
                Subpage.Shake -> ShakeSubpage(onBack = { selectedSubpage = null })
                Subpage.Help -> HelpSubpage(onBack = { selectedSubpage = null })
                Subpage.About -> AboutSubpage(onBack = { selectedSubpage = null })
                else -> { /* unreachable */ }
            }
        }
    }
}

private enum class Subpage {
    LedStrip, AutoConnect, Theme, Shake, Help, About
}

/* ---- Subpages (placeholders for phase 7 completion) ---- */

@Composable
private fun LedStripSubpage(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(MlDimens.Margin),
    ) {
        Text(text = "LED Strip", style = MaterialTheme.typography.titleMedium)
        androidx.compose.foundation.layout.Spacer(
            modifier = Modifier.height(MlDimens.BlockGap),
        )
        MlRow(
            title = "Ordine pin",
            subtitle = "RGB / GRB / RBG / BRG / BGR / GBR",
            onClick = { },
        )
        divider()
        MlRow(
            title = "Numero pixel",
            subtitle = "1-1024",
            onClick = { },
        )
        TextButton(
            onClick = onBack,
        ) {
            Text(text = "Indietro")
        }
    }
}

@Composable
private fun AutoConnectSubpage(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(MlDimens.Margin),
    ) {
        Text(text = "Connessione automatica", style = MaterialTheme.typography.titleMedium)
        androidx.compose.foundation.layout.Spacer(
            modifier = Modifier.height(MlDimens.BlockGap),
        )
        Switch(
            checked = true,
            onCheckedChange = { },
        )
        TextButton(
            onClick = onBack,
        ) {
            Text(text = "Indietro")
        }
    }
}

@Composable
private fun ThemeSubpage(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(MlDimens.Margin),
    ) {
        Text(text = "Tema app", style = MaterialTheme.typography.titleMedium)
        androidx.compose.foundation.layout.Spacer(
            modifier = Modifier.height(MlDimens.BlockGap),
        )
        MlRow(
            title = "Colore delle luci (default)",
            onClick = { },
        )
        divider()
        MlRow(
            title = "Colori del telefono",
            onClick = { },
        )
        divider()
        MlRow(
            title = "Fisso",
            subtitle = "Chiaro / Scuro / Sistema",
            onClick = { },
        )
        TextButton(
            onClick = onBack,
        ) {
            Text(text = "Indietro")
        }
    }
}

@Composable
private fun ShakeSubpage(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(MlDimens.Margin),
    ) {
        Text(text = "Agita", style = MaterialTheme.typography.titleMedium)
        androidx.compose.foundation.layout.Spacer(
            modifier = Modifier.height(MlDimens.BlockGap),
        )
        MlRow(
            title = "Attivazione scuotimento",
            subtitle = "Cambia colore a ogni shake",
            onClick = { },
        )
        TextButton(
            onClick = onBack,
        ) {
            Text(text = "Indietro")
        }
    }
}

@Composable
private fun HelpSubpage(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(MlDimens.Margin),
    ) {
        Text(text = "Feedback / Help / Istruzioni / About", style = MaterialTheme.typography.titleMedium)
        androidx.compose.foundation.layout.Spacer(
            modifier = Modifier.height(MlDimens.BlockGap),
        )
        MlRow(
            title = "Istruzioni",
            onClick = { },
        )
        divider()
        MlRow(
            title = "Feedback",
            onClick = { },
        )
        TextButton(
            onClick = onBack,
        ) {
            Text(text = "Indietro")
        }
    }
}

@Composable
private fun AboutSubpage(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(MlDimens.Margin),
    ) {
        Text(text = "About", style = MaterialTheme.typography.titleMedium)
        androidx.compose.foundation.layout.Spacer(
            modifier = Modifier.height(MlDimens.BlockGap),
        )
        MlRow(
            title = "Versione",
            subtitle = "6.11.15",
            onClick = { },
        )
        TextButton(
            onClick = onBack,
        ) {
            Text(text = "Indietro")
        }
    }
}
