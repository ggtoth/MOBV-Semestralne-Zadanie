package sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.datastore.UserPreferencesRepository
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.UserProfile
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val userProfileState: StateFlow<UserProfile> = userPreferencesRepository.userProfileFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfile()
        )

    fun saveProfile(name: String, avatarUri: String?) {
        viewModelScope.launch {
            userPreferencesRepository.saveUserProfile(name.trim(), avatarUri)
        }
    }
}
