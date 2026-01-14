package com.businesspro.platform.data.repositories

import com.businesspro.platform.core.database.AppDatabase
import com.businesspro.platform.data.models.Analytics
import com.businesspro.platform.core.database.dao.CompanyDao
import com.businesspro.platform.core.database.dao.TaskDao
import com.businesspro.platform.core.database.dao.WorkSessionDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnalyticsRepository @Inject constructor(
    private val database: AppDatabase,
    private val companyDao: CompanyDao,
    private val workSessionDao: WorkSessionDao,
    private val taskDao: TaskDao
) {

    private val companyDao get() = database.companyDao()
    private val employeeDao get() = database.employeeDao()
    private val taskDao get() = database.taskDao()
    private val workSessionDao get() = database.workSessionDao()
    private val kpiMetricDao get() = database.kpiMetricDao()

    suspend fun getCompanyAnalytics(companyId: String): Analytics.CompanyAnalytics {
        val totalEmployees = employeeDao.getCountByCompanyId(companyId)
        val activeTasks = taskDao.getActiveTaskCountByCompanyId(companyId)
        val completedTasks = taskDao.getCompletedTaskCountByCompanyId(companyId)
        val totalWorkHours = workSessionDao.getTotalHoursByCompanyId(companyId) ?: 0.0

        return Analytics.CompanyAnalytics(
            companyId = companyId,
            totalEmployees = totalEmployees,
            activeTasks = activeTasks,
            completedTasks = completedTasks,
            totalWorkHours = totalWorkHours,
            productivityScore = calculateProductivityScore(companyId)
        )
    }

    suspend fun getEmployeeAnalytics(employeeId: String): Analytics.EmployeeAnalytics {
        val totalTasks = taskDao.getCountByEmployeeId(employeeId)
        val completedTasks = taskDao.getCompletedCountByEmployeeId(employeeId)
        val totalWorkHours = workSessionDao.getTotalHoursByEmployeeId(employeeId) ?: 0.0
        val avgTaskCompletionTime = taskDao.getAverageCompletionTimeByEmployeeId(employeeId)

        return Analytics.EmployeeAnalytics(
            employeeId = employeeId,
            totalTasks = totalTasks,
            completedTasks = completedTasks,
            completionRate = if (totalTasks > 0) (completedTasks.toDouble() / totalTasks) * 100 else 0.0,
            totalWorkHours = totalWorkHours,
            avgTaskCompletionTime = avgTaskCompletionTime,
            productivityScore = calculateEmployeeProductivityScore(employeeId)
        )
    }

    suspend fun getTaskAnalytics(companyId: String): Analytics.TaskAnalytics {
        val totalTasks = taskDao.getCountByCompanyId(companyId)
        val completedTasks = taskDao.getCompletedCountByCompanyId(companyId)
        val overdueTasks = taskDao.getOverdueCountByCompanyId(companyId)
        val avgCompletionTime = taskDao.getAverageCompletionTimeByCompanyId(companyId)

        return Analytics.TaskAnalytics(
            companyId = companyId,
            totalTasks = totalTasks,
            completedTasks = completedTasks,
            completionRate = if (totalTasks > 0) (completedTasks.toDouble() / totalTasks) * 100 else 0.0,
            overdueTasks = overdueTasks,
            overdueRate = if (totalTasks > 0) (overdueTasks.toDouble() / totalTasks) * 100 else 0.0,
            avgCompletionTime = avgCompletionTime
        )
    }

    fun getKpiTrends(companyId: String, startDate: Date, endDate: Date): Flow<List<Analytics.KpiTrend>> {
        return kpiMetricDao.getByCompanyIdAndDateRange(
            companyId,
            startDate.time,
            endDate.time
        ).map { entities ->
            entities.groupBy { it.metricType }
                .map { (metricType, metrics) ->
                    Analytics.KpiTrend(
                        metricType = metricType,
                        dataPoints = metrics.map { metric ->
                            Analytics.KpiDataPoint(
                                date = Date(metric.date),
                                value = metric.value,
                                targetValue = metric.targetValue
                            )
                        }.sortedBy { it.date }
                    )
                }
        }
    }

    private suspend fun calculateProductivityScore(companyId: String): Double {
        val kpiMetrics = kpiMetricDao.getByCompanyId(companyId)
        return kpiMetrics.map { it.value }.average().takeIf { !it.isNaN() } ?: 0.0
    }

    private suspend fun calculateEmployeeProductivityScore(employeeId: String): Double {
        val kpiMetrics = kpiMetricDao.getByEmployeeId(employeeId)
        return kpiMetrics.map { it.value }.average().takeIf { !it.isNaN() } ?: 0.0
    }
}