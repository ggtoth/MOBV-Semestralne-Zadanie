package sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.UserProfile
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.lobby.LobbyScreen
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.onboarding.OnboardingScreen
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.profile.ProfileScreen
import javax.inject.Inject

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Lobby : Screen("lobby")
    object Profile : Screen("profile")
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
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    mainViewModel: MainNavViewModel = hiltViewModel()
) {
    val userProfileState by mainViewModel.userProfileState.collectAsStateWithLifecycle()

    val profile = userProfileState
    if (profile == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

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
    }
}
