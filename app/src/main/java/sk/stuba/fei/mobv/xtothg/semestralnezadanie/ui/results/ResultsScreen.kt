package sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.results

import java.util.Locale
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.qualifiesForStreak
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.game.GameUiState
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.util.QuizShareUtils

import androidx.compose.material.icons.automirrored.filled.List

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    completedState: GameUiState.Completed,
    onNavigateToLobby: () -> Unit,
    onNavigateToHistory: () -> Unit = {}
) {
    var showPersonalBestDialog by rememberSaveable { mutableStateOf(completedState.isNewPersonalBest) }

    val accuracyPercent = if (completedState.totalQuestionsPlayed > 0) {
        (completedState.finalScore * 100) / completedState.totalQuestionsPlayed
    } else {
        0
    }

    val context = LocalContext.current

    if (showPersonalBestDialog) {
        AlertDialog(
            onDismissRequest = { showPersonalBestDialog = false },
            icon = {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFFFF8E1),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "🏆",
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                }
            },
            title = {
                Text(
                    text = "New Personal Best!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = "Congratulations! You set a new personal record in Marathon mode with ${completedState.finalScore} correct answers!",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = { showPersonalBestDialog = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Awesome!")
                }
            }
        )
    }

    val minutes = completedState.durationSeconds / 60
    val seconds = completedState.durationSeconds % 60
    val formattedDuration = String.format(Locale.US, "%02d:%02d", minutes, seconds)

    val performanceText = when {
        accuracyPercent >= 80 -> "Great!"
        accuracyPercent >= 50 -> "Good!"
        else -> "Keep Practicing!"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quiz Results") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(90.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(20.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (completedState.isMarathonMode) "Marathon Over!" else "Quiz Completed!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = performanceText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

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
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Performance Summary",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    StatRow(
                        label = "Final Score",
                        value = "${completedState.finalScore} / ${completedState.totalQuestionsPlayed}"
                    )
                    StatRow(
                        label = "Accuracy",
                        value = "$accuracyPercent%"
                    )
                    StatRow(
                        label = "Total Duration",
                        value = formattedDuration
                    )
                    StatRow(
                        label = "Game Mode",
                        value = if (completedState.isMarathonMode) "Marathon Mode" else "Classic Mode"
                    )
                    val streakStatusText = when {
                        completedState.quizResult.qualifiesForStreak -> "Qualifies for Streak!"
                        completedState.isMarathonMode -> "Needs 4+ Questions & 80%"
                        else -> "Needs 80% for Streak"
                    }
                    StatRow(
                        label = "Daily Streak Status",
                        value = streakStatusText
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onNavigateToLobby,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Play Another Quiz")
                }

                Button(
                    onClick = {
                        QuizShareUtils.shareQuizResult(context, completedState.quizResult)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Share Quiz Result")
                }

                OutlinedButton(
                    onClick = onNavigateToHistory,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.List, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("View Quiz History")
                }

                OutlinedButton(
                    onClick = onNavigateToLobby,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(imageVector = Icons.Default.Home, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Back to Lobby")
                }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall
        )
    }
}
