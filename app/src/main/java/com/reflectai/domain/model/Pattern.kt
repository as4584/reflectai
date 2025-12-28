package com.reflectai.domain.model

/**
 * Detected pattern from the Reflection Engine
 * Represents a recurring theme or behavior
 */
data class Pattern(
    val id: Long = 0,
    val theme: String,
    val occurrences: Int,
    val relatedEntryIds: List<Long>,
    val firstDetected: Long, // timestamp
    val lastDetected: Long,  // timestamp
    val confidence: PatternConfidence
)

enum class PatternConfidence {
    LOW,
    MEDIUM,
    HIGH
}
