package com.reflectai.presentation.settings

import com.reflectai.domain.model.Reflection
import com.reflectai.domain.model.ReflectionType
import com.reflectai.domain.usecase.*
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelReflectionTest {
    
    private lateinit var getJournalEntriesUseCase: GetJournalEntriesUseCase
    private lateinit var exportDataUseCase: ExportDataUseCase
    private lateinit var deleteAllDataUseCase: DeleteAllDataUseCase
    private lateinit var generateDailyReflectionUseCase: GenerateDailyReflectionUseCase
    private lateinit var generateWeeklyDigestUseCase: GenerateWeeklyDigestUseCase
    private lateinit var viewModel: SettingsViewModel
    
    private val testDispatcher = StandardTestDispatcher()
    
    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        
        getJournalEntriesUseCase = mockk()
        exportDataUseCase = mockk()
        deleteAllDataUseCase = mockk()
        generateDailyReflectionUseCase = mockk()
        generateWeeklyDigestUseCase = mockk()
        
        coEvery { getJournalEntriesUseCase() } returns flowOf(emptyList())
        
        viewModel = SettingsViewModel(
            getJournalEntriesUseCase,
            exportDataUseCase,
            deleteAllDataUseCase,
            generateDailyReflectionUseCase,
            generateWeeklyDigestUseCase
        )
    }
    
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
    
    @Test
    fun `generateDailyReflection sets loading state`() = runTest {
        val reflection = Reflection(
            id = 1,
            type = ReflectionType.DAILY_SUMMARY,
            content = "Test reflection",
            generatedAt = LocalDateTime.now()
        )
        coEvery { generateDailyReflectionUseCase() } coAnswers {
            kotlinx.coroutines.delay(100)
            Result.success(reflection)
        }
        
        viewModel.generateDailyReflection()
        testDispatcher.scheduler.advanceTimeBy(50)
        
        assertTrue(viewModel.state.value.isGeneratingDaily)
    }
    
    @Test
    fun `generateDailyReflection success updates state with message`() = runTest {
        val reflection = Reflection(
            id = 1,
            type = ReflectionType.DAILY_SUMMARY,
            content = "Test reflection",
            generatedAt = LocalDateTime.now()
        )
        coEvery { generateDailyReflectionUseCase() } returns Result.success(reflection)
        
        viewModel.generateDailyReflection()
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertFalse(viewModel.state.value.isGeneratingDaily)
        assertEquals("Daily reflection generated successfully", viewModel.state.value.successMessage)
    }
    
    @Test
    fun `generateDailyReflection failure sets error`() = runTest {
        coEvery { generateDailyReflectionUseCase() } returns Result.failure(Exception("Test error"))
        
        viewModel.generateDailyReflection()
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertFalse(viewModel.state.value.isGeneratingDaily)
        assertEquals("Test error", viewModel.state.value.error)
    }
    
    @Test
    fun `generateWeeklyDigest sets loading state`() = runTest {
        val reflection = Reflection(
            id = 1,
            type = ReflectionType.WEEKLY_DIGEST,
            content = "Test digest",
            generatedAt = LocalDateTime.now()
        )
        coEvery { generateWeeklyDigestUseCase() } coAnswers {
            kotlinx.coroutines.delay(100)
            Result.success(reflection)
        }
        
        viewModel.generateWeeklyDigest()
        testDispatcher.scheduler.advanceTimeBy(50)
        
        assertTrue(viewModel.state.value.isGeneratingWeekly)
    }
    
    @Test
    fun `generateWeeklyDigest success updates state with message`() = runTest {
        val reflection = Reflection(
            id = 1,
            type = ReflectionType.WEEKLY_DIGEST,
            content = "Test digest",
            generatedAt = LocalDateTime.now()
        )
        coEvery { generateWeeklyDigestUseCase() } returns Result.success(reflection)
        
        viewModel.generateWeeklyDigest()
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertFalse(viewModel.state.value.isGeneratingWeekly)
        assertEquals("Weekly digest generated successfully", viewModel.state.value.successMessage)
    }
    
    @Test
    fun `generateWeeklyDigest failure sets error`() = runTest {
        coEvery { generateWeeklyDigestUseCase() } returns Result.failure(Exception("Test error"))
        
        viewModel.generateWeeklyDigest()
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertFalse(viewModel.state.value.isGeneratingWeekly)
        assertEquals("Test error", viewModel.state.value.error)
    }
    
    @Test
    fun `clearSuccess clears success message`() = runTest {
        val reflection = Reflection(
            id = 1,
            type = ReflectionType.DAILY_SUMMARY,
            content = "Test",
            generatedAt = LocalDateTime.now()
        )
        coEvery { generateDailyReflectionUseCase() } returns Result.success(reflection)
        
        viewModel.generateDailyReflection()
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertEquals("Daily reflection generated successfully", viewModel.state.value.successMessage)
        
        viewModel.clearSuccess()
        
        assertEquals(null, viewModel.state.value.successMessage)
    }
}
