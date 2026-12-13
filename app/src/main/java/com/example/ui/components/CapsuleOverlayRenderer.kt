package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.model.CapsuleSettings
import com.example.model.CapsuleShapeType
import com.example.model.CardBackgroundStyle
import com.example.model.CollapsedRightIcon
import com.example.model.ColorPalettePreset
import com.example.model.CoverRingType
import com.example.model.DefaultCapsulePalettes
import com.example.model.IconTintType
import com.example.model.MediaAppDisplay
import com.example.model.PlayerControlConfig
import com.example.model.ProgressIndicatorConfig
import com.example.model.ShortcutItem
import com.example.model.ShortcutSlotType
import com.example.model.SliderStyle
import com.example.model.SliderToggleAction
import com.example.model.SliderType
import com.example.model.UserCard
import com.example.model.UserCardType
import com.example.service.ActiveCapsulePage
import com.example.service.CapsuleActiveSlot
import com.example.service.CapsuleRuntimeBus
import com.example.service.LiveBatteryState
import com.example.service.LiveMediaState
import com.example.service.LiveProgressState
import com.example.service.LiveTimerState
import com.example.model.MiniCapsuleDirection
import com.example.service.MiniEventBanner
import com.example.service.SystemActionExecutor
import kotlin.math.PI
import kotlin.math.sin

fun resolvePalette(id: String): ColorPalettePreset {
    return DefaultCapsulePalettes.firstOrNull { it.id == id } ?: DefaultCapsulePalettes.first()
}

fun buildActiveCapsulePages(
    settings: CapsuleSettings,
    media: LiveMediaState,
    battery: LiveBatteryState,
    progress: LiveProgressState,
    flashlightOn: Boolean,
    timer: LiveTimerState
): List<ActiveCapsulePage> {
    val pages = mutableListOf<ActiveCapsulePage>()
    if (settings.dynamicCards.playerControl.enabled && media.isActive) {
        val allowed = settings.dynamicCards.playerControl.allowedMediaPackages
        if (allowed.isEmpty() || allowed.contains(media.packageName)) {
            pages += ActiveCapsulePage(CapsuleActiveSlot.MEDIA)
        }
    }
    if (settings.dynamicCards.progressIndicator.enabled && progress.isActive) {
        val allowed = settings.dynamicCards.progressIndicator.allowedPackages
        if (allowed.isEmpty() || allowed.contains(progress.packageName)) {
            pages += ActiveCapsulePage(CapsuleActiveSlot.PROGRESS)
        }
    }
    if (settings.dynamicCards.flashlightControlEnabled && flashlightOn) {
        pages += ActiveCapsulePage(CapsuleActiveSlot.FLASHLIGHT)
    }
    if (settings.dynamicCards.timerStopwatchEnabled && timer.isActive) {
        pages += ActiveCapsulePage(CapsuleActiveSlot.TIMER)
    }
    if (settings.dynamicCards.chargingIndicator.enabled && battery.isCharging) {
        pages += ActiveCapsulePage(CapsuleActiveSlot.CHARGING)
    }
    settings.cards.forEach { card ->
        pages += ActiveCapsulePage(CapsuleActiveSlot.USER_CARD, userCard = card)
    }
    return pages
}

