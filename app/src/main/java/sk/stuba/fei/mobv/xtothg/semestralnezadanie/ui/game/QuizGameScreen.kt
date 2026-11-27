package sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.QuizSetupConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizGameScreen(
    quizConfig: QuizSetupConfig,
    onNavigateToLobby: () -> Unit,
    onQuizCompleted: (GameUiState.Completed) -> Unit = {},
    viewModel: GameViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(quizConfig) {
        viewModel.startQuiz(quizConfig)
    }

    LaunchedEffect(uiState) {
        val currentState = uiState
        if (currentState is GameUiState.Completed) {
            onQuizCompleted(currentState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = uiState.topBarTitle, style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onNavigateToLobby) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Exit Quiz")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val state = uiState) {
                is GameUiState.Loading -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Loading question...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                is GameUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(onClick = { viewModel.retryQuiz() }) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Retry Network")
                        }
                    }
                }

                is GameUiState.Active -> {
                    QuestionLayout(
                        state = state,
                        onOptionSelected = { option -> viewModel.selectOption(option) },
                        onNavigateToLobby = onNavigateToLobby
                    )
                }

                is GameUiState.Completed -> {
                    CompletedSummaryView(
                        state = state,
                        onNavigateToLobby = onNavigateToLobby
                    )
                }
            }
        }
    }
}

@Composable
private fun QuestionLayout(
    state: GameUiState.Active,
    onOptionSelected: (String) -> Unit,
    onNavigateToLobby: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Score & Timer Progress Bar Header
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Score: ${state.score}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (state.isTimedOut) "0s" else "${state.timeRemainingSeconds}s",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (state.timeRemainingSeconds <= 3) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            }

            // Plain progress bar without animation delay
            LinearProgressIndicator(
                progress = { state.timerProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = if (state.timeRemainingSeconds <= 3) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }

        // Question Display Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = state.question.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Difficulty: ${state.question.difficulty.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = state.question.question,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Options List for the Question
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            state.question.allShuffledOptions.forEach { option ->
                OptionCard(
                    optionText = option,
                    correctAnswer = state.question.correctAnswer,
                    selectedOption = state.selectedOption,
                    isSubmitted = state.isAnswerSubmitted,
                    isTimedOut = state.isTimedOut,
                    onSelect = { onOptionSelected(option) }
                )
            }
        }

        // Timed Out Banner Resolution
        if (state.isTimedOut) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Time's Up! You ran out of time.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onNavigateToLobby,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(text = "Exit to Lobby")
        }
    }
}

@Composable
private fun OptionCard(
    optionText: String,
    correctAnswer: String,
    selectedOption: String?,
    isSubmitted: Boolean,
    isTimedOut: Boolean,
    onSelect: () -> Unit
) {
    val isThisOptionSelected = (selectedOption == optionText)
    val isCorrectOption = (optionText == correctAnswer)
    val greenColor = Color(0xFF2E7D32)
    val redColor = Color(0xFFC62828)

    val containerColor = when {
        isTimedOut -> MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
        !isSubmitted -> MaterialTheme.colorScheme.surface
        isCorrectOption -> greenColor
        isThisOptionSelected -> redColor
        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
    }

    val textColor = when {
        isTimedOut -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        !isSubmitted -> MaterialTheme.colorScheme.onSurface
        isCorrectOption || isThisOptionSelected -> Color.White
        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
    }

    val strokeColor = when {
        isTimedOut -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        !isSubmitted -> MaterialTheme.colorScheme.outline
        isCorrectOption -> greenColor
        isThisOptionSelected -> redColor
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
    }

    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isSubmitted && !isTimedOut, onClick = onSelect),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = containerColor),
        border = BorderStroke(1.5.dp, strokeColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = optionText,
                style = MaterialTheme.typography.bodyLarge,
                color = textColor
            )
        }
    }
}

@Composable
private fun CompletedSummaryView(
    state: GameUiState.Completed,
    onNavigateToLobby: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Quiz Completed!",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Final Score: ${state.finalScore} / ${state.totalQuestionsPlayed}",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Duration: ${state.durationSeconds}s",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onNavigateToLobby,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back to Lobby")
        }
    }
}
