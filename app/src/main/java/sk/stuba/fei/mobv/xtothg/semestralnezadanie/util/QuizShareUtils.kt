package sk.stuba.fei.mobv.xtothg.semestralnezadanie.util

import android.content.Context
import android.content.Intent
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuizResultEntity
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.accuracyPercentage
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.formattedDuration

object QuizShareUtils {
    fun shareQuizResult(context: Context, result: QuizResultEntity) {
        val shareText = buildString {
            appendLine("🎯 Open Trivia Quiz Result!")
            appendLine("Category: ${result.category}")
            appendLine("Game Mode: ${result.gameMode} (${result.difficulty})")
            appendLine("Score: ${result.correctAnswers} / ${result.totalQuestions} (${result.accuracyPercentage}% Accuracy)")
            appendLine("Time: ${result.formattedDuration}")
            appendLine()
            appendLine("Can you beat my score? 🚀")
        }

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "My Quiz Score")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        val chooserIntent = Intent.createChooser(intent, "Share Quiz Result")
        context.startActivity(chooserIntent)
    }
}
