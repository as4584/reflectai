package com.reflectai.domain.usecase

import com.reflectai.domain.model.JournalEntry
import com.reflectai.domain.repository.JournalRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use Case: Get All Journal Entries
 * Returns Flow for reactive updates
 */
class GetJournalEntriesUseCase(
    private val repository: JournalRepository
) {
    operator fun invoke(): Flow<List<JournalEntry>> {
        return repository.getAllEntries()
    }
}
