package com.reflectai.data.local.dao

import androidx.room.*
import com.reflectai.data.local.entity.ReflectionEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO for Reflections
 * Provides access to reflection data
 */
@Dao
interface ReflectionDao {
    
    @Query("SELECT * FROM reflections WHERE isDismissed = 0 ORDER BY generatedAtEpochSeconds DESC")
    fun getActiveReflections(): Flow<List<ReflectionEntity>>
    
    @Query("SELECT * FROM reflections WHERE type = :type AND isDismissed = 0 ORDER BY generatedAtEpochSeconds DESC")
    fun getReflectionsByType(type: String): Flow<List<ReflectionEntity>>
    
    @Query("SELECT * FROM reflections WHERE id = :id")
    suspend fun getReflectionById(id: Long): ReflectionEntity?
    
    @Query("SELECT * FROM reflections WHERE generatedAtEpochSeconds >= :startTimestamp AND generatedAtEpochSeconds <= :endTimestamp ORDER BY generatedAtEpochSeconds DESC")
    fun getReflectionsInRange(startTimestamp: Long, endTimestamp: Long): Flow<List<ReflectionEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReflection(reflection: ReflectionEntity): Long
    
    @Update
    suspend fun updateReflection(reflection: ReflectionEntity)
    
    @Query("UPDATE reflections SET isDismissed = 1 WHERE id = :id")
    suspend fun dismissReflection(id: Long)
    
    @Query("UPDATE reflections SET isAccepted = 1 WHERE id = :id")
    suspend fun acceptReflection(id: Long)
    
    @Delete
    suspend fun deleteReflection(reflection: ReflectionEntity)
    
    @Query("DELETE FROM reflections")
    suspend fun deleteAllReflections()
}
