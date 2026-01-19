package com.businesspro.platform.core.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity(tableName = "kpi_metrics")
data class KpiMetricEntity(
    @PrimaryKey
    val id: String,

    @ColumnInfo(name = "company_id")
    val companyId: String,

    @ColumnInfo(name = "employee_id")
    val employeeId: String? = null,

    @ColumnInfo(name = "metric_type")
    val metricType: String,

    val value: Double,

    @ColumnInfo(name = "target_value")
    val targetValue: Double? = null,

    val date: Long, // timestamp

    val description: String? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)