package sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.usecase.streak

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuizResultEntity
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.repository.QuizLocalRepository
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.streak.StreakInfo
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class GetStreakUseCaseTest {

    private val useCase = GetStreakUseCase(repository = QuizLocalRepository(quizDao = FakeQuizDao()))
    private val zoneId = ZoneId.of("UTC")
    private val today = LocalDate.of(2026, 5, 10)

    private fun daysAgo(days: Long): LocalDate = today.minusDays(days)

    private fun createQuizResult(
        date: LocalDate,
        correctAnswers: Int = 8,
        totalQuestions: Int = 10,
        gameMode: String = "CLASSIC"
    ): QuizResultEntity {
        val timestamp = date.atStartOfDay(zoneId).toInstant().toEpochMilli()
        return QuizResultEntity(
            id = 0,
            timestamp = timestamp,
            category = "General Knowledge",
            difficulty = "EASY",
            gameMode = gameMode,
            durationSeconds = 60,
            totalQuestions = totalQuestions,
            correctAnswers = correctAnswers,
            incorrectAnswers = totalQuestions - correctAnswers
        )
    }

    @Test
    fun calculateStreak_emptyList_returnsZeroStreak() {
        val result = useCase.calculateStreak(emptyList(), zoneId, today)
        assertEquals(0, result.currentStreak)
        assertFalse(result.isCompletedToday)
    }

    @Test
    fun calculateStreak_playedTodayWithHighAccuracy_returnsStreakOneCompletedToday() {
        val results = listOf(createQuizResult(daysAgo(0), correctAnswers = 8, totalQuestions = 10)) // 80%
        val streakInfo = useCase.calculateStreak(results, zoneId, today)

        assertEquals(1, streakInfo.currentStreak)
        assertTrue(streakInfo.isCompletedToday)
    }

    @Test
    fun calculateStreak_playedTodayWithLowAccuracy_returnsStreakZero() {
        val results = listOf(createQuizResult(daysAgo(0), correctAnswers = 7, totalQuestions = 10)) // 70% < 80%
        val streakInfo = useCase.calculateStreak(results, zoneId, today)

        assertEquals(0, streakInfo.currentStreak)
        assertFalse(streakInfo.isCompletedToday)
    }

    @Test
    fun calculateStreak_consecutiveThreeDaysIncludingToday_returnsStreakThreeCompletedToday() {
        val results = listOf(
            createQuizResult(daysAgo(0)),
            createQuizResult(daysAgo(1)),
            createQuizResult(daysAgo(2))
        )
        val streakInfo = useCase.calculateStreak(results, zoneId, today)

        assertEquals(3, streakInfo.currentStreak)
        assertTrue(streakInfo.isCompletedToday)
    }

    @Test
    fun calculateStreak_consecutiveThreeDaysEndingYesterday_returnsStreakThreeNotCompletedToday() {
        val results = listOf(
            createQuizResult(daysAgo(1)),
            createQuizResult(daysAgo(2)),
            createQuizResult(daysAgo(3))
        )
        val streakInfo = useCase.calculateStreak(results, zoneId, today)

        assertEquals(3, streakInfo.currentStreak)
        assertFalse(streakInfo.isCompletedToday)
    }

    @Test
    fun calculateStreak_missedYesterday_resetsStreakToZero() {
        val results = listOf(
            createQuizResult(daysAgo(2)), // Missed yesterday (daysAgo(1))
            createQuizResult(daysAgo(3))
        )
        val streakInfo = useCase.calculateStreak(results, zoneId, today)

        assertEquals(0, streakInfo.currentStreak)
        assertFalse(streakInfo.isCompletedToday)
    }

    @Test
    fun calculateStreak_missedYesterdayButPlayedToday_startsNewStreakOne() {
        val results = listOf(
            createQuizResult(daysAgo(0)),
            createQuizResult(daysAgo(2)), // Missed yesterday (daysAgo(1))
            createQuizResult(daysAgo(3))
        )
        val streakInfo = useCase.calculateStreak(results, zoneId, today)

        assertEquals(1, streakInfo.currentStreak)
        assertTrue(streakInfo.isCompletedToday)
    }

    @Test
    fun calculateStreak_multipleGamesOnSameDay_countsAsOneDayInStreak() {
        val results = listOf(
            createQuizResult(daysAgo(0), correctAnswers = 9),
            createQuizResult(daysAgo(0), correctAnswers = 10),
            createQuizResult(daysAgo(1), correctAnswers = 8)
        )
        val streakInfo = useCase.calculateStreak(results, zoneId, today)

        assertEquals(2, streakInfo.currentStreak)
        assertTrue(streakInfo.isCompletedToday)
    }

    @Test
    fun calculateStreak_marathonWithFewerThan4QuestionsOrLowAccuracy_doesNotQualify() {
        val results = listOf(
            createQuizResult(daysAgo(0), correctAnswers = 3, totalQuestions = 3, gameMode = "MARATHON"), // 100% but < 4 questions
            createQuizResult(daysAgo(0), correctAnswers = 3, totalQuestions = 4, gameMode = "MARATHON")  // 75% < 80%
        )
        val streakInfo = useCase.calculateStreak(results, zoneId, today)

        assertEquals(0, streakInfo.currentStreak)
        assertFalse(streakInfo.isCompletedToday)
    }

    @Test
    fun calculateStreak_marathonWith4OrMoreQuestionsAnd80Percent_qualifies() {
        val earlyFinish = listOf(
            createQuizResult(daysAgo(0), correctAnswers = 4, totalQuestions = 4, gameMode = "MARATHON") // 100% and >= 4
        )
        val missedFifth = listOf(
            createQuizResult(daysAgo(0), correctAnswers = 4, totalQuestions = 5, gameMode = "MARATHON") // 80% and >= 4
        )

        val earlyFinishStreak = useCase.calculateStreak(earlyFinish, zoneId, today)
        val missedFifthStreak = useCase.calculateStreak(missedFifth, zoneId, today)

        assertEquals(1, earlyFinishStreak.currentStreak)
        assertTrue(earlyFinishStreak.isCompletedToday)
        assertEquals(1, missedFifthStreak.currentStreak)
        assertTrue(missedFifthStreak.isCompletedToday)
    }
    @Test
    fun streakFlow_refreshesAtMidnightAndResetsAfterMissedDay_withoutDatabaseChanges() = runTest {
        val repository = QuizLocalRepository(FakeQuizDao(listOf(createQuizResult(today))))
        val useCase = GetStreakUseCase(repository)
        val start = today.atTime(23, 59, 59).atZone(zoneId).toInstant()
        val clock = SchedulerClock(testScheduler, start, zoneId)
        val states = mutableListOf<StreakInfo>()

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            useCase(zoneId = zoneId, clock = clock).toList(states)
        }
        runCurrent()
        assertTrue(states.last().isCompletedToday)
        assertEquals(1, states.last().currentStreak)

        advanceTimeBy(1_000)
        runCurrent()
        assertFalse(states.last().isCompletedToday)
        assertEquals(1, states.last().currentStreak)

        advanceTimeBy(86_400_000)
        runCurrent()
        assertFalse(states.last().isCompletedToday)
        assertEquals(0, states.last().currentStreak)
    }
}

