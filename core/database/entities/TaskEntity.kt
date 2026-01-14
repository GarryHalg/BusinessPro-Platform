package com.businesspro.platform.core.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.*

@Entity(tableName = "tasks")
@TypeConverters(TaskEntityConverters::class)
data class TaskEntity(
    @PrimaryKey
    val id: String,

    @ColumnInfo(name = "company_id") // ← ВАЖНО: указываем реальное имя колонки в БД
    val companyId: String,

    val number: Int,
    val title: String,
    val description: String,
    val category: String,
    val priority: String,

    @ColumnInfo(name = "customer_id")
    val customerId: String? = null,

    @ColumnInfo(name = "assigned_to") // ← ВАЖНО: указываем реальное имя колонки
    val assignedTo: List<String> = emptyList(),

    val latitude: Double? = null,
    val longitude: Double? = null,
    val address: String? = null,

    @ColumnInfo(name = "estimated_hours")
    val estimatedHours: Double? = null,

    @ColumnInfo(name = "estimated_cost")
    val estimatedCost: Double? = null,

    val deadline: Date? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Date = Date(),

    @ColumnInfo(name = "started_at")
    val startedAt: Date? = null,

    @ColumnInfo(name = "completed_at")
    val completedAt: Date? = null,

    @ColumnInfo(name = "verified_at")
    val verifiedAt: Date? = null,

    val status: String,

    @ColumnInfo(name = "history_json")
    val historyJson: String = "[]",

    @ColumnInfo(name = "attachments_json")
    val attachmentsJson: String = "[]",

    @ColumnInfo(name = "is_synced")
    val isSynced: Boolean = false,

    @ColumnInfo(name = "sync_error")
    val syncError: String? = null
)

class TaskEntityConverters {
    private val gson = Gson()

    @TypeConverter
    fun fromList(list: List<String>): String {
        return gson.toJson(list)
    }

    @TypeConverter
    fun toList(json: String): List<String> {
        return try {
            val type = object : TypeToken<List<String>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun fromDate(date: Date): Long {
        return date.time
    }

    @TypeConverter
    fun toDate(timestamp: Long): Date {
        return Date(timestamp)
    }
}