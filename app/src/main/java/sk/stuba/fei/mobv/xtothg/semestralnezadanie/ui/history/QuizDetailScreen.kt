package sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuestionAnswerEntity
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuizResultWithAnswers
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.history.components.QuizSummaryCard
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.history.components.StatusBadgeChip
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.util.HtmlTextDecoder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizDetailScreen(
    onNavigateBack: () -> Unit,
    viewModel: QuizDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quiz Breakdown") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            when (val state = uiState) {
                is QuizDetailUiState.Loading -> CircularProgressIndicator()
                is QuizDetailUiState.Error -> Text(
                    text = state.message,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
                is QuizDetailUiState.Success -> QuizDetailContent(data = state.quizResultWithAnswers)
            }
        }
    }
}

@Composable
private fun QuizDetailContent(data: QuizResultWithAnswers) {
    val (result, answers) = data

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            QuizSummaryCard(
                result = result,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            Text(
                text = "Question Breakdown (${answers.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        itemsIndexed(items = answers, key = { _, item -> item.id }) { index, item ->
            QuestionBreakdownCard(index = index + 1, questionAnswer = item)
        }
    }
}

@Composable
private fun QuestionBreakdownCard(
    index: Int,
    questionAnswer: QuestionAnswerEntity
) {
    val decodedQuestion = remember(questionAnswer.questionText) {
        HtmlTextDecoder.decode(questionAnswer.questionText)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Question $index",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                val (statusText, statusBg) = when {
                    questionAnswer.isCorrect -> "Correct" to Color(0xFF2E7D32)
                    questionAnswer.selectedAnswer == null -> "Timed Out (15s)" to MaterialTheme.colorScheme.error
                    else -> "Incorrect" to MaterialTheme.colorScheme.error
                }
                StatusBadgeChip(
                    text = statusText,
                    backgroundColor = statusBg,
                    contentColor = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(text = decodedQuestion, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                questionAnswer.options.forEach { optionText ->
                    BreakdownOptionRow(
                        optionText = optionText,
                        correctAnswer = questionAnswer.correctAnswer,
                        selectedAnswer = questionAnswer.selectedAnswer,
                        isQuestionCorrect = questionAnswer.isCorrect
                    )
                }
            }
        }
    }
}

private data class OptionStyle(
    val bgColor: Color,
    val textColor: Color,
    val borderColor: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector?
)

@Composable
private fun BreakdownOptionRow(
    optionText: String,
    correctAnswer: String,
    selectedAnswer: String?,
    isQuestionCorrect: Boolean
) {
    val decodedOption = remember(optionText) { HtmlTextDecoder.decode(optionText) }
    val isCorrect = optionText == correctAnswer
    val isSelected = optionText == selectedAnswer

    val style = when {
        isCorrect -> OptionStyle(
            bgColor = Color(0xFFE8F5E9),
            textColor = Color(0xFF1B5E20),
            borderColor = Color(0xFF2E7D32),
            icon = Icons.Default.Check
        )
        isSelected && !isQuestionCorrect -> OptionStyle(
            bgColor = Color(0xFFFFEBEE),
            textColor = Color(0xFFC62828),
            borderColor = Color(0xFFD32F2F),
            icon = Icons.Default.Close
        )
        else -> OptionStyle(
            bgColor = MaterialTheme.colorScheme.surface,
            textColor = MaterialTheme.colorScheme.onSurface,
            borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
            icon = null
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = style.bgColor,
        border = BorderStroke(1.dp, style.borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = decodedOption,
                style = MaterialTheme.typography.bodyMedium,
                color = style.textColor,
                fontWeight = if (isCorrect || isSelected) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier.weight(1f)
            )
            if (style.icon != null) {
                Icon(
                    imageVector = style.icon,
                    contentDescription = null,
                    tint = style.textColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
