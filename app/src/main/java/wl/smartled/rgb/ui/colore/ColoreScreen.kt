package wl.smartled.rgb.ui.colore

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.MutableState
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
import wl.smartled.rgb.ui.components.MlSegmented
import wl.smartled.rgb.ui.components.MlSwitch
import wl.smartled.rgb.ui.theme.MlDimens
import com.easylink.colorful.beans.CurrentModeBean
import androidx.compose.ui.platform.LocalContext

/**
 * Colore screen.
 *
 * Unified color state drives wheel, preview, HEX/RGB fields, saved presets and base
 * colors. Color sends to BLE are throttled to ~20/s and always end on the last value.
 * Bianco mode supports CCT + intensity with an RGBW switch and 4 color modes.
 */
@Composable
fun ColoreScreen(
    onColorSent: ((Int, Int) -> Unit)? = null,
) {
    val context = LocalContext.current
    val color = rememberColorState()
    val sender = rememberColorSender()

    var showEditDialog by remember { mutableStateOf(false) }
    var editHex by remember { mutableStateOf(color.hex) }
    var editR by remember { mutableStateOf(color.red.toString()) }
    var editG by remember { mutableStateOf(color.green.toString()) }
    var editB by remember { mutableStateOf(color.blue.toString()) }

    var segmentedIndex by remember { mutableStateOf(0) } // 0=Colore, 1=Bianco
    var isLightOn by remember { mutableStateOf(true) }

    // Saved colors (from CurrentModeBean / SharedPreferences)
    val savedColors = remember {
        mutableStateOf(
            CurrentModeBean.getCustomColors(
                context,
                intArrayOf(-1, -1, -1, -1, -1, -1)
            )
        )
    }

    // Base colors: 8 preset colors
    val baseColors = listOf(
        0xFFFF0000.toInt(), // Red
        0xFF00FF00.toInt(), // Green
        0xFF0000FF.toInt(), // Blue
        0xFFFFFF00.toInt(), // Yellow
        0xFFFF00FF.toInt(), // Magenta
        0xFF00FFFF.toInt(), // Cyan
        0xFFFFFFFF.toInt(), // White
        0xFF00FFCF.toInt(), // Magic Lantern fallback seed
    )

    // Bianco state
    var cctWarm by remember { mutableStateOf(100) }
    var cctCold by remember { mutableStateOf(100) }
    var whiteIntensity by remember { mutableStateOf(100) }
    var rgbwEnabled by remember { mutableStateOf(false) }
    var colorMode by remember { mutableStateOf(0) } // 0=RGB,1=CT,2=W,3=RGBW

    Column(
        modifier = Modifier.fillMaxSize().padding(MlDimens.Margin),
    ) {
        // Segmented: Colore / Bianco
        MlSegmented(
            options = listOf(stringResource(R.string.r_color), stringResource(R.string.r_white)),
            selectedIndex = segmentedIndex,
            onSelect = { segmentedIndex = it },
        )
        Spacer(modifier = Modifier.height(MlDimens.BlockGap))

        if (segmentedIndex == 0) {
            ColoreMode(
                color = color,
                sender = sender,
                onColorSent = onColorSent,
                showEditDialog = showEditDialog,
                editHex = editHex,
                editR = editR,
                editG = editG,
                editB = editB,
                onHexChange = { editHex = it },
                onRChange = { editR = it },
                onGChange = { editG = it },
                onBChange = { editB = it },
                onApplyEdit = {
                    color.setFromHex(editHex)
                    val r = editR.toIntOrNull() ?: 0
                    val g = editG.toIntOrNull() ?: 0
                    val b = editB.toIntOrNull() ?: 0
                    color.setFromRgb(r, g, b)
                    showEditDialog = false
                },
                onCancelEdit = { showEditDialog = false },
                savedColors = savedColors,
                baseColors = baseColors,
                onSaveColor = {
                    val newColors = savedColors.value.copyOf()
                    newColors[0] = color.argb
                    CurrentModeBean.saveCustomColors(context, newColors)
                    savedColors.value = newColors
                },
                onDeleteSaved = { index ->
                    val newColors = savedColors.value.copyOf()
                    newColors[index] = -1
                    CurrentModeBean.saveCustomColors(context, newColors)
                    savedColors.value = newColors
                },
                onBaseColorClick = { baseColor ->
                    color.argb = baseColor
                    if (isLightOn) {
                        sender.requestSend(color.argb, color.brightness) { a, b ->
                            onColorSent?.invoke(a, b)
                        }
                    }
                },
                isLightOn = isLightOn,
                onLightToggle = { isLightOn = it },
            )
        } else {
            BiancoMode(
                color = color,
                sender = sender,
                onColorSent = onColorSent,
                cctWarm = cctWarm,
                cctCold = cctCold,
                whiteIntensity = whiteIntensity,
                rgbwEnabled = rgbwEnabled,
                colorMode = colorMode,
                onCctWarmChange = { cctWarm = it },
                onCctColdChange = { cctCold = it },
                onIntensityChange = { whiteIntensity = it },
                onRgbwToggle = { rgbwEnabled = it },
                onModeChange = { colorMode = it },
                isLightOn = isLightOn,
                onLightToggle = { isLightOn = it },
            )
        }
    }
}

