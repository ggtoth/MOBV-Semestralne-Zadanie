package sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "question_answers",
    foreignKeys = [
        ForeignKey(
            entity = QuizResultEntity::class,
            parentColumns = ["id"],
            childColumns = ["quizResultId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["quizResultId"])] // No full scan
)
data class QuestionAnswerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val quizResultId: Long = 0,
    val questionText: String,
    val options: List<String>,
    val selectedAnswer: String?,
    val correctAnswer: String,
    val timeSpentSeconds: Int,
    val isCorrect: Boolean
)
