package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CapsuleShapeType
import com.example.model.CardBackgroundStyle
import com.example.model.ChargingIndicatorConfig
import com.example.model.CollapsedRightIcon
import com.example.model.CoverRingType
import com.example.model.IconTintType
import com.example.model.MediaAppDisplay
import com.example.model.PlayerControlConfig
import com.example.model.ProgressIndicatorConfig
import com.example.service.LiveBatteryState
import com.example.service.LiveMediaState
import com.example.service.LiveProgressState
import com.example.service.SystemActionExecutor
import com.example.ui.components.CapsuleSubScreenTopBar
import com.example.ui.components.ExpandedChargingCard
import com.example.ui.components.ExpandedPlayerCard
import com.example.ui.components.ExpandedProgressCard
import com.example.ui.components.PalettePickerRow
import com.example.ui.components.PermissionWarningCard
import com.example.ui.components.SectionLabelWithReset
import com.example.ui.components.ShapePickerRow
import com.example.ui.components.resolvePalette
import com.example.ui.components.toComposeShape
import com.example.viewmodel.InstalledAppInfo

@Composable
fun PlayerControlScreen(
    config: PlayerControlConfig,
    liveMedia: LiveMediaState,
    notificationAccessGranted: Boolean,
    installedApps: List<InstalledAppInfo>,
    onUpdate: ((PlayerControlConfig) -> PlayerControlConfig) -> Unit,
    onDemoMedia: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var previewDay by remember { mutableStateOf(true) }
    var editorModeTab by remember { mutableIntStateOf(0) } // 0 = Expanded, 1 = Collapsed, 2 = Behavior/Apps
    var showAppPicker by remember { mutableStateOf(false) }

    val previewMedia = remember(liveMedia) {
        if (liveMedia.isActive) liveMedia
        else LiveMediaState(
            isActive = true,
            isPlaying = true,
            title = "Song name",
            artist = "Album",
            appName = "Spotify",
            positionMs = 359_000L,
            durationMs = 849_000L,
            coverAccentArgb = null
        )
    }

    if (showAppPicker) {
        AppFilterDialog(
            title = "Media Applications",
            subtitle = "Leave empty to allow all media apps, or select specific apps.",
            installedApps = installedApps,
            selectedPackages = config.allowedMediaPackages,
            onTogglePackage = { pkg ->
                onUpdate {
                    val next = if (it.allowedMediaPackages.contains(pkg)) {
                        it.allowedMediaPackages - pkg
                    } else {
                        it.allowedMediaPackages + pkg
                    }
                    it.copy(allowedMediaPackages = next)
                }
            },
            onDismiss = { showAppPicker = false }
        )
    }

    Scaffold(
        topBar = {
            CapsuleSubScreenTopBar(
                title = "Player Control",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { previewDay = !previewDay }) {
                        Icon(
                            imageVector = if (previewDay) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Toggle Preview Day/Night"
                        )
                    }
                    IconButton(onClick = { onUpdate { it.copy(enabled = !it.enabled) } }) {
                        Icon(
                            imageVector = Icons.Rounded.PowerSettingsNew,
                            contentDescription = "Enable Player Control",
                            tint = if (config.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    SectionLabelWithReset(title = if (previewDay) "Preview Day" else "Preview Night")
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = if (previewDay) Color(0xFF0A0C10) else Color(0xFF000000),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (previewDay) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.16f),
                                RoundedCornerShape(28.dp)
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedContent(
                                targetState = editorModeTab == 1,
                                contentAlignment = Alignment.Center,
                                transitionSpec = {
                                    val enter = fadeIn(tween(200, delayMillis = 40, easing = FastOutSlowInEasing)) +
                                        scaleIn(initialScale = 0.92f, animationSpec = spring(0.86f, 460f))
                                    val exit = fadeOut(tween(130, easing = FastOutLinearInEasing)) +
                                        scaleOut(targetScale = 0.92f, animationSpec = tween(140))
                                    (enter togetherWith exit).using(
                                        SizeTransform(clip = true) { _, _ ->
                                            spring(
                                                dampingRatio = 0.86f,
                                                stiffness = 460f,
                                                visibilityThreshold = IntSize.VisibilityThreshold
                                            )
                                        }
                                    )
                                },
                                label = "player_preview_mode"
                            ) { collapsedPreview ->
                                if (collapsedPreview) {
                                    val leftPalette = resolvePalette(config.collapsedColorLeftId)
                                    val rightPalette = resolvePalette(config.collapsedColorRightId)
                                    Row(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(Color(0xFF14161B))
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(42.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(config.collapsedAlbumShape.toComposeShape())
                                                .background(Color(leftPalette.primaryArgb).copy(alpha = 0.25f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Rounded.MusicNote,
                                                contentDescription = null,
                                                tint = Color(leftPalette.primaryArgb),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(config.collapsedPlayerIconShape.toComposeShape())
                                                .background(Color(rightPalette.primaryArgb).copy(alpha = 0.25f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (config.collapsedRightIcon == CollapsedRightIcon.WAVEFORM) Icons.Rounded.GraphicEq else Icons.Rounded.MusicNote,
                                                contentDescription = null,
                                                tint = Color(rightPalette.primaryArgb),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                } else {
                                    ExpandedPlayerCard(
                                        media = previewMedia,
                                        config = config,
                                        onPlayPause = onDemoMedia,
                                        onPrev = {},
                                        onNext = {},
                                        onSeek = {},
                                        onOpenApp = {}
                                    )
                                }
                            }
                        }
                    }
                }

                if (!notificationAccessGranted) {
                    item {
                        PermissionWarningCard(
                            title = "Required Permission",
                            description = "To control media sessions and show your notifications, grant Notification Access.",
                            onClick = { SystemActionExecutor.openNotificationListenerSettings(context) }
                        )
                    }
                }

                when (editorModeTab) {
                    0 -> {
                        item {
                            SectionLabelWithReset("Album cover", onReset = {
                                onUpdate { it.copy(albumCoverShape = CapsuleShapeType.SCALLOPED_12) }
                            })
                            ShapePickerRow(
                                selectedShape = config.albumCoverShape,
                                onSelect = { shape -> onUpdate { it.copy(albumCoverShape = shape) } }
                            )
                        }
                        item {
                            SectionLabelWithReset("Buttons type", onReset = {
                                onUpdate { it.copy(buttonsShape = CapsuleShapeType.CIRCLE) }
                            })
                            ShapePickerRow(
                                selectedShape = config.buttonsShape,
                                shapes = CapsuleShapeType.entries.filter { it != CapsuleShapeType.NONE },
                                onSelect = { shape -> onUpdate { it.copy(buttonsShape = shape) } }
                            )
                        }
                        item {
                            SectionLabelWithReset("Cover type")
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                IconOptionCircle(
                                    icon = Icons.Rounded.RadioButtonUnchecked,
                                    selected = config.coverRingType == CoverRingType.CLEAN,
                                    contentDescription = "Clean Cover",
                                    onClick = { onUpdate { it.copy(coverRingType = CoverRingType.CLEAN) } }
                                )
                                IconOptionCircle(
                                    icon = Icons.Rounded.RadioButtonChecked,
                                    selected = config.coverRingType == CoverRingType.VINYL,
                                    contentDescription = "Vinyl Ring",
                                    onClick = { onUpdate { it.copy(coverRingType = CoverRingType.VINYL) } }
                                )
                            }
                        }
                        item {
                            SectionLabelWithReset("Show media app")
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                IconOptionCircle(
                                    icon = Icons.Rounded.Close,
                                    selected = config.showMediaApp == MediaAppDisplay.NONE,
                                    contentDescription = "Hide Media App",
                                    onClick = { onUpdate { it.copy(showMediaApp = MediaAppDisplay.NONE) } }
                                )
                                IconOptionCircle(
                                    icon = Icons.Rounded.MusicNote,
                                    selected = config.showMediaApp == MediaAppDisplay.ICON,
                                    contentDescription = "Media App Icon",
                                    onClick = { onUpdate { it.copy(showMediaApp = MediaAppDisplay.ICON) } }
                                )
                                IconOptionCircle(
                                    icon = Icons.Rounded.TextFields,
                                    selected = config.showMediaApp == MediaAppDisplay.TEXT,
                                    contentDescription = "Media App Name",
                                    onClick = { onUpdate { it.copy(showMediaApp = MediaAppDisplay.TEXT) } }
                                )
                            }
                        }
                        item {
                            SectionLabelWithReset("Card background", onReset = {
                                onUpdate { it.copy(cardBackgroundStyle = CardBackgroundStyle.SOLID) }
                            })
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                CardBackgroundStyle.entries.forEach { bgStyle ->
                                    val icon = when (bgStyle) {
                                        CardBackgroundStyle.SOLID -> Icons.Rounded.Close
                                        CardBackgroundStyle.RADIAL_RING -> Icons.Rounded.RadioButtonChecked
                                        CardBackgroundStyle.DUAL_TONE -> Icons.Rounded.ViewAgenda
                                        CardBackgroundStyle.MESH_BLUR -> Icons.Rounded.Waves
                                    }
                                    IconOptionCircle(
                                        icon = icon,
                                        selected = config.cardBackgroundStyle == bgStyle,
                                        contentDescription = bgStyle.label,
                                        onClick = { onUpdate { it.copy(cardBackgroundStyle = bgStyle) } }
                                    )
                                }
                            }
                        }
                        item {
                            SectionLabelWithReset("Default colors")
                            PalettePickerRow(
                                selectedPaletteId = config.paletteId,
                                onSelect = { id -> onUpdate { it.copy(paletteId = id) } }
                            )
                        }
                        item {
                            SectionLabelWithReset("Additional color option")
                            ToggleSettingCard(
                                title = "Use cover colors",
                                subtitle = "Adapt player accent dynamically from album art",
                                checked = config.useCoverColors,
                                onCheckedChange = { v -> onUpdate { it.copy(useCoverColors = v) } }
                            )
                        }
                        item {
                            SectionLabelWithReset("Behaviour")
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                ToggleSettingCard(
                                    title = "Vibration",
                                    subtitle = "Haptic feedback on playback button taps",
                                    checked = config.vibration,
                                    onCheckedChange = { v -> onUpdate { it.copy(vibration = v) } }
                                )
                                ToggleSettingCard(
                                    title = "Show slider",
                                    subtitle = "You can also show or hide the slider by long-pressing the song title or album art",
                                    checked = config.showSlider,
                                    onCheckedChange = { v -> onUpdate { it.copy(showSlider = v) } }
                                )
                            }
                        }
                    }

                    1 -> {
                        item {
                            ToggleSettingCard(
                                title = "Use custom settings",
                                subtitle = "Override collapsed pill styling independently from the expanded card",
                                checked = config.useCollapsedCustomSettings,
                                onCheckedChange = { v -> onUpdate { it.copy(useCollapsedCustomSettings = v) } }
                            )
                        }
                        item {
                            SectionLabelWithReset("Album Cover type")
                            ShapePickerRow(
                                selectedShape = config.collapsedAlbumShape,
                                shapes = CapsuleShapeType.entries.filter { it != CapsuleShapeType.NONE },
                                onSelect = { shape -> onUpdate { it.copy(collapsedAlbumShape = shape) } }
                            )
                        }
                        item {
                            SectionLabelWithReset("Icon Right")
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                IconOptionCircle(
                                    icon = Icons.Rounded.MusicNote,
                                    selected = config.collapsedRightIcon == CollapsedRightIcon.MUSIC_NOTE,
                                    contentDescription = "Music Note",
                                    onClick = { onUpdate { it.copy(collapsedRightIcon = CollapsedRightIcon.MUSIC_NOTE) } }
                                )
                                IconOptionCircle(
                                    icon = Icons.Rounded.GraphicEq,
                                    selected = config.collapsedRightIcon == CollapsedRightIcon.WAVEFORM,
                                    contentDescription = "Waveform",
                                    onClick = { onUpdate { it.copy(collapsedRightIcon = CollapsedRightIcon.WAVEFORM) } }
                                )
                            }
                        }
                        item {
                            SectionLabelWithReset("Player Icon type")
                            ShapePickerRow(
                                selectedShape = config.collapsedPlayerIconShape,
                                shapes = CapsuleShapeType.entries.filter { it != CapsuleShapeType.NONE },
                                onSelect = { shape -> onUpdate { it.copy(collapsedPlayerIconShape = shape) } }
                            )
                        }
                        item {
                            SectionLabelWithReset("Default Color Left")
                            PalettePickerRow(
                                selectedPaletteId = config.collapsedColorLeftId,
                                onSelect = { id -> onUpdate { it.copy(collapsedColorLeftId = id) } }
                            )
                        }
                        item {
                            SectionLabelWithReset("Default Color Right")
                            PalettePickerRow(
                                selectedPaletteId = config.collapsedColorRightId,
                                onSelect = { id -> onUpdate { it.copy(collapsedColorRightId = id) } }
                            )
                        }
                    }

                    else -> {
                        item {
                            SectionLabelWithReset("Behaviour")
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable { showAppPicker = true }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Set up media applications",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = if (config.allowedMediaPackages.isEmpty()) "All media apps enabled"
                                            else "${config.allowedMediaPackages.size} apps selected",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
                                }
                            }
                        }
                    }
                }
            }

            // Floating editor mode dock + Save button (exact Video 3 layout)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 14.dp, start = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 6.dp,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        DockIconButton(Icons.Rounded.ViewAgenda, editorModeTab == 0, "Expanded Style") { editorModeTab = 0 }
                        DockIconButton(Icons.Rounded.ViewCarousel, editorModeTab == 1, "Collapsed Pill") { editorModeTab = 1 }
                        DockIconButton(Icons.Rounded.MoreVert, editorModeTab == 2, "Media Apps") { editorModeTab = 2 }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBack)
                        .testTag("save_player_control_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Save",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProgressIndicationScreen(
    config: ProgressIndicatorConfig,
    installedApps: List<InstalledAppInfo>,
    onUpdate: ((ProgressIndicatorConfig) -> ProgressIndicatorConfig) -> Unit,
    onDemoProgress: () -> Unit,
    onBack: () -> Unit
) {
    var previewDay by remember { mutableStateOf(true) }
    var showAppPicker by remember { mutableStateOf(false) }

    if (showAppPicker) {
        AppFilterDialog(
            title = "Progress Applications",
            subtitle = "Choose which apps show live progress inside the capsule.",
            installedApps = installedApps,
            selectedPackages = config.allowedPackages,
            onTogglePackage = { pkg ->
                onUpdate {
                    val next = if (it.allowedPackages.contains(pkg)) it.allowedPackages - pkg else it.allowedPackages + pkg
                    it.copy(allowedPackages = next)
                }
            },
            onDismiss = { showAppPicker = false }
        )
    }

    Scaffold(
        topBar = {
            CapsuleSubScreenTopBar(
                title = "Progress Indication",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { previewDay = !previewDay }) {
                        Icon(
                            imageVector = if (previewDay) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Toggle Preview Day/Night"
                        )
                    }
                    IconButton(onClick = { onUpdate { it.copy(enabled = !it.enabled) } }) {
                        Icon(
                            imageVector = Icons.Rounded.PowerSettingsNew,
                            contentDescription = "Toggle Progress",
                            tint = if (config.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    SectionLabelWithReset(if (previewDay) "Preview Day" else "Preview Night")
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = if (previewDay) Color(0xFF0E1117) else Color(0xFF000000),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onDemoProgress)
                    ) {
                        Box(modifier = Modifier.padding(16.dp)) {
                            ExpandedProgressCard(
                                progress = LiveProgressState(
                                    isActive = true,
                                    appName = "Application",
                                    title = "Info • Info",
                                    progress = 52,
                                    maxProgress = 100
                                ),
                                config = config
                            )
                        }
                    }
                }
                item {
                    SectionLabelWithReset("Icon Shape", onReset = {
                        onUpdate { it.copy(iconShape = CapsuleShapeType.ROUNDED_SQUARE) }
                    })
                    ShapePickerRow(
                        selectedShape = config.iconShape,
                        shapes = CapsuleShapeType.entries.filter { it != CapsuleShapeType.NONE },
                        onSelect = { shape -> onUpdate { it.copy(iconShape = shape) } }
                    )
                }
                item {
                    SectionLabelWithReset("Icon Type")
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        IconTintType.entries.forEachIndexed { idx, type ->
                            SegmentedButton(
                                selected = config.iconType == type,
                                onClick = { onUpdate { it.copy(iconType = type) } },
                                shape = SegmentedButtonDefaults.itemShape(idx, IconTintType.entries.size)
                            ) {
                                Text(type.label)
                            }
                        }
                    }
                }
                item {
                    SectionLabelWithReset("Adaptive Colors")
                    PalettePickerRow(
                        selectedPaletteId = config.adaptiveColorId,
                        onSelect = { id -> onUpdate { it.copy(adaptiveColorId = id) } }
                    )
                }
                item {
                    SectionLabelWithReset("Progress color")
                    PalettePickerRow(
                        selectedPaletteId = config.progressColorId,
                        onSelect = { id -> onUpdate { it.copy(progressColorId = id) } }
                    )
                }
                item {
                    SectionLabelWithReset("Track color")
                    PalettePickerRow(
                        selectedPaletteId = config.trackColorId,
                        onSelect = { id -> onUpdate { it.copy(trackColorId = id) } }
                    )
                }
                item {
                    SectionLabelWithReset("Behaviour")
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ToggleSettingCard(
                            title = "Vibration",
                            subtitle = "Haptic pulse when progress notifications update",
                            checked = config.vibration,
                            onCheckedChange = { v -> onUpdate { it.copy(vibration = v) } }
                        )
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .clickable { showAppPicker = true }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Set up progress applications", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text("${config.allowedPackages.size} apps tracked", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
                            }
                        }
                    }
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

@Composable
fun ChargingIndicatorScreen(
    config: ChargingIndicatorConfig,
    liveBattery: LiveBatteryState,
    onUpdate: ((ChargingIndicatorConfig) -> ChargingIndicatorConfig) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            CapsuleSubScreenTopBar(
                title = "Charging Indicator",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { onUpdate { it.copy(enabled = !it.enabled) } }) {
                        Icon(
                            imageVector = Icons.Rounded.PowerSettingsNew,
                            contentDescription = "Toggle Charging Indicator",
                            tint = if (config.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    SectionLabelWithReset("Preview Day")
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = Color(0xFF0E1117),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.padding(16.dp)) {
                            ExpandedChargingCard(
                                battery = liveBattery.copy(isCharging = true, isFastCharging = true),
                                config = config,
                                onClick = {}
                            )
                        }
                    }
                }
                item {
                    SectionLabelWithReset("Adaptive Colors")
                    PalettePickerRow(
                        selectedPaletteId = config.adaptiveColorId,
                        onSelect = { id -> onUpdate { it.copy(adaptiveColorId = id) } }
                    )
                }
                item {
                    SectionLabelWithReset("Progress color")
                    PalettePickerRow(
                        selectedPaletteId = config.progressColorId,
                        onSelect = { id -> onUpdate { it.copy(progressColorId = id) } }
                    )
                }
                item {
                    SectionLabelWithReset("Track color")
                    PalettePickerRow(
                        selectedPaletteId = config.trackColorId,
                        onSelect = { id -> onUpdate { it.copy(trackColorId = id) } }
                    )
                }
                item {
                    SectionLabelWithReset("Icon Left")
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        listOf(Icons.Rounded.Bolt, Icons.Rounded.FlashOn, Icons.Rounded.Speed).forEachIndexed { idx, icon ->
                            IconOptionCircle(
                                icon = icon,
                                selected = config.leftIconIndex == idx,
                                contentDescription = "Left Icon $idx",
                                onClick = { onUpdate { it.copy(leftIconIndex = idx) } }
                            )
                        }
                    }
                }
                item {
                    SectionLabelWithReset("Icon Right")
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        listOf(Icons.Rounded.BatteryChargingFull, Icons.Rounded.BatteryFull).forEachIndexed { idx, icon ->
                            IconOptionCircle(
                                icon = icon,
                                selected = config.rightIconIndex == idx,
                                contentDescription = "Right Icon $idx",
                                onClick = { onUpdate { it.copy(rightIconIndex = idx) } }
                            )
                        }
                    }
                }
                item {
                    SectionLabelWithReset("Behaviour")
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ToggleSettingCard(
                            title = "Vibration",
                            subtitle = "Vibrate when charger is plugged in",
                            checked = config.vibration,
                            onCheckedChange = { v -> onUpdate { it.copy(vibration = v) } }
                        )
                        ToggleSettingCard(
                            title = "Use °F",
                            subtitle = "Display battery temperature in Fahrenheit",
                            checked = config.useFahrenheit,
                            onCheckedChange = { v -> onUpdate { it.copy(useFahrenheit = v) } }
                        )
                    }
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

@Composable
fun IconOptionCircle(
    icon: ImageVector,
    selected: Boolean,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainerHigh
            )
            .border(
                width = if (selected) 2.dp else 0.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun ToggleSettingCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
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
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun DockIconButton(
    icon: ImageVector,
    selected: Boolean,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AppFilterDialog(
    title: String,
    subtitle: String,
    installedApps: List<InstalledAppInfo>,
    selectedPackages: List<String>,
    onTogglePackage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(modifier = Modifier.height(340.dp)) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(installedApps, key = { it.packageName }) { app ->
                        val checked = selectedPackages.contains(app.packageName)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onTogglePackage(app.packageName) }
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = checked, onCheckedChange = { onTogglePackage(app.packageName) })
                            Column(modifier = Modifier.padding(start = 8.dp)) {
                                Text(app.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text(app.packageName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Done") }
        }
    )
}