/** RGB mode: wheel, brightness, saved colors, base colors. */
@Composable
private fun ColoreMode(
    color: ColorState,
    sender: ColorSender,
    onColorSent: ((Int, Int) -> Unit)?,
    showEditDialog: Boolean,
    editHex: String,
    editR: String,
    editG: String,
    editB: String,
    onHexChange: (String) -> Unit,
    onRChange: (String) -> Unit,
    onGChange: (String) -> Unit,
    onBChange: (String) -> Unit,
    onApplyEdit: () -> Unit,
    onCancelEdit: () -> Unit,
    savedColors: MutableState<IntArray>,
    baseColors: List<Int>,
    onSaveColor: () -> Unit,
    onDeleteSaved: (Int) -> Unit,
    onBaseColorClick: (Int) -> Unit,
    isLightOn: Boolean,
    onLightToggle: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        // Color wheel + preview
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ColorWheel(
                selectedColor = color.outputColor,
                modifier = Modifier
                    .width(272.dp)
                    .height(272.dp),
            )
            Text(
                text = color.hex,
                style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
            )
        }

        Spacer(modifier = Modifier.width(20.dp))

        // Controls column
        Column(
            modifier = Modifier.weight(1f),
        ) {
            // Brightness slider
            Text(
                text = stringResource(R.string.r_brightness),
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            )
            Slider(
                value = color.brightness.toFloat(),
                onValueChange = {
                    color.brightness = it.toInt()
                    if (isLightOn) {
                        sender.requestSend(color.argb, color.brightness) { a, b ->
                            onColorSent?.invoke(a, b)
                        }
                    }
                },
                valueRange = 0f..100f,
                steps = 100,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Saved colors
            Text(
                text = stringResource(R.string.r_saved),
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            )
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val savedList = savedColors.value.toList()
                itemsIndexed(savedList) { index, c ->
                    if (c != -1) {
                        val isSelected = c == color.argb
                        MlColorDot(
                            color = Color(c),
                            contentDescription = "Saved color $index",
                            selected = isSelected,
                            onClick = {
                                color.argb = c
                                if (isLightOn) {
                                    sender.requestSend(c, color.brightness) { a, b ->
                                        onColorSent?.invoke(a, b)
                                    }
                                }
                            },
                            modifier = Modifier
                                .width(44.dp)
                                .height(44.dp)
                                .padding(4.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Base colors
            Text(
                text = stringResource(R.string.r_base),
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            )
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(baseColors) { _, baseColor ->
                    val isSelected = baseColor == color.argb
                    MlColorDot(
                        color = Color(baseColor),
                        contentDescription = "Base color",
                        selected = isSelected,
                        onClick = { onBaseColorClick(baseColor) },
                        modifier = Modifier
                            .width(44.dp)
                            .height(44.dp)
                            .padding(4.dp),
                    )
                }
            }
        }
    }
}

/** Bianco mode: CCT + intensity, RGBW switch, 4 color modes. */
@Composable
private fun BiancoMode(
    color: ColorState,
    sender: ColorSender,
    onColorSent: ((Int, Int) -> Unit)?,
    cctWarm: Int,
    cctCold: Int,
    whiteIntensity: Int,
    rgbwEnabled: Boolean,
    colorMode: Int,
    onCctWarmChange: (Int) -> Unit,
    onCctColdChange: (Int) -> Unit,
    onIntensityChange: (Int) -> Unit,
    onRgbwToggle: (Boolean) -> Unit,
    onModeChange: (Int) -> Unit,
    isLightOn: Boolean,
    onLightToggle: (Boolean) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
    ) {
        // Color mode segmented: RGB, CT, W, RGBW
        MlSegmented(
            options = listOf("RGB", "CT", "W", "RGBW"),
            selectedIndex = colorMode,
            onSelect = { onModeChange(it) },
        )
        Spacer(modifier = Modifier.height(20.dp))

        // CCT: warm + cold sliders
        if (colorMode == 1 || colorMode == 3) {
            Text(
                text = stringResource(R.string.r_color_temperature),
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            )
            Slider(
                value = cctWarm.toFloat(),
                onValueChange = { onCctWarmChange(it.toInt()) },
                valueRange = 0f..100f,
                steps = 100,
                modifier = Modifier.fillMaxWidth(),
            )
            Slider(
                value = cctCold.toFloat(),
                onValueChange = { onCctColdChange(it.toInt()) },
                valueRange = 0f..100f,
                steps = 100,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(20.dp))
        }

        if (colorMode == 2 || colorMode == 3) {
            // White intensity
            Text(
                text = stringResource(R.string.r_white_intensity),
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            )
            Slider(
                value = whiteIntensity.toFloat(),
                onValueChange = { onIntensityChange(it.toInt()) },
                valueRange = 0f..100f,
                steps = 100,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Light switch
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.r_light_on),
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            )
            Spacer(modifier = Modifier.weight(1f))
            androidx.compose.material3.Switch(
                checked = isLightOn,
                onCheckedChange = { onLightToggle(it) },
            )
        }

        // Compute bianco output color
        val biancoColor = when (colorMode) {
            1 -> {
                val w = cctWarm.coerceIn(0, 100)
                val c = cctCold.coerceIn(0, 100)
                val r = (255 * w / 100.0).toInt()
                val b = (255 * c / 100.0).toInt()
                0xFF000000.toInt() or ((r shl 16) and 0xFF0000) or (b and 0xFF)
            }
            2 -> 0xFFFFFFFF.toInt()
            3 -> {
                val i = whiteIntensity.coerceIn(0, 100)
                val base = color.argb
                val r = ((base shr 16) and 0xFF) * i / 100
                val g = ((base shr 8) and 0xFF) * i / 100
                val b = (base and 0xFF) * i / 100
                0xFF000000.toInt() or ((r shl 16) and 0xFF0000) or ((g shl 8) and 0x00FF00) or (b and 0xFF)
            }
            else -> color.argb
        }

        if (isLightOn) {
            sender.requestSend(biancoColor, color.brightness) { a, b ->
                onColorSent?.invoke(a, b)
            }
        }
    }
}
