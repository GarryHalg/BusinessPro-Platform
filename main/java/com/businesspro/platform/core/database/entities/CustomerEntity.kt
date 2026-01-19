package com.businesspro.platform.core.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey
    val id: String,

    @ColumnInfo(name = "company_id")
    val companyId: String,

    val name: String,
    val phone: String,
    val email: String? = null,
    val address: String? = null,
    val notes: String = "",

    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,

    @ColumnInfo(name = "created_at")
    val createdAt: Date = Date(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Date = Date()
)