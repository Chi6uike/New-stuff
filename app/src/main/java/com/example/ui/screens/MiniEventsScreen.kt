package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PowerOff
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.UsbOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.MiniEventsConfig
import com.example.ui.components.CapsuleSubScreenTopBar
import com.example.ui.components.GuideInfoDialog

@Composable
fun MiniEventsScreen(
    config: MiniEventsConfig,
    onUpdate: ((MiniEventsConfig) -> MiniEventsConfig) -> Unit,
    onSetAll: (Boolean) -> Unit,
    onPreviewEvent: (String, String, String, Long) -> Unit,
    onBack: () -> Unit
) {
    var showGuide by remember { mutableStateOf(false) }
    val allEnabled = config.chargingStarted && config.chargingStopped && config.lowBatteryWarning &&
        config.wifiConnected && config.wifiDisconnected && config.headphonesConnected &&
        config.headphonesDisconnected && config.airplaneModeOn && config.airplaneModeOff &&
        config.volumeModeChanged && config.brightnessModeChanged && config.usbMounted &&
        config.usbUnmounted && config.deviceUnlock

    if (showGuide) {
        GuideInfoDialog(
            title = "Mini Capsule Events",
            body = "Toggle which system events briefly animate inside the pill capsule. Tap any event row to preview its capsule animation immediately.",
            onDismiss = { showGuide = false }
        )
    }

    Scaffold(
        topBar = {
            CapsuleSubScreenTopBar(
                title = "Mini Capsule Events",
                onBack = onBack,
                actions = {
                    TextButton(onClick = { showGuide = true }) {
                        Text("Guide")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onSetAll(!allEnabled) },
                icon = { Icon(Icons.Rounded.Check, contentDescription = null) },
                text = { Text(if (allEnabled) "Disable All Events" else "Enable All Events") },
                shape = CircleShape,
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("toggle_all_events_fab"),
                elevation = FloatingActionButtonDefaults.elevation(4.dp)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { MiniEventGroupTitle("Battery") }
            item {
                MiniEventRow(
                    icon = Icons.Rounded.Bolt,
                    title = "Charging Started",
                    subtitle = "When you connect the charger",
                    checked = config.chargingStarted,
                    onCheckedChange = { v -> onUpdate { it.copy(chargingStarted = v) } },
                    onPreview = { onPreviewEvent("Charging Started", "87%", "charging", 0xFF4ADE80) }
                )
            }
            item {
                MiniEventRow(
                    icon = Icons.Rounded.PowerOff,
                    title = "Charging Stopped",
                    subtitle = "When you disconnect the charger",
                    checked = config.chargingStopped,
                    onCheckedChange = { v -> onUpdate { it.copy(chargingStopped = v) } },
                    onPreview = { onPreviewEvent("Charging Stopped", "87%", "charging", 0xFFFBBF24) }
                )
            }
            item {
                MiniEventRow(
                    icon = Icons.Rounded.BatteryAlert,
                    title = "Low Battery Warning",
                    subtitle = "When the battery level drops to 15 percent",
                    checked = config.lowBatteryWarning,
                    onCheckedChange = { v -> onUpdate { it.copy(lowBatteryWarning = v) } },
                    onPreview = { onPreviewEvent("Low Battery (15%)", "Connect charger", "charging", 0xFFF87171) }
                )
            }

            item { MiniEventGroupTitle("Wi-Fi") }
            item {
                MiniEventRow(
                    icon = Icons.Rounded.Wifi,
                    title = "Wi-Fi Connected",
                    subtitle = "When Wi-Fi network is connected",
                    checked = config.wifiConnected,
                    onCheckedChange = { v -> onUpdate { it.copy(wifiConnected = v) } },
                    onPreview = { onPreviewEvent("Wi-Fi Connected", "", "wifi_on", 0xFF60A5FA) }
                )
            }
            item {
                MiniEventRow(
                    icon = Icons.Rounded.WifiOff,
                    title = "Wi-Fi Disconnected",
                    subtitle = "When Wi-Fi network is disconnected",
                    checked = config.wifiDisconnected,
                    onCheckedChange = { v -> onUpdate { it.copy(wifiDisconnected = v) } },
                    onPreview = { onPreviewEvent("Wi-Fi Disconnected", "", "wifi_off", 0xFFF87171) }
                )
            }

            item { MiniEventGroupTitle("Headphones") }
            item {
                MiniEventRow(
                    icon = Icons.Rounded.Bluetooth,
                    title = "Headphones Connected",
                    subtitle = "When you connect them via Bluetooth",
                    checked = config.headphonesConnected,
                    onCheckedChange = { v -> onUpdate { it.copy(headphonesConnected = v) } },
                    onPreview = { onPreviewEvent("Headphones Connected", "Bluetooth Audio", "headphones", 0xFFA78BFA) }
                )
            }
            item {
                MiniEventRow(
                    icon = Icons.Rounded.BluetoothDisabled,
                    title = "Headphones Disconnected",
                    subtitle = "When you disconnect them via Bluetooth",
                    checked = config.headphonesDisconnected,
                    onCheckedChange = { v -> onUpdate { it.copy(headphonesDisconnected = v) } },
                    onPreview = { onPreviewEvent("Headphones Disconnected", "", "headphones", 0xFFF87171) }
                )
            }

            item { MiniEventGroupTitle("Airplane mode") }
            item {
                MiniEventRow(
                    icon = Icons.Rounded.Flight,
                    title = "Airplane mode turned on",
                    subtitle = "Shown when Airplane mode is turned on",
                    checked = config.airplaneModeOn,
                    onCheckedChange = { v -> onUpdate { it.copy(airplaneModeOn = v) } },
                    onPreview = { onPreviewEvent("Airplane Mode On", "", "airplane", 0xFF60A5FA) }
                )
            }
            item {
                MiniEventRow(
                    icon = Icons.Rounded.Flight,
                    title = "Airplane mode turned off",
                    subtitle = "Shown when Airplane mode is turned off",
                    checked = config.airplaneModeOff,
                    onCheckedChange = { v -> onUpdate { it.copy(airplaneModeOff = v) } },
                    onPreview = { onPreviewEvent("Airplane Mode Off", "", "airplane", 0xFF9CA3AF) }
                )
            }

            item { MiniEventGroupTitle("Volume & Display") }
            item {
                MiniEventRow(
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    title = "Volume Mode",
                    subtitle = "When the volume mode changes",
                    checked = config.volumeModeChanged,
                    onCheckedChange = { v -> onUpdate { it.copy(volumeModeChanged = v) } },
                    onPreview = { onPreviewEvent("Vibrate Mode", "Volume mode", "volume", 0xFF60A5FA) }
                )
            }
            item {
                MiniEventRow(
                    icon = Icons.Rounded.BrightnessAuto,
                    title = "Brightness Mode",
                    subtitle = "When you enable or disable adaptive brightness",
                    checked = config.brightnessModeChanged,
                    onCheckedChange = { v -> onUpdate { it.copy(brightnessModeChanged = v) } },
                    onPreview = { onPreviewEvent("Adaptive Brightness On", "", "brightness", 0xFFFBBF24) }
                )
            }

            item { MiniEventGroupTitle("USB Device & Other") }
            item {
                MiniEventRow(
                    icon = Icons.Rounded.Usb,
                    title = "USB device mounted",
                    subtitle = "When you connect a USB device",
                    checked = config.usbMounted,
                    onCheckedChange = { v -> onUpdate { it.copy(usbMounted = v) } },
                    onPreview = { onPreviewEvent("USB Device Mounted", "", "usb", 0xFF60A5FA) }
                )
            }
            item {
                MiniEventRow(
                    icon = Icons.Rounded.UsbOff,
                    title = "USB device unmounted",
                    subtitle = "When you disconnect a USB device",
                    checked = config.usbUnmounted,
                    onCheckedChange = { v -> onUpdate { it.copy(usbUnmounted = v) } },
                    onPreview = { onPreviewEvent("USB Device Unmounted", "", "usb", 0xFFFBBF24) }
                )
            }
            item {
                MiniEventRow(
                    icon = Icons.Rounded.LockOpen,
                    title = "Device unlock",
                    subtitle = "After you unlock your device",
                    checked = config.deviceUnlock,
                    onCheckedChange = { v -> onUpdate { it.copy(deviceUnlock = v) } },
                    onPreview = { onPreviewEvent("Device Unlocked", "", "unlock", 0xFF4ADE80) }
                )
            }
        }
    }
}

@Composable
private fun MiniEventGroupTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 6.dp, top = 4.dp)
    )
}

@Composable
private fun MiniEventRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onPreview: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onPreview)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}
