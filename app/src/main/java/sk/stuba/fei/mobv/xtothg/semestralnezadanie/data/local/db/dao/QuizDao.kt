package sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuestionAnswerEntity
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuizResultEntity
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuizResultWithAnswers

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

    @Transaction
    @Query("SELECT * FROM quiz_results ORDER BY timestamp DESC")
    fun getAllQuizResultsWithAnswers(): Flow<List<QuizResultWithAnswers>>

    @Transaction
    @Query("SELECT * FROM quiz_results WHERE id = :id")
    fun getQuizResultWithAnswersById(id: Long): Flow<QuizResultWithAnswers?>

    @Transaction
    @Query("SELECT * FROM quiz_results ORDER BY correctAnswers DESC, durationSeconds ASC")
    fun getQuizResultsSortedByScore(): Flow<List<QuizResultWithAnswers>>

    @Transaction
    @Query("SELECT * FROM quiz_results ORDER BY durationSeconds ASC")
    fun getQuizResultsSortedByDuration(): Flow<List<QuizResultWithAnswers>>

    @Query("SELECT MAX(correctAnswers) FROM quiz_results WHERE gameMode = 'MARATHON'")
    suspend fun getMarathonPersonalBestScoreOnce(): Int?

    @Query("SELECT * FROM quiz_results WHERE gameMode = 'MARATHON' ORDER BY correctAnswers DESC, durationSeconds ASC LIMIT 1")
    fun getMarathonPersonalBestResult(): Flow<QuizResultEntity?>

    @Query("DELETE FROM quiz_results WHERE id = :id")
    suspend fun deleteQuizResultById(id: Long)

    @Query("DELETE FROM quiz_results")
    suspend fun clearAllHistory()
}
