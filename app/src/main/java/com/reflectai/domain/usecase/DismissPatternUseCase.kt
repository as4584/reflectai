package com.reflectai.domain.usecase

import com.reflectai.domain.repository.UserPreferencesRepository

/**
 * Use Case: Dismiss a pattern insight
 * P0 Feature: Preference learning
 */
class DismissPatternUseCase(
    private val repository: UserPreferencesRepository
) {
    suspend operator fun invoke(patternId: String) {
        repository.dismissPattern(patternId)
    }
}
