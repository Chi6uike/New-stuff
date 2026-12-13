package com.example.service

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.provider.Settings
import android.text.TextUtils
import com.example.model.UserCard
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LiveMediaState(
    val isActive: Boolean = false,
    val isPlaying: Boolean = false,
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val packageName: String = "",
    val appName: String = "",
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val albumArt: Bitmap? = null,
    val coverAccentArgb: Long? = null
)

data class LiveBatteryState(
    val isCharging: Boolean = false,
    val isFastCharging: Boolean = false,
    val levelPercent: Int = 85,
    val voltageMv: Int = 4200,
    val currentMa: Int = 1880,
    val tempTenthsC: Int = 342,
    val wattage: Float = 7.9f
)

data class LiveProgressState(
    val isActive: Boolean = false,
    val packageName: String = "",
    val appName: String = "",
    val title: String = "",
    val subtitle: String = "",
    val progress: Int = 0,
    val maxProgress: Int = 100,
    val isIndeterminate: Boolean = false
)

data class LiveTimerState(
    val isActive: Boolean = false,
    val title: String = "Timer",
    val remainingText: String = "00:00",
    val isPaused: Boolean = false
)

data class MiniEventBanner(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val subtitle: String = "",
    val iconKey: String = "info",
    val accentArgb: Long = 0xFF60A5FA
)

enum class CapsuleActiveSlot {
    MEDIA,
    CHARGING,
    PROGRESS,
    FLASHLIGHT,
    TIMER,
    USER_CARD
}

data class ActiveCapsulePage(
    val slot: CapsuleActiveSlot,
    val userCard: UserCard? = null
)

object CapsuleRuntimeBus {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var miniEventJob: Job? = null

    private val _mediaState = MutableStateFlow(LiveMediaState())
    val mediaState: StateFlow<LiveMediaState> = _mediaState.asStateFlow()

    private val _batteryState = MutableStateFlow(LiveBatteryState())
    val batteryState: StateFlow<LiveBatteryState> = _batteryState.asStateFlow()

    private val _progressState = MutableStateFlow(LiveProgressState())
    val progressState: StateFlow<LiveProgressState> = _progressState.asStateFlow()

    private val _timerState = MutableStateFlow(LiveTimerState())
    val timerState: StateFlow<LiveTimerState> = _timerState.asStateFlow()

    private val _flashlightOn = MutableStateFlow(false)
    val flashlightOn: StateFlow<Boolean> = _flashlightOn.asStateFlow()

    private val _flashlightLevel = MutableStateFlow(1)
    val flashlightLevel: StateFlow<Int> = _flashlightLevel.asStateFlow()

    private val _flashlightMaxLevel = MutableStateFlow(1)
    val flashlightMaxLevel: StateFlow<Int> = _flashlightMaxLevel.asStateFlow()

    private val _volumeLevel = MutableStateFlow(8)
    val volumeLevel: StateFlow<Int> = _volumeLevel.asStateFlow()

    private val _volumeMax = MutableStateFlow(15)
    val volumeMax: StateFlow<Int> = _volumeMax.asStateFlow()

    private val _brightnessLevel = MutableStateFlow(160)
    val brightnessLevel: StateFlow<Int> = _brightnessLevel.asStateFlow()

    private val _miniEvent = MutableStateFlow<MiniEventBanner?>(null)
    val miniEvent: StateFlow<MiniEventBanner?> = _miniEvent.asStateFlow()

    private val _isExpanded = MutableStateFlow(false)
    val isExpanded: StateFlow<Boolean> = _isExpanded.asStateFlow()

    private val _activePageIndex = MutableStateFlow(0)
    val activePageIndex: StateFlow<Int> = _activePageIndex.asStateFlow()

    private val _accessibilityConnected = MutableStateFlow(false)
    val accessibilityConnected: StateFlow<Boolean> = _accessibilityConnected.asStateFlow()

    private val _notificationListenerConnected = MutableStateFlow(false)
    val notificationListenerConnected: StateFlow<Boolean> = _notificationListenerConnected.asStateFlow()

    // Callbacks registered by NotificationService & AccessibilityService
    var mediaTransportCallback: MediaTransportCallback? = null
    var accessibilityActionCallback: AccessibilityActionCallback? = null

    interface MediaTransportCallback {
        fun playPause()
        fun skipNext()
        fun skipPrevious()
        fun seekTo(positionMs: Long)
        fun openCurrentMediaApp()
    }

    interface AccessibilityActionCallback {
        fun performTakeScreenshot()
        fun performLockScreen()
        fun performScrollToTop()
    }

    fun updateMediaState(state: LiveMediaState) {
        _mediaState.value = state
    }

    fun updateBatteryState(state: LiveBatteryState) {
        _batteryState.value = state
    }

    fun updateProgressState(state: LiveProgressState) {
        _progressState.value = state
    }

    fun updateTimerState(state: LiveTimerState) {
        _timerState.value = state
    }

    fun updateFlashlight(isOn: Boolean, level: Int = _flashlightLevel.value, maxLevel: Int = _flashlightMaxLevel.value) {
        _flashlightOn.value = isOn
        _flashlightLevel.value = level.coerceIn(1, maxLevel.coerceAtLeast(1))
        _flashlightMaxLevel.value = maxLevel.coerceAtLeast(1)
    }

    fun updateVolume(level: Int, max: Int) {
        _volumeLevel.value = level.coerceAtLeast(0)
        _volumeMax.value = max.coerceAtLeast(1)
    }

    fun updateBrightness(level: Int) {
        _brightnessLevel.value = level.coerceIn(1, 255)
    }

    fun setExpanded(expanded: Boolean) {
        _isExpanded.value = expanded
    }

    fun toggleExpanded() {
        _isExpanded.value = !_isExpanded.value
    }

    fun setActivePageIndex(index: Int) {
        _activePageIndex.value = index.coerceAtLeast(0)
    }

    fun setAccessibilityConnected(connected: Boolean) {
        _accessibilityConnected.value = connected
    }

    fun setNotificationListenerConnected(connected: Boolean) {
        _notificationListenerConnected.value = connected
    }

    fun showMiniEvent(banner: MiniEventBanner, durationMs: Long = 2600L) {
        miniEventJob?.cancel()
        _miniEvent.value = banner
        miniEventJob = scope.launch {
            delay(durationMs)
            if (_miniEvent.value?.id == banner.id) {
                _miniEvent.value = null
            }
        }
    }

    fun dismissMiniEvent() {
        miniEventJob?.cancel()
        _miniEvent.value = null
    }

    fun isAccessibilityEnabledInSystem(context: Context): Boolean {
        val expectedComponent = ComponentName(context, MaterialCapsuleAccessibilityService::class.java)
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return _accessibilityConnected.value
        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabledServices)
        while (splitter.hasNext()) {
            val componentName = ComponentName.unflattenFromString(splitter.next())
            if (componentName == expectedComponent) return true
        }
        return _accessibilityConnected.value
    }

    fun isNotificationAccessEnabledInSystem(context: Context): Boolean {
        val expectedComponent = ComponentName(context, MaterialCapsuleNotificationService::class.java)
        val flat = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ) ?: return _notificationListenerConnected.value
        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(flat)
        while (splitter.hasNext()) {
            val componentName = ComponentName.unflattenFromString(splitter.next())
            if (componentName == expectedComponent) return true
        }
        return _notificationListenerConnected.value
    }

    fun canWriteSystemSettings(context: Context): Boolean {
        return Settings.System.canWrite(context)
    }
}
