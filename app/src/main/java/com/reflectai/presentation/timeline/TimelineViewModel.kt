package com.reflectai.presentation.timeline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reflectai.domain.model.Mood
import com.reflectai.domain.model.TimelineItem
import com.reflectai.domain.usecase.GetTimelineUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * ViewModel for Timeline Screen
 * Manages chronological view of journals and reflections
 */
class TimelineViewModel(
    private val getTimelineUseCase: GetTimelineUseCase
) : ViewModel() {
    
    private val _state = MutableStateFlow(TimelineUiState())
    val state: StateFlow<TimelineUiState> = _state.asStateFlow()
    
    private var allItems: List<TimelineItem> = emptyList()
    
    init {
        loadTimeline()
    }
    
    fun loadTimeline() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            
            getTimelineUseCase()
                .catch { error ->
                    _state.update { it.copy(
                        isLoading = false,
                        error = error.message
                    )}
                }
                .collect { items ->
                    allItems = items
                    _state.update { currentState ->
                        currentState.copy(
                            items = applyFilters(items, currentState),
                            isLoading = false,
                            error = null
                        )
                    }
                }
        }
    }
    
    fun filterByMood(mood: Mood) {
        _state.update { currentState ->
            val newState = currentState.copy(selectedMoodFilter = mood)
            newState.copy(items = applyFilters(allItems, newState))
        }
    }
    
    fun filterByTag(tag: String) {
        _state.update { currentState ->
            val newState = currentState.copy(selectedTagFilter = tag)
            newState.copy(items = applyFilters(allItems, newState))
        }
    }
    
    fun clearFilter() {
        _state.update { it.copy(
            selectedMoodFilter = null,
            selectedTagFilter = null,
            items = allItems
        )}
    }
    
    private fun applyFilters(items: List<TimelineItem>, state: TimelineUiState = _state.value): List<TimelineItem> {
        var filtered = items
        
        state.selectedMoodFilter?.let { mood ->
            filtered = filtered.filter { item ->
                when (item) {
                    is TimelineItem.JournalItem -> item.entry.mood == mood
                    is TimelineItem.ReflectionItem -> true // Keep all reflections
                }
            }
        }
        
        state.selectedTagFilter?.let { tag ->
            filtered = filtered.filter { item ->
                when (item) {
                    is TimelineItem.JournalItem -> item.entry.tags.contains(tag)
                    is TimelineItem.ReflectionItem -> true
                }
            }
        }
        
        return filtered
    }
}
