package sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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

val QuizResultEntity.accuracyPercentage: Int
    get() = if (totalQuestions > 0) (correctAnswers * 100) / totalQuestions else 0

val QuizResultEntity.formattedDuration: String
    get() {
        val minutes = durationSeconds / 60
        val seconds = durationSeconds % 60
        return if (minutes > 0) "${minutes}m ${seconds}s" else "${seconds}s"
    }

fun QuizResultEntity.getFormattedDate(locale: Locale = Locale.getDefault()): String {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy • HH:mm", locale)
    return dateFormat.format(Date(timestamp))
}
