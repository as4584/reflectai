package com.reflectai.domain.usecase

import com.reflectai.domain.model.JournalEntry
import com.reflectai.domain.repository.JournalRepository

/**
 * Use Case: Create Journal Entry
 * Command Pattern: Encapsulates the action of creating a journal entry
 */
class CreateJournalEntryUseCase(
    private val repository: JournalRepository
) {
    suspend operator fun invoke(entry: JournalEntry): Result<Long> {
        return try {
            val id = repository.createEntry(entry)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
