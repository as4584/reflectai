package com.reflectai.domain.repository

import com.reflectai.domain.model.JournalEntry
import com.reflectai.domain.model.Mood
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

/**
 * Repository interface for Journal operations
 * Defines contract for journal data access (domain layer)
 */
interface JournalRepository {
    
    fun getAllEntries(): Flow<List<JournalEntry>>
    
    suspend fun getEntryById(id: Long): JournalEntry?
    
    fun getEntriesInRange(start: LocalDateTime, end: LocalDateTime): Flow<List<JournalEntry>>
    
    fun getEntriesByMood(mood: Mood): Flow<List<JournalEntry>>
    
    fun getEntriesByTag(tag: String): Flow<List<JournalEntry>>
    
    suspend fun createEntry(entry: JournalEntry): Long
    
    suspend fun updateEntry(entry: JournalEntry)
    
    suspend fun deleteEntry(entry: JournalEntry)
    
    suspend fun deleteEntryById(id: Long)
    
    suspend fun deleteAllEntries()
    
    suspend fun exportAllEntries(): String // Returns JSON
}
