package sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.datastore.UserPreferencesRepository
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.QuizSetupConfig
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.UserProfile
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.game.GameUiState
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.game.QuizGameScreen
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.history.HistoryScreen
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.history.QuizDetailScreen
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.lobby.LobbyScreen
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.onboarding.OnboardingScreen
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.profile.ProfileScreen
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.results.ResultsScreen
import javax.inject.Inject

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Lobby : Screen("lobby")
    object Profile : Screen("profile")
    object Game : Screen("game")
    object Results : Screen("results")
    object History : Screen("history")
    object QuizDetail : Screen("history_detail/{quizId}") {
        fun createRoute(quizId: Long) = "history_detail/$quizId"
    }
}

@HiltViewModel
class MainNavViewModel @Inject constructor(
    userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {
    val userProfileState: StateFlow<UserProfile?> = userPreferencesRepository.userProfileFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    var activeQuizConfig: QuizSetupConfig = QuizSetupConfig()
    var completedQuizState: GameUiState.Completed? = null
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    mainViewModel: MainNavViewModel = hiltViewModel()
) {
    val userProfile by mainViewModel.userProfileState.collectAsStateWithLifecycle()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        val profile = userProfile
        if (profile == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            val startDestination = if (profile.isOnboardingCompleted) {
                Screen.Lobby.route
            } else {
                Screen.Onboarding.route
            }

            NavHost(
                navController = navController,
                startDestination = startDestination
            ) {
                composable(Screen.Onboarding.route) {
                    OnboardingScreen(
                        onOnboardingFinished = {
                            navController.navigate(Screen.Lobby.route) {
                                popUpTo(Screen.Onboarding.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Screen.Lobby.route) {
                    LobbyScreen(
                        userProfile = profile,
                        onNavigateToProfile = {
                            navController.navigate(Screen.Profile.route)
                        },
                        onNavigateToHistory = {
                            navController.navigate(Screen.History.route)
                        },
                        onStartQuiz = { config ->
                            mainViewModel.activeQuizConfig = config
                            navController.navigate(Screen.Game.route)
                        }
                    )
                }

                composable(Screen.Profile.route) {
                    ProfileScreen(
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }

                composable(Screen.History.route) {
                    HistoryScreen(
                        onNavigateBack = {
                            navController.popBackStack()
                        },
                        onSelectQuizResult = { quizId ->
                            navController.navigate(Screen.QuizDetail.createRoute(quizId))
                        }
                    )
                }

                composable(Screen.QuizDetail.route) {
                    QuizDetailScreen(
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }

                composable(Screen.Game.route) {
                    QuizGameScreen(
                        quizConfig = mainViewModel.activeQuizConfig,
                        onNavigateToLobby = {
                            navController.popBackStack(Screen.Lobby.route, inclusive = false)
                        },
                        onQuizCompleted = { completedState ->
                            mainViewModel.completedQuizState = completedState
                            navController.navigate(Screen.Results.route) {
                                popUpTo(Screen.Game.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Screen.Results.route) {
                    val completedState = mainViewModel.completedQuizState
                    if (completedState != null) {
                        ResultsScreen(
                            completedState = completedState,
                            onNavigateToLobby = {
                                navController.popBackStack(Screen.Lobby.route, inclusive = false)
                            },
                            onNavigateToHistory = {
                                navController.navigate(Screen.History.route) {
                                    popUpTo(Screen.Results.route) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
