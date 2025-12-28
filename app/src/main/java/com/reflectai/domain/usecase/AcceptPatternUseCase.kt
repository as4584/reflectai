package com.reflectai.domain.usecase

import com.reflectai.domain.repository.UserPreferencesRepository

/**
 * Use Case: Accept a pattern insight
 * P0 Feature: Preference learning
 */
class AcceptPatternUseCase(
    private val repository: UserPreferencesRepository
) {
    suspend operator fun invoke(patternId: String) {
        repository.acceptPattern(patternId)
    }
}
