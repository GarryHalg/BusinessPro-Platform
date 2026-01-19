package com.businesspro.platform.core.database.dao

import androidx.room.*
import com.businesspro.platform.core.database.entities.KpiMetricEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface KpiMetricDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(kpiMetric: KpiMetricEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(kpiMetrics: List<KpiMetricEntity>)

    @Update
    suspend fun update(kpiMetric: KpiMetricEntity)

    @Delete
    suspend fun delete(kpiMetric: KpiMetricEntity)

    @Query("DELETE FROM kpi_metrics WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM kpi_metrics WHERE id = :id")
    suspend fun getById(id: String): KpiMetricEntity?

    @Query("SELECT * FROM kpi_metrics WHERE company_id = :companyId ORDER BY date DESC")
    fun getByCompanyIdFlow(companyId: String): Flow<List<KpiMetricEntity>>

    @Query("SELECT * FROM kpi_metrics WHERE employee_id = :employeeId ORDER BY date DESC")
    fun getByEmployeeIdFlow(employeeId: String): Flow<List<KpiMetricEntity>>

    @Query("SELECT * FROM kpi_metrics WHERE company_id = :companyId AND date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getByDateRangeFlow(companyId: String, startDate: Long, endDate: Long): Flow<List<KpiMetricEntity>>

    @Query("SELECT AVG(value) FROM kpi_metrics WHERE company_id = :companyId AND metric_type = :metricType AND date BETWEEN :startDate AND :endDate")
    suspend fun getAverageValueInRange(companyId: String, metricType: String, startDate: Long, endDate: Long): Double?

    @Query("SELECT AVG(value) FROM kpi_metrics WHERE company_id = :companyId AND metric_type = :metricType")
    suspend fun getAverageValue(companyId: String, metricType: String): Double?
}