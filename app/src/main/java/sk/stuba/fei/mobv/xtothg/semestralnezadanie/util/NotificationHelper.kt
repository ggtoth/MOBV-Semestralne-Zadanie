package sk.stuba.fei.mobv.xtothg.semestralnezadanie.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.MainActivity
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.R

object NotificationHelper {

    private const val CHANNEL_ID = "quiz_daily_reminder_channel"
    private const val NOTIFICATION_ID = 1

    fun createNotificationChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Daily Quiz Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Reminder to complete your daily quiz and maintain your daily streak"
        }
        val manager = context.getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(channel)
    }

    fun sendDailyReminderNotification(context: Context, currentStreak: Int) {
        createNotificationChannel(context)

        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val bodyText = if (currentStreak > 0) {
            "Play a quiz with 80% accuracy today to keep your $currentStreak-day streak alive!"
        } else {
            "Start your daily quiz streak today! Complete a quiz with 80% accuracy!"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Don't lose your quiz streak!")
            .setContentText(bodyText)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
        }
    }
}
