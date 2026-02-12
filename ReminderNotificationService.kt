package com.onetouchreminder.app.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.onetouchreminder.app.MainActivity
import com.onetouchreminder.app.R
import com.onetouchreminder.app.data.Reminder
import kotlinx.coroutines.*

class ReminderNotificationService : Service() {
    private val scope = CoroutineScope(Dispatchers.Main + Job())
    private lateinit var voiceManager: VoiceManager
    private var mediaPlayer: MediaPlayer? = null
    private val handler = Handler(Looper.getMainLooper())
    private val repeatReminderRunnable = mutableMapOf<Int, Runnable>()

    companion object {
        const val REPEAT_INTERVAL_MS = 60000L // 1 minute
        const val CHANNEL_ID = "reminder_notification"
        const val NOTIFICATION_ID = 1
        const val ACTION_START = "com.onetouchreminder.action.START"
        const val ACTION_STOP = "com.onetouchreminder.action.STOP"
        const val ACTION_DONE = "com.onetouchreminder.action.DONE"
        const val ACTION_SNOOZE = "com.onetouchreminder.action.SNOOZE"
        const val EXTRA_REMINDER = "reminder"
    }

    override fun onCreate() {
        super.onCreate()
        voiceManager = VoiceManager(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val reminder = intent?.getParcelableExtra<Reminder>(EXTRA_REMINDER)
        
        when (intent?.action) {
            ACTION_START -> reminder?.let { startReminderNotification(it) }
            ACTION_STOP -> reminder?.let { stopReminder(it) }
            ACTION_DONE -> reminder?.let { handleDone(it) }
            ACTION_SNOOZE -> reminder?.let { handleSnooze(it) }
        }

        return START_STICKY
    }

    private fun startReminderNotification(reminder: Reminder) {
        playRingtone()
        showNotification(reminder)
        voiceManager.speakReminder(reminder.description, reminder.language)
        
        // Schedule repeat
        scheduleRepeat(reminder)
    }

    private fun showNotification(reminder: Reminder) {
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra(EXTRA_REMINDER, reminder)
        }

        val pendingIntent = PendingIntent.getActivity(
            this, reminder.id,
            intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val doneIntent = Intent(this, ReminderNotificationService::class.java).apply {
            action = ACTION_DONE
            putExtra(EXTRA_REMINDER, reminder)
        }
        val donePendingIntent = PendingIntent.getService(
            this, reminder.id + 1000,
            doneIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(this, ReminderNotificationService::class.java).apply {
            action = ACTION_SNOOZE
            putExtra(EXTRA_REMINDER, reminder)
        }
        val snoozePendingIntent = PendingIntent.getService(
            this, reminder.id + 2000,
            snoozeIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(reminder.title)
            .setContentText(reminder.description)
            .setContentIntent(pendingIntent)
            .setAutoCancel(false)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setFullScreenIntent(pendingIntent, true)
            .addAction(R.drawable.ic_done, "Done", donePendingIntent)
            .addAction(R.drawable.ic_snooze, "Snooze", snoozePendingIntent)
            .setColor(0xFF6C63FF.toInt())
            .build()

        startForeground(NOTIFICATION_ID, notification)
    }

    private fun playRingtone() {
        try {
            val ringtoneUri = RingtoneManager.getDefaultRingtoneUri(
                this, RingtoneManager.TYPE_ALARM
            )
            mediaPlayer = MediaPlayer.create(this, ringtoneUri).apply {
                setVolume(1.0f, 1.0f)
                start()
            }

            // Stop ringtone after 3 seconds
            handler.postDelayed({
                mediaPlayer?.stop()
                mediaPlayer?.release()
                mediaPlayer = null
            }, 3000)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun scheduleRepeat(reminder: Reminder) {
        val repeatRunnable = object : Runnable {
            override fun run() {
                if (voiceManager.voiceState.value != VoiceState.Speaking) {
                    playRingtone()
                    voiceManager.speakReminder(reminder.description, reminder.language)
                }
                handler.postDelayed(this, REPEAT_INTERVAL_MS)
            }
        }

        repeatReminderRunnable[reminder.id] = repeatRunnable
        handler.postDelayed(repeatRunnable, REPEAT_INTERVAL_MS)
    }

    private fun stopReminder(reminder: Reminder) {
        voiceManager.stopSpeaking()
        mediaPlayer?.stop()
        mediaPlayer?.release()

        repeatReminderRunnable[reminder.id]?.let {
            handler.removeCallbacks(it)
            repeatReminderRunnable.remove(reminder.id)
        }

        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun handleDone(reminder: Reminder) {
        stopReminder(reminder)
        // Mark as completed in database
        scope.launch {
            // Update reminder in database
        }
    }

    private fun handleSnooze(reminder: Reminder) {
        stopReminder(reminder)
        // Reschedule after snooze time (e.g., 5 minutes)
        val snoozedTime = System.currentTimeMillis() + (5 * 60 * 1000) // 5 minutes
        // Schedule next notification
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "One Touch Reminder notifications"
                enableVibration(true)
                setShowBadge(true)
            }

            val notificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        voiceManager.shutdown()
        mediaPlayer?.release()
        handler.removeCallbacksAndMessages(null)
        scope.cancel()
    }
}
