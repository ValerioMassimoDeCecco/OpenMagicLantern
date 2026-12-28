package wl.smartled.rgb.ui.microfono

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import wl.smartled.rgb.R
import wl.smartled.rgb.ui.components.MlSegmented
import wl.smartled.rgb.ui.theme.MlDimens

/** Microfono screen: Telefono/Esterno segmented control, amplitude bars, percentage. */
@Composable
fun MicrofonoScreen(
    onPermissionTap: () -> Unit,
    onMicrophoneTypeChange: (Int) -> Unit,
    onStartStop: () -> Unit,
) {
    var isListening by remember { mutableStateOf(false) }
    var microphoneType by remember { mutableStateOf(0) } // 0=Telefono, 1=Esterno
    var amplitudePercent by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier.fillMaxSize().padding(MlDimens.Margin),
    ) {
        // Segmented: Telefono / Esterno
        MlSegmented(
            options = listOf(stringResource(R.string.r_mic_phone), stringResource(R.string.r_mic_external)),
            selectedIndex = microphoneType,
            onSelect = { microphoneType = it },
        )
        androidx.compose.foundation.layout.Spacer(
            modifier = Modifier.height(24.dp),
        )

        // Amplitude visualization
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = if (isListening) stringResource(R.string.r_mic_listening) else stringResource(R.string.r_mic_tap_to_listen),
                style = MaterialTheme.typography.titleLarge,
            )
            androidx.compose.foundation.layout.Spacer(
                modifier = Modifier.height(16.dp),
            )
            Text(
                text = "${amplitudePercent}%",
                style = MaterialTheme.typography.displaySmall,
            )
            androidx.compose.foundation.layout.Spacer(
                modifier = Modifier.height(8.dp),
            )
            // Simple amplitude bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .padding(horizontal = 32.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                (0..10).forEach { i ->
                    val barHeight = if (i * 10 <= amplitudePercent) 24f else 4f
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(barHeight.dp)
                            .background(
                                if (i * 10 <= amplitudePercent) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant,
                            ),
                    )
                    androidx.compose.foundation.layout.Spacer(
                        modifier = Modifier.width(2.dp),
                    )
                }
            }
        }
        androidx.compose.foundation.layout.Spacer(
            modifier = Modifier.height(24.dp),
        )

        // Start/Stop button
        androidx.compose.material3.Button(
            onClick = onStartStop,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = if (isListening) stringResource(R.string.r_stop_listening) else stringResource(R.string.r_start_listening),
            )
        }
    }
}
