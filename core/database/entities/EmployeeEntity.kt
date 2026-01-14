package com.businesspro.platform.core.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "employees")
data class EmployeeEntity(
    @PrimaryKey
    val id: String,

    @ColumnInfo(name = "company_id")
    val companyId: String,

    val name: String,
    val phone: String,
    val email: String? = null,
    val position: String,

    @ColumnInfo(name = "pin_code")
    val pinCode: String? = null,

    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,

    val role: String
)