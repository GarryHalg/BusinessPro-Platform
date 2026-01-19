package com.businesspro.platform.data.models

import java.util.*

data class Customer(
    val id: String = UUID.randomUUID().toString(),
    val companyId: String,
    val name: String,
    val email: String? = null,
    val phone: String? = null,
    val address: String? = null,
    val companyName: String? = null,
    val contactPerson: String? = null,
    val taxId: String? = null,
    val notes: String? = null,
    val category: Category = Category.REGULAR,
    val rating: Int? = null,
    val lastContactDate: Date? = null,
    val isActive: Boolean = true,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date(),
    val githubSyncStatus: SyncStatus = SyncStatus.PENDING
) {
    enum class Category {
        REGULAR,
        VIP,
        CORPORATE,
        PARTNER;

        companion object {
            fun fromString(value: String): Category {
                return values().find { it.name == value } ?: REGULAR
            }
        }
    }

    enum class SyncStatus {
        PENDING,
        SYNCED,
        ERROR;

        companion object {
            fun fromString(value: String): SyncStatus {
                return values().find { it.name == value } ?: PENDING
            }
        }
    }

    fun getDisplayName(): String {
        return companyName ?: name
    }

    fun getContactInfo(): String {
        return listOfNotNull(email, phone).joinToString(" • ")
    }

    fun hasValidContact(): Boolean {
        return !email.isNullOrBlank() || !phone.isNullOrBlank()
    }

    fun getRatingStars(): String {
        return rating?.let { "★".repeat(it) + "☆".repeat(5 - it) } ?: "☆☆☆☆☆"
    }
}