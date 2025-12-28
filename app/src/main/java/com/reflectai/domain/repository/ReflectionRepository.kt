package com.reflectai.domain.repository

import com.reflectai.domain.model.Reflection
import com.reflectai.domain.model.ReflectionType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

/**
 * Repository interface for Reflection operations
 */
interface ReflectionRepository {
    
    fun getActiveReflections(): Flow<List<Reflection>>
    
    fun getReflectionsByType(type: ReflectionType): Flow<List<Reflection>>
    
    suspend fun getReflectionById(id: Long): Reflection?
    
    fun getReflectionsInRange(start: LocalDateTime, end: LocalDateTime): Flow<List<Reflection>>
    
    suspend fun createReflection(reflection: Reflection): Long
    
    suspend fun updateReflection(reflection: Reflection)
    
    suspend fun dismissReflection(id: Long)
    
    suspend fun acceptReflection(id: Long)
    
    suspend fun deleteReflection(reflection: Reflection)
    
    suspend fun deleteAllReflections()
}
