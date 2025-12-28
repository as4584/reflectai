package com.reflectai.domain.pattern

import com.reflectai.domain.model.JournalEntry
import com.reflectai.domain.model.Mood
import com.reflectai.domain.model.Pattern
import com.reflectai.domain.model.PatternConfidence
import java.time.ZoneOffset

/**
 * EmotionalTrendDetector - detects trends in emotional states
 * SOLID: Single Responsibility - only detects mood trends
 */
class EmotionalTrendDetector : PatternDetector {
    
    override fun detect(entries: List<JournalEntry>): List<Pattern> {
        if (entries.size < 5) return emptyList()
        
        val sortedEntries = entries.sortedBy { it.timestamp }
        val moodValues = sortedEntries.mapNotNull { moodToValue(it.mood) }
        
        if (moodValues.size < 5) return emptyList()
        
        val increasing = moodValues.zipWithNext { a, b -> b > a }.count { it }
        val decreasing = moodValues.zipWithNext { a, b -> b < a }.count { it }
        
        val total = moodValues.size - 1
        val threshold = (total * 0.6).toInt()
        
        val relatedIds = sortedEntries.map { it.id }
        
        return when {
            decreasing >= threshold -> listOf(
                Pattern(
                    id = "emotional_trend_declining".hashCode().toLong(),
                    theme = "Declining mood trend",
                    occurrences = decreasing,
                    relatedEntryIds = relatedIds,
                    firstDetected = sortedEntries.first().timestamp.toEpochSecond(ZoneOffset.UTC),
                    lastDetected = sortedEntries.last().timestamp.toEpochSecond(ZoneOffset.UTC),
                    confidence = PatternConfidence.HIGH
                )
            )
            
            increasing >= threshold -> listOf(
                Pattern(
                    id = "emotional_trend_improving".hashCode().toLong(),
                    theme = "Improving mood trend",
                    occurrences = increasing,
                    relatedEntryIds = relatedIds,
                    firstDetected = sortedEntries.first().timestamp.toEpochSecond(ZoneOffset.UTC),
                    lastDetected = sortedEntries.last().timestamp.toEpochSecond(ZoneOffset.UTC),
                    confidence = PatternConfidence.HIGH
                )
            )
            
            else -> emptyList()
        }
    }
    
    private fun moodToValue(mood: Mood?): Int? = when (mood) {
        Mood.DIFFICULT -> 1
        Mood.LOW -> 2
        Mood.NEUTRAL -> 3
        Mood.GOOD -> 4
        Mood.GREAT -> 5
        null -> null
    }
    
    override fun getPatternType(): String = "EMOTIONAL_TREND"
}
