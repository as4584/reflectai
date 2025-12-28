package com.reflectai.domain.pattern

import com.reflectai.domain.model.PatternConfidence
import com.reflectai.domain.model.JournalEntry
import com.reflectai.domain.model.Mood
import org.junit.Test
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Tests for ContradictionDetector
 * Validates: Single Responsibility, contradiction detection
 */
class ContradictionDetectorTest {
    
    private val detector = ContradictionDetector()
    
    @Test
    fun `detect returns empty list when no contradictions present`() {
        val entries = listOf(
            JournalEntry(1, "I love my work", LocalDateTime.now(), Mood.GOOD),
            JournalEntry(2, "I enjoy my projects", LocalDateTime.now().minusDays(1), Mood.GOOD)
        )
        
        val patterns = detector.detect(entries)
        
        assertTrue(patterns.isEmpty())
    }
    
    @Test
    fun `detect returns empty list when entries below minimum`() {
        val entries = listOf(
            JournalEntry(1, "I love this but hate that", LocalDateTime.now(), Mood.NEUTRAL)
        )
        
        val patterns = detector.detect(entries)
        
        assertTrue(patterns.isEmpty())
    }
    
    @Test
    fun `detect identifies contradictory statements`() {
        val entries = listOf(
            JournalEntry(1, "I love my job", LocalDateTime.now(), Mood.GOOD),
            JournalEntry(2, "I hate my job", LocalDateTime.now().minusDays(1), Mood.LOW)
        )
        
        val patterns = detector.detect(entries)
        
        assertTrue(patterns.isNotEmpty())
        val contradiction = patterns.first()
        // Verify pattern was detected
        assertTrue(contradiction.theme.contains("Contradictory"))
        assertTrue(contradiction.theme.contains("love") || contradiction.theme.contains("hate"))
    }
    
    @Test
    fun `detect assigns high confidence for multiple contradictions`() {
        val entries = listOf(
            JournalEntry(1, "I love this, I want it, and I will do it", LocalDateTime.now(), Mood.GOOD),
            JournalEntry(2, "I hate this, I don't want it, and I won't do it", LocalDateTime.now().minusDays(1), Mood.LOW)
        )
        
        val patterns = detector.detect(entries)
        
        assertTrue(patterns.isNotEmpty())
        assertEquals(PatternConfidence.HIGH, patterns.first().confidence)
        assertTrue(patterns.first().occurrences >= 3)
    }
    
    @Test
    fun `detect assigns medium confidence for two contradictions`() {
        val entries = listOf(
            JournalEntry(1, "I should and I can do this", LocalDateTime.now(), Mood.NEUTRAL),
            JournalEntry(2, "I shouldn't and I cannot do this", LocalDateTime.now().minusDays(1), Mood.LOW)
        )
        
        val patterns = detector.detect(entries)
        
        assertEquals(PatternConfidence.MEDIUM, patterns.first().confidence)
        assertEquals(2, patterns.first().occurrences)
    }
    
    @Test
    fun `detect is case insensitive`() {
        val entries = listOf(
            JournalEntry(1, "I LOVE this", LocalDateTime.now(), Mood.GOOD),
            JournalEntry(2, "i hate this", LocalDateTime.now().minusDays(1), Mood.LOW)
        )
        
        val patterns = detector.detect(entries)
        
        assertTrue(patterns.isNotEmpty())
    }
    
    @Test
    fun `getPatternType returns correct type`() {
        assertEquals("CONTRADICTION", detector.getPatternType())
    }
}
