package com.reflectai.data.repository

import com.reflectai.data.local.dao.JournalDao
import com.reflectai.data.local.dao.ReflectionDao
import com.reflectai.data.local.mapper.JournalEntryMapper
import com.reflectai.data.local.mapper.ReflectionMapper
import com.reflectai.domain.model.TimelineItem
import com.reflectai.domain.repository.TimelineRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * Implementation of TimelineRepository
 * Combines journal entries and reflections into chronological timeline
 */
class TimelineRepositoryImpl(
    private val journalDao: JournalDao,
    private val reflectionDao: ReflectionDao
) : TimelineRepository {
    
    override fun getTimelineItems(): Flow<List<TimelineItem>> {
        return combine(
            journalDao.getAllEntries(),
            reflectionDao.getActiveReflections()
        ) { journals, reflections ->
            val items = mutableListOf<TimelineItem>()
            
            items.addAll(journals.map { 
                TimelineItem.JournalItem(JournalEntryMapper.toDomain(it)) 
            })
            
            items.addAll(reflections.map { 
                TimelineItem.ReflectionItem(ReflectionMapper.toDomain(it)) 
            })
            
            items.sortedByDescending { it.timestamp }
        }
    }
    
    override fun getTimelineItemsInRange(start: LocalDateTime, end: LocalDateTime): Flow<List<TimelineItem>> {
        val startTimestamp = start.toEpochSecond(ZoneOffset.UTC)
        val endTimestamp = end.toEpochSecond(ZoneOffset.UTC)
        
        return combine(
            journalDao.getEntriesInRange(startTimestamp, endTimestamp),
            reflectionDao.getReflectionsInRange(startTimestamp, endTimestamp)
        ) { journals, reflections ->
            val items = mutableListOf<TimelineItem>()
            
            items.addAll(journals.map { 
                TimelineItem.JournalItem(JournalEntryMapper.toDomain(it)) 
            })
            
            items.addAll(reflections.map { 
                TimelineItem.ReflectionItem(ReflectionMapper.toDomain(it)) 
            })
            
            items.sortedByDescending { it.timestamp }
        }
    }
    
    override fun getTimelineItemsByMood(mood: String): Flow<List<TimelineItem>> {
        return journalDao.getEntriesByMood(mood).combine(
            reflectionDao.getActiveReflections()
        ) { journals, reflections ->
            val items = mutableListOf<TimelineItem>()
            
            items.addAll(journals.map { 
                TimelineItem.JournalItem(JournalEntryMapper.toDomain(it)) 
            })
            
            items.sortedByDescending { it.timestamp }
        }
    }
    
    override fun getTimelineItemsByTag(tag: String): Flow<List<TimelineItem>> {
        return journalDao.getEntriesByTag(tag).combine(
            reflectionDao.getActiveReflections()
        ) { journals, reflections ->
            val items = mutableListOf<TimelineItem>()
            
            items.addAll(journals.map { 
                TimelineItem.JournalItem(JournalEntryMapper.toDomain(it)) 
            })
            
            items.sortedByDescending { it.timestamp }
        }
    }
}
