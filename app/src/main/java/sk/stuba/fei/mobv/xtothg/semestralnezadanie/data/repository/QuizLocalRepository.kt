package sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.repository

import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.dao.QuizDao
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuestionAnswerEntity
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuizResultEntity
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
}
