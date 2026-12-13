package com.example.model

import com.squareup.moshi.JsonClass

enum class CapsuleShapeType(val label: String) {
    NONE("None"),
    CIRCLE("Circle"),
    SCALLOPED_12("Scalloped"),
    ROUNDED_SQUARE("Rounded"),
    HEXAGON("Hexagon"),
    CLOVER("Clover"),
    TRIANGLE("Triangle"),
    STARBURST("Starburst"),
    HEART("Heart")
}

enum class CoverRingType(val label: String) {
    CLEAN("Clean"),
    VINYL("Vinyl Ring")
}

enum class MediaAppDisplay(val label: String) {
    NONE("None"),
    ICON("Icon"),
    TEXT("Text")
}

enum class CardBackgroundStyle(val label: String) {
    SOLID("Solid"),
    RADIAL_RING("Radial"),
    DUAL_TONE("Dual Tone"),
    MESH_BLUR("Mesh Glow")
}

enum class CollapsedRightIcon(val label: String) {
    MUSIC_NOTE("Note"),
    WAVEFORM("Wave")
}

enum class IconTintType(val label: String) {
    DEFAULT("Default"),
    THEMED("Themed")
}

enum class SliderStyle(val label: String) {
    SAMSUNG("Samsung"),
    ANDROID_15("Android 15"),
    ANDROID_16("Android 16")
}

enum class SliderType(val label: String) {
    VOLUME("Volume"),
    BRIGHTNESS("Brightness")
}

enum class SliderToggleAction(val label: String) {
    NONE("None"),
    AUTO_BRIGHTNESS("Automatic brightness"),
    VOLUME_MODE("Volume mode"),
    FLASHLIGHT("Flashlight"),
    SCREENSHOT("Screenshot")
}

enum class ShortcutTriggerBehavior(val label: String) {
    DEFAULT("Default Behavior"),
    OPEN_ON_TAP("Open on Tap"),
    OPEN_ON_LONG_PRESS("Open on Long Press"),
    OPEN_BY_DOUBLE_TAP("Open by Double Tap")
}

enum class ShortcutSlotType {
    APPLICATION,
    BROADCAST_INTENT,
    CONTACT
}

enum class CapsuleMode(val title: String, val description: String) {
    PART_OF_CAMERA(
        "Capsule as Part of Camera",
        "Will have Dead Zone at the top of the Card. Android reserves this space for calling the notification center."
    ),
    INDEPENDENT(
        "Independent Capsule",
        "Capsule will appear under the statusbar. There are no problems with gestures."
    )
}

enum class MiniCapsuleDirection(val label: String) {
    CENTER("Center"),
    LEFT("Left"),
    RIGHT("Right")
}

