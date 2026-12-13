package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Shortcut
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.model.BarcodeFormatType
import com.example.model.CapsuleShapeType
import com.example.model.IconTintType
import com.example.model.ShortcutItem
import com.example.model.ShortcutSlotType
import com.example.model.ShortcutTriggerBehavior
import com.example.model.SliderStyle
import com.example.model.SliderToggleAction
import com.example.model.SliderType
import com.example.model.UserCard
import com.example.model.UserCardType
import com.example.service.SystemActionExecutor
import com.example.ui.components.BarcodeGraphic
import com.example.ui.components.CapsuleSubScreenTopBar
import com.example.ui.components.ExpandedBarcodeCard
import com.example.ui.components.ExpandedSliderCard
import com.example.ui.components.GuideInfoDialog
import com.example.ui.components.PalettePickerRow
import com.example.ui.components.PermissionWarningCard
import com.example.ui.components.SectionLabelWithReset
import com.example.ui.components.ShapePickerRow
import com.example.ui.components.SleepingCatIllustration
import com.example.ui.components.resolvePalette
import com.example.ui.components.toComposeShape
import com.example.viewmodel.InstalledAppInfo
import java.util.UUID

@Composable
fun CardsScreen(
    cards: List<UserCard>,
    onOpenCardEditor: (UserCard) -> Unit,
    onCreateNewCard: (UserCardType) -> Unit,
    onBack: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var showGuide by remember { mutableStateOf(false) }

    if (showGuide) {
        GuideInfoDialog(
            title = "Custom Cards",
            body = "Add interactive Shortcuts, Volume/Brightness Sliders, or Barcodes directly into your capsule. Swipe across the capsule to switch between active cards.",
            onDismiss = { showGuide = false }
        )
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add New Card", fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AddCardTypeRow(Icons.AutoMirrored.Rounded.Shortcut, "Shortcuts") {
                        showAddDialog = false
                        onCreateNewCard(UserCardType.SHORTCUTS)
                    }
                    AddCardTypeRow(Icons.Rounded.Tune, "Slider") {
                        showAddDialog = false
                        onCreateNewCard(UserCardType.SLIDER)
                    }
                    AddCardTypeRow(Icons.Rounded.QrCode2, "Barcode") {
                        showAddDialog = false
                        onCreateNewCard(UserCardType.BARCODE)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Discard") }
            }
        )
    }

    Scaffold(
        topBar = {
            CapsuleSubScreenTopBar(
                title = "Cards",
                onBack = onBack,
                actions = {
                    TextButton(onClick = { showGuide = true }) { Text("Guide") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                shape = CircleShape,
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("add_card_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add New Card")
            }
        }
    ) { innerPadding ->
        if (cards.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SleepingCatIllustration()
                    Text(
                        text = "Click Plus Button to add new content",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cards, key = { it.id }) { card ->
                    CardSummaryRow(card = card, onClick = { onOpenCardEditor(card) })
                }
            }
        }
    }
}

