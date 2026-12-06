package sk.stuba.fei.mobv.xtothg.semestralnezadanie.worker

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

object DailyReminderScheduler {

    var targetHour: Int? = null    // Set hour (0..23) or null
    var targetMinute: Int? = null   // Set minute (0..59) or null

    fun scheduleDailyReminder(context: Context) {
        val builder = PeriodicWorkRequestBuilder<DailyReminderWorker>(1, TimeUnit.DAYS)

        if (targetHour != null && targetMinute != null) {
            val now = LocalDateTime.now()
            var target = now.withHour(targetHour!!).withMinute(targetMinute!!).withSecond(0).withNano(0)
            if (now.isAfter(target) || now == target) {
                target = target.plusDays(1)
            }
            val delayMillis = Duration.between(now, target).toMillis()
            builder.setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
        }

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            DailyReminderWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            builder.build()
        )
    }
}