enum class AppThemeMode(val label: String) {
    FOLLOW_SYSTEM("Follow the system"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class LongPressAction(val label: String) {
    AUTO_BRIGHTNESS("Automatic brightness"),
    VOLUME_MODE("Volume mode"),
    FLASHLIGHT("Flashlight"),
    SCREENSHOT("Screenshot"),
    LOCK_SCREEN("Lock Screen"),
    WIFI_WINDOW("Wi-fi Window"),
    VOLUME_WINDOW("Volume Window"),
    INTERNET_WINDOW("Internet Window"),
    LOCATION_SETTINGS("Location Settings"),
    BATTERY_SETTINGS("Battery Settings"),
    DISPLAY_SETTINGS("Display settings")
}

enum class UserCardType {
    SHORTCUTS,
    SLIDER,
    BARCODE
}

enum class BarcodeFormatType(val label: String) {
    CODE_128("Barcode (Code 128)"),
    QR_CODE("QR Code")
}

@JsonClass(generateAdapter = true)
data class ColorPalettePreset(
    val id: String,
    val primaryArgb: Long,
    val secondaryArgb: Long,
    val surfaceArgb: Long = 0xFF000000
)

val DefaultCapsulePalettes = listOf(
    ColorPalettePreset("cobalt", 0xFF60A5FA, 0xFF1D4ED8),
    ColorPalettePreset("sage", 0xFFA3C962, 0xFF4D6B22),
    ColorPalettePreset("sky", 0xFF7DD3FC, 0xFF0369A1),
    ColorPalettePreset("violet", 0xFFC4B5FD, 0xFF6D28D9),
    ColorPalettePreset("rose", 0xFFFDA4AF, 0xFFBE123C),
    ColorPalettePreset("amber", 0xFFFCD34D, 0xFFB45309),
    ColorPalettePreset("mint", 0xFF6EE7B7, 0xFF047857)
)

@JsonClass(generateAdapter = true)
data class CapsuleGeometry(
    val xOffsetDp: Float = 0f,
    val yOffsetDp: Float = 6f,
    val widthDp: Float = 112f,
    val heightDp: Float = 32f,
    val screenCornerRadiusDp: Float = 28f,
    val mode: CapsuleMode = CapsuleMode.PART_OF_CAMERA,
    val direction: MiniCapsuleDirection = MiniCapsuleDirection.CENTER,
    val backgroundArgb: Long = 0xFF000000
)

@JsonClass(generateAdapter = true)
data class MiniEventsConfig(
    val chargingStarted: Boolean = true,
    val chargingStopped: Boolean = true,
    val lowBatteryWarning: Boolean = true,
    val wifiConnected: Boolean = true,
    val wifiDisconnected: Boolean = true,
    val headphonesConnected: Boolean = true,
    val headphonesDisconnected: Boolean = true,
    val airplaneModeOn: Boolean = false,
    val airplaneModeOff: Boolean = false,
    val volumeModeChanged: Boolean = true,
    val brightnessModeChanged: Boolean = false,
    val usbMounted: Boolean = false,
    val usbUnmounted: Boolean = false,
    val deviceUnlock: Boolean = false,
    val thirdPartyPodBattery: Boolean = false
)

@JsonClass(generateAdapter = true)
data class PlayerControlConfig(
    val enabled: Boolean = true,
    val albumCoverShape: CapsuleShapeType = CapsuleShapeType.SCALLOPED_12,
    val buttonsShape: CapsuleShapeType = CapsuleShapeType.CIRCLE,
    val coverRingType: CoverRingType = CoverRingType.CLEAN,
    val showMediaApp: MediaAppDisplay = MediaAppDisplay.ICON,
    val cardBackgroundStyle: CardBackgroundStyle = CardBackgroundStyle.SOLID,
    val paletteId: String = "sage",
    val useCoverColors: Boolean = true,
    val vibration: Boolean = true,
    val showSlider: Boolean = true,
    val allowedMediaPackages: List<String> = emptyList(),
    // Collapsed pill custom settings
    val useCollapsedCustomSettings: Boolean = false,
    val collapsedAlbumShape: CapsuleShapeType = CapsuleShapeType.CIRCLE,
    val collapsedRightIcon: CollapsedRightIcon = CollapsedRightIcon.WAVEFORM,
    val collapsedPlayerIconShape: CapsuleShapeType = CapsuleShapeType.CIRCLE,
    val collapsedColorLeftId: String = "cobalt",
    val collapsedColorRightId: String = "sage"
)

@JsonClass(generateAdapter = true)
data class ProgressIndicatorConfig(
    val enabled: Boolean = true,
    val iconShape: CapsuleShapeType = CapsuleShapeType.ROUNDED_SQUARE,
    val iconType: IconTintType = IconTintType.THEMED,
    val adaptiveColorId: String = "cobalt",
    val progressColorId: String = "cobalt",
    val trackColorId: String = "sage",
    val vibration: Boolean = true,
    val allowedPackages: List<String> = listOf("com.android.vending", "org.telegram.messenger", "com.android.providers.downloads")
)

@JsonClass(generateAdapter = true)
data class ChargingIndicatorConfig(
    val enabled: Boolean = true,
    val adaptiveColorId: String = "mint",
    val progressColorId: String = "mint",
    val trackColorId: String = "cobalt",
    val leftIconIndex: Int = 0,
    val rightIconIndex: Int = 1,
    val vibration: Boolean = true,
    val useFahrenheit: Boolean = false
)

@JsonClass(generateAdapter = true)
data class DynamicCardsConfig(
    val playerControl: PlayerControlConfig = PlayerControlConfig(),
    val volumeControlEnabled: Boolean = true,
    val volumePaletteId: String = "cobalt",
    val progressIndicator: ProgressIndicatorConfig = ProgressIndicatorConfig(),
    val chargingIndicator: ChargingIndicatorConfig = ChargingIndicatorConfig(),
    val flashlightControlEnabled: Boolean = true,
    val timerStopwatchEnabled: Boolean = true
)

@JsonClass(generateAdapter = true)
data class ShortcutItem(
    val slotIndex: Int,
    val type: ShortcutSlotType = ShortcutSlotType.APPLICATION,
    val label: String,
    val targetValue: String
)

@JsonClass(generateAdapter = true)
data class UserCard(
    val id: String,
    val type: UserCardType,
    val title: String,
    // Shortcuts fields
    val shortcuts: List<ShortcutItem> = emptyList(),
    val iconShape: CapsuleShapeType = CapsuleShapeType.CIRCLE,
    val scale: Float = 1.0f,
    val iconType: IconTintType = IconTintType.DEFAULT,
    val adaptiveColorId: String = "sage",
    val collapseOnClick: Boolean = true,
    val triggerBehavior: ShortcutTriggerBehavior = ShortcutTriggerBehavior.DEFAULT,
    // Slider fields
    val sliderType: SliderType = SliderType.BRIGHTNESS,
    val maxBrightness: Int = 255,
    val sliderStyle: SliderStyle = SliderStyle.ANDROID_16,
    val sliderColorId: String = "sage",
    val sliderTrackColorId: String = "cobalt",
    val toggleAction: SliderToggleAction = SliderToggleAction.FLASHLIGHT,
    val toggleColorId: String = "sage",
    val toggleShape: CapsuleShapeType = CapsuleShapeType.CIRCLE,
    // Barcode fields
    val barcodeLabel: String = "Lidl",
    val barcodeData: String = "2948105739201",
    val barcodeFormat: BarcodeFormatType = BarcodeFormatType.CODE_128,
    val vibration: Boolean = true
)

@JsonClass(generateAdapter = true)
data class LongPressConfig(
    val enabled: Boolean = true,
    val action: LongPressAction = LongPressAction.FLASHLIGHT,
    val scrollTopOnLongPress: Boolean = false
)

@JsonClass(generateAdapter = true)
data class CapsuleSettings(
    val hasCompletedOnboarding: Boolean = false,
    val overlayMasterEnabled: Boolean = true,
    val geometry: CapsuleGeometry = CapsuleGeometry(),
    val miniEvents: MiniEventsConfig = MiniEventsConfig(),
    val dynamicCards: DynamicCardsConfig = DynamicCardsConfig(),
    val cards: List<UserCard> = emptyList(),
    val longPress: LongPressConfig = LongPressConfig(),
    val appTheme: AppThemeMode = AppThemeMode.FOLLOW_SYSTEM,
    val dynamicColor: Boolean = true
)
