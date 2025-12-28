package com.reflectai.presentation.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reflectai.domain.model.JournalEntry
import com.reflectai.domain.model.Mood
import com.reflectai.domain.usecase.CreateJournalEntryUseCase
import com.reflectai.domain.usecase.DeleteJournalEntryUseCase
import com.reflectai.domain.usecase.GetJournalEntriesUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDateTime

/**
 * ViewModel for Journal Screen
 * Follows MVVM pattern with unidirectional data flow
 */
class JournalViewModel(
    private val getJournalEntriesUseCase: GetJournalEntriesUseCase,
    private val createJournalEntryUseCase: CreateJournalEntryUseCase,
    private val deleteJournalEntryUseCase: DeleteJournalEntryUseCase
) : ViewModel() {
    
    private val _state = MutableStateFlow(JournalUiState())
    val state: StateFlow<JournalUiState> = _state.asStateFlow()
    
    init {
        loadEntries()
    }
    
    fun loadEntries() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            
            getJournalEntriesUseCase()
                .catch { error ->
                    _state.update { it.copy(
                        isLoading = false,
                        error = error.message
                    )}
                }
                .collect { entries ->
                    _state.update { it.copy(
                        entries = entries,
                        isLoading = false,
                        error = null
                    )}
                }
        }
    }
    
    fun createEntry(entry: JournalEntry) {
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            
            val result = createJournalEntryUseCase(entry)
            
            result.fold(
                onSuccess = {
                    _state.update { it.copy(
                        isSaving = false,
                        currentContent = "",
                        selectedMood = null,
                        selectedTags = emptyList()
                    )}
                    // Entries will be updated through Flow
                },
                onFailure = { error ->
                    _state.update { it.copy(
                        isSaving = false,
                        error = error.message
                    )}
                }
            )
        }
    }
    
    fun saveCurrentEntry() {
        val currentState = _state.value
        if (currentState.currentContent.isBlank()) {
            _state.update { it.copy(error = "Content cannot be empty") }
            return
        }
        
        val entry = JournalEntry(
            content = currentState.currentContent,
            timestamp = LocalDateTime.now(),
            mood = currentState.selectedMood,
            tags = currentState.selectedTags
        )
        
        createEntry(entry)
    }
    
    fun deleteEntry(entryId: Long, userConsent: Boolean) {
        viewModelScope.launch {
            val result = deleteJournalEntryUseCase(entryId, userConsent)
            
            result.fold(
                onSuccess = {
                    // Entries will be updated through Flow
                },
                onFailure = { error ->
                    _state.update { it.copy(error = error.message) }
                }
            )
        }
    }
    
    fun updateContent(content: String) {
        _state.update { it.copy(currentContent = content) }
    }
    
    fun updateMood(mood: Mood?) {
        _state.update { it.copy(selectedMood = mood) }
    }
    
    fun addTag(tag: String) {
        if (tag.isNotBlank()) {
            _state.update { it.copy(selectedTags = it.selectedTags + tag) }
        }
    }
    
    fun removeTag(tag: String) {
        _state.update { it.copy(selectedTags = it.selectedTags - tag) }
    }
    
    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
