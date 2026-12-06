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
    private const val STREAK_NOTIFICATION_ID = 1
    private const val INACTIVITY_NOTIFICATION_ID = 2

    fun createNotificationChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Daily Quiz Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Reminders for daily quiz streak and inactivity"
        }
        val manager = context.getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(channel)
    }

    fun sendDailyReminderNotification(context: Context, currentStreak: Int) {
        val bodyText = if (currentStreak > 0) {
            "Play a quiz with 80% accuracy today to keep your $currentStreak-day streak alive!"
        } else {
            "Start your daily quiz streak today! Complete a quiz with 80% accuracy!"
        }

        showNotification(
            context = context,
            notificationId = STREAK_NOTIFICATION_ID,
            title = "Don't lose your quiz streak!",
            bodyText = bodyText
        )
    }

    fun sendInactivityReminderNotification(context: Context) {
        showNotification(
            context = context,
            notificationId = INACTIVITY_NOTIFICATION_ID,
            title = "More quiz questions are waiting!",
            bodyText = "It's been a while since your last quiz. Come back and test your knowledge!"
        )
    }

    private fun showNotification(
        context: Context,
        notificationId: Int,
        title: String,
        bodyText: String
    ) {
        createNotificationChannel(context)

        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(bodyText)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
        }
    }
}
