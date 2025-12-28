package com.reflectai.domain.usecase

import com.reflectai.domain.model.TimelineItem
import com.reflectai.domain.repository.TimelineRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use Case: Get Timeline Items
 * Combines journals and reflections chronologically
 */
class GetTimelineUseCase(
    private val repository: TimelineRepository
) {
    operator fun invoke(): Flow<List<TimelineItem>> {
        return repository.getTimelineItems()
    }
}