private enum class CapsuleStage {
    IDLE,
    MINI_EVENT,
    COLLAPSED,
    EXPANDED
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MaterialCapsuleOverlayView(
    settings: CapsuleSettings,
    media: LiveMediaState,
    battery: LiveBatteryState,
    progress: LiveProgressState,
    timer: LiveTimerState,
    flashlightOn: Boolean,
    flashlightLevel: Int,
    flashlightMaxLevel: Int,
    volumeLevel: Int,
    volumeMax: Int,
    brightnessLevel: Int,
    miniEvent: MiniEventBanner?,
    isExpanded: Boolean,
    activePageIndex: Int,
    onToggleExpand: () -> Unit,
    onCollapse: () -> Unit,
    onPageChange: (Int) -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pages = remember(settings, media, battery, progress, flashlightOn, timer) {
        buildActiveCapsulePages(settings, media, battery, progress, flashlightOn, timer)
    }
    val safeIndex = if (pages.isEmpty()) 0 else activePageIndex.coerceIn(0, pages.lastIndex)
    val currentPage = pages.getOrNull(safeIndex)
    var lastRenderedPage by remember { mutableStateOf(currentPage) }
    if (currentPage != null) {
        lastRenderedPage = currentPage
    }
    var lastMiniEvent by remember { mutableStateOf(miniEvent) }
    if (miniEvent != null) {
        lastMiniEvent = miniEvent
    }
    val capsuleBg = Color(settings.geometry.backgroundArgb)
    val expandedCornerRadius = settings.geometry.screenCornerRadiusDp.coerceIn(16f, 44f).dp
    val pillCornerRadius = ((settings.geometry.heightDp.coerceAtLeast(34f) / 2f) + 4f).dp

    val stage = when {
        miniEvent != null -> CapsuleStage.MINI_EVENT
        isExpanded && currentPage != null -> CapsuleStage.EXPANDED
        currentPage != null -> CapsuleStage.COLLAPSED
        else -> CapsuleStage.IDLE
    }

    val anchorAlignment = when (settings.geometry.direction) {
        MiniCapsuleDirection.CENTER -> Alignment.TopCenter
        MiniCapsuleDirection.LEFT -> Alignment.TopStart
        MiniCapsuleDirection.RIGHT -> Alignment.TopEnd
    }
    val scaleOrigin = when (settings.geometry.direction) {
        MiniCapsuleDirection.CENTER -> TransformOrigin(0.5f, 0f)
        MiniCapsuleDirection.LEFT -> TransformOrigin(0f, 0f)
        MiniCapsuleDirection.RIGHT -> TransformOrigin(1f, 0f)
    }

    val stageTransition = updateTransition(targetState = stage, label = "capsule_stage")
    val animatedCorner by stageTransition.animateDp(
        transitionSpec = {
            spring(
                dampingRatio = 0.86f,
                stiffness = 460f,
                visibilityThreshold = Dp.VisibilityThreshold
            )
        },
        label = "capsule_corner"
    ) { targetStage ->
        if (targetStage == CapsuleStage.EXPANDED) expandedCornerRadius else pillCornerRadius
    }

    var dragAccumulated by remember { mutableFloatStateOf(0f) }
    var swipeDirection by remember { mutableIntStateOf(1) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(animatedCorner))
            .background(capsuleBg)
            .border(
                width = 0.75.dp,
                color = Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(animatedCorner)
            )
            .pointerInput(pages.size, safeIndex, isExpanded) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccumulated = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        dragAccumulated += dragAmount
                    },
                    onDragEnd = {
                        if (pages.size > 1) {
                            if (dragAccumulated < -48f) {
                                swipeDirection = 1
                                onPageChange((safeIndex + 1) % pages.size)
                            } else if (dragAccumulated > 48f) {
                                swipeDirection = -1
                                onPageChange((safeIndex - 1 + pages.size) % pages.size)
                            }
                        }
                        dragAccumulated = 0f
                    }
                )
            }
            .combinedClickable(
                onClick = {
                    SystemActionExecutor.vibrateLight(context, true)
                    if (miniEvent != null) {
                        CapsuleRuntimeBus.dismissMiniEvent()
                    } else if (currentPage != null) {
                        onToggleExpand()
                    }
                },
                onLongClick = {
                    SystemActionExecutor.vibrateLight(context, true)
                    onLongPress()
                }
            ),
        contentAlignment = anchorAlignment
    ) {
        stageTransition.AnimatedContent(
            contentAlignment = anchorAlignment,
            transitionSpec = {
                val enter = fadeIn(
                    animationSpec = tween(
                        durationMillis = 200,
                        delayMillis = 45,
                        easing = FastOutSlowInEasing
                    )
                ) + scaleIn(
                    initialScale = 0.90f,
                    transformOrigin = scaleOrigin,
                    animationSpec = spring(
                        dampingRatio = 0.86f,
                        stiffness = 460f
                    )
                )
                val exit = fadeOut(
                    animationSpec = tween(
                        durationMillis = 120,
                        easing = FastOutLinearInEasing
                    )
                ) + scaleOut(
                    targetScale = 0.92f,
                    transformOrigin = scaleOrigin,
                    animationSpec = tween(
                        durationMillis = 140,
                        easing = FastOutLinearInEasing
                    )
                )
                (enter togetherWith exit).using(
                    SizeTransform(clip = true) { _, _ ->
                        spring(
                            dampingRatio = 0.86f,
                            stiffness = 460f,
                            visibilityThreshold = IntSize.VisibilityThreshold
                        )
                    }
                )
            }
        ) { targetStage ->
            when (targetStage) {
                CapsuleStage.MINI_EVENT -> {
                    val activeMini = miniEvent ?: lastMiniEvent
                    if (activeMini != null) {
                        MiniEventCapsulePill(
                            banner = activeMini,
                            minWidth = settings.geometry.widthDp.dp.coerceAtLeast(160.dp),
                            minHeight = settings.geometry.heightDp.dp.coerceAtLeast(34.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .width(settings.geometry.widthDp.dp)
                                .height(settings.geometry.heightDp.dp)
                        )
                    }
                }

                CapsuleStage.EXPANDED -> {
                    val activePage = currentPage ?: lastRenderedPage
                    if (activePage != null) {
                        Column(
                            modifier = Modifier
                                .width(344.dp)
                                .padding(12.dp)
                        ) {
                            if (pages.size > 1) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    pages.forEachIndexed { idx, _ ->
                                        val selected = idx == safeIndex
                                        val dotWidth by animateDpAsState(
                                            targetValue = if (selected) 18.dp else 6.dp,
                                            animationSpec = spring(dampingRatio = 0.85f, stiffness = 500f),
                                            label = "dot_width_$idx"
                                        )
                                        val dotColor by animateColorAsState(
                                            targetValue = if (selected) Color.White else Color.White.copy(alpha = 0.3f),
                                            animationSpec = tween(200),
                                            label = "dot_color_$idx"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .padding(horizontal = 3.dp)
                                                .height(4.dp)
                                                .width(dotWidth)
                                                .clip(CircleShape)
                                                .background(dotColor)
                                                .clickable {
                                                    swipeDirection = if (idx >= safeIndex) 1 else -1
                                                    onPageChange(idx)
                                                }
                                        )
                                    }
                                }
                            }

                            AnimatedContent(
                                targetState = activePage,
                                contentAlignment = Alignment.TopCenter,
                                transitionSpec = {
                                    val dir = swipeDirection
                                    val enter = slideInHorizontally(
                                        animationSpec = spring(dampingRatio = 0.86f, stiffness = 480f)
                                    ) { fullWidth -> (fullWidth * 0.32f * dir).toInt() } +
                                        fadeIn(tween(190, delayMillis = 30, easing = FastOutSlowInEasing))
                                    val exit = slideOutHorizontally(
                                        animationSpec = tween(160, easing = FastOutLinearInEasing)
                                    ) { fullWidth -> (-fullWidth * 0.32f * dir).toInt() } +
                                        fadeOut(tween(120, easing = FastOutLinearInEasing))
                                    (enter togetherWith exit).using(
                                        SizeTransform(clip = true) { _, _ ->
                                            spring(
                                                dampingRatio = 0.86f,
                                                stiffness = 480f,
                                                visibilityThreshold = IntSize.VisibilityThreshold
                                            )
                                        }
                                    )
                                },
                                label = "expanded_capsule_page"
                            ) { page ->
                                when (page.slot) {
                                    CapsuleActiveSlot.MEDIA -> {
                                        ExpandedPlayerCard(
                                            media = media,
                                            config = settings.dynamicCards.playerControl,
                                            onPlayPause = {
                                                SystemActionExecutor.vibrateLight(context, settings.dynamicCards.playerControl.vibration)
                                                CapsuleRuntimeBus.mediaTransportCallback?.playPause()
                                                    ?: CapsuleRuntimeBus.updateMediaState(media.copy(isPlaying = !media.isPlaying))
                                            },
                                            onPrev = {
                                                SystemActionExecutor.vibrateLight(context, settings.dynamicCards.playerControl.vibration)
                                                CapsuleRuntimeBus.mediaTransportCallback?.skipPrevious()
                                            },
                                            onNext = {
                                                SystemActionExecutor.vibrateLight(context, settings.dynamicCards.playerControl.vibration)
                                                CapsuleRuntimeBus.mediaTransportCallback?.skipNext()
                                            },
                                            onSeek = { pos ->
                                                CapsuleRuntimeBus.mediaTransportCallback?.seekTo(pos)
                                                CapsuleRuntimeBus.updateMediaState(media.copy(positionMs = pos))
                                            },
                                            onOpenApp = {
                                                CapsuleRuntimeBus.mediaTransportCallback?.openCurrentMediaApp()
                                                onCollapse()
                                            }
                                        )
                                    }

                                    CapsuleActiveSlot.CHARGING -> {
                                        ExpandedChargingCard(
                                            battery = battery,
                                            config = settings.dynamicCards.chargingIndicator,
                                            onClick = {
                                                SystemActionExecutor.executeLongPressAction(
                                                    context,
                                                    com.example.model.LongPressAction.BATTERY_SETTINGS
                                                )
                                                onCollapse()
                                            }
                                        )
                                    }

                                    CapsuleActiveSlot.PROGRESS -> {
                                        ExpandedProgressCard(
                                            progress = progress,
                                            config = settings.dynamicCards.progressIndicator
                                        )
                                    }

                                    CapsuleActiveSlot.FLASHLIGHT -> {
                                        ExpandedFlashlightCard(
                                            isOn = flashlightOn,
                                            level = flashlightLevel,
                                            maxLevel = flashlightMaxLevel,
                                            onLevelChange = { SystemActionExecutor.setFlashlightLevel(context, it) },
                                            onToggle = { SystemActionExecutor.toggleFlashlight(context) }
                                        )
                                    }

                                    CapsuleActiveSlot.TIMER -> {
                                        ExpandedTimerCard(timer = timer)
                                    }

                                    CapsuleActiveSlot.USER_CARD -> {
                                        val card = page.userCard
                                        if (card != null) {
                                            when (card.type) {
                                                UserCardType.SHORTCUTS -> ExpandedShortcutsCard(
                                                    card = card,
                                                    onShortcutClick = { item ->
                                                        SystemActionExecutor.vibrateLight(context, card.vibration)
                                                        SystemActionExecutor.executeShortcut(context, item)
                                                        if (card.collapseOnClick) onCollapse()
                                                    }
                                                )

                                                UserCardType.SLIDER -> ExpandedSliderCard(
                                                    card = card,
                                                    value = if (card.sliderType == SliderType.VOLUME) volumeLevel else brightnessLevel,
                                                    maxValue = if (card.sliderType == SliderType.VOLUME) volumeMax else card.maxBrightness.coerceIn(50, 255),
                                                    onValueChange = { newVal ->
                                                        if (card.sliderType == SliderType.VOLUME) {
                                                            SystemActionExecutor.setVolume(context, newVal)
                                                        } else {
                                                            SystemActionExecutor.setBrightness(context, newVal)
                                                        }
                                                    },
                                                    onToggleAction = {
                                                        SystemActionExecutor.vibrateLight(context, card.vibration)
                                                        SystemActionExecutor.executeSliderToggleAction(context, card.toggleAction)
                                                    }
                                                )

                                                UserCardType.BARCODE -> ExpandedBarcodeCard(card = card)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                CapsuleStage.COLLAPSED -> {
                    val activePage = currentPage ?: lastRenderedPage
                    if (activePage != null) {
                        CollapsedCapsulePill(
                            page = activePage,
                            settings = settings,
                            media = media,
                            battery = battery,
                            progress = progress,
                            timer = timer,
                            flashlightOn = flashlightOn,
                            minWidth = settings.geometry.widthDp.dp,
                            minHeight = settings.geometry.heightDp.dp
                        )
                    }
                }

                CapsuleStage.IDLE -> {
                    Box(
                        modifier = Modifier
                            .width(settings.geometry.widthDp.dp)
                            .height(settings.geometry.heightDp.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniEventCapsulePill(
    banner: MiniEventBanner,
    minWidth: Dp,
    minHeight: Dp
) {
    val icon: ImageVector = when (banner.iconKey) {
        "charging" -> Icons.Rounded.Bolt
        "wifi_on" -> Icons.Rounded.Wifi
        "wifi_off" -> Icons.Rounded.WifiOff
        "headphones" -> Icons.Rounded.BluetoothAudio
        "airplane" -> Icons.Rounded.Flight
        "volume" -> Icons.AutoMirrored.Rounded.VolumeUp
        "brightness" -> Icons.Rounded.BrightnessAuto
        "usb" -> Icons.Rounded.Usb
        "unlock" -> Icons.Rounded.LockOpen
        else -> Icons.Rounded.Bolt
    }
    val accent = Color(banner.accentArgb)
    Row(
        modifier = Modifier
            .widthIn(min = minWidth, max = 280.dp)
            .height(minHeight.coerceAtLeast(36.dp))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = banner.title,
                tint = accent,
                modifier = Modifier.size(14.dp)
            )
        }
        Column(modifier = Modifier.weight(1f, fill = false)) {
            Text(
                text = banner.title,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (banner.subtitle.isNotBlank()) {
                Text(
                    text = banner.subtitle,
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CollapsedCapsulePill(
    page: ActiveCapsulePage,
    settings: CapsuleSettings,
    media: LiveMediaState,
    battery: LiveBatteryState,
    progress: LiveProgressState,
    timer: LiveTimerState,
    flashlightOn: Boolean,
    minWidth: Dp,
    minHeight: Dp
) {
    val pillHeight = minHeight.coerceAtLeast(34.dp)
    Row(
        modifier = Modifier
            .widthIn(min = minWidth.coerceAtLeast(136.dp))
            .height(pillHeight)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        when (page.slot) {
            CapsuleActiveSlot.MEDIA -> {
                val cfg = settings.dynamicCards.playerControl
                val leftColor = Color(
                    if (cfg.useCoverColors && media.coverAccentArgb != null) media.coverAccentArgb
                    else resolvePalette(cfg.collapsedColorLeftId).primaryArgb
                )
                val rightColor = Color(resolvePalette(cfg.collapsedColorRightId).primaryArgb)
                val artShape = if (cfg.useCollapsedCustomSettings) cfg.collapsedAlbumShape.toComposeShape() else cfg.albumCoverShape.toComposeShape()
                val iconShape = if (cfg.useCollapsedCustomSettings) cfg.collapsedPlayerIconShape.toComposeShape() else CircleShape

                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(artShape)
                        .background(leftColor.copy(alpha = 0.28f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (media.albumArt != null) {
                        Image(
                            bitmap = media.albumArt.asImageBitmap(),
                            contentDescription = media.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = "Media",
                            tint = leftColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(36.dp))
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(iconShape)
                        .background(rightColor.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (cfg.collapsedRightIcon == CollapsedRightIcon.WAVEFORM) {
                        AnimatedEqualizerBars(color = rightColor, isPlaying = media.isPlaying)
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = "Playing",
                            tint = rightColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            CapsuleActiveSlot.CHARGING -> {
                val cfg = settings.dynamicCards.chargingIndicator
                val accent = Color(resolvePalette(cfg.adaptiveColorId).primaryArgb)
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = "Charging",
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(32.dp))
                Text(
                    text = "${battery.levelPercent}%",
                    color = accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            CapsuleActiveSlot.PROGRESS -> {
                val cfg = settings.dynamicCards.progressIndicator
                val accent = Color(resolvePalette(cfg.progressColorId).primaryArgb)
                val pct = ((progress.progress.toFloat() / progress.maxProgress.coerceAtLeast(1)) * 100).toInt().coerceIn(0, 100)
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = progress.appName,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(32.dp))
                Text(
                    text = "$pct%",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            CapsuleActiveSlot.FLASHLIGHT -> {
                Icon(
                    imageVector = if (flashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    contentDescription = "Flashlight",
                    tint = Color(0xFF9CB47A),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(32.dp))
                Text(
                    text = if (flashlightOn) "ON" else "OFF",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            CapsuleActiveSlot.TIMER -> {
                Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = "Timer",
                    tint = Color(0xFFFBBF24),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(26.dp))
                Text(
                    text = timer.remainingText,
                    color = Color(0xFFFBBF24),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            CapsuleActiveSlot.USER_CARD -> {
                val card = page.userCard
                val icon = when (card?.type) {
                    UserCardType.SHORTCUTS -> Icons.Rounded.Apps
                    UserCardType.BARCODE -> Icons.Rounded.QrCode2
                    else -> if (card?.sliderType == SliderType.VOLUME) Icons.AutoMirrored.Rounded.VolumeUp else Icons.Rounded.Brightness6
                }
                Icon(
                    imageVector = icon,
                    contentDescription = card?.title ?: "Card",
                    tint = Color(0xFF9CB47A),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(26.dp))
                Text(
                    text = card?.title?.take(8) ?: "Card",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun AnimatedEqualizerBars(color: Color, isPlaying: Boolean) {
    val transition = rememberInfiniteTransition(label = "eq")
    val bar1 by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
        label = "b1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(340, easing = LinearEasing), RepeatMode.Reverse),
        label = "b2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(500, easing = LinearEasing), RepeatMode.Reverse),
        label = "b3"
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.height(14.dp)
    ) {
        val h1 = if (isPlaying) bar1 else 0.35f
        val h2 = if (isPlaying) bar2 else 0.55f
        val h3 = if (isPlaying) bar3 else 0.35f
        listOf(h1, h2, h3).forEach { frac ->
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height((12f * frac).dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExpandedPlayerCard(
    media: LiveMediaState,
    config: PlayerControlConfig,
    onPlayPause: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit,
    onOpenApp: () -> Unit
) {
    val palette = resolvePalette(config.paletteId)
    val accent = Color(
        if (config.useCoverColors && media.coverAccentArgb != null) media.coverAccentArgb
        else palette.primaryArgb
    )
    val secondaryAccent = Color(palette.secondaryArgb)
    var localSliderVisible by remember(config.showSlider) { mutableStateOf(config.showSlider) }

    val cardBgModifier = when (config.cardBackgroundStyle) {
        CardBackgroundStyle.SOLID -> Modifier.background(Color.Transparent)
        CardBackgroundStyle.RADIAL_RING -> Modifier.background(
            Brush.radialGradient(listOf(accent.copy(alpha = 0.24f), Color.Transparent))
        )
        CardBackgroundStyle.DUAL_TONE -> Modifier.background(
            Brush.horizontalGradient(listOf(accent.copy(alpha = 0.22f), secondaryAccent.copy(alpha = 0.14f)))
        )
        CardBackgroundStyle.MESH_BLUR -> Modifier.background(
            Brush.linearGradient(listOf(accent.copy(alpha = 0.32f), Color.Black.copy(alpha = 0.45f), secondaryAccent.copy(alpha = 0.26f)))
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .then(cardBgModifier)
            .padding(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (config.albumCoverShape != CapsuleShapeType.NONE) {
                val shape = config.albumCoverShape.toComposeShape()
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(shape)
                        .background(accent.copy(alpha = 0.22f))
                        .then(
                            if (config.coverRingType == CoverRingType.VINYL) {
                                Modifier.border(2.dp, accent.copy(alpha = 0.85f), shape)
                            } else Modifier
                        )
                        .combinedClickable(
                            onClick = onOpenApp,
                            onLongClick = { localSliderVisible = !localSliderVisible }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (media.albumArt != null) {
                        Image(
                            bitmap = media.albumArt.asImageBitmap(),
                            contentDescription = media.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = media.title,
                            tint = accent,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    if (config.coverRingType == CoverRingType.VINYL) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(Color.Black)
                                .border(1.5.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .combinedClickable(
                        onClick = onOpenApp,
                        onLongClick = { localSliderVisible = !localSliderVisible }
                    )
            ) {
                Text(
                    text = media.title.ifBlank { "Song name" },
                    color = accent,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = media.artist.ifBlank { media.album.ifBlank { "Artist" } },
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            val btnShape = if (config.buttonsShape == CapsuleShapeType.NONE) CircleShape else config.buttonsShape.toComposeShape()
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(btnShape)
                        .background(accent.copy(alpha = 0.18f))
                        .clickable(onClick = onPrev),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous",
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(btnShape)
                        .background(accent.copy(alpha = 0.28f))
                        .clickable(onClick = onPlayPause),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = media.isPlaying,
                        transitionSpec = {
                            (fadeIn(tween(160)) + scaleIn(initialScale = 0.8f)) togetherWith
                                (fadeOut(tween(120)) + scaleOut(targetScale = 0.8f))
                        },
                        label = "play_pause_icon"
                    ) { playing ->
                        Icon(
                            imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (playing) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(btnShape)
                        .background(accent.copy(alpha = 0.18f))
                        .clickable(onClick = onNext),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next",
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = localSliderVisible,
            enter = expandVertically(
                animationSpec = spring(dampingRatio = 0.86f, stiffness = 460f),
                expandFrom = Alignment.Top
            ) + fadeIn(tween(200)),
            exit = shrinkVertically(
                animationSpec = spring(dampingRatio = 0.9f, stiffness = 500f),
                shrinkTowards = Alignment.Top
            ) + fadeOut(tween(140))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.height(10.dp))
                val duration = media.durationMs.coerceAtLeast(1000L)
                val fraction = (media.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = formatDurationMs(media.positionMs),
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 11.sp
                    )
                    WavyProgressTrack(
                        progress = fraction,
                        activeColor = accent,
                        trackColor = Color.White.copy(alpha = 0.22f),
                        isAnimating = media.isPlaying,
                        onSeekFraction = { f -> onSeek((f * duration).toLong()) },
                        modifier = Modifier
                            .weight(1f)
                            .height(22.dp)
                    )
                    Text(
                        text = "-${formatDurationMs((duration - media.positionMs).coerceAtLeast(0L))}",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 11.sp
                    )
                }
                if (config.showMediaApp != MediaAppDisplay.NONE) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (config.showMediaApp == MediaAppDisplay.TEXT) {
                            Text(
                                text = media.appName.ifBlank { "Media Player" },
                                color = accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = media.appName,
                                tint = accent,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = media.appName.ifBlank { "Media" },
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WavyProgressTrack(
    progress: Float,
    activeColor: Color,
    trackColor: Color,
    isAnimating: Boolean,
    modifier: Modifier = Modifier,
    onSeekFraction: ((Float) -> Unit)? = null
) {
    val infinite = rememberInfiniteTransition(label = "wavy")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.92f, stiffness = 520f),
        label = "wavy_progress"
    )
    val waveAmpDp by animateFloatAsState(
        targetValue = if (isAnimating) 2.6f else 0f,
        animationSpec = tween(280, easing = FastOutSlowInEasing),
        label = "wavy_amp"
    )

    Canvas(
        modifier = modifier.then(
            if (onSeekFraction != null) {
                Modifier.pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        onSeekFraction(frac)
                    }
                }
            } else Modifier
        )
    ) {
        val centerY = size.height / 2f
        val thumbX = size.width * animatedProgress
        drawLine(
            color = trackColor,
            start = Offset(thumbX, centerY),
            end = Offset(size.width, centerY),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
        if (thumbX > 2f) {
            val path = Path()
            val amp = waveAmpDp.dp.toPx()
            val freq = 0.14f
            var x = 0f
            path.moveTo(0f, centerY + amp * sin(phase))
            while (x <= thumbX) {
                val y = centerY + amp * sin(x * freq + phase)
                path.lineTo(x, y)
                x += 3f
            }
            drawPath(
                path = path,
                color = activeColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        drawRoundRect(
            color = activeColor,
            topLeft = Offset((thumbX - 2.5.dp.toPx()).coerceIn(0f, size.width - 5.dp.toPx()), centerY - 8.dp.toPx()),
            size = Size(5.dp.toPx(), 16.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        )
    }
}

@Composable
fun ExpandedChargingCard(
    battery: LiveBatteryState,
    config: com.example.model.ChargingIndicatorConfig,
    onClick: () -> Unit
) {
    val accent = Color(resolvePalette(config.progressColorId).primaryArgb)
    val track = Color(resolvePalette(config.trackColorId).primaryArgb).copy(alpha = 0.25f)
    val tempC = battery.tempTenthsC / 10f
    val tempStr = if (config.useFahrenheit) {
        "${"%.1f".format(tempC * 9f / 5f + 32f)}°F"
    } else {
        "${"%.1f".format(tempC)}°C"
    }
    val voltageStr = "${"%.1f".format(battery.voltageMv / 1000f)} V"
    val currentStr = "+${"%.2f".format(battery.currentMa / 1000f)} A"
    val wattStr = "${"%.1f".format(battery.wattage)} W"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = track,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = accent,
                    startAngle = -90f,
                    sweepAngle = 360f * (battery.levelPercent / 100f),
                    useCenter = false,
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Text(
                text = "${battery.levelPercent}%",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (battery.isFastCharging) "Fast Charging" else "Charging",
                color = accent,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "$voltageStr  •  $currentStr  •  $tempStr  •  $wattStr",
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Icon(
            imageVector = if (config.rightIconIndex == 0) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryFull,
            contentDescription = "Battery",
            tint = accent,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun ExpandedProgressCard(
    progress: LiveProgressState,
    config: ProgressIndicatorConfig
) {
    val accent = Color(resolvePalette(config.progressColorId).primaryArgb)
    val track = Color(resolvePalette(config.trackColorId).primaryArgb).copy(alpha = 0.25f)
    val shape = config.iconShape.toComposeShape()
    val frac = (progress.progress.toFloat() / progress.maxProgress.coerceAtLeast(1)).coerceIn(0f, 1f)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(shape)
                .background(
                    if (config.iconType == IconTintType.THEMED) accent.copy(alpha = 0.24f)
                    else Color.White.copy(alpha = 0.14f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Download,
                contentDescription = progress.appName,
                tint = if (config.iconType == IconTintType.THEMED) accent else Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${progress.appName.ifBlank { "Application" }} • ${progress.title.ifBlank { "Updating" }}",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            WavyProgressTrack(
                progress = frac,
                activeColor = accent,
                trackColor = track,
                isAnimating = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp)
            )
        }
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Open",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun ExpandedFlashlightCard(
    isOn: Boolean,
    level: Int,
    maxLevel: Int,
    onLevelChange: (Int) -> Unit,
    onToggle: () -> Unit
) {
    val accent = Color(0xFFA3C962)
    val effectiveMax = maxLevel.coerceAtLeast(1)
    val targetFrac = if (!isOn) 0f else (level.toFloat() / effectiveMax.toFloat()).coerceIn(0.15f, 1f)
    val frac by animateFloatAsState(
        targetValue = targetFrac,
        animationSpec = spring(dampingRatio = 0.88f, stiffness = 620f),
        label = "flashlight_frac"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(38.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f))
                .pointerInput(effectiveMax) {
                    detectTapGestures { offset ->
                        val f = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        val target = (f * effectiveMax).toInt().coerceIn(if (f < 0.08f) 0 else 1, effectiveMax)
                        onLevelChange(target)
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(frac)
                    .height(38.dp)
                    .clip(CircleShape)
                    .background(accent)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Icon(
                    imageVector = Icons.Rounded.FlashlightOn,
                    contentDescription = "Flashlight Level",
                    tint = Color(0xFF1A240B),
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (isOn) accent.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.12f))
                .clickable(onClick = onToggle),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                contentDescription = "Toggle Flashlight",
                tint = if (isOn) accent else Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun ExpandedTimerCard(timer: LiveTimerState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFBBF24).copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = "Timer",
                    tint = Color(0xFFFBBF24),
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(timer.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(if (timer.isPaused) "Paused" else "Running", color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp)
            }
        }
        Text(
            text = timer.remainingText,
            color = Color(0xFFFBBF24),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ExpandedShortcutsCard(
    card: UserCard,
    onShortcutClick: (ShortcutItem) -> Unit
) {
    val context = LocalContext.current
    val accent = Color(resolvePalette(card.adaptiveColorId).primaryArgb)
    val shape = card.iconShape.toComposeShape()
    val iconSize = (42f * card.scale.coerceIn(0.75f, 1.25f)).dp

    if (card.shortcuts.isEmpty()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("No shortcuts added yet", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            card.shortcuts.forEach { item ->
                val appBitmap: Bitmap? = remember(item.targetValue, item.type) {
                    if (item.type == ShortcutSlotType.APPLICATION) {
                        runCatching {
                            context.packageManager.getApplicationIcon(item.targetValue).toBitmap(96, 96)
                        }.getOrNull()
                    } else null
                }
                Box(
                    modifier = Modifier
                        .size(iconSize)
                        .clip(shape)
                        .background(
                            if (card.iconType == IconTintType.THEMED) accent.copy(alpha = 0.25f)
                            else Color.White.copy(alpha = 0.14f)
                        )
                        .clickable { onShortcutClick(item) },
                    contentAlignment = Alignment.Center
                ) {
                    if (appBitmap != null && card.iconType == IconTintType.DEFAULT) {
                        Image(
                            bitmap = appBitmap.asImageBitmap(),
                            contentDescription = item.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        val fallbackIcon = when (item.type) {
                            ShortcutSlotType.APPLICATION -> Icons.Rounded.Apps
                            ShortcutSlotType.BROADCAST_INTENT -> Icons.Rounded.Send
                            ShortcutSlotType.CONTACT -> Icons.Rounded.Call
                        }
                        Icon(
                            imageVector = fallbackIcon,
                            contentDescription = item.label,
                            tint = if (card.iconType == IconTintType.THEMED) accent else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExpandedSliderCard(
    card: UserCard,
    value: Int,
    maxValue: Int,
    onValueChange: (Int) -> Unit,
    onToggleAction: () -> Unit
) {
    val activeColor = Color(resolvePalette(card.sliderColorId).primaryArgb)
    val trackColor = Color(resolvePalette(card.sliderTrackColorId).primaryArgb).copy(alpha = 0.22f)
    val toggleColor = Color(resolvePalette(card.toggleColorId).primaryArgb)
    val targetFrac = (value.toFloat() / maxValue.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val frac by animateFloatAsState(
        targetValue = targetFrac,
        animationSpec = spring(dampingRatio = 0.88f, stiffness = 620f),
        label = "slider_frac"
    )
    val mainIcon = if (card.sliderType == SliderType.VOLUME) Icons.AutoMirrored.Rounded.VolumeUp else Icons.Rounded.Brightness6

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(38.dp)
                .pointerInput(maxValue) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        val f = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                        onValueChange((f * maxValue).toInt())
                    }
                }
                .pointerInput(maxValue) {
                    detectTapGestures { offset ->
                        val f = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        onValueChange((f * maxValue).toInt())
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            when (card.sliderStyle) {
                SliderStyle.SAMSUNG -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(trackColor),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(frac.coerceAtLeast(0.14f))
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(activeColor)
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Icon(mainIcon, contentDescription = card.sliderType.label, tint = Color(0xFF111318), modifier = Modifier.size(18.dp))
                        }
                    }
                }

                SliderStyle.ANDROID_15 -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(trackColor),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(frac)
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(activeColor)
                        )
                    }
                }

                SliderStyle.ANDROID_16 -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(frac.coerceAtLeast(0.22f))
                                .height(34.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(activeColor)
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Icon(mainIcon, contentDescription = card.sliderType.label, tint = Color(0xFF111318), modifier = Modifier.size(18.dp))
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .padding(start = 6.dp)
                                .clip(CircleShape)
                                .background(trackColor)
                        )
                    }
                }
            }
        }

        if (card.toggleAction != SliderToggleAction.NONE) {
            val toggleIcon = when (card.toggleAction) {
                SliderToggleAction.AUTO_BRIGHTNESS -> Icons.Rounded.BrightnessAuto
                SliderToggleAction.VOLUME_MODE -> Icons.AutoMirrored.Rounded.VolumeUp
                SliderToggleAction.FLASHLIGHT -> Icons.Rounded.FlashlightOn
                SliderToggleAction.SCREENSHOT -> Icons.Rounded.Screenshot
                SliderToggleAction.NONE -> Icons.Rounded.Close
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(card.toggleShape.toComposeShape())
                    .background(toggleColor.copy(alpha = 0.25f))
                    .clickable(onClick = onToggleAction),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = toggleIcon,
                    contentDescription = card.toggleAction.label,
                    tint = toggleColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun ExpandedBarcodeCard(card: UserCard) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = card.barcodeLabel.ifBlank { card.title },
            color = Color(0xFF111318),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        BarcodeGraphic(
            data = card.barcodeData,
            format = card.barcodeFormat,
            modifier = Modifier
                .fillMaxWidth()
                .height(if (card.barcodeFormat == com.example.model.BarcodeFormatType.QR_CODE) 120.dp else 64.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = card.barcodeData,
            color = Color(0xFF44474E),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun formatDurationMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val m = totalSec / 60L
    val s = totalSec % 60L
    return "%d:%02d".format(m, s)
}
