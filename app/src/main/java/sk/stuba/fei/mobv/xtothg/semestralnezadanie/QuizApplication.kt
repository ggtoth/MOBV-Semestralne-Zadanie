package sk.stuba.fei.mobv.xtothg.semestralnezadanie

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.util.NotificationHelper
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.worker.DailyReminderScheduler

@HiltAndroidApp
class QuizApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
        DailyReminderScheduler.scheduleDailyReminder(this)
    }
}
