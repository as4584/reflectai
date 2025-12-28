package com.reflectai.domain.model

import java.time.LocalDateTime

/**
 * Domain model for Timeline items
 * Unified view of journals and reflections in chronological order
 */
sealed class TimelineItem {
    abstract val timestamp: LocalDateTime
    
    data class JournalItem(
        val entry: JournalEntry,
        override val timestamp: LocalDateTime = entry.timestamp
    ) : TimelineItem()
    
    data class ReflectionItem(
        val reflection: Reflection,
        override val timestamp: LocalDateTime = reflection.generatedAt
    ) : TimelineItem()
}
