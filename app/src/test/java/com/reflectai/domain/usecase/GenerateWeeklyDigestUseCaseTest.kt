package com.reflectai.domain.usecase

import com.reflectai.domain.model.Reflection
import com.reflectai.domain.model.ReflectionType
import com.reflectai.domain.repository.JournalRepository
import com.reflectai.domain.repository.ReflectionRepository
import io.mockk.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GenerateWeeklyDigestUseCaseTest {
    
    private lateinit var journalRepository: JournalRepository
    private lateinit var reflectionRepository: ReflectionRepository
    private lateinit var useCase: GenerateWeeklyDigestUseCase
    
    @Before
    fun setup() {
        journalRepository = mockk()
        reflectionRepository = mockk()
        useCase = GenerateWeeklyDigestUseCase(journalRepository, reflectionRepository)
    }
    
    @Test
    fun `invoke generates weekly digest with entries`() = runTest {
        val now = LocalDateTime.now()
        val entries = listOf(
            com.reflectai.domain.model.JournalEntry(
                id = 1,
                content = "Entry one",
                timestamp = now.minusDays(1),
                mood = com.reflectai.domain.model.Mood.GOOD,
                tags = emptyList()
            ),
            com.reflectai.domain.model.JournalEntry(
                id = 2,
                content = "Entry two",
                timestamp = now.minusDays(3),
                mood = com.reflectai.domain.model.Mood.GOOD,
                tags = emptyList()
            ),
            com.reflectai.domain.model.JournalEntry(
                id = 3,
                content = "Entry three",
                timestamp = now.minusDays(5),
                mood = com.reflectai.domain.model.Mood.GREAT,
                tags = emptyList()
            )
        )
        
        coEvery { journalRepository.getEntriesInRange(any(), any()) } returns flowOf(entries)
        coEvery { reflectionRepository.createReflection(any()) } returns 1L
        
        val result = useCase()
        
        assertTrue(result.isSuccess)
        val reflection = result.getOrNull()!!
        assertEquals(ReflectionType.WEEKLY_DIGEST, reflection.type)
        assertTrue(reflection.content.contains("3 journal entries"))
        assertTrue(reflection.content.contains("GOOD"))
        
        coVerify { reflectionRepository.createReflection(any()) }
    }
    
    @Test
    fun `invoke generates digest for empty week`() = runTest {
        coEvery { journalRepository.getEntriesInRange(any(), any()) } returns flowOf(emptyList())
        coEvery { reflectionRepository.createReflection(any()) } returns 1L
        
        val result = useCase()
        
        assertTrue(result.isSuccess)
        val reflection = result.getOrNull()!!
        assertEquals(ReflectionType.WEEKLY_DIGEST, reflection.type)
        assertTrue(reflection.content.contains("No journal entries"))
        
        coVerify { reflectionRepository.createReflection(any()) }
    }
    
    @Test
    fun `invoke returns failure on exception`() = runTest {
        coEvery { journalRepository.getEntriesInRange(any(), any()) } throws Exception("Database error")
        
        val result = useCase()
        
        assertTrue(result.isFailure)
    }
}
