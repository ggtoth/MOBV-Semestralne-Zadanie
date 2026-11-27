package sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model

interface QuizOption {
    val id: String
    val displayName: String
    val apiValue: String?
    val isAny: Boolean get() = (apiValue == null || apiValue.equals("any", ignoreCase = true))
}

enum class QuizDifficulty(
    override val apiValue: String?,
    override val displayName: String
) : QuizOption {
    ANY("any", "Any Difficulty"),
    EASY("easy", "Easy"),
    MEDIUM("medium", "Medium"),
    HARD("hard", "Hard");

    override val id: String get() = name
}

enum class QuizType(
    override val apiValue: String?,
    override val displayName: String
) : QuizOption {
    ANY("any", "Any Type"),
    MULTIPLE("multiple", "Multiple Choice"),
    BOOLEAN("boolean", "True / False");

    override val id: String get() = name
}

enum class QuizMode(
    override val displayName: String,
    val description: String,
    val questionAmount: Int
) : QuizOption {
    CLASSIC("Classic", "10 Fixed Questions", 10),
    MARATHON("Marathon", "Until 1st Mistake", 50);

    override val id: String get() = name
    override val apiValue: String? get() = name.lowercase()
}

data class QuizSetupConfig(
    val category: QuizCategory? = null,
    val difficulty: QuizDifficulty = QuizDifficulty.ANY,
    val type: QuizType = QuizType.ANY,
    val mode: QuizMode = QuizMode.CLASSIC
)
