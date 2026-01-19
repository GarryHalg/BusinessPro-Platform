package com.businesspro.platform.data.repositories

import com.businesspro.platform.core.database.dao.*
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnalyticsRepository @Inject constructor(
    private val companyDao: CompanyDao,
    private val employeeDao: EmployeeDao,
    private val taskDao: TaskDao,
    private val workSessionDao: WorkSessionDao,
    private val kpiMetricDao: KpiMetricDao
) {

    suspend fun getCompanyStats(companyId: String): Map<String, Any> {
        val now = System.currentTimeMillis()

        return mapOf(
            "total_employees" to employeeDao.getCountByCompanyId(companyId),
            "active_tasks" to taskDao.getActiveTaskCount(companyId),
            "completed_tasks" to taskDao.getCompletedTaskCountByCompanyId(companyId),
            "overdue_tasks" to taskDao.getOverdueCountByCompanyId(companyId, now),
            "avg_completion_time" to (taskDao.getAverageCompletionTimeByCompanyId(companyId) ?: 0.0)
        )
    }

    suspend fun getEmployeeStats(employeeId: String): Map<String, Any> {
        // Для LIKE запроса по ID в списке assignedTo
        val empPattern = "%$employeeId%"

        return mapOf(
            "total_tasks" to taskDao.getCountByEmployeeId(empPattern),
            "completed_tasks" to taskDao.getCompletedCountByEmployeeId(empPattern),
            "avg_completion_time" to (taskDao.getAverageCompletionTimeByEmployeeId(empPattern) ?: 0.0)
        )
    }
}