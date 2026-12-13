package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.DynamicCardsConfig
import com.example.service.SystemActionExecutor
import com.example.ui.components.CapsuleSubScreenTopBar
import com.example.ui.components.GuideInfoDialog
import com.example.ui.components.PalettePickerRow

@Composable
fun DynamicCardsScreen(
    config: DynamicCardsConfig,
    onUpdate: ((DynamicCardsConfig) -> DynamicCardsConfig) -> Unit,
    onOpenPlayerControl: () -> Unit,
    onOpenProgressIndication: () -> Unit,
    onOpenChargingIndicator: () -> Unit,
    onDemoTimer: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var showGuide by remember { mutableStateOf(false) }
    var showVolumePaletteDialog by remember { mutableStateOf(false) }

    if (showGuide) {
        GuideInfoDialog(
            title = "Dynamic Cards",
            body = "Dynamic Cards appear automatically when playback is active, your phone is charging, an app reports progress, or your flashlight/timer is running. Tap any card to customize its shapes and colors.",
            onDismiss = { showGuide = false }
        )
    }

    if (showVolumePaletteDialog) {
        AlertDialog(
            onDismissRequest = { showVolumePaletteDialog = false },
            title = { Text("Volume Control Accent", fontWeight = FontWeight.SemiBold) },
            text = {
                PalettePickerRow(
                    selectedPaletteId = config.volumePaletteId,
                    onSelect = { id -> onUpdate { it.copy(volumePaletteId = id) } }
                )
            },
            confirmButton = {
                Button(onClick = { showVolumePaletteDialog = false }) { Text("Done") }
            }
        )
    }

    Scaffold(
        topBar = {
            CapsuleSubScreenTopBar(
                title = "Dynamic Cards",
                onBack = onBack,
                actions = {
                    TextButton(onClick = { showGuide = true }) { Text("Guide") }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                DynamicCardMenuRow(
                    icon = Icons.Rounded.PlayArrow,
                    title = "Player control",
                    subtitle = "Available when playback is active and the player is collapsed",
                    checked = config.playerControl.enabled,
                    onCheckedChange = { v -> onUpdate { it.copy(playerControl = it.playerControl.copy(enabled = v)) } },
                    onClick = onOpenPlayerControl,
                    testTag = "dynamic_card_player"
                )
            }
            item {
                DynamicCardMenuRow(
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    title = "Volume control",
                    subtitle = "When something is playing",
                    checked = config.volumeControlEnabled,
                    onCheckedChange = { v -> onUpdate { it.copy(volumeControlEnabled = v) } },
                    onClick = { showVolumePaletteDialog = true },
                    testTag = "dynamic_card_volume"
                )
            }
            item {
                DynamicCardMenuRow(
                    icon = Icons.Rounded.DonutLarge,
                    title = "Progress Indication",
                    subtitle = "Progress from different apps (Google Play, Telegram, etc)",
                    checked = config.progressIndicator.enabled,
                    onCheckedChange = { v -> onUpdate { it.copy(progressIndicator = it.progressIndicator.copy(enabled = v)) } },
                    onClick = onOpenProgressIndication,
                    testTag = "dynamic_card_progress"
                )
            }
            item {
                DynamicCardMenuRow(
                    icon = Icons.Rounded.FlashlightOn,
                    title = "Flashlight control",
                    subtitle = "When flashlight is enabled",
                    checked = config.flashlightControlEnabled,
                    onCheckedChange = { v -> onUpdate { it.copy(flashlightControlEnabled = v) } },
                    onClick = { SystemActionExecutor.toggleFlashlight(context) },
                    testTag = "dynamic_card_flashlight"
                )
            }
            item {
                DynamicCardMenuRow(
                    icon = Icons.Rounded.Timer,
                    title = "Timer/Stopwatch",
                    subtitle = "Shown when a Clock timer or stopwatch is running in the background",
                    checked = config.timerStopwatchEnabled,
                    onCheckedChange = { v -> onUpdate { it.copy(timerStopwatchEnabled = v) } },
                    onClick = onDemoTimer,
                    testTag = "dynamic_card_timer"
                )
            }
            item {
                DynamicCardMenuRow(
                    icon = Icons.Rounded.Bolt,
                    title = "Charging Indicator",
                    subtitle = "When your phone is charging",
                    checked = config.chargingIndicator.enabled,
                    onCheckedChange = { v -> onUpdate { it.copy(chargingIndicator = it.chargingIndicator.copy(enabled = v)) } },
                    onClick = onOpenChargingIndicator,
                    testTag = "dynamic_card_charging"
                )
            }
        }
    }
}

@Composable
private fun DynamicCardMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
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
