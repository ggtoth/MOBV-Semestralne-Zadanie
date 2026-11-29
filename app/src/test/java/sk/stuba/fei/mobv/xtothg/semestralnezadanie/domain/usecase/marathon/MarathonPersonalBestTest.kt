package sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.usecase.marathon

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.dao.QuizDao
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuestionAnswerEntity
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuizResultEntity
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuizResultWithAnswers
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.repository.QuizLocalRepository

class MarathonPersonalBestTest {

    private val fakeDao = FakeMarathonDao()
    private val repository = QuizLocalRepository(quizDao = fakeDao)

    @Test
    fun getMarathonPersonalBest_emptyDatabase_returnsNull() = runBlocking {
        val bestScore = repository.getMarathonPersonalBestScoreOnce()
        val bestResult = repository.getMarathonPersonalBestResult().first()

        assertNull(bestScore)
        assertNull(bestResult)
    }

    @Test
    fun getMarathonPersonalBest_returnsHighestMarathonScore() = runBlocking {
        fakeDao.marathonResults.add(
            QuizResultEntity(id = 1, category = "Math", difficulty = "EASY", gameMode = "MARATHON", durationSeconds = 120, totalQuestions = 15, correctAnswers = 14, incorrectAnswers = 1)
        )
        fakeDao.marathonResults.add(
            QuizResultEntity(id = 2, category = "History", difficulty = "HARD", gameMode = "MARATHON", durationSeconds = 200, totalQuestions = 25, correctAnswers = 24, incorrectAnswers = 1)
        )

        val bestScore = repository.getMarathonPersonalBestScoreOnce()
        val bestResult = repository.getMarathonPersonalBestResult().first()

        assertEquals(24, bestScore)
        assertEquals(2L, bestResult?.id)
        assertEquals("History", bestResult?.category)
    }
}

private class FakeMarathonDao : QuizDao {
    val marathonResults = mutableListOf<QuizResultEntity>()

    override suspend fun insertQuizResult(quizResult: QuizResultEntity): Long = quizResult.id
    override suspend fun insertQuestionAnswers(answers: List<QuestionAnswerEntity>) {}

    override fun getAllQuizResultsWithAnswers() = flowOf(emptyList<QuizResultWithAnswers>())
    override fun getQuizResultWithAnswersById(id: Long) = flowOf(null)
    override fun getQuizResultsSortedByScore() = flowOf(emptyList<QuizResultWithAnswers>())
    override fun getQuizResultsSortedByDuration() = flowOf(emptyList<QuizResultWithAnswers>())

    override suspend fun getMarathonPersonalBestScoreOnce(): Int? {
        return marathonResults.maxOfOrNull { it.correctAnswers }
    }

    override fun getMarathonPersonalBestResult(): kotlinx.coroutines.flow.Flow<QuizResultEntity?> {
        return flowOf(marathonResults.maxByOrNull { it.correctAnswers })
    }

    override suspend fun deleteQuizResultById(id: Long) {}
    override suspend fun clearAllHistory() {}
}
