package com.reflectai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for detected patterns
 * Tracks recurring themes over time
 */
@Entity(tableName = "patterns")
data class PatternEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val theme: String,
    val occurrences: Int,
    val relatedEntryIds: String, // JSON array
    val firstDetectedEpochSeconds: Long,
    val lastDetectedEpochSeconds: Long,
    val confidence: String // PatternConfidence enum as string
)
