package com.reflectai.data.repository

import com.reflectai.data.local.dao.ReflectionDao
import com.reflectai.data.local.mapper.ReflectionMapper
import com.reflectai.domain.model.Reflection
import com.reflectai.domain.model.ReflectionType
import com.reflectai.domain.repository.ReflectionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * Implementation of ReflectionRepository
 */
class ReflectionRepositoryImpl(
    private val reflectionDao: ReflectionDao
) : ReflectionRepository {
    
    override fun getActiveReflections(): Flow<List<Reflection>> {
        return reflectionDao.getActiveReflections().map { entities ->
            entities.map { ReflectionMapper.toDomain(it) }
        }
    }
    
    override fun getReflectionsByType(type: ReflectionType): Flow<List<Reflection>> {
        return reflectionDao.getReflectionsByType(type.name).map { entities ->
            entities.map { ReflectionMapper.toDomain(it) }
        }
    }
    
    override suspend fun getReflectionById(id: Long): Reflection? {
        return reflectionDao.getReflectionById(id)?.let { ReflectionMapper.toDomain(it) }
    }
    
    override fun getReflectionsInRange(start: LocalDateTime, end: LocalDateTime): Flow<List<Reflection>> {
        val startTimestamp = start.toEpochSecond(ZoneOffset.UTC)
        val endTimestamp = end.toEpochSecond(ZoneOffset.UTC)
        return reflectionDao.getReflectionsInRange(startTimestamp, endTimestamp).map { entities ->
            entities.map { ReflectionMapper.toDomain(it) }
        }
    }
    
    override suspend fun createReflection(reflection: Reflection): Long {
        return reflectionDao.insertReflection(ReflectionMapper.toEntity(reflection))
    }
    
    override suspend fun updateReflection(reflection: Reflection) {
        reflectionDao.updateReflection(ReflectionMapper.toEntity(reflection))
    }
    
    override suspend fun dismissReflection(id: Long) {
        reflectionDao.dismissReflection(id)
    }
    
    override suspend fun acceptReflection(id: Long) {
        reflectionDao.acceptReflection(id)
    }
    
    override suspend fun deleteReflection(reflection: Reflection) {
        reflectionDao.deleteReflection(ReflectionMapper.toEntity(reflection))
    }
    
    override suspend fun deleteAllReflections() {
        reflectionDao.deleteAllReflections()
    }
}