private class SchedulerClock(
    private val scheduler: TestCoroutineScheduler,
    private val start: Instant,
    private val zoneId: ZoneId
) : Clock() {
    override fun instant(): Instant = start.plusMillis(scheduler.currentTime)
    override fun getZone(): ZoneId = zoneId
    override fun withZone(zone: ZoneId): Clock = SchedulerClock(scheduler, start, zone)
}

private class FakeQuizDao(
    private val results: List<QuizResultEntity> = emptyList()
) : sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.dao.QuizDao {
    override suspend fun insertQuizResult(quizResult: QuizResultEntity): Long = 0
    override suspend fun insertQuestionAnswers(answers: List<sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuestionAnswerEntity>) {}
    override fun getAllQuizResultsWithAnswers() = kotlinx.coroutines.flow.flowOf(
        results.map { sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuizResultWithAnswers(it, emptyList()) }
    )
    override fun getQuizResultWithAnswersById(id: Long) = kotlinx.coroutines.flow.flowOf(null)
    override fun getQuizResultsSortedByScore() = kotlinx.coroutines.flow.flowOf(emptyList<sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuizResultWithAnswers>())
    override fun getQuizResultsSortedByDuration() = kotlinx.coroutines.flow.flowOf(emptyList<sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuizResultWithAnswers>())
    override suspend fun getMarathonPersonalBestScoreOnce(): Int? = null
    override fun getMarathonPersonalBestResult() = kotlinx.coroutines.flow.flowOf(null)
    override suspend fun deleteQuizResultById(id: Long) {}
    override suspend fun clearAllHistory() {}
}
