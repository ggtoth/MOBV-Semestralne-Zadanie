package sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.QuizSetupConfig
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.UserProfile
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferencesRepository(private val context: Context) {

    private val gson = Gson()

    private object PreferencesKeys {
        val KEY_USER_NAME = stringPreferencesKey("user_name")
        val KEY_AVATAR_URI = stringPreferencesKey("avatar_uri")
        val KEY_IS_ONBOARDING_COMPLETED = booleanPreferencesKey("is_onboarding_completed")
        val KEY_LAST_ACTIVE_TIMESTAMP = longPreferencesKey("last_active_timestamp")
        val KEY_QUIZ_CONFIG = stringPreferencesKey("quiz_config")
    }

    private val safePreferencesFlow: Flow<Preferences> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }

    val userProfileFlow: Flow<UserProfile> = safePreferencesFlow
        .map { preferences ->
            val name = preferences[PreferencesKeys.KEY_USER_NAME] ?: ""
            val avatarUri = preferences[PreferencesKeys.KEY_AVATAR_URI]
            val isOnboardingCompleted = preferences[PreferencesKeys.KEY_IS_ONBOARDING_COMPLETED] ?: false

            UserProfile(
                name = name,
                avatarUri = avatarUri,
                isOnboardingCompleted = isOnboardingCompleted
            )
        }

    val lastActiveTimestampFlow: Flow<Long?> = safePreferencesFlow
        .map { preferences ->
            preferences[PreferencesKeys.KEY_LAST_ACTIVE_TIMESTAMP]
        }

    val quizConfigFlow: Flow<QuizSetupConfig> = safePreferencesFlow
        .map { preferences ->
            preferences[PreferencesKeys.KEY_QUIZ_CONFIG]?.let { json ->
                runCatching { gson.fromJson(json, QuizSetupConfig::class.java) }.getOrNull()
            } ?: QuizSetupConfig()
        }

    suspend fun saveQuizConfig(config: QuizSetupConfig) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.KEY_QUIZ_CONFIG] = gson.toJson(config)
        }
    }

    suspend fun updateLastActiveTimestamp(timestamp: Long = System.currentTimeMillis()) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.KEY_LAST_ACTIVE_TIMESTAMP] = timestamp
        }
    }

    suspend fun saveUserProfile(name: String, avatarUri: String?) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.KEY_USER_NAME] = name
            if (avatarUri != null) {
                preferences[PreferencesKeys.KEY_AVATAR_URI] = avatarUri
            } else {
                preferences.remove(PreferencesKeys.KEY_AVATAR_URI)
            }
            preferences[PreferencesKeys.KEY_IS_ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.KEY_IS_ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun clearProfile() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
