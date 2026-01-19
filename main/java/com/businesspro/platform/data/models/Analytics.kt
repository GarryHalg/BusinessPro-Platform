package com.businesspro.platform.data.models

import java.util.*

sealed class Analytics {
    data class CompanyAnalytics(
        val companyId: String,
        val totalEmployees: Int,
        val activeTasks: Int,
        val completedTasks: Int,
        val totalWorkHours: Double,
        val productivityScore: Double
    ) : Analytics()

    data class EmployeeAnalytics(
        val employeeId: String,
        val totalTasks: Int,
        val completedTasks: Int,
        val completionRate: Double,
        val totalWorkHours: Double,
        val avgTaskCompletionTime: Double,
        val productivityScore: Double
    ) : Analytics()

    data class TaskAnalytics(
        val companyId: String,
        val totalTasks: Int,
        val completedTasks: Int,
        val completionRate: Double,
        val overdueTasks: Int,
        val overdueRate: Double,
        val avgCompletionTime: Double
    ) : Analytics()

    data class KpiTrend(
        val metricType: String,
        val dataPoints: List<KpiDataPoint>
    ) : Analytics()

    data class KpiDataPoint(
        val date: Date,
        val value: Double,
        val targetValue: Double? = null
    ) : Analytics()
}