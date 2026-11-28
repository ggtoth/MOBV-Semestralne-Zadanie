package sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.history

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuizResultWithAnswers
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.repository.QuizLocalRepository
import javax.inject.Inject

sealed interface QuizDetailUiState {
    object Loading : QuizDetailUiState
    data class Success(val quizResultWithAnswers: QuizResultWithAnswers) : QuizDetailUiState
    data class Error(val message: String) : QuizDetailUiState
}

@HiltViewModel
class QuizDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    quizLocalRepository: QuizLocalRepository
) : ViewModel() {

    private val quizId: Long = savedStateHandle.get<String>("quizId")?.toLongOrNull() ?: -1L

    val uiState: StateFlow<QuizDetailUiState> = quizLocalRepository.getQuizResultWithAnswersById(quizId)
        .map { result ->
            if (result != null) {
                QuizDetailUiState.Success(result)
            } else {
                QuizDetailUiState.Error("Quiz breakdown record not found.")
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = QuizDetailUiState.Loading
        )
}
