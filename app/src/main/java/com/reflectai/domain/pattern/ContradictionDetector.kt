package com.reflectai.domain.pattern

import com.reflectai.domain.model.JournalEntry
import com.reflectai.domain.model.Pattern
import com.reflectai.domain.model.PatternConfidence
import java.time.ZoneOffset

/**
 * ContradictionDetector - detects contradictory statements within journal entries
 * SOLID: Single Responsibility - only detects contradictions
 */
class ContradictionDetector : PatternDetector {
    
    private val contradictionPairs = listOf(
        Pair("love", "hate"),
        Pair("want", "don't want"),
        Pair("need", "don't need"),
        Pair("should", "shouldn't"),
        Pair("can", "cannot"),
        Pair("will", "won't"),
        Pair("must", "must not"),
        Pair("always", "never"),
        Pair("important", "doesn't matter"),
        Pair("care", "don't care")
    )
    
    override fun detect(entries: List<JournalEntry>): List<Pattern> {
        if (entries.size < 2) return emptyList()
        
        val contradictions = mutableListOf<Pair<String, String>>()
        val relatedIds = mutableListOf<Long>()
        
        // Check for contradictory keywords across entries
        for (pair in contradictionPairs) {
            val firstEntries = entries.filter { it.content.contains(pair.first, ignoreCase = true) }
            val secondEntries = entries.filter { it.content.contains(pair.second, ignoreCase = true) }
            
            if (firstEntries.isNotEmpty() && secondEntries.isNotEmpty()) {
                contradictions.add(pair)
                relatedIds.addAll(firstEntries.map { it.id })
                relatedIds.addAll(secondEntries.map { it.id })
            }
        }
        
        if (contradictions.isEmpty()) return emptyList()
        
        val confidence = when {
            contradictions.size >= 3 -> PatternConfidence.HIGH
            contradictions.size == 2 -> PatternConfidence.MEDIUM
            else -> PatternConfidence.LOW
        }
        
        val contradictionList = contradictions.joinToString(", ") { "'${it.first}' vs '${it.second}'" }
        
        return listOf(
            Pattern(
                id = "contradiction".hashCode().toLong(),
                theme = "Contradictory statements: $contradictionList",
                occurrences = contradictions.size,
                relatedEntryIds = relatedIds.distinct(),
                firstDetected = entries.last().timestamp.toEpochSecond(ZoneOffset.UTC),
                lastDetected = entries.first().timestamp.toEpochSecond(ZoneOffset.UTC),
                confidence = confidence
            )
        )
    }
    
    override fun getPatternType(): String = "CONTRADICTION"
}
