package com.example.service

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import com.example.model.LongPressAction
import com.example.model.ShortcutItem
import com.example.model.ShortcutSlotType
import com.example.model.SliderToggleAction

object SystemActionExecutor {

    fun vibrateLight(context: Context, enabled: Boolean) {
        if (!enabled) return
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(18L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(18L)
            }
        }
    }

    fun toggleFlashlight(context: Context) {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return
        runCatching {
            val cameraId = cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return
            val nextOn = !CapsuleRuntimeBus.flashlightOn.value
            cm.setTorchMode(cameraId, nextOn)
            CapsuleRuntimeBus.updateFlashlight(isOn = nextOn)
        }
    }

    fun setFlashlightLevel(context: Context, level: Int) {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return
        runCatching {
            val cameraId = cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val maxLevel = cm.getCameraCharacteristics(cameraId)
                    .get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL) ?: 1
                val clamped = level.coerceIn(0, maxLevel)
                if (clamped == 0) {
                    cm.setTorchMode(cameraId, false)
                    CapsuleRuntimeBus.updateFlashlight(isOn = false, level = 1, maxLevel = maxLevel)
                } else {
                    if (maxLevel > 1) {
                        cm.turnOnTorchWithStrengthLevel(cameraId, clamped)
                    } else {
                        cm.setTorchMode(cameraId, true)
                    }
                    CapsuleRuntimeBus.updateFlashlight(isOn = true, level = clamped, maxLevel = maxLevel)
                }
            } else {
                val on = level > 0
                cm.setTorchMode(cameraId, on)
                CapsuleRuntimeBus.updateFlashlight(isOn = on, level = 1, maxLevel = 1)
            }
        }
    }

    fun refreshFlashlightCapabilities(context: Context) {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return
        runCatching {
            val cameraId = cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return
            val maxLevel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                cm.getCameraCharacteristics(cameraId)
                    .get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL) ?: 1
            } else {
                1
            }
            CapsuleRuntimeBus.updateFlashlight(
                isOn = CapsuleRuntimeBus.flashlightOn.value,
                level = CapsuleRuntimeBus.flashlightLevel.value,
                maxLevel = maxLevel
            )
        }
    }

    fun setVolume(context: Context, volume: Int) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val clamped = volume.coerceIn(0, max)
        runCatching {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, clamped, 0)
            CapsuleRuntimeBus.updateVolume(clamped, max)
        }
    }

    fun readCurrentVolume(context: Context) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        CapsuleRuntimeBus.updateVolume(current, max)
    }

    fun cycleRingerMode(context: Context) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        runCatching {
            val next = when (audioManager.ringerMode) {
                AudioManager.RINGER_MODE_NORMAL -> AudioManager.RINGER_MODE_VIBRATE
                AudioManager.RINGER_MODE_VIBRATE -> AudioManager.RINGER_MODE_SILENT
                else -> AudioManager.RINGER_MODE_NORMAL
            }
            audioManager.ringerMode = next
            val label = when (next) {
                AudioManager.RINGER_MODE_NORMAL -> "Sound On"
                AudioManager.RINGER_MODE_VIBRATE -> "Vibrate"
                else -> "Silent"
            }
            CapsuleRuntimeBus.showMiniEvent(
                com.example.service.MiniEventBanner(
                    title = label,
                    subtitle = "Volume mode",
                    iconKey = "volume"
                )
            )
        }
    }

    fun setBrightness(context: Context, brightness: Int) {
        val clamped = brightness.coerceIn(1, 255)
        CapsuleRuntimeBus.updateBrightness(clamped)
        if (Settings.System.canWrite(context)) {
            runCatching {
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS_MODE,
                    Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
                )
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS,
                    clamped
                )
            }
        }
    }

    fun toggleAutoBrightness(context: Context) {
        if (Settings.System.canWrite(context)) {
            runCatching {
                val currentMode = Settings.System.getInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS_MODE,
                    Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
                )
                val nextMode = if (currentMode == Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC) {
                    Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
                } else {
                    Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
                }
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS_MODE,
                    nextMode
                )
                val isAuto = nextMode == Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
                CapsuleRuntimeBus.showMiniEvent(
                    com.example.service.MiniEventBanner(
                        title = if (isAuto) "Adaptive Brightness On" else "Adaptive Brightness Off",
                        iconKey = "brightness"
                    )
                )
            }
        } else {
            openWriteSettingsPermission(context)
        }
    }

    fun executeSliderToggleAction(context: Context, action: SliderToggleAction) {
        when (action) {
            SliderToggleAction.NONE -> Unit
            SliderToggleAction.AUTO_BRIGHTNESS -> toggleAutoBrightness(context)
            SliderToggleAction.VOLUME_MODE -> cycleRingerMode(context)
            SliderToggleAction.FLASHLIGHT -> toggleFlashlight(context)
            SliderToggleAction.SCREENSHOT -> CapsuleRuntimeBus.accessibilityActionCallback?.performTakeScreenshot()
        }
    }

    fun executeLongPressAction(context: Context, action: LongPressAction) {
        when (action) {
            LongPressAction.AUTO_BRIGHTNESS -> toggleAutoBrightness(context)
            LongPressAction.VOLUME_MODE -> cycleRingerMode(context)
            LongPressAction.FLASHLIGHT -> toggleFlashlight(context)
            LongPressAction.SCREENSHOT -> CapsuleRuntimeBus.accessibilityActionCallback?.performTakeScreenshot()
            LongPressAction.LOCK_SCREEN -> CapsuleRuntimeBus.accessibilityActionCallback?.performLockScreen()
            LongPressAction.WIFI_WINDOW -> launchPanelOrSettings(context, if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) Settings.Panel.ACTION_WIFI else Settings.ACTION_WIFI_SETTINGS)
            LongPressAction.VOLUME_WINDOW -> launchPanelOrSettings(context, if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) Settings.Panel.ACTION_VOLUME else Settings.ACTION_SOUND_SETTINGS)
            LongPressAction.INTERNET_WINDOW -> launchPanelOrSettings(context, if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) Settings.Panel.ACTION_INTERNET_CONNECTIVITY else Settings.ACTION_WIRELESS_SETTINGS)
            LongPressAction.LOCATION_SETTINGS -> launchSettings(context, Settings.ACTION_LOCATION_SOURCE_SETTINGS)
            LongPressAction.BATTERY_SETTINGS -> launchSettings(context, Intent.ACTION_POWER_USAGE_SUMMARY)
            LongPressAction.DISPLAY_SETTINGS -> launchSettings(context, Settings.ACTION_DISPLAY_SETTINGS)
        }
    }

    fun executeShortcut(context: Context, item: ShortcutItem) {
        runCatching {
            when (item.type) {
                ShortcutSlotType.APPLICATION -> {
                    val intent = context.packageManager.getLaunchIntentForPackage(item.targetValue)
                    if (intent != null) {
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                    }
                }
                ShortcutSlotType.BROADCAST_INTENT -> {
                    val intent = Intent(item.targetValue)
                    context.sendBroadcast(intent)
                    CapsuleRuntimeBus.showMiniEvent(
                        com.example.service.MiniEventBanner(
                            title = "Broadcast Sent",
                            subtitle = item.label,
                            iconKey = "shortcut"
                        )
                    )
                }
                ShortcutSlotType.CONTACT -> {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${item.targetValue}")).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                }
            }
        }
    }

    fun openAccessibilitySettings(context: Context) {
        launchSettings(context, Settings.ACTION_ACCESSIBILITY_SETTINGS)
    }

    fun openNotificationListenerSettings(context: Context) {
        launchSettings(context, Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
    }

    fun openWriteSettingsPermission(context: Context) {
        runCatching {
            val intent = Intent(
                Settings.ACTION_MANAGE_WRITE_SETTINGS,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    private fun launchPanelOrSettings(context: Context, action: String) {
        runCatching {
            val intent = Intent(action).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    private fun launchSettings(context: Context, action: String) {
        runCatching {
            val intent = Intent(action).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}
