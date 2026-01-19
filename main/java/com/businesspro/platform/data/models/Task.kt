package com.businesspro.platform.data.models

import java.util.*

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val companyId: String,
    val number: Int,
    val title: String,
    val description: String,
    val category: String,
    val priority: Priority = Priority.MEDIUM,
    val customerId: String? = null,
    val assignedTo: List<String> = emptyList(),
    val latitude: Double? = null,
    val longitude: Double? = null,
    val address: String? = null,
    val estimatedHours: Double? = null,
    val estimatedCost: Double? = null,
    val deadline: Date? = null,
    val createdAt: Date = Date(),
    val status: TaskStatus = TaskStatus.NEW
) {
    enum class Priority(val displayName: String) {
        LOW("Низкий"), MEDIUM("Средний"), HIGH("Высокий"), CRITICAL("Критический")
    }

    enum class TaskStatus(val displayName: String) {
        NEW("Новая"), IN_PROGRESS("В работе"), ON_HOLD("Пауза"), 
        COMPLETED("Завершена"), VERIFIED("Проверена"), CANCELLED("Отменена")
    }
}
