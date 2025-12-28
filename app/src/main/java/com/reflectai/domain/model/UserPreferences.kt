package com.reflectai.domain.model

/**
 * User preferences for reflection prompts
 * P0 Feature: Preference learning (local only)
 */
data class UserPreferences(
    val preferredReflectionTime: ReflectionTime = ReflectionTime.EVENING,
    val promptStyle: PromptStyle = PromptStyle.SIMPLE,
    val dismissedPatternIds: Set<String> = emptySet(),
    val acceptedPatternIds: Set<String> = emptySet()
)

enum class ReflectionTime {
    MORNING,
    AFTERNOON,
    EVENING,
    NIGHT
}

enum class PromptStyle {
    SIMPLE,      // Short, direct questions
    DETAILED     // Longer, exploratory prompts
}
