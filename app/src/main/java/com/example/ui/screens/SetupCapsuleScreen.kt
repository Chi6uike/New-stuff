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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CapsuleGeometry
import com.example.service.SystemActionExecutor
import com.example.ui.components.CapsuleSubScreenTopBar

@Composable
fun SetupCapsuleScreen(
    geometry: CapsuleGeometry,
    accessibilityEnabled: Boolean,
    onUpdateGeometry: ((CapsuleGeometry) -> CapsuleGeometry) -> Unit,
    onFinish: () -> Unit
) {
    val context = LocalContext.current
    var showPermissionDialog by remember(accessibilityEnabled) {
        mutableStateOf(!accessibilityEnabled)
    }

    if (showPermissionDialog && !accessibilityEnabled) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.AccessibilityNew,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = "Required Accessibility Permission",
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Text(
                    text = "This application uses the AccessibilityService API exclusively to provide enhanced visual functionality, such as drawing the interactive capsule over other apps — including the status bar — and enabling fast scroll-to-top gestures.\n\nWe do not collect, store, or share any personal or sensitive user data through this service.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = { SystemActionExecutor.openAccessibilitySettings(context) },
                    modifier = Modifier.testTag("open_accessibility_settings_btn")
                ) {
                    Text("Open Settings")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionDialog = false }) {
                    Text("Later")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            CapsuleSubScreenTopBar(
                title = "Size and position",
                onBack = onFinish,
                actions = {
                    TextButton(
                        onClick = {
                            onUpdateGeometry { CapsuleGeometry() }
                        }
                    ) {
                        Text("Reset")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Example",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.align(Alignment.Start)
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                // Misaligned diagram
                                Box(
                                    modifier = Modifier.size(64.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF8A95A5))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .offset(
                                                x = (geometry.xOffsetDp * 0.15f).dp,
                                                y = ((geometry.yOffsetDp - 6f) * 0.25f).dp
                                            )
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFE57373))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .offset(x = (-10).dp, y = (-10).dp)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF111318))
                                    )
                                }

                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                // Aligned target diagram
                                Box(
                                    modifier = Modifier.size(64.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF8A95A5))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF111318))
                                            .border(1.5.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                                    )
                                }
                            }

                            Text(
                                text = "Place the red circle directly under the camera cutout. It should be invisible — you should only see a straight white line near the camera. If your device has no cutout, place it where it feels comfortable.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Live Accessibility badge
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (accessibilityEnabled) {
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable {
                                if (!accessibilityEnabled) {
                                    SystemActionExecutor.openAccessibilitySettings(context)
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (accessibilityEnabled) Icons.Rounded.CheckCircle else Icons.Rounded.AccessibilityNew,
                                    contentDescription = null,
                                    tint = if (accessibilityEnabled) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                                )
                                Column {
                                    Text(
                                        text = if (accessibilityEnabled) "Accessibility Service Active" else "Accessibility Service Off",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (accessibilityEnabled) "Overlay draws above all apps" else "Tap to grant overlay permission",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                            if (!accessibilityEnabled) {
                                Text(
                                    text = "Settings",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                item {
                    CalibrationSliderRow(
                        label = "X Position",
                        value = geometry.xOffsetDp,
                        valueRange = -100f..100f,
                        step = 2f,
                        onValueChange = { v -> onUpdateGeometry { it.copy(xOffsetDp = v) } }
                    )
                }
                item {
                    CalibrationSliderRow(
                        label = "Y Position",
                        value = geometry.yOffsetDp,
                        valueRange = 0f..60f,
                        step = 1f,
                        onValueChange = { v -> onUpdateGeometry { it.copy(yOffsetDp = v) } }
                    )
                }
                item {
                    CalibrationSliderRow(
                        label = "Width",
                        value = geometry.widthDp,
                        valueRange = 72f..220f,
                        step = 4f,
                        onValueChange = { v -> onUpdateGeometry { it.copy(widthDp = v) } }
                    )
                }
                item {
                    CalibrationSliderRow(
                        label = "Height",
                        value = geometry.heightDp,
                        valueRange = 22f..56f,
                        step = 1f,
                        onValueChange = { v -> onUpdateGeometry { it.copy(heightDp = v) } }
                    )
                }
            }

            Button(
                onClick = onFinish,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp)
                    .testTag("next_step_setup_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Next step")
            }
        }
    }
}

@Composable
private fun CalibrationSliderRow(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    step: Float,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
            Text(text = "${value.toInt()} dp", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { onValueChange((value - step).coerceIn(valueRange.start, valueRange.endInclusive)) }
            ) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Decrease $label")
            }
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { onValueChange((value + step).coerceIn(valueRange.start, valueRange.endInclusive)) }
            ) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Increase $label")
            }
        }
    }
}
