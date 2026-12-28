package wl.smartled.rgb.ui.effetti

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import wl.smartled.rgb.R
import wl.smartled.rgb.ui.components.MlScrollableSegmented
import wl.smartled.rgb.ui.theme.MlDimens

/** Italian effect categories matching the original APK. */
val EFFECT_CATEGORIES = listOf(
    "Base",
    "Apri/Chiudi",
    "Transizione",
    "Acqua",
    "Flusso",
    "Scia",
    "Corsa",
    "Corsa all'indietro",
    "Altri",
)

/** Effects within each category, with (number, name, color ARGB). */
val EFFECTS_BY_CATEGORY = mapOf(
    "Base" to listOf(
        Triple(1, "Ciclo automatico", 0xFFFF0000.toInt()),
        Triple(2, "Arcobaleno in avanti", 0xFFFF7F00.toInt()),
        Triple(3, "Arcobaleno all'indietro", 0xFFFF00FF.toInt()),
        Triple(4, "Energia multicolore", 0xFF00FF00.toInt()),
        Triple(5, "Salto sette colori", 0xFF0000FF.toInt()),
    ),
    "Apri/Chiudi" to listOf(
        Triple(6, "Apri", 0xFF00FF00.toInt()),
        Triple(7, "Chiudi", 0xFFFF0000.toInt()),
    ),
    "Transizione" to listOf(
        Triple(8, "Transizione lenta", 0xFF404040.toInt()),
        Triple(9, "Transizione veloce", 0xFF808080.toInt()),
    ),
    "Acqua" to listOf(
        Triple(10, "Onda", 0xFF00FFFF.toInt()),
        Triple(11, "Ripple", 0xFF0080FF.toInt()),
    ),
    "Flusso" to listOf(
        Triple(12, "Flusso", 0xFF00FF00.toInt()),
        Triple(13, "Marea", 0xFF0000FF.toInt()),
    ),
    "Scia" to listOf(
        Triple(14, "Scia", 0xFFFFFF00.toInt()),
        Triple(15, "Cometa", 0xFFFFFF00.toInt()),
    ),
    "Corsa" to listOf(
        Triple(16, "Corsa", 0xFFFF0000.toInt()),
        Triple(17, "Sorpasso", 0xFF00FF00.toInt()),
    ),
    "Corsa all'indietro" to listOf(
        Triple(18, "Corsa indietro", 0xFFFF0000.toInt()),
    ),
    "Altri" to listOf(
        Triple(19, "Strobo", 0xFFFFFFFF.toInt()),
        Triple(20, "Luce sporca", 0xFF404040.toInt()),
    ),
)

@Composable
fun EffettiScreen(
    onColorSent: ((Int, Int) -> Unit)? = null,
) {
    var selectedCategory by remember { mutableStateOf(0) }
    var speed by remember { mutableStateOf(50) }
    var selectedEffect by remember { mutableStateOf<Triple<Int, String, Int>?>(null) }

    val category = EFFECT_CATEGORIES[selectedCategory]
    val effects = EFFECTS_BY_CATEGORY[category] ?: emptyList()

    Column(
        modifier = Modifier.fillMaxSize().padding(MlDimens.Margin),
    ) {
        MlScrollableSegmented(
            options = EFFECT_CATEGORIES,
            selectedIndex = selectedCategory,
            onSelect = { selectedCategory = it },
        )
        Spacer(modifier = Modifier.height(MlDimens.BlockGap))

        Text(
            text = stringResource(R.string.r_speed),
            style = MaterialTheme.typography.bodyMedium,
        )
        Slider(
            value = speed.toFloat(),
            onValueChange = { speed = it.toInt() },
            valueRange = 0f..100f,
            steps = 100,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(MlDimens.BlockGap))

        Text(
            text = category,
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
        ) {
            itemsIndexed(effects) { index, effect ->
                val (number, name, color) = effect
                val isSelected = selectedEffect?.first == number
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerLow,
                        )
                        .clickable { selectedEffect = effect },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = number.toString(),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .size(32.dp)
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            .clip(CircleShape),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .size(24.dp, 16.dp)
                            .background(Color(color))
                            .clip(RoundedCornerShape(4.dp)),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = name,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
