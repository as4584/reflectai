package com.reflectai.domain.pattern

import com.reflectai.domain.model.JournalEntry
import com.reflectai.domain.model.Pattern
import com.reflectai.domain.model.PatternConfidence
import java.time.ZoneOffset

/**
 * AvoidanceLanguageDetector - detects avoidance language patterns
 * SOLID: Single Responsibility - only detects avoidance language
 */
class AvoidanceLanguageDetector : PatternDetector {
    
    private val avoidanceWords = listOf(
        "maybe", "might", "probably", "should", "could",
        "later", "eventually", "someday", 
        "can't decide", "not sure", "don't know", "not ready"
    )
    
    override fun detect(entries: List<JournalEntry>): List<Pattern> {
        val avoidanceCount = mutableMapOf<String, MutableSet<Long>>()
        var totalWords = 0
        
        entries.forEach { entry ->
            val content = entry.content.lowercase()
            val words = content.replace(Regex("[^a-z\\s]"), "").split(Regex("\\s+"))
            
            avoidanceWords.forEach { avoidWord ->
                // Check if the avoidance word/phrase appears in the content
                // For multi-word phrases, check the full content
                // For single words, match word boundaries
                val found = if (avoidWord.contains(" ")) {
                    content.contains(avoidWord)
                } else {
                    words.contains(avoidWord)
                }
                
                if (found) {
                    avoidanceCount.getOrPut(avoidWord) { mutableSetOf() }.add(entry.id)
                    totalWords++
                }
            }
        }
        
        val entriesWithAvoidance = avoidanceCount.values.flatMap { it }.distinct().size
        
        // Only trigger if avoidance language appears in at least 30% of entries (minimum 2 entries)
        val threshold = maxOf(2, (entries.size * 0.3).toInt())
        if (entriesWithAvoidance < threshold) return emptyList()
        
        val allRelatedIds = avoidanceCount.values.flatMap { it }.distinct()
        
        val confidence = when {
            totalWords > entries.size * 2 -> PatternConfidence.HIGH
            totalWords > entries.size -> PatternConfidence.MEDIUM
            else -> PatternConfidence.LOW
        }
        
        val topWords = avoidanceCount.entries
            .sortedByDescending { it.value.size }
            .take(3)
            .joinToString(", ") { "'${it.key}'" }
        
        return listOf(
            Pattern(
                id = "avoidance_language".hashCode().toLong(),
                theme = "Avoidance language: $topWords",
                occurrences = totalWords,
                relatedEntryIds = allRelatedIds,
                firstDetected = entries.last().timestamp.toEpochSecond(ZoneOffset.UTC),
                lastDetected = entries.first().timestamp.toEpochSecond(ZoneOffset.UTC),
                confidence = confidence
            )
        )
    }
    
    override fun getPatternType(): String = "AVOIDANCE_LANGUAGE"
}
