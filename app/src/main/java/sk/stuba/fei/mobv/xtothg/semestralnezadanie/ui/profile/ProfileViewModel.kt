package sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.datastore.UserPreferencesRepository
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.UserProfile
import javax.inject.Inject

data class ProfileUiState(
    val name: String = "",
    val selectedAvatarId: String = AvatarUtils.PRESET_AVATARS.first().id,
    val customPhotoUri: String? = null
) {
    val avatarUri: String
        get() = customPhotoUri ?: selectedAvatarId

    val isValid: Boolean
        get() = name.isNotBlank()
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            userPreferencesRepository.userProfileFlow.collect { profile ->
                loadProfile(profile)
            }
        }
    }

    fun updateName(name: String) {
        _uiState.update { it.copy(name = name) }
    }

    fun selectAvatar(avatarId: String) {
        _uiState.update {
            it.copy(selectedAvatarId = avatarId, customPhotoUri = null)
        }
    }

    fun selectPhoto(uri: String) {
        _uiState.update { it.copy(customPhotoUri = uri) }
    }

    fun updateProfile() {
        val profile = _uiState.value
        viewModelScope.launch {
            userPreferencesRepository.saveUserProfile(profile.name.trim(), profile.avatarUri)
        }
    }

    private fun loadProfile(profile: UserProfile) {
        _uiState.update { state ->
            val savedAvatar = profile.avatarUri
            state.copy(
                name = profile.name,
                selectedAvatarId = if (savedAvatar != null && !savedAvatar.startsWith("content://")) {
                    savedAvatar
                } else {
                    state.selectedAvatarId
                },
                customPhotoUri = savedAvatar?.takeIf { it.startsWith("content://") }
            )
        }
    }
}
