package com.businesspro.platform.data.models

import com.businesspro.platform.core.database.entities.CompanyEntity
import java.util.*

data class Company(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val industry: IndustryType,
    val ownerName: String,
    val ownerEmail: String,
    val ownerPhone: String,
    val inviteCode: String,
    val isActive: Boolean = true,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
) {
    enum class IndustryType {
        CONSTRUCTION,
        RETAIL,
        MANUFACTURING,
        SERVICE,
        TECHNOLOGY,
        OTHER
    }

    // Мапперы для работы с Room
    fun toEntity(): CompanyEntity {
        return CompanyEntity(
            id = id,
            name = name,
            industry = industry.name,
            ownerName = ownerName,
            ownerEmail = ownerEmail,
            ownerPhone = ownerPhone,
            inviteCode = inviteCode,
            isActive = isActive,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    companion object {
        fun fromEntity(entity: CompanyEntity): Company {
            return Company(
                id = entity.id,
                name = entity.name,
                industry = IndustryType.valueOf(entity.industry),
                ownerName = entity.ownerName,
                ownerEmail = entity.ownerEmail,
                ownerPhone = entity.ownerPhone,
                inviteCode = entity.inviteCode,
                isActive = entity.isActive,
                createdAt = entity.createdAt,
                updatedAt = entity.updatedAt
            )
        }
    }
}