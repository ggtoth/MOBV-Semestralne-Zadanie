package sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.usecase.streak

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuizResultEntity
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.qualifiesForStreak
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.repository.QuizLocalRepository
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.streak.StreakInfo
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GetStreakUseCase @Inject constructor(
    private val repository: QuizLocalRepository
) {
    operator fun invoke(
        zoneId: ZoneId = ZoneOffset.UTC,
        today: LocalDate? = null,
        clock: Clock = Clock.system(zoneId)
    ): Flow<StreakInfo> {
        val dates = if (today != null) flowOf(today) else currentDateFlow(zoneId, clock)
        return combine(repository.getAllQuizResultsWithAnswers(), dates) { resultsWithAnswers, date ->
            calculateStreak(
                results = resultsWithAnswers.map { it.quizResult },
                zoneId = zoneId,
                today = date
            )
        }
    }

    private fun currentDateFlow(zoneId: ZoneId, clock: Clock): Flow<LocalDate> = flow {
        while (true) {
            val now = clock.instant()
            val date = now.atZone(zoneId).toLocalDate()
            emit(date)
            val nextMidnight = date.plusDays(1).atStartOfDay(zoneId).toInstant()
            delay(Duration.between(now, nextMidnight).toMillis().coerceAtLeast(1L))
        }
    }

    fun calculateStreak(
        results: List<QuizResultEntity>,
        zoneId: ZoneId = ZoneOffset.UTC,
        today: LocalDate = LocalDate.now(zoneId)
    ): StreakInfo {
        // Filter for valid quiz results stored in Room DB qualifying for streak in UTC calendar dates
        val validDates = results
            .filter { it.qualifiesForStreak }
            .map { Instant.ofEpochMilli(it.timestamp).atZone(zoneId).toLocalDate() }
            .toSet()

        val yesterday = today.minusDays(1)

        val isCompletedToday = validDates.contains(today)
        val isCompletedYesterday = validDates.contains(yesterday)

        val startDate: LocalDate? = when {
            isCompletedToday -> today
            isCompletedYesterday -> yesterday
            else -> null
        }

        if (startDate == null) {
            return StreakInfo(
                currentStreak = 0,
                isCompletedToday = false
            )
        }

        var streakCount = 0
        var checkDate: LocalDate = startDate
        while (validDates.contains(checkDate)) {
            streakCount++
            checkDate = checkDate.minusDays(1)
        }

        return StreakInfo(
            currentStreak = streakCount,
            isCompletedToday = isCompletedToday
        )
    }
}
