package com.businesspro.platform.data.repositories

import com.businesspro.platform.core.database.dao.KpiMetricDao
import com.businesspro.platform.core.database.entities.KpiMetricEntity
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
        return kpiMetricDao.getById(id)?.let { KpiMetric.fromEntity(it) }
    }

    fun getKpiMetricsByCompanyId(companyId: String): Flow<List<KpiMetric>> {
        // Используем метод Flow из DAO
        return kpiMetricDao.getByCompanyIdFlow(companyId).map { entities ->
            entities.map { KpiMetric.fromEntity(it) }
        }
    }

    fun getKpiMetricsByEmployeeId(employeeId: String): Flow<List<KpiMetric>> {
        return kpiMetricDao.getByEmployeeIdFlow(employeeId).map { entities ->
            entities.map { KpiMetric.fromEntity(it) }
        }
    }

    fun getKpiMetricsByDateRange(
        companyId: String,
        startDate: Date,
        endDate: Date
    ): Flow<List<KpiMetric>> {
        return kpiMetricDao.getByDateRangeFlow(companyId, startDate.time, endDate.time).map { entities ->
            entities.map { KpiMetric.fromEntity(it) }
        }
    }

    suspend fun getAverageKpiMetric(
        companyId: String,
        metricType: KpiMetric.MetricType,
        startDate: Date,
        endDate: Date
    ): Double? {
        return kpiMetricDao.getAverageValueInRange(
            companyId,
            metricType.name,
            startDate.time,
            endDate.time
        )
    }

    // Mapper функции вынесены в саму модель или используются напрямую
    private fun KpiMetric.toEntity(): KpiMetricEntity {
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
}