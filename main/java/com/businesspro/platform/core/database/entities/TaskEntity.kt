package com.businesspro.platform.core.database.entities

import androidx.room.*
import com.businesspro.platform.data.models.Task
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.*

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "company_id") val companyId: String,
    val number: Int,
    val title: String,
    val description: String,
    val category: String,
    val priority: String,
    @ColumnInfo(name = "assigned_to") val assignedTo: List<String> = emptyList(),
    val latitude: Double? = null,
    val longitude: Double? = null,
    val address: String? = null,
    val deadline: Date? = null,
    @ColumnInfo(name = "created_at") val createdAt: Date = Date(),
    val status: String
)

// ???????-???????
fun TaskEntity.toDomain() = Task(
    id = id,
    companyId = companyId,
    number = number,
    title = title,
    description = description,
    category = category,
    priority = Task.Priority.valueOf(priority),
    assignedTo = assignedTo,
    latitude = latitude,
    longitude = longitude,
    address = address,
    deadline = deadline,
    createdAt = createdAt,
    status = Task.TaskStatus.valueOf(status)
)

fun Task.toEntity() = TaskEntity(
    id = id,
    companyId = companyId,
    number = number,
    title = title,
    description = description,
    category = category,
    priority = priority.name,
    assignedTo = assignedTo,
    latitude = latitude,
    longitude = longitude,
    address = address,
    deadline = deadline,
    createdAt = createdAt,
    status = status.name
)
