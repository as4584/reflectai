package com.reflectai.domain.pattern

import com.reflectai.domain.model.PatternConfidence
import com.reflectai.domain.model.JournalEntry
import com.reflectai.domain.model.Mood
import org.junit.Test
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Tests for ThemeDetector
 * Validates: Single Responsibility, correct pattern detection
 */
class ThemeDetectorTest {
    
    private val detector = ThemeDetector()
    
    @Test
    fun `detect returns empty list when entries below minimum`() {
        val entries = listOf(
            JournalEntry(1, "work stress", LocalDateTime.now(), Mood.LOW)
        )
        
        val patterns = detector.detect(entries)
        
        assertTrue(patterns.isEmpty())
    }
    
    @Test
    fun `detect finds repeated theme above threshold`() {
        val entries = listOf(
            JournalEntry(1, "work is stressful", LocalDateTime.now(), Mood.LOW),
            JournalEntry(2, "work deadline approaching", LocalDateTime.now().minusDays(1), Mood.NEUTRAL),
            JournalEntry(3, "work meeting went well", LocalDateTime.now().minusDays(2), Mood.GOOD)
        )
        
        val patterns = detector.detect(entries)
        
        assertTrue(patterns.isNotEmpty())
        val workPattern = patterns.find { it.theme.contains("work") }
        assertTrue(workPattern != null)
        // Verify pattern was detected
        assertTrue(workPattern.theme.contains("Repeated theme"))
    }
    
    @Test
    fun `detect assigns high confidence for frequent themes`() {
        val entries = (1..10).map {
            JournalEntry(it.toLong(), "anxiety about future", LocalDateTime.now().minusDays(it.toLong()), Mood.LOW)
        }
        
        val patterns = detector.detect(entries)
        
        val anxietyPattern = patterns.find { it.theme.contains("anxiety") }
        assertEquals(PatternConfidence.HIGH, anxietyPattern?.confidence)
    }
    
    @Test
    fun `detect filters common words`() {
        val entries = listOf(
            JournalEntry(1, "the day was good", LocalDateTime.now(), Mood.GOOD),
            JournalEntry(2, "the morning was good", LocalDateTime.now().minusDays(1), Mood.GOOD),
            JournalEntry(3, "the evening was good", LocalDateTime.now().minusDays(2), Mood.GOOD)
        )
        
        val patterns = detector.detect(entries)
        
        val thePattern = patterns.find { it.theme.contains("'the'") }
        assertTrue(thePattern == null, "Common words should be filtered")
        
        val goodPattern = patterns.find { it.theme.contains("'good'") }
        assertTrue(goodPattern != null, "Significant words should be detected")
    }
    
    @Test
    fun `getPatternType returns correct type`() {
        assertEquals("REPEATED_THEME", detector.getPatternType())
    }
}
