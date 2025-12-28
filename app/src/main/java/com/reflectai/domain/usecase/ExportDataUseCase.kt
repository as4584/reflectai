package com.reflectai.domain.usecase

import com.reflectai.domain.model.JournalEntry
import com.reflectai.domain.repository.JournalRepository
import kotlinx.coroutines.flow.first
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.format.DateTimeFormatter

/**
 * Use Case: Export All Data
 * Command Pattern with explicit user consent requirement
 */
class ExportDataUseCase(
    private val journalRepository: JournalRepository
) {
    suspend operator fun invoke(userConsent: Boolean): Result<String> {
        if (!userConsent) {
            return Result.failure(IllegalStateException("User consent required for data export"))
        }
        
        return try {
            val entries = journalRepository.getAllEntries().first()
            val exportData = entries.map { entry ->
                ExportEntry(
                    id = entry.id,
                    content = entry.content,
                    timestamp = entry.timestamp.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    mood = entry.mood?.name,
                    tags = entry.tags,
                    voiceNoteUri = entry.voiceNoteUri,
                    transcript = entry.transcript
                )
            }
            
            val json = Json {
                prettyPrint = true
                encodeDefaults = true
            }
            
            val jsonString = json.encodeToString(exportData)
            Result.success(jsonString)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    @kotlinx.serialization.Serializable
    private data class ExportEntry(
        val id: Long,
        val content: String,
        val timestamp: String,
        val mood: String?,
        val tags: List<String>,
        val voiceNoteUri: String?,
        val transcript: String?
    )
}
