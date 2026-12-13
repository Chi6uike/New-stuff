package com.example.viewmodel

import android.app.Application
import android.content.Intent
import android.content.IntentFilter
import android.graphics.drawable.Drawable
import android.os.BatteryManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CapsuleRepository
import com.example.model.AppThemeMode
import com.example.model.CapsuleGeometry
import com.example.model.CapsuleMode
import com.example.model.CapsuleSettings
import com.example.model.ChargingIndicatorConfig
import com.example.model.DynamicCardsConfig
import com.example.model.LongPressAction
import com.example.model.LongPressConfig
import com.example.model.MiniCapsuleDirection
import com.example.model.MiniEventsConfig
import com.example.model.PlayerControlConfig
import com.example.model.ProgressIndicatorConfig
import com.example.model.UserCard
import com.example.service.CapsuleRuntimeBus
import com.example.service.LiveBatteryState
import com.example.service.LiveMediaState
import com.example.service.LiveProgressState
import com.example.service.LiveTimerState
import com.example.service.MiniEventBanner
import com.example.service.SystemActionExecutor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class InstalledAppInfo(
    val packageName: String,
    val label: String,
    val icon: Drawable?
)

data class PermissionStatus(
    val accessibilityEnabled: Boolean = false,
    val notificationAccessEnabled: Boolean = false,
    val canWriteSettings: Boolean = false
)

class CapsuleViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = CapsuleRepository.getInstance(application)

    val settings: StateFlow<CapsuleSettings> = repo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CapsuleSettings()
    )

    private val _permissions = MutableStateFlow(PermissionStatus())
    val permissions: StateFlow<PermissionStatus> = _permissions.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppInfo>> = _installedApps.asStateFlow()

    init {
        refreshPermissions()
        refreshDeviceTelemetry()
        loadInstalledApps()
    }

    fun refreshPermissions() {
        val ctx = getApplication<Application>()
        _permissions.value = PermissionStatus(
            accessibilityEnabled = CapsuleRuntimeBus.isAccessibilityEnabledInSystem(ctx),
            notificationAccessEnabled = CapsuleRuntimeBus.isNotificationAccessEnabledInSystem(ctx),
            canWriteSettings = CapsuleRuntimeBus.canWriteSystemSettings(ctx)
        )
    }

    fun refreshDeviceTelemetry() {
        val ctx = getApplication<Application>()
        SystemActionExecutor.readCurrentVolume(ctx)
        SystemActionExecutor.refreshFlashlightCapabilities(ctx)
        runCatching {
            val intent = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            if (intent != null) {
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 85)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
                val pct = (level * 100) / scale
                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
                val voltage = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 4200)
                val temp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 342)
                CapsuleRuntimeBus.updateBatteryState(
                    LiveBatteryState(
                        isCharging = isCharging,
                        isFastCharging = isCharging,
                        levelPercent = pct,
                        voltageMv = voltage,
                        currentMa = 1880,
                        tempTenthsC = temp,
                        wattage = (voltage / 1000f) * 1.88f
                    )
                )
            }
        }
    }

    private fun loadInstalledApps() {
        viewModelScope.launch {
            val apps = withContext(Dispatchers.IO) {
                val pm = getApplication<Application>().packageManager
                val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                }
                pm.queryIntentActivities(mainIntent, 0)
                    .mapNotNull { resolveInfo ->
                        val pkg = resolveInfo.activityInfo?.packageName ?: return@mapNotNull null
                        val label = resolveInfo.loadLabel(pm).toString()
                        val icon = runCatching { resolveInfo.loadIcon(pm) }.getOrNull()
                        InstalledAppInfo(pkg, label, icon)
                    }
                    .distinctBy { it.packageName }
                    .sortedBy { it.label.lowercase() }
            }
            _installedApps.value = apps
        }
    }

    fun updateGeometry(transform: (CapsuleGeometry) -> CapsuleGeometry) {
        viewModelScope.launch {
            repo.updateSettings { it.copy(geometry = transform(it.geometry)) }
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            repo.updateSettings { it.copy(hasCompletedOnboarding = true) }
        }
    }

    fun toggleMasterOverlay(enabled: Boolean) {
        viewModelScope.launch {
            repo.updateSettings { it.copy(overlayMasterEnabled = enabled) }
        }
    }

    fun updateMiniEvents(transform: (MiniEventsConfig) -> MiniEventsConfig) {
        viewModelScope.launch {
            repo.updateSettings { it.copy(miniEvents = transform(it.miniEvents)) }
        }
    }

    fun setAllMiniEvents(enabled: Boolean) {
        viewModelScope.launch {
            repo.updateSettings {
                it.copy(
                    miniEvents = MiniEventsConfig(
                        chargingStarted = enabled,
                        chargingStopped = enabled,
                        lowBatteryWarning = enabled,
                        wifiConnected = enabled,
                        wifiDisconnected = enabled,
                        headphonesConnected = enabled,
                        headphonesDisconnected = enabled,
                        airplaneModeOn = enabled,
                        airplaneModeOff = enabled,
                        volumeModeChanged = enabled,
                        brightnessModeChanged = enabled,
                        usbMounted = enabled,
                        usbUnmounted = enabled,
                        deviceUnlock = enabled,
                        thirdPartyPodBattery = enabled
                    )
                )
            }
        }
    }

    fun updateDynamicCards(transform: (DynamicCardsConfig) -> DynamicCardsConfig) {
        viewModelScope.launch {
            repo.updateSettings { it.copy(dynamicCards = transform(it.dynamicCards)) }
        }
    }

    fun updatePlayerControl(transform: (PlayerControlConfig) -> PlayerControlConfig) {
        viewModelScope.launch {
            repo.updateSettings {
                it.copy(dynamicCards = it.dynamicCards.copy(playerControl = transform(it.dynamicCards.playerControl)))
            }
        }
    }

    fun updateProgressIndicator(transform: (ProgressIndicatorConfig) -> ProgressIndicatorConfig) {
        viewModelScope.launch {
            repo.updateSettings {
                it.copy(dynamicCards = it.dynamicCards.copy(progressIndicator = transform(it.dynamicCards.progressIndicator)))
            }
        }
    }

    fun updateChargingIndicator(transform: (ChargingIndicatorConfig) -> ChargingIndicatorConfig) {
        viewModelScope.launch {
            repo.updateSettings {
                it.copy(dynamicCards = it.dynamicCards.copy(chargingIndicator = transform(it.dynamicCards.chargingIndicator)))
            }
        }
    }

    fun upsertUserCard(card: UserCard) {
        viewModelScope.launch {
            repo.updateSettings { s ->
                val idx = s.cards.indexOfFirst { it.id == card.id }
                val updated = if (idx >= 0) {
                    s.cards.toMutableList().apply { set(idx, card) }
                } else {
                    s.cards + card
                }
                s.copy(cards = updated)
            }
        }
    }

    fun deleteUserCard(cardId: String) {
        viewModelScope.launch {
            repo.updateSettings { s ->
                s.copy(cards = s.cards.filterNot { it.id == cardId })
            }
        }
    }

    fun updateLongPress(transform: (LongPressConfig) -> LongPressConfig) {
        viewModelScope.launch {
            repo.updateSettings { it.copy(longPress = transform(it.longPress)) }
        }
    }

    fun setAppTheme(mode: AppThemeMode) {
        viewModelScope.launch {
            repo.updateSettings { it.copy(appTheme = mode) }
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            repo.updateSettings { it.copy(dynamicColor = enabled) }
        }
    }

    fun setCapsuleMode(mode: CapsuleMode) {
        updateGeometry { it.copy(mode = mode) }
    }

    fun setCapsuleDirection(direction: MiniCapsuleDirection) {
        updateGeometry { it.copy(direction = direction) }
    }

    fun setCapsuleBackgroundColor(argb: Long) {
        updateGeometry { it.copy(backgroundArgb = argb) }
    }

    // Live interactive previews for testing capsule cards inside the app
    fun triggerPreviewMiniEvent(title: String, subtitle: String = "", iconKey: String = "info", accentArgb: Long = 0xFF60A5FA) {
        CapsuleRuntimeBus.showMiniEvent(
            MiniEventBanner(title = title, subtitle = subtitle, iconKey = iconKey, accentArgb = accentArgb)
        )
    }

    fun toggleDemoMediaPreview() {
        val current = CapsuleRuntimeBus.mediaState.value
        if (current.isActive) {
            CapsuleRuntimeBus.updateMediaState(LiveMediaState(isActive = false))
        } else {
            CapsuleRuntimeBus.updateMediaState(
                LiveMediaState(
                    isActive = true,
                    isPlaying = true,
                    title = "Albatross",
                    artist = "Foals",
                    album = "What Went Down",
                    packageName = "com.spotify.music",
                    appName = "Spotify",
                    positionMs = 74_000L,
                    durationMs = 313_000L,
                    coverAccentArgb = 0xFFA3C962
                )
            )
            CapsuleRuntimeBus.setExpanded(true)
        }
    }

    fun toggleDemoProgressPreview() {
        val current = CapsuleRuntimeBus.progressState.value
        if (current.isActive) {
            CapsuleRuntimeBus.updateProgressState(LiveProgressState(isActive = false))
        } else {
            CapsuleRuntimeBus.updateProgressState(
                LiveProgressState(
                    isActive = true,
                    packageName = "com.android.vending",
                    appName = "Google Play",
                    title = "Installing update",
                    subtitle = "64%",
                    progress = 64,
                    maxProgress = 100
                )
            )
            CapsuleRuntimeBus.setExpanded(true)
        }
    }

    fun toggleDemoTimerPreview() {
        val current = CapsuleRuntimeBus.timerState.value
        if (current.isActive) {
            CapsuleRuntimeBus.updateTimerState(LiveTimerState(isActive = false))
        } else {
            CapsuleRuntimeBus.updateTimerState(
                LiveTimerState(isActive = true, title = "Focus Timer", remainingText = "04:32", isPaused = false)
            )
            CapsuleRuntimeBus.setExpanded(true)
        }
    }

    fun toggleDemoChargingPreview() {
        val current = CapsuleRuntimeBus.batteryState.value
        CapsuleRuntimeBus.updateBatteryState(
            current.copy(
                isCharging = !current.isCharging,
                isFastCharging = true,
                wattage = 18.4f
            )
        )
        CapsuleRuntimeBus.setExpanded(!current.isCharging)
    }

    fun triggerLongPressAction(action: LongPressAction) {
        SystemActionExecutor.executeLongPressAction(getApplication(), action)
    }
}