@Composable
private fun AddCardTypeRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun CardSummaryRow(card: UserCard, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = card.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                val subtitle = when (card.type) {
                    UserCardType.SHORTCUTS -> "${card.shortcuts.size} shortcuts • ${card.triggerBehavior.label}"
                    UserCardType.SLIDER -> "${card.sliderType.label} • ${card.sliderStyle.label}"
                    UserCardType.BARCODE -> "${card.barcodeLabel} • ${card.barcodeFormat.label}"
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            // Mini capsule pill badge on right matching Videos 1, 2, 3
            Surface(
                shape = CircleShape,
                color = Color(0xFF111318)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val badgeIcon = when (card.type) {
                        UserCardType.SHORTCUTS -> Icons.Rounded.Apps
                        UserCardType.SLIDER -> if (card.sliderType == SliderType.VOLUME) Icons.AutoMirrored.Rounded.VolumeUp else Icons.Rounded.Brightness6
                        UserCardType.BARCODE -> Icons.Rounded.QrCode2
                    }
                    Icon(
                        imageVector = badgeIcon,
                        contentDescription = null,
                        tint = Color(resolvePalette(card.sliderColorId).primaryArgb),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = when (card.type) {
                            UserCardType.SHORTCUTS -> "${card.shortcuts.size}/5"
                            UserCardType.SLIDER -> card.sliderType.label
                            UserCardType.BARCODE -> card.barcodeLabel.take(6)
                        },
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun CardEditorScreen(
    initialCard: UserCard,
    isNew: Boolean,
    canWriteSettings: Boolean,
    installedApps: List<InstalledAppInfo>,
    onSave: (UserCard) -> Unit,
    onDelete: (String) -> Unit,
    onBack: () -> Unit
) {
    when (initialCard.type) {
        UserCardType.SHORTCUTS -> ShortcutsCardEditor(
            initialCard = initialCard,
            isNew = isNew,
            installedApps = installedApps,
            onSave = onSave,
            onDelete = onDelete,
            onBack = onBack
        )
        UserCardType.SLIDER -> SliderCardEditor(
            initialCard = initialCard,
            isNew = isNew,
            canWriteSettings = canWriteSettings,
            onSave = onSave,
            onDelete = onDelete,
            onBack = onBack
        )
        UserCardType.BARCODE -> BarcodeCardEditor(
            initialCard = initialCard,
            isNew = isNew,
            onSave = onSave,
            onDelete = onDelete,
            onBack = onBack
        )
    }
}

@Composable
private fun ShortcutsCardEditor(
    initialCard: UserCard,
    isNew: Boolean,
    installedApps: List<InstalledAppInfo>,
    onSave: (UserCard) -> Unit,
    onDelete: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var card by remember(initialCard.id) { mutableStateOf(initialCard) }
    var showBehaviorMenu by remember { mutableStateOf(false) }
    var editingSlotIndex by remember { mutableStateOf<Int?>(null) }
    var pickingTypeForSlot by remember { mutableStateOf<Int?>(null) }
    var showAppPickerForSlot by remember { mutableStateOf<Int?>(null) }
    var showCustomInputType by remember { mutableStateOf<Pair<Int, ShortcutSlotType>?>(null) }

    editingSlotIndex?.let { slotIdx ->
        AlertDialog(
            onDismissRequest = { editingSlotIndex = null },
            title = { Text("Shortcut Type", fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AddCardTypeRow(Icons.Rounded.Apps, "Application") {
                        editingSlotIndex = null
                        showAppPickerForSlot = slotIdx
                    }
                    AddCardTypeRow(Icons.Rounded.Send, "Broadcast Intent") {
                        editingSlotIndex = null
                        showCustomInputType = slotIdx to ShortcutSlotType.BROADCAST_INTENT
                    }
                    AddCardTypeRow(Icons.Rounded.Call, "Contact") {
                        editingSlotIndex = null
                        showCustomInputType = slotIdx to ShortcutSlotType.CONTACT
                    }
                    if (card.shortcuts.any { it.slotIndex == slotIdx }) {
                        TextButton(
                            onClick = {
                                card = card.copy(shortcuts = card.shortcuts.filterNot { it.slotIndex == slotIdx })
                                editingSlotIndex = null
                            }
                        ) {
                            Text("Remove Shortcut", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { editingSlotIndex = null }) { Text("Discard") }
            }
        )
    }

    showAppPickerForSlot?.let { slotIdx ->
        var query by remember { mutableStateOf("") }
        val filtered = remember(query, installedApps) {
            if (query.isBlank()) installedApps
            else installedApps.filter { it.label.contains(query, ignoreCase = true) }
        }
        AlertDialog(
            onDismissRequest = { showAppPickerForSlot = null },
            title = { Text("Choose application", fontWeight = FontWeight.SemiBold) },
            text = {
                Column(modifier = Modifier.height(360.dp)) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search apps...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(filtered, key = { it.packageName }) { app ->
                            val bmp = remember(app.packageName) {
                                runCatching { app.icon?.toBitmap(72, 72) }.getOrNull()
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        val updated = card.shortcuts.filterNot { it.slotIndex == slotIdx } +
                                            ShortcutItem(slotIdx, ShortcutSlotType.APPLICATION, app.label, app.packageName)
                                        card = card.copy(shortcuts = updated.sortedBy { it.slotIndex })
                                        showAppPickerForSlot = null
                                    }
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = app.label,
                                        modifier = Modifier.size(32.dp).clip(CircleShape)
                                    )
                                } else {
                                    Icon(Icons.Rounded.Apps, contentDescription = null, modifier = Modifier.size(32.dp))
                                }
                                Column {
                                    Text(app.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    Text(app.packageName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showAppPickerForSlot = null }) { Text("Cancel") } }
        )
    }

    showCustomInputType?.let { (slotIdx, type) ->
        var labelText by remember { mutableStateOf("") }
        var targetText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCustomInputType = null },
            title = { Text(if (type == ShortcutSlotType.CONTACT) "Add Contact" else "Add Broadcast Intent") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = labelText,
                        onValueChange = { labelText = it },
                        label = { Text("Label") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = targetText,
                        onValueChange = { targetText = it },
                        label = { Text(if (type == ShortcutSlotType.CONTACT) "Phone Number" else "Intent Action") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (targetText.isNotBlank()) {
                            val updated = card.shortcuts.filterNot { it.slotIndex == slotIdx } +
                                ShortcutItem(slotIdx, type, labelText.ifBlank { targetText }, targetText)
                            card = card.copy(shortcuts = updated.sortedBy { it.slotIndex })
                        }
                        showCustomInputType = null
                    }
                ) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showCustomInputType = null }) { Text("Cancel") } }
        )
    }

    Scaffold(
        topBar = {
            CapsuleSubScreenTopBar(
                title = "Shortcuts",
                onBack = onBack,
                actions = {
                    Box {
                        IconButton(onClick = { showBehaviorMenu = true }) {
                            Icon(Icons.Rounded.TouchApp, contentDescription = "Shortcut Trigger Behavior")
                        }
                        DropdownMenu(expanded = showBehaviorMenu, onDismissRequest = { showBehaviorMenu = false }) {
                            ShortcutTriggerBehavior.entries.forEach { behavior ->
                                DropdownMenuItem(
                                    text = { Text(behavior.label) },
                                    leadingIcon = {
                                        RadioButton(selected = card.triggerBehavior == behavior, onClick = null)
                                    },
                                    onClick = {
                                        card = card.copy(triggerBehavior = behavior)
                                        showBehaviorMenu = false
                                    }
                                )
                            }
                        }
                    }
                    if (!isNew) {
                        IconButton(onClick = { onDelete(card.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Card")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    SectionLabelWithReset("Preview")
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = Color(0xFF0A0C10),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                (0..4).forEach { idx ->
                                    val item = card.shortcuts.firstOrNull { it.slotIndex == idx }
                                    val accent = Color(resolvePalette(card.adaptiveColorId).primaryArgb)
                                    val size = (44f * card.scale).dp
                                    Box(
                                        modifier = Modifier
                                            .size(size)
                                            .clip(card.iconShape.toComposeShape())
                                            .background(
                                                if (item != null && card.iconType == IconTintType.THEMED) accent.copy(alpha = 0.25f)
                                                else Color.White.copy(alpha = 0.14f)
                                            )
                                            .clickable { editingSlotIndex = idx },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (item == null) {
                                            Icon(Icons.Rounded.Add, contentDescription = "Add Shortcut", tint = Color.White, modifier = Modifier.size(20.dp))
                                        } else {
                                            val bmp: Bitmap? = remember(item.targetValue) {
                                                if (item.type == ShortcutSlotType.APPLICATION) {
                                                    runCatching { context.packageManager.getApplicationIcon(item.targetValue).toBitmap(96, 96) }.getOrNull()
                                                } else null
                                            }
                                            if (bmp != null && card.iconType == IconTintType.DEFAULT) {
                                                Image(
                                                    bitmap = bmp.asImageBitmap(),
                                                    contentDescription = item.label,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = when (item.type) {
                                                        ShortcutSlotType.APPLICATION -> Icons.Rounded.Apps
                                                        ShortcutSlotType.BROADCAST_INTENT -> Icons.Rounded.Send
                                                        ShortcutSlotType.CONTACT -> Icons.Rounded.Call
                                                    },
                                                    contentDescription = item.label,
                                                    tint = accent,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Tap Shortcut to Edit (${card.triggerBehavior.label})",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
                item {
                    SectionLabelWithReset("Icon Shape", onReset = { card = card.copy(iconShape = CapsuleShapeType.CIRCLE) })
                    ShapePickerRow(
                        selectedShape = card.iconShape,
                        shapes = CapsuleShapeType.entries.filter { it != CapsuleShapeType.NONE },
                        onSelect = { card = card.copy(iconShape = it) }
                    )
                }
                item {
                    SectionLabelWithReset("Scale", onReset = { card = card.copy(scale = 1.0f) })
                    Slider(
                        value = card.scale,
                        onValueChange = { card = card.copy(scale = it) },
                        valueRange = 0.75f..1.25f
                    )
                }
                item {
                    SectionLabelWithReset("Icon Type")
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        IconTintType.entries.forEachIndexed { idx, type ->
                            SegmentedButton(
                                selected = card.iconType == type,
                                onClick = { card = card.copy(iconType = type) },
                                shape = SegmentedButtonDefaults.itemShape(idx, IconTintType.entries.size)
                            ) {
                                Text(type.label)
                            }
                        }
                    }
                }
                if (card.iconType == IconTintType.THEMED) {
                    item {
                        SectionLabelWithReset("Adaptive Colors")
                        PalettePickerRow(
                            selectedPaletteId = card.adaptiveColorId,
                            onSelect = { card = card.copy(adaptiveColorId = it) }
                        )
                    }
                }
                item {
                    SectionLabelWithReset("Behaviour")
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ToggleSettingCard(
                            title = "Vibration",
                            subtitle = "Haptic pulse when launching a shortcut",
                            checked = card.vibration,
                            onCheckedChange = { card = card.copy(vibration = it) }
                        )
                        ToggleSettingCard(
                            title = "Collapse on Click",
                            subtitle = "Automatically collapse capsule after launching shortcut",
                            checked = card.collapseOnClick,
                            onCheckedChange = { card = card.copy(collapseOnClick = it) }
                        )
                    }
                }
            }

            Button(
                onClick = { onSave(card) },
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp)
                    .testTag("save_shortcuts_card")
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Done")
            }
        }
    }
}

@Composable
private fun SliderCardEditor(
    initialCard: UserCard,
    isNew: Boolean,
    canWriteSettings: Boolean,
    onSave: (UserCard) -> Unit,
    onDelete: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var card by remember(initialCard.id) { mutableStateOf(initialCard) }
    var previewVal by remember { mutableIntStateOf(160) }

    Scaffold(
        topBar = {
            CapsuleSubScreenTopBar(
                title = "Slider",
                onBack = onBack,
                actions = {
                    if (!isNew) {
                        IconButton(onClick = { onDelete(card.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Card")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    SectionLabelWithReset("Preview")
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = Color(0xFF0A0C10),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.padding(16.dp)) {
                            ExpandedSliderCard(
                                card = card,
                                value = previewVal,
                                maxValue = if (card.sliderType == SliderType.VOLUME) 15 else card.maxBrightness,
                                onValueChange = { previewVal = it },
                                onToggleAction = {}
                            )
                        }
                    }
                }
                if (card.sliderType == SliderType.BRIGHTNESS && !canWriteSettings) {
                    item {
                        PermissionWarningCard(
                            title = "Required Permission",
                            description = "To change screen brightness from the capsule, allow Modify System Settings.",
                            onClick = { SystemActionExecutor.openWriteSettingsPermission(context) }
                        )
                    }
                }
                item {
                    SectionLabelWithReset("Slider type")
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        IconOptionCircle(
                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                            selected = card.sliderType == SliderType.VOLUME,
                            contentDescription = "Volume",
                            onClick = {
                                previewVal = 10
                                card = card.copy(sliderType = SliderType.VOLUME, title = "Volume")
                            }
                        )
                        IconOptionCircle(
                            icon = Icons.Rounded.Brightness6,
                            selected = card.sliderType == SliderType.BRIGHTNESS,
                            contentDescription = "Brightness",
                            onClick = {
                                previewVal = 160
                                card = card.copy(sliderType = SliderType.BRIGHTNESS, title = "Brightness")
                            }
                        )
                    }
                }
                if (card.sliderType == SliderType.BRIGHTNESS) {
                    item {
                        SectionLabelWithReset("Calibrate maximum brightness (${card.maxBrightness})", onReset = {
                            card = card.copy(maxBrightness = 255)
                        })
                        Slider(
                            value = card.maxBrightness.toFloat(),
                            onValueChange = { card = card.copy(maxBrightness = it.toInt()) },
                            valueRange = 100f..255f
                        )
                    }
                }
                item {
                    SectionLabelWithReset("Slider style")
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SliderStyle.entries.forEachIndexed { idx, style ->
                            SegmentedButton(
                                selected = card.sliderStyle == style,
                                onClick = { card = card.copy(sliderStyle = style) },
                                shape = SegmentedButtonDefaults.itemShape(idx, SliderStyle.entries.size)
                            ) {
                                Text(style.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
                item {
                    SectionLabelWithReset("Slider colors")
                    PalettePickerRow(
                        selectedPaletteId = card.sliderColorId,
                        onSelect = { card = card.copy(sliderColorId = it) }
                    )
                }
                item {
                    SectionLabelWithReset("Slider track color")
                    PalettePickerRow(
                        selectedPaletteId = card.sliderTrackColorId,
                        onSelect = { card = card.copy(sliderTrackColorId = it) }
                    )
                }
                item {
                    SectionLabelWithReset("Toggle type")
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SliderToggleAction.entries.forEach { action ->
                            val icon = when (action) {
                                SliderToggleAction.NONE -> Icons.Rounded.Close
                                SliderToggleAction.AUTO_BRIGHTNESS -> Icons.Rounded.BrightnessAuto
                                SliderToggleAction.VOLUME_MODE -> Icons.AutoMirrored.Rounded.VolumeUp
                                SliderToggleAction.FLASHLIGHT -> Icons.Rounded.FlashlightOn
                                SliderToggleAction.SCREENSHOT -> Icons.Rounded.Screenshot
                            }
                            IconOptionCircle(
                                icon = icon,
                                selected = card.toggleAction == action,
                                contentDescription = action.label,
                                onClick = { card = card.copy(toggleAction = action) }
                            )
                        }
                    }
                }
                item {
                    SectionLabelWithReset("Toggle colors")
                    PalettePickerRow(
                        selectedPaletteId = card.toggleColorId,
                        onSelect = { card = card.copy(toggleColorId = it) }
                    )
                }
                item {
                    SectionLabelWithReset("Toggle shape")
                    ShapePickerRow(
                        selectedShape = card.toggleShape,
                        shapes = CapsuleShapeType.entries.filter { it != CapsuleShapeType.NONE },
                        onSelect = { card = card.copy(toggleShape = it) }
                    )
                }
                item {
                    SectionLabelWithReset("Behaviour")
                    ToggleSettingCard(
                        title = "Vibration",
                        subtitle = "Haptic pulse when adjusting slider or tapping toggle",
                        checked = card.vibration,
                        onCheckedChange = { card = card.copy(vibration = it) }
                    )
                }
            }

            Button(
                onClick = { onSave(card) },
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp)
                    .testTag("save_slider_card")
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Done")
            }
        }
    }
}

@Composable
private fun BarcodeCardEditor(
    initialCard: UserCard,
    isNew: Boolean,
    onSave: (UserCard) -> Unit,
    onDelete: (String) -> Unit,
    onBack: () -> Unit
) {
    var card by remember(initialCard.id) { mutableStateOf(initialCard) }

    Scaffold(
        topBar = {
            CapsuleSubScreenTopBar(
                title = "Barcode",
                onBack = onBack,
                actions = {
                    if (!isNew) {
                        IconButton(onClick = { onDelete(card.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Card")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    SectionLabelWithReset("Preview")
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = Color(0xFF0A0C10),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.padding(16.dp)) {
                            ExpandedBarcodeCard(card = card)
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = card.barcodeLabel,
                        onValueChange = { card = card.copy(barcodeLabel = it, title = it.ifBlank { "Barcode" }) },
                        label = { Text("Card Name (e.g. Lidl, Gym Pass)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = card.barcodeData,
                        onValueChange = { card = card.copy(barcodeData = it) },
                        label = { Text("Barcode Number or QR Text") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    SectionLabelWithReset("Format")
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        BarcodeFormatType.entries.forEachIndexed { idx, fmt ->
                            SegmentedButton(
                                selected = card.barcodeFormat == fmt,
                                onClick = { card = card.copy(barcodeFormat = fmt) },
                                shape = SegmentedButtonDefaults.itemShape(idx, BarcodeFormatType.entries.size)
                            ) {
                                Text(fmt.label)
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { onSave(card) },
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp)
                    .testTag("save_barcode_card")
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Done")
            }
        }
    }
}

fun createDefaultCard(type: UserCardType): UserCard {
    val id = UUID.randomUUID().toString()
    return when (type) {
        UserCardType.SHORTCUTS -> UserCard(id = id, type = type, title = "Shortcuts")
        UserCardType.SLIDER -> UserCard(id = id, type = type, title = "Brightness", sliderType = SliderType.BRIGHTNESS)
        UserCardType.BARCODE -> UserCard(id = id, type = type, title = "Lidl", barcodeLabel = "Lidl", barcodeData = "2948105739201")
    }
}
