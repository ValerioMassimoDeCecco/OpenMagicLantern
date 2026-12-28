package wl.smartled.rgb.ui.timer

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
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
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
import wl.smartled.rgb.ui.components.MlDayChip
import wl.smartled.rgb.ui.theme.MlDimens

/** Italian short day names. */
val DAY_SHORT = listOf("L", "M", "M", "G", "V", "S", "D")

/** Full Italian day names for TalkBack. */
val DAY_FULL = listOf(
    "Lunedì", "Martedì", "Mercoledì", "Giovedì", "Venerdì", "Sabato", "Domenica",
)

@Composable
fun TimerScreen(
    onColorSent: ((Int, Int) -> Unit)? = null,
) {
    var timerEnabled by remember { mutableStateOf(false) }
    var hourText by remember { mutableStateOf("08") }
    var minuteText by remember { mutableStateOf("00") }
    var selectedDays by remember { mutableStateOf(List(7) { false }) }

    @Composable
    fun dayChip(index: Int) {
        val isSelected = selectedDays[index]
        MlDayChip(
            label = DAY_SHORT[index],
            fullName = DAY_FULL[index],
            selected = isSelected,
            onClick = {
                val newDays = selectedDays.toMutableList()
                newDays[index] = !newDays[index]
                selectedDays = newDays
            },
            modifier = Modifier.size(44.dp),
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(MlDimens.Margin),
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.r_timer_on),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Switch(
                        checked = timerEnabled,
                        onCheckedChange = { timerEnabled = it },
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = stringResource(R.string.r_time),
                    style = MaterialTheme.typography.labelMedium,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TextField(
                        value = hourText,
                        onValueChange = { hourText = it },
                        singleLine = true,
                        modifier = Modifier.width(60.dp),
                    )
                    Text(text = ":", style = MaterialTheme.typography.bodyLarge)
                    TextField(
                        value = minuteText,
                        onValueChange = { minuteText = it },
                        singleLine = true,
                        modifier = Modifier.width(60.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(MlDimens.BlockGap))

        Card(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    dayChip(0)
                    dayChip(1)
                    dayChip(2)
                    dayChip(3)
                    dayChip(4)
                    dayChip(5)
                    dayChip(6)
                }
            }
        }
    }
}
