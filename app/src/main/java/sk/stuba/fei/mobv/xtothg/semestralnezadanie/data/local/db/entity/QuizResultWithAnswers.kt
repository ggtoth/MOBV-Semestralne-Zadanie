package sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity

import androidx.room.Embedded
import androidx.room.Relation

data class QuizResultWithAnswers(
    @Embedded
    val quizResult: QuizResultEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "quizResultId"
    )
    val answers: List<QuestionAnswerEntity>
)
