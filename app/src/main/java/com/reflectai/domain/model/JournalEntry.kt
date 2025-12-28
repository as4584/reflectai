package com.reflectai.domain.model

import java.time.LocalDateTime

/**
 * Domain model for a Journal Entry
 * Represents user-initiated text or voice journal entries
 */
data class JournalEntry(
    val id: Long = 0,
    val content: String,
    val timestamp: LocalDateTime,
    val mood: Mood? = null,
    val tags: List<String> = emptyList(),
    val voiceNoteUri: String? = null,
    val transcript: String? = null
)

enum class Mood {
    GREAT,
    GOOD,
    NEUTRAL,
    LOW,
    DIFFICULT
}
