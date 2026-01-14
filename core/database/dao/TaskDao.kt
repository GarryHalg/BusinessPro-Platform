package com.businesspro.platform.core.database.dao

import androidx.room.*
import com.businesspro.platform.core.database.entities.AttachmentEntity
import com.businesspro.platform.core.database.entities.CustomerEntity
import com.businesspro.platform.core.database.entities.TaskEntity
import kotlinx.coroutines.flow.Flow
import java.util.*

@Dao
interface TaskDao {

    // Task operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    suspend fun getTaskById(taskId: String): TaskEntity?

    @Query("SELECT * FROM tasks WHERE company_id = :companyId AND number = :taskNumber")
    suspend fun getTaskByNumber(companyId: String, taskNumber: Int): TaskEntity?

    @Query("SELECT * FROM tasks WHERE company_id = :companyId")
    fun getAllTasksFlow(companyId: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE company_id = :companyId")
    suspend fun getAllTasks(companyId: String): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE company_id = :companyId AND status = :status")
    suspend fun getTasksByStatus(companyId: String, status: String): List<TaskEntity>

    @Query("SELECT MAX(number) FROM tasks WHERE company_id = :companyId")
    suspend fun getMaxTaskNumber(companyId: String): Int?

    @Query("SELECT * FROM tasks WHERE is_synced = 0")
    suspend fun getUnsyncedTasks(): List<TaskEntity>

    @Query("UPDATE tasks SET is_synced = 1 WHERE id = :taskId")
    suspend fun markTaskSynced(taskId: String)

    @Query("UPDATE tasks SET sync_error = :error WHERE id = :taskId")
    suspend fun markTaskSyncError(taskId: String, error: String)

    // Customer operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: CustomerEntity)

    @Update
    suspend fun updateCustomer(customer: CustomerEntity)

    @Delete
    suspend fun deleteCustomer(customer: CustomerEntity)

    @Query("SELECT * FROM customers WHERE id = :customerId")
    suspend fun getCustomerById(customerId: String): CustomerEntity?

    @Query("SELECT * FROM customers WHERE company_id = :companyId")
    suspend fun getCustomersByCompany(companyId: String): List<CustomerEntity>

    @Query("SELECT * FROM customers WHERE company_id = :companyId AND phone = :phone")
    suspend fun getCustomerByPhone(companyId: String, phone: String): CustomerEntity?

    // Attachment operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttachment(attachment: AttachmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttachments(attachments: List<AttachmentEntity>)

    @Update
    suspend fun updateAttachment(attachment: AttachmentEntity)

    @Delete
    suspend fun deleteAttachment(attachment: AttachmentEntity)

    @Query("SELECT * FROM attachments WHERE id = :attachmentId")
    suspend fun getAttachmentById(attachmentId: String): AttachmentEntity?

    @Query("SELECT * FROM attachments WHERE task_id = :taskId")
    suspend fun getAttachmentsByTask(taskId: String): List<AttachmentEntity>

    @Query("SELECT * FROM attachments WHERE is_synced = 0")
    suspend fun getUnsyncedAttachments(): List<AttachmentEntity>

    @Query("UPDATE attachments SET is_synced = 1 WHERE id = :attachmentId")
    suspend fun markAttachmentSynced(attachmentId: String)
}