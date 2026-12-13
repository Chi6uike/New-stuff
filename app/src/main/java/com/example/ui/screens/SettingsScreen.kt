package com.example.ui.screens

import android.os.Build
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RoundedCorner
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerticalAlignTop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppThemeMode
import com.example.model.CapsuleMode
import com.example.model.CapsuleSettings
import com.example.model.MiniCapsuleDirection
import com.example.service.SystemActionExecutor
import com.example.viewmodel.PermissionStatus

@Composable
fun SettingsScreen(
    settings: CapsuleSettings,
    permissions: PermissionStatus,
    onOpenSetupCapsule: () -> Unit,
    onUpdateCornerRadius: (Float) -> Unit,
    onSelectMode: (CapsuleMode) -> Unit,
    onSelectDirection: (MiniCapsuleDirection) -> Unit,
    onSelectBackground: (Long) -> Unit,
    onToggleScrollTop: (Boolean) -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit
) {
    val context = LocalContext.current
    var showModeDialog by remember { mutableStateOf(false) }
    var showCornerDialog by remember { mutableStateOf(false) }
    var showDirectionDialog by remember { mutableStateOf(false) }
    var showBgDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }

    if (showModeDialog) {
        AlertDialog(
            onDismissRequest = { showModeDialog = false },
            title = { Text("Material Capsule Mode", fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CapsuleMode.entries.forEach { mode ->
                        val selected = settings.geometry.mode == mode
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    onSelectMode(mode)
                                    showModeDialog = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                RadioButton(selected = selected, onClick = null)
                                Column {
                                    Text(mode.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(mode.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showModeDialog = false }) { Text("Discard") } }
        )
    }

    if (showCornerDialog) {
        AlertDialog(
            onDismissRequest = { showCornerDialog = false },
            title = { Text("Screen Corner Radius", fontWeight = FontWeight.SemiBold) },
            text = {
                Column {
                    Text("${settings.geometry.screenCornerRadiusDp.toInt()} dp", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Slider(
                        value = settings.geometry.screenCornerRadiusDp,
                        onValueChange = onUpdateCornerRadius,
                        valueRange = 16f..44f
                    )
                }
            },
            confirmButton = { Button(onClick = { showCornerDialog = false }) { Text("Done") } }
        )
    }

    if (showDirectionDialog) {
        AlertDialog(
            onDismissRequest = { showDirectionDialog = false },
            title = { Text("Mini Capsule Direction", fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MiniCapsuleDirection.entries.forEach { dir ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onSelectDirection(dir)
                                    showDirectionDialog = false
                                }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RadioButton(selected = settings.geometry.direction == dir, onClick = null)
                            Text(dir.label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (showBgDialog) {
        val bgOptions = listOf(
            "Pure AMOLED Black" to 0xFF000000L,
            "Obsidian" to 0xFF0E1117L,
            "Graphite" to 0xFF1A1D24L,
            "Midnight Slate" to 0xFF0F172AL
        )
        AlertDialog(
            onDismissRequest = { showBgDialog = false },
            title = { Text("Capsule Background Color", fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    bgOptions.forEach { (name, argb) ->
                        val selected = settings.geometry.backgroundArgb == argb
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onSelectBackground(argb)
                                    showBgDialog = false
                                }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(argb))
                                    .border(2.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Gray, CircleShape)
                            )
                            Text(name, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("App Theme", fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppThemeMode.entries.forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onSelectTheme(mode)
                                    showThemeDialog = false
                                }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RadioButton(selected = settings.appTheme == mode, onClick = null)
                            Text(mode.label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "App Settings",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
            )
        }

        item { SettingsSectionTitle("Capsule settings") }
        item {
            SettingsActionCard(
                icon = Icons.Rounded.AspectRatio,
                title = "Set Up Capsule",
                subtitle = "Change size or position",
                onClick = onOpenSetupCapsule,
                testTag = "settings_setup_capsule"
            )
        }
        item {
            SettingsActionCard(
                icon = Icons.Rounded.RoundedCorner,
                title = "Set Up Screen Corner radius",
                subtitle = "It will optimize your Capsule for better look (${settings.geometry.screenCornerRadiusDp.toInt()} dp)",
                onClick = { showCornerDialog = true },
                testTag = "settings_corner_radius"
            )
        }
        item {
            SettingsActionCard(
                icon = Icons.Rounded.Tune,
                title = "Material Capsule Mode",
                subtitle = settings.geometry.mode.title,
                onClick = { showModeDialog = true },
                testTag = "settings_capsule_mode"
            )
        }
        item {
            SettingsActionCard(
                icon = Icons.Rounded.FormatAlignCenter,
                title = "Mini Capsule Direction",
                subtitle = settings.geometry.direction.label,
                onClick = { showDirectionDialog = true },
                testTag = "settings_capsule_direction"
            )
        }
        item {
            SettingsActionCard(
                icon = Icons.Rounded.ColorLens,
                title = "Capsule background color",
                subtitle = "Change color on your own",
                onClick = { showBgDialog = true },
                testTag = "settings_capsule_bg"
            )
        }

        item { SettingsSectionTitle("Other features") }
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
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
                        Icon(Icons.Rounded.VerticalAlignTop, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Scroll top on long press", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Scroll content on your screen to the top. (It will disable long press card gesture)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.longPress.scrollTopOnLongPress,
                        onCheckedChange = onToggleScrollTop
                    )
                }
            }
        }

        item { SettingsSectionTitle("App settings") }
        item {
            SettingsActionCard(
                icon = Icons.Rounded.DarkMode,
                title = "App Theme",
                subtitle = settings.appTheme.label,
                onClick = { showThemeDialog = true },
                testTag = "settings_app_theme"
            )
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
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
                            Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Dynamic Color", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("Match Material You system wallpaper colors", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = settings.dynamicColor, onCheckedChange = onToggleDynamicColor)
                    }
                }
            }
        }

        item { SettingsSectionTitle("System Permissions") }
        item {
            SettingsActionCard(
                icon = Icons.Rounded.AccessibilityNew,
                title = "Accessibility Overlay",
                subtitle = if (permissions.accessibilityEnabled) "Granted" else "Tap to enable in Android Accessibility",
                onClick = { SystemActionExecutor.openAccessibilitySettings(context) },
                testTag = "settings_perm_accessibility"
            )
        }
        item {
            SettingsActionCard(
                icon = Icons.Rounded.NotificationsActive,
                title = "Notification & Media Access",
                subtitle = if (permissions.notificationAccessEnabled) "Granted" else "Tap to enable media controls & progress",
                onClick = { SystemActionExecutor.openNotificationListenerSettings(context) },
                testTag = "settings_perm_notifications"
            )
        }
        item {
            SettingsActionCard(
                icon = Icons.Rounded.AutoAwesome,
                title = "Modify System Settings",
                subtitle = if (permissions.canWriteSettings) "Granted" else "Tap to allow brightness slider",
                onClick = { SystemActionExecutor.openWriteSettingsPermission(context) },
                testTag = "settings_perm_write_settings"
            )
        }
    }
}

@Composable
private fun SettingsSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 6.dp, top = 6.dp)
    )
}

@Composable
private fun SettingsActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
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
                Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
