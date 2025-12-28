package com.reflectai.domain.pattern

import com.reflectai.domain.model.JournalEntry
import com.reflectai.domain.model.Pattern

/**
 * Pattern Detector Strategy Interface
 * SOLID: Open/Closed Principle - add new detectors without modifying existing code
 */
interface PatternDetector {
    /**
     * Detect patterns in a list of journal entries
     * @param entries Journal entries to analyze
     * @return List of detected patterns with confidence levels
     */
    fun detect(entries: List<JournalEntry>): List<Pattern>
    
    /**
     * Type of pattern this detector identifies
     */
    fun getPatternType(): String
}
