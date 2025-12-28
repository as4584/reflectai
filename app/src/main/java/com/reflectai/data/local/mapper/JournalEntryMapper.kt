package com.reflectai.data.local.mapper

import com.reflectai.data.local.entity.JournalEntryEntity
import com.reflectai.domain.model.JournalEntry
import com.reflectai.domain.model.Mood
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * Mapper between JournalEntry (domain) and JournalEntryEntity (data)
 * Ensures clean separation between layers
 */
object JournalEntryMapper {
    
    fun toDomain(entity: JournalEntryEntity): JournalEntry {
        return JournalEntry(
            id = entity.id,
            content = entity.content,
            timestamp = LocalDateTime.ofEpochSecond(entity.timestampEpochSeconds, 0, ZoneOffset.UTC),
            mood = entity.mood?.let { Mood.valueOf(it) },
            tags = if (entity.tags.isNotEmpty()) Json.decodeFromString(entity.tags) else emptyList(),
            voiceNoteUri = entity.voiceNoteUri,
            transcript = entity.transcript
        )
    }
    
    fun toEntity(domain: JournalEntry): JournalEntryEntity {
        return JournalEntryEntity(
            id = domain.id,
            content = domain.content,
            timestampEpochSeconds = domain.timestamp.toEpochSecond(ZoneOffset.UTC),
            mood = domain.mood?.name,
            tags = if (domain.tags.isNotEmpty()) Json.encodeToString(domain.tags) else "",
            voiceNoteUri = domain.voiceNoteUri,
            transcript = domain.transcript
        )
    }
}
