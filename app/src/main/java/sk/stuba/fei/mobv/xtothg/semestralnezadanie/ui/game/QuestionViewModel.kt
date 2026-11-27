package sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.repository.QuizNetworkRepository
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.QuizQuestion
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.QuizSetupConfig
import javax.inject.Inject

data class UserAnswerRecord(
    val question: QuizQuestion,
    val selectedOption: String?,
    val isCorrect: Boolean
)

sealed interface GameUiState {
    val topBarTitle: String

    object Loading : GameUiState {
        override val topBarTitle: String = "Quiz Game"
    }

    data class Active(
        val currentQuestionIndex: Int,
        val totalQuestionsDisplay: Int,
        val question: QuizQuestion,
        val selectedOption: String? = null,
        val isAnswerSubmitted: Boolean = false,
        val isTimedOut: Boolean = false,
        val timeRemainingSeconds: Int = 15,
        val timerProgress: Float = 1.0f,
        val score: Int = 0
    ) : GameUiState {
        override val topBarTitle: String
            get() = "Question ${currentQuestionIndex + 1} of $totalQuestionsDisplay"
    }

    data class Error(val message: String) : GameUiState {
        override val topBarTitle: String = "Quiz Error"
    }

    data class Completed(
        val finalScore: Int,
        val totalQuestionsPlayed: Int,
        val durationSeconds: Long,
        val answersSummary: List<UserAnswerRecord>
    ) : GameUiState {
        override val topBarTitle: String = "Quiz Completed"
    }
}

@HiltViewModel
class GameViewModel @Inject constructor(
    private val quizNetworkRepository: QuizNetworkRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<GameUiState>(GameUiState.Loading)
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var questionsList: MutableList<QuizQuestion> = mutableListOf()
    private var currentQuestionIndex = 0
    private var score = 0
    private var startTimeMillis = 0L
    private var timerJob: Job? = null
    private val answerRecords = mutableListOf<UserAnswerRecord>()
    private lateinit var activeConfig: QuizSetupConfig

    fun startQuiz(config: QuizSetupConfig) {
        stopTimer()
        activeConfig = config
        startTimeMillis = System.currentTimeMillis()
        currentQuestionIndex = 0
        score = 0
        answerRecords.clear()
        questionsList.clear()

        viewModelScope.launch {
            _uiState.value = GameUiState.Loading
            quizNetworkRepository.getQuestions(
                amount = 10,
                categoryId = activeConfig.category?.id,
                difficulty = activeConfig.difficulty.apiValue,
                type = activeConfig.type.apiValue
            ).onSuccess { fetchedQuestions ->
                if (fetchedQuestions.isEmpty()) {
                    _uiState.value = GameUiState.Error("No questions returned for this configuration.")
                    return@launch
                }
                questionsList.addAll(fetchedQuestions)
                displayCurrentQuestion()
            }.onFailure { exception ->
                _uiState.value = GameUiState.Error(
                    exception.localizedMessage ?: "Failed to fetch quiz questions."
                )
            }
        }
    }

    fun retryQuiz() {
        if (::activeConfig.isInitialized) {
            startQuiz(activeConfig)
        }
    }

    private fun displayCurrentQuestion() {
        val question = questionsList[currentQuestionIndex]

        _uiState.value = GameUiState.Active(
            currentQuestionIndex = currentQuestionIndex,
            totalQuestionsDisplay = questionsList.size,
            question = question,
            selectedOption = null,
            isAnswerSubmitted = false,
            isTimedOut = false,
            timeRemainingSeconds = 15,
            timerProgress = 1.0f,
            score = score
        )

        startTimer()
    }

    private fun startTimer() {
        stopTimer()
        timerJob = viewModelScope.launch {
            for (remaining in 15 downTo 0) {
                val currentState = _uiState.value
                if (currentState is GameUiState.Active && !currentState.isAnswerSubmitted) {
                    _uiState.value = currentState.copy(
                        timeRemainingSeconds = remaining,
                        timerProgress = remaining / 15.0f
                    )
                }
                if (remaining > 0) {
                    delay(1000L)
                }
            }

            // Timeout (0s remaining) -> Auto Submit Incorrect Answer without picking an option
            val currentState = _uiState.value
            if (currentState is GameUiState.Active && !currentState.isAnswerSubmitted) {
                handleOptionSelected(selectedOption = null, isTimeout = true)
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    fun selectOption(option: String) {
        val currentState = _uiState.value
        if (currentState !is GameUiState.Active || currentState.isAnswerSubmitted) return
        handleOptionSelected(selectedOption = option, isTimeout = false)
    }

    private fun handleOptionSelected(selectedOption: String?, isTimeout: Boolean) {
        val currentState = _uiState.value
        if (currentState !is GameUiState.Active) return

        stopTimer()

        val question = currentState.question
        val isCorrect = !isTimeout && selectedOption != null && selectedOption == question.correctAnswer

        if (isCorrect) {
            score++
        }

        answerRecords.add(
            UserAnswerRecord(
                question = question,
                selectedOption = selectedOption,
                isCorrect = isCorrect
            )
        )

        _uiState.value = currentState.copy(
            selectedOption = selectedOption,
            isAnswerSubmitted = true,
            isTimedOut = isTimeout,
            score = score
        )

        viewModelScope.launch {
            delay(1200L) // Visual feedback pause (1.2s)
            advanceToNextQuestion()
        }
    }

    private fun advanceToNextQuestion() {
        currentQuestionIndex++
        if (currentQuestionIndex >= questionsList.size) {
            finishQuiz()
        } else {
            displayCurrentQuestion()
        }
    }

    private fun finishQuiz() {
        stopTimer()
        val duration = (System.currentTimeMillis() - startTimeMillis) / 1000L
        _uiState.value = GameUiState.Completed(
            finalScore = score,
            totalQuestionsPlayed = answerRecords.size,
            durationSeconds = duration,
            answersSummary = answerRecords.toList()
        )
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
    }
}
