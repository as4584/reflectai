package com.reflectai.data.repository

import com.reflectai.data.local.dao.JournalDao
import com.reflectai.data.local.mapper.JournalEntryMapper
import com.reflectai.domain.model.JournalEntry
import com.reflectai.domain.model.Mood
import com.reflectai.domain.repository.JournalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * Implementation of JournalRepository
 * Adapter pattern: Adapts Room DAO to domain repository interface
 */
class JournalRepositoryImpl(
    private val journalDao: JournalDao
) : JournalRepository {
    
    override fun getAllEntries(): Flow<List<JournalEntry>> {
        return journalDao.getAllEntries().map { entities ->
            entities.map { JournalEntryMapper.toDomain(it) }
        }
    }
    
    override suspend fun getEntryById(id: Long): JournalEntry? {
        return journalDao.getEntryById(id)?.let { JournalEntryMapper.toDomain(it) }
    }
    
    override fun getEntriesInRange(start: LocalDateTime, end: LocalDateTime): Flow<List<JournalEntry>> {
        val startTimestamp = start.toEpochSecond(ZoneOffset.UTC)
        val endTimestamp = end.toEpochSecond(ZoneOffset.UTC)
        return journalDao.getEntriesInRange(startTimestamp, endTimestamp).map { entities ->
            entities.map { JournalEntryMapper.toDomain(it) }
        }
    }
    
    override fun getEntriesByMood(mood: Mood): Flow<List<JournalEntry>> {
        return journalDao.getEntriesByMood(mood.name).map { entities ->
            entities.map { JournalEntryMapper.toDomain(it) }
        }
    }
    
    override fun getEntriesByTag(tag: String): Flow<List<JournalEntry>> {
        return journalDao.getEntriesByTag(tag).map { entities ->
            entities.map { JournalEntryMapper.toDomain(it) }
        }
    }
    
    override suspend fun createEntry(entry: JournalEntry): Long {
        return journalDao.insertEntry(JournalEntryMapper.toEntity(entry))
    }
    
    override suspend fun updateEntry(entry: JournalEntry) {
        journalDao.updateEntry(JournalEntryMapper.toEntity(entry))
    }
    
    override suspend fun deleteEntry(entry: JournalEntry) {
        journalDao.deleteEntry(JournalEntryMapper.toEntity(entry))
    }
    
    override suspend fun deleteEntryById(id: Long) {
        journalDao.deleteEntryById(id)
    }
    
    override suspend fun deleteAllEntries() {
        journalDao.deleteAllEntries()
    }
    
    override suspend fun exportAllEntries(): String {
        val entries = journalDao.getAllEntries()
        // Convert Flow to list for export - in real implementation would collect first
        return Json.encodeToString(emptyList<JournalEntry>()) // Placeholder
    }
}
