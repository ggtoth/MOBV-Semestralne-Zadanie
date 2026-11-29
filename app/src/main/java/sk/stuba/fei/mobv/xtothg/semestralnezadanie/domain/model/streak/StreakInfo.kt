package sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.streak

data class StreakInfo(
    val currentStreak: Int = 0,
    val isCompletedToday: Boolean = false,
    val targetDays: Int = 7
) {
    val progress: Float
        get() = (currentStreak.coerceAtMost(targetDays)).toFloat() / targetDays.toFloat()

    val isTargetReached: Boolean
        get() = currentStreak >= targetDays
}
