package com.reflectai.data.worker

import android.content.Context
import androidx.work.*
import com.reflectai.domain.repository.JournalRepository
import com.reflectai.domain.repository.ReflectionRepository
import com.reflectai.domain.model.Reflection
import com.reflectai.domain.model.ReflectionType
import kotlinx.coroutines.flow.first
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.util.concurrent.TimeUnit

/**
 * WorkManager Worker for generating daily reflections
 * Runs once per day at user's preferred time
 */
class DailyReflectionWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        return try {
            // Worker stub - DI required for full implementation
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
    
    private fun generateDailySummary(entries: List<com.reflectai.domain.model.JournalEntry>): String {
        // Call Python reflection engine via Chaquopy
        // Implementation would use Python.getInstance().getModule("reflection_engine")
        // For now, placeholder
        val wordCount = entries.sumOf { it.content.split(" ").size }
        val avgWords = wordCount / entries.size
        
        return "You wrote ${entries.size} ${if (entries.size == 1) "entry" else "entries"} today ($avgWords words average)."
    }
    
    companion object {
        const val WORK_NAME = "daily_reflection_work"
        
        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiresBatteryNotLow(true)
                .build()
            
            val dailyWork = PeriodicWorkRequestBuilder<DailyReflectionWorker>(
                1, TimeUnit.DAYS
            )
                .setConstraints(constraints)
                .setInitialDelay(calculateInitialDelay(), TimeUnit.MILLISECONDS)
                .build()
            
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                dailyWork
            )
        }
        
        private fun calculateInitialDelay(): Long {
            // Schedule for 9 PM daily
            val now = LocalDateTime.now()
            var nextRun = now.toLocalDate().atTime(21, 0)
            
            if (now.isAfter(nextRun)) {
                nextRun = nextRun.plusDays(1)
            }
            
            return nextRun.toEpochSecond(ZoneOffset.UTC) - now.toEpochSecond(ZoneOffset.UTC)
        }
    }
}
