package com.reflectai.data.local.dao

import androidx.room.*
import com.reflectai.data.local.entity.JournalEntryEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO for Journal Entries
 * Provides access to journal data with reactive Flow
 */
@Dao
interface JournalDao {
    
    @Query("SELECT * FROM journal_entries ORDER BY timestampEpochSeconds DESC")
    fun getAllEntries(): Flow<List<JournalEntryEntity>>
    
    @Query("SELECT * FROM journal_entries WHERE id = :id")
    suspend fun getEntryById(id: Long): JournalEntryEntity?
    
    @Query("SELECT * FROM journal_entries WHERE timestampEpochSeconds >= :startTimestamp AND timestampEpochSeconds <= :endTimestamp ORDER BY timestampEpochSeconds DESC")
    fun getEntriesInRange(startTimestamp: Long, endTimestamp: Long): Flow<List<JournalEntryEntity>>
    
    @Query("SELECT * FROM journal_entries WHERE mood = :mood ORDER BY timestampEpochSeconds DESC")
    fun getEntriesByMood(mood: String): Flow<List<JournalEntryEntity>>
    
    @Query("SELECT * FROM journal_entries WHERE tags LIKE '%' || :tag || '%' ORDER BY timestampEpochSeconds DESC")
    fun getEntriesByTag(tag: String): Flow<List<JournalEntryEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: JournalEntryEntity): Long
    
    @Update
    suspend fun updateEntry(entry: JournalEntryEntity)
    
    @Delete
    suspend fun deleteEntry(entry: JournalEntryEntity)
    
    @Query("DELETE FROM journal_entries WHERE id = :id")
    suspend fun deleteEntryById(id: Long)
    
    @Query("DELETE FROM journal_entries")
    suspend fun deleteAllEntries()
}
