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

    @Query("DELETE FROM kpi_metrics WHERE company_id = :companyId")
    suspend fun deleteByCompanyId(companyId: String)

    @Query("SELECT * FROM kpi_metrics WHERE id = :id")
    suspend fun getById(id: String): KpiMetricEntity?

    @Query("SELECT * FROM kpi_metrics WHERE company_id = :companyId")
    fun getByCompanyId(companyId: String): Flow<List<KpiMetricEntity>>

    @Query("SELECT * FROM kpi_metrics WHERE employee_id = :employeeId")
    fun getByEmployeeId(employeeId: String): Flow<List<KpiMetricEntity>>

    @Query("SELECT * FROM kpi_metrics WHERE company_id = :companyId AND date >= :startDate AND date <= :endDate")
    fun getByCompanyIdAndDateRange(
        companyId: String,
        startDate: Long,
        endDate: Long
    ): Flow<List<KpiMetricEntity>>

    @Query("SELECT * FROM kpi_metrics WHERE employee_id = :employeeId AND date >= :startDate AND date <= :endDate")
    fun getByEmployeeIdAndDateRange(
        employeeId: String,
        startDate: Long,
        endDate: Long
    ): Flow<List<KpiMetricEntity>>

    @Query("SELECT AVG(value) FROM kpi_metrics WHERE company_id = :companyId AND metric_type = :metricType AND date >= :startDate AND date <= :endDate")
    suspend fun getAverageMetric(
        companyId: String,
        metricType: String,
        startDate: Long,
        endDate: Long
    ): Double?
}