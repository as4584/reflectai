package com.reflectai.domain.pattern

import com.reflectai.domain.model.JournalEntry
import com.reflectai.domain.model.Pattern
import com.reflectai.domain.model.PatternConfidence
import java.time.ZoneOffset

/**
 * ThemeDetector - detects repeated themes in journal entries
 * SOLID: Single Responsibility - only detects themes
 */
class ThemeDetector : PatternDetector {
    
    private val commonWords = setOf(
        "the", "is", "at", "which", "on", "a", "an", "and", "or", "but",
        "in", "with", "to", "of", "for", "as", "by", "from", "that", "this", "it"
    )
    
    override fun detect(entries: List<JournalEntry>): List<Pattern> {
        if (entries.size < 3) return emptyList()
        
        val wordFrequency = mutableMapOf<String, MutableList<Long>>()
        
        // Extract words and track which entries contain them
        entries.forEach { entry ->
            entry.content.lowercase()
                .split("\\s+".toRegex())
                .filter { it.length > 3 && !commonWords.contains(it) }
                .forEach { word ->
                    wordFrequency.getOrPut(word) { mutableListOf() }.add(entry.id)
                }
        }
        
        val themes = wordFrequency.filter { it.value.size >= 3 }
        
        return themes.map { (word, relatedIds) ->
            Pattern(
                id = word.hashCode().toLong(),
                theme = "Repeated theme: '$word'",
                occurrences = relatedIds.size,
                relatedEntryIds = relatedIds.distinct(),
                firstDetected = entries.last().timestamp.toEpochSecond(ZoneOffset.UTC),
                lastDetected = entries.first().timestamp.toEpochSecond(ZoneOffset.UTC),
                confidence = calculateConfidence(relatedIds.size, entries.size)
            )
        }
    }
    
    private fun calculateConfidence(count: Int, totalEntries: Int): PatternConfidence {
        val ratio = count.toDouble() / totalEntries
        
        return when {
            ratio > 0.5 -> PatternConfidence.HIGH
            ratio > 0.3 -> PatternConfidence.MEDIUM
            else -> PatternConfidence.LOW
        }
    }
    
    override fun getPatternType(): String = "REPEATED_THEME"
}
