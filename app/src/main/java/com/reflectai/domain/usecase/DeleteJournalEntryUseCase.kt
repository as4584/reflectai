package com.reflectai.domain.usecase

import com.reflectai.domain.repository.JournalRepository

/**
 * Use Case: Delete Journal Entry
 * Command Pattern: Encapsulates deletion with consent requirement
 */
class DeleteJournalEntryUseCase(
    private val repository: JournalRepository
) {
    suspend operator fun invoke(entryId: Long, userConsent: Boolean): Result<Unit> {
        if (!userConsent) {
            return Result.failure(IllegalStateException("User consent required for deletion"))
        }
        
        return try {
            repository.deleteEntryById(entryId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
