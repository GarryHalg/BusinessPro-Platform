package com.businesspro.platform.core.database.converters

import androidx.room.TypeConverter
import com.businesspro.platform.data.models.Company
import com.businesspro.platform.data.models.Employee
import com.businesspro.platform.data.models.Task
import com.businesspro.platform.data.models.WorkSession
import java.util.*

class EnumConverters {

    // Company enums
    @TypeConverter
    fun fromIndustryType(type: Company.IndustryType?): String? {
        return type?.name
    }

    @TypeConverter
    fun toIndustryType(name: String?): Company.IndustryType? {
        return name?.let {
            try {
                Company.IndustryType.valueOf(it)
            } catch (e: IllegalArgumentException) {
                Company.IndustryType.OTHER
            }
        }
    }

    // Employee enums
    @TypeConverter
    fun fromEmployeeRole(role: Employee.Role?): String? {
        return role?.name
    }

    @TypeConverter
    fun toEmployeeRole(name: String?): Employee.Role? {
        return name?.let {
            try {
                Employee.Role.valueOf(it)
            } catch (e: IllegalArgumentException) {
                Employee.Role.WORKER
            }
        }
    }

    // Task enums
    @TypeConverter
    fun fromTaskPriority(priority: Task.Priority?): String? {
        return priority?.name
    }

    @TypeConverter
    fun toTaskPriority(name: String?): Task.Priority? {
        return name?.let {
            try {
                Task.Priority.valueOf(it)
            } catch (e: IllegalArgumentException) {
                Task.Priority.MEDIUM
            }
        }
    }

    @TypeConverter
    fun fromTaskStatus(status: Task.TaskStatus?): String? {
        return status?.name
    }

    @TypeConverter
    fun toTaskStatus(name: String?): Task.TaskStatus? {
        return name?.let {
            try {
                Task.TaskStatus.valueOf(it)
            } catch (e: IllegalArgumentException) {
                Task.TaskStatus.NEW
            }
        }
    }

    // WorkSession enums
    @TypeConverter
    fun fromWorkSessionStatus(status: WorkSession.Status?): String? {
        return status?.name
    }

    @TypeConverter
    fun toWorkSessionStatus(name: String?): WorkSession.Status? {
        return name?.let {
            try {
                WorkSession.Status.valueOf(it)
            } catch (e: IllegalArgumentException) {
                WorkSession.Status.ACTIVE
            }
        }
    }
}