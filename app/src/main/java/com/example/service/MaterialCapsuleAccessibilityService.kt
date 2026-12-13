package com.example.service

import android.accessibilityservice.AccessibilityService
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.PixelFormat
import android.hardware.camera2.CameraManager
import android.hardware.usb.UsbManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.data.CapsuleRepository
import com.example.model.CapsuleMode
import com.example.model.CapsuleSettings
import com.example.model.MiniCapsuleDirection
import com.example.ui.components.MaterialCapsuleOverlayView
import com.example.ui.theme.MaterialCapsuleTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class MaterialCapsuleAccessibilityService : AccessibilityService(),
    LifecycleOwner, SavedStateRegistryOwner, ViewModelStoreOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val store = ViewModelStore()

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry
    override val viewModelStore: ViewModelStore get() = store

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val settingsState = MutableStateFlow(CapsuleSettings())
    private var windowManager: WindowManager? = null
    private var overlayView: ComposeView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var lastChargingState: Boolean? = null
    private var lowBatteryWarned = false
    private var receiverRegistered = false
    private var networkCallbackRegistered = false

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            CapsuleRuntimeBus.updateFlashlight(isOn = enabled)
        }
    }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            val s = settingsState.value
            if (s.overlayMasterEnabled && s.miniEvents.wifiConnected) {
                CapsuleRuntimeBus.showMiniEvent(
                    MiniEventBanner(
                        title = "Wi-Fi Connected",
                        iconKey = "wifi_on",
                        accentArgb = 0xFF60A5FA
                    )
                )
            }
        }

        override fun onLost(network: Network) {
            val s = settingsState.value
            if (s.overlayMasterEnabled && s.miniEvents.wifiDisconnected) {
                CapsuleRuntimeBus.showMiniEvent(
                    MiniEventBanner(
                        title = "Wi-Fi Disconnected",
                        iconKey = "wifi_off",
                        accentArgb = 0xFFF87171
                    )
                )
            }
        }
    }

    private val systemEventsReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val s = settingsState.value
            when (intent.action) {
                Intent.ACTION_BATTERY_CHANGED -> handleBatteryIntent(intent, s)
                Intent.ACTION_POWER_CONNECTED -> {
                    if (s.overlayMasterEnabled && s.miniEvents.chargingStarted) {
                        CapsuleRuntimeBus.showMiniEvent(
                            MiniEventBanner(
                                title = "Charging Started",
                                subtitle = "${CapsuleRuntimeBus.batteryState.value.levelPercent}%",
                                iconKey = "charging",
                                accentArgb = 0xFF4ADE80
                            )
                        )
                    }
                }
                Intent.ACTION_POWER_DISCONNECTED -> {
                    if (s.overlayMasterEnabled && s.miniEvents.chargingStopped) {
                        CapsuleRuntimeBus.showMiniEvent(
                            MiniEventBanner(
                                title = "Charging Stopped",
                                subtitle = "${CapsuleRuntimeBus.batteryState.value.levelPercent}%",
                                iconKey = "charging",
                                accentArgb = 0xFFFBBF24
                            )
                        )
                    }
                }
                BluetoothDevice.ACTION_ACL_CONNECTED,
                AudioManager.ACTION_HEADSET_PLUG -> {
                    val plugged = intent.getIntExtra("state", 1) == 1
                    if (plugged && s.overlayMasterEnabled && s.miniEvents.headphonesConnected) {
                        CapsuleRuntimeBus.showMiniEvent(
                            MiniEventBanner(
                                title = "Headphones Connected",
                                iconKey = "headphones",
                                accentArgb = 0xFFA78BFA
                            )
                        )
                    } else if (!plugged && s.overlayMasterEnabled && s.miniEvents.headphonesDisconnected) {
                        CapsuleRuntimeBus.showMiniEvent(
                            MiniEventBanner(
                                title = "Headphones Disconnected",
                                iconKey = "headphones",
                                accentArgb = 0xFFF87171
                            )
                        )
                    }
                }
                BluetoothDevice.ACTION_ACL_DISCONNECTED -> {
                    if (s.overlayMasterEnabled && s.miniEvents.headphonesDisconnected) {
                        CapsuleRuntimeBus.showMiniEvent(
                            MiniEventBanner(
                                title = "Headphones Disconnected",
                                iconKey = "headphones",
                                accentArgb = 0xFFF87171
                            )
                        )
                    }
                }
                Intent.ACTION_AIRPLANE_MODE_CHANGED -> {
                    val enabled = intent.getBooleanExtra("state", false)
                    if (enabled && s.overlayMasterEnabled && s.miniEvents.airplaneModeOn) {
                        CapsuleRuntimeBus.showMiniEvent(
                            MiniEventBanner(title = "Airplane Mode On", iconKey = "airplane", accentArgb = 0xFF60A5FA)
                        )
                    } else if (!enabled && s.overlayMasterEnabled && s.miniEvents.airplaneModeOff) {
                        CapsuleRuntimeBus.showMiniEvent(
                            MiniEventBanner(title = "Airplane Mode Off", iconKey = "airplane", accentArgb = 0xFF9CA3AF)
                        )
                    }
                }
                AudioManager.RINGER_MODE_CHANGED_ACTION -> {
                    if (s.overlayMasterEnabled && s.miniEvents.volumeModeChanged) {
                        val mode = intent.getIntExtra(AudioManager.EXTRA_RINGER_MODE, AudioManager.RINGER_MODE_NORMAL)
                        val title = when (mode) {
                            AudioManager.RINGER_MODE_VIBRATE -> "Vibrate Mode"
                            AudioManager.RINGER_MODE_SILENT -> "Silent Mode"
                            else -> "Sound Mode"
                        }
                        CapsuleRuntimeBus.showMiniEvent(
                            MiniEventBanner(title = title, iconKey = "volume", accentArgb = 0xFF60A5FA)
                        )
                    }
                }
                Intent.ACTION_USER_PRESENT -> {
                    if (s.overlayMasterEnabled && s.miniEvents.deviceUnlock) {
                        CapsuleRuntimeBus.showMiniEvent(
                            MiniEventBanner(title = "Device Unlocked", iconKey = "unlock", accentArgb = 0xFF4ADE80)
                        )
                    }
                }
                UsbManager.ACTION_USB_DEVICE_ATTACHED -> {
                    if (s.overlayMasterEnabled && s.miniEvents.usbMounted) {
                        CapsuleRuntimeBus.showMiniEvent(
                            MiniEventBanner(title = "USB Device Mounted", iconKey = "usb", accentArgb = 0xFF60A5FA)
                        )
                    }
                }
                UsbManager.ACTION_USB_DEVICE_DETACHED -> {
                    if (s.overlayMasterEnabled && s.miniEvents.usbUnmounted) {
                        CapsuleRuntimeBus.showMiniEvent(
                            MiniEventBanner(title = "USB Device Unmounted", iconKey = "usb", accentArgb = 0xFFFBBF24)
                        )
                    }
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        lifecycleRegistry.currentState = Lifecycle.State.STARTED
        lifecycleRegistry.currentState = Lifecycle.State.RESUMED

        CapsuleRuntimeBus.setAccessibilityConnected(true)
        CapsuleRuntimeBus.accessibilityActionCallback = object : CapsuleRuntimeBus.AccessibilityActionCallback {
            override fun performTakeScreenshot() {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT)
                }
            }

            override fun performLockScreen() {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
                }
            }

            override fun performScrollToTop() {
                scrollActiveWindowToTop()
            }
        }

        SystemActionExecutor.refreshFlashlightCapabilities(this)
        SystemActionExecutor.readCurrentVolume(this)
        runCatching {
            val cm = getSystemService(Context.CAMERA_SERVICE) as? CameraManager
            cm?.registerTorchCallback(torchCallback, Handler(Looper.getMainLooper()))
        }

        registerSystemReceivers()
        attachOverlayWindow()

        val repo = CapsuleRepository.getInstance(this)
        serviceScope.launch {
            repo.settingsFlow.collect { settings ->
                settingsState.value = settings
                updateOverlayPosition(settings)
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Window state updates handled cleanly
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        super.onDestroy()
        CapsuleRuntimeBus.setAccessibilityConnected(false)
        CapsuleRuntimeBus.accessibilityActionCallback = null
        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        serviceScope.cancel()
        runCatching {
            val cm = getSystemService(Context.CAMERA_SERVICE) as? CameraManager
            cm?.unregisterTorchCallback(torchCallback)
        }
        if (receiverRegistered) {
            runCatching { unregisterReceiver(systemEventsReceiver) }
            receiverRegistered = false
        }
        if (networkCallbackRegistered) {
            runCatching {
                val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                cm?.unregisterNetworkCallback(networkCallback)
            }
            networkCallbackRegistered = false
        }
        overlayView?.let { runCatching { windowManager?.removeView(it) } }
        overlayView = null
    }

    private fun attachOverlayWindow() {
        if (overlayView != null) return
        windowManager = getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            x = 0
            y = dpToPx(6f)
        }
        layoutParams = params

        val composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@MaterialCapsuleAccessibilityService)
            setViewTreeSavedStateRegistryOwner(this@MaterialCapsuleAccessibilityService)
            setViewTreeViewModelStoreOwner(this@MaterialCapsuleAccessibilityService)
            setContent {
                val settings by settingsState.collectAsStateWithLifecycle()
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

                MaterialCapsuleTheme(
                    themeMode = settings.appTheme,
                    dynamicColor = settings.dynamicColor
                ) {
                    if (settings.overlayMasterEnabled) {
                        val targetDeadZone = if (settings.geometry.mode == CapsuleMode.PART_OF_CAMERA) 0.dp else 28.dp
                        val topDeadZone by animateDpAsState(
                            targetValue = targetDeadZone,
                            animationSpec = spring(dampingRatio = 0.86f, stiffness = 440f),
                            label = "service_dead_zone"
                        )
                        Box(
                            modifier = Modifier.padding(top = topDeadZone),
                            contentAlignment = Alignment.TopCenter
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
                                    if (settings.longPress.scrollTopOnLongPress) {
                                        scrollActiveWindowToTop()
                                    } else if (settings.longPress.enabled) {
                                        SystemActionExecutor.executeLongPressAction(
                                            this@MaterialCapsuleAccessibilityService,
                                            settings.longPress.action
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
        overlayView = composeView
        runCatching { windowManager?.addView(composeView, params) }
    }

    private fun updateOverlayPosition(settings: CapsuleSettings) {
        val params = layoutParams ?: return
        val view = overlayView ?: return
        val newGravity = when (settings.geometry.direction) {
            MiniCapsuleDirection.CENTER -> Gravity.TOP or Gravity.CENTER_HORIZONTAL
            MiniCapsuleDirection.LEFT -> Gravity.TOP or Gravity.START
            MiniCapsuleDirection.RIGHT -> Gravity.TOP or Gravity.END
        }
        val newX = dpToPx(settings.geometry.xOffsetDp)
        val newY = dpToPx(settings.geometry.yOffsetDp)
        if (params.gravity != newGravity || params.x != newX || params.y != newY) {
            params.gravity = newGravity
            params.x = newX
            params.y = newY
            runCatching { windowManager?.updateViewLayout(view, params) }
        }
    }

    private fun registerSystemReceivers() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
            addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED)
            addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
            addAction(AudioManager.ACTION_HEADSET_PLUG)
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
            addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
            addAction(Intent.ACTION_USER_PRESENT)
            addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
            addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(systemEventsReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(systemEventsReceiver, filter)
        }
        receiverRegistered = true

        runCatching {
            val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val request = NetworkRequest.Builder()
                .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                .build()
            cm?.registerNetworkCallback(request, networkCallback)
            networkCallbackRegistered = true
        }
    }

    private fun handleBatteryIntent(intent: Intent, settings: CapsuleSettings) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 85)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        val pct = (level * 100) / scale
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val voltage = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 4200)
        val temp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 330)
        val bm = getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val currentUa = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) ?: 1500000
        val currentMa = kotlin.math.abs(currentUa / 1000).coerceIn(200, 6000)
        val wattage = (voltage / 1000f) * (currentMa / 1000f)

        CapsuleRuntimeBus.updateBatteryState(
            LiveBatteryState(
                isCharging = isCharging,
                isFastCharging = isCharging && wattage >= 10f,
                levelPercent = pct,
                voltageMv = voltage,
                currentMa = currentMa,
                tempTenthsC = temp,
                wattage = wattage
            )
        )

        if (pct <= 15 && !isCharging && !lowBatteryWarned && settings.overlayMasterEnabled && settings.miniEvents.lowBatteryWarning) {
            lowBatteryWarned = true
            CapsuleRuntimeBus.showMiniEvent(
                MiniEventBanner(title = "Low Battery ($pct%)", iconKey = "charging", accentArgb = 0xFFF87171)
            )
        } else if (pct > 18) {
            lowBatteryWarned = false
        }
        lastChargingState = isCharging
    }

    private fun scrollActiveWindowToTop() {
        val root = rootInActiveWindow ?: return
        val scrollable = findScrollableNode(root) ?: return
        repeat(4) {
            scrollable.performAction(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)
        }
    }

    private fun findScrollableNode(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (node.isScrollable) return node
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findScrollableNode(child)
            if (found != null) return found
        }
        return null
    }

    private fun dpToPx(dp: Float): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }
}
