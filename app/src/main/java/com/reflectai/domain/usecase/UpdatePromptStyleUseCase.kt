package com.reflectai.domain.usecase

import com.reflectai.domain.model.PromptStyle
import com.reflectai.domain.repository.UserPreferencesRepository

/**
 * Use Case: Update user's preferred prompt style
 * P0 Feature: Preference learning
 */
class UpdatePromptStyleUseCase(
    private val repository: UserPreferencesRepository
) {
    suspend operator fun invoke(style: PromptStyle) {
        repository.updatePromptStyle(style)
    }
}
