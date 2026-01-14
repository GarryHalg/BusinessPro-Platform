package com.businesspro.platform.data.repositories

import com.businesspro.platform.core.database.dao.AttachmentDao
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

    // Mapper функции
    private fun Attachment.toEntity(): com.businesspro.platform.core.database.entities.AttachmentEntity {
        return com.businesspro.platform.core.database.entities.AttachmentEntity(
            id = id,
            companyId = companyId,
            taskId = taskId,
            fileName = fileName,
            filePath = filePath,
            fileSize = fileSize,
            mimeType = mimeType,
            type = type.name,
            description = description,
            uploadedBy = uploadedBy,
            uploadedByName = uploadedByName,
            dateCreated = dateCreated.time,
            isSynced = isSynced,
            githubUrl = githubUrl
        )
    }

    private fun com.businesspro.platform.core.database.entities.AttachmentEntity.toModel(): Attachment {
        return Attachment(
            id = id,
            companyId = companyId,
            taskId = taskId,
            fileName = fileName,
            filePath = filePath,
            fileSize = fileSize,
            mimeType = mimeType,
            type = Attachment.Type.fromString(type),
            description = description,
            uploadedBy = uploadedBy,
            uploadedByName = uploadedByName,
            dateCreated = Date(dateCreated),
            isSynced = isSynced,
            githubUrl = githubUrl
        )
    }
}