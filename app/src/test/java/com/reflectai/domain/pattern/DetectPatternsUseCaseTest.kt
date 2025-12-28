package com.reflectai.domain.pattern

import com.reflectai.domain.model.PatternConfidence
import java.time.ZoneOffset
import com.reflectai.domain.model.JournalEntry
import com.reflectai.domain.model.Mood
import com.reflectai.domain.model.Pattern
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Test
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Tests for DetectPatternsUseCase
 * Validates: Open/Closed Principle, Dependency Inversion, orchestration logic
 */
class DetectPatternsUseCaseTest {
    
    private val mockDetector1 = mockk<PatternDetector>()
    private val mockDetector2 = mockk<PatternDetector>()
    
    private val entries = listOf(
        JournalEntry(1, "test content", LocalDateTime.now(), Mood.NEUTRAL)
    )
    
    @Test
    fun `invoke combines patterns from all detectors`() {
        val now = LocalDateTime.now()
        val pattern1 = Pattern(
            id = 1,
            theme = "Pattern 1",
            occurrences = 1,
            relatedEntryIds = listOf(1),
            firstDetected = now.toEpochSecond(ZoneOffset.UTC),
            lastDetected = now.toEpochSecond(ZoneOffset.UTC),
            confidence = PatternConfidence.HIGH
        )
        val pattern2 = Pattern(
            id = 2,
            theme = "Pattern 2",
            occurrences = 1,
            relatedEntryIds = listOf(1),
            firstDetected = now.toEpochSecond(ZoneOffset.UTC),
            lastDetected = now.toEpochSecond(ZoneOffset.UTC),
            confidence = PatternConfidence.MEDIUM
        )
        
        every { mockDetector1.detect(entries) } returns listOf(pattern1)
        every { mockDetector2.detect(entries) } returns listOf(pattern2)
        
        val useCase = DetectPatternsUseCase(listOf(mockDetector1, mockDetector2))
        val result = useCase(entries)
        
        assertTrue(result.isSuccess)
        val patterns = result.getOrNull()!!
        assertEquals(2, patterns.size)
        assertTrue(patterns.contains(pattern1))
        assertTrue(patterns.contains(pattern2))
        
        verify { mockDetector1.detect(entries) }
        verify { mockDetector2.detect(entries) }
    }
    
    @Test
    fun `invoke handles detector throwing exception`() {
        every { mockDetector1.detect(entries) } throws RuntimeException("Detector error")
        
        val useCase = DetectPatternsUseCase(listOf(mockDetector1))
        val result = useCase(entries)
        
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("Detector error") == true)
    }
    
    @Test
    fun `invoke returns empty list when no patterns detected`() {
        every { mockDetector1.detect(entries) } returns emptyList()
        every { mockDetector2.detect(entries) } returns emptyList()
        
        val useCase = DetectPatternsUseCase(listOf(mockDetector1, mockDetector2))
        val result = useCase(entries)
        
        assertTrue(result.isSuccess)
        assertTrue(result.getOrNull()!!.isEmpty())
    }
    
    @Test
    fun `detectByType calls specific detector`() {
        val now = LocalDateTime.now()
        val pattern = Pattern(
            id = 1,
            theme = "Theme pattern",
            occurrences = 1,
            relatedEntryIds = listOf(1),
            firstDetected = now.toEpochSecond(ZoneOffset.UTC),
            lastDetected = now.toEpochSecond(ZoneOffset.UTC),
            confidence = PatternConfidence.HIGH
        )
        
        every { mockDetector1.getPatternType() } returns "REPEATED_THEME"
        every { mockDetector1.detect(entries) } returns listOf(pattern)
        every { mockDetector2.getPatternType() } returns "OTHER_TYPE"
        
        val useCase = DetectPatternsUseCase(listOf(mockDetector1, mockDetector2))
        val result = useCase.detectByType(entries, "REPEATED_THEME")
        
        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrNull()!!.size)
        assertEquals(pattern, result.getOrNull()!!.first())
        
        verify { mockDetector1.detect(entries) }
        verify(exactly = 0) { mockDetector2.detect(any()) }
    }
    
    @Test
    fun `detectByType fails for unknown type`() {
        every { mockDetector1.getPatternType() } returns "TYPE1"
        
        val useCase = DetectPatternsUseCase(listOf(mockDetector1))
        val result = useCase.detectByType(entries, "UNKNOWN_TYPE")
        
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
    }
}
