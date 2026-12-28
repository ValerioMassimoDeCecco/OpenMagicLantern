package wl.smartled.rgb.ui.musica

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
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
import wl.smartled.rgb.ui.theme.MlDimens

/** Empty-state musica screen: invites the user to choose tracks and grants permission on tap. */
@Composable
fun MusicaScreen(
    onPermissionTap: () -> Unit,
    onTrackClick: (String) -> Unit,
) {
    var hasTracks by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(MlDimens.Margin),
    ) {
        if (!hasTracks) {
            // Empty state
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MlDimens.Margin),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.r_music_empty),
                    style = MaterialTheme.typography.titleLarge,
                )
                androidx.compose.foundation.layout.Spacer(
                    modifier = Modifier.height(8.dp),
                )
                Text(
                    text = stringResource(R.string.r_music_empty_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                androidx.compose.foundation.layout.Spacer(
                    modifier = Modifier.height(24.dp),
                )
                androidx.compose.material3.TextButton(
                    onClick = onPermissionTap,
                ) {
                    Text(text = stringResource(R.string.r_choose_tracks))
                }
            }
        } else {
            // Track list
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(
                    listOf("Brano 1", "Brano 2", "Brano 3"),
                    key = { it },
                ) { track ->
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .clickable { onTrackClick(track) },
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    ) {
                        Text(
                            text = track,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant),
                    )
                }
            }
        }
    }
}
