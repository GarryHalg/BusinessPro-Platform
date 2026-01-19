package com.businesspro.platform.core.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity(tableName = "companies")
data class CompanyEntity(
    @PrimaryKey
    val id: String,

    @ColumnInfo(name = "invite_code")
    val inviteCode: String,

    val name: String,
    val industry: String,

    @ColumnInfo(name = "owner_name")
    val ownerName: String,

    @ColumnInfo(name = "owner_email")
    val ownerEmail: String,

    @ColumnInfo(name = "owner_phone")
    val ownerPhone: String,

    // ДОБАВЛЕНО: Поля для работы DAO
    @ColumnInfo(name = "subscription_plan")
    val subscriptionPlan: String = "free",

    @ColumnInfo(name = "total_revenue")
    val totalRevenue: Double = 0.0,

    @ColumnInfo(name = "employee_count")
    val employeeCount: Int = 0,

    @ColumnInfo(name = "github_repo_name")
    val githubRepoName: String? = null,

    @ColumnInfo(name = "github_token")
    val githubToken: String? = null,

    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,

    @ColumnInfo(name = "created_at")
    val createdAt: Date = Date(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Date = Date(),

    @ColumnInfo(name = "deleted_at")
    val deletedAt: Date? = null
)