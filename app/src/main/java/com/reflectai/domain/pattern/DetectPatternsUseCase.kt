package com.reflectai.domain.pattern

import com.reflectai.domain.model.JournalEntry
import com.reflectai.domain.model.Pattern

/**
 * DetectPatternsUseCase - orchestrates pattern detection using all detector strategies
 * SOLID: Open/Closed Principle - add new detectors without modifying this class
 * SOLID: Dependency Inversion - depends on PatternDetector interface, not concrete implementations
 */
class DetectPatternsUseCase(
    private val detectors: List<PatternDetector>
) {
    
    /**
     * Detect patterns across all registered detectors
     * @param entries Journal entries to analyze
     * @return Combined list of all detected patterns from all detectors
     */
    operator fun invoke(entries: List<JournalEntry>): Result<List<Pattern>> {
        return try {
            val allPatterns = detectors.flatMap { detector ->
                detector.detect(entries)
            }
            
            Result.success(allPatterns)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Detect patterns of a specific type
     * @param entries Journal entries to analyze
     * @param patternType Type of pattern to detect
     * @return List of patterns of the specified type
     */
    fun detectByType(entries: List<JournalEntry>, patternType: String): Result<List<Pattern>> {
        return try {
            val detector = detectors.find { it.getPatternType() == patternType }
                ?: return Result.failure(IllegalArgumentException("No detector for type: $patternType"))
            
            val patterns = detector.detect(entries)
            Result.success(patterns)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
