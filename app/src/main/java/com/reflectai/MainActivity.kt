package com.reflectai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.reflectai.data.local.ReflectDatabase
import com.reflectai.data.repository.*
import com.reflectai.domain.usecase.*
import com.reflectai.presentation.journal.JournalViewModel
import com.reflectai.presentation.navigation.AppNavigation
import com.reflectai.presentation.settings.SettingsViewModel
import com.reflectai.presentation.timeline.TimelineViewModel

/**
 * Main Activity - Entry point for ReflectAI app
 * P0: Navigation with bottom bar between Journal, Timeline, Settings
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Manual DI - create database and repositories
        val database = ReflectDatabase.getDatabase(applicationContext)
        val journalRepository = JournalRepositoryImpl(database.journalDao())
        val reflectionRepository = ReflectionRepositoryImpl(database.reflectionDao())
        val timelineRepository = TimelineRepositoryImpl(
            database.journalDao(),
            database.reflectionDao()
        )
        val preferencesRepository = UserPreferencesRepositoryImpl(applicationContext)
        
        // Create use cases
        val getJournalEntriesUseCase = GetJournalEntriesUseCase(journalRepository)
        val createJournalEntryUseCase = CreateJournalEntryUseCase(journalRepository)
        val deleteJournalEntryUseCase = DeleteJournalEntryUseCase(journalRepository)
        val getTimelineUseCase = GetTimelineUseCase(timelineRepository)
        val exportDataUseCase = ExportDataUseCase(journalRepository)
        val deleteAllDataUseCase = DeleteAllDataUseCase(journalRepository, reflectionRepository)
        val generateDailyReflectionUseCase = com.reflectai.domain.usecase.GenerateDailyReflectionUseCase(journalRepository, reflectionRepository)
        val generateWeeklyDigestUseCase = com.reflectai.domain.usecase.GenerateWeeklyDigestUseCase(journalRepository, reflectionRepository)
        
        // Create ViewModels
        val journalViewModel = JournalViewModel(
            getJournalEntriesUseCase,
            createJournalEntryUseCase,
            deleteJournalEntryUseCase
        )
        val timelineViewModel = TimelineViewModel(getTimelineUseCase)
        val settingsViewModel = SettingsViewModel(
            getJournalEntriesUseCase,
            exportDataUseCase,
            deleteAllDataUseCase,
            generateDailyReflectionUseCase,
            generateWeeklyDigestUseCase
        )
        
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation(
                        journalViewModel = journalViewModel,
                        timelineViewModel = timelineViewModel,
                        settingsViewModel = settingsViewModel
                    )
                }
            }
        }
    }
}
