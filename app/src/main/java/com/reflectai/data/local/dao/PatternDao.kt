package com.reflectai.data.local.dao

import androidx.room.*
import com.reflectai.data.local.entity.PatternEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO for Patterns
 * Provides access to detected pattern data
 */
@Dao
interface PatternDao {
    
    @Query("SELECT * FROM patterns ORDER BY lastDetectedEpochSeconds DESC")
    fun getAllPatterns(): Flow<List<PatternEntity>>
    
    @Query("SELECT * FROM patterns WHERE id = :id")
    suspend fun getPatternById(id: Long): PatternEntity?
    
    @Query("SELECT * FROM patterns WHERE confidence = :confidence ORDER BY occurrences DESC")
    fun getPatternsByConfidence(confidence: String): Flow<List<PatternEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPattern(pattern: PatternEntity): Long
    
    @Update
    suspend fun updatePattern(pattern: PatternEntity)
    
    @Delete
    suspend fun deletePattern(pattern: PatternEntity)
    
    @Query("DELETE FROM patterns")
    suspend fun deleteAllPatterns()
}
