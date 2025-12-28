package com.reflectai.domain.journal

import com.reflectai.domain.model.JournalEntry
import com.reflectai.domain.model.Mood
import com.reflectai.domain.repository.JournalRepository
import com.reflectai.domain.usecase.CreateJournalEntryUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Tests for CreateJournalEntryUseCase
 * Validates: Single Responsibility, repository interaction
 */
class CreateJournalEntryUseCaseTest {
    
    private val repository = mockk<JournalRepository>(relaxed = true)
    private val useCase = CreateJournalEntryUseCase(repository)
    
    @Test
    fun `invoke creates journal entry successfully`() = runTest {
        val entry = JournalEntry(
            id = 0,
            content = "Test entry",
            timestamp = LocalDateTime.now(),
            mood = Mood.GOOD
        )
        coEvery { repository.createEntry(any()) } returns 1L
        
        val result = useCase(entry)
        
        assertTrue(result.isSuccess)
        assertEquals(1L, result.getOrNull())
        coVerify { repository.createEntry(entry) }
    }
    
    @Test
    fun `invoke handles repository failure`() = runTest {
        val entry = JournalEntry(
            id = 0,
            content = "Test entry",
            timestamp = LocalDateTime.now(),
            mood = Mood.GOOD
        )
        val exception = RuntimeException("Database error")
        coEvery { repository.createEntry(any()) } throws exception
        
        val result = useCase(entry)
        
        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
    }
}
