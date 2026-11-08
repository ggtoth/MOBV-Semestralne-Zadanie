package sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model

data class UserProfile(
    val name: String = "",
    val avatarUri: String? = null,
    val isOnboardingCompleted: Boolean = false
)
