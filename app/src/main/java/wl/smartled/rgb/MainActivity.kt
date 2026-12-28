package wl.smartled.rgb

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.easylink.colorful.constants.Extras
import com.easylink.colorful.constants.Permissions
import com.easylink.colorful.service.BluetoothLEService
import com.easylink.colorful.utils.BluetoothUtil
import wl.smartled.rgb.ui.components.MlBottomSheet
import wl.smartled.rgb.ui.colore.ColoreScreen
import wl.smartled.rgb.ui.effetti.EffettiScreen
import wl.smartled.rgb.ui.microfono.MicrofonoScreen
import wl.smartled.rgb.ui.musica.MusicaScreen
import wl.smartled.rgb.ui.theme.MagicLanternTheme
import wl.smartled.rgb.ui.timer.TimerScreen

/**
 * Shell for the Magic Lantern redesign.
 *
 * Edge-to-edge: system bars are translucent and content is padded by the
 * insets (the status bar itself is never drawn). The top bar hosts the device
 * chip (opens the Dispositivi sheet), the light switch and the settings icon;
 * the bottom [NavigationBar] hosts the five sections Colore, Effetti, Musica,
 * Microfono, Timer (Timer hidden for MELK-TX devices). The real screens are
 * implemented in phases 4-7; this phase ships placeholders plus the service
 * bind/scan/lifecycle glue carried over from the original APK.
 */
@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {

    private val bluetoothUtil = BluetoothUtil.getInstance()
    private var bound = false

    // The locale captured at creation; a locale change recreates the task, and
    // the original APK finished the activity in that case.
    private var savedLocale: java.util.Locale? = null

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { granted ->
            for ((name, result) in granted) {
                if (!result) {
                    // Permission denied: original kept working with reduced behavior.
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        savedLocale = resources.configuration.locale

        val window = this.window
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            MagicLanternTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    ShellContent()
                }
            }
        }

        bindBleService()
        requestNeededPermissions()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val extra = intent.getIntExtra(Extras.MUSIC_SERVICE_NOTIFICATION_CHANGE_MODE, -1)
        if (extra == 2) {
            // Notification tapped: switch to the Musica section.
        }
    }

    override fun onBackPressed() {
        // Original behavior: move the task to the back instead of finishing.
        moveTaskToBack(true)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (savedLocale != null && savedLocale != newConfig.locale) {
            // Locale changed while running: the original finished the activity.
            finish()
        }
    }

    override fun onRestart() {
        super.onRestart()
        bindBleService()
    }

    override fun onDestroy() {
        if (bound) {
            bluetoothUtil.unbindService(this)
            bound = false
        }
        super.onDestroy()
    }

    private fun bindBleService() {
        val intent = Intent(this, BluetoothLEService::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        bluetoothUtil.bindService(this)
        bound = true
    }

    private fun requestNeededPermissions() {
        val perms = mutableListOf<String>()
        perms.addAll(Permissions.BLUETOOTH_MODE)
        perms.add("android.permission.RECORD_AUDIO")
        perms.add("android.permission.ACCESS_FINE_LOCATION")
        val missing = perms.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            permissionLauncher.launch(missing.toTypedArray())
        }
    }

    @Composable
    private fun ShellContent() {
        var selectedTab by remember { mutableStateOf(0) }
        var showDevicesSheet by remember { mutableStateOf(false) }
        var showSettings by remember { mutableStateOf(false) }

        var deviceName by remember { mutableStateOf<String?>(null) }
        var deviceConnected by remember { mutableStateOf(false) }
        var lightOn by remember { mutableStateOf(false) }

        val hasTimer = remember(deviceName) { ShellTabs.tabsFor(deviceName).size == 5 }
        val tabColore = stringResource(R.string.shell_tab_colore)
        val tabEffetti = stringResource(R.string.shell_tab_effetti)
        val tabMusica = stringResource(R.string.shell_tab_musica)
        val tabMicrofono = stringResource(R.string.shell_tab_microfono)
        val tabTimer = stringResource(R.string.shell_tab_timer)

        val tabs = remember(deviceName, hasTimer) {
            val list = mutableListOf<TabItem>(
                TabItem(tabColore, 0),
                TabItem(tabEffetti, 1),
                TabItem(tabMusica, 2),
                TabItem(tabMicrofono, 3),
            )
            if (hasTimer) {
                list.add(TabItem(tabTimer, 4))
            }
            list
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopBar(
                    deviceName = deviceName,
                    connected = deviceConnected,
                    lightOn = lightOn,
                    onDeviceChip = { showDevicesSheet = true },
                    onLightToggle = { lightOn = !lightOn },
                    onSettings = { showSettings = true },
                )
            },
            bottomBar = {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab.index,
                            onClick = { selectedTab = tab.index },
                            icon = { Icon(painter = painterResource(id = R.drawable.ic_bright), contentDescription = null) },
                            label = { Text(text = tab.label) },
                        )
                    }
                }
            },
            content = {
                if (showSettings) {
                    SettingsPlaceholder()
                } else {
                    when (selectedTab) {
                        0 -> ColoreScreen()
                        1 -> EffettiScreen()
                        2 -> MusicaScreen(onPermissionTap = { }, onTrackClick = { })
                        3 -> MicrofonoScreen(onPermissionTap = { }, onMicrophoneTypeChange = { }, onStartStop = { })
                        else -> TimerScreen()
                    }
                }

                if (showDevicesSheet) {
                    MlBottomSheet(onDismissRequest = { showDevicesSheet = false }) {
                        Text(text = stringResource(R.string.r_devices))
                        Text(text = "Devices sheet (phase 7): refresh, select all, groups, checkbox + status, " +
                                "Nuovo gruppo, searching/empty/error/Bluetooth-off/permission-denied states.")
                    }
                }
            }
        )
    }

    private data class TabItem(val label: String, val index: Int)

    @Composable
    private fun TopBar(
        deviceName: String?,
        connected: Boolean,
        lightOn: Boolean,
        onDeviceChip: () -> Unit,
        onLightToggle: () -> Unit,
        onSettings: () -> Unit,
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onDeviceChip) {
                Text(
                    text = if (deviceName == null || deviceName.isEmpty()) {
                        stringResource(R.string.r_no_device)
                    } else {
                        stringResource(
                            R.string.r_device_chip,
                            deviceName,
                            if (connected) stringResource(R.string.r_connected) else stringResource(R.string.r_disconnected)
                        )
                    }
                )
            }
            Switch(checked = lightOn, onCheckedChange = { onLightToggle() })
            IconButton(onClick = onSettings) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_bright),
                    contentDescription = null,
                )
            }
        }
    }

    @Composable
    private fun ColorePlaceholder() {
        Text(text = stringResource(R.string.shell_tab_colore) + " (phase 4)")
    }

    @Composable
    private fun EffettiPlaceholder() {
        Text(text = stringResource(R.string.shell_tab_effetti) + " (phase 5)")
    }

    @Composable
    private fun MusicaPlaceholder() {
        Text(text = stringResource(R.string.shell_tab_musica) + " (phase 6)")
    }

    @Composable
    private fun MicrofonoPlaceholder() {
        Text(text = stringResource(R.string.shell_tab_microfono) + " (phase 6)")
    }

    @Composable
    private fun TimerPlaceholder() {
        Text(text = stringResource(R.string.shell_tab_timer) + " (phase 5)")
    }

    @Composable
    private fun SettingsPlaceholder() {
        Text(text = stringResource(R.string.screen_imp_settings) + " (phase 7)")
    }
}
