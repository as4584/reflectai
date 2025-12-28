package com.reflectai.domain.pattern

import com.reflectai.domain.model.PatternConfidence
import com.reflectai.domain.model.JournalEntry
import com.reflectai.domain.model.Mood
import org.junit.Test
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Tests for AvoidanceLanguageDetector
 * Validates: Single Responsibility, avoidance pattern detection
 */
class AvoidanceLanguageDetectorTest {
    
    private val detector = AvoidanceLanguageDetector()
    
    @Test
    fun `detect returns empty list when no avoidance language present`() {
        val entries = listOf(
            JournalEntry(1, "I will complete my project today", LocalDateTime.now(), Mood.GOOD),
            JournalEntry(2, "I finished my tasks", LocalDateTime.now().minusDays(1), Mood.GREAT)
        )
        
        val patterns = detector.detect(entries)
        
        assertTrue(patterns.isEmpty())
    }
    
    @Test
    fun `detect identifies avoidance language when present`() {
        val entries = listOf(
            JournalEntry(1, "I might do it later", LocalDateTime.now(), Mood.NEUTRAL),
            JournalEntry(2, "Maybe I should start", LocalDateTime.now().minusDays(1), Mood.LOW),
            JournalEntry(3, "I can't decide", LocalDateTime.now().minusDays(2), Mood.LOW)
        )
        
        val patterns = detector.detect(entries)
        
        assertTrue(patterns.isNotEmpty())
        val avoidancePattern = patterns.first()
        // Verify pattern was detected
        assertTrue(avoidancePattern.theme.contains("Avoidance"))
        assertTrue(avoidancePattern.theme.contains("avoidance") || avoidancePattern.theme.contains("Avoidance"))
    }
    
    @Test
    fun `detect assigns confidence based on frequency`() {
        val entriesWithHighAvoidance = (1..5).map {
            JournalEntry(
                it.toLong(),
                "maybe later I should probably try but I can't decide",
                LocalDateTime.now().minusDays(it.toLong()),
                Mood.NEUTRAL
            )
        }
        
        val patterns = detector.detect(entriesWithHighAvoidance)
        
        assertTrue(patterns.isNotEmpty())
        assertEquals(PatternConfidence.HIGH, patterns.first().confidence)
    }
    
    @Test
    fun `detect requires minimum occurrences`() {
        val entries = listOf(
            JournalEntry(1, "I might go", LocalDateTime.now(), Mood.NEUTRAL),
            JournalEntry(2, "regular content", LocalDateTime.now().minusDays(1), Mood.GOOD)
        )
        
        val patterns = detector.detect(entries)
        
        assertTrue(patterns.isEmpty(), "Below threshold should not trigger pattern")
    }
    
    @Test
    fun `getPatternType returns correct type`() {
        assertEquals("AVOIDANCE_LANGUAGE", detector.getPatternType())
    }
}
