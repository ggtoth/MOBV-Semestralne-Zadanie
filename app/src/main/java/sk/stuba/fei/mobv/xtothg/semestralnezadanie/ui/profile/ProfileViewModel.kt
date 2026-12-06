package sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.profile

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.datastore.UserPreferencesRepository
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.UserProfile
import java.io.File
import javax.inject.Inject

data class ProfileUiState(
    val name: String = "",
    val selectedAvatarId: String = AvatarUtils.PRESET_AVATARS.first().id,
    val customPhotoUri: String? = null,
    val isSaving: Boolean = false
) {
    val avatarUri: String
        get() = customPhotoUri ?: selectedAvatarId

    val isValid: Boolean
        get() = name.isNotBlank() && !isSaving
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val profile = userPreferencesRepository.userProfileFlow.first()
            loadProfile(profile)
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

    fun updateProfile(onSaved: () -> Unit = {}) {
        val profile = _uiState.value
        if (!profile.isValid) return

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            try {
                val persistedAvatarUri = persistAvatarIfNeeded(profile.avatarUri)
                userPreferencesRepository.saveUserProfile(profile.name.trim(), persistedAvatarUri)
                onSaved()
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    private suspend fun persistAvatarIfNeeded(avatarUri: String): String {
        return withContext(Dispatchers.IO) {
            when {
                // fresh
                avatarUri.startsWith("content://") -> copyPhotoToInternalStorage(avatarUri)
                // already saved
                avatarUri.startsWith("file://") -> avatarUri
                else -> {
                    deleteSavedAvatarFiles()
                    avatarUri
                }
            }
        }
    }

    private fun copyPhotoToInternalStorage(contentUri: String): String {
        val sourceUri = Uri.parse(contentUri)
        val destinationFile = File(context.filesDir, "${AVATAR_FILE_PREFIX}${System.currentTimeMillis()}.jpg")

        val copied = runCatching {
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                destinationFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } != null
        }.getOrDefault(false)

        return if (copied) {
            deleteSavedAvatarFiles(keepFileName = destinationFile.name)
            Uri.fromFile(destinationFile).toString()
        } else {
            destinationFile.delete()
            contentUri
        }
    }

    private fun deleteSavedAvatarFiles(keepFileName: String? = null) {
        context.filesDir.listFiles()?.forEach { file ->
            if (file.name.startsWith(AVATAR_FILE_PREFIX) && file.name != keepFileName) {
                file.delete()
            }
        }
    }

    private fun loadProfile(profile: UserProfile) {
        _uiState.update { state ->
            val savedAvatar = profile.avatarUri
            val isCustomPhoto = AvatarUtils.isCustomPhotoUri(savedAvatar)
            state.copy(
                name = profile.name,
                selectedAvatarId = if (savedAvatar != null && !isCustomPhoto) {
                    savedAvatar
                } else {
                    state.selectedAvatarId
                },
                customPhotoUri = savedAvatar?.takeIf { isCustomPhoto }
            )
        }
    }

    companion object {
        private const val AVATAR_FILE_PREFIX = "profile_avatar_"
    }
}
