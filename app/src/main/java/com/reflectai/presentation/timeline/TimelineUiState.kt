package com.reflectai.presentation.timeline

import com.reflectai.domain.model.Mood
import com.reflectai.domain.model.TimelineItem

/**
 * UI State for Timeline Screen
 */
data class TimelineUiState(
    val items: List<TimelineItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedMoodFilter: Mood? = null,
    val selectedTagFilter: String? = null
)
