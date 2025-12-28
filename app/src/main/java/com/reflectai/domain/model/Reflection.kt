package com.reflectai.domain.model

import java.time.LocalDateTime

/**
 * Domain model for Reflections
 * Generated insights and questions from the Reflection Engine
 */
data class Reflection(
    val id: Long = 0,
    val type: ReflectionType,
    val content: String,
    val generatedAt: LocalDateTime,
    val relatedEntryIds: List<Long> = emptyList(),
    val isDismissed: Boolean = false,
    val isAccepted: Boolean = false
)

enum class ReflectionType {
    DAILY_SUMMARY,
    WEEKLY_DIGEST,
    PATTERN_INSIGHT,
    GENTLE_PROMPT,
    QUESTION
}
