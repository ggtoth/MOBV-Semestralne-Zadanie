package sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_results")
data class QuizResultEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val category: String,
    val difficulty: String,
    val gameMode: String,
    val durationSeconds: Long,
    val totalQuestions: Int,
    val correctAnswers: Int,
    val incorrectAnswers: Int
)
