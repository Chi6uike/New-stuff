package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.CapsuleMode
import com.example.model.MiniCapsuleDirection
import com.example.model.UserCard
import com.example.service.CapsuleRuntimeBus
import com.example.ui.components.FloatingBottomNavPill
import com.example.ui.components.MaterialCapsuleOverlayView
import com.example.ui.screens.CardEditorScreen
import com.example.ui.screens.CardsScreen
import com.example.ui.screens.ChargingIndicatorScreen
import com.example.ui.screens.DynamicCardsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LongPressScreen
import com.example.ui.screens.MiniEventsScreen
import com.example.ui.screens.PlayerControlScreen
import com.example.ui.screens.ProgressIndicationScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SetupCapsuleScreen
import com.example.ui.screens.createDefaultCard
import com.example.ui.theme.MaterialCapsuleTheme
import com.example.viewmodel.CapsuleViewModel

private const val ROUTE_HOME = "home"
private const val ROUTE_SETTINGS = "settings"
private const val ROUTE_SETUP_CAPSULE = "setup_capsule"
private const val ROUTE_MINI_EVENTS = "mini_events"
private const val ROUTE_DYNAMIC_CARDS = "dynamic_cards"
private const val ROUTE_PLAYER_CONTROL = "player_control"
private const val ROUTE_PROGRESS_INDICATION = "progress_indication"
private const val ROUTE_CHARGING_INDICATOR = "charging_indicator"
private const val ROUTE_CARDS = "cards"
private const val ROUTE_CARD_EDITOR = "card_editor"
private const val ROUTE_LONG_PRESS = "long_press"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialCapsuleRoot()
        }
    }
}

