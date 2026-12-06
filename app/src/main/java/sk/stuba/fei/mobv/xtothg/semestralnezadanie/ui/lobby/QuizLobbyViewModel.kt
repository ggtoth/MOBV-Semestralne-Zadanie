package sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.lobby

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.datastore.UserPreferencesRepository
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.repository.QuizNetworkRepository
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.QuizCategory
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.QuizDifficulty
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.QuizMode
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.QuizSetupConfig
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.QuizType
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.streak.StreakInfo
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.usecase.streak.GetStreakUseCase
import javax.inject.Inject

sealed interface CategoriesUiState {
    object Loading : CategoriesUiState
    data class Success(val categories: List<QuizCategory>) : CategoriesUiState
    data class Error(val message: String) : CategoriesUiState
}

@HiltViewModel
class QuizLobbyViewModel @Inject constructor(
    private val quizNetworkRepository: QuizNetworkRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    getStreakUseCase: GetStreakUseCase
) : ViewModel() {

    val streakInfo: StateFlow<StreakInfo> = getStreakUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = StreakInfo()
        )

    private val _categoriesState = MutableStateFlow<CategoriesUiState>(CategoriesUiState.Loading)
    val categoriesState: StateFlow<CategoriesUiState> = _categoriesState.asStateFlow()

    val quizConfig: StateFlow<QuizSetupConfig> = userPreferencesRepository.quizConfigFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = QuizSetupConfig()
        )

    init {
        fetchCategories()
    }

    fun fetchCategories() {
        viewModelScope.launch {
            _categoriesState.value = CategoriesUiState.Loading
            quizNetworkRepository.getCategories()
                .onSuccess { categories ->
                    _categoriesState.value = CategoriesUiState.Success(categories)
                }
                .onFailure { exception ->
                    _categoriesState.value = CategoriesUiState.Error(
                        exception.localizedMessage ?: "Failed to load categories"
                    )
                }
        }
    }

    private fun updateConfig(transform: (QuizSetupConfig) -> QuizSetupConfig) {
        viewModelScope.launch {
            userPreferencesRepository.saveQuizConfig(transform(quizConfig.value))
        }
    }

    fun selectCategory(category: QuizCategory?) = updateConfig { it.copy(category = category) }

    fun selectDifficulty(difficulty: QuizDifficulty) = updateConfig { it.copy(difficulty = difficulty) }

    fun selectType(type: QuizType) = updateConfig { it.copy(type = type) }

    fun selectMode(mode: QuizMode) = updateConfig { it.copy(mode = mode) }
}
