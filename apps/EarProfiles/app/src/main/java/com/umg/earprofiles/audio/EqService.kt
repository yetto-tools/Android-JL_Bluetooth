package com.umg.earprofiles.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder

/**
 * Keeps the phone equalizer working when the app UI is closed.
 *
 * The Equalizer effect belongs to the app process. A foreground service keeps that process
 * running, and if the system restarts it, [EqStore] gives back the last confirmed gains.
 */
class EqService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Must be called right away after a startForegroundService request.
        createChannel()
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        if (intent?.action == ACTION_STOP) {
            EqStore.clear()
            PhoneEqualizer.release()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        PhoneEqualizer.start()
        EqStore.load()?.let { saved ->
            PhoneEqualizer.applyGains(saved)
            PhoneEqualizer.keep()
        }
        EqStore.loadLayout()
            ?.let { name -> SpeakerLayout.Layout.entries.firstOrNull { it.name == name } }
            ?.let { SpeakerLayout.restore(it) }
        return START_STICKY
    }

    @Suppress("DEPRECATION")
    private fun buildNotification(): Notification {
        val stopIntent = PendingIntent.getService(
            this, 0,
            Intent(this, EqService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE
        )
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, CHANNEL_ID)
        else Notification.Builder(this)
        return builder
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle("EarProfiles equalizer is on")
            .setContentText("Changes stay active while this notification is shown")
            .setOngoing(true)
            .addAction(Notification.Action.Builder(0, "Turn off", stopIntent).build())
            .build()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT < 26) return
        val channel = NotificationChannel(CHANNEL_ID, "Equalizer", NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    companion object {
        const val ACTION_STOP = "com.umg.earprofiles.action.EQ_STOP"
        private const val CHANNEL_ID = "eq_service"
        private const val NOTIFICATION_ID = 1

        /**
         * Starts the service when there is an equalizer to keep. Android may refuse to start a
         * foreground service from the background; in that case the next UI action starts it.
         */
        fun start(context: Context) {
            if (EqStore.load() == null) return
            try {
                val intent = Intent(context, EqService::class.java)
                if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(intent)
                else context.startService(intent)
            } catch (e: IllegalStateException) {
                // Not allowed in the background on this Android version.
            }
        }
    }
}
