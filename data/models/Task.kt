package com.businesspro.platform.data.models

import androidx.room.PrimaryKey
import com.businesspro.platform.core.database.entities.AttachmentEntity
import com.businesspro.platform.core.database.entities.CustomerEntity
import com.businesspro.platform.core.database.entities.TaskEntity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.*

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val companyId: String,
    val number: Int,
    val title: String,
    val description: String,
    val category: String,
    val priority: Priority = Priority.MEDIUM,
    val customer: CustomerInfo? = null,
    val assignedTo: List<String> = emptyList(),
    val location: LocationData? = null,
    val estimatedHours: Double? = null,
    val estimatedCost: Double? = null,
    val deadline: Date? = null,
    val createdAt: Date = Date(),
    val startedAt: Date? = null,
    val completedAt: Date? = null,
    val verifiedAt: Date? = null,
    val status: TaskStatus = TaskStatus.NEW,
    val history: List<TaskEvent> = emptyList(),
    val attachments: List<Attachment> = emptyList(),
    val isSynced: Boolean = false,
    val syncError: String? = null
) {
    enum class Priority(val displayName: String, val color: String) {
        LOW("Низкий", "#4CAF50"),
        MEDIUM("Средний", "#FF9800"),
        HIGH("Высокий", "#F44336"),
        CRITICAL("Критический", "#9C27B0")
    }

    enum class TaskStatus(val displayName: String, val icon: String) {
        NEW("Новая", "🆕"),
        ASSIGNED("Назначена", "👤"),
        IN_PROGRESS("В работе", "🔄"),
        COMPLETED("Выполнена", "✅"),
        VERIFIED("Проверена", "✓"),
        PAID("Оплачена", "💰"),
        ARCHIVED("В архиве", "📁")
    }

    fun toEntity(): TaskEntity {
        val gson = Gson()
        return TaskEntity(
            id = id,
            companyId = companyId,
            number = number,
            title = title,
            description = description,
            category = category,
            priority = priority.name,
            customerId = customer?.id,
            assignedTo = assignedTo,
            latitude = location?.latitude,
            longitude = location?.longitude,
            address = location?.address,
            estimatedHours = estimatedHours,
            estimatedCost = estimatedCost,
            deadline = deadline,
            createdAt = createdAt,
            startedAt = startedAt,
            completedAt = completedAt,
            verifiedAt = verifiedAt,
            status = status.name,
            historyJson = gson.toJson(history),
            attachmentsJson = gson.toJson(attachments.map { it.id }),
            isSynced = isSynced,
            syncError = syncError
        )
    }

    companion object {
        fun fromEntity(entity: TaskEntity, customer: CustomerInfo? = null, attachments: List<Attachment> = emptyList()): Task {
            val gson = Gson()

            val history = try {
                val type = object : TypeToken<List<TaskEvent>>() {}.type
                gson.fromJson<List<TaskEvent>>(entity.historyJson, type) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }

            val location = if (entity.latitude != null && entity.longitude != null) {
                LocationData(
                    latitude = entity.latitude,
                    longitude = entity.longitude,
                    address = entity.address
                )
            } else {
                null
            }

            return Task(
                id = entity.id,
                companyId = entity.companyId,
                number = entity.number,
                title = entity.title,
                description = entity.description,
                category = entity.category,
                priority = Priority.valueOf(entity.priority),
                customer = customer,
                assignedTo = entity.assignedTo,
                location = location,
                estimatedHours = entity.estimatedHours,
                estimatedCost = entity.estimatedCost,
                deadline = entity.deadline,
                createdAt = entity.createdAt,
                startedAt = entity.startedAt,
                completedAt = entity.completedAt,
                verifiedAt = entity.verifiedAt,
                status = TaskStatus.valueOf(entity.status),
                history = history,
                attachments = attachments,
                isSynced = entity.isSynced,
                syncError = entity.syncError
            )
        }
    }
}

data class CustomerInfo(
    val id: String = UUID.randomUUID().toString(),
    val companyId: String,
    val name: String,
    val phone: String,
    val email: String? = null,
    val address: String? = null,
    val notes: String = "",
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
) {
    fun toEntity(): CustomerEntity {
        return CustomerEntity(
            id = id,
            companyId = companyId,
            name = name,
            phone = phone,
            email = email,
            address = address,
            notes = notes,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    companion object {
        fun fromEntity(entity: CustomerEntity): CustomerInfo {
            return CustomerInfo(
                id = entity.id,
                companyId = entity.companyId,
                name = entity.name,
                phone = entity.phone,
                email = entity.email,
                address = entity.address,
                notes = entity.notes,
                createdAt = entity.createdAt,
                updatedAt = entity.updatedAt
            )
        }
    }
}

data class TaskEvent(
    val id: String = UUID.randomUUID().toString(),
    val timestamp: Date = Date(),
    val type: EventType,
    val userId: String,
    val userName: String,
    val details: String = "",
    val oldStatus: Task.TaskStatus? = null,
    val newStatus: Task.TaskStatus? = null
) {
    enum class EventType(val displayName: String) {
        CREATED("Создана"),
        ASSIGNED("Назначена"),
        STARTED("Начата"),
        UPDATED("Обновлена"),
        COMPLETED("Завершена"),
        VERIFIED("Проверена"),
        COMMENT_ADDED("Комментарий"),
        PHOTO_ADDED("Фото"),
        LOCATION_CHANGED("Местоположение"),
        STATUS_CHANGED("Статус"),
        DEADLINE_CHANGED("Срок")
    }
}

data class Attachment(
    val id: String = UUID.randomUUID().toString(),
    val companyId: String,
    val taskId: String,
    val url: String,
    val type: AttachmentType,
    val name: String,
    val size: Long? = null,
    val localPath: String? = null,
    val uploadedBy: String,
    val uploadedAt: Date = Date(),
    val isSynced: Boolean = false
) {
    enum class AttachmentType(val displayName: String) {
        PHOTO("Фото"),
        VIDEO("Видео"),
        DOCUMENT("Документ"),
        AUDIO("Аудио"),
        OTHER("Другое")
    }

    fun toEntity(): AttachmentEntity {
        return AttachmentEntity(
            id = id,
            companyId = companyId,
            taskId = taskId,
            url = url,
            type = type.name,
            name = name,
            size = size,
            localPath = localPath,
            uploadedBy = uploadedBy,
            uploadedAt = uploadedAt,
            isSynced = isSynced
        )
    }

    companion object {
        fun fromEntity(entity: AttachmentEntity): Attachment {
            return Attachment(
                id = entity.id,
                companyId = entity.companyId,
                taskId = entity.taskId,
                url = entity.url,
                type = AttachmentType.valueOf(entity.type),
                name = entity.name,
                size = entity.size,
                localPath = entity.localPath,
                uploadedBy = entity.uploadedBy,
                uploadedAt = entity.uploadedAt,
                isSynced = entity.isSynced
            )
        }
    }
}