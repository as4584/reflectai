package com.reflectai.domain.repository

import com.reflectai.domain.model.TimelineItem
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

/**
 * Repository interface for Timeline operations
 * Combines journals and reflections chronologically
 */
interface TimelineRepository {
    
    fun getTimelineItems(): Flow<List<TimelineItem>>
    
    fun getTimelineItemsInRange(start: LocalDateTime, end: LocalDateTime): Flow<List<TimelineItem>>
    
    fun getTimelineItemsByMood(mood: String): Flow<List<TimelineItem>>
    
    fun getTimelineItemsByTag(tag: String): Flow<List<TimelineItem>>
}
