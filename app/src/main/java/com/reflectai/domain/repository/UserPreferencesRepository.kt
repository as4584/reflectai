package com.reflectai.domain.repository

import com.reflectai.domain.model.PromptStyle
import com.reflectai.domain.model.ReflectionTime
import com.reflectai.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

/**
 * Repository for user preferences
 * P0 Feature: Preference learning (local only)
 */
interface UserPreferencesRepository {
    
    fun getPreferences(): Flow<UserPreferences>
    
    suspend fun updateReflectionTime(time: ReflectionTime)
    
    suspend fun updatePromptStyle(style: PromptStyle)
    
    suspend fun dismissPattern(patternId: String)
    
    suspend fun acceptPattern(patternId: String)
    
    suspend fun clearPreferences()
}
