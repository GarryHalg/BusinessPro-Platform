package com.businesspro.platform.data.models

import com.businesspro.platform.core.database.entities.EmployeeEntity
import java.util.*

data class Employee(
    val id: String = UUID.randomUUID().toString(),
    val companyId: String,
    val name: String,
    val phone: String,
    val email: String? = null,
    val position: String,
    val pinCode: String? = null,
    val isActive: Boolean = true,
    val role: Role = Role.WORKER
) {
    enum class Role {
        WORKER,
        MANAGER,
        ADMIN
    }

    fun toEntity(): EmployeeEntity {
        return EmployeeEntity(
            id = id,
            companyId = companyId,
            name = name,
            phone = phone,
            email = email,
            position = position,
            pinCode = pinCode,
            isActive = isActive,
            role = role.name
        )
    }

    companion object {
        fun fromEntity(entity: EmployeeEntity): Employee {
            return Employee(
                id = entity.id,
                companyId = entity.companyId,
                name = entity.name,
                phone = entity.phone,
                email = entity.email,
                position = entity.position,
                pinCode = entity.pinCode,
                isActive = entity.isActive,
                role = Role.valueOf(entity.role)
            )
        }
    }
}