package com.reflectai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.reflectai.domain.model.Mood
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * Room entity for Journal Entries
 * Immutable storage of user journal entries
 */
@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val content: String,
    val timestampEpochSeconds: Long,
    val mood: String?,
    val tags: String, // JSON string array
    val voiceNoteUri: String?,
    val transcript: String?
)

/**
 * Type converters for Room
 */
class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long): LocalDateTime {
        return LocalDateTime.ofEpochSecond(value, 0, ZoneOffset.UTC)
    }

    @TypeConverter
    fun dateToTimestamp(date: LocalDateTime): Long {
        return date.toEpochSecond(ZoneOffset.UTC)
    }

    @TypeConverter
    fun fromMood(value: Mood?): String? {
        return value?.name
    }

    @TypeConverter
    fun toMood(value: String?): Mood? {
        return value?.let { Mood.valueOf(it) }
    }
}
