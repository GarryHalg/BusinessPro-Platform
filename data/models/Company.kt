package com.businesspro.platform.data.models

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.*

// УБИРАЕМ ВСЕ ССЫЛКИ НА КЛАССЫ КОТОРЫХ НЕТ
data class Company(
    val id: String = UUID.randomUUID().toString(),
    val inviteCode: String,
    val name: String,
    val industry: IndustryType,
    val ownerName: String,
    val ownerEmail: String,
    val ownerPhone: String,
    val status: Status = Status.ACTIVE,
    val subscriptionPlan: SubscriptionPlan = SubscriptionPlan.STARTER,
    val employeeCount: Int = 0,
    val activeTaskCount: Int = 0,
    val totalTaskCount: Int = 0,
    val totalRevenue: Double = 0.0,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date(),
    val isActive: Boolean = true,
    val themeColor: String = "#2196F3",
    val githubRepoName: String = "",
    val githubToken: String = "",
    val lastSyncAt: Date? = null,
    val logoUrl: String? = null,
    val address: String? = null,
    val description: String? = null
) {
    enum class IndustryType(val displayName: String) {
        CONSTRUCTION("Строительство"),
        IT("IT и технологии"),
        MANUFACTURING("Производство"),
        RETAIL("Розничная торговля"),
        SERVICES("Услуги"),
        TRANSPORT("Транспорт"),
        SALES("Продажи"),
        MAINTENANCE("Обслуживание"),
        INSTALLATION("Монтаж"),
        OTHER("Другое");

        companion object {
            fun fromString(value: String): IndustryType {
                return values().find { it.name == value } ?: OTHER
            }
        }
    }

    enum class Status(val displayName: String) {
        ACTIVE("Активна"),
        INACTIVE("Неактивна"),
        SUSPENDED("Приостановлена"),
        PENDING("На проверке");

        companion object {
            fun fromString(value: String): Status {
                return values().find { it.name == value } ?: ACTIVE
            }
        }
    }

    enum class SubscriptionPlan(val displayName: String, val maxEmployees: Int, val price: Double) {
        STARTER("Стартовый", 5, 0.0),
        BUSINESS("Бизнес", 25, 999.0),
        ENTERPRISE("Корпоративный", 100, 2999.0);

        fun canAddEmployee(currentCount: Int): Boolean {
            return currentCount < maxEmployees
        }
    }

    // Упрощенная версия без CompanySettings
    fun toEntity(): com.businesspro.platform.core.database.entities.CompanyEntity {
        return com.businesspro.platform.core.database.entities.CompanyEntity(
            id = id,
            inviteCode = inviteCode,
            name = name,
            industry = industry.name,
            ownerName = ownerName,
            ownerEmail = ownerEmail,
            ownerPhone = ownerPhone,
            status = status.name,
            subscriptionPlan = subscriptionPlan.name,
            employeeCount = employeeCount,
            activeTaskCount = activeTaskCount,
            totalTaskCount = totalTaskCount,
            totalRevenue = totalRevenue,
            createdAt = createdAt,
            updatedAt = updatedAt,
            isActive = isActive,
            themeColor = themeColor,
            githubRepoName = githubRepoName,
            githubToken = githubToken,
            lastSyncAt = lastSyncAt,
            logoUrl = logoUrl,
            address = address,
            description = description ?: ""
        )
    }

    companion object {
        fun fromEntity(entity: com.businesspro.platform.core.database.entities.CompanyEntity): Company {
            return Company(
                id = entity.id,
                inviteCode = entity.inviteCode,
                name = entity.name,
                industry = IndustryType.fromString(entity.industry),
                ownerName = entity.ownerName,
                ownerEmail = entity.ownerEmail,
                ownerPhone = entity.ownerPhone,
                status = Status.fromString(entity.status),
                subscriptionPlan = SubscriptionPlan.valueOf(entity.subscriptionPlan),
                employeeCount = entity.employeeCount,
                activeTaskCount = entity.activeTaskCount,
                totalTaskCount = entity.totalTaskCount,
                totalRevenue = entity.totalRevenue,
                createdAt = entity.createdAt,
                updatedAt = entity.updatedAt,
                isActive = entity.isActive,
                themeColor = entity.themeColor,
                githubRepoName = entity.githubRepoName,
                githubToken = entity.githubToken,
                lastSyncAt = entity.lastSyncAt,
                logoUrl = entity.logoUrl,
                address = entity.address,
                description = entity.description
            )
        }
    }
}