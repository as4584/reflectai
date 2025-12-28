package com.reflectai.presentation.settings

import com.reflectai.domain.model.JournalEntry

/**
 * UI State for Settings/Data Management Screen
 */
data class SettingsUiState(
    val totalEntries: Int = 0,
    val totalReflections: Int = 0,
    val isExporting: Boolean = false,
    val isDeleting: Boolean = false,
    val isGeneratingDaily: Boolean = false,
    val isGeneratingWeekly: Boolean = false,
    val exportedData: String? = null,
    val error: String? = null,
    val successMessage: String? = null,
    val showDeleteConfirmation: Boolean = false
)
