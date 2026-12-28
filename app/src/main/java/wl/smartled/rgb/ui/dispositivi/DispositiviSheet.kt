package wl.smartled.rgb.ui.dispositivi

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import wl.smartled.rgb.R
import wl.smartled.rgb.ui.components.MlColorDot
import wl.smartled.rgb.ui.theme.MlDimens

@Composable
private fun divider() =
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant),
    )

/** Dispositivi (Devices) bottom sheet: refresh, select all, groups, checkbox + status. */
@Composable
fun DispositiviSheet(
    onDismissRequest: () -> Unit,
) {
    var selectAll by remember { mutableStateOf(false) }

    val devices = listOf(
        DeviceItem("MELK-OA10", "Soggiorno", true, 0xFF00FFCF.toInt()),
        DeviceItem("MELK-OB", "Camera da letto", false, 0xFFFF0000.toInt()),
        DeviceItem("MELK-OC", "Cucina", true, 0xFF00FF00.toInt()),
        DeviceItem("JSY-BT5V", "Bagno", false, 0xFFFF00FF.toInt()),
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
    ) {
        // Header
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MlDimens.RowHorizontal, vertical = MlDimens.RowVertical),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.r_devices),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        divider()

        // Select all
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MlDimens.RowHorizontal, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            androidx.compose.material3.Checkbox(
                checked = selectAll,
                onCheckedChange = { selectAll = it },
            )
            Text(
                text = "Seleziona tutto",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        divider()

        // Device list
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
        ) {
            itemsIndexed(devices) { index, device ->
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = MlDimens.RowHorizontal, vertical = 4.dp)
                        .clickable { },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Checkbox
                    androidx.compose.material3.Checkbox(
                        checked = selectAll || device.isConnected,
                        onCheckedChange = { },
                    )
                    androidx.compose.foundation.layout.Spacer(
                        modifier = Modifier.width(MlDimens.RowHorizontal),
                    )
                    // Color dot + name
                    androidx.compose.foundation.layout.Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MlColorDot(
                            color = Color(device.color),
                            contentDescription = device.name,
                            selected = device.isConnected,
                            onClick = { },
                            size = 24.dp,
                        )
                        androidx.compose.foundation.layout.Spacer(
                            modifier = Modifier.width(12.dp),
                        )
                        Column {
                            Text(
                                text = device.name,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Text(
                                text = if (device.isConnected) "Connesso" else "Disconnesso",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    androidx.compose.foundation.layout.Spacer(
                        modifier = Modifier.weight(1f),
                    )
                    // Status icon
                    if (device.isConnected) {
                        androidx.compose.material3.Text(
                            text = "\u2713",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

private data class DeviceItem(
    val address: String,
    val name: String,
    val isConnected: Boolean,
    val color: Int,
)
