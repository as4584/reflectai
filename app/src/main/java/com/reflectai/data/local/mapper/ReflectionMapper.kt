package com.reflectai.data.local.mapper

import com.reflectai.data.local.entity.ReflectionEntity
import com.reflectai.domain.model.Reflection
import com.reflectai.domain.model.ReflectionType
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * Mapper between Reflection (domain) and ReflectionEntity (data)
 */
object ReflectionMapper {
    
    fun toDomain(entity: ReflectionEntity): Reflection {
        return Reflection(
            id = entity.id,
            type = ReflectionType.valueOf(entity.type),
            content = entity.content,
            generatedAt = LocalDateTime.ofEpochSecond(entity.generatedAtEpochSeconds, 0, ZoneOffset.UTC),
            relatedEntryIds = if (entity.relatedEntryIds.isNotEmpty()) {
                Json.decodeFromString(entity.relatedEntryIds)
            } else emptyList(),
            isDismissed = entity.isDismissed,
            isAccepted = entity.isAccepted
        )
    }
    
    fun toEntity(domain: Reflection): ReflectionEntity {
        return ReflectionEntity(
            id = domain.id,
            type = domain.type.name,
            content = domain.content,
            generatedAtEpochSeconds = domain.generatedAt.toEpochSecond(ZoneOffset.UTC),
            relatedEntryIds = if (domain.relatedEntryIds.isNotEmpty()) {
                Json.encodeToString(domain.relatedEntryIds)
            } else "",
            isDismissed = domain.isDismissed,
            isAccepted = domain.isAccepted
        )
    }
}