@Composable
fun MaterialCapsuleRoot(viewModel: CapsuleViewModel = viewModel()) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val permissions by viewModel.permissions.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()

    val media by CapsuleRuntimeBus.mediaState.collectAsStateWithLifecycle()
    val battery by CapsuleRuntimeBus.batteryState.collectAsStateWithLifecycle()
    val progress by CapsuleRuntimeBus.progressState.collectAsStateWithLifecycle()
    val timer by CapsuleRuntimeBus.timerState.collectAsStateWithLifecycle()
    val flashlightOn by CapsuleRuntimeBus.flashlightOn.collectAsStateWithLifecycle()
    val flashlightLevel by CapsuleRuntimeBus.flashlightLevel.collectAsStateWithLifecycle()
    val flashlightMax by CapsuleRuntimeBus.flashlightMaxLevel.collectAsStateWithLifecycle()
    val volumeLevel by CapsuleRuntimeBus.volumeLevel.collectAsStateWithLifecycle()
    val volumeMax by CapsuleRuntimeBus.volumeMax.collectAsStateWithLifecycle()
    val brightnessLevel by CapsuleRuntimeBus.brightnessLevel.collectAsStateWithLifecycle()
    val miniEvent by CapsuleRuntimeBus.miniEvent.collectAsStateWithLifecycle()
    val isExpanded by CapsuleRuntimeBus.isExpanded.collectAsStateWithLifecycle()
    val pageIndex by CapsuleRuntimeBus.activePageIndex.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions()
                viewModel.refreshDeviceTelemetry()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var editingCardState by remember { mutableStateOf<Pair<UserCard, Boolean>?>(null) }

    MaterialCapsuleTheme(
        themeMode = settings.appTheme,
        dynamicColor = settings.dynamicColor
    ) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                NavHost(
                    navController = navController,
                    startDestination = ROUTE_HOME,
                    modifier = Modifier.fillMaxSize(),
                    enterTransition = {
                        val isTopLevel = (initialState.destination.route == ROUTE_HOME || initialState.destination.route == ROUTE_SETTINGS) &&
                            (targetState.destination.route == ROUTE_HOME || targetState.destination.route == ROUTE_SETTINGS)
                        if (isTopLevel) {
                            fadeIn(tween(220, easing = FastOutSlowInEasing))
                        } else {
                            slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) { (it * 0.2f).toInt() } +
                                fadeIn(tween(240, easing = FastOutSlowInEasing))
                        }
                    },
                    exitTransition = {
                        val isTopLevel = (initialState.destination.route == ROUTE_HOME || initialState.destination.route == ROUTE_SETTINGS) &&
                            (targetState.destination.route == ROUTE_HOME || targetState.destination.route == ROUTE_SETTINGS)
                        if (isTopLevel) {
                            fadeOut(tween(180, easing = FastOutLinearInEasing))
                        } else {
                            slideOutHorizontally(tween(240, easing = FastOutSlowInEasing)) { (-it * 0.12f).toInt() } +
                                fadeOut(tween(200, easing = FastOutLinearInEasing))
                        }
                    },
                    popEnterTransition = {
                        slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) { (-it * 0.12f).toInt() } +
                            fadeIn(tween(240, easing = FastOutSlowInEasing))
                    },
                    popExitTransition = {
                        slideOutHorizontally(tween(260, easing = FastOutSlowInEasing)) { (it * 0.2f).toInt() } +
                            fadeOut(tween(200, easing = FastOutLinearInEasing))
                    }
                ) {
                    composable(ROUTE_HOME) {
                        HomeScreen(
                            settings = settings,
                            permissions = permissions,
                            onOpenMiniEvents = { navController.navigate(ROUTE_MINI_EVENTS) },
                            onOpenDynamicCards = { navController.navigate(ROUTE_DYNAMIC_CARDS) },
                            onOpenCards = { navController.navigate(ROUTE_CARDS) },
                            onOpenLongPress = { navController.navigate(ROUTE_LONG_PRESS) },
                            onOpenSetup = { navController.navigate(ROUTE_SETUP_CAPSULE) },
                            onToggleMaster = { viewModel.toggleMasterOverlay(it) },
                            onDemoMedia = { viewModel.toggleDemoMediaPreview() },
                            onDemoCharging = { viewModel.toggleDemoChargingPreview() },
                            onDemoEvent = {
                                viewModel.triggerPreviewMiniEvent(
                                    title = "Wi-Fi Connected",
                                    subtitle = "5GHz Network",
                                    iconKey = "wifi_on",
                                    accentArgb = 0xFF60A5FA
                                )
                            }
                        )
                    }

                    composable(ROUTE_SETTINGS) {
                        SettingsScreen(
                            settings = settings,
                            permissions = permissions,
                            onOpenSetupCapsule = { navController.navigate(ROUTE_SETUP_CAPSULE) },
                            onUpdateCornerRadius = { r -> viewModel.updateGeometry { it.copy(screenCornerRadiusDp = r) } },
                            onSelectMode = { viewModel.setCapsuleMode(it) },
                            onSelectDirection = { viewModel.setCapsuleDirection(it) },
                            onSelectBackground = { viewModel.setCapsuleBackgroundColor(it) },
                            onToggleScrollTop = { v -> viewModel.updateLongPress { it.copy(scrollTopOnLongPress = v) } },
                            onSelectTheme = { viewModel.setAppTheme(it) },
                            onToggleDynamicColor = { viewModel.setDynamicColor(it) }
                        )
                    }

                    composable(ROUTE_SETUP_CAPSULE) {
                        SetupCapsuleScreen(
                            geometry = settings.geometry,
                            accessibilityEnabled = permissions.accessibilityEnabled,
                            onUpdateGeometry = { viewModel.updateGeometry(it) },
                            onFinish = {
                                viewModel.completeOnboarding()
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(ROUTE_MINI_EVENTS) {
                        MiniEventsScreen(
                            config = settings.miniEvents,
                            onUpdate = { viewModel.updateMiniEvents(it) },
                            onSetAll = { viewModel.setAllMiniEvents(it) },
                            onPreviewEvent = { title, sub, key, color ->
                                viewModel.triggerPreviewMiniEvent(title, sub, key, color)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(ROUTE_DYNAMIC_CARDS) {
                        DynamicCardsScreen(
                            config = settings.dynamicCards,
                            onUpdate = { viewModel.updateDynamicCards(it) },
                            onOpenPlayerControl = { navController.navigate(ROUTE_PLAYER_CONTROL) },
                            onOpenProgressIndication = { navController.navigate(ROUTE_PROGRESS_INDICATION) },
                            onOpenChargingIndicator = { navController.navigate(ROUTE_CHARGING_INDICATOR) },
                            onDemoTimer = { viewModel.toggleDemoTimerPreview() },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(ROUTE_PLAYER_CONTROL) {
                        PlayerControlScreen(
                            config = settings.dynamicCards.playerControl,
                            liveMedia = media,
                            notificationAccessGranted = permissions.notificationAccessEnabled,
                            installedApps = installedApps,
                            onUpdate = { viewModel.updatePlayerControl(it) },
                            onDemoMedia = { viewModel.toggleDemoMediaPreview() },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(ROUTE_PROGRESS_INDICATION) {
                        ProgressIndicationScreen(
                            config = settings.dynamicCards.progressIndicator,
                            installedApps = installedApps,
                            onUpdate = { viewModel.updateProgressIndicator(it) },
                            onDemoProgress = { viewModel.toggleDemoProgressPreview() },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(ROUTE_CHARGING_INDICATOR) {
                        ChargingIndicatorScreen(
                            config = settings.dynamicCards.chargingIndicator,
                            liveBattery = battery,
                            onUpdate = { viewModel.updateChargingIndicator(it) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(ROUTE_CARDS) {
                        CardsScreen(
                            cards = settings.cards,
                            onOpenCardEditor = { card ->
                                editingCardState = card to false
                                navController.navigate(ROUTE_CARD_EDITOR)
                            },
                            onCreateNewCard = { type ->
                                editingCardState = createDefaultCard(type) to true
                                navController.navigate(ROUTE_CARD_EDITOR)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(ROUTE_CARD_EDITOR) {
                        val pair = editingCardState
                        if (pair != null) {
                            CardEditorScreen(
                                initialCard = pair.first,
                                isNew = pair.second,
                                canWriteSettings = permissions.canWriteSettings,
                                installedApps = installedApps,
                                onSave = { saved ->
                                    viewModel.upsertUserCard(saved)
                                    CapsuleRuntimeBus.setExpanded(true)
                                    navController.popBackStack()
                                },
                                onDelete = { id ->
                                    viewModel.deleteUserCard(id)
                                    navController.popBackStack()
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }

                    composable(ROUTE_LONG_PRESS) {
                        LongPressScreen(
                            config = settings.longPress,
                            onUpdate = { viewModel.updateLongPress(it) },
                            onTestAction = { viewModel.triggerLongPressAction(it) },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }

                // Bottom floating navigation pill shown on the two main tabs
                AnimatedVisibility(
                    visible = currentRoute == ROUTE_HOME || currentRoute == ROUTE_SETTINGS,
                    enter = slideInVertically(
                        animationSpec = spring(dampingRatio = 0.86f, stiffness = 460f)
                    ) { it } + fadeIn(tween(200)),
                    exit = slideOutVertically(
                        animationSpec = tween(180, easing = FastOutLinearInEasing)
                    ) { it } + fadeOut(tween(150)),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    FloatingBottomNavPill(
                        selectedTab = if (currentRoute == ROUTE_HOME) 0 else 1,
                        onSelectTab = { tab ->
                            val target = if (tab == 0) ROUTE_HOME else ROUTE_SETTINGS
                            if (currentRoute != target) {
                                navController.navigate(target) {
                                    popUpTo(ROUTE_HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }

                // In-app interactive Dynamic Island overlay when system Accessibility overlay is not yet active
                if (settings.overlayMasterEnabled && !permissions.accessibilityEnabled) {
                    val alignment = when (settings.geometry.direction) {
                        MiniCapsuleDirection.CENTER -> Alignment.TopCenter
                        MiniCapsuleDirection.LEFT -> Alignment.TopStart
                        MiniCapsuleDirection.RIGHT -> Alignment.TopEnd
                    }
                    val topExtra by animateDpAsState(
                        targetValue = if (settings.geometry.mode == CapsuleMode.INDEPENDENT) 24.dp else 0.dp,
                        animationSpec = spring(dampingRatio = 0.86f, stiffness = 440f),
                        label = "in_app_top_extra"
                    )
                    val xOff by animateDpAsState(
                        targetValue = settings.geometry.xOffsetDp.dp,
                        animationSpec = spring(dampingRatio = 0.86f, stiffness = 460f),
                        label = "in_app_x_offset"
                    )
                    val yOff by animateDpAsState(
                        targetValue = settings.geometry.yOffsetDp.dp,
                        animationSpec = spring(dampingRatio = 0.86f, stiffness = 460f),
                        label = "in_app_y_offset"
                    )
                    Box(
                        modifier = Modifier
                            .align(alignment)
                            .then(
                                if (currentRoute == ROUTE_SETUP_CAPSULE) Modifier else Modifier.statusBarsPadding()
                            )
                            .padding(top = topExtra)
                            .offset {
                                IntOffset(
                                    x = xOff.toPx().roundToInt(),
                                    y = yOff.toPx().roundToInt()
                                )
                            }
                    ) {
                        MaterialCapsuleOverlayView(
                            settings = settings,
                            media = media,
                            battery = battery,
                            progress = progress,
                            timer = timer,
                            flashlightOn = flashlightOn,
                            flashlightLevel = flashlightLevel,
                            flashlightMaxLevel = flashlightMax,
                            volumeLevel = volumeLevel,
                            volumeMax = volumeMax,
                            brightnessLevel = brightnessLevel,
                            miniEvent = miniEvent,
                            isExpanded = isExpanded,
                            activePageIndex = pageIndex,
                            onToggleExpand = { CapsuleRuntimeBus.toggleExpanded() },
                            onCollapse = { CapsuleRuntimeBus.setExpanded(false) },
                            onPageChange = { CapsuleRuntimeBus.setActivePageIndex(it) },
                            onLongPress = {
                                if (settings.longPress.enabled && !settings.longPress.scrollTopOnLongPress) {
                                    viewModel.triggerLongPressAction(settings.longPress.action)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
