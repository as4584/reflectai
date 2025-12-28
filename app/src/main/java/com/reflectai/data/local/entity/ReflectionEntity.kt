package com.reflectai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for Reflections
 * Stores AI-generated insights and questions
 */
@Entity(tableName = "reflections")
data class ReflectionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val type: String, // ReflectionType enum as string
    val content: String,
    val generatedAtEpochSeconds: Long,
    val relatedEntryIds: String, // JSON array of IDs
    val isDismissed: Boolean = false,
    val isAccepted: Boolean = false
)
