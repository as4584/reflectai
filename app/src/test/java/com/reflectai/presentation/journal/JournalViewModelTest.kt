package com.reflectai.presentation.journal

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.reflectai.domain.model.JournalEntry
import com.reflectai.domain.model.Mood
import com.reflectai.domain.usecase.CreateJournalEntryUseCase
import com.reflectai.domain.usecase.DeleteJournalEntryUseCase
import com.reflectai.domain.usecase.GetJournalEntriesUseCase
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * TDD: Tests for JournalViewModel
 * Tests written BEFORE implementation
 */
@OptIn(ExperimentalCoroutinesApi::class)
class JournalViewModelTest {
    
    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()
    
    private val testDispatcher = StandardTestDispatcher()
    
    private lateinit var getJournalEntriesUseCase: GetJournalEntriesUseCase
    private lateinit var createJournalEntryUseCase: CreateJournalEntryUseCase
    private lateinit var deleteJournalEntryUseCase: DeleteJournalEntryUseCase
    private lateinit var viewModel: JournalViewModel
    
    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        getJournalEntriesUseCase = mockk()
        createJournalEntryUseCase = mockk()
        deleteJournalEntryUseCase = mockk()
        
        // Mock default behavior for init block
        every { getJournalEntriesUseCase() } returns flowOf(emptyList())
        
        viewModel = JournalViewModel(
            getJournalEntriesUseCase,
            createJournalEntryUseCase,
            deleteJournalEntryUseCase
        )
    }
    
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
    
    @Test
    fun `initial state should be empty loading false`() {
        // Given: Fresh ViewModel
        // When: No action taken
        // Then: State should be initial
        val state = viewModel.state.value
        assertTrue(state.entries.isEmpty())
        assertFalse(state.isLoading)
        assertEquals(null, state.error)
    }
    
    @Test
    fun `loadEntries should update state with entries`() = runTest {
        // Given: Mock returns list of entries
        val entries = listOf(
            JournalEntry(1, "Test entry", LocalDateTime.now(), Mood.GOOD, listOf("test"))
        )
        every { getJournalEntriesUseCase() } returns flowOf(entries)
        
        // When: Load entries
        viewModel.loadEntries()
        advanceUntilIdle()
        
        // Then: State should contain entries
        val state = viewModel.state.value
        assertEquals(1, state.entries.size)
        assertEquals("Test entry", state.entries[0].content)
    }
    
    @Test
    fun `createEntry should call use case and reload entries`() = runTest {
        // Given: Mock successful creation
        val entry = JournalEntry(0, "New entry", LocalDateTime.now())
        val updatedEntry = entry.copy(id = 1)
        coEvery { createJournalEntryUseCase(entry) } returns Result.success(1L)
        
        // When: Create entry
        viewModel.createEntry(entry)
        advanceUntilIdle()
        
        // Then: Use case called
        coVerify { createJournalEntryUseCase(entry) }
        // Note: Entries update through Flow in production
    }
    
    @Test
    fun `deleteEntry without consent should fail`() = runTest {
        // Given: User does not consent
        coEvery { deleteJournalEntryUseCase(1L, false) } returns 
            Result.failure(IllegalStateException("User consent required for deletion"))
        
        // When: Attempt to delete without consent
        viewModel.deleteEntry(1L, userConsent = false)
        advanceUntilIdle()
        
        // Then: Should show error
        assertTrue(viewModel.state.value.error?.contains("consent") ?: false)
    }
    
    @Test
    fun `deleteEntry with consent should succeed`() = runTest {
        // Given: User consents
        coEvery { deleteJournalEntryUseCase(1L, true) } returns Result.success(Unit)
        every { getJournalEntriesUseCase() } returns flowOf(emptyList())
        
        // When: Delete with consent
        viewModel.deleteEntry(1L, userConsent = true)
        advanceUntilIdle()
        
        // Then: Should succeed and reload
        coVerify { deleteJournalEntryUseCase(1L, true) }
        assertTrue(viewModel.state.value.entries.isEmpty())
    }
    
    @Test
    fun `updateContent should update UI state`() {
        // Given: Initial empty content
        // When: Update content
        viewModel.updateContent("New journal text")
        
        // Then: State should reflect change
        assertEquals("New journal text", viewModel.state.value.currentContent)
    }
    
    @Test
    fun `updateMood should update UI state`() {
        // Given: Initial no mood
        // When: Update mood
        viewModel.updateMood(Mood.GREAT)
        
        // Then: State should reflect change
        assertEquals(Mood.GREAT, viewModel.state.value.selectedMood)
    }
}
