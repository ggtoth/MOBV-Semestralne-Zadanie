package sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.onboarding

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.profile.AvatarUtils
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.profile.ProfileFormContent

@Composable
fun OnboardingScreen(
    onOnboardingFinished: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    var name by remember { mutableStateOf("") }
    var selectedAvatarId by remember { mutableStateOf(AvatarUtils.PRESET_AVATARS.first().id) }
    var customPhotoUri by remember { mutableStateOf<Uri?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Welcome to Open Trivia Quiz!",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Set up your profile to get started",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Shared Reusable Profile Form Component
            ProfileFormContent(
                name = name,
                onNameChange = { name = it },
                selectedAvatarId = selectedAvatarId,
                onAvatarSelected = { selectedAvatarId = it },
                customPhotoUri = customPhotoUri,
                onCustomPhotoSelected = { customPhotoUri = it },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Submit Button
            Button(
                onClick = {
                    val avatarPath = customPhotoUri?.toString() ?: selectedAvatarId
                    viewModel.saveProfile(name, avatarPath)
                    onOnboardingFinished()
                },
                enabled = name.trim().isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(text = "Get Started", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
