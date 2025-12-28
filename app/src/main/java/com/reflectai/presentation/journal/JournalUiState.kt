package com.reflectai.presentation.journal

import com.reflectai.domain.model.JournalEntry
import com.reflectai.domain.model.Mood

/**
 * UI State for Journal Screen
 * Immutable state following unidirectional data flow
 */
data class JournalUiState(
    val entries: List<JournalEntry> = emptyList(),
    val currentContent: String = "",
    val selectedMood: Mood? = null,
    val selectedTags: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSaving: Boolean = false
)
