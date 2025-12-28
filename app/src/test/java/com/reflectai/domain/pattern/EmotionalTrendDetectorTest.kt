package com.reflectai.domain.pattern

import com.reflectai.domain.model.PatternConfidence
import com.reflectai.domain.model.JournalEntry
import com.reflectai.domain.model.Mood
import org.junit.Test
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Tests for EmotionalTrendDetector
 * Validates: Single Responsibility, trend detection accuracy
 */
class EmotionalTrendDetectorTest {
    
    private val detector = EmotionalTrendDetector()
    
    @Test
    fun `detect returns empty list when entries below minimum`() {
        val entries = listOf(
            JournalEntry(1, "content", LocalDateTime.now(), Mood.GOOD),
            JournalEntry(2, "content", LocalDateTime.now().minusDays(1), Mood.NEUTRAL)
        )
        
        val patterns = detector.detect(entries)
        
        assertTrue(patterns.isEmpty())
    }
    
    @Test
    fun `detect identifies declining mood trend`() {
        val entries = listOf(
            JournalEntry(1, "feeling great", LocalDateTime.now().minusDays(4), Mood.GREAT),
            JournalEntry(2, "feeling good", LocalDateTime.now().minusDays(3), Mood.GOOD),
            JournalEntry(3, "feeling okay", LocalDateTime.now().minusDays(2), Mood.NEUTRAL),
            JournalEntry(4, "feeling low", LocalDateTime.now().minusDays(1), Mood.LOW),
            JournalEntry(5, "feeling difficult", LocalDateTime.now(), Mood.DIFFICULT)
        )
        
        val patterns = detector.detect(entries)
        
        assertTrue(patterns.isNotEmpty())
        val decliningPattern = patterns.find { it.theme.contains("declining") || it.theme.contains("Declining") }
        assertTrue(decliningPattern != null)
        // Verify pattern was detected
        assertTrue(decliningPattern != null)
        assertEquals(PatternConfidence.HIGH, decliningPattern?.confidence)
    }
    
    @Test
    fun `detect identifies improving mood trend`() {
        val entries = listOf(
            JournalEntry(1, "feeling difficult", LocalDateTime.now().minusDays(4), Mood.DIFFICULT),
            JournalEntry(2, "feeling low", LocalDateTime.now().minusDays(3), Mood.LOW),
            JournalEntry(3, "feeling okay", LocalDateTime.now().minusDays(2), Mood.NEUTRAL),
            JournalEntry(4, "feeling good", LocalDateTime.now().minusDays(1), Mood.GOOD),
            JournalEntry(5, "feeling great", LocalDateTime.now(), Mood.GREAT)
        )
        
        val patterns = detector.detect(entries)
        
        val improvingPattern = patterns.find { it.theme.contains("improving") || it.theme.contains("Improving") }
        assertTrue(improvingPattern != null)
        // Verify pattern was detected
        assertTrue(improvingPattern.theme.contains("Improving"))
    }
    
    @Test
    fun `detect returns empty for stable mood`() {
        val entries = (1..5).map {
            JournalEntry(it.toLong(), "content", LocalDateTime.now().minusDays(it.toLong()), Mood.NEUTRAL)
        }
        
        val patterns = detector.detect(entries)
        
        assertTrue(patterns.isEmpty(), "Stable mood should not produce trend pattern")
    }
    
    @Test
    fun `getPatternType returns correct type`() {
        assertEquals("EMOTIONAL_TREND", detector.getPatternType())
    }
}
