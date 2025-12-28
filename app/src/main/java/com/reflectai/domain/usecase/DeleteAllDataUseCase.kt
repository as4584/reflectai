package com.reflectai.domain.usecase

import com.reflectai.domain.repository.JournalRepository
import com.reflectai.domain.repository.ReflectionRepository

/**
 * Use Case: Delete All Data
 * Command Pattern with strict consent requirement
 * This is a nuclear option - requires explicit user confirmation
 */
class DeleteAllDataUseCase(
    private val journalRepository: JournalRepository,
    private val reflectionRepository: ReflectionRepository
) {
    suspend operator fun invoke(
        userConsent: Boolean,
        confirmationText: String
    ): Result<Unit> {
        // Require both consent flag AND confirmation text
        if (!userConsent) {
            return Result.failure(IllegalStateException("User consent required for deletion"))
        }
        
        if (confirmationText != REQUIRED_CONFIRMATION) {
            return Result.failure(IllegalStateException("Incorrect confirmation text"))
        }
        
        return try {
            // Delete all journals
            journalRepository.deleteAllEntries()
            
            // Delete all reflections
            reflectionRepository.deleteAllReflections()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    companion object {
        const val REQUIRED_CONFIRMATION = "DELETE ALL MY DATA"
    }
}
