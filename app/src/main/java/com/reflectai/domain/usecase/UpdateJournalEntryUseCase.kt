package com.reflectai.domain.usecase

import com.reflectai.domain.model.JournalEntry
import com.reflectai.domain.repository.JournalRepository

class UpdateJournalEntryUseCase(
    private val repository: JournalRepository
) {
    suspend operator fun invoke(entry: JournalEntry) {
        repository.updateEntry(entry)
    }
}
