package com.businesspro.platform.data.models

import com.businesspro.platform.core.database.entities.KpiMetricEntity
import java.util.*

data class KpiMetric(
    val id: String = UUID.randomUUID().toString(),
    val companyId: String,
    val employeeId: String? = null,
    val metricType: MetricType,
    val value: Double,
    val targetValue: Double? = null,
    val date: Date = Date(),
    val description: String? = null,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
) {
    enum class MetricType {
        PRODUCTIVITY,
        EFFICIENCY,
        QUALITY,
        REVENUE,
        COST,
        CUSTOMER_SATISFACTION,
        TASK_COMPLETION_RATE,
        ATTENDANCE,
        OTHER
    }

    fun toEntity(): KpiMetricEntity {
        return KpiMetricEntity(
            id = id,
            companyId = companyId,
            employeeId = employeeId,
            metricType = metricType.name,
            value = value,
            targetValue = targetValue,
            date = date.time,
            description = description,
            createdAt = createdAt.time,
            updatedAt = updatedAt.time
        )
    }

    companion object {
        fun fromEntity(entity: KpiMetricEntity): KpiMetric {
            return KpiMetric(
                id = entity.id,
                companyId = entity.companyId,
                employeeId = entity.employeeId,
                metricType = MetricType.valueOf(entity.metricType),
                value = entity.value,
                targetValue = entity.targetValue,
                date = Date(entity.date),
                description = entity.description,
                createdAt = Date(entity.createdAt),
                updatedAt = Date(entity.updatedAt)
            )
        }
    }
}