package com.businesspro.platform.data.models

import java.util.*

data class WorkSession(
    val id: String = UUID.randomUUID().toString(),
    val companyId: String,
    val employeeId: String,
    val taskId: String? = null,
    val startTime: Date = Date(),
    val endTime: Date? = null,
    val duration: Long = 0,
    val location: String? = null,
    val description: String = "",
    val status: Status = Status.ACTIVE,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
) {
    enum class Status {
        ACTIVE,
        PAUSED,
        COMPLETED,
        CANCELLED;

        companion object {
            fun fromString(value: String): Status {
                return values().firstOrNull { it.name == value } ?: ACTIVE
            }
        }
    }
}