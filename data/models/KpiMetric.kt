package com.businesspro.platform.data.models

import java.util.*

// Отдельный файл для KPIMetric
data class KPIMetric(
    val id: String = UUID.randomUUID().toString(),
    val companyId: String,
    val name: String,
    val description: String = "",
    val formula: String,
    val targetValue: Double,
    val weight: Float = 1f,
    val unit: String = "",
    val isEnabled: Boolean = true,
    val createdAt: Date = Date()
) {
    fun toEntity(): com.businesspro.platform.core.database.entities.KpiMetricEntity {
        return com.businesspro.platform.core.database.entities.KpiMetricEntity(
            id = id,
            companyId = companyId,
            name = name,
            description = description,
            formula = formula,
            targetValue = targetValue,
            weight = weight,
            unit = unit,
            isEnabled = isEnabled,
            createdAt = createdAt
        )
    }

    companion object {
        fun fromEntity(entity: com.businesspro.platform.core.database.entities.KpiMetricEntity): KPIMetric {
            return KPIMetric(
                id = entity.id,
                companyId = entity.companyId,
                name = entity.name,
                description = entity.description,
                formula = entity.formula,
                targetValue = entity.targetValue,
                weight = entity.weight,
                unit = entity.unit,
                isEnabled = entity.isEnabled,
                createdAt = entity.createdAt
            )
        }
    }
}