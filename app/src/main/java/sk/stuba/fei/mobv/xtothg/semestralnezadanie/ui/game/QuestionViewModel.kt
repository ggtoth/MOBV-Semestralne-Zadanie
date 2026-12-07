package sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuestionAnswerEntity
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuizResultEntity
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.repository.QuizLocalRepository
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.repository.QuizNetworkRepository
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.QuizMode
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.QuizQuestion
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.QuizSetupConfig
import javax.inject.Inject

data class UserAnswerRecord(
    val question: QuizQuestion,
    val selectedOption: String?,
    val isCorrect: Boolean,
    val timeSpentSeconds: Int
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
        val score: Int = 0,
        val isMarathonMode: Boolean = false
    ) : GameUiState {
        val canFinishQuiz: Boolean
            get() = currentQuestionIndex > 0 || isAnswerSubmitted

        override val topBarTitle: String
            get() = if (isMarathonMode) {
                "Marathon - Q ${currentQuestionIndex + 1}"
            } else {
                "Question ${currentQuestionIndex + 1} of $totalQuestionsDisplay"
            }
    }

    object LoadingMore : GameUiState {
        override val topBarTitle: String = "Marathon"
    }

    data class Error(
        val message: String,
        val isMarathonRefill: Boolean = false
    ) : GameUiState {
        override val topBarTitle: String = "Quiz Error"
    }

    data class Completed(
        val finalScore: Int,
        val totalQuestionsPlayed: Int,
        val durationSeconds: Long,
        val isMarathonMode: Boolean,
        val answersSummary: List<UserAnswerRecord>,
        val quizResult: QuizResultEntity,
        val isNewPersonalBest: Boolean = false
    ) : GameUiState {
        override val topBarTitle: String = if (isMarathonMode) "Marathon Over" else "Quiz Completed"
    }
}

