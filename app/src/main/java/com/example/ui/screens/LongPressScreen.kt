package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.VolumeMute
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.LongPressAction
import com.example.model.LongPressConfig
import com.example.ui.components.CapsuleSubScreenTopBar
import com.example.ui.components.GuideInfoDialog
import com.example.ui.components.SectionLabelWithReset

@Composable
fun LongPressScreen(
    config: LongPressConfig,
    onUpdate: ((LongPressConfig) -> LongPressConfig) -> Unit,
    onTestAction: (LongPressAction) -> Unit,
    onBack: () -> Unit
) {
    var showGuide by remember { mutableStateOf(false) }

    if (showGuide) {
        GuideInfoDialog(
            title = "Long Press Gesture",
            body = "Long-pressing the capsule executes the chosen action immediately. If 'Scroll top on long press' is enabled in App Settings, scrolling takes priority.",
            onDismiss = { showGuide = false }
        )
    }

    Scaffold(
        topBar = {
            CapsuleSubScreenTopBar(
                title = "Long Press Gesture",
                onBack = onBack,
                actions = {
                    TextButton(onClick = { showGuide = true }) { Text("Guide") }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Enable/Disable",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Long Press Gesture",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                        Switch(
                            checked = config.enabled,
                            onCheckedChange = { v -> onUpdate { it.copy(enabled = v) } },
                            modifier = Modifier.testTag("long_press_enable_switch")
                        )
                    }
                }

                SectionLabelWithReset("Gesture action", onReset = {
                    onUpdate { it.copy(action = LongPressAction.FLASHLIGHT) }
                })

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(LongPressAction.entries) { action ->
                        val selected = config.action == action
                        Column(
                            modifier = Modifier
                                .width(84.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onUpdate { it.copy(action = action) } }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceContainerHigh
                                    )
                                    .border(
                                        width = if (selected) 2.dp else 0.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = actionIcon(action),
                                    contentDescription = action.label,
                                    tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Text(
                                text = action.label,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = { onTestAction(config.action) },
                    shape = CircleShape,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Test ${config.action.label}")
                }
            }

            Button(
                onClick = onBack,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp)
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Done")
            }
        }
    }
}

private fun actionIcon(action: LongPressAction): ImageVector = when (action) {
    LongPressAction.AUTO_BRIGHTNESS -> Icons.Rounded.BrightnessAuto
    LongPressAction.VOLUME_MODE -> Icons.Rounded.VolumeMute
    LongPressAction.FLASHLIGHT -> Icons.Rounded.FlashlightOn
    LongPressAction.SCREENSHOT -> Icons.Rounded.Screenshot
    LongPressAction.LOCK_SCREEN -> Icons.Rounded.Lock
    LongPressAction.WIFI_WINDOW -> Icons.Rounded.Wifi
    LongPressAction.VOLUME_WINDOW -> Icons.AutoMirrored.Rounded.VolumeUp
    LongPressAction.INTERNET_WINDOW -> Icons.Rounded.Language
    LongPressAction.LOCATION_SETTINGS -> Icons.Rounded.LocationOn
    LongPressAction.BATTERY_SETTINGS -> Icons.Rounded.BatteryStd
    LongPressAction.DISPLAY_SETTINGS -> Icons.Rounded.Brightness6
}
