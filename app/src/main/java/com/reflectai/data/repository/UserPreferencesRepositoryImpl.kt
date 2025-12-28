package com.reflectai.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.reflectai.domain.model.PromptStyle
import com.reflectai.domain.model.ReflectionTime
import com.reflectai.domain.model.UserPreferences
import com.reflectai.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

/**
 * DataStore implementation of UserPreferencesRepository
 * P0 Feature: Preference learning (local only)
 */
class UserPreferencesRepositoryImpl(
    private val context: Context
) : UserPreferencesRepository {
    
    private object PreferencesKeys {
        val REFLECTION_TIME = stringPreferencesKey("reflection_time")
        val PROMPT_STYLE = stringPreferencesKey("prompt_style")
        val DISMISSED_PATTERNS = stringSetPreferencesKey("dismissed_patterns")
        val ACCEPTED_PATTERNS = stringSetPreferencesKey("accepted_patterns")
    }
    
    override fun getPreferences(): Flow<UserPreferences> {
        return context.dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { preferences ->
                UserPreferences(
                    preferredReflectionTime = preferences[PreferencesKeys.REFLECTION_TIME]
                        ?.let { ReflectionTime.valueOf(it) }
                        ?: ReflectionTime.EVENING,
                    promptStyle = preferences[PreferencesKeys.PROMPT_STYLE]
                        ?.let { PromptStyle.valueOf(it) }
                        ?: PromptStyle.SIMPLE,
                    dismissedPatternIds = preferences[PreferencesKeys.DISMISSED_PATTERNS] ?: emptySet(),
                    acceptedPatternIds = preferences[PreferencesKeys.ACCEPTED_PATTERNS] ?: emptySet()
                )
            }
    }
    
    override suspend fun updateReflectionTime(time: ReflectionTime) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.REFLECTION_TIME] = time.name
        }
    }
    
    override suspend fun updatePromptStyle(style: PromptStyle) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.PROMPT_STYLE] = style.name
        }
    }
    
    override suspend fun dismissPattern(patternId: String) {
        context.dataStore.edit { preferences ->
            val dismissed = preferences[PreferencesKeys.DISMISSED_PATTERNS]?.toMutableSet() ?: mutableSetOf()
            dismissed.add(patternId)
            preferences[PreferencesKeys.DISMISSED_PATTERNS] = dismissed
        }
    }
    
    override suspend fun acceptPattern(patternId: String) {
        context.dataStore.edit { preferences ->
            val accepted = preferences[PreferencesKeys.ACCEPTED_PATTERNS]?.toMutableSet() ?: mutableSetOf()
            accepted.add(patternId)
            preferences[PreferencesKeys.ACCEPTED_PATTERNS] = accepted
        }
    }
    
    override suspend fun clearPreferences() {
        context.dataStore.edit { it.clear() }
    }
}
