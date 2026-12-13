package com.example.service

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MaterialCapsuleNotificationService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaSessionManager: MediaSessionManager? = null
    private var activeController: MediaController? = null
    private var positionTickerJob: Job? = null

    private val sessionsListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        attachController(selectPrimaryController(controllers.orEmpty()))
    }

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            publishMediaState()
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            publishMediaState()
        }

        override fun onSessionDestroyed() {
            activeController = null
            CapsuleRuntimeBus.updateMediaState(LiveMediaState(isActive = false))
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        CapsuleRuntimeBus.setNotificationListenerConnected(true)
        CapsuleRuntimeBus.mediaTransportCallback = object : CapsuleRuntimeBus.MediaTransportCallback {
            override fun playPause() {
                val ctrl = activeController ?: return
                val playing = ctrl.playbackState?.state == PlaybackState.STATE_PLAYING
                if (playing) ctrl.transportControls.pause() else ctrl.transportControls.play()
            }

            override fun skipNext() {
                activeController?.transportControls?.skipToNext()
            }

            override fun skipPrevious() {
                activeController?.transportControls?.skipToPrevious()
            }

            override fun seekTo(positionMs: Long) {
                activeController?.transportControls?.seekTo(positionMs)
            }

            override fun openCurrentMediaApp() {
                val pkg = activeController?.packageName ?: return
                val intent = packageManager.getLaunchIntentForPackage(pkg) ?: return
                intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            }
        }

        runCatching {
            val mgr = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
            mediaSessionManager = mgr
            val component = ComponentName(this, MaterialCapsuleNotificationService::class.java)
            mgr?.addOnActiveSessionsChangedListener(sessionsListener, component, Handler(Looper.getMainLooper()))
            val initial = mgr?.getActiveSessions(component).orEmpty()
            attachController(selectPrimaryController(initial))
        }
        startPositionTicker()
        scanExistingNotifications()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        CapsuleRuntimeBus.setNotificationListenerConnected(false)
        CapsuleRuntimeBus.mediaTransportCallback = null
        positionTickerJob?.cancel()
        runCatching {
            activeController?.unregisterCallback(controllerCallback)
            mediaSessionManager?.removeOnActiveSessionsChangedListener(sessionsListener)
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        handleProgressNotification(sbn)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        sbn ?: return
        if (CapsuleRuntimeBus.progressState.value.packageName == sbn.packageName) {
            CapsuleRuntimeBus.updateProgressState(LiveProgressState(isActive = false))
        }
        if (sbn.packageName.contains("deskclock") || sbn.packageName.contains("clock")) {
            CapsuleRuntimeBus.updateTimerState(LiveTimerState(isActive = false))
        }
    }

    private fun scanExistingNotifications() {
        runCatching {
            activeNotifications?.forEach { handleProgressNotification(it) }
        }
    }

    private fun handleProgressNotification(sbn: StatusBarNotification) {
        val extras = sbn.notification.extras ?: return
        val max = extras.getInt(Notification.EXTRA_PROGRESS_MAX, 0)
        val progress = extras.getInt(Notification.EXTRA_PROGRESS, 0)
        val indeterminate = extras.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE, false)
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val appLabel = runCatching {
            val appInfo = packageManager.getApplicationInfo(sbn.packageName, 0)
            packageManager.getApplicationLabel(appInfo).toString()
        }.getOrDefault(sbn.packageName)

        if (max > 0 || indeterminate) {
            CapsuleRuntimeBus.updateProgressState(
                LiveProgressState(
                    isActive = true,
                    packageName = sbn.packageName,
                    appName = appLabel,
                    title = title.ifBlank { appLabel },
                    subtitle = text,
                    progress = progress,
                    maxProgress = max.coerceAtLeast(1),
                    isIndeterminate = indeterminate
                )
            )
        } else if ((sbn.packageName.contains("clock") || sbn.notification.category == Notification.CATEGORY_ALARM) && sbn.isOngoing) {
            CapsuleRuntimeBus.updateTimerState(
                LiveTimerState(
                    isActive = true,
                    title = title.ifBlank { "Timer" },
                    remainingText = text.ifBlank { "Running" },
                    isPaused = false
                )
            )
        }
    }

    private fun selectPrimaryController(controllers: List<MediaController>): MediaController? {
        return controllers.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers.firstOrNull {
            val state = it.playbackState?.state
            state == PlaybackState.STATE_PAUSED || state == PlaybackState.STATE_BUFFERING
        } ?: controllers.firstOrNull()
    }

    private fun attachController(controller: MediaController?) {
        if (activeController?.sessionToken == controller?.sessionToken) {
            publishMediaState()
            return
        }
        activeController?.unregisterCallback(controllerCallback)
        activeController = controller
        activeController?.registerCallback(controllerCallback)
        publishMediaState()
    }

    private fun publishMediaState() {
        val ctrl = activeController
        if (ctrl == null) {
            CapsuleRuntimeBus.updateMediaState(LiveMediaState(isActive = false))
            return
        }
        val meta = ctrl.metadata
        val playback = ctrl.playbackState
        val stateCode = playback?.state ?: PlaybackState.STATE_NONE
        val isActive = stateCode != PlaybackState.STATE_NONE && stateCode != PlaybackState.STATE_STOPPED
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: ""
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: ""
        val album = meta?.getString(MediaMetadata.METADATA_KEY_ALBUM) ?: ""
        val duration = meta?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L
        val art: Bitmap? = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
        val appName = runCatching {
            val info = packageManager.getApplicationInfo(ctrl.packageName, 0)
            packageManager.getApplicationLabel(info).toString()
        }.getOrDefault(ctrl.packageName)

        val accentColor = art?.let { extractDominantAccent(it) }

        CapsuleRuntimeBus.updateMediaState(
            LiveMediaState(
                isActive = isActive && title.isNotBlank(),
                isPlaying = stateCode == PlaybackState.STATE_PLAYING,
                title = title,
                artist = artist,
                album = album,
                packageName = ctrl.packageName,
                appName = appName,
                positionMs = playback?.position ?: 0L,
                durationMs = duration,
                albumArt = art,
                coverAccentArgb = accentColor
            )
        )
    }

    private fun startPositionTicker() {
        positionTickerJob?.cancel()
        positionTickerJob = serviceScope.launch {
            while (isActive) {
                delay(1000L)
                val ctrl = activeController ?: continue
                val pb = ctrl.playbackState ?: continue
                if (pb.state == PlaybackState.STATE_PLAYING) {
                    val current = CapsuleRuntimeBus.mediaState.value
                    if (current.isActive) {
                        CapsuleRuntimeBus.updateMediaState(current.copy(positionMs = pb.position))
                    }
                }
            }
        }
    }

    private fun extractDominantAccent(bitmap: Bitmap): Long {
        val scaled = Bitmap.createScaledBitmap(bitmap, 8, 8, true)
        var rSum = 0L
        var gSum = 0L
        var bSum = 0L
        var count = 0
        for (x in 0 until scaled.width) {
            for (y in 0 until scaled.height) {
                val pixel = scaled.getPixel(x, y)
                val r = (pixel shr 16) and 0xFF
                val g = (pixel shr 8) and 0xFF
                val b = pixel and 0xFF
                if (r + g + b > 70) {
                    rSum += r
                    gSum += g
                    bSum += b
                    count++
                }
            }
        }
        if (count == 0) return 0xFF60A5FA
        val r = (rSum / count).coerceIn(60, 245)
        val g = (gSum / count).coerceIn(60, 245)
        val b = (bSum / count).coerceIn(60, 245)
        return (0xFFL shl 24) or (r shl 16) or (g shl 8) or b
    }
}
