package com.reflectai.domain.usecase

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.reflectai.domain.repository.JournalRepository
import com.reflectai.domain.repository.ReflectionRepository
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlin.test.*

/**
 * TDD: Tests for DeleteAllDataUseCase
 * Ensures consent requirements are strictly enforced
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DeleteAllDataUseCaseTest {
    
    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()
    
    private lateinit var journalRepository: JournalRepository
    private lateinit var reflectionRepository: ReflectionRepository
    private lateinit var useCase: DeleteAllDataUseCase
    
    @Before
    fun setup() {
        journalRepository = mockk()
        reflectionRepository = mockk()
        useCase = DeleteAllDataUseCase(journalRepository, reflectionRepository)
    }
    
    @Test
    fun `delete without consent should fail`() = runTest {
        // Given: No user consent
        // When: Attempt to delete
        val result = useCase(userConsent = false, confirmationText = "DELETE ALL MY DATA")
        
        // Then: Should fail
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("consent") ?: false)
        
        // Verify no deletions occurred
        coVerify(exactly = 0) { journalRepository.deleteAllEntries() }
        coVerify(exactly = 0) { reflectionRepository.deleteAllReflections() }
    }
    
    @Test
    fun `delete with wrong confirmation text should fail`() = runTest {
        // Given: Consent but wrong confirmation
        // When: Attempt to delete
        val result = useCase(userConsent = true, confirmationText = "DELETE")
        
        // Then: Should fail
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("confirmation") ?: false)
        
        // Verify no deletions occurred
        coVerify(exactly = 0) { journalRepository.deleteAllEntries() }
        coVerify(exactly = 0) { reflectionRepository.deleteAllReflections() }
    }
    
    @Test
    fun `delete with consent and correct confirmation should succeed`() = runTest {
        // Given: Proper consent and confirmation
        coEvery { journalRepository.deleteAllEntries() } just Runs
        coEvery { reflectionRepository.deleteAllReflections() } just Runs
        
        // When: Delete with proper consent
        val result = useCase(userConsent = true, confirmationText = "DELETE ALL MY DATA")
        
        // Then: Should succeed
        assertTrue(result.isSuccess)
        
        // Verify deletions occurred
        coVerify(exactly = 1) { journalRepository.deleteAllEntries() }
        coVerify(exactly = 1) { reflectionRepository.deleteAllReflections() }
    }
}
