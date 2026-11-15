package sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model

data class QuizQuestion(
    val category: String,
    val type: String,
    val difficulty: String,
    val question: String,
    val correctAnswer: String,
    val incorrectAnswers: List<String>,
    val allShuffledOptions: List<String>
)
