package com.businesspro.platform.data.repositories

import com.businesspro.platform.core.database.dao.KpiMetricDao
import com.businesspro.platform.data.models.KpiMetric
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KpiMetricRepository @Inject constructor(
    private val kpiMetricDao: KpiMetricDao
) {

    suspend fun createKpiMetric(kpiMetric: KpiMetric) {
        kpiMetricDao.insert(kpiMetric.toEntity())
    }

    suspend fun updateKpiMetric(kpiMetric: KpiMetric) {
        kpiMetricDao.update(kpiMetric.toEntity())
    }

    suspend fun deleteKpiMetric(kpiMetric: KpiMetric) {
        kpiMetricDao.delete(kpiMetric.toEntity())
    }

    suspend fun getKpiMetricById(id: String): KpiMetric? {
        return kpiMetricDao.getById(id)?.toModel()
    }

    fun getKpiMetricsByCompanyId(companyId: String): Flow<List<KpiMetric>> {
        return kpiMetricDao.getByCompanyId(companyId).map { entities ->
            entities.map { it.toModel() }
        }
    }

    fun getKpiMetricsByEmployeeId(employeeId: String): Flow<List<KpiMetric>> {
        return kpiMetricDao.getByEmployeeId(employeeId).map { entities ->
            entities.map { it.toModel() }
        }
    }

    fun getKpiMetricsByCompanyIdAndDateRange(
        companyId: String,
        startDate: Date,
        endDate: Date
    ): Flow<List<KpiMetric>> {
        return kpiMetricDao.getByCompanyIdAndDateRange(
            companyId,
            startDate.time,
            endDate.time
        ).map { entities ->
            entities.map { it.toModel() }
        }
    }

    suspend fun getAverageMetric(
        companyId: String,
        metricType: KpiMetric.MetricType,
        startDate: Date,
        endDate: Date
    ): Double? {
        return kpiMetricDao.getAverageMetric(
            companyId,
            metricType.name,
            startDate.time,
            endDate.time
        )
    }

    // Mapper функции
    private fun KpiMetric.toEntity(): com.businesspro.platform.core.database.entities.KpiMetricEntity {
        return com.businesspro.platform.core.database.entities.KpiMetricEntity(
            id = id,
            companyId = companyId,
            employeeId = employeeId,
            metricType = metricType.name,
            value = value,
            targetValue = targetValue,
            date = date.time,
            period = period.name,
            description = description,
            notes = notes,
            createdAt = createdAt.time,
            updatedAt = updatedAt.time
        )
    }

    private fun com.businesspro.platform.core.database.entities.KpiMetricEntity.toModel(): KpiMetric {
        return KpiMetric(
            id = id,
            companyId = companyId,
            employeeId = employeeId,
            metricType = KpiMetric.MetricType.fromString(metricType),
            value = value,
            targetValue = targetValue,
            date = Date(date),
            period = KpiMetric.Period.fromString(period),
            description = description,
            notes = notes,
            createdAt = Date(createdAt),
            updatedAt = Date(updatedAt)
        )
    }
}