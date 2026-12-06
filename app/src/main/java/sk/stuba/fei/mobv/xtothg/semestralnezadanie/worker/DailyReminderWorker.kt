package sk.stuba.fei.mobv.xtothg.semestralnezadanie.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.datastore.UserPreferencesRepository
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.usecase.streak.GetStreakUseCase
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.util.NotificationHelper
import java.util.concurrent.TimeUnit

class DailyReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface WorkerEntryPoint {
        fun getStreakUseCase(): GetStreakUseCase
        fun userPreferencesRepository(): UserPreferencesRepository
    }

    override suspend fun doWork(): Result {
        return try {
            val entryPoint = EntryPointAccessors.fromApplication(
                applicationContext,
                WorkerEntryPoint::class.java
            )
            val getStreakUseCase = entryPoint.getStreakUseCase()
            val userPreferencesRepository = entryPoint.userPreferencesRepository()

            val lastActiveTimestamp = userPreferencesRepository.lastActiveTimestampFlow.first()
            val isInactiveLong = lastActiveTimestamp != null &&
                (System.currentTimeMillis() - lastActiveTimestamp) >= INACTIVITY_THRESHOLD_MILLIS

            if (isInactiveLong) {
                NotificationHelper.sendInactivityReminderNotification(applicationContext)
            } else {
                val streakInfo = getStreakUseCase().first()
                if (!streakInfo.isCompletedToday) {
                    NotificationHelper.sendDailyReminderNotification(
                        context = applicationContext,
                        currentStreak = streakInfo.currentStreak
                    )
                }
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        const val WORK_NAME = "daily_quiz_reminder_work"
        private val INACTIVITY_THRESHOLD_MILLIS = TimeUnit.DAYS.toMillis(3)
    }
}
