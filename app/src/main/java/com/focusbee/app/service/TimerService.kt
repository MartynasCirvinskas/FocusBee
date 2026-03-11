package com.focusbee.app.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.focusbee.app.MainActivity
import com.focusbee.app.R

class TimerService : Service() {

    companion object {
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"
        const val EXTRA_PHASE = "EXTRA_PHASE"
        const val EXTRA_TIME_MS = "EXTRA_TIME_MS"
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "focusbee_timer"
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val phase = intent.getStringExtra(EXTRA_PHASE) ?: "FOCUS"
                val timeMs = intent.getLongExtra(EXTRA_TIME_MS, 0L)
                val timeStr = formatTime(timeMs)
                val phaseLabel = phase.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }
                showNotification(phaseLabel, timeStr)
            }
            ACTION_STOP -> {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private fun showNotification(phase: String, time: String) {
        val tapIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("🐝 FocusBee — $phase")
            .setContentText("$time remaining")
            .setSmallIcon(R.drawable.ic_notification)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setSilent(true)
            .build()

        startForeground(NOTIFICATION_ID, notification)
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "FocusBee Timer",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Shows active focus/break timer"
            setShowBadge(false)
        }
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(channel)
    }

    private fun formatTime(ms: Long): String {
        val totalSeconds = ms / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }
}
