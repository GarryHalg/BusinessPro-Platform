package com.businesspro.platform.data.repositories

import com.businesspro.platform.core.database.dao.AttachmentDao
import com.businesspro.platform.core.database.entities.AttachmentEntity
import com.businesspro.platform.data.models.Attachment
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AttachmentRepository @Inject constructor(
    private val attachmentDao: AttachmentDao
) {

    suspend fun createAttachment(attachment: Attachment) {
        attachmentDao.insert(attachment.toEntity())
    }

    suspend fun updateAttachment(attachment: Attachment) {
        attachmentDao.update(attachment.toEntity())
    }

    suspend fun deleteAttachment(attachment: Attachment) {
        attachmentDao.delete(attachment.toEntity())
    }

    suspend fun getAttachmentById(id: String): Attachment? {
        return attachmentDao.getById(id)?.toModel()
    }

    fun getAttachmentsByTaskId(taskId: String): Flow<List<Attachment>> {
        return attachmentDao.getByTaskId(taskId).map { entities ->
            entities.map { it.toModel() }
        }
    }

    fun getAttachmentsByCompanyId(companyId: String): Flow<List<Attachment>> {
        return attachmentDao.getByCompanyId(companyId).map { entities ->
            entities.map { it.toModel() }
        }
    }

    suspend fun getAttachmentCountByTaskId(taskId: String): Int {
        return attachmentDao.getCountByTaskId(taskId)
    }

    // --- Исправленные Mapper функции ---

    private fun Attachment.toEntity(): AttachmentEntity {
        return AttachmentEntity(
            id = id,
            companyId = companyId,
            // Решаем ошибку "type mismatch": превращаем String? в String
            taskId = taskId ?: "",
            // Маппинг имен полей модели на поля Entity
            url = githubUrl ?: "",
            type = type.name,
            name = fileName,
            size = fileSize,
            localPath = filePath,
            uploadedBy = uploadedBy,
            uploadedAt = dateCreated,
            isSynced = isSynced
        )
    }

    private fun AttachmentEntity.toModel(): Attachment {
        return Attachment(
            id = id,
            companyId = companyId,
            taskId = if (taskId.isEmpty()) null else taskId, // Возвращаем null если строка пустая
            fileName = name,
            filePath = localPath ?: "",
            fileSize = size ?: 0L,
            // Для полей, которых нет в Entity, используем дефолтные значения
            mimeType = "application/octet-stream",
            type = Attachment.Type.fromString(type),
            description = null,
            uploadedBy = uploadedBy,
            uploadedByName = "Unknown", // Этого поля нет в базе
            dateCreated = uploadedAt,
            isSynced = isSynced,
            githubUrl = if (url.isEmpty()) null else url
        )
    }
}