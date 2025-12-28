package com.reflectai.presentation.timeline

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.reflectai.domain.model.*
import com.reflectai.domain.usecase.GetTimelineUseCase
import io.mockk.clearMocks
import io.mockk.every
import io.mockk.mockk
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
 * TDD: Tests for TimelineViewModel
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TimelineViewModelTest {
    
    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()
    
    private val testDispatcher = StandardTestDispatcher()
    
    private lateinit var getTimelineUseCase: GetTimelineUseCase
    private lateinit var viewModel: TimelineViewModel
    
    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        getTimelineUseCase = mockk()
        
        // Mock default behavior for init block
        every { getTimelineUseCase() } returns flowOf(emptyList())
        
        viewModel = TimelineViewModel(getTimelineUseCase)
    }
    
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
    
    @Test
    fun `initial state should be empty loading false`() {
        val state = viewModel.state.value
        assertTrue(state.items.isEmpty())
        assertFalse(state.isLoading)
    }
    
    @Test
    fun `loadTimeline should update state with items`() = runTest {
        // Given: Mock returns mixed timeline items
        val journal = JournalEntry(1, "Journal", LocalDateTime.now(), Mood.GOOD)
        val reflection = Reflection(1, ReflectionType.DAILY_SUMMARY, "Summary", LocalDateTime.now())
        val items = listOf(
            TimelineItem.JournalItem(journal),
            TimelineItem.ReflectionItem(reflection)
        )
        every { getTimelineUseCase() } returns flowOf(items)
        
        // When: Load timeline
        viewModel.loadTimeline()
        advanceUntilIdle()
        
        // Then: State should contain items
        assertEquals(2, viewModel.state.value.items.size)
    }
    
    @Test
    fun `filterByMood should filter journal items only`() = runTest {
        // Given: Timeline with mixed items
        val journal1 = JournalEntry(1, "Happy", LocalDateTime.now(), Mood.GREAT)
        val journal2 = JournalEntry(2, "Sad", LocalDateTime.now(), Mood.LOW)
        val reflection = Reflection(1, ReflectionType.PATTERN_INSIGHT, "Pattern", LocalDateTime.now())
        val items = listOf(
            TimelineItem.JournalItem(journal1),
            TimelineItem.JournalItem(journal2),
            TimelineItem.ReflectionItem(reflection)
        )
        
        // Mock returns items
        every { getTimelineUseCase() } returns flowOf(items)
        
        // Reload timeline to get fresh data
        viewModel.loadTimeline()
        advanceUntilIdle()
        
        // Verify all items loaded
        assertEquals(3, viewModel.state.value.items.size, "All items should be loaded")
        
        // When: Filter by mood
        viewModel.filterByMood(Mood.GREAT)
        
        // Then: Should show 1 journal (GREAT) + 1 reflection = 2 items
        val filteredItems = viewModel.state.value.items
        assertEquals(2, filteredItems.size, "Should have 1 journal + 1 reflection")
        
        // Verify journal has correct mood
        val journalItems = filteredItems.filterIsInstance<TimelineItem.JournalItem>()
        assertEquals(1, journalItems.size, "Should have exactly one journal item")
        assertEquals(Mood.GREAT, journalItems[0].entry.mood, "Journal should have GREAT mood")
        
        // Verify reflection is included
        val reflectionItems = filteredItems.filterIsInstance<TimelineItem.ReflectionItem>()
        assertEquals(1, reflectionItems.size, "Should have exactly one reflection item")
    }
    
    @Test
    fun `clearFilter should show all items`() = runTest {
        // Given: Filtered state
        val items = listOf(
            TimelineItem.JournalItem(JournalEntry(1, "Test", LocalDateTime.now(), Mood.GOOD))
        )
        every { getTimelineUseCase() } returns flowOf(items)
        
        viewModel.loadTimeline()
        advanceUntilIdle()
        viewModel.filterByMood(Mood.GREAT)
        
        // When: Clear filter
        viewModel.clearFilter()
        
        // Then: All items shown
        assertEquals(1, viewModel.state.value.items.size)
        assertEquals(null, viewModel.state.value.selectedMoodFilter)
    }
}
