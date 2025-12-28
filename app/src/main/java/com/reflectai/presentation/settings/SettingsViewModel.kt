package com.reflectai.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reflectai.domain.usecase.DeleteAllDataUseCase
import com.reflectai.domain.usecase.ExportDataUseCase
import com.reflectai.domain.usecase.GenerateDailyReflectionUseCase
import com.reflectai.domain.usecase.GenerateWeeklyDigestUseCase
import com.reflectai.domain.usecase.GetJournalEntriesUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * ViewModel for Settings Screen
 * Handles data export, deletion, and reflection generation
 */
class SettingsViewModel(
    private val getJournalEntriesUseCase: GetJournalEntriesUseCase,
    private val exportDataUseCase: ExportDataUseCase,
    private val deleteAllDataUseCase: DeleteAllDataUseCase,
    private val generateDailyReflectionUseCase: GenerateDailyReflectionUseCase,
    private val generateWeeklyDigestUseCase: GenerateWeeklyDigestUseCase
) : ViewModel() {
    
    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()
    
    init {
        loadStats()
    }
    
    private fun loadStats() {
        viewModelScope.launch {
            getJournalEntriesUseCase()
                .collect { entries ->
                    _state.update { it.copy(
                        totalEntries = entries.size
                    )}
                }
        }
    }
    
    fun exportData(userConsent: Boolean) {
        viewModelScope.launch {
            _state.update { it.copy(isExporting = true) }
            
            val result = exportDataUseCase(userConsent)
            
            result.fold(
                onSuccess = { jsonData ->
                    _state.update { it.copy(
                        isExporting = false,
                        exportedData = jsonData
                    )}
                },
                onFailure = { error ->
                    _state.update { it.copy(
                        isExporting = false,
                        error = error.message
                    )}
                }
            )
        }
    }
    
    fun showDeleteConfirmation() {
        _state.update { it.copy(showDeleteConfirmation = true) }
    }
    
    fun hideDeleteConfirmation() {
        _state.update { it.copy(showDeleteConfirmation = false) }
    }
    
    fun deleteAllData(userConsent: Boolean, confirmationText: String) {
        viewModelScope.launch {
            _state.update { it.copy(isDeleting = true) }
            
            val result = deleteAllDataUseCase(userConsent, confirmationText)
            
            result.fold(
                onSuccess = {
                    _state.update { it.copy(
                        isDeleting = false,
                        showDeleteConfirmation = false,
                        totalEntries = 0,
                        totalReflections = 0
                    )}
                },
                onFailure = { error ->
                    _state.update { it.copy(
                        isDeleting = false,
                        error = error.message
                    )}
                }
            )
        }
    }
    
    fun clearExportData() {
        _state.update { it.copy(exportedData = null) }
    }
    
    fun clearError() {
        _state.update { it.copy(error = null) }
    }
    
    fun clearSuccess() {
        _state.update { it.copy(successMessage = null) }
    }
    
    fun generateDailyReflection() {
        viewModelScope.launch {
            _state.update { it.copy(isGeneratingDaily = true, error = null, successMessage = null) }
            
            val result = generateDailyReflectionUseCase()
            
            result.fold(
                onSuccess = { reflection ->
                    _state.update { it.copy(
                        isGeneratingDaily = false,
                        successMessage = "Daily reflection generated successfully"
                    )}
                },
                onFailure = { error ->
                    _state.update { it.copy(
                        isGeneratingDaily = false,
                        error = error.message ?: "Failed to generate daily reflection"
                    )}
                }
            )
        }
    }
    
    fun generateWeeklyDigest() {
        viewModelScope.launch {
            _state.update { it.copy(isGeneratingWeekly = true, error = null, successMessage = null) }
            
            val result = generateWeeklyDigestUseCase()
            
            result.fold(
                onSuccess = { reflection ->
                    _state.update { it.copy(
                        isGeneratingWeekly = false,
                        successMessage = "Weekly digest generated successfully"
                    )}
                },
                onFailure = { error ->
                    _state.update { it.copy(
                        isGeneratingWeekly = false,
                        error = error.message ?: "Failed to generate weekly digest"
                    )}
                }
            )
        }
    }
}
