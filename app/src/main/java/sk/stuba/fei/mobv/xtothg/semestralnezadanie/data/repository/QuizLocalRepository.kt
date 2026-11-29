package sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.repository

import kotlinx.coroutines.flow.Flow
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.dao.QuizDao
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuestionAnswerEntity
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuizResultEntity
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuizResultWithAnswers
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuizLocalRepository @Inject constructor(
    private val quizDao: QuizDao
) {
    suspend fun saveQuizResult(
        quizResult: QuizResultEntity,
        answers: List<QuestionAnswerEntity>
    ): Long {
        return quizDao.insertFullQuizResult(quizResult, answers)
    }

    fun getAllQuizResultsWithAnswers(): Flow<List<QuizResultWithAnswers>> {
        return quizDao.getAllQuizResultsWithAnswers()
    }

    fun getQuizResultWithAnswersById(id: Long): Flow<QuizResultWithAnswers?> {
        return quizDao.getQuizResultWithAnswersById(id)
    }

    fun getQuizResultsSortedByScore(): Flow<List<QuizResultWithAnswers>> {
        return quizDao.getQuizResultsSortedByScore()
    }

    fun getQuizResultsSortedByDuration(): Flow<List<QuizResultWithAnswers>> {
        return quizDao.getQuizResultsSortedByDuration()
    }

    suspend fun getMarathonPersonalBestScoreOnce(): Int? {
        return quizDao.getMarathonPersonalBestScoreOnce()
    }

    fun getMarathonPersonalBestResult(): Flow<QuizResultEntity?> {
        return quizDao.getMarathonPersonalBestResult()
    }

    suspend fun deleteQuizResultById(id: Long) {
        quizDao.deleteQuizResultById(id)
    }

    suspend fun clearAllHistory() {
        quizDao.clearAllHistory()
    }
}
