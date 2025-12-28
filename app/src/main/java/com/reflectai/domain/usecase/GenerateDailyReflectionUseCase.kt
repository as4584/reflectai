package com.reflectai.domain.usecase

import com.reflectai.domain.model.Reflection
import com.reflectai.domain.model.ReflectionType
import com.reflectai.domain.repository.JournalRepository
import com.reflectai.domain.repository.ReflectionRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDateTime

/**
 * Use case for generating daily reflections
 * SRP: Generate and persist daily reflection based on today's entries
 */
class GenerateDailyReflectionUseCase(
    private val journalRepository: JournalRepository,
    private val reflectionRepository: ReflectionRepository
) {
    suspend operator fun invoke(): Result<Reflection> {
        return try {
            val today = LocalDateTime.now().toLocalDate()
            val startOfDay = today.atStartOfDay()
            val endOfDay = today.atTime(23, 59, 59)
            
            val entries = journalRepository.getEntriesInRange(startOfDay, endOfDay).first()
            
            val content = if (entries.isEmpty()) {
                "No journal entries today. Tomorrow is a fresh start."
            } else {
                val wordCount = entries.sumOf { it.content.split("\\s+".toRegex()).size }
                val avgWords = wordCount / entries.size
                val moods = entries.mapNotNull { it.mood }.distinct()
                
                buildString {
                    append("Today you wrote ${entries.size} ${if (entries.size == 1) "entry" else "entries"} ")
                    append("($avgWords words average). ")
                    
                    if (moods.isNotEmpty()) {
                        append("Your moods ranged across: ${moods.joinToString { it.name }}. ")
                    }
                    
                    append("Keep reflecting.")
                }
            }
            
            val reflection = Reflection(
                type = ReflectionType.DAILY_SUMMARY,
                content = content,
                generatedAt = LocalDateTime.now(),
                relatedEntryIds = entries.map { it.id }
            )
            
            val id = reflectionRepository.createReflection(reflection)
            Result.success(reflection.copy(id = id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
