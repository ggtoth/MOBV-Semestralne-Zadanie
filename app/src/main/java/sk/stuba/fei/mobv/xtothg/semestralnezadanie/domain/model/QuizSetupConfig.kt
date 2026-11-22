package sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model

enum class QuizDifficulty(val apiValue: String, val displayName: String) {
    ANY("any", "Any Difficulty"),
    EASY("easy", "Easy"),
    MEDIUM("medium", "Medium"),
    HARD("hard", "Hard")
}

enum class QuizType(val apiValue: String, val displayName: String) {
    ANY("any", "Any Type"),
    MULTIPLE("multiple", "Multiple Choice"),
    BOOLEAN("boolean", "True / False")
}

enum class QuizMode(val displayName: String, val description: String, val questionAmount: Int) {
    CLASSIC("Classic", "10 Fixed Questions", 10),
    MARATHON("Marathon", "Until 1st Mistake", 50)
}

data class QuizSetupConfig(
    val category: QuizCategory? = null,
    val difficulty: QuizDifficulty = QuizDifficulty.ANY,
    val type: QuizType = QuizType.ANY,
    val mode: QuizMode = QuizMode.CLASSIC
)
