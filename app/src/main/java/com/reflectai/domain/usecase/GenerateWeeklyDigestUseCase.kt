package com.reflectai.domain.usecase

import com.reflectai.domain.model.Reflection
import com.reflectai.domain.model.ReflectionType
import com.reflectai.domain.repository.JournalRepository
import com.reflectai.domain.repository.ReflectionRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDateTime

/**
 * Use case for generating weekly digests
 * SRP: Generate and persist weekly digest based on last 7 days
 */
class GenerateWeeklyDigestUseCase(
    private val journalRepository: JournalRepository,
    private val reflectionRepository: ReflectionRepository
) {
    suspend operator fun invoke(): Result<Reflection> {
        return try {
            val now = LocalDateTime.now()
            val sevenDaysAgo = now.minusDays(7)
            
            val entries = journalRepository.getEntriesInRange(sevenDaysAgo, now).first()
            
            val content = if (entries.isEmpty()) {
                "No journal entries this week. Each new week brings new opportunities."
            } else {
                val wordCount = entries.sumOf { it.content.split("\\s+".toRegex()).size }
                val avgWords = wordCount / entries.size
                val moods = entries.mapNotNull { it.mood }
                val moodCounts = moods.groupingBy { it }.eachCount()
                val dominantMood = moodCounts.maxByOrNull { it.value }?.key
                
                buildString {
                    append("This week you created ${entries.size} journal ${if (entries.size == 1) "entry" else "entries"} ")
                    append("($avgWords words average). ")
                    
                    if (dominantMood != null) {
                        append("Your most frequent mood was ${dominantMood.name}. ")
                    }
                    
                    append("Week summary complete.")
                }
            }
            
            val reflection = Reflection(
                type = ReflectionType.WEEKLY_DIGEST,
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