@HiltViewModel
class GameViewModel @Inject constructor(
    private val quizNetworkRepository: QuizNetworkRepository,
    private val quizLocalRepository: QuizLocalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<GameUiState>(GameUiState.Loading)
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var questionsList: MutableList<QuizQuestion> = mutableListOf()
    private var currentQuestionIndex = 0
    private var score = 0
    private var startTimeMillis = 0L
    private var timerJob: Job? = null
    private var advanceJob: Job? = null
    private val answerRecords = mutableListOf<UserAnswerRecord>()
    private lateinit var activeConfig: QuizSetupConfig
    private var fetchJob: Job? = null
    private var marathonFetchError: String? = null
    private var isQuizFinished = false

    private fun getBatchAmount(mode: QuizMode): Int = when (mode) {
        QuizMode.CLASSIC -> 10
        QuizMode.MARATHON -> 50
    }

    fun startQuizIfNeeded(config: QuizSetupConfig) {
        if (::activeConfig.isInitialized) return
        startQuiz(config)
    }

    fun startQuiz(config: QuizSetupConfig) {
        stopTimer()
        advanceJob?.cancel()
        advanceJob = null
        fetchJob?.cancel()
        fetchJob = null
        activeConfig = config
        startTimeMillis = System.currentTimeMillis()
        currentQuestionIndex = 0
        score = 0
        answerRecords.clear()
        questionsList.clear()
        marathonFetchError = null
        isQuizFinished = false

        _uiState.value = GameUiState.Loading
        fetchQuestionsBatch()
    }

    fun retryQuiz() {
        val state = _uiState.value
        if (state !is GameUiState.Error) return

        if (state.isMarathonRefill) {
            marathonFetchError = null
            loadMoreQuestions()
        } else if (::activeConfig.isInitialized) {
            startQuiz(activeConfig)
        }
    }

    private fun fetchQuestionsBatch() {
        if (fetchJob?.isActive == true || isQuizFinished) return

        fetchJob = viewModelScope.launch(start = CoroutineStart.LAZY) {
            val result = quizNetworkRepository.getQuestions(
                amount = getBatchAmount(activeConfig.mode),
                categoryId = activeConfig.category?.id,
                difficulty = activeConfig.difficulty.apiValue,
                type = activeConfig.type.apiValue
            )
            coroutineContext.ensureActive()

            val fetchedQuestions = result.getOrElse { exception ->
                handleBatchError(exception.localizedMessage ?: "Failed to fetch quiz questions.")
                return@launch
            }
            if (fetchedQuestions.isEmpty()) {
                handleBatchError("No questions returned for this configuration.")
                return@launch
            }

            val needsQuestion = currentQuestionIndex >= questionsList.size
            if (questionsList.isEmpty()) startTimeMillis = System.currentTimeMillis()
            questionsList.addAll(fetchedQuestions)
            marathonFetchError = null
            if (needsQuestion) displayCurrentQuestion()
        }
        fetchJob?.start()
    }

    private fun handleBatchError(message: String) {
        val isRefill = questionsList.isNotEmpty()
        if (isRefill) marathonFetchError = message
        if (currentQuestionIndex >= questionsList.size) {
            _uiState.value = GameUiState.Error(message, isMarathonRefill = isRefill)
        }
    }

    private fun loadMoreQuestions() {
        stopTimer()
        val error = marathonFetchError
        if (error != null) {
            _uiState.value = GameUiState.Error(error, isMarathonRefill = true)
        } else {
            _uiState.value = GameUiState.LoadingMore
            fetchQuestionsBatch()
        }
    }

    private fun displayCurrentQuestion() {
        val question = questionsList[currentQuestionIndex]

        _uiState.value = GameUiState.Active(
            currentQuestionIndex = currentQuestionIndex,
            totalQuestionsDisplay = 10, // Does not matter because for marathon this is not used
            question = question,
            selectedOption = null,
            isAnswerSubmitted = false,
            isTimedOut = false,
            timeRemainingSeconds = 15,
            timerProgress = 1.0f,
            score = score,
            isMarathonMode = (activeConfig.mode == QuizMode.MARATHON)
        )

        startTimer()

        // Background prefetch for Marathon mode when 10 or fewer buffer questions remain
        val remainingBuffer = questionsList.size - currentQuestionIndex
        if (activeConfig.mode == QuizMode.MARATHON && remainingBuffer <= 10 &&
            marathonFetchError == null
        ) {
            fetchQuestionsBatch()
        }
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
        val timeSpentSeconds = if (isTimeout) {
            15
        } else {
            (15 - currentState.timeRemainingSeconds).coerceIn(0, 15)
        }

        if (isCorrect) {
            score++
        }

        answerRecords.add(
            UserAnswerRecord(
                question = question,
                selectedOption = selectedOption,
                isCorrect = isCorrect,
                timeSpentSeconds = timeSpentSeconds
            )
        )

        _uiState.value = currentState.copy(
            selectedOption = selectedOption,
            isAnswerSubmitted = true,
            isTimedOut = isTimeout,
            score = score
        )

        advanceJob?.cancel()
        advanceJob = viewModelScope.launch {
            delay(1500L) // Pause to show answer / timeout resolution

            if (activeConfig.mode == QuizMode.MARATHON && !isCorrect) {
                // Marathon Mode: Immediate Game Over on 1st wrong answer!
                finishQuiz()
            } else {
                advanceToNextQuestion()
            }
        }
    }

    fun finishQuizEarly() {
        if (answerRecords.isEmpty() || isQuizFinished) return
        finishQuiz()
    }

    private fun advanceToNextQuestion() {
        currentQuestionIndex++
        when {
            currentQuestionIndex < questionsList.size -> displayCurrentQuestion()
            activeConfig.mode == QuizMode.MARATHON -> loadMoreQuestions()
            else -> finishQuiz()
        }
    }

    private fun finishQuiz() {
        if (isQuizFinished) return
        isQuizFinished = true
        stopTimer()
        advanceJob?.cancel()
        advanceJob = null
        fetchJob?.cancel()
        fetchJob = null
        val duration = (System.currentTimeMillis() - startTimeMillis) / 1000L
        val finalAnswers = answerRecords.toList()
        val finalScore = score
        val totalQuestions = if (activeConfig.mode == QuizMode.CLASSIC) {
            getBatchAmount(QuizMode.CLASSIC)
        } else {
            finalAnswers.size
        }
        val incorrectCount = (totalQuestions - finalScore).coerceAtLeast(0)

        val categoryName = activeConfig.category?.name ?: "All Categories"
        val difficultyName = activeConfig.difficulty.name
        val modeName = activeConfig.mode.name

        val quizResultEntity = QuizResultEntity(
            timestamp = System.currentTimeMillis(),
            category = categoryName,
            difficulty = difficultyName,
            gameMode = modeName,
            durationSeconds = duration,
            totalQuestions = totalQuestions,
            correctAnswers = finalScore,
            incorrectAnswers = incorrectCount
        )

        val questionAnswerEntities = finalAnswers.map { record ->
            QuestionAnswerEntity(
                questionText = record.question.question,
                options = record.question.allShuffledOptions,
                selectedAnswer = record.selectedOption,
                correctAnswer = record.question.correctAnswer,
                timeSpentSeconds = record.timeSpentSeconds,
                isCorrect = record.isCorrect
            )
        }

        viewModelScope.launch {
            var isPersonalBest = false
            if (activeConfig.mode == QuizMode.MARATHON) {
                val previousBest = quizLocalRepository.getMarathonPersonalBestScoreOnce()
                isPersonalBest = previousBest != null && finalScore > previousBest
            }

            quizLocalRepository.saveQuizResult(quizResultEntity, questionAnswerEntities)

            _uiState.value = GameUiState.Completed(
                finalScore = finalScore,
                totalQuestionsPlayed = totalQuestions,
                durationSeconds = duration,
                isMarathonMode = (activeConfig.mode == QuizMode.MARATHON),
                answersSummary = finalAnswers,
                quizResult = quizResultEntity,
                isNewPersonalBest = isPersonalBest
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
        advanceJob?.cancel()
    }
}
