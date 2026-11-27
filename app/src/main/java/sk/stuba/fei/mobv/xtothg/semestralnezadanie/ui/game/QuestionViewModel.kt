package sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.repository.QuizNetworkRepository
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.QuizQuestion
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.QuizSetupConfig
import javax.inject.Inject

sealed interface GameUiState {
    object Loading : GameUiState
    data class Active(
        val question: QuizQuestion,
        val selectedOption: String? = null,
        val isAnswerSubmitted: Boolean = false
    ) : GameUiState

    data class Error(val message: String) : GameUiState
}

@HiltViewModel
class GameViewModel @Inject constructor(
    private val quizNetworkRepository: QuizNetworkRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<GameUiState>(GameUiState.Loading)
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    fun startQuiz(config: QuizSetupConfig) {
        viewModelScope.launch {
            _uiState.value = GameUiState.Loading
            quizNetworkRepository.getQuestions(
                amount = 10,
                categoryId = config.category?.id,
                difficulty = config.difficulty.apiValue,
                type = config.type.apiValue
            ).onSuccess { questions ->
                if (questions.isNotEmpty()) {
                    _uiState.value = GameUiState.Active(
                        question = questions.first()
                    )
                } else {
                    _uiState.value = GameUiState.Error("No questions found for this configuration.")
                }
            }.onFailure { exception ->
                _uiState.value = GameUiState.Error(
                    exception.localizedMessage ?: "Failed to load questions."
                )
            }
        }
    }

    fun selectOption(option: String) {
        val currentState = _uiState.value
        if (currentState is GameUiState.Active && !currentState.isAnswerSubmitted) {
            _uiState.value = currentState.copy(
                selectedOption = option,
                isAnswerSubmitted = true
            )
        }
    }
}
