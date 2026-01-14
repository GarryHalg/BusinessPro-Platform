// data/models/Analytics.kt
package com.businesspro.platform.data.models

import java.util.*

data class KPIScore(
    val employeeId: String,
    val period: DateRange,
    val metrics: Map<String, Double>, // metricId -> значение
    val totalScore: Double,
    val rank: Int? = null, // Рейтинг среди коллег
    val feedback: String? = null
)

data class DateRange(
    val start: Date,
    val end: Date
)

data class DashboardData(
    val companyId: String,
    val period: DateRange,
    val summary: SummaryData,
    val employeePerformance: List<EmployeePerformance>,
    val taskStatistics: TaskStatistics,
    val financialOverview: FinancialData? = null,
    val alerts: List<Alert> = emptyList()
)

data class SummaryData(
    val totalTasks: Int,
    val completedTasks: Int,
    val completionRate: Double,
    val totalWorkHours: Double,
    val averageTaskTime: Double,
    val onTimeCompletion: Double,
    val revenue: Double? = null
)

data class EmployeePerformance(
    val employeeId: String,
    val employeeName: String,
    val tasksCompleted: Int,
    val totalHours: Double,
    val efficiencyScore: Double,
    val qualityRating: Double,
    val kpiScore: Double
)

data class TaskStatistics(
    val byPriority: Map<Task.Priority, Int>,
    val byStatus: Map<Task.TaskStatus, Int>,
    val byCategory: Map<String, Int>,
    val overdueTasks: Int,
    val avgCompletionTime: Double
)

data class FinancialData(
    val estimatedRevenue: Double,
    val actualRevenue: Double,
    val materialCosts: Double,
    val laborCosts: Double,
    val profit: Double,
    val profitMargin: Double
)

data class Alert(
    val id: String = UUID.randomUUID().toString(),
    val type: AlertType,
    val title: String,
    val message: String,
    val priority: AlertPriority,
    val relatedTo: String? = null, // taskId или employeeId
    val timestamp: Date = Date(),
    val isRead: Boolean = false
) {
    enum class AlertType {
        TASK_OVERDUE, LOW_EFFICIENCY, QUALITY_ISSUE, MATERIAL_SHORTAGE,
        NEW_TASK, TASK_COMPLETED, VERIFICATION_NEEDED, PAYMENT_DUE
    }

    enum class AlertPriority {
        LOW, MEDIUM, HIGH, CRITICAL
    }
}