package sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Transaction
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuestionAnswerEntity
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuizResultEntity

@Dao
interface QuizDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizResult(quizResult: QuizResultEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestionAnswers(answers: List<QuestionAnswerEntity>)

    @Transaction
    suspend fun insertFullQuizResult(
        quizResult: QuizResultEntity,
        answers: List<QuestionAnswerEntity>
    ): Long {
        val resultId = insertQuizResult(quizResult)
        val answersWithId = answers.map { it.copy(quizResultId = resultId) }
        insertQuestionAnswers(answersWithId)
        return resultId
    }
}
